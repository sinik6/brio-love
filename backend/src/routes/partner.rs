use axum::{
    Json,
    extract::State,
    http::StatusCode,
    response::IntoResponse,
};
use chrono::{DateTime, NaiveDate, Utc};
use sqlx::Row;
use std::collections::BTreeMap;
use uuid::Uuid;

use crate::{auth::AuthUser, state::AppState};

const ALL_CATEGORIES: [&str; 6] = [
    "desejo", "exames", "fases", "humor", "relacoes", "sintomas",
];

async fn build_partner_filtered_payload(
    partner_id: Uuid,
    state: &AppState,
) -> Result<serde_json::Value, StatusCode> {
    let mut tx = state
        .pool
        .begin()
        .await
        .map_err(|_| StatusCode::INTERNAL_SERVER_ERROR)?;

    let link_row = sqlx::query(
        "SELECT id, owner_id, status::text AS status, paused_at FROM public.couple_links WHERE partner_id = $1 ORDER BY updated_at DESC LIMIT 1",
    )
    .bind(partner_id)
    .fetch_optional(&mut *tx)
    .await
    .map_err(|_| StatusCode::INTERNAL_SERVER_ERROR)?;

    let Some(link) = link_row else {
        return Ok(serde_json::json!({
            "linked": false,
            "link_revoked": false,
            "wipe_local_cache": false,
            "paused": false,
            "permissions": {},
            "revoked_categories": ALL_CATEGORIES,
            "data": {}
        }));
    };

    let link_id: Uuid = link.get("id");
    let owner_id: Uuid = link.get("owner_id");
    let status: String = link.get("status");
    let paused_at: Option<DateTime<Utc>> = link.get("paused_at");

    if status != "active" {
        return Ok(serde_json::json!({
            "linked": false,
            "link_revoked": true,
            "wipe_local_cache": true,
            "paused": false,
            "permissions": {},
            "revoked_categories": ALL_CATEGORIES,
            "data": {}
        }));
    }

    let perm_rows = sqlx::query(
        "SELECT categoria::text AS categoria, liberado FROM public.share_permissions WHERE link_id = $1",
    )
    .bind(link_id)
    .fetch_all(&mut *tx)
    .await
    .map_err(|_| StatusCode::INTERNAL_SERVER_ERROR)?;

    let mut permissions = BTreeMap::new();
    for r in perm_rows {
        permissions.insert(r.get::<String, _>("categoria"), r.get::<bool, _>("liberado"));
    }

    if paused_at.is_some() {
        return Ok(serde_json::json!({
            "linked": true,
            "link_revoked": false,
            "wipe_local_cache": false,
            "paused": true,
            "permissions": permissions,
            "revoked_categories": ALL_CATEGORIES,
            "data": {}
        }));
    }

    let revoked_categories: Vec<String> = permissions
        .iter()
        .filter(|(_, allowed)| !**allowed)
        .map(|(cat, _)| cat.clone())
        .collect();

    let mut data = serde_json::Map::new();

    if *permissions.get("fases").unwrap_or(&false) {
        let cycle_rows = sqlx::query(
            "SELECT id, inicio, fim FROM public.cycles WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY inicio DESC LIMIT 6",
        )
        .bind(owner_id)
        .fetch_all(&mut *tx)
        .await
        .map_err(|_| StatusCode::INTERNAL_SERVER_ERROR)?;

        let cycles: Vec<serde_json::Value> = cycle_rows
            .into_iter()
            .map(|r| {
                serde_json::json!({
                    "id": r.get::<Uuid, _>("id"),
                    "inicio": r.get::<NaiveDate, _>("inicio"),
                    "fim": r.get::<Option<NaiveDate>, _>("fim"),
                })
            })
            .collect();
        data.insert("cycles".to_string(), serde_json::Value::Array(cycles));
    }

    let allow_humor = *permissions.get("humor").unwrap_or(&false);
    let allow_sintomas = *permissions.get("sintomas").unwrap_or(&false);
    let allow_desejo = *permissions.get("desejo").unwrap_or(&false);

    if allow_humor || allow_sintomas || allow_desejo {
        let log_rows = sqlx::query(
            "SELECT id, data, humor, humor_intensidade, dores, sensacoes, vontades FROM public.daily_logs WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY data DESC LIMIT 30",
        )
        .bind(owner_id)
        .fetch_all(&mut *tx)
        .await
        .map_err(|_| StatusCode::INTERNAL_SERVER_ERROR)?;

        let logs: Vec<serde_json::Value> = log_rows
            .into_iter()
            .map(|r| {
                let mut obj = serde_json::Map::new();
                obj.insert("id".into(), serde_json::json!(r.get::<Uuid, _>("id")));
                obj.insert("data".into(), serde_json::json!(r.get::<NaiveDate, _>("data")));
                if allow_humor {
                    obj.insert("humor".into(), r.get::<serde_json::Value, _>("humor"));
                    obj.insert(
                        "humor_intensidade".into(),
                        serde_json::json!(r.get::<Option<i16>, _>("humor_intensidade")),
                    );
                }
                if allow_sintomas {
                    obj.insert("dores".into(), r.get::<serde_json::Value, _>("dores"));
                    obj.insert("sensacoes".into(), r.get::<serde_json::Value, _>("sensacoes"));
                }
                if allow_desejo {
                    obj.insert("vontades".into(), r.get::<serde_json::Value, _>("vontades"));
                }
                serde_json::Value::Object(obj)
            })
            .collect();
        data.insert("daily_logs".to_string(), serde_json::Value::Array(logs));
    }

    let _ = tx.commit().await;

    Ok(serde_json::json!({
        "linked": true,
        "link_revoked": false,
        "wipe_local_cache": false,
        "paused": false,
        "permissions": permissions,
        "revoked_categories": revoked_categories,
        "data": data
    }))
}

/// GET /api/v1/partner/summary (CA02, CA03, RF04.1)
pub async fn partner_summary(
    AuthUser(partner_id): AuthUser,
    State(state): State<AppState>,
) -> impl IntoResponse {
    match build_partner_filtered_payload(partner_id, &state).await {
        Ok(payload) => (StatusCode::OK, Json(payload)),
        Err(status) => (status, Json(serde_json::json!({"code": "PARTNER_SUMMARY_ERROR"}))),
    }
}

/// GET /api/v1/sync/pull (CA03, CA04)
pub async fn sync_pull(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
) -> impl IntoResponse {
    match build_partner_filtered_payload(user_id, &state).await {
        Ok(payload) => (StatusCode::OK, Json(payload)),
        Err(status) => (status, Json(serde_json::json!({"code": "SYNC_PULL_ERROR"}))),
    }
}
