use axum::{Json, extract::State, http::StatusCode, response::IntoResponse};
use chrono::{NaiveDate, Utc};
use serde::{Deserialize, Serialize};
use sqlx::Row;
use uuid::Uuid;

use crate::{
    auth::{
        DEFAULT_TOKEN_TTL_SECONDS, hash_password, issue_bearer_token, verify_password,
    },
    domain::{
        age_gate::is_adult,
        lgpd::{CONSENT_SCOPE_HEALTH_SEXUAL, CURRENT_CONSENT_VERSION},
    },
    state::AppState,
};

#[derive(Debug, Deserialize)]
pub struct RegisterRequest {
    pub nome: String,
    pub email: String,
    pub password: String,
    pub birth_date: NaiveDate,
    pub perfil: String, // "titular" | "parceiro"
    pub lgpd_consent_accepted: bool,
}

#[derive(Debug, Deserialize)]
pub struct LoginRequest {
    pub email: String,
    pub password: String,
}

#[derive(Debug, Serialize)]
struct UserDto {
    id: Uuid,
    nome: String,
    email: String,
    perfil: String,
    modo_discreto: bool,
}

/// POST /api/v1/auth/register (RF01 + Constituição 3 e 6: 18+, LGPD Art. 11, Argon2id e JWT)
pub async fn register(
    State(state): State<AppState>,
    Json(req): Json<RegisterRequest>,
) -> impl IntoResponse {
    let nome = req.nome.trim();
    let email = req.email.trim().to_lowercase();
    let perfil = req.perfil.trim().to_lowercase();

    if nome.is_empty() || !email.contains('@') || !email.contains('.') {
        return (
            StatusCode::UNPROCESSABLE_ENTITY,
            Json(serde_json::json!({
                "code": "INVALID_INPUT",
                "detail": "Nome e e-mail válido são obrigatórios."
            })),
        );
    }

    if perfil != "titular" && perfil != "parceiro" {
        return (
            StatusCode::UNPROCESSABLE_ENTITY,
            Json(serde_json::json!({
                "code": "INVALID_ROLE",
                "detail": "Perfil deve ser 'titular' ou 'parceiro'."
            })),
        );
    }

    if req.password.chars().count() < 8 {
        return (
            StatusCode::UNPROCESSABLE_ENTITY,
            Json(serde_json::json!({
                "code": "WEAK_PASSWORD",
                "detail": "A senha deve possuir no mínimo 8 caracteres."
            })),
        );
    }

    let today = Utc::now().date_naive();
    if !is_adult(req.birth_date, today) {
        return (
            StatusCode::FORBIDDEN,
            Json(serde_json::json!({
                "code": "UNDERAGE_BLOCKED",
                "detail": "Uso restrito a maiores de 18 anos (Constituição Regra 6 / RF01)."
            })),
        );
    }

    if !req.lgpd_consent_accepted {
        return (
            StatusCode::UNPROCESSABLE_ENTITY,
            Json(serde_json::json!({
                "code": "LGPD_CONSENT_REQUIRED",
                "detail": "Consentimento específico e destacado (LGPD Art. 11) é obrigatório."
            })),
        );
    }

    let Ok(password_hash) = hash_password(&req.password) else {
        return (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(serde_json::json!({"code": "HASH_ERROR"})),
        );
    };

    let user_id = Uuid::new_v4();
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(serde_json::json!({"code": "DB_ERROR"})),
            );
        }
    };

    let inserted = sqlx::query(
        "INSERT INTO public.users (id, nome, email, password_hash, nascimento, perfil, modo_discreto) VALUES ($1, $2, $3, $4, $5, $6::public.user_role, TRUE)",
    )
    .bind(user_id)
    .bind(nome)
    .bind(&email)
    .bind(&password_hash)
    .bind(req.birth_date)
    .bind(&perfil)
    .execute(&mut *tx)
    .await;

    if let Err(err) = inserted {
        let is_unique = err
            .as_database_error()
            .and_then(|d| d.code())
            .map(|c| c == "23505")
            .unwrap_or(false);
        if is_unique {
            return (
                StatusCode::CONFLICT,
                Json(serde_json::json!({
                    "code": "EMAIL_ALREADY_REGISTERED",
                    "detail": "Este e-mail já possui cadastro."
                })),
            );
        }
        return (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(serde_json::json!({"code": "REGISTER_FAILED"})),
        );
    }

    if sqlx::query(
        "INSERT INTO public.consents (user_id, versao, escopo) VALUES ($1, $2, $3)",
    )
    .bind(user_id)
    .bind(CURRENT_CONSENT_VERSION)
    .bind(CONSENT_SCOPE_HEALTH_SEXUAL)
    .execute(&mut *tx)
    .await
    .is_err()
        || tx.commit().await.is_err()
    {
        return (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(serde_json::json!({"code": "CONSENT_SAVE_FAILED"})),
        );
    }

    let token = issue_bearer_token(user_id, &state.jwt_secret);

    (
        StatusCode::CREATED,
        Json(serde_json::json!({
            "user": UserDto {
                id: user_id,
                nome: nome.to_string(),
                email,
                perfil,
                modo_discreto: true,
            },
            "access_token": token,
            "expires_in_seconds": DEFAULT_TOKEN_TTL_SECONDS,
        })),
    )
}

/// POST /api/v1/auth/login (Rate Limit 5/15min + verificação Argon2id anti-enumeração + JWT)
pub async fn login(
    State(state): State<AppState>,
    Json(req): Json<LoginRequest>,
) -> impl IntoResponse {
    let email = req.email.trim().to_lowercase();

    if !state.auth_limiter.is_allowed(&email) {
        return (
            StatusCode::TOO_MANY_REQUESTS,
            Json(serde_json::json!({
                "code": "RATE_LIMIT_EXCEEDED",
                "detail": "Muitas tentativas de login. Aguarde 15 minutos antes de tentar novamente."
            })),
        );
    }

    let row = sqlx::query(
        "SELECT id, nome, email, password_hash, perfil::text AS perfil, modo_discreto FROM public.users WHERE email = $1 AND deleted_at IS NULL",
    )
    .bind(&email)
    .fetch_optional(&state.pool)
    .await
    .unwrap_or(None);

    let Some(user_row) = row else {
        state.auth_limiter.record_failure(&email);
        return (
            StatusCode::UNAUTHORIZED,
            Json(serde_json::json!({
                "code": "INVALID_CREDENTIALS",
                "detail": "E-mail ou senha inválidos."
            })),
        );
    };

    let stored_hash: String = user_row.get("password_hash");
    if !verify_password(&req.password, &stored_hash) {
        state.auth_limiter.record_failure(&email);
        return (
            StatusCode::UNAUTHORIZED,
            Json(serde_json::json!({
                "code": "INVALID_CREDENTIALS",
                "detail": "E-mail ou senha inválidos."
            })),
        );
    }

    state.auth_limiter.reset(&email);
    let user_id: Uuid = user_row.get("id");
    let token = issue_bearer_token(user_id, &state.jwt_secret);

    (
        StatusCode::OK,
        Json(serde_json::json!({
            "user": UserDto {
                id: user_id,
                nome: user_row.get("nome"),
                email: user_row.get("email"),
                perfil: user_row.get("perfil"),
                modo_discreto: user_row.get("modo_discreto"),
            },
            "access_token": token,
            "expires_in_seconds": DEFAULT_TOKEN_TTL_SECONDS,
        })),
    )
}
