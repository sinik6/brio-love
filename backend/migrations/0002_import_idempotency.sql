-- T11: armazenamento de Idempotency-Key para POST /api/v1/import/history.
-- Guarda apenas hash SHA-256 do payload e contagens agregadas (sem conteúdo sensível).
CREATE TABLE IF NOT EXISTS public.import_idempotency (
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  idempotency_key VARCHAR(128) NOT NULL,
  payload_sha256 CHAR(64) NOT NULL,
  response JSONB NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (owner_id, idempotency_key)
);

ALTER TABLE public.import_idempotency ENABLE ROW LEVEL SECURITY;

CREATE POLICY "import_idempotency_self_all" ON public.import_idempotency
  FOR ALL USING (public.app_current_user_id() = owner_id)
  WITH CHECK (public.app_current_user_id() = owner_id);
