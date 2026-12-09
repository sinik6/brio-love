use axum::{
    body::Body,
    http::{Request, StatusCode, header},
};
use brio_backend::{auth::issue_bearer_token_with_ttl, build_router, state::AppState};
use http_body_util::BodyExt;
use sqlx::postgres::PgPoolOptions;
use tower::ServiceExt;
use uuid::Uuid;

const TEST_SECRET: &str = "test-jwt-secret-t9-production-32chars";

async fn setup_test_app() -> (AppState, axum::Router) {
    let _ = dotenvy::from_filename("../.env");
    let db_url = std::env::var("DATABASE_URL")
        .unwrap_or_else(|_| "postgresql://brio:brio_dev_local@127.0.0.1:5439/brio_love".into());

    let pool = PgPoolOptions::new()
        .max_connections(5)
        .connect(&db_url)
        .await
        .expect("PostgreSQL 17 deve estar online em 127.0.0.1:5439");

    sqlx::migrate!("./migrations")
        .run(&pool)
        .await
        .expect("Migrations devem aplicar sem erro");

    let state = AppState::new(pool, TEST_SECRET.to_string());
    let app = build_router(state.clone());
    (state, app)
}

async fn read_bytes(resp: axum::response::Response) -> Vec<u8> {
    resp.into_body().collect().await.unwrap().to_bytes().to_vec()
}

async fn read_json(resp: axum::response::Response) -> serde_json::Value {
    let bytes = read_bytes(resp).await;
    serde_json::from_slice(&bytes).unwrap_or(serde_json::Value::Null)
}

#[tokio::test]
async fn t9_argon2_register_login_expired_jwt_ratelimit_429_and_clinical_pdf() {
    let (state, app) = setup_test_app().await;
    let unique_email = format!("ana.prod.{}@briolove.local", Uuid::new_v4());
    let password = "SenhaForte#2026!";

    // 1. AC-T9-01: Register com Argon2id + 18+ + Consentimento LGPD Art. 11
    let reg_body = serde_json::json!({
        "nome": "Ana Produção",
        "email": unique_email,
        "password": password,
        "birth_date": "1996-05-10",
        "perfil": "titular",
        "lgpd_consent_accepted": true
    });

    let reg_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/auth/register")
                .header("content-type", "application/json")
                .body(Body::from(reg_body.to_string()))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(reg_resp.status(), StatusCode::CREATED);
    let reg_json = read_json(reg_resp).await;
    let user_id = Uuid::parse_str(reg_json["user"]["id"].as_str().unwrap()).unwrap();

    // Confirma que o hash salvo no Postgres é Argon2id ($argon2id$) e que o consentimento LGPD foi gravado
    let stored_hash: String =
        sqlx::query_scalar("SELECT password_hash FROM public.users WHERE id = $1")
            .bind(user_id)
            .fetch_one(&state.pool)
            .await
            .unwrap();
    assert!(stored_hash.starts_with("$argon2id$"));

    let consent_count: i64 =
        sqlx::query_scalar("SELECT COUNT(*) FROM public.consents WHERE user_id = $1")
            .bind(user_id)
            .fetch_one(&state.pool)
            .await
            .unwrap();
    assert_eq!(consent_count, 1);

    // Login com senha correta -> retorna JWT RFC 7519 válido
    let login_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/auth/login")
                .header("content-type", "application/json")
                .body(Body::from(
                    serde_json::json!({ "email": unique_email, "password": password }).to_string(),
                ))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(login_resp.status(), StatusCode::OK);
    let login_json = read_json(login_resp).await;
    let jwt = login_json["access_token"].as_str().unwrap().to_string();
    assert_eq!(jwt.split('.').count(), 3); // Header.Payload.Signature RFC 7519

    // GET /api/v1/me com JWT válido -> 200 OK
    let me_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/me")
                .header("authorization", format!("Bearer {jwt}"))
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(me_resp.status(), StatusCode::OK);

    // Token JWT expirado -> 401 Unauthorized
    let expired_jwt = issue_bearer_token_with_ttl(user_id, TEST_SECRET, -120);
    let expired_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/me")
                .header("authorization", format!("Bearer {expired_jwt}"))
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(expired_resp.status(), StatusCode::UNAUTHORIZED);

    // 2. AC-T9-02: Rate Limit anti-brute-force (5 falhas = 401, 6ª tentativa = 429 Too Many Requests)
    for _ in 0..5 {
        let bad = app
            .clone()
            .oneshot(
                Request::builder()
                    .method("POST")
                    .uri("/api/v1/auth/login")
                    .header("content-type", "application/json")
                    .body(Body::from(
                        serde_json::json!({ "email": unique_email, "password": "wrong-password" })
                            .to_string(),
                    ))
                    .unwrap(),
            )
            .await
            .unwrap();
        assert_eq!(bad.status(), StatusCode::UNAUTHORIZED);
    }

    let rate_limited = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/auth/login")
                .header("content-type", "application/json")
                .body(Body::from(
                    serde_json::json!({ "email": unique_email, "password": "wrong-password" })
                        .to_string(),
                ))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(rate_limited.status(), StatusCode::TOO_MANY_REQUESTS);

    // 3. AC-T9-03: Sincroniza ciclo + exame laboratorial + nota privada e baixa PDF clínico (%PDF-1.4)
    let sync_payload = serde_json::json!({
        "mutations": [
            {
                "mutation_id": Uuid::new_v4(),
                "entity": "cycles",
                "entity_id": Uuid::new_v4(),
                "operation": "upsert",
                "client_updated_at": "2026-12-09T02:00:00Z",
                "payload": { "inicio": "2026-12-01", "fim": "2026-12-05" }
            },
            {
                "mutation_id": Uuid::new_v4(),
                "entity": "lab_results",
                "entity_id": Uuid::new_v4(),
                "operation": "upsert",
                "client_updated_at": "2026-12-09T02:01:00Z",
                "payload": {
                    "hormonio": "Progesterona",
                    "valor": 12.4,
                    "unidade": "ng/mL",
                    "referencia": "Fase lutea: 1.8 - 23.9",
                    "data": "2026-12-08"
                }
            },
            {
                "mutation_id": Uuid::new_v4(),
                "entity": "private_notes",
                "entity_id": Uuid::new_v4(),
                "operation": "upsert",
                "client_updated_at": "2026-12-09T02:02:00Z",
                "payload": {
                    "data": "2026-12-08",
                    "texto": "Nota privada cifrada",
                    "compartilhada": false
                }
            }
        ]
    });

    let push_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/sync/push")
                .header("authorization", format!("Bearer {jwt}"))
                .header("content-type", "application/json")
                .body(Body::from(sync_payload.to_string()))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(push_resp.status(), StatusCode::OK);

    let pdf_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/me/export?format=pdf")
                .header("authorization", format!("Bearer {jwt}"))
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(pdf_resp.status(), StatusCode::OK);
    assert_eq!(
        pdf_resp.headers().get(header::CONTENT_TYPE).unwrap(),
        "application/pdf"
    );
    let pdf_bytes = read_bytes(pdf_resp).await;
    assert!(pdf_bytes.starts_with(b"%PDF-1.4\n"));
    assert!(pdf_bytes.ends_with(b"%%EOF\n"));
    let pdf_str = String::from_utf8_lossy(&pdf_bytes);
    assert!(pdf_str.contains("Progesterona"));

    // Limpa conta via DELETE /api/v1/me
    let del = app
        .clone()
        .oneshot(
            Request::builder()
                .method("DELETE")
                .uri("/api/v1/me")
                .header("authorization", format!("Bearer {jwt}"))
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(del.status(), StatusCode::NO_CONTENT);
}
