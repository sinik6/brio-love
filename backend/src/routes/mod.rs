use axum::{
    Json, Router,
    http::StatusCode,
    response::IntoResponse,
    routing::{get, post},
};
use chrono::{NaiveDate, Utc};
use serde::{Deserialize, Serialize};

use crate::domain::{
    age_gate::is_adult,
    lgpd::{CONSENT_SCOPE_HEALTH_SEXUAL, CURRENT_CONSENT_VERSION, default_share_permissions},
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

pub fn api_router() -> Router {
    Router::new()
        .route("/health", get(health))
        .route(
            "/api/v1/onboarding/validate",
            post(validate_onboarding),
        )
}

#[cfg(test)]
mod tests {
    use super::*;
    use axum::body::Body;
    use axum::http::Request;
    use http_body_util::BodyExt;
    use tower::ServiceExt;

    #[tokio::test]
    async fn health_endpoint_returns_ok() {
        let app = api_router();
        let response = app
            .oneshot(Request::builder().uri("/health").body(Body::empty()).unwrap())
            .await
            .unwrap();

        assert_eq!(response.status(), StatusCode::OK);
        let body = response.into_body().collect().await.unwrap().to_bytes();
        let json: serde_json::Value = serde_json::from_slice(&body).unwrap();
        assert_eq!(json["status"], "ok");
        assert_eq!(json["discreet_mode_default"], true);
    }

    #[tokio::test]
    async fn onboarding_blocks_underage_user() {
        let app = api_router();
        let req = Request::builder()
            .method("POST")
            .uri("/api/v1/onboarding/validate")
            .header("content-type", "application/json")
            .body(Body::from(
                r#"{"birth_date":"2012-05-01","lgpd_consent_accepted":true}"#,
            ))
            .unwrap();

        let response = app.oneshot(req).await.unwrap();
        assert_eq!(response.status(), StatusCode::FORBIDDEN);
    }

    #[tokio::test]
    async fn onboarding_requires_lgpd_consent() {
        let app = api_router();
        let req = Request::builder()
            .method("POST")
            .uri("/api/v1/onboarding/validate")
            .header("content-type", "application/json")
            .body(Body::from(
                r#"{"birth_date":"1998-05-01","lgpd_consent_accepted":false}"#,
            ))
            .unwrap();

        let response = app.oneshot(req).await.unwrap();
        assert_eq!(response.status(), StatusCode::UNPROCESSABLE_ENTITY);
    }

    #[tokio::test]
    async fn onboarding_accepts_adult_with_lgpd_consent() {
        let app = api_router();
        let req = Request::builder()
            .method("POST")
            .uri("/api/v1/onboarding/validate")
            .header("content-type", "application/json")
            .body(Body::from(
                r#"{"birth_date":"1998-05-01","lgpd_consent_accepted":true}"#,
            ))
            .unwrap();

        let response = app.oneshot(req).await.unwrap();
        assert_eq!(response.status(), StatusCode::OK);
        let body = response.into_body().collect().await.unwrap().to_bytes();
        let json: serde_json::Value = serde_json::from_slice(&body).unwrap();
        assert_eq!(json["eligible"], true);
        assert_eq!(json["default_permissions"]["humor"], false);
        assert_eq!(json["default_permissions"]["relacoes"], false);
    }
}
