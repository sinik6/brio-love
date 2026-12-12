use sqlx::{PgPool, Postgres, Transaction};
use std::time::Duration;
use uuid::Uuid;

use crate::rate_limit::SlidingWindowLimiter;

#[derive(Clone)]
pub struct AppState {
    pub pool: PgPool,
    pub jwt_secret: String,
    pub auth_limiter: SlidingWindowLimiter,
    pub invite_limiter: SlidingWindowLimiter,
    pub couple_message_limiter: SlidingWindowLimiter,
}

impl AppState {
    pub fn new(pool: PgPool, jwt_secret: String) -> Self {
        let fifteen_min = Duration::from_secs(15 * 60);
        Self {
            pool,
            jwt_secret,
            auth_limiter: SlidingWindowLimiter::new(5, fifteen_min),
            invite_limiter: SlidingWindowLimiter::new(5, fifteen_min),
            couple_message_limiter: SlidingWindowLimiter::new(30, Duration::from_secs(60)),
        }
    }

    /// Inicia transação PostgreSQL configurando `app.current_user_id` para enforçar RLS.
    pub async fn begin_rls_tx(
        &self,
        user_id: Uuid,
    ) -> Result<Transaction<'_, Postgres>, sqlx::Error> {
        let mut tx = self.pool.begin().await?;
        sqlx::query("SELECT set_config('app.current_user_id', $1, true)")
            .bind(user_id.to_string())
            .execute(&mut *tx)
            .await?;
        Ok(tx)
    }
}
