use axum::{
    body::Body,
    http::{Request, StatusCode},
};
use brio_backend::{auth::issue_bearer_token, build_router, state::AppState};
use chrono::NaiveDate;
use http_body_util::BodyExt;
use sqlx::{PgPool, postgres::PgPoolOptions};
use tower::ServiceExt;
use uuid::Uuid;

const SECRET: &str = "test-secret-t16-couple-messages-32chars";

fn app() -> axum::Router {
    let pool = PgPoolOptions::new()
        .connect_lazy("postgresql://nobody:none@127.0.0.1:1/nope")
        .unwrap();
    build_router(AppState::new(pool, SECRET.to_owned()))
}

fn req(token: Option<String>, payload: &str) -> Request<Body> {
    let mut builder = Request::builder()
        .method("POST")
        .uri("/api/v1/couple/messages")
        .header("content-type", "application/json");
    if let Some(token) = token {
        builder = builder.header("authorization", format!("Bearer {token}"));
    }
    builder.body(Body::from(payload.to_owned())).unwrap()
}

#[tokio::test]
async fn t16_rejects_missing_auth_and_unknown_preset() {
    let app = app();
    let body = serde_json::json!({"id": Uuid::new_v4(), "kind":"nudge", "preset_id":"free_text"})
        .to_string();
    let response = app.clone().oneshot(req(None, &body)).await.unwrap();
    assert_eq!(response.status(), StatusCode::UNAUTHORIZED);
    let token = issue_bearer_token(Uuid::new_v4(), SECRET);
    let response = app.oneshot(req(Some(token), &body)).await.unwrap();
    assert_eq!(response.status(), StatusCode::UNPROCESSABLE_ENTITY);
}

#[tokio::test]
async fn t16_rejects_invalid_photo_payload_before_database_access() {
    let token = issue_bearer_token(Uuid::new_v4(), SECRET);
    let body = serde_json::json!({"id":Uuid::new_v4(),"kind":"photo","photo_data":"not-an-image"})
        .to_string();
    let response = app().oneshot(req(Some(token), &body)).await.unwrap();
    assert_eq!(response.status(), StatusCode::UNPROCESSABLE_ENTITY);
    let _ = response.into_body().collect().await.unwrap();
}

async fn database() -> Option<PgPool> {
    let _ = dotenvy::from_filename("../.env");
    let url = std::env::var("DATABASE_URL")
        .unwrap_or_else(|_| "postgresql://brio:brio_dev_local@127.0.0.1:5439/brio_love".into());
    let pool = match PgPoolOptions::new().max_connections(3).connect(&url).await {
        Ok(pool) => pool,
        Err(error) => {
            eprintln!("SKIP: PostgreSQL indisponível: {error}");
            return None;
        }
    };
    if let Err(error) = sqlx::migrate!("./migrations").run(&pool).await {
        eprintln!("SKIP: migrations indisponíveis: {error}");
        return None;
    }
    Some(pool)
}

#[tokio::test]
async fn t16_couple_nudge_is_persisted_and_visible_only_to_members() {
    let Some(pool) = database().await else {
        eprintln!("SKIP: PostgreSQL indisponível");
        return;
    };
    let owner = Uuid::new_v4();
    let partner = Uuid::new_v4();
    let link = Uuid::new_v4();
    for (id, role) in [(owner, "titular"), (partner, "parceiro")] {
        sqlx::query("INSERT INTO public.users (id,nome,email,password_hash,nascimento,perfil) VALUES ($1,$2,$3,'hash',$4,$5::public.user_role)")
            .bind(id).bind("Teste").bind(format!("t16-{id}@briolove.local")).bind(NaiveDate::from_ymd_opt(1996,5,10).unwrap()).bind(role).execute(&pool).await.unwrap();
    }
    sqlx::query("INSERT INTO public.couple_links (id,owner_id,partner_id) VALUES ($1,$2,$3)")
        .bind(link)
        .bind(owner)
        .bind(partner)
        .execute(&pool)
        .await
        .unwrap();
    let app = build_router(AppState::new(pool.clone(), SECRET.to_owned()));
    let message_id = Uuid::new_v4();
    let payload =
        serde_json::json!({"id":message_id,"kind":"nudge","preset_id":"beijo"}).to_string();
    let token = issue_bearer_token(owner, SECRET);
    let sent = app
        .clone()
        .oneshot(req(Some(token), &payload))
        .await
        .unwrap();
    assert_eq!(sent.status(), StatusCode::CREATED);

    let photo_id = Uuid::new_v4();
    let photo_payload = serde_json::json!({
        "id": photo_id,
        "kind": "photo",
        "photo_data": "data:image/jpeg;base64,/9j/AA=="
    })
    .to_string();
    let sent_photo = app
        .clone()
        .oneshot(req(Some(issue_bearer_token(owner, SECRET)), &photo_payload))
        .await
        .unwrap();
    assert_eq!(sent_photo.status(), StatusCode::CREATED);

    let partner_token = issue_bearer_token(partner, SECRET);
    let inbox = app
        .clone()
        .oneshot(
            Request::builder()
                .uri("/api/v1/couple/messages")
                .header("authorization", format!("Bearer {partner_token}"))
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    assert_eq!(inbox.status(), StatusCode::OK);
    let body = inbox.into_body().collect().await.unwrap().to_bytes();
    let json: serde_json::Value = serde_json::from_slice(&body).unwrap();
    let messages = json["messages"].as_array().unwrap();
    assert_eq!(messages.len(), 2);
    assert!(
        messages
            .iter()
            .any(|message| message["id"] == message_id.to_string()
                && message["preset_id"] == "beijo")
    );
    assert!(
        messages
            .iter()
            .any(|message| message["id"] == photo_id.to_string() && message["kind"] == "photo")
    );

    let outsider = Uuid::new_v4();
    sqlx::query("INSERT INTO public.users (id,nome,email,password_hash,nascimento,perfil) VALUES ($1,'Outro',$2,'hash',$3,'titular'::public.user_role)")
        .bind(outsider).bind(format!("t16-{outsider}@briolove.local")).bind(NaiveDate::from_ymd_opt(1996,5,10).unwrap()).execute(&pool).await.unwrap();
    let outsider_token = issue_bearer_token(outsider, SECRET);
    let outsider_inbox = app
        .clone()
        .oneshot(
            Request::builder()
                .uri("/api/v1/couple/messages")
                .header("authorization", format!("Bearer {outsider_token}"))
                .body(Body::empty())
                .unwrap(),
        )
        .await
        .unwrap();
    let outsider_body = outsider_inbox
        .into_body()
        .collect()
        .await
        .unwrap()
        .to_bytes();
    let outsider_json: serde_json::Value = serde_json::from_slice(&outsider_body).unwrap();
    assert_eq!(outsider_json["messages"].as_array().unwrap().len(), 0);

    sqlx::query("UPDATE public.couple_links SET paused_at = now() WHERE id = $1")
        .bind(link)
        .execute(&pool)
        .await
        .unwrap();
    let paused_attempt = app
        .clone()
        .oneshot(req(
            Some(issue_bearer_token(owner, SECRET)),
            &serde_json::json!({"id":Uuid::new_v4(),"kind":"nudge","preset_id":"sinal"})
                .to_string(),
        ))
        .await
        .unwrap();
    assert_eq!(paused_attempt.status(), StatusCode::CONFLICT);

    sqlx::query("DELETE FROM public.users WHERE id IN ($1,$2,$3)")
        .bind(owner)
        .bind(partner)
        .bind(outsider)
        .execute(&pool)
        .await
        .unwrap();
}
