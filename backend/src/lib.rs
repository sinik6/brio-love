pub mod auth;
pub mod config;
pub mod domain;
pub mod pdf;
pub mod rate_limit;
pub mod routes;
pub mod state;

use axum::Router;
use state::AppState;

pub fn build_router(state: AppState) -> Router {
    routes::api_router(state)
}
