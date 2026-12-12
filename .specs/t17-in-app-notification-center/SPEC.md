# SPEC: Central interna de notificações do casal

- **Slug:** `t17-in-app-notification-center`
- **Status:** IMPLEMENTATION
- **Plataformas:** Compose Multiplatform (Android/Desktop); integração remota futura preparada por interface

## 1. Contexto & Objetivo

O botão de notificações deve abrir uma central interna que classifica mensagens recebidas do parceiro e permite consultar o conteúdo sem expor fotos ou indiretas no alerta resumido.

### IN
- Trocar o sino por um ícone vetorial de pão de forma, acessível e coerente com Aura.
- Abrir a central interna com categorias de cutucadas/indiretas e fotos recebidas.
- Submenus com ícones, histórico de motivos/textos de presets e galeria de fotos recebidas.
- Protótipo web navegável com o mesmo ícone e fluxo para inspeção no navegador; conteúdo demonstrativo identificado como prévia.
- Avisos apenas dentro do app nesta etapa; remover notificações locais do sistema operacional.
- Definir contratos neutros para payload e adaptador de entrega remota, sem credenciais nem fornecedor instalado.
- Documentar o inbox autenticado existente como fonte de verdade para a central e futuro push.

### OUT
- Provisionar Firebase/APNs, tokens de dispositivo, credenciais, envio de push ou entrega garantida em segundo plano.
- Alterar persistência/API de mensagens existentes.

## 2. Modelos de Domínio & Persistência

- Reutiliza `CoupleChatItem.Nudge(id, preset, presetId, timestamp, incoming)` e `CoupleChatItem.Photo(id, image, timestamp, incoming)`.
- Categorias derivadas do histórico sincronizado, filtrando `incoming == true`; nenhuma persistência nova no dispositivo ou servidor.
- `PushNotificationPayload`: identificador da mensagem, vínculo, categoria (`nudge`/`photo`), data de criação e texto discreto opcional. Não inclui imagem, conteúdo de indireta nem dado clínico.
- `RemoteNotificationProvider`: interface futura para registrar token e encaminhar payload; nenhuma implementação ativa nesta entrega.

## 3. Contratos de API & Interfaces

- API existente permanece: `GET /api/v1/couple/messages?after=<RFC3339>`, Bearer JWT; inbox autenticado fornece conteúdo para a central.
- Interface Compose: `AppOverlay.NOTIFICATION_CENTER`, `NUDGE_INBOX` e `PHOTO_INBOX`; ações de voltar retornam à central e fechar retorna à tela anterior.
- Botão superior mantém descrição acessível “Notificações”; ícone de pão de forma desenhado como vetor Canvas.
- O alerta interno resume somente tipo recebido; os detalhes aparecem apenas após entrar na categoria.
- Contrato local futuro: provider registra token de instalação, recebe payload tipado e remove o registro; o token é encaminhado ao backend autenticado quando essa integração for ativada. O app atual não instancia provider.

## 4. Regras de Negócio & Invariantes

- Somente mensagens recebidas (`incoming`) aparecem como notificações da central; mensagens enviadas continuam no chat.
- Categoria de cutucadas mostra título do preset e sua indireta; categoria de fotos mostra imagens recebidas em grade e ampliação.
- A abertura da central não inicia envio nem exibe conteúdo sensível em banner/resumo.
- Não solicitar permissão de notificações do sistema nem gerar alerta local durante esta etapa.
- A futura integração remota deve usar IDs de mensagem e vínculo como referência e nunca transportar foto ou texto sensível no payload de sistema.

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- Fotos e conteúdo afetivo são dados pessoais; permanecem atrás do inbox existente, autenticado e limitado ao vínculo ativo.
- Não incluir PII, foto, motivo de cutucada ou dados de ciclo em payload remoto ou logs.
- Nenhum token de instalação ou segredo é armazenado nesta etapa. Futura implementação deve ter consentimento, revogação e retenção documentados antes de ativar provedor.

## 6. Edge Cases & Modos de Falha

- Categorias vazias apresentam estado vazio explicativo e navegação de retorno.
- Foto inválida ou ausente é ignorada sem quebrar a galeria.
- Erro ou falta de rede mantém dados já carregados e não abre notificação do sistema.
- Usuário sem vínculo ativo vê estado vazio já tratado pelo fluxo de chat, sem conteúdo de outro vínculo.
- Pão de forma conserva área de toque mínima 44 dp e rótulo acessível.

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### AC-01 — Abrir central
- **Dado** o botão de notificações na tela inicial
- **Quando** a pessoa toca nele
- **Então** abre uma central interna com categorias de cutucadas e fotos
- **Alvo:** `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/screens/NotificationCenterScreen.kt`

### AC-02 — Ver cutucadas recebidas
- **Dado** que existem cutucadas recebidas
- **Quando** a pessoa abre a categoria de cutucadas
- **Então** vê o motivo/preset e a indireta, sem abrir o fluxo de envio
- **Alvo:** `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/screens/NotificationCenterScreen.kt`

### AC-03 — Ver fotos recebidas
- **Dado** que existem fotos recebidas
- **Quando** a pessoa abre a categoria de fotos
- **Então** vê as fotos em galeria dentro do app
- **Alvo:** `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/screens/NotificationCenterScreen.kt`

### AC-04 — Sem alerta no sistema
- **Dado** que uma mensagem chega durante a sincronização em primeiro plano
- **Quando** o inbox a recebe
- **Então** o app mostra somente o aviso interno e não solicita permissão nem cria notificação do sistema
- **Alvo:** `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/state/BrioAppController.kt`, `mobile/composeApp/src/androidMain/kotlin/com/briolove/app/ui/ImagePicker.android.kt`

### AC-05 — Preparação para push futuro
- **Dado** que FCM/APNs ainda não estão configurados
- **Quando** o aplicativo é compilado
- **Então** funciona sem credenciais e expõe contratos tipados sem ativar envio remoto
- **Alvo:** `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/notifications/RemoteNotificationProvider.kt`

### AC-06 — Atualização e visualização da galeria
- **Dado** que a pessoa abre a central ou uma categoria
- **Quando** existem mensagens novas no inbox ou uma foto na galeria
- **Então** o app sincroniza o inbox ao abrir e permite ampliar uma foto sem sair da central
- **Alvo:** `mobile/composeApp/src/commonMain/kotlin/com/briolove/app/screens/NotificationCenterScreen.kt`

### AC-07 — Prévia web navegável
- **Dado** o protótipo aberto no navegador
- **Quando** a pessoa clica no pão de forma e navega pelas categorias
- **Então** vê o mesmo fluxo de central, cutucadas e fotos, com conteúdo de demonstração identificado
- **Alvo:** `backend/web/index.html`
