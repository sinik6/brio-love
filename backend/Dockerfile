# =============================================================================
# Brio Love (Ciclo a Dois) — Backend Rust Multi-Stage Non-Root Dockerfile
# Conformidade: vps-docker-hardening (multi-stage, pinned tags, UID 10001)
# =============================================================================

FROM rust:1.88-slim-bookworm AS builder

WORKDIR /build

RUN apt-get update \
    && apt-get install -y --no-install-recommends pkg-config libssl-dev ca-certificates \
    && rm -rf /var/lib/apt/lists/*

COPY backend/Cargo.toml backend/Cargo.lock ./
COPY backend/migrations ./migrations
COPY backend/src ./src
COPY backend/web ./web

RUN cargo build --release --locked

# -----------------------------------------------------------------------------
# Runtime Stage (Enxuto e Non-Root)
# -----------------------------------------------------------------------------
FROM debian:bookworm-slim AS runtime

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -g 10001 -r appgroup \
    && useradd -u 10001 -g appgroup -r -s /sbin/nologin appuser

WORKDIR /app

COPY --from=builder --chown=10001:10001 /build/target/release/brio-backend /app/brio-backend
COPY --from=builder --chown=10001:10001 /build/migrations /app/migrations

USER appuser

EXPOSE 8090

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD curl -fsS http://127.0.0.1:8090/health || exit 1

ENTRYPOINT ["/app/brio-backend"]
