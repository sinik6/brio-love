//! T11 — POST /api/v1/import/history (SPEC §3.2, AC-04).
//! Testes sem dependência de banco (401/400/422) usam um pool lazy (nunca conecta).
//! Testes com banco usam DATABASE_URL (ou o Postgres local padrão) e são pulados se offline.

use axum::{
    body::Body,
    http::{Request, StatusCode},
};
use brio_backend::{auth::issue_bearer_token, build_router, state::AppState};
use chrono::{Duration, NaiveDate, Utc};
use http_body_util::BodyExt;
use sqlx::postgres::PgPoolOptions;
use tower::ServiceExt;
use uuid::Uuid;

const TEST_SECRET: &str = "test-hmac-secret-t11-brio-love-32chars";

fn db_url() -> String {
    let _ = dotenvy::from_filename("../.env");
    std::env::var("DATABASE_URL")
        .unwrap_or_else(|_| "postgresql://brio:brio_dev_local@127.0.0.1:5439/brio_love".into())
}

/// App sem banco: pool lazy apontando para endereço inválido (falha se tocado).
fn offline_app() -> axum::Router {
    let pool = PgPoolOptions::new()
        .acquire_timeout(std::time::Duration::from_millis(200))
        .connect_lazy("postgresql://nobody:nothing@127.0.0.1:1/none")
        .unwrap();
    build_router(AppState::new(pool, TEST_SECRET.to_string()))
}

async fn db_app() -> Option<(AppState, axum::Router)> {
    let pool = match PgPoolOptions::new()
        .max_connections(5)
        .acquire_timeout(std::time::Duration::from_secs(3))
        .connect(&db_url())
        .await
    {
        Ok(p) => p,
        Err(_) => {
            eprintln!("SKIP: PostgreSQL indisponível");
            return None;
        }
    };
    sqlx::migrate!("./migrations").run(&pool).await.expect("migrations");
    let state = AppState::new(pool, TEST_SECRET.to_string());
    let app = build_router(state.clone());
    Some((state, app))
}

async fn seed_user(pool: &sqlx::PgPool, role: &str) -> Uuid {
    let uid = Uuid::new_v4();
    sqlx::query(
        "INSERT INTO public.users (id, nome, email, password_hash, nascimento, perfil) VALUES ($1, $2, $3, 'hash', $4, $5::public.user_role)",
    )
    .bind(uid)
    .bind(format!("User {role}"))
    .bind(format!("t11-{uid}@briolove.local"))
    .bind(NaiveDate::from_ymd_opt(1996, 5, 10).unwrap())
    .bind(role)
    .execute(pool)
    .await
    .expect("seed");
    uid
}

async fn cleanup_user(pool: &sqlx::PgPool, uid: Uuid) {
    let _ = sqlx::query("DELETE FROM public.users WHERE id = $1").bind(uid).execute(pool).await;
}

async fn count_rows(pool: &sqlx::PgPool, uid: Uuid) -> i64 {
    let row: (i64,) = sqlx::query_as(
        "SELECT (SELECT count(*) FROM public.cycles WHERE owner_id = $1)
              + (SELECT count(*) FROM public.daily_logs WHERE owner_id = $1)
              + (SELECT count(*) FROM public.intimacy_events WHERE owner_id = $1)",
    )
    .bind(uid)
    .fetch_one(pool)
    .await
    .unwrap();
    row.0
}

fn valid_payload() -> serde_json::Value {
    let d = |n: i64| (Utc::now().date_naive() - Duration::days(n)).to_string();
    serde_json::json!({
        "source_format": "FLO_JSON",
        "merge_policy": "SKIP_EXISTING",
        "cycles": [{ "start_date": d(40), "end_date": d(36), "flow_level": "MEDIO" }],
        "daily_logs": [{ "date": d(40), "moods": ["sensivel"], "sensations": ["colica"], "desire": "BAIXO" }],
        "intimacy_events": [{ "date": d(28), "condom": "NAO_INFORMAR", "self_orgasm_count": 3 }]
    })
}

fn req(token: Option<&str>, key: Option<&str>, body: String) -> Request<Body> {
    let mut b = Request::builder()
        .method("POST")
        .uri("/api/v1/import/history")
        .header("content-type", "application/json");
    if let Some(t) = token {
        b = b.header("authorization", format!("Bearer {t}"));
    }
    if let Some(k) = key {
        b = b.header("idempotency-key", k);
    }
    b.body(Body::from(body)).unwrap()
}

async fn read_json(resp: axum::response::Response) -> serde_json::Value {
    let bytes = resp.into_body().collect().await.unwrap().to_bytes();
    serde_json::from_slice(&bytes).unwrap_or(serde_json::Value::Null)
}

// ---------- Sem banco ----------

#[tokio::test]
async fn t11_401_without_or_with_invalid_token() {
    let app = offline_app();
    let key = Uuid::new_v4().to_string();
    let r = app.clone().oneshot(req(None, Some(&key), valid_payload().to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::UNAUTHORIZED);
    let r = app.oneshot(req(Some("garbage"), Some(&key), valid_payload().to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::UNAUTHORIZED);
}

#[tokio::test]
async fn t11_400_missing_idempotency_key() {
    let tok = issue_bearer_token(Uuid::new_v4(), TEST_SECRET);
    let r = offline_app().oneshot(req(Some(&tok), None, valid_payload().to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::BAD_REQUEST);
}

#[tokio::test]
async fn t11_400_unknown_format_or_malformed() {
    let tok = issue_bearer_token(Uuid::new_v4(), TEST_SECRET);
    let key = Uuid::new_v4().to_string();
    let mut p = valid_payload();
    p["source_format"] = "PDF".into();
    let r = offline_app().oneshot(req(Some(&tok), Some(&key), p.to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::BAD_REQUEST);
    let r = offline_app().oneshot(req(Some(&tok), Some(&key), "{not json".into())).await.unwrap();
    assert_eq!(r.status(), StatusCode::BAD_REQUEST);
}

#[tokio::test]
async fn t11_422_future_dates_and_inverted_cycle() {
    let tok = issue_bearer_token(Uuid::new_v4(), TEST_SECRET);
    let tomorrow = (Utc::now().date_naive() + Duration::days(1)).to_string();
    let mut p = valid_payload();
    p["daily_logs"][0]["date"] = tomorrow.clone().into();
    let r = offline_app().oneshot(req(Some(&tok), Some(&Uuid::new_v4().to_string()), p.to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::UNPROCESSABLE_ENTITY);

    let mut p = valid_payload();
    p["cycles"][0]["end_date"] = (Utc::now().date_naive() - Duration::days(50)).to_string().into();
    let r = offline_app().oneshot(req(Some(&tok), Some(&Uuid::new_v4().to_string()), p.to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::UNPROCESSABLE_ENTITY);
}

// ---------- Com banco (AC-04 persistência) ----------

#[tokio::test]
async fn t11_ac04_partner_forbidden_and_future_dates_persist_nothing() {
    let Some((state, app)) = db_app().await else { return };
    let titular = seed_user(&state.pool, "titular").await;
    let partner = seed_user(&state.pool, "parceiro").await;

    let ptok = issue_bearer_token(partner, TEST_SECRET);
    let r = app.clone().oneshot(req(Some(&ptok), Some(&Uuid::new_v4().to_string()), valid_payload().to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::FORBIDDEN);
    assert_eq!(count_rows(&state.pool, partner).await, 0);

    let ttok = issue_bearer_token(titular, TEST_SECRET);
    let mut p = valid_payload();
    p["intimacy_events"][0]["date"] = (Utc::now().date_naive() + Duration::days(3)).to_string().into();
    let r = app.clone().oneshot(req(Some(&ttok), Some(&Uuid::new_v4().to_string()), p.to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::UNPROCESSABLE_ENTITY);
    assert_eq!(count_rows(&state.pool, titular).await, 0, "nenhuma linha deve ser gravada");

    cleanup_user(&state.pool, titular).await;
    cleanup_user(&state.pool, partner).await;
}

#[tokio::test]
async fn t11_import_idempotent_replay_and_409_on_divergent_payload() {
    let Some((state, app)) = db_app().await else { return };
    let titular = seed_user(&state.pool, "titular").await;
    let tok = issue_bearer_token(titular, TEST_SECRET);
    let key = Uuid::new_v4().to_string();
    let body = valid_payload().to_string();

    let r = app.clone().oneshot(req(Some(&tok), Some(&key), body.clone())).await.unwrap();
    assert_eq!(r.status(), StatusCode::OK);
    let first = read_json(r).await;
    assert_eq!(first["imported_cycles"], 1);
    assert_eq!(first["imported_logs"], 1);
    assert_eq!(first["imported_intimacy"], 1);
    assert_eq!(first["skipped_dates"], 0);
    assert_eq!(count_rows(&state.pool, titular).await, 3);

    // Replay idêntico: mesma resposta, nada duplicado.
    let r = app.clone().oneshot(req(Some(&tok), Some(&key), body.clone())).await.unwrap();
    assert_eq!(r.status(), StatusCode::OK);
    assert_eq!(read_json(r).await, first);
    assert_eq!(count_rows(&state.pool, titular).await, 3);

    // Mesma chave, payload divergente: 409.
    let mut p = valid_payload();
    p["merge_policy"] = "OVERWRITE_EXISTING".into();
    let r = app.clone().oneshot(req(Some(&tok), Some(&key), p.to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::CONFLICT);

    // Nova chave, mesmo conteúdo, SKIP_EXISTING: tudo pulado, sem duplicar.
    let r = app.clone().oneshot(req(Some(&tok), Some(&Uuid::new_v4().to_string()), body)).await.unwrap();
    assert_eq!(r.status(), StatusCode::OK);
    let j = read_json(r).await;
    assert_eq!(j["imported_cycles"], 0);
    assert_eq!(j["skipped_dates"], 3);
    assert_eq!(count_rows(&state.pool, titular).await, 3);

    // OVERWRITE_EXISTING com nova chave: regrava sem duplicar.
    let r = app.clone().oneshot(req(Some(&tok), Some(&Uuid::new_v4().to_string()), p.to_string())).await.unwrap();
    assert_eq!(r.status(), StatusCode::OK);
    let j = read_json(r).await;
    assert_eq!(j["imported_logs"], 1);
    assert_eq!(j["skipped_dates"], 0);
    assert_eq!(count_rows(&state.pool, titular).await, 3);

    cleanup_user(&state.pool, titular).await;
}
