use axum::{
    Json,
    extract::FromRequestParts,
    http::{StatusCode, header::AUTHORIZATION, request::Parts},
    response::{IntoResponse, Response},
};
use hmac::{Hmac, Mac};
use sha2::Sha256;
use uuid::Uuid;

use crate::state::AppState;

type HmacSha256 = Hmac<Sha256>;

/// Emite token Bearer assinado com HMAC-SHA256 (`<user_uuid>.<hex_sig>`).
pub fn issue_bearer_token(user_id: Uuid, secret: &str) -> String {
    let mut mac = HmacSha256::new_from_slice(secret.as_bytes()).expect("HMAC accepts any key size");
    mac.update(user_id.to_string().as_bytes());
    let sig = hex::encode(mac.finalize().into_bytes());
    format!("{user_id}.{sig}")
}

/// Verifica assinatura HMAC-SHA256 em tempo constante e extrai o `Uuid`.
pub fn verify_bearer_token(token: &str, secret: &str) -> Option<Uuid> {
    let (uid_part, sig_hex) = token.split_once('.')?;
    let user_id = Uuid::parse_str(uid_part).ok()?;
    let sig_bytes = hex::decode(sig_hex).ok()?;

    let mut mac = HmacSha256::new_from_slice(secret.as_bytes()).ok()?;
    mac.update(uid_part.as_bytes());
    mac.verify_slice(&sig_bytes).ok()?;
    Some(user_id)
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
                    "detail": "Token de autenticação ausente ou inválido."
                })),
            )
                .into_response()),
        }
    }
}
