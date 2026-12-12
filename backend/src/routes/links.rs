use axum::{
    Json,
    extract::{Path, State},
    http::StatusCode,
    response::IntoResponse,
};
use serde::Deserialize;
use sqlx::Row;
use std::collections::BTreeMap;
use uuid::Uuid;

use crate::{auth::AuthUser, state::AppState};

const VALID_CATEGORIES: [&str; 6] = [
    "fases", "sintomas", "humor", "desejo", "relacoes", "exames",
];

#[derive(Debug, Deserialize)]
pub struct PauseRequest {
    pub paused: bool,
}

/// PUT /api/v1/links/{id}/permissions (RF03 / CA03: exclusivo owner_id, revogação silenciosa)
pub async fn update_permissions(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
    Path(link_id): Path<Uuid>,
    Json(updates): Json<BTreeMap<String, bool>>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DB_ERROR"}))),
    };

    let owner_check: Option<Uuid> = sqlx::query_scalar(
        "SELECT owner_id FROM public.couple_links WHERE id = $1 AND status = 'active' AND deleted_at IS NULL",
    )
    .bind(link_id)
    .fetch_optional(&mut *tx)
    .await
    .unwrap_or(None);

    match owner_check {
        Some(owner_id) if owner_id == user_id => {}
        Some(_) => {
            return (
                StatusCode::FORBIDDEN,
                Json(serde_json::json!({"code": "OWNER_ONLY"})),
            );
        }
        None => {
            return (
                StatusCode::NOT_FOUND,
                Json(serde_json::json!({"code": "LINK_NOT_FOUND"})),
            );
        }
    }

    for (cat, allowed) in updates {
        if !VALID_CATEGORIES.contains(&cat.as_str()) {
            return (
                StatusCode::UNPROCESSABLE_ENTITY,
                Json(serde_json::json!({"code": "INVALID_CATEGORY", "category": cat})),
            );
        }

        if sqlx::query(
            "UPDATE public.share_permissions SET liberado = $1, updated_at = now() WHERE link_id = $2 AND categoria = $3::public.share_category",
        )
        .bind(allowed)
        .bind(link_id)
        .bind(&cat)
        .execute(&mut *tx)
        .await
        .is_err()
        {
            return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "PERMISSION_UPDATE_FAILED"})));
        }
    }

    let rows = sqlx::query(
        "SELECT categoria::text AS categoria, liberado FROM public.share_permissions WHERE link_id = $1",
    )
    .bind(link_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default();

    let mut permissions = BTreeMap::new();
    for r in rows {
        permissions.insert(r.get::<String, _>("categoria"), r.get::<bool, _>("liberado"));
    }

    if tx.commit().await.is_err() {
        return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "COMMIT_FAILED"})));
    }

    (
        StatusCode::OK,
        Json(serde_json::json!({
            "link_id": link_id,
            "permissions": permissions,
            "partner_notified": false
        })),
    )
}

/// PATCH /api/v1/links/{id}/pause (RF04.1: Modo Pausa exclusivo da titular)
pub async fn set_pause_mode(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
    Path(link_id): Path<Uuid>,
    Json(payload): Json<PauseRequest>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DB_ERROR"}))),
    };

    let owner_check: Option<Uuid> = sqlx::query_scalar(
        "SELECT owner_id FROM public.couple_links WHERE id = $1 AND status = 'active' AND deleted_at IS NULL",
    )
    .bind(link_id)
    .fetch_optional(&mut *tx)
    .await
    .unwrap_or(None);

    match owner_check {
        Some(owner_id) if owner_id == user_id => {}
        Some(_) => return (StatusCode::FORBIDDEN, Json(serde_json::json!({"code": "OWNER_ONLY"}))),
        None => return (StatusCode::NOT_FOUND, Json(serde_json::json!({"code": "LINK_NOT_FOUND"}))),
    }

    let query = if payload.paused {
        "UPDATE public.couple_links SET paused_at = now(), updated_at = now() WHERE id = $1"
    } else {
        "UPDATE public.couple_links SET paused_at = NULL, updated_at = now() WHERE id = $1"
    };

    if sqlx::query(query).bind(link_id).execute(&mut *tx).await.is_err()
        || tx.commit().await.is_err()
    {
        return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "PAUSE_UPDATE_FAILED"})));
    }

    (
        StatusCode::OK,
        Json(serde_json::json!({
            "link_id": link_id,
            "paused": payload.paused
        })),
    )
}

/// DELETE /api/v1/links/{id} (RF04: qualquer lado pode desfazer o vínculo)
pub async fn revoke_link(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
    Path(link_id): Path<Uuid>,
) -> impl IntoResponse {
    let mut tx = match state.pool.begin().await {
        Ok(tx) => tx,
        Err(_) => return StatusCode::INTERNAL_SERVER_ERROR,
    };
    if sqlx::query("SELECT set_config('app.current_user_id', $1, true)")
        .bind(user_id.to_string())
        .execute(&mut *tx)
        .await
        .is_err()
    {
        return StatusCode::INTERNAL_SERVER_ERROR;
    }

    let updated = sqlx::query(
        "UPDATE public.couple_links SET status = 'revoked', deleted_at = now(), updated_at = now() WHERE id = $1 AND (owner_id = $2 OR partner_id = $2) AND deleted_at IS NULL",
    )
    .bind(link_id)
    .bind(user_id)
    .execute(&mut *tx)
    .await;

    match updated {
        Ok(res) if res.rows_affected() > 0 => {
            if sqlx::query("DELETE FROM public.couple_messages WHERE link_id = $1")
                .bind(link_id)
                .execute(&mut *tx)
                .await
                .is_err()
            {
                return StatusCode::INTERNAL_SERVER_ERROR;
            }
            if tx.commit().await.is_ok() {
                StatusCode::NO_CONTENT
            } else {
                StatusCode::INTERNAL_SERVER_ERROR
            }
        }
        Ok(_) => StatusCode::NOT_FOUND,
        Err(_) => StatusCode::INTERNAL_SERVER_ERROR,
    }
}
