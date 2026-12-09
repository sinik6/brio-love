use axum::{
    Json,
    extract::State,
    http::StatusCode,
    response::IntoResponse,
};
use chrono::{Duration, Utc};
use rand::{Rng, rngs::OsRng};
use serde::{Deserialize, Serialize};
use sha2::{Digest, Sha256};
use sqlx::Row;
use std::collections::BTreeMap;
use uuid::Uuid;

use crate::{auth::AuthUser, state::AppState};

const INVITE_ALPHABET: &[u8] = b"ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

fn generate_invite_code() -> String {
    let mut rng = OsRng;
    let raw: String = (0..8)
        .map(|_| {
            let idx = rng.gen_range(0..INVITE_ALPHABET.len());
            INVITE_ALPHABET[idx] as char
        })
        .collect();
    format!("{}-{}", &raw[..4], &raw[4..])
}

fn hash_invite_code(code: &str) -> String {
    let normalized = code.trim().to_uppercase();
    let mut hasher = Sha256::new();
    hasher.update(normalized.as_bytes());
    hex::encode(hasher.finalize())
}

#[derive(Debug, Serialize)]
struct CreateInviteResponse {
    invite_id: Uuid,
    code: String,
    expires_at: chrono::DateTime<Utc>,
}

#[derive(Debug, Deserialize)]
pub struct AcceptInviteRequest {
    pub code: String,
}

#[derive(Debug, Serialize)]
struct AcceptInviteResponse {
    link_id: Uuid,
    status: String,
    permissions: BTreeMap<String, bool>,
}

/// POST /api/v1/invites (RF02: código único 24h, máximo 1 vínculo ativo por conta)
pub async fn create_invite(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DB_ERROR"}))),
    };

    let has_active_link: bool = sqlx::query_scalar(
        "SELECT EXISTS(SELECT 1 FROM public.couple_links WHERE (owner_id = $1 OR partner_id = $1) AND status = 'active' AND deleted_at IS NULL)",
    )
    .bind(user_id)
    .fetch_one(&mut *tx)
    .await
    .unwrap_or(false);

    if has_active_link {
        return (
            StatusCode::CONFLICT,
            Json(serde_json::json!({"code": "ACTIVE_LINK_EXISTS", "detail": "Conta já possui vínculo ativo."})),
        );
    }

    let code = generate_invite_code();
    let code_hash = hash_invite_code(&code);
    let invite_id = Uuid::new_v4();
    let expires_at = Utc::now() + Duration::hours(24);

    let insert = sqlx::query(
        "INSERT INTO public.couple_invites (id, owner_id, code_hash, expires_at) VALUES ($1, $2, $3, $4)",
    )
    .bind(invite_id)
    .bind(user_id)
    .bind(&code_hash)
    .bind(expires_at)
    .execute(&mut *tx)
    .await;

    if insert.is_err() || tx.commit().await.is_err() {
        return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "INVITE_CREATE_FAILED"})));
    }

    (
        StatusCode::CREATED,
        Json(serde_json::json!(CreateInviteResponse {
            invite_id,
            code,
            expires_at,
        })),
    )
}

/// POST /api/v1/invites/accept (RF02, RF03, CA02: cria vínculo e inicializa 6 permissões = false)
pub async fn accept_invite(
    AuthUser(partner_id): AuthUser,
    State(state): State<AppState>,
    Json(payload): Json<AcceptInviteRequest>,
) -> impl IntoResponse {
    let limiter_key = partner_id.to_string();
    if !state.invite_limiter.is_allowed(&limiter_key) {
        return (
            StatusCode::TOO_MANY_REQUESTS,
            Json(serde_json::json!({
                "code": "RATE_LIMIT_EXCEEDED",
                "detail": "Muitas tentativas de código de convite inválidas. Tente novamente em 15 minutos."
            })),
        );
    }

    let code_hash = hash_invite_code(&payload.code);
    let mut tx = match state.pool.begin().await {
        Ok(tx) => tx,
        Err(_) => return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DB_ERROR"}))),
    };

    let invite_row = sqlx::query(
        "SELECT id, owner_id FROM public.couple_invites WHERE code_hash = $1 AND used_at IS NULL AND expires_at > now() AND deleted_at IS NULL FOR UPDATE",
    )
    .bind(&code_hash)
    .fetch_optional(&mut *tx)
    .await;

    let row = match invite_row {
        Ok(Some(r)) => r,
        Ok(None) => {
            state.invite_limiter.record_failure(&limiter_key);
            return (
                StatusCode::GONE,
                Json(serde_json::json!({"code": "INVITE_INVALID_OR_EXPIRED"})),
            );
        }
        Err(_) => return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DB_ERROR"}))),
    };

    let invite_id: Uuid = row.get("id");
    let owner_id: Uuid = row.get("owner_id");

    if owner_id == partner_id {
        return (
            StatusCode::BAD_REQUEST,
            Json(serde_json::json!({"code": "SELF_INVITE_FORBIDDEN"})),
        );
    }

    let conflict: bool = sqlx::query_scalar(
        "SELECT EXISTS(SELECT 1 FROM public.couple_links WHERE (owner_id IN ($1, $2) OR partner_id IN ($1, $2)) AND status = 'active' AND deleted_at IS NULL)",
    )
    .bind(owner_id)
    .bind(partner_id)
    .fetch_one(&mut *tx)
    .await
    .unwrap_or(true);

    if conflict {
        return (
            StatusCode::CONFLICT,
            Json(serde_json::json!({"code": "ACTIVE_LINK_EXISTS"})),
        );
    }

    let link_id = Uuid::new_v4();
    if sqlx::query("UPDATE public.couple_invites SET used_at = now(), updated_at = now() WHERE id = $1")
        .bind(invite_id)
        .execute(&mut *tx)
        .await
        .is_err()
    {
        return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "INVITE_CONSUME_FAILED"})));
    }

    if sqlx::query(
        "INSERT INTO public.couple_links (id, owner_id, partner_id, status) VALUES ($1, $2, $3, 'active')",
    )
    .bind(link_id)
    .bind(owner_id)
    .bind(partner_id)
    .execute(&mut *tx)
    .await
    .is_err()
    {
        return (StatusCode::CONFLICT, Json(serde_json::json!({"code": "ACTIVE_LINK_EXISTS"})));
    }

    let perm_rows = sqlx::query(
        "SELECT categoria::text AS categoria, liberado FROM public.share_permissions WHERE link_id = $1",
    )
    .bind(link_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default();

    let mut permissions = BTreeMap::new();
    for r in perm_rows {
        let cat: String = r.get("categoria");
        let allowed: bool = r.get("liberado");
        permissions.insert(cat, allowed);
    }

    if tx.commit().await.is_err() {
        return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "COMMIT_FAILED"})));
    }

    (
        StatusCode::CREATED,
        Json(serde_json::json!(AcceptInviteResponse {
            link_id,
            status: "active".to_string(),
            permissions,
        })),
    )
}
