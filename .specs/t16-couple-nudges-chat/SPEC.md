# SPEC: Cutucadas e chat visual do casal

- **Slug:** `t16-couple-nudges-chat`
- **Status:** PARCIAL (chat remoto e fotos implementados; avisos agora ficam somente no app; push remoto futuro pendente)
- **Plataformas:** Compose Multiplatform, Axum e PostgreSQL

## 1. Contexto & Objetivo

Dar ao casal uma forma rápida e privada de enviar sinais afetivos sem digitar texto livre e compartilhar fotos no chat.

### IN
- Tela dedicada de cutucadas com mensagens prontas, curtas, carinhosas e chamativas.
- Chat visual com captura pela câmera Android e seleção da galeria.
- Feedback/estado de notificação dentro do app.

### OUT atual
- Push garantido em segundo plano. O repositório não possui projeto FCM/APNs, tokens de dispositivo ou credenciais de provedor push.

## 2. Modelos & Persistência

- `CoupleChatItem`: `Nudge(id, preset, timestamp)` ou `Photo(id, ImageBitmap, timestamp)`; o cache visual é reconstruído do servidor.
- `couple_messages`: ID UUID, vínculo, remetente/destinatário, tipo, preset ou foto JPEG, criação e leitura; apagado ao encerrar o vínculo ou a conta.

## 3. Contratos & Interface

- `POST /api/v1/couple/messages`: Bearer JWT e ID UUID idempotente; aceita preset permitido ou foto JPEG até 2 MB; somente membros do vínculo ativo e não pausado.
- `GET /api/v1/couple/messages?after=<RFC3339>`: retorna histórico do vínculo e marca mensagens recebidas como lidas.
- O cliente sincroniza a cada 15 segundos enquanto o app está executando; mensagens recebidas geram aviso interno. Os detalhes ficam na central T17 e não são enviados ao sistema operacional nesta etapa.
- Tela de cutucadas sem campo de texto livre; cards prontos levam ao chat.
- Chat permite câmera Android e galeria. As fotos devem continuar privadas ao casal.
- Push remoto requer token de plataforma e consentimento do destinatário.

## 4. Regras de Negócio & Invariantes

- Cutucada usa somente preset selecionado; texto livre não é aceito.
- Fotos e mensagens não aparecem como dados de saúde nem são compartilhadas por categoria clínica.
- O cliente confirma envio somente após resposta do backend; push quando o app está encerrado não é garantido.

## 5. Conformidade LGPD & Segurança

- Fotos são dados pessoais; são transmitidas por HTTPS em produção e protegidas por autenticação, vínculo ativo/RLS e limite de tamanho.
- O encerramento do vínculo apaga mensagens e fotos do servidor.
- Push futuro deve usar payload discreto, sem foto, indireta ou dado clínico; credenciais e consentimento ainda não estão configurados.

## 6. Edge Cases & Modos de Falha

- Permissão da câmera negada: manter seleção da galeria disponível.
- Câmera indisponível ou foto cancelada: não criar item.
- Reinício encerra o histórico local atual; persistência será definida com o backend.

## 7. Critérios de Aceite

### AC-01 — Presets sem texto livre
- **Dado** a tela dedicada de cutucadas
- **Quando** a pessoa escolhe um card
- **Então** o card aparece no chat sem exibir editor de mensagem
- **Verificação:** compilação Compose Android/Desktop e `:composeApp:desktopTest`.

### AC-02 — Fotos no chat sincronizado
- **Dado** o chat aberto
- **Quando** uma foto é capturada ou escolhida
- **Então** é enviada ao servidor e aparece na conversa dos dois dispositivos; cancelar/erro não cria item
- **Teste alvo:** `backend/tests/t16_couple_messages_test.rs` (persistência, leitura do parceiro, bloqueio de terceiros e pausa do vínculo).

### AC-03 — Aviso interno ao receber
- **Dado** destinatário em outro dispositivo
- **Quando** uma cutucada for enviada
- **Então** ela aparece como aviso interno e pode ser consultada na central, sem alerta do sistema operacional
- **Status:** Push confiável com o app encerrado depende de FCM/APNs e credenciais ainda não configuradas.
