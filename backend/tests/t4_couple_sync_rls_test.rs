use axum::{
    body::Body,
    http::{Request, StatusCode},
};
use brio_backend::{auth::issue_bearer_token, build_router, state::AppState};
use chrono::NaiveDate;
use http_body_util::BodyExt;
use sqlx::postgres::PgPoolOptions;
use tower::ServiceExt;
use uuid::Uuid;

const TEST_SECRET: &str = "test-hmac-secret-t4-brio-love-32chars";

async fn setup_test_app() -> (AppState, axum::Router) {
    let _ = dotenvy::from_filename("../.env");
    let db_url = std::env::var("DATABASE_URL")
        .unwrap_or_else(|_| "postgresql://brio:brio_dev_local@127.0.0.1:5439/brio_love".into());

    let pool = PgPoolOptions::new()
        .max_connections(5)
        .connect(&db_url)
        .await
        .expect("PostgreSQL local de teste deve estar online em 127.0.0.1:5439");

    sqlx::migrate!("./migrations")
        .run(&pool)
        .await
        .expect("Migrations devem aplicar sem erro");

    let state = AppState::new(pool, TEST_SECRET.to_string());
    let app = build_router(state.clone());
    (state, app)
}

async fn seed_user(pool: &sqlx::PgPool, role: &str) -> Uuid {
    let uid = Uuid::new_v4();
    let email = format!("test-{uid}@briolove.local");
    sqlx::query(
        "INSERT INTO public.users (id, nome, email, password_hash, nascimento, perfil) VALUES ($1, $2, $3, 'hash', $4, $5::public.user_role)",
    )
    .bind(uid)
    .bind(format!("User {role}"))
    .bind(email)
    .bind(NaiveDate::from_ymd_opt(1996, 5, 10).unwrap())
    .bind(role)
    .execute(pool)
    .await
    .expect("Seed de usuário de teste");
    uid
}

async fn cleanup_user(pool: &sqlx::PgPool, uid: Uuid) {
    let _ = sqlx::query("DELETE FROM public.users WHERE id = $1")
        .bind(uid)
        .execute(pool)
        .await;
}

async fn read_json(resp: axum::response::Response) -> serde_json::Value {
    let bytes = resp.into_body().collect().await.unwrap().to_bytes();
    serde_json::from_slice(&bytes).unwrap_or(serde_json::Value::Null)
}

#[tokio::test]
async fn t4_end_to_end_ca02_ca03_ca04_ca06_ca10_against_postgres_rls() {
    let (state, app) = setup_test_app().await;
    let titular_id = seed_user(&state.pool, "titular").await;
    let partner_id = seed_user(&state.pool, "parceiro").await;

    let titular_token = format!("Bearer {}", issue_bearer_token(titular_id, TEST_SECRET));
    let partner_token = format!("Bearer {}", issue_bearer_token(partner_id, TEST_SECRET));

    // 1. CA04: Titular envia registro diário via /sync/push duas vezes com mesmo mutation_id (idempotente)
    let log_id = Uuid::new_v4();
    let mut_id = Uuid::new_v4();
    let push_body = serde_json::json!({
        "mutations": [{
            "mutation_id": mut_id,
            "entity": "daily_logs",
            "entity_id": log_id,
            "operation": "upsert",
            "client_updated_at": "2026-12-08T21:00:00Z",
            "payload": {
                "data": "2026-12-08",
                "humor": ["sensivel"],
                "humor_intensidade": 4,
                "dores": { "colica": 6 },
                "vontades": ["espaco"]
            }
        }]
    });

    let r1 = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/sync/push")
                .header("authorization", &titular_token)
                .header("content-type", "application/json")
                .body(Body::from(push_body.to_string()))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(r1.status(), StatusCode::OK);
    let j1 = read_json(r1).await;
    assert_eq!(j1["applied"], 1);
    assert_eq!(j1["duplicates_ignored"], 0);

    // Reenvio idêntico -> 0 aplicadas, 1 duplicada ignorada
    let r2 = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/sync/push")
                .header("authorization", &titular_token)
                .header("content-type", "application/json")
                .body(Body::from(push_body.to_string()))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(r2.status(), StatusCode::OK);
    let j2 = read_json(r2).await;
    assert_eq!(j2["applied"], 0);
    assert_eq!(j2["duplicates_ignored"], 1);

    // 2. RF02 + CA02: Convite 24h -> Aceite -> Todas 6 permissões = false e zero vazamento em /partner/summary
    let inv_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/invites")
                .header("authorization", &titular_token)
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(inv_resp.status(), StatusCode::CREATED);
    let inv_json = read_json(inv_resp).await;
    let code = inv_json["code"].as_str().unwrap().to_string();

    let acc_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/invites/accept")
                .header("authorization", &partner_token)
                .header("content-type", "application/json")
                .body(Body::from(serde_json::json!({ "code": code }).to_string()))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(acc_resp.status(), StatusCode::CREATED);
    let acc_json = read_json(acc_resp).await;
    let link_id = acc_json["link_id"].as_str().unwrap().to_string();
    assert_eq!(acc_json["permissions"]["humor"], false);
    assert_eq!(acc_json["permissions"]["fases"], false);

    // Parceiro consulta /partner/summary antes de qualquer liberação -> data vazio (CA02)
    let sum_empty = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/partner/summary")
                .header("authorization", &partner_token)
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(sum_empty.status(), StatusCode::OK);
    let sum_empty_json = read_json(sum_empty).await;
    assert_eq!(sum_empty_json["data"], serde_json::json!({}));

    // 3. CA03 + RF04.1: Titular libera humor -> parceiro vê; titular revoga humor -> some e entra em revoked_categories
    let enable_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("PUT")
                .uri(format!("/api/v1/links/{link_id}/permissions"))
                .header("authorization", &titular_token)
                .header("content-type", "application/json")
                .body(Body::from(r#"{"humor": true}"#))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(enable_resp.status(), StatusCode::OK);

    let sum_with_humor = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/partner/summary")
                .header("authorization", &partner_token)
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    let sum_with_humor_json = read_json(sum_with_humor).await;
    assert_eq!(sum_with_humor_json["data"]["daily_logs"][0]["humor"][0], "sensivel");
    // Dores (sintomas=false) não pode vazar!
    assert!(sum_with_humor_json["data"]["daily_logs"][0].get("dores").is_none());

    // Modo Pausa (RF04.1) bloqueia tudo temporariamente
    let pause_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("PATCH")
                .uri(format!("/api/v1/links/{link_id}/pause"))
                .header("authorization", &titular_token)
                .header("content-type", "application/json")
                .body(Body::from(r#"{"paused": true}"#))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(pause_resp.status(), StatusCode::OK);

    let sum_paused = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/partner/summary")
                .header("authorization", &partner_token)
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    let sum_paused_json = read_json(sum_paused).await;
    assert_eq!(sum_paused_json["paused"], true);
    assert_eq!(sum_paused_json["data"], serde_json::json!({}));

    // Despausa e revoga humor (CA03)
    let _ = app
        .clone()
        .oneshot(
            Request::builder()
                .method("PATCH")
                .uri(format!("/api/v1/links/{link_id}/pause"))
                .header("authorization", &titular_token)
                .header("content-type", "application/json")
                .body(Body::from(r#"{"paused": false}"#))
                .unwrap(),
        )
        .await
        .unwrap();

    let revoke_humor = app
        .clone()
        .oneshot(
            Request::builder()
                .method("PUT")
                .uri(format!("/api/v1/links/{link_id}/permissions"))
                .header("authorization", &titular_token)
                .header("content-type", "application/json")
                .body(Body::from(r#"{"humor": false}"#))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(revoke_humor.status(), StatusCode::OK);
    let revoke_json = read_json(revoke_humor).await;
    assert_eq!(revoke_json["partner_notified"], false);

    let pull_after_revoke = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/sync/pull")
                .header("authorization", &partner_token)
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    let pull_json = read_json(pull_after_revoke).await;
    assert_eq!(pull_json["data"], serde_json::json!({}));
    assert!(
        pull_json["revoked_categories"]
            .as_array()
            .unwrap()
            .iter()
            .any(|v| v == "humor")
    );

    // 4. CA06 anti-BOLA: Parceiro tenta gravar orgasmo com user_id da titular -> 403 Forbidden
    let event_id = Uuid::new_v4();
    let ev_push = serde_json::json!({
        "mutations": [{
            "mutation_id": Uuid::new_v4(),
            "entity": "intimacy_events",
            "entity_id": event_id,
            "operation": "upsert",
            "client_updated_at": "2026-12-08T21:30:00Z",
            "payload": { "data": "2026-12-08", "preservativo": "sim" }
        }]
    });
    let ev_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/sync/push")
                .header("authorization", &titular_token)
                .header("content-type", "application/json")
                .body(Body::from(ev_push.to_string()))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(ev_resp.status(), StatusCode::OK);

    let bola_attempt = serde_json::json!({
        "mutations": [{
            "mutation_id": Uuid::new_v4(),
            "entity": "intimacy_participants",
            "entity_id": Uuid::new_v4(),
            "operation": "upsert",
            "client_updated_at": "2026-12-08T21:31:00Z",
            "payload": {
                "event_id": event_id,
                "user_id": titular_id,
                "orgasmo": "sim",
                "quantidade": 2
            }
        }]
    });
    let bola_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("POST")
                .uri("/api/v1/sync/push")
                .header("authorization", &partner_token)
                .header("content-type", "application/json")
                .body(Body::from(bola_attempt.to_string()))
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(bola_resp.status(), StatusCode::FORBIDDEN);

    // 4.5. US09 / LGPD Portabilidade: GET /api/v1/me/export retorna dados da titular
    let export_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("GET")
                .uri("/api/v1/me/export")
                .header("authorization", &titular_token)
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(export_resp.status(), StatusCode::OK);
    let export_json = read_json(export_resp).await;
    assert_eq!(export_json["lgpd_portability_version"], "1.0.0");
    assert_eq!(export_json["daily_logs"].as_array().unwrap().len(), 1);
    assert_eq!(export_json["intimacy_events"].as_array().unwrap().len(), 1);

    // 5. CA10 LGPD: DELETE /api/v1/me remove definitivamente titular, dados e vínculo
    let del_resp = app
        .clone()
        .oneshot(
            Request::builder()
                .method("DELETE")
                .uri("/api/v1/me")
                .header("authorization", &titular_token)
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(del_resp.status(), StatusCode::NO_CONTENT);

    let remaining_users: i64 = sqlx::query_scalar("SELECT COUNT(*) FROM public.users WHERE id = $1")
        .bind(titular_id)
        .fetch_one(&state.pool)
        .await
        .unwrap();
    let remaining_logs: i64 =
        sqlx::query_scalar("SELECT COUNT(*) FROM public.daily_logs WHERE owner_id = $1")
            .bind(titular_id)
            .fetch_one(&state.pool)
            .await
            .unwrap();
    assert_eq!(remaining_users, 0);
    assert_eq!(remaining_logs, 0);

    cleanup_user(&state.pool, partner_id).await;
}
