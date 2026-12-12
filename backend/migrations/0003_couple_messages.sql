-- Mensagens afetivas são separadas dos dados clínicos e visíveis apenas ao vínculo ativo.
CREATE TABLE public.couple_messages (
  id UUID PRIMARY KEY,
  link_id UUID NOT NULL REFERENCES public.couple_links(id) ON DELETE CASCADE,
  sender_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  recipient_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
  kind TEXT NOT NULL CHECK (kind IN ('nudge', 'photo')),
  preset_id TEXT NULL,
  photo_data TEXT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  read_at TIMESTAMPTZ NULL,
  CHECK ((kind = 'nudge' AND preset_id IS NOT NULL AND photo_data IS NULL)
      OR (kind = 'photo' AND preset_id IS NULL AND photo_data IS NOT NULL))
);
CREATE INDEX couple_messages_inbox_idx ON public.couple_messages(recipient_id, created_at, id);
ALTER TABLE public.couple_messages ENABLE ROW LEVEL SECURITY;
CREATE POLICY couple_messages_member_select ON public.couple_messages
  FOR SELECT USING (public.app_current_user_id() IN (sender_id, recipient_id));
CREATE POLICY couple_messages_member_insert ON public.couple_messages
  FOR INSERT WITH CHECK (
    public.app_current_user_id() = sender_id
    AND EXISTS (
      SELECT 1 FROM public.couple_links cl
      WHERE cl.id = link_id AND cl.status = 'active' AND cl.deleted_at IS NULL
        AND cl.paused_at IS NULL
        AND (cl.owner_id = sender_id AND cl.partner_id = recipient_id
          OR cl.partner_id = sender_id AND cl.owner_id = recipient_id)
    )
  );
CREATE POLICY couple_messages_recipient_update ON public.couple_messages
  FOR UPDATE USING (public.app_current_user_id() = recipient_id)
  WITH CHECK (public.app_current_user_id() = recipient_id);
