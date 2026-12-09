use std::{
    collections::HashMap,
    sync::{Arc, Mutex},
    time::{Duration, Instant},
};

/// Rate limiter sliding-window em memória para proteção anti-brute-force (login e convites).
#[derive(Clone)]
pub struct SlidingWindowLimiter {
    max_attempts: usize,
    window: Duration,
    buckets: Arc<Mutex<HashMap<String, Vec<Instant>>>>,
}

impl SlidingWindowLimiter {
    pub fn new(max_attempts: usize, window: Duration) -> Self {
        Self {
            max_attempts,
            window,
            buckets: Arc::new(Mutex::new(HashMap::new())),
        }
    }

    /// Retorna `true` se ainda está abaixo do limite; `false` se bloqueado (`429`).
    pub fn is_allowed(&self, key: &str) -> bool {
        let now = Instant::now();
        let mut guard = self.buckets.lock().expect("rate limiter mutex");
        let entries = guard.entry(key.to_string()).or_default();
        entries.retain(|t| now.duration_since(*t) < self.window);
        entries.len() < self.max_attempts
    }

    /// Registra uma falha (ex.: senha inválida ou código de convite incorreto).
    pub fn record_failure(&self, key: &str) {
        let now = Instant::now();
        let mut guard = self.buckets.lock().expect("rate limiter mutex");
        let entries = guard.entry(key.to_string()).or_default();
        entries.retain(|t| now.duration_since(*t) < self.window);
        entries.push(now);
    }

    /// Limpa o histórico de falhas após autenticação bem-sucedida.
    pub fn reset(&self, key: &str) {
        let mut guard = self.buckets.lock().expect("rate limiter mutex");
        guard.remove(key);
    }
}
