use axum::{extract::State, http::StatusCode, response::IntoResponse};

use crate::{auth::AuthUser, state::AppState};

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
