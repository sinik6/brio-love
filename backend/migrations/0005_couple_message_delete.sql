CREATE POLICY couple_messages_member_delete ON public.couple_messages
  FOR DELETE USING (public.app_current_user_id() IN (sender_id, recipient_id));
