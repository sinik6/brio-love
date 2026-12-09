use axum::{Json, extract::State, http::StatusCode, response::IntoResponse};
use chrono::{NaiveDate, Utc};
use sqlx::Row;
use uuid::Uuid;

use crate::{auth::AuthUser, state::AppState};

/// GET /api/v1/me/export (US09 / LGPD Art. 18, V: portabilidade completa em JSON)
pub async fn export_me(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(serde_json::json!({"code": "DB_ERROR"})),
            );
        }
    };

    let user_row = sqlx::query(
        "SELECT id, nome, email, nascimento, perfil::text AS perfil, modo_discreto FROM public.users WHERE id = $1",
    )
    .bind(user_id)
    .fetch_optional(&mut *tx)
    .await
    .unwrap_or(None);

    let Some(u) = user_row else {
        return (
            StatusCode::NOT_FOUND,
            Json(serde_json::json!({"code": "USER_NOT_FOUND"})),
        );
    };

    let cycles: Vec<serde_json::Value> = sqlx::query(
        "SELECT id, inicio, fim, fluxo_medio::text AS fluxo_medio FROM public.cycles WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY inicio DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default()
    .into_iter()
    .map(|r| {
        serde_json::json!({
            "id": r.get::<Uuid, _>("id"),
            "inicio": r.get::<NaiveDate, _>("inicio"),
            "fim": r.get::<Option<NaiveDate>, _>("fim"),
            "fluxo_medio": r.get::<Option<String>, _>("fluxo_medio"),
        })
    })
    .collect();

    let daily_logs: Vec<serde_json::Value> = sqlx::query(
        "SELECT id, data, humor, humor_intensidade, dores, sensacoes, vontades FROM public.daily_logs WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY data DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default()
    .into_iter()
    .map(|r| {
        serde_json::json!({
            "id": r.get::<Uuid, _>("id"),
            "data": r.get::<NaiveDate, _>("data"),
            "humor": r.get::<serde_json::Value, _>("humor"),
            "humor_intensidade": r.get::<Option<i16>, _>("humor_intensidade"),
            "dores": r.get::<serde_json::Value, _>("dores"),
            "sensacoes": r.get::<serde_json::Value, _>("sensacoes"),
            "vontades": r.get::<serde_json::Value, _>("vontades"),
        })
    })
    .collect();

    let intimacy_events: Vec<serde_json::Value> = sqlx::query(
        "SELECT id, data, preservativo::text AS preservativo, metodos FROM public.intimacy_events WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY data DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default()
    .into_iter()
    .map(|r| {
        serde_json::json!({
            "id": r.get::<Uuid, _>("id"),
            "data": r.get::<NaiveDate, _>("data"),
            "preservativo": r.get::<String, _>("preservativo"),
            "metodos": r.get::<serde_json::Value, _>("metodos"),
        })
    })
    .collect();

    let lab_results: Vec<serde_json::Value> = sqlx::query(
        "SELECT id, hormonio, valor::float8 AS valor, unidade, referencia, data FROM public.lab_results WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY data DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default()
    .into_iter()
    .map(|r| {
        serde_json::json!({
            "id": r.get::<Uuid, _>("id"),
            "hormonio": r.get::<String, _>("hormonio"),
            "valor": r.get::<f64, _>("valor"),
            "unidade": r.get::<String, _>("unidade"),
            "referencia": r.get::<Option<String>, _>("referencia"),
            "data": r.get::<NaiveDate, _>("data"),
        })
    })
    .collect();

    let _ = tx.commit().await;

    (
        StatusCode::OK,
        Json(serde_json::json!({
            "exported_at": Utc::now(),
            "lgpd_portability_version": "1.0.0",
            "user": {
                "id": u.get::<Uuid, _>("id"),
                "nome": u.get::<String, _>("nome"),
                "email": u.get::<String, _>("email"),
                "nascimento": u.get::<NaiveDate, _>("nascimento"),
                "perfil": u.get::<String, _>("perfil"),
                "modo_discreto": u.get::<bool, _>("modo_discreto"),
            },
            "cycles": cycles,
            "daily_logs": daily_logs,
            "intimacy_events": intimacy_events,
            "lab_results": lab_results,
        })),
    )
}

/// DELETE /api/v1/me (CA10 / LGPD: exclusão irreversível de conta, dados e vínculo)
pub async fn delete_me(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => return StatusCode::INTERNAL_SERVER_ERROR,
    };

    if sqlx::query("SELECT public.delete_my_account_lgpd()")
        .execute(&mut *tx)
        .await
        .is_err()
    {
        return StatusCode::INTERNAL_SERVER_ERROR;
    }

    if tx.commit().await.is_err() {
        return StatusCode::INTERNAL_SERVER_ERROR;
    }

    StatusCode::NO_CONTENT
}
