use argon2::{
    Argon2,
    password_hash::{PasswordHash, PasswordHasher, PasswordVerifier, SaltString, rand_core::OsRng},
};
use axum::{
    Json,
    extract::FromRequestParts,
    http::{StatusCode, header::AUTHORIZATION, request::Parts},
    response::{IntoResponse, Response},
};
use chrono::Utc;
use jsonwebtoken::{Algorithm, DecodingKey, EncodingKey, Header, Validation, decode, encode};
use serde::{Deserialize, Serialize};
use uuid::Uuid;

use crate::state::AppState;

pub const DEFAULT_TOKEN_TTL_SECONDS: i64 = 86_400; // 24h

#[derive(Debug, Serialize, Deserialize)]
pub struct JwtClaims {
    pub sub: String,
    pub iat: i64,
    pub exp: i64,
}

/// Emite JWT RFC 7519 (HS256) com TTL padrão de 24h.
pub fn issue_bearer_token(user_id: Uuid, secret: &str) -> String {
    issue_bearer_token_with_ttl(user_id, secret, DEFAULT_TOKEN_TTL_SECONDS)
}

/// Emite JWT RFC 7519 (HS256) com TTL configurável (em segundos).
pub fn issue_bearer_token_with_ttl(user_id: Uuid, secret: &str, ttl_seconds: i64) -> String {
    let now = Utc::now().timestamp();
    let claims = JwtClaims {
        sub: user_id.to_string(),
        iat: now,
        exp: now + ttl_seconds,
    };
    encode(
        &Header::new(Algorithm::HS256),
        &claims,
        &EncodingKey::from_secret(secret.as_bytes()),
    )
    .expect("Codificação JWT HS256")
}

/// Valida assinatura HS256 e expiração `exp` do JWT.
pub fn verify_bearer_token(token: &str, secret: &str) -> Option<Uuid> {
    let mut validation = Validation::new(Algorithm::HS256);
    validation.leeway = 2;
    validation.validate_exp = true;

    let data = decode::<JwtClaims>(
        token,
        &DecodingKey::from_secret(secret.as_bytes()),
        &validation,
    )
    .ok()?;

    Uuid::parse_str(&data.claims.sub).ok()
}

/// Gera hash memory-hard Argon2id com salt CSPRNG.
pub fn hash_password(password: &str) -> Result<String, String> {
    let salt = SaltString::generate(&mut OsRng);
    Argon2::default()
        .hash_password(password.as_bytes(), &salt)
        .map(|h| h.to_string())
        .map_err(|e| e.to_string())
}

/// Verifica senha contra hash PHC Argon2id em tempo constante.
pub fn verify_password(password: &str, phc_hash: &str) -> bool {
    let Ok(parsed) = PasswordHash::new(phc_hash) else {
        return false;
    };
    Argon2::default()
        .verify_password(password.as_bytes(), &parsed)
        .is_ok()
}

#[derive(Debug, Clone, Copy)]
pub struct AuthUser(pub Uuid);

impl FromRequestParts<AppState> for AuthUser {
    type Rejection = Response;

    async fn from_request_parts(
        parts: &mut Parts,
        state: &AppState,
    ) -> Result<Self, Self::Rejection> {
        let auth_header = parts
            .headers
            .get(AUTHORIZATION)
            .and_then(|v| v.to_str().ok())
            .unwrap_or("");

        let token = auth_header.strip_prefix("Bearer ").unwrap_or("");
        match verify_bearer_token(token, &state.jwt_secret) {
            Some(uid) => Ok(AuthUser(uid)),
            None => Err((
                StatusCode::UNAUTHORIZED,
                Json(serde_json::json!({
                    "code": "UNAUTHORIZED",
                    "detail": "Token JWT ausente, inválido ou expirado."
                })),
            )
                .into_response()),
        }
    }
}
