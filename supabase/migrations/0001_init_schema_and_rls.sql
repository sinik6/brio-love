-- =============================================================================
-- Brio Love (Ciclo a Dois) — Migration 0001: Schema Completo + RLS + LGPD
-- Spec: .specs/mvp-ciclo-a-dois/SPEC.md (Seções 2, 3, 4 e 5)
-- Conformidade: LGPD Lei 13.709/2018 Art. 5º, II e Art. 11 (Saúde & Vida Sexual)
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- -----------------------------------------------------------------------------
-- 1. Tipos enumerados de domínio
-- -----------------------------------------------------------------------------
CREATE TYPE public.user_role AS ENUM ('titular', 'parceiro');
CREATE TYPE public.link_status AS ENUM ('active', 'revoked');
CREATE TYPE public.share_category AS ENUM (
  'fases',
  'sintomas',
  'humor',
  'desejo',
  'relacoes',
  'exames'
);
CREATE TYPE public.flow_level AS ENUM ('escape', 'leve', 'medio', 'intenso');
CREATE TYPE public.desire_level AS ENUM (
  'sem_desejo',
  'baixo',
  'medio',
  'alto',
  'nao_informar'
);
CREATE TYPE public.lh_result AS ENUM ('positivo', 'negativo', 'indeterminado');
CREATE TYPE public.tri_choice AS ENUM ('sim', 'nao', 'nao_informar');

-- -----------------------------------------------------------------------------
-- 2. Tabelas principais
-- -----------------------------------------------------------------------------

CREATE TABLE public.users (
  id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  nome VARCHAR(120) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  nascimento DATE NOT NULL,
  perfil public.user_role NOT NULL,
  modo_discreto BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  CONSTRAINT chk_users_adult_18 CHECK (
    nascimento <= (CURRENT_DATE - INTERVAL '18 years')::DATE
  )
);

CREATE TABLE public.consents (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  versao VARCHAR(32) NOT NULL,
  escopo VARCHAR(64) NOT NULL DEFAULT 'saude_vida_sexual_art11',
  aceito_em TIMESTAMPTZ NOT NULL DEFAULT now(),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL
);

CREATE TABLE public.couple_invites (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  code_hash CHAR(64) NOT NULL UNIQUE,
  expires_at TIMESTAMPTZ NOT NULL,
  used_at TIMESTAMPTZ NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL
);

CREATE TABLE public.couple_links (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  partner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  status public.link_status NOT NULL DEFAULT 'active',
  paused_at TIMESTAMPTZ NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  CONSTRAINT chk_couple_links_distinct_users CHECK (owner_id <> partner_id)
);

-- RF02: No máximo 1 vínculo ativo por conta
CREATE UNIQUE INDEX idx_couple_links_one_active_owner
  ON public.couple_links (owner_id)
  WHERE status = 'active' AND deleted_at IS NULL;

CREATE UNIQUE INDEX idx_couple_links_one_active_partner
  ON public.couple_links (partner_id)
  WHERE status = 'active' AND deleted_at IS NULL;

CREATE TABLE public.share_permissions (
  link_id UUID NOT NULL REFERENCES public.couple_links(id) ON DELETE CASCADE,
  categoria public.share_category NOT NULL,
  liberado BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  PRIMARY KEY (link_id, categoria)
);

CREATE TABLE public.cycles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  inicio DATE NOT NULL,
  fim DATE NULL,
  fluxo_medio public.flow_level NULL,
  cor VARCHAR(32) NULL,
  coagulos BOOLEAN NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  CONSTRAINT chk_cycles_dates CHECK (fim IS NULL OR fim >= inicio)
);

CREATE INDEX idx_cycles_owner_inicio
  ON public.cycles (owner_id, inicio DESC)
  WHERE deleted_at IS NULL;

CREATE TABLE public.contraceptives (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  tipo VARCHAR(64) NOT NULL,
  suprime_ovulacao BOOLEAN NOT NULL DEFAULT FALSE,
  inicio DATE NOT NULL,
  fim DATE NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  CONSTRAINT chk_contraceptives_dates CHECK (fim IS NULL OR fim >= inicio)
);

CREATE TABLE public.daily_logs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  data DATE NOT NULL,
  humor JSONB NOT NULL DEFAULT '[]'::jsonb,
  humor_intensidade SMALLINT NULL CHECK (humor_intensidade BETWEEN 1 AND 5),
  dores JSONB NOT NULL DEFAULT '{}'::jsonb,
  sensacoes JSONB NOT NULL DEFAULT '[]'::jsonb,
  desejo public.desire_level NULL,
  vontades JSONB NOT NULL DEFAULT '[]'::jsonb,
  temp_basal NUMERIC(4,2) NULL,
  teste_lh public.lh_result NULL,
  peso_kg NUMERIC(5,2) NULL,
  medicamentos JSONB NOT NULL DEFAULT '[]'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  CONSTRAINT uq_daily_logs_owner_data UNIQUE (owner_id, data)
);

CREATE INDEX idx_daily_logs_owner_data
  ON public.daily_logs (owner_id, data DESC)
  WHERE deleted_at IS NULL;

CREATE TABLE public.private_notes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  data DATE NOT NULL,
  texto TEXT NOT NULL,
  compartilhada BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL
);

CREATE TABLE public.intimacy_events (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  data DATE NOT NULL,
  hora_opcional TIME NULL,
  preservativo public.tri_choice NOT NULL DEFAULT 'nao_informar',
  metodos JSONB NOT NULL DEFAULT '[]'::jsonb,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL
);

CREATE TABLE public.intimacy_participants (
  event_id UUID NOT NULL REFERENCES public.intimacy_events(id) ON DELETE CASCADE,
  user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  orgasmo public.tri_choice NOT NULL DEFAULT 'nao_informar',
  quantidade SMALLINT NULL CHECK (quantidade IS NULL OR quantidade >= 0),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL,
  PRIMARY KEY (event_id, user_id)
);

CREATE TABLE public.lab_results (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  owner_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  hormonio VARCHAR(32) NOT NULL,
  valor NUMERIC(10,4) NOT NULL,
  unidade VARCHAR(24) NOT NULL,
  referencia VARCHAR(120) NULL,
  data DATE NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL
);

CREATE TABLE public.suggestion_feedbacks (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  rule_id VARCHAR(64) NOT NULL,
  ajudou BOOLEAN NOT NULL,
  data DATE NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ NULL
);

-- Tabela de idempotência para sincronização offline (CA04)
CREATE TABLE public.sync_mutations (
  mutation_id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  entity VARCHAR(64) NOT NULL,
  entity_id UUID NOT NULL,
  processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- -----------------------------------------------------------------------------
-- 3. Triggers de invariantes (RF03/CA02: padrão tudo desligado)
-- -----------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.fn_init_couple_share_permissions()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
BEGIN
  INSERT INTO public.share_permissions (link_id, categoria, liberado)
  VALUES
    (NEW.id, 'fases', FALSE),
    (NEW.id, 'sintomas', FALSE),
    (NEW.id, 'humor', FALSE),
    (NEW.id, 'desejo', FALSE),
    (NEW.id, 'relacoes', FALSE),
    (NEW.id, 'exames', FALSE)
  ON CONFLICT (link_id, categoria) DO NOTHING;
  RETURN NEW;
END;
$$;

CREATE TRIGGER trg_couple_links_init_permissions
  AFTER INSERT ON public.couple_links
  FOR EACH ROW
  EXECUTE FUNCTION public.fn_init_couple_share_permissions();

-- -----------------------------------------------------------------------------
-- 4. Funções auxiliares de segurança (RLS & Expurgo LGPD CA10)
-- -----------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION public.has_partner_permission(
  p_owner_id UUID,
  p_categoria public.share_category
)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
  SELECT EXISTS (
    SELECT 1
    FROM public.couple_links cl
    JOIN public.share_permissions sp
      ON sp.link_id = cl.id
    WHERE cl.owner_id = p_owner_id
      AND cl.partner_id = auth.uid()
      AND cl.status = 'active'
      AND cl.paused_at IS NULL
      AND cl.deleted_at IS NULL
      AND sp.categoria = p_categoria
      AND sp.liberado = TRUE
      AND sp.deleted_at IS NULL
  );
$$;

-- CA10: Exclusão total e definitiva da conta e vínculo (LGPD)
CREATE OR REPLACE FUNCTION public.delete_my_account_lgpd()
RETURNS VOID
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
  v_uid UUID := auth.uid();
BEGIN
  IF v_uid IS NULL THEN
    RAISE EXCEPTION 'UNAUTHENTICATED';
  END IF;

  -- Remove definitivamente o perfil em public.users (ON DELETE CASCADE expurga
  -- consents, couple_invites, couple_links, share_permissions, cycles,
  -- contraceptives, daily_logs, private_notes, intimacy_events,
  -- intimacy_participants, lab_results, suggestion_feedbacks e sync_mutations).
  DELETE FROM public.users WHERE id = v_uid;
END;
$$;

-- -----------------------------------------------------------------------------
-- 5. Row-Level Security (RLS) Zero-Trust em todas as tabelas
-- -----------------------------------------------------------------------------
ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.consents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.couple_invites ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.couple_links ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.share_permissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.cycles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.contraceptives ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.daily_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.private_notes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.intimacy_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.intimacy_participants ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.lab_results ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.suggestion_feedbacks ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.sync_mutations ENABLE ROW LEVEL SECURITY;

-- users
CREATE POLICY "users_self_all" ON public.users
  FOR ALL USING (auth.uid() = id) WITH CHECK (auth.uid() = id);

-- consents
CREATE POLICY "consents_self_all" ON public.consents
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- couple_invites (apenas titular cria e gerencia)
CREATE POLICY "invites_owner_all" ON public.couple_invites
  FOR ALL USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

-- couple_links
CREATE POLICY "links_participants_select" ON public.couple_links
  FOR SELECT USING (auth.uid() = owner_id OR auth.uid() = partner_id);

CREATE POLICY "links_owner_update" ON public.couple_links
  FOR UPDATE USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

CREATE POLICY "links_participants_delete" ON public.couple_links
  FOR DELETE USING (auth.uid() = owner_id OR auth.uid() = partner_id);

-- share_permissions (leitura para o casal; mutação exclusiva da titular)
CREATE POLICY "permissions_couple_select" ON public.share_permissions
  FOR SELECT USING (
    EXISTS (
      SELECT 1 FROM public.couple_links cl
      WHERE cl.id = share_permissions.link_id
        AND (cl.owner_id = auth.uid() OR cl.partner_id = auth.uid())
    )
  );

CREATE POLICY "permissions_owner_write" ON public.share_permissions
  FOR ALL USING (
    EXISTS (
      SELECT 1 FROM public.couple_links cl
      WHERE cl.id = share_permissions.link_id
        AND cl.owner_id = auth.uid()
    )
  ) WITH CHECK (
    EXISTS (
      SELECT 1 FROM public.couple_links cl
      WHERE cl.id = share_permissions.link_id
        AND cl.owner_id = auth.uid()
    )
  );

-- cycles (owner full; partner select somente com categoria 'fases')
CREATE POLICY "cycles_owner_all" ON public.cycles
  FOR ALL USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

CREATE POLICY "cycles_partner_select" ON public.cycles
  FOR SELECT USING (public.has_partner_permission(owner_id, 'fases'));

-- contraceptives (owner full; partner select somente com 'fases' para supressão CA05)
CREATE POLICY "contraceptives_owner_all" ON public.contraceptives
  FOR ALL USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

CREATE POLICY "contraceptives_partner_select" ON public.contraceptives
  FOR SELECT USING (public.has_partner_permission(owner_id, 'fases'));

-- daily_logs (owner full; parceiro lê apenas via RPC/Edge Function filtrada por coluna)
CREATE POLICY "daily_logs_owner_all" ON public.daily_logs
  FOR ALL USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

-- private_notes (owner full; parceiro lê somente notas explicitamente compartilhadas)
CREATE POLICY "private_notes_owner_all" ON public.private_notes
  FOR ALL USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

CREATE POLICY "private_notes_partner_select" ON public.private_notes
  FOR SELECT USING (
    compartilhada = TRUE AND public.has_partner_permission(owner_id, 'sintomas')
  );

-- intimacy_events
CREATE POLICY "intimacy_events_owner_all" ON public.intimacy_events
  FOR ALL USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

CREATE POLICY "intimacy_events_partner_select" ON public.intimacy_events
  FOR SELECT USING (public.has_partner_permission(owner_id, 'relacoes'));

-- intimacy_participants (CA06 anti-BOLA: cada pessoa edita estritamente o próprio registro)
CREATE POLICY "intimacy_participants_self_write" ON public.intimacy_participants
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

CREATE POLICY "intimacy_participants_couple_select" ON public.intimacy_participants
  FOR SELECT USING (
    auth.uid() = user_id
    OR EXISTS (
      SELECT 1 FROM public.intimacy_events ie
      WHERE ie.id = intimacy_participants.event_id
        AND (
          ie.owner_id = auth.uid()
          OR public.has_partner_permission(ie.owner_id, 'relacoes')
        )
    )
  );

-- lab_results
CREATE POLICY "lab_results_owner_all" ON public.lab_results
  FOR ALL USING (auth.uid() = owner_id) WITH CHECK (auth.uid() = owner_id);

CREATE POLICY "lab_results_partner_select" ON public.lab_results
  FOR SELECT USING (public.has_partner_permission(owner_id, 'exames'));

-- suggestion_feedbacks
CREATE POLICY "suggestion_feedbacks_self_all" ON public.suggestion_feedbacks
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);

-- sync_mutations
CREATE POLICY "sync_mutations_self_all" ON public.sync_mutations
  FOR ALL USING (auth.uid() = user_id) WITH CHECK (auth.uid() = user_id);
