//! T11 — POST /api/v1/import/history (SPEC t11 §3.2).
//!
//! Ordem de validação (antes de tocar o banco sempre que possível):
//! 401 (JWT) → 400 (Idempotency-Key / payload / formato) → 422 (datas) → 403 (papel) → 409/replay → escrita.
//! Nunca registra conteúdo do payload em logs (apenas contagens agregadas).

use axum::{
    Json,
    body::Bytes,
    extract::State,
    http::{HeaderMap, StatusCode},
    response::{IntoResponse, Response},
};
use chrono::{NaiveDate, Utc};
use serde::Deserialize;
use sha2::{Digest, Sha256};
use sqlx::Row;
use uuid::Uuid;

use crate::{auth::AuthUser, state::AppState};

const SOURCE_FORMATS: [&str; 4] = ["FLO_JSON", "CLUE_JSON", "APPLE_HEALTH_CSV", "GENERIC_CSV"];
const MAX_PAYLOAD_BYTES: usize = 10 * 1024 * 1024;

#[derive(Debug, Deserialize)]
#[serde(deny_unknown_fields)]
struct ImportRequest {
    source_format: String,
    #[serde(default)]
    merge_policy: Option<String>,
    #[serde(default)]
    cycles: Vec<CycleIn>,
    #[serde(default)]
    daily_logs: Vec<DailyLogIn>,
    #[serde(default)]
    intimacy_events: Vec<IntimacyIn>,
}

#[derive(Debug, Deserialize)]
struct CycleIn {
    start_date: NaiveDate,
    #[serde(default)]
    end_date: Option<NaiveDate>,
    #[serde(default)]
    flow_level: Option<String>,
}

#[derive(Debug, Deserialize)]
struct DailyLogIn {
    date: NaiveDate,
    #[serde(default)]
    moods: Vec<String>,
    #[serde(default)]
    sensations: Vec<String>,
    #[serde(default)]
    desire: Option<String>,
}

#[derive(Debug, Deserialize)]
struct IntimacyIn {
    date: NaiveDate,
    #[serde(default)]
    condom: Option<String>,
    #[serde(default)]
    self_orgasm_count: Option<i16>,
}

fn err(status: StatusCode, code: &str, detail: &str) -> Response {
    (status, Json(serde_json::json!({ "code": code, "detail": detail }))).into_response()
}

fn bad_request(detail: &str) -> Response {
    err(StatusCode::BAD_REQUEST, "BAD_REQUEST", detail)
}

fn db_error() -> Response {
    err(StatusCode::INTERNAL_SERVER_ERROR, "DB_ERROR", "Falha ao persistir importação.")
}

fn map_enum(v: &Option<String>, allowed: &[&str]) -> Result<Option<String>, ()> {
    match v {
        None => Ok(None),
        Some(s) => {
            let l = s.trim().to_lowercase();
            if allowed.contains(&l.as_str()) { Ok(Some(l)) } else { Err(()) }
        }
    }
}

/// UUID determinístico (formato v4) derivado de (owner_id, source_format, entidade, data).
fn deterministic_id(owner: Uuid, format: &str, kind: &str, date: NaiveDate) -> Uuid {
    let digest = Sha256::digest(format!("{owner}|{format}|{kind}|{date}").as_bytes());
    let mut b = [0u8; 16];
    b.copy_from_slice(&digest[..16]);
    b[6] = (b[6] & 0x0f) | 0x40;
    b[8] = (b[8] & 0x3f) | 0x80;
    Uuid::from_bytes(b)
}

pub async fn import_history(
    AuthUser(owner_id): AuthUser,
    State(state): State<AppState>,
    headers: HeaderMap,
    body: Bytes,
) -> Response {
    // 400: Idempotency-Key obrigatória
    let Some(idem_key) = headers
        .get("idempotency-key")
        .and_then(|v| v.to_str().ok())
        .map(str::trim)
        .filter(|k| !k.is_empty() && k.len() <= 128)
        .map(str::to_owned)
    else {
        return bad_request("Header Idempotency-Key obrigatório.");
    };

    if body.len() > MAX_PAYLOAD_BYTES {
        return err(StatusCode::PAYLOAD_TOO_LARGE, "PAYLOAD_TOO_LARGE", "Limite de 10 MB excedido.");
    }

    // 400: payload malformado
    let Ok(req) = serde_json::from_slice::<ImportRequest>(&body) else {
        return bad_request("Payload malformado.");
    };
    if !SOURCE_FORMATS.contains(&req.source_format.as_str()) {
        return bad_request("source_format desconhecido.");
    }
    let overwrite = match req.merge_policy.as_deref() {
        None | Some("SKIP_EXISTING") => false,
        Some("OVERWRITE_EXISTING") => true,
        _ => return bad_request("merge_policy desconhecida."),
    };

    // Normaliza enums (400 se inválidos)
    let mut cycles = Vec::with_capacity(req.cycles.len());
    for c in &req.cycles {
        let Ok(flow) = map_enum(&c.flow_level, &["escape", "leve", "medio", "intenso"]) else {
            return bad_request("flow_level inválido.");
        };
        cycles.push((c.start_date, c.end_date, flow));
    }
    let mut logs = Vec::with_capacity(req.daily_logs.len());
    for l in &req.daily_logs {
        let Ok(desire) = map_enum(&l.desire, &["sem_desejo", "baixo", "medio", "alto", "nao_informar"]) else {
            return bad_request("desire inválido.");
        };
        logs.push((l.date, serde_json::json!(l.moods), serde_json::json!(l.sensations), desire));
    }
    let mut intimacy = Vec::with_capacity(req.intimacy_events.len());
    for i in &req.intimacy_events {
        let Ok(condom) = map_enum(&i.condom, &["sim", "nao", "nao_informar"]) else {
            return bad_request("condom inválido.");
        };
        if i.self_orgasm_count.is_some_and(|n| n < 0) {
            return bad_request("self_orgasm_count inválido.");
        }
        intimacy.push((i.date, condom.unwrap_or_else(|| "nao_informar".into()), i.self_orgasm_count));
    }

    // 422: datas futuras / intervalo invertido (antes de qualquer escrita)
    let today = Utc::now().date_naive();
    let future = cycles.iter().any(|(s, e, _)| *s > today || e.is_some_and(|e| e > today))
        || logs.iter().any(|(d, ..)| *d > today)
        || intimacy.iter().any(|(d, ..)| *d > today);
    if future {
        return err(StatusCode::UNPROCESSABLE_ENTITY, "FUTURE_DATE", "Datas futuras não são permitidas.");
    }
    if cycles.iter().any(|(s, e, _)| e.is_some_and(|e| e < *s)) {
        return err(StatusCode::UNPROCESSABLE_ENTITY, "INVALID_CYCLE_RANGE", "end_date anterior a start_date.");
    }

    let payload_hash = hex::encode(Sha256::digest(&body));
    let fmt = req.source_format.as_str();

    let Ok(mut tx) = state.begin_rls_tx(owner_id).await else {
        return db_error();
    };

    // 403: apenas titular importa
    let role: Option<String> = match sqlx::query(
        "SELECT perfil::text AS perfil FROM public.users WHERE id = $1 AND deleted_at IS NULL",
    )
    .bind(owner_id)
    .fetch_optional(&mut *tx)
    .await
    {
        Ok(r) => r.map(|r| r.get("perfil")),
        Err(_) => return db_error(),
    };
    match role.as_deref() {
        Some("titular") => {}
        Some(_) => return err(StatusCode::FORBIDDEN, "FORBIDDEN_ROLE", "Apenas a titular pode importar histórico."),
        None => return err(StatusCode::UNAUTHORIZED, "UNAUTHORIZED", "Usuária inexistente."),
    }

    // Idempotência: replay ou 409
    match sqlx::query(
        "SELECT payload_sha256, response FROM public.import_idempotency WHERE owner_id = $1 AND idempotency_key = $2",
    )
    .bind(owner_id)
    .bind(&idem_key)
    .fetch_optional(&mut *tx)
    .await
    {
        Ok(Some(row)) => {
            let stored: String = row.get("payload_sha256");
            if stored != payload_hash {
                return err(StatusCode::CONFLICT, "IDEMPOTENCY_CONFLICT", "Idempotency-Key reutilizada com payload divergente.");
            }
            let resp: serde_json::Value = row.get("response");
            return (StatusCode::OK, Json(resp)).into_response();
        }
        Ok(None) => {}
        Err(_) => return db_error(),
    }

    let (mut ic, mut il, mut ii, mut skipped) = (0i64, 0i64, 0i64, 0i64);

    for (start, end, flow) in &cycles {
        let id = deterministic_id(owner_id, fmt, "cycle", *start);
        if !overwrite {
            let exists = sqlx::query("SELECT 1 FROM public.cycles WHERE owner_id = $1 AND inicio = $2 AND deleted_at IS NULL")
                .bind(owner_id).bind(start).fetch_optional(&mut *tx).await;
            match exists {
                Ok(Some(_)) => { skipped += 1; continue; }
                Ok(None) => {}
                Err(_) => return db_error(),
            }
        } else if sqlx::query("DELETE FROM public.cycles WHERE owner_id = $1 AND inicio = $2 AND id <> $3")
            .bind(owner_id).bind(start).bind(id).execute(&mut *tx).await.is_err()
        {
            return db_error();
        }
        let r = sqlx::query(
            "INSERT INTO public.cycles (id, owner_id, inicio, fim, fluxo_medio) VALUES ($1, $2, $3, $4, $5::public.flow_level)
             ON CONFLICT (id) DO UPDATE SET fim = EXCLUDED.fim, fluxo_medio = EXCLUDED.fluxo_medio, updated_at = now(), deleted_at = NULL",
        )
        .bind(id).bind(owner_id).bind(start).bind(end).bind(flow)
        .execute(&mut *tx).await;
        if r.is_err() { return db_error(); }
        ic += 1;
    }

    for (date, moods, sensations, desire) in &logs {
        let id = deterministic_id(owner_id, fmt, "daily_log", *date);
        let sql = if overwrite {
            "INSERT INTO public.daily_logs (id, owner_id, data, humor, sensacoes, desejo) VALUES ($1, $2, $3, $4, $5, $6::public.desire_level)
             ON CONFLICT (owner_id, data) DO UPDATE SET humor = EXCLUDED.humor, sensacoes = EXCLUDED.sensacoes, desejo = EXCLUDED.desejo, updated_at = now(), deleted_at = NULL"
        } else {
            "INSERT INTO public.daily_logs (id, owner_id, data, humor, sensacoes, desejo) VALUES ($1, $2, $3, $4, $5, $6::public.desire_level)
             ON CONFLICT (owner_id, data) DO NOTHING"
        };
        match sqlx::query(sql)
            .bind(id).bind(owner_id).bind(date).bind(moods).bind(sensations).bind(desire)
            .execute(&mut *tx).await
        {
            Ok(r) if r.rows_affected() == 0 => skipped += 1,
            Ok(_) => il += 1,
            Err(_) => return db_error(),
        }
    }

    for (date, condom, orgasms) in &intimacy {
        let id = deterministic_id(owner_id, fmt, "intimacy", *date);
        if !overwrite {
            let exists = sqlx::query("SELECT 1 FROM public.intimacy_events WHERE owner_id = $1 AND data = $2 AND deleted_at IS NULL")
                .bind(owner_id).bind(date).fetch_optional(&mut *tx).await;
            match exists {
                Ok(Some(_)) => { skipped += 1; continue; }
                Ok(None) => {}
                Err(_) => return db_error(),
            }
        } else if sqlx::query("DELETE FROM public.intimacy_events WHERE owner_id = $1 AND data = $2 AND id <> $3")
            .bind(owner_id).bind(date).bind(id).execute(&mut *tx).await.is_err()
        {
            return db_error();
        }
        let r = sqlx::query(
            "INSERT INTO public.intimacy_events (id, owner_id, data, preservativo) VALUES ($1, $2, $3, $4::public.tri_choice)
             ON CONFLICT (id) DO UPDATE SET preservativo = EXCLUDED.preservativo, updated_at = now(), deleted_at = NULL",
        )
        .bind(id).bind(owner_id).bind(date).bind(condom)
        .execute(&mut *tx).await;
        if r.is_err() { return db_error(); }
        if let Some(n) = orgasms {
            let orgasmo = if *n > 0 { "sim" } else { "nao" };
            let r = sqlx::query(
                "INSERT INTO public.intimacy_participants (event_id, user_id, orgasmo, quantidade) VALUES ($1, $2, $3::public.tri_choice, $4)
                 ON CONFLICT (event_id, user_id) DO UPDATE SET orgasmo = EXCLUDED.orgasmo, quantidade = EXCLUDED.quantidade, updated_at = now(), deleted_at = NULL",
            )
            .bind(id).bind(owner_id).bind(orgasmo).bind(n)
            .execute(&mut *tx).await;
            if r.is_err() { return db_error(); }
        }
        ii += 1;
    }

    let response = serde_json::json!({
        "imported_cycles": ic,
        "imported_logs": il,
        "imported_intimacy": ii,
        "skipped_dates": skipped,
    });

    if sqlx::query(
        "INSERT INTO public.import_idempotency (owner_id, idempotency_key, payload_sha256, response) VALUES ($1, $2, $3, $4)",
    )
    .bind(owner_id).bind(&idem_key).bind(&payload_hash).bind(&response)
    .execute(&mut *tx).await.is_err()
    {
        return db_error();
    }

    if tx.commit().await.is_err() {
        return db_error();
    }

    tracing::debug!(imported_cycles = ic, imported_logs = il, imported_intimacy = ii, skipped_dates = skipped, "history import committed");
    (StatusCode::OK, Json(response)).into_response()
}
