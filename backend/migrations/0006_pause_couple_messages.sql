DROP POLICY IF EXISTS couple_messages_member_select ON public.couple_messages;
CREATE POLICY couple_messages_member_select ON public.couple_messages
  FOR SELECT USING (
    public.app_current_user_id() IN (sender_id, recipient_id)
    AND EXISTS (SELECT 1 FROM public.couple_links cl
      WHERE cl.id = link_id AND cl.status = 'active' AND cl.deleted_at IS NULL AND cl.paused_at IS NULL)
  );
