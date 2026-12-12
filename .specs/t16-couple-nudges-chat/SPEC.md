# SPEC: Cutucadas e chat visual do casal

- **Slug:** `t16-couple-nudges-chat`
- **Status:** PARTIAL (experiência local implementada; entrega remota e push pendentes)
- **Plataformas:** Compose Multiplatform; backend remoto futuro

## 1. Contexto & Objetivo

Dar ao casal uma forma rápida e privada de enviar sinais afetivos sem digitar texto livre e compartilhar fotos no chat.

### IN
- Tela dedicada de cutucadas com mensagens prontas, curtas, carinhosas e chamativas.
- Chat visual com captura pela câmera Android e seleção da galeria.
- Feedback/estado de notificação dentro do app.

### OUT atual
- Transporte entre contas/dispositivos e persistência remota de mensagens/imagens.
- Push remoto. O repositório não tem endpoint de chat, token de dispositivo, provedor FCM/APNs nem fila de notificações.

## 2. Modelos & Persistência

- `CoupleChatItem`: união de `Nudge(preset, timestamp)` e `Photo(ImageBitmap, timestamp)`; atualmente apenas estado em memória local.
- Próxima fase remota exige entidade com ID, sender/recipient vinculados, tipo, preset ID ou referência de mídia, timestamps, entrega/leitura e política de retenção.

## 3. Contratos & Interface

- Sem contrato HTTP nesta fase parcial.
- Tela de cutucadas sem campo de texto livre; cards prontos levam ao chat.
- Chat permite câmera Android e galeria. As fotos devem continuar privadas ao casal.
- Push remoto requer token de plataforma e consentimento do destinatário.

## 4. Regras de Negócio & Invariantes

- Cutucada usa somente preset selecionado; texto livre não é aceito.
- Fotos e mensagens não aparecem como dados de saúde nem são compartilhadas por categoria clínica.
- O app não afirma entrega ao parceiro enquanto não houver transporte remoto.

## 5. Conformidade LGPD & Segurança

- Fotos são dados pessoais; a versão atual não envia nem persiste a imagem fora da memória do app.
- Transporte futuro deve usar autorização do vínculo ativo, TLS, URLs assinadas e limite de tamanho/tipo.
- Texto exibido na tela bloqueada deve respeitar Modo Discreto.

## 6. Edge Cases & Modos de Falha

- Permissão da câmera negada: manter seleção da galeria disponível.
- Câmera indisponível ou foto cancelada: não criar item.
- Reinício encerra o histórico local atual; persistência será definida com o backend.

## 7. Critérios de Aceite

### AC-01 — Presets sem texto livre
- **Dado** a tela dedicada de cutucadas
- **Quando** a pessoa escolhe um card
- **Então** o card aparece no chat sem exibir editor de mensagem
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/CoupleNudgesTest.kt`

### AC-02 — Fotos locais
- **Dado** o chat aberto
- **Quando** uma foto é capturada ou escolhida
- **Então** aparece na conversa local e cancelar/erro não cria item
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/CoupleNudgesTest.kt`

### AC-03 — Entrega remota
- **Dado** destinatário em outro dispositivo
- **Quando** uma cutucada for enviada
- **Então** ela chega no app e gera push conforme consentimento e Modo Discreto
- **Status:** Pendente de backend, credenciais e configuração do provedor push.
