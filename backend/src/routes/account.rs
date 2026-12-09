use axum::{
    Json,
    extract::{Query, State},
    http::{StatusCode, header},
    response::{IntoResponse, Response},
};
use chrono::{NaiveDate, Utc};
use serde::Deserialize;
use sqlx::Row;
use uuid::Uuid;

use crate::{auth::AuthUser, pdf::build_clinical_pdf, state::AppState};

#[derive(Debug, Deserialize)]
pub struct ExportQuery {
    pub format: Option<String>,
}

/// GET /api/v1/me (Perfil autenticado sob RLS)
pub async fn get_me(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(serde_json::json!({"code": "DB_ERROR"})),
            );
        }
    };

    let row = sqlx::query(
        "SELECT id, nome, email, nascimento, perfil::text AS perfil, modo_discreto FROM public.users WHERE id = $1 AND deleted_at IS NULL",
    )
    .bind(user_id)
    .fetch_optional(&mut *tx)
    .await
    .unwrap_or(None);

    let Some(u) = row else {
        return (
            StatusCode::NOT_FOUND,
            Json(serde_json::json!({"code": "USER_NOT_FOUND"})),
        );
    };

    let _ = tx.commit().await;

    (
        StatusCode::OK,
        Json(serde_json::json!({
            "id": u.get::<Uuid, _>("id"),
            "nome": u.get::<String, _>("nome"),
            "email": u.get::<String, _>("email"),
            "nascimento": u.get::<NaiveDate, _>("nascimento"),
            "perfil": u.get::<String, _>("perfil"),
            "modo_discreto": u.get::<bool, _>("modo_discreto"),
        })),
    )
}

/// GET /api/v1/me/export?format=json|pdf (US09 / LGPD Art. 18, V: portabilidade JSON e Relatório Clínico PDF)
pub async fn export_me(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
    Query(query): Query<ExportQuery>,
) -> Response {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(serde_json::json!({"code": "DB_ERROR"})),
            )
                .into_response();
        }
    };

    let user_row = sqlx::query(
        "SELECT id, nome, email, nascimento, perfil::text AS perfil, modo_discreto FROM public.users WHERE id = $1",
    )
    .bind(user_id)
    .fetch_optional(&mut *tx)
    .await
    .unwrap_or(None);

    let Some(u) = user_row else {
        return (
            StatusCode::NOT_FOUND,
            Json(serde_json::json!({"code": "USER_NOT_FOUND"})),
        )
            .into_response();
    };

    let nome: String = u.get("nome");
    let email: String = u.get("email");
    let nascimento: NaiveDate = u.get("nascimento");
    let perfil: String = u.get("perfil");
    let modo_discreto: bool = u.get("modo_discreto");

    let cycle_rows = sqlx::query(
        "SELECT id, inicio, fim, fluxo_medio::text AS fluxo_medio FROM public.cycles WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY inicio DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default();

    let log_rows = sqlx::query(
        "SELECT id, data, humor, humor_intensidade, dores, sensacoes, vontades FROM public.daily_logs WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY data DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default();

    let intimacy_rows = sqlx::query(
        "SELECT id, data, preservativo::text AS preservativo, metodos FROM public.intimacy_events WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY data DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default();

    let lab_rows = sqlx::query(
        "SELECT id, hormonio, valor::float8 AS valor, unidade, referencia, data FROM public.lab_results WHERE owner_id = $1 AND deleted_at IS NULL ORDER BY data DESC",
    )
    .bind(user_id)
    .fetch_all(&mut *tx)
    .await
    .unwrap_or_default();

    let _ = tx.commit().await;

    if query.format.as_deref() == Some("pdf") {
        let mut lines = vec![
            format!("Paciente: {} ({})", nome, nascimento),
            format!("Gerado em (UTC): {}", Utc::now().format("%Y-%m-%d %H:%M")),
            "Aviso clinico: Relatorio informativo - nao substitui diagnostico medico nem serve como contraceptivo.".to_string(),
            "------------------------------------------------------------------------".to_string(),
            format!("Ciclos registrados ({}):", cycle_rows.len()),
        ];

        if cycle_rows.is_empty() {
            lines.push("  - Nenhum ciclo registrado ate o momento.".to_string());
        } else {
            for r in cycle_rows.iter().take(10) {
                let ini: NaiveDate = r.get("inicio");
                let fim: Option<NaiveDate> = r.get("fim");
                let fluxo: Option<String> = r.get("fluxo_medio");
                lines.push(format!(
                    "  - Inicio: {} | Fim: {} | Fluxo: {}",
                    ini,
                    fim.map(|d| d.to_string()).unwrap_or_else(|| "em aberto".into()),
                    fluxo.unwrap_or_else(|| "-".into())
                ));
            }
        }

        lines.push("------------------------------------------------------------------------".to_string());
        lines.push(format!("Registros diarios recentes ({}):", log_rows.len()));
        for r in log_rows.iter().take(10) {
            let d: NaiveDate = r.get("data");
            let humor: serde_json::Value = r.get("humor");
            let dores: serde_json::Value = r.get("dores");
            lines.push(format!("  - {}: humor={} | dores={}", d, humor, dores));
        }

        lines.push("------------------------------------------------------------------------".to_string());
        lines.push(format!("Exames laboratoriais registrados ({}):", lab_rows.len()));
        if lab_rows.is_empty() {
            lines.push("  - Nenhum exame laboratorial registrado.".to_string());
        } else {
            for r in lab_rows.iter().take(10) {
                lines.push(format!(
                    "  - {} ({}): {:.2} {} (ref: {})",
                    r.get::<String, _>("hormonio"),
                    r.get::<NaiveDate, _>("data"),
                    r.get::<f64, _>("valor"),
                    r.get::<String, _>("unidade"),
                    r.get::<Option<String>, _>("referencia").unwrap_or_else(|| "-".into())
                ));
            }
        }

        let pdf_bytes = build_clinical_pdf("Ciclo a Dois - Relatorio Clinico Ginecologico", &lines);
        return (
            StatusCode::OK,
            [
                (header::CONTENT_TYPE, "application/pdf"),
                (
                    header::CONTENT_DISPOSITION,
                    "attachment; filename=\"relatorio-clinico-ciclo-a-dois.pdf\"",
                ),
            ],
            pdf_bytes,
        )
            .into_response();
    }

    let cycles: Vec<serde_json::Value> = cycle_rows
        .into_iter()
        .map(|r| {
            serde_json::json!({
                "id": r.get::<Uuid, _>("id"),
                "inicio": r.get::<NaiveDate, _>("inicio"),
                "fim": r.get::<Option<NaiveDate>, _>("fim"),
                "fluxo_medio": r.get::<Option<String>, _>("fluxo_medio"),
            })
        })
        .collect();

    let daily_logs: Vec<serde_json::Value> = log_rows
        .into_iter()
        .map(|r| {
            serde_json::json!({
                "id": r.get::<Uuid, _>("id"),
                "data": r.get::<NaiveDate, _>("data"),
                "humor": r.get::<serde_json::Value, _>("humor"),
                "humor_intensidade": r.get::<Option<i16>, _>("humor_intensidade"),
                "dores": r.get::<serde_json::Value, _>("dores"),
                "sensacoes": r.get::<serde_json::Value, _>("sensacoes"),
                "vontades": r.get::<serde_json::Value, _>("vontades"),
            })
        })
        .collect();

    let intimacy_events: Vec<serde_json::Value> = intimacy_rows
        .into_iter()
        .map(|r| {
            serde_json::json!({
                "id": r.get::<Uuid, _>("id"),
                "data": r.get::<NaiveDate, _>("data"),
                "preservativo": r.get::<String, _>("preservativo"),
                "metodos": r.get::<serde_json::Value, _>("metodos"),
            })
        })
        .collect();

    let lab_results: Vec<serde_json::Value> = lab_rows
        .into_iter()
        .map(|r| {
            serde_json::json!({
                "id": r.get::<Uuid, _>("id"),
                "hormonio": r.get::<String, _>("hormonio"),
                "valor": r.get::<f64, _>("valor"),
                "unidade": r.get::<String, _>("unidade"),
                "referencia": r.get::<Option<String>, _>("referencia"),
                "data": r.get::<NaiveDate, _>("data"),
            })
        })
        .collect();

    (
        StatusCode::OK,
        Json(serde_json::json!({
            "exported_at": Utc::now(),
            "lgpd_portability_version": "1.0.0",
            "user": {
                "id": user_id,
                "nome": nome,
                "email": email,
                "nascimento": nascimento,
                "perfil": perfil,
                "modo_discreto": modo_discreto,
            },
            "cycles": cycles,
            "daily_logs": daily_logs,
            "intimacy_events": intimacy_events,
            "lab_results": lab_results,
        })),
    )
        .into_response()
}

/// DELETE /api/v1/me (CA10 / LGPD: exclusão irreversível de conta, dados e vínculo)
pub async fn delete_me(
    AuthUser(user_id): AuthUser,
    State(state): State<AppState>,
) -> impl IntoResponse {
    let mut tx = match state.begin_rls_tx(user_id).await {
        Ok(tx) => tx,
        Err(_) => return StatusCode::INTERNAL_SERVER_ERROR,
    };

    if sqlx::query("SELECT public.delete_my_account_lgpd()")
        .execute(&mut *tx)
        .await
        .is_err()
    {
        return StatusCode::INTERNAL_SERVER_ERROR;
    }

    if tx.commit().await.is_err() {
        return StatusCode::INTERNAL_SERVER_ERROR;
    }

    StatusCode::NO_CONTENT
}
