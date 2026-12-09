use axum::{
    Json,
    extract::State,
    http::StatusCode,
    response::IntoResponse,
};
use chrono::{DateTime, NaiveDate, Utc};
use serde::Deserialize;
use uuid::Uuid;

use crate::{auth::AuthUser, state::AppState};

#[derive(Debug, Deserialize)]
pub struct SyncMutationItem {
    pub mutation_id: Uuid,
    pub entity: String,
    pub entity_id: Uuid,
    pub operation: String,
    pub client_updated_at: DateTime<Utc>,
    pub payload: serde_json::Value,
}

#[derive(Debug, Deserialize)]
pub struct SyncPushRequest {
    pub mutations: Vec<SyncMutationItem>,
}

/// POST /api/v1/sync/push (CA04 idempotência por mutation_id + CA06 anti-BOLA em intimacy_participants)
pub async fn sync_push(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
    Json(req): Json<SyncPushRequest>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DB_ERROR"}))),
    };

    let mut applied: usize = 0;
    let mut duplicates_ignored: usize = 0;

    for m in req.mutations {
        // CA06 anti-BOLA: checagem explícita antes de persistir mutação
        if m.entity == "intimacy_participants" {
            let target_uid = m
                .payload
                .get("user_id")
                .and_then(|v| v.as_str())
                .and_then(|s| Uuid::parse_str(s).ok());

            if target_uid != Some(user_id) {
                return (
                    StatusCode::FORBIDDEN,
                    Json(serde_json::json!({
                        "code": "PARTICIPANT_BOLA_DENIED",
                        "detail": "Cada pessoa pode editar apenas o próprio registro de orgasmo (CA06)."
                    })),
                );
            }
        }

        // CA04: idempotência por mutation_id
        let inserted = sqlx::query(
            "INSERT INTO public.sync_mutations (mutation_id, user_id, entity, entity_id) VALUES ($1, $2, $3, $4) ON CONFLICT (mutation_id) DO NOTHING",
        )
        .bind(m.mutation_id)
        .bind(user_id)
        .bind(&m.entity)
        .bind(m.entity_id)
        .execute(&mut *tx)
        .await;

        match inserted {
            Ok(res) if res.rows_affected() == 0 => {
                duplicates_ignored += 1;
                continue;
            }
            Err(_) => {
                return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "SYNC_MUTATION_ERROR"})));
            }
            _ => {}
        }

        match m.entity.as_str() {
            "cycles" => {
                let inicio = m
                    .payload
                    .get("inicio")
                    .and_then(|v| v.as_str())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());
                let fim = m
                    .payload
                    .get("fim")
                    .and_then(|v| v.as_str())
                    .filter(|s| !s.is_empty())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());

                let Some(inicio_date) = inicio else {
                    return (StatusCode::UNPROCESSABLE_ENTITY, Json(serde_json::json!({"code": "INVALID_CYCLE_PAYLOAD"})));
                };

                if sqlx::query(
                    "INSERT INTO public.cycles (id, owner_id, inicio, fim, updated_at) VALUES ($1, $2, $3, $4, $5) ON CONFLICT (id) DO UPDATE SET inicio = EXCLUDED.inicio, fim = EXCLUDED.fim, updated_at = EXCLUDED.updated_at",
                )
                .bind(m.entity_id)
                .bind(user_id)
                .bind(inicio_date)
                .bind(fim)
                .bind(m.client_updated_at)
                .execute(&mut *tx)
                .await
                .is_err()
                {
                    return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "CYCLE_SYNC_FAILED"})));
                }
            }
            "daily_logs" => {
                let data = m
                    .payload
                    .get("data")
                    .and_then(|v| v.as_str())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());

                let Some(log_date) = data else {
                    return (StatusCode::UNPROCESSABLE_ENTITY, Json(serde_json::json!({"code": "INVALID_DAILY_LOG_PAYLOAD"})));
                };

                let humor = m.payload.get("humor").cloned().unwrap_or_else(|| serde_json::json!([]));
                let humor_intensidade = m
                    .payload
                    .get("humor_intensidade")
                    .and_then(|v| v.as_i64())
                    .map(|v| v as i16);
                let dores = m.payload.get("dores").cloned().unwrap_or_else(|| serde_json::json!({}));
                let sensacoes = m.payload.get("sensacoes").cloned().unwrap_or_else(|| serde_json::json!([]));
                let vontades = m.payload.get("vontades").cloned().unwrap_or_else(|| serde_json::json!([]));

                if sqlx::query(
                    "INSERT INTO public.daily_logs (id, owner_id, data, humor, humor_intensidade, dores, sensacoes, vontades, updated_at) VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9) ON CONFLICT (owner_id, data) DO UPDATE SET humor = EXCLUDED.humor, humor_intensidade = EXCLUDED.humor_intensidade, dores = EXCLUDED.dores, sensacoes = EXCLUDED.sensacoes, vontades = EXCLUDED.vontades, updated_at = EXCLUDED.updated_at",
                )
                .bind(m.entity_id)
                .bind(user_id)
                .bind(log_date)
                .bind(humor)
                .bind(humor_intensidade)
                .bind(dores)
                .bind(sensacoes)
                .bind(vontades)
                .bind(m.client_updated_at)
                .execute(&mut *tx)
                .await
                .is_err()
                {
                    return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "DAILY_LOG_SYNC_FAILED"})));
                }
            }
            "intimacy_events" => {
                let data = m
                    .payload
                    .get("data")
                    .and_then(|v| v.as_str())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());
                let preservativo = m
                    .payload
                    .get("preservativo")
                    .and_then(|v| v.as_str())
                    .unwrap_or("nao_informar");

                let Some(event_date) = data else {
                    return (StatusCode::UNPROCESSABLE_ENTITY, Json(serde_json::json!({"code": "INVALID_INTIMACY_EVENT"})));
                };

                if sqlx::query(
                    "INSERT INTO public.intimacy_events (id, owner_id, data, preservativo, updated_at) VALUES ($1, $2, $3, $4::public.tri_choice, $5) ON CONFLICT (id) DO UPDATE SET preservativo = EXCLUDED.preservativo, updated_at = EXCLUDED.updated_at",
                )
                .bind(m.entity_id)
                .bind(user_id)
                .bind(event_date)
                .bind(preservativo)
                .bind(m.client_updated_at)
                .execute(&mut *tx)
                .await
                .is_err()
                {
                    return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "INTIMACY_SYNC_FAILED"})));
                }
            }
            "intimacy_participants" => {
                let event_id = m
                    .payload
                    .get("event_id")
                    .and_then(|v| v.as_str())
                    .and_then(|s| Uuid::parse_str(s).ok());
                let orgasmo = m
                    .payload
                    .get("orgasmo")
                    .and_then(|v| v.as_str())
                    .unwrap_or("nao_informar");
                let quantidade = m
                    .payload
                    .get("quantidade")
                    .and_then(|v| v.as_i64())
                    .map(|v| v as i16);

                let Some(ev_id) = event_id else {
                    return (StatusCode::UNPROCESSABLE_ENTITY, Json(serde_json::json!({"code": "INVALID_PARTICIPANT_PAYLOAD"})));
                };

                if sqlx::query(
                    "INSERT INTO public.intimacy_participants (event_id, user_id, orgasmo, quantidade, updated_at) VALUES ($1, $2, $3::public.tri_choice, $4, $5) ON CONFLICT (event_id, user_id) DO UPDATE SET orgasmo = EXCLUDED.orgasmo, quantidade = EXCLUDED.quantidade, updated_at = EXCLUDED.updated_at",
                )
                .bind(ev_id)
                .bind(user_id)
                .bind(orgasmo)
                .bind(quantidade)
                .bind(m.client_updated_at)
                .execute(&mut *tx)
                .await
                .is_err()
                {
                    return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "PARTICIPANT_SYNC_FAILED"})));
                }
            }
            "contraceptives" => {
                let tipo = m.payload.get("tipo").and_then(|v| v.as_str()).unwrap_or("outro");
                let suprime = m.payload.get("suprime_ovulacao").and_then(|v| v.as_bool()).unwrap_or(false);
                let inicio = m
                    .payload
                    .get("inicio")
                    .and_then(|v| v.as_str())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());
                let fim = m
                    .payload
                    .get("fim")
                    .and_then(|v| v.as_str())
                    .filter(|s| !s.is_empty())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());

                let Some(inicio_date) = inicio else {
                    return (StatusCode::UNPROCESSABLE_ENTITY, Json(serde_json::json!({"code": "INVALID_CONTRACEPTIVE_PAYLOAD"})));
                };

                if sqlx::query(
                    "INSERT INTO public.contraceptives (id, owner_id, tipo, suprime_ovulacao, inicio, fim, updated_at) VALUES ($1, $2, $3, $4, $5, $6, $7) ON CONFLICT (id) DO UPDATE SET tipo = EXCLUDED.tipo, suprime_ovulacao = EXCLUDED.suprime_ovulacao, inicio = EXCLUDED.inicio, fim = EXCLUDED.fim, updated_at = EXCLUDED.updated_at",
                )
                .bind(m.entity_id)
                .bind(user_id)
                .bind(tipo)
                .bind(suprime)
                .bind(inicio_date)
                .bind(fim)
                .bind(m.client_updated_at)
                .execute(&mut *tx)
                .await
                .is_err()
                {
                    return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "CONTRACEPTIVE_SYNC_FAILED"})));
                }
            }
            "private_notes" => {
                let data = m
                    .payload
                    .get("data")
                    .and_then(|v| v.as_str())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());
                let texto = m.payload.get("texto").and_then(|v| v.as_str()).unwrap_or("");
                let compartilhada = m.payload.get("compartilhada").and_then(|v| v.as_bool()).unwrap_or(false);

                let Some(note_date) = data else {
                    return (StatusCode::UNPROCESSABLE_ENTITY, Json(serde_json::json!({"code": "INVALID_NOTE_PAYLOAD"})));
                };

                if sqlx::query(
                    "INSERT INTO public.private_notes (id, owner_id, data, texto, compartilhada, updated_at) VALUES ($1, $2, $3, $4, $5, $6) ON CONFLICT (id) DO UPDATE SET texto = EXCLUDED.texto, compartilhada = EXCLUDED.compartilhada, updated_at = EXCLUDED.updated_at",
                )
                .bind(m.entity_id)
                .bind(user_id)
                .bind(note_date)
                .bind(texto)
                .bind(compartilhada)
                .bind(m.client_updated_at)
                .execute(&mut *tx)
                .await
                .is_err()
                {
                    return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "NOTE_SYNC_FAILED"})));
                }
            }
            "lab_results" => {
                let hormonio = m.payload.get("hormonio").and_then(|v| v.as_str()).unwrap_or("hormonio");
                let valor = m.payload.get("valor").and_then(|v| v.as_f64()).unwrap_or(0.0);
                let unidade = m.payload.get("unidade").and_then(|v| v.as_str()).unwrap_or("");
                let referencia = m.payload.get("referencia").and_then(|v| v.as_str());
                let data = m
                    .payload
                    .get("data")
                    .and_then(|v| v.as_str())
                    .and_then(|s| NaiveDate::parse_from_str(s, "%Y-%m-%d").ok());

                let Some(exam_date) = data else {
                    return (StatusCode::UNPROCESSABLE_ENTITY, Json(serde_json::json!({"code": "INVALID_LAB_PAYLOAD"})));
                };

                if sqlx::query(
                    "INSERT INTO public.lab_results (id, owner_id, hormonio, valor, unidade, referencia, data, updated_at) VALUES ($1, $2, $3, $4, $5, $6, $7, $8) ON CONFLICT (id) DO UPDATE SET valor = EXCLUDED.valor, unidade = EXCLUDED.unidade, referencia = EXCLUDED.referencia, updated_at = EXCLUDED.updated_at",
                )
                .bind(m.entity_id)
                .bind(user_id)
                .bind(hormonio)
                .bind(valor)
                .bind(unidade)
                .bind(referencia)
                .bind(exam_date)
                .bind(m.client_updated_at)
                .execute(&mut *tx)
                .await
                .is_err()
                {
                    return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "LAB_SYNC_FAILED"})));
                }
            }
            _ => {
                return (
                    StatusCode::UNPROCESSABLE_ENTITY,
                    Json(serde_json::json!({"code": "UNSUPPORTED_ENTITY", "entity": m.entity})),
                );
            }
        }

        applied += 1;
    }

    if tx.commit().await.is_err() {
        return (StatusCode::INTERNAL_SERVER_ERROR, Json(serde_json::json!({"code": "COMMIT_FAILED"})));
    }

    (
        StatusCode::OK,
        Json(serde_json::json!({
            "applied": applied,
            "duplicates_ignored": duplicates_ignored
        })),
    )
}
