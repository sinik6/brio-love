pub mod account;
pub mod invites;
pub mod links;
pub mod partner;
pub mod sync;

use axum::{
    Json, Router,
    http::StatusCode,
    response::IntoResponse,
    routing::{delete, get, patch, post, put},
};
use chrono::{NaiveDate, Utc};
use serde::{Deserialize, Serialize};

use crate::{
    domain::{
        age_gate::is_adult,
        lgpd::{CONSENT_SCOPE_HEALTH_SEXUAL, CURRENT_CONSENT_VERSION, default_share_permissions},
    },
    state::AppState,
};

#[derive(Debug, Serialize)]
struct HealthResponse {
    status: &'static str,
    service: &'static str,
    discreet_mode_default: bool,
    lgpd_consent_version: &'static str,
}

#[derive(Debug, Deserialize)]
pub struct OnboardingValidationRequest {
    pub birth_date: NaiveDate,
    pub lgpd_consent_accepted: bool,
}

#[derive(Debug, Serialize)]
struct OnboardingValidationResponse {
    eligible: bool,
    consent_version: &'static str,
    consent_scope: &'static str,
    default_permissions: serde_json::Value,
}

#[derive(Debug, Serialize)]
struct ErrorResponse {
    code: &'static str,
    detail: &'static str,
}

async fn health() -> impl IntoResponse {
    Json(HealthResponse {
        status: "ok",
        service: "brio-backend",
        discreet_mode_default: true,
        lgpd_consent_version: CURRENT_CONSENT_VERSION,
    })
}

async fn validate_onboarding(
    Json(payload): Json<OnboardingValidationRequest>,
) -> impl IntoResponse {
    let today = Utc::now().date_naive();

    if !is_adult(payload.birth_date, today) {
        return (
            StatusCode::FORBIDDEN,
            Json(serde_json::json!(ErrorResponse {
                code: "UNDERAGE_BLOCKED",
                detail: "Uso restrito a maiores de 18 anos (Constituição Regra 6 / RF01)."
            })),
        );
    }

    if !payload.lgpd_consent_accepted {
        return (
            StatusCode::UNPROCESSABLE_ENTITY,
            Json(serde_json::json!(ErrorResponse {
                code: "LGPD_CONSENT_REQUIRED",
                detail: "Consentimento específico e destacado (LGPD Art. 11) é obrigatório."
            })),
        );
    }

    let response = OnboardingValidationResponse {
        eligible: true,
        consent_version: CURRENT_CONSENT_VERSION,
        consent_scope: CONSENT_SCOPE_HEALTH_SEXUAL,
        default_permissions: serde_json::to_value(default_share_permissions())
            .unwrap_or_default(),
    };

    (StatusCode::OK, Json(serde_json::json!(response)))
}

pub fn api_router(state: AppState) -> Router {
    Router::new()
        .route("/health", get(health))
        .route("/api/v1/onboarding/validate", post(validate_onboarding))
        .route("/api/v1/invites", post(invites::create_invite))
        .route("/api/v1/invites/accept", post(invites::accept_invite))
        .route(
            "/api/v1/links/{id}/permissions",
            put(links::update_permissions),
        )
        .route("/api/v1/links/{id}/pause", patch(links::set_pause_mode))
        .route("/api/v1/links/{id}", delete(links::revoke_link))
        .route("/api/v1/sync/push", post(sync::sync_push))
        .route("/api/v1/sync/pull", get(partner::sync_pull))
        .route("/api/v1/partner/summary", get(partner::partner_summary))
        .route("/api/v1/me", delete(account::delete_me))
        .with_state(state)
}
