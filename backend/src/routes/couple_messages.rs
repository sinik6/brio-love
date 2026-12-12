use axum::{
    Json,
    body::Bytes,
    extract::{Query, State},
    http::StatusCode,
    response::{IntoResponse, Response},
};
use base64::{Engine as _, engine::general_purpose::STANDARD};
use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use sqlx::Row;
use uuid::Uuid;

use crate::{auth::AuthUser, state::AppState};

const MAX_BODY: usize = 3 * 1024 * 1024;
const PRESETS: [&str; 8] = [
    "chamego", "convite", "saudade", "pausa", "beijo", "calma", "surpresa", "sinal",
];

fn error(status: StatusCode, code: &'static str) -> Response {
    (status, Json(serde_json::json!({"code": code}))).into_response()
}

#[derive(Deserialize)]
#[serde(deny_unknown_fields)]
struct SendMessage {
    id: Uuid,
    kind: String,
    preset_id: Option<String>,
    photo_data: Option<String>,
}

pub async fn send_message(
    AuthUser(sender): AuthUser,
    State(state): State<AppState>,
    body: Bytes,
) -> Response {
    let rate_key = sender.to_string();
    if !state.couple_message_limiter.is_allowed(&rate_key) {
        return error(StatusCode::TOO_MANY_REQUESTS, "MESSAGE_RATE_LIMIT");
    }
    state.couple_message_limiter.record_failure(&rate_key);
    if body.len() > MAX_BODY {
        return error(StatusCode::PAYLOAD_TOO_LARGE, "PAYLOAD_TOO_LARGE");
    }
    let Ok(input) = serde_json::from_slice::<SendMessage>(&body) else {
        return error(StatusCode::BAD_REQUEST, "INVALID_BODY");
    };
    let valid = match input.kind.as_str() {
        "nudge" => {
            input
                .preset_id
                .as_deref()
                .is_some_and(|id| PRESETS.contains(&id))
                && input.photo_data.is_none()
        }
        "photo" => {
            input.preset_id.is_none()
                && input.photo_data.as_ref().is_some_and(|data| {
                    data.strip_prefix("data:image/jpeg;base64,")
                        .filter(|encoded| encoded.len() < MAX_BODY)
                        .and_then(|encoded| STANDARD.decode(encoded).ok())
                        .is_some_and(|bytes| {
                            bytes.len() <= 2_000_000 && bytes.starts_with(&[0xFF, 0xD8, 0xFF])
                        })
                })
        }
        _ => false,
    };
    if !valid {
        return error(StatusCode::UNPROCESSABLE_ENTITY, "INVALID_MESSAGE");
    }

    let mut tx = match state.begin_rls_tx(sender).await {
        Ok(tx) => tx,
        Err(_) => return error(StatusCode::INTERNAL_SERVER_ERROR, "DB_ERROR"),
    };
    let row = sqlx::query(
        "SELECT id, CASE WHEN owner_id = $1 THEN partner_id ELSE owner_id END AS recipient_id FROM public.couple_links WHERE status = 'active' AND deleted_at IS NULL AND paused_at IS NULL AND (owner_id = $1 OR partner_id = $1) LIMIT 1 FOR UPDATE",
    ).bind(sender).fetch_optional(&mut *tx).await;
    let Ok(Some(row)) = row else {
        return error(StatusCode::CONFLICT, "NO_ACTIVE_LINK");
    };
    let id = input.id;
    let link: Uuid = row.get("id");
    let recipient: Uuid = row.get("recipient_id");
    let inserted = sqlx::query("INSERT INTO public.couple_messages (id, link_id, sender_id, recipient_id, kind, preset_id, photo_data) VALUES ($1,$2,$3,$4,$5,$6,$7) ON CONFLICT (id) DO NOTHING")
        .bind(id).bind(link).bind(sender).bind(recipient).bind(&input.kind).bind(input.preset_id).bind(input.photo_data).execute(&mut *tx).await;
    if inserted.is_err() || tx.commit().await.is_err() {
        return error(StatusCode::INTERNAL_SERVER_ERROR, "DB_ERROR");
    }
    (
        StatusCode::CREATED,
        Json(serde_json::json!({"id": id, "created_at": Utc::now()})),
    )
        .into_response()
}

#[derive(Deserialize)]
pub struct InboxQuery {
    after: Option<DateTime<Utc>>,
}

#[derive(Serialize)]
struct MessageOut {
    id: Uuid,
    sender_id: Uuid,
    kind: String,
    preset_id: Option<String>,
    photo_data: Option<String>,
    created_at: DateTime<Utc>,
    unread: bool,
}

pub async fn inbox(
    AuthUser(user): AuthUser,
    State(state): State<AppState>,
    Query(q): Query<InboxQuery>,
) -> Response {
    let mut tx = match state.begin_rls_tx(user).await {
        Ok(tx) => tx,
        Err(_) => return error(StatusCode::INTERNAL_SERVER_ERROR, "DB_ERROR"),
    };
    let rows = sqlx::query("SELECT id, sender_id, kind, preset_id, photo_data, created_at, (recipient_id = $1 AND read_at IS NULL) AS unread FROM public.couple_messages WHERE (recipient_id = $1 OR sender_id = $1) AND ($2::timestamptz IS NULL OR created_at > $2) ORDER BY created_at ASC LIMIT 100")
        .bind(user).bind(q.after).fetch_all(&mut *tx).await;
    let Ok(rows) = rows else {
        return error(StatusCode::INTERNAL_SERVER_ERROR, "DB_ERROR");
    };
    let messages: Vec<MessageOut> = rows
        .into_iter()
        .map(|r| MessageOut {
            id: r.get("id"),
            sender_id: r.get("sender_id"),
            kind: r.get("kind"),
            preset_id: r.get("preset_id"),
            photo_data: r.get("photo_data"),
            created_at: r.get("created_at"),
            unread: r.get("unread"),
        })
        .collect();
    if let Some(last) = messages
        .iter()
        .filter(|m| m.unread)
        .map(|m| m.created_at)
        .max()
    {
        if sqlx::query("UPDATE public.couple_messages SET read_at = now() WHERE recipient_id = $1 AND created_at <= $2 AND read_at IS NULL").bind(user).bind(last).execute(&mut *tx).await.is_err() { return error(StatusCode::INTERNAL_SERVER_ERROR, "DB_ERROR"); }
    }
    if tx.commit().await.is_err() {
        return error(StatusCode::INTERNAL_SERVER_ERROR, "DB_ERROR");
    }
    Json(serde_json::json!({"messages": messages})).into_response()
}
