pub mod config;
pub mod domain;
pub mod routes;

use axum::Router;

pub fn build_router() -> Router {
    routes::api_router()
}
