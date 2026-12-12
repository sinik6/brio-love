pub mod account;
pub mod auth_routes;
pub mod couple_messages;
pub mod import_history;
pub mod invites;
pub mod links;
pub mod partner;
pub mod sync;

use axum::{
    Json, Router,
    extract::{DefaultBodyLimit, State},
    http::StatusCode,
    response::{Html, IntoResponse},
    routing::{delete, get, patch, post, put},
};
use chrono::{NaiveDate, Utc};
use serde::{Deserialize, Serialize};
use uuid::Uuid;

use crate::{
    auth::issue_bearer_token,
    domain::{
        age_gate::is_adult,
        lgpd::{CONSENT_SCOPE_HEALTH_SEXUAL, CURRENT_CONSENT_VERSION, default_share_permissions},
    },
    state::AppState,
};

const PREVIEW_HTML: &str = include_str!("../../web/index.html");
const BRIO_LOGO_PNG: &[u8] = include_bytes!("../../web/brio-logo.png");

async fn index_preview() -> Html<&'static str> {
    Html(PREVIEW_HTML)
}

async fn brio_logo_png() -> impl IntoResponse {
    (
        StatusCode::OK,
        [(axum::http::header::CONTENT_TYPE, "image/png")],
        BRIO_LOGO_PNG,
    )
}

/// Endpoint exclusivo de desenvolvimento local para criar um casal de teste no PostgreSQL 17
/// e retornar tokens HMAC-SHA256 válidos para testar o preview em http://127.0.0.1:8090/.
async fn dev_bootstrap_couple(State(state): State<AppState>) -> impl IntoResponse {
    if std::env::var("APP_ENV").unwrap_or_default() == "production" {
        return (
            StatusCode::NOT_FOUND,
            Json(serde_json::json!({"code": "NOT_FOUND"})),
        );
    }

    let titular_id = Uuid::new_v4();
    let partner_id = Uuid::new_v4();
    let birth = NaiveDate::from_ymd_opt(1996, 5, 10).unwrap();

    let mut tx = match state.pool.begin().await {
        Ok(tx) => tx,
        Err(_) => return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DB_ERROR"}))),
    };

    for (uid, nome, role) in [
        (titular_id, "Ana (Titular Demo)", "titular"),
        (partner_id, "Lucas (Parceiro Demo)", "parceiro"),
    ] {
        let email = format!("demo-{uid}@briolove.local");
        if sqlx::query(
            "INSERT INTO public.users (id, nome, email, password_hash, nascimento, perfil) VALUES ($1, $2, $3, 'dev_hash', $4, $5::public.user_role)",
        )
        .bind(uid)
        .bind(nome)
        .bind(email)
        .bind(birth)
        .bind(role)
        .execute(&mut *tx)
        .await
        .is_err()
        {
            return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "SEED_ERROR"})));
        }
    }

    if tx.commit().await.is_err() {
        return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "COMMIT_ERROR"})));
    }

    (
        StatusCode::CREATED,
        Json(serde_json::json!({
            "titular_id": titular_id,
            "partner_id": partner_id,
            "titular_token": issue_bearer_token(titular_id, &state.jwt_secret),
            "partner_token": issue_bearer_token(partner_id, &state.jwt_secret)
        })),
    )
}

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
        .route("/", get(index_preview))
        .route("/brio-logo.png", get(brio_logo_png))
        .route("/health", get(health))
        .route("/api/v1/dev/bootstrap-couple", post(dev_bootstrap_couple))
        .route("/api/v1/onboarding/validate", post(validate_onboarding))
        .route("/api/v1/auth/register", post(auth_routes::register))
        .route("/api/v1/auth/login", post(auth_routes::login))
        .route("/api/v1/invites", post(invites::create_invite))
        .route("/api/v1/invites/accept", post(invites::accept_invite))
        .route(
            "/api/v1/links/{id}/permissions",
            put(links::update_permissions),
        )
        .route("/api/v1/links/{id}/pause", patch(links::set_pause_mode))
        .route("/api/v1/links/{id}", delete(links::revoke_link))
        .route("/api/v1/sync/push", post(sync::sync_push))
        .route("/api/v1/import/history", post(import_history::import_history))
        .route("/api/v1/couple/messages", post(couple_messages::send_message).get(couple_messages::inbox))
        .route("/api/v1/sync/pull", get(partner::sync_pull))
        .route("/api/v1/partner/summary", get(partner::partner_summary))
        .route("/api/v1/me", get(account::get_me).delete(account::delete_me))
        .route("/api/v1/me/export", get(account::export_me))
        .layer(DefaultBodyLimit::max(3 * 1024 * 1024))
        .with_state(state)
}
