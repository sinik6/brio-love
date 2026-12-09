use brio_backend::{build_router, config::AppConfig};
use sqlx::postgres::PgPoolOptions;
use tracing_subscriber::{layer::SubscriberExt, util::SubscriberInitExt};

#[tokio::main]
async fn main() -> Result<(), Box<dyn std::error::Error>> {
    let _ = dotenvy::dotenv();

    tracing_subscriber::registry()
        .with(
            tracing_subscriber::EnvFilter::try_from_default_env()
                .unwrap_or_else(|_| "brio_backend=info,tower_http=info".into()),
        )
        .with(tracing_subscriber::fmt::layer())
        .init();

    let cfg = AppConfig::from_env()?;

    // Conecta ao Postgres e aplica migrations determinísticas (incluindo RLS)
    let pool = PgPoolOptions::new()
        .max_connections(10)
        .connect(&cfg.database_url)
        .await?;

    sqlx::migrate!("./migrations").run(&pool).await?;
    tracing::info!("PostgreSQL conectado e migrations aplicadas com sucesso.");

    let app = build_router();
    let listener = tokio::net::TcpListener::bind(&cfg.bind_addr).await?;
    tracing::info!("brio-backend escutando em http://{}", cfg.bind_addr);

    axum::serve(listener, app).await?;
    Ok(())
}
