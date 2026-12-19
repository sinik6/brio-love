# SPEC: Auditoria & Reestruturação de Navegação, Deduplicação de Telas, Regras de Estado e Copywriting Editorial (`t18-navigation-dedup-ux-copy-overhaul`)

- **Slug:** `t18-navigation-dedup-ux-copy-overhaul`
- **Status:** `APPROVED`
- **Data:** `2026-12-19`
- **Arquitetura Alvo:** `Frontend (Kotlin Multiplatform / Compose Multiplatform + Shared Domain Taxonomy) & Docs`

---

## 1. Contexto & Objetivo

### 1.1 Diagnóstico Consolidado da Auditoria de Produto, UX e Código

Uma auditoria exaustiva de ponta a ponta em todas as telas, overlays, componentes compartilhados, controlador de estado (`BrioAppController.kt`) e taxonomia (`ClinicalCycleTaxonomy.kt`) identificou **27 defeitos estruturais** distribuídos em cinco categorias críticas:

#### A. Opções Repetidas que Levam ao Mesmo Destino e Telas Inteira Duplicadas
1. **Triplicação do `QuickLogSheet` na `TodayScreen.kt` (com CTA mentiroso):**
   - `GoldenPhaseHeroWidget` (`TodayScreen.kt:253-258`), `AuraMoodSummaryCard` (`TodayScreen.kt:285-291`) e `AuraQuickLogCard` (`TodayScreen.kt:298`) abrem todos o mesmo `QuickLogSheet`.
   - Nos dias `1..5` do ciclo, o CTA do Hero exibe **"Editar datas da menstruação"**, mas abre `QuickLogSheet` ("Registrar sintomas"), que **não possui seletor de datas nem nível de fluxo menstrual**.
   - Paralelamente, o diário completo (`DailyLogScreen.kt`, 60+ opções) não possui nenhum ponto de entrada direto na `TodayScreen`, ficando escondido em `Calendário` e `Configurações`.
2. **Duplicação do `AssistantSheet` na `TodayScreen.kt`:**
   - `AuraAssistantBar` (`TodayScreen.kt:280-283`) e `AuraStoryCard("Assistente de Saúde")` (`TodayScreen.kt:306-312`) abrem o mesmo `AssistantSheet` na mesma rolagem.
   - Dentro do `AssistantSheet` (`TodayScreen.kt:664-672`), os chips `"Inchaço na fase lútea?"` (exibido mesmo fora da fase lútea) e `"O que comer hoje?"` atribuem exatamente a mesma string (`profile.nutritionAndMovementPtBr`).
3. **Duplicação entre `AuraHomeTopBar` e `AuraBottomNav` sempre visível:**
   - Com a `AuraBottomNav` permanentemente visível nas 5 abas, a `AuraHomeTopBar` (`TodayScreen.kt:200-205`, `AuraHomeComponents.kt:86,100`) repete atalhos para `AppPrimaryTab.COUPLE` (logo com `contentDescription = "Configurações"`) e `AppPrimaryTab.CALENDAR` (ícone de calendário), além do `AuraStoryCard("Guia Diário")` (`TodayScreen.kt:304`) que apenas troca para `AppPrimaryTab.DIARY` ("Meu Corpo").
4. **Duplicação crítica e colisão de navegação em `PrivacyAccountScreen.kt` (Aba "Casal" vs Título "Configurações"):**
   - A linha **"Ajuda"** (`PrivacyAccountScreen.kt:251-253`) e a linha **"Privacidade do casal"** (`PrivacyAccountScreen.kt:268-270`), separadas por apenas 16 linhas na mesma tela, abrem **exatamente o mesmo overlay** `AppOverlay.COUPLE_PERMISSIONS` (`CouplePermissionsScreen`). Não existe tela de Ajuda.
   - A linha **"Gráficos e relatórios"** (`PrivacyAccountScreen.kt:220-222`) abre `AppOverlay.HORMONES_REPORT`, que renderiza **a mesmíssima `HormonesAndReportScreen`** já montada na aba primária `AppPrimaryTab.DIARY` ("Meu Corpo") (`BrioComposeApp.kt:194` vs `233`). **Bug bloqueante:** o botão `"Voltar"` de `HormonesAndReportScreen.kt:134` executa `controller.activeTab = AppPrimaryTab.TODAY` **sem limpar `controller.activeOverlay = null`**, deixando o overlay travado na tela.
   - A linha **"Ciclo e ovulação"** (`PrivacyAccountScreen.kt:223-225`) apenas redireciona para `AppPrimaryTab.CALENDAR`, já presente na barra inferior.
   - **Edição de Avatar duplicada na mesma tela:** `PremiumCard` (`PrivacyAccountScreen.kt:116-118, 620-644`) e o card `"Avatares do Casal"` (`PrivacyAccountScreen.kt:302-363`) abrem o mesmo `AvatarCustomizerSheet`.
   - **Card escuro de perfil duplicado e contraditório:** `PrivacyAccountScreen.kt:552-705` ("Nosso Espaço", avatar vetorial, `"Ana · Titular"`) e `CouplePermissionsScreen.kt:78-150` ("Privado a Dois", círculo com letra `"A"`, `"ana@cicloadois.app"`, `"SQLCipher + Postgres 17"`).
5. **Botões "Voltar" (`←`) e "Fechar" (`✕`) indevidos em abas primárias de 1º nível:**
   - `PhasesScreen.kt:114`, `HormonesAndReportScreen.kt:134` e `PrivacyAccountScreen.kt:93` exibem botões de fechar/voltar para `TODAY` apesar de serem abas raiz da `AuraBottomNav`.

#### B. Tela Inteira Órfã (Dead Feature) e Fragmentação de Fluxos
6. **`CoupleConnectionScreen.kt` (`AppOverlay.PARTNER_NUDGES` e `AppOverlay.COUPLE_CHAT`) está 100% inacessível no app mobile:**
   - Mapeada em `BrioComposeApp.kt:234`, mas **nenhum botão ou card em nenhuma tela do app** define `activeOverlay = AppOverlay.PARTNER_NUDGES` ou `COUPLE_CHAT`. O usuário consegue ver itens recebidos em `NotificationCenterScreen`, mas não consegue abrir a tela de enviar cutucadas ou fotos ao par.
7. **Fragmentação e bug aditivo em Relação Íntima e Menstruação:**
   - Em `CalendarScreen.kt:252-307`, tocar nas pills `"Teve sexo"`, `"2 orgasmos"` ou `"3+ orgasmos"` invoca `logIntimacyEvent(...)`, que **empilha novos eventos na lista** (`intimacyEvents.add(0, ev)`), enquanto `orgasmCountOn(date)` **soma** todos os eventos da data (`.sumOf`). Tocar em `"Teve sexo"` (1) e depois `"2 orgasmos"` resulta em `3` orgasmos, sem opção de desmarcar.
   - Em `IntimacyScreen.kt:56`, o campo de data inicia **hardcoded em `"2026-12-14"`** em um `BasicTextField` cru (`"AAAA-MM-DD"`), desconectado da data selecionada e sem `DatePickerDialog`.
   - Em `CalendarScreen.kt:195-213`, tocar em `"Menstruação ativa"` regrava `FlowLevel.MEDIO` sem permitir desmarcar ou editar término/fluxo.
   - Em `CalendarScreen.kt:332-335`, a grade completa de 12 botões `BotanicalTips4x3Grid` é repetida com título fixo `"Dicas e rituais para hoje"` (mesmo ao inspecionar outras datas) e `onToggleTip = {}` (12 botões clicáveis que não fazem nada).

#### C. Controles Falsos (Placebos), Mocks Hardcoded em Produção e Regras de Estado Quebradas
8. **Modo Gestação falso (`PrivacyAccountScreen.kt:155-210`):** pills `"Minha meta: Acompanhar meu ciclo | Engravidar | Acompanhar gravidez"` alteram `controller.goalMode` (não lido em lugar nenhum do app). Ao clicar em `"Acompanhar gravidez"`, exibe `"MODO GESTAÇÃO ATIVO · 11 semanas · 1 dia · O painel Hoje agora exibe o acompanhamento semanal da gestação"` — afirmação falsa e semana estática hardcoded.
9. **Toggle falso `"Código de acesso"` (`PrivacyAccountScreen.kt:239-243`):** alterna `pinLockEnabled` em memória sem cadastrar PIN, sem persistir e sem bloquear acesso.
10. **Toggle enganoso `"Lembretes"` (`PrivacyAccountScreen.kt:244-250`):** o rótulo diz `"Lembretes"`, mas altera `discreetNotificationsEnabled` (Modo Discreto). Desligar `"Lembretes"` achando que silencia avisos na verdade **desativa o Modo Discreto** e expõe textos explícitos.
11. **Biometria falsa hardcoded em `HormonesAndReportScreen.kt:243-255`:** exibe `"36,48 °C · Temp. Basal"` (ignorando a TCB real salva no diário) e `"4.820 · Passos hoje"` (sem sensor/integração), enquanto esconde `AuraDayScrubber` (`linha 380`, código morto), `labResults`/`addLabResult` e a exportação de relatório PDF/JSON.
12. **Badges falsas de sintomas/humor na `TodayScreen.kt:177-184` e pré-seleção fantasma:** quando não há diário registrado no dia, a Home exibe 6 badges falsas como se registradas hoje (`"Sensível"`, `"Calma"`, `"Safada"`, `"Inchaço / Retenção"`, `"Carinho sem pressa"`, `"Chocolate / Cacau"`), e `QuickLogSheet`/`DailyLogScreen` pré-selecionam `"calma"` sem ação da usuária.
13. **`MenstrualCheckInModal` (`TodayScreen.kt:112-113, 151-155, 334-362`):** guarda `menstrualCheckInDismissed` apenas em `remember` local (reabrindo toda vez que a usuária alterna de aba e volta para `Hoje`), dispara mesmo na visão de `parceiro` e, ao confirmar `"Sim, estou"`, **não chama `recordCyclePeriod`**.
14. **`PhasesScreen.kt:75-81, 147-149, 306`:** exibe dia fixo hardcoded do nó (`"Hoje · Dia 18"` mesmo quando a usuária está no Dia 21) e `onSelectPhase` é um bloco vazio (`node.phase?.let { }`).
15. **`CalendarScreen.kt` sem navegação entre meses:** preso no mês inicial, sem acionar `AuraMonthChevron`.
16. **Feedback invisível (`controller.banner` órfão):** 18 métodos do `BrioAppController` gravam `UiFeedbackBanner.Success`/`Error`, mas o banner só é renderizado em `OnboardingScreen.kt:278`.
17. **Nota privada some na UI (`DailyLogScreen.kt:122, 510`):** não carrega nota existente da data ao abrir e limpa o campo ao salvar sem fechar o overlay.
18. **Vazamento de privacidade na visão `parceiro`:** `TodayScreen` valida `canShowCyclePhase`, mas `PhasesScreen`, `HormonesAndReportScreen`, `CalendarScreen` e `PrivacyAccountScreen` exibem fases, calendário fértil, orgasmos e configurações clínicas da titular mesmo com `isLinkPaused == true` ou `sharePermissions` desligadas.
19. **Tema escuro inconsistente (`darkThemeEnabled`):** overlays (`BrioComposeApp.kt:227`) e cards usam `BrioPalette.BgIvory` e `Color.White` fixos em vez de `BrioPalette.SurfaceCard` / tokens adaptativos, quebrando contraste no modo escuro.

#### D. Problemas de Copywriting, Nomes Fofos Mal Calibrados, Jargão Frio de Engenharia e Semântica Visual
20. **Ícone de pão de forma (`AuraBreadStrokeIcon`) para Notificações (`AuraHomeComponents.kt:105`, `NotificationCenterScreen.kt:86`):** um pão de forma fatiado não comunica avisos nem carinho do casal, além de manter o ponto coral de não-lido permanentemente aceso mesmo com inbox vazia.
21. **Nomes fofos mal calibrados, confusos, pejorativos ou na categoria errada em `ClinicalCycleTaxonomy.kt:208-228` (quebrando o equilíbrio entre fofura de casal e clareza):**
   - O app possui nomes fofos excelentes que dão identidade carinhosa ao casal (como `"Modo chamego"`, `"Convite secreto"`, `"Saudade boa"`, `"Pausa a dois"`, `"Beijo pendente"`, `"Nosso cantinho"`, `"Chamego sem expectativa sexual"`, `"Chocolatinho"`, `"Sono gostoso"`), **que devem ser preservados**.
   - Porém, vários sintomas receberam apelidos ruins ou confusos: `"Bolotinha"` (`inchaco` — soa pejorativo com o corpo e não comunica retenção), `"Pele brilhosa"` (`acne` — confunde com `"Pele viçosa (glow)"` logo acima e esconde que é espinha/acne), `"Barriguinha lenta"` e `"Barriguinha solta"` (repetitivos/infantilizados demais), `"Fominha boa"` (`apetite_elevado` — nem sempre a fome de TPM é confortável), `"Safada"` (jogada em *Sintomas físicos / Corpo e Energia* ao lado de tontura e exibida travada por padrão na Home vazia, em vez de viver na seção de *Libido & Clima* com um nome cúmplice melhor calibrado como `"Fogosinha / No clima"`).
22. **Subtítulo falso no `QuickLogSheet` (`TodayScreen.kt:799-801`):** anuncia `"Sintomas e muco cervical"`, mas trunca `.take(8)`, omitindo 100% das opções de `SymptomGroup.MUCO_SINAIS`.
23. **Jargão frio de banco de dados e códigos de Spec destruindo o clima romântico/acolhedor nas telas:** `"Prioridade 1 · ..."` (`TodayScreen.kt:189`), `"SQLCipher + Postgres 17"` (`CouplePermissionsScreen.kt:129`), `"Visão Parceiro(a) · RLS filtrado"` / `"Opt-in granular"` (`CouplePermissionsScreen.kt:115`), `"(CA10)"` (`PrivacyAccountScreen.kt:511`), `"Bloqueio CA06:"` (`BrioAppController.kt:825`), `"(CA02)"` (`BrioAppController.kt:902`), `"Privacidade opt-in"` (`TodayScreen.kt:375`), `"Seu registro individual (titular)"` (`IntimacyScreen.kt:196`), `"enfileirado para sincronização"` (`BrioAppController.kt:639`), `"via API (N bytes)"` (`BrioAppController.kt:958`).
24. **Rótulos genéricos sem usar o nome de carinho do casal e erro gramatical:** `"Ela (Titular)"`, `"Ele (Parceiro)"`, `"por ele"`, `"Cancelado por ele"` (`PrivacyAccountScreen.kt:335,354`, `BrioCanvasGraphics.kt:1971,2010` — ignorando `userName` cadastrado e soando ríspido em `"Cancelado"`) e `"apenas se sintomas estiver liberado"` (`DailyLogScreen.kt:468`).

---

### 1.2 Escopo

- **Escopo IN:**
  - Implementar arquitetura de informação **"Uma Ação = Uma Casa Canônica"** nas 5 abas primárias (`Hoje`, `Fases`, `Meu Corpo`, `Calendário`, `Casal & Conta`) e nos overlays modais, eliminando todas as entradas duplicadas, overlays redundantes (`AppOverlay.HORMONES_REPORT`, `MoreDestination`) e botões `Voltar`/`Fechar` de abas raiz.
  - Conectar a tela órfã `CoupleConnectionScreen` (`PARTNER_NUDGES` / `COUPLE_CHAT`) a pontos de entrada claros na TopBar de `Hoje`, na `NotificationCenterScreen` e na aba `Casal & Conta`.
  - Unificar o fluxo de registro diário (eliminando a triplicação do `QuickLogSheet`, roteando edição de menstruação para seletor real de período/fluxo e abrindo `DailyLogScreen` contextualizado por seção/data).
  - Remover todos os controles falsos/placebos (`Minha meta` / `Modo Gestação 11 semanas`, `Código de acesso` sem PIN, biometria hardcoded `"36,48 °C"` e `"4.820 Passos"`), corrigindo `"Lembretes"` para `"Modo discreto nos avisos"`.
  - Expor em `Meu Corpo` (`HormonesAndReportScreen`) o scrubber de dias `1..N`, TCB/LH reais do diário, registro de exames laboratoriais (`labResults`) e exportação clínica (`PDF`/`JSON`).
  - Tornar `CalendarScreen` navegável entre meses/anos, idempotente na marcação/remoção de menstruação e relação íntima, e sem grade de 12 botões mortos.
  - Aplicar guarda consistente de privacidade do parceiro (`ShareCategory` + `isLinkPaused`) em **todas** as 5 abas, renderizar `UiFeedbackBanner` globalmente no `AuthenticatedAppShell` e corrigir superfícies do modo escuro.
  - Executar revisão cuidadosa de copywriting **preservando o clima fofo, romântico e cúmplice de casal** (mantendo os nomes fofos que já funcionam, lapidando os apelidos confusos/pejorativos para versões fofas e claras na UI, separando `clinicalReportLabelPtBr` apenas para exportação médica PDF, e trocando jargões frios de engenharia por mensagens carinhosas).
  - Corrigir a visibilidade da barra de status e navegação do Android (`enableEdgeToEdge` + `WindowInsetsControllerCompat` dinâmico) para que bateria, rede, Wi-Fi e relógio apareçam escuros sobre telas claras e brancos sobre telas escuras/musgo/foto ampliada, eliminando janelas `Dialog` redundantes e conflitos de gestos (`detectHorizontalDragGestures` em sliders e `handleBackPress()` hierárquico).
  - Atualizar `docs/ARCHITECTURE_SDD_FLOWS.md` (e sincronizar rótulos equivalentes no preview `backend/web/index.html` quando aplicável à documentação visual).

- **Escopo OUT:**
  - Implementar motor obstétrico real de acompanhamento gestacional (40 semanas) ou integração com Health Connect / Apple HealthKit para contagem de passos.
  - Implementar tela de bloqueio biométrico/PIN criptográfico no SO (o toggle placebo será removido até existir spec dedicada de cofre local).
  - Alterar schemas de tabelas existentes no PostgreSQL (`backend/migrations/`) ou contratos HTTP já consolidados no backend Rust.

---

## 2. Modelos de Domínio & Persistência

Nenhuma migração destrutiva de banco de dados é necessária. A persistência local utiliza a tabela `app_preference(pref_key TEXT PRIMARY KEY, pref_value TEXT NOT NULL)` já existente no SQLDelight (`BrioDatabase`) e mutações existentes em `CycleAndDiaryRepository`.

| Entidade / Estado | Campo / Chave | Tipo | Constraints / Defaults | PII / LGPD |
| :--- | :--- | :--- | :--- | :--- |
| `AppPrimaryTab` | `TODAY`, `MORE`, `DIARY`, `CALENDAR`, `COUPLE` | `Enum` | Rótulos canônicos: `"Hoje"`, `"Fases"`, `"Meu Corpo"`, `"Calendário"`, `"Casal"` | `NONE` |
| `AppOverlay` | `COUPLE_PERMISSIONS`, `INTIMACY`, `DAILY_LOG`, `PARTNER_NUDGES`, `COUPLE_CHAT`, `NOTIFICATION_CENTER`, `NUDGE_INBOX`, `PHOTO_INBOX`, `CLINICAL_HELP` | `Enum` | **Removido** `HORMONES_REPORT` (duplicata da aba `DIARY`); **adicionado** `CLINICAL_HELP` (avisos clínicos, privacidade e suporte real); **removido** `MoreDestination` | `NONE` |
| `DiarySectionFilter` | `ALL`, `FLOW`, `MOODS`, `BODY`, `LIBIDO`, `NOTES` | `Enum` | Permite abrir `DAILY_LOG` focado diretamente em `"Menstruação e fluxo"` (`FLOW`) quando acionado por `"Editar menstruação"` | `NONE` |
| `app_preference` | `"dismissed_menstrual_checkin_date"` | `TEXT` (`ISO-8601 LocalDate`) | Impede reabertura repetida do `MenstrualCheckInModal` na mesma data ao trocar de abas | `NONE` |
| `app_preference` | `"discreet_notifications_enabled"` | `TEXT` (`"true"` / `"false"`) | Default `"true"`; sincronizado com `usuario_local.modo_discreto` | `NONE` |
| `BrioAppController` | `calendarYear` / `calendarMonth` | `Int` / `Int` | `calendarYear` mutável (`1920..2100`), `calendarMonth` (`1..12`), navegáveis via `shiftCalendarMonth(deltaMonths: Int)` e `jumpCalendarToToday()` | `NONE` |
| `BrioAppController` | `dailyLogInitialSection` | `DiarySectionFilter` | Default `DiarySectionFilter.ALL`; limpo para `ALL` quando `activeOverlay == null` | `NONE` |
| `BrioAppController` | `intimacyTargetDate` | `LocalDate?` | Data alvo ao abrir `AppOverlay.INTIMACY` a partir de `Hoje` ou `Calendário`; default `activeTodayDate` (nunca `"2026-12-14"` fixo) | `NONE` |
| `ClinicalCycleTaxonomy` | `labelPtBr` & `clinicalReportLabelPtBr` | `String` | Chaves internas (`key`) **preservadas** (`"safada"`, `"cansaco"`, `"inchaco"`, `"acne"`, `"constipacao"`, `"intestino_solto"`, `"apetite_elevado"`, `"sono_reparador"`, `"insonia"`). **Padrão Dual-Label:** `labelPtBr` mantém o tom fofo, carinhoso e claro na UI diária do casal; `clinicalReportLabelPtBr` (opcional, default `= labelPtBr`) fornece o termo médico técnico exclusivamente na geração do relatório PDF/JSON para ginecologista | `PHI (Catálogo estático: NONE)` |

- **Estratégia de Migração Zero-Downtime:**
  - Todas as chaves persistidas em `registro_diario` e `ExternalTaxonomyMapper` permanecem inalteradas (`"inchaco"`, `"cansaco"`, `"safada"`, etc.), garantindo zero quebra de dados históricos ou importações do Flo/Clue, enquanto a UI exibe os nomes fofos lapidados e o PDF clínico usa `clinicalReportLabelPtBr`.

---

## 3. Contratos de API & Interfaces

Não há alteração de endpoints HTTP no backend Rust (`/api/v1/*` permanece intacto). Abaixo estão os contratos formais de navegação, estado e componentes de UI do cliente Compose Multiplatform.

### 3.1 Matriz Canônica de Arquitetura de Informação ("1 Destino = 1 Casa")

| Destino / Funcionalidade | Casa Canônica Única | Ponto(s) de Entrada Permitidos | Entradas Duplicadas / Inválidas Removidas |
| :--- | :--- | :--- | :--- |
| **Visão do Dia & Rituais** | Aba 0: `TodayScreen` (`AppPrimaryTab.TODAY`) | `AuraBottomNav[0]` | Botões `Voltar`/`Fechar` falsos nas abas `Fases`, `Meu Corpo` e `Casal` |
| **Jornada das 4 Fases (Curva-S)** | Aba 1: `PhasesScreen` (`AppPrimaryTab.MORE`) | `AuraBottomNav[1]` | — |
| **Curva Hormonal, TCB/LH, Exames & PDF/JSON** | Aba 2: `HormonesAndReportScreen` (`AppPrimaryTab.DIARY` — `"Meu Corpo"`) | `AuraBottomNav[2]` | `AppOverlay.HORMONES_REPORT`; linha `"Gráficos e relatórios"` em `Casal`; `AuraStoryCard("Guia Diário")` redundante na Home |
| **Calendário Mensal Navegável** | Aba 3: `CalendarScreen` (`AppPrimaryTab.CALENDAR`) | `AuraBottomNav[3]` | Ícone duplicado de Calendário na `AuraHomeTopBar`; linha `"Ciclo e ovulação"` em `Casal` |
| **Perfil do Casal, Vínculo, Permissões & Conta** | Aba 4: `PrivacyAccountScreen` (`AppPrimaryTab.COUPLE` — `"Casal"`) | `AuraBottomNav[4]` | Botão logo `"Configurações"` na `AuraHomeTopBar`; linha `"Ajuda"` apontando para `COUPLE_PERMISSIONS`; 2º card `"Avatares do Casal"`; 2º card escuro em `CouplePermissionsScreen` |
| **Diário Completo & Fluxo Menstrual** | Overlay: `DailyLogScreen` (`AppOverlay.DAILY_LOG`) | 1) CTA do Hero em `Hoje` (`FLOW` nos dias 1..5 ou `ALL` nos demais); 2) Card `"Registros do dia"` em `Hoje`; 3) Botão `"Editar diário desta data"` em `Calendário` | Triplicação de `QuickLogSheet` (`Hero` + `MoodCard` + `AuraQuickLogCard`) e linha `"Diário completo"` perdida em `Privacidade & dados` |
| **Registro Detalhado de Relação Íntima** | Overlay: `IntimacyScreen` (`AppOverlay.INTIMACY`) | 1) Card de ação rápida `"Registrar relação"` em `Hoje`; 2) Link `"Detalhes e proteção"` no card do dia em `Calendário` | Linha `"Relações e intimidade"` escondida em `Privacidade & dados` com data fixa `"2026-12-14"` |
| **Cutucadas & Chat de Fotos do Casal** | Overlay: `CoupleConnectionScreen` (`AppOverlay.PARTNER_NUDGES` / `COUPLE_CHAT`) | 1) Botão `"Conexão do casal"` (`CHAT_HEART`) na `AuraHomeTopBar`; 2) CTA `"Enviar cutucada ou foto"` dentro de `NotificationCenterScreen`; 3) Card `"Conexão & Cutucadas"` na aba `Casal` | *(Antes órfã: 0 entradas no app)* |
| **Central de Recebidos do Casal** | Overlay: `NotificationCenterScreen` (`AppOverlay.NOTIFICATION_CENTER`) | 1) Ícone de Sino (`AuraBellStrokeIcon`) na `AuraHomeTopBar`; 2) Toque no banner `inAppNotification` | Ícone sem sentido de pão de forma (`AuraBreadStrokeIcon`) e dot coral estático sem mensagens não lidas |
| **Guia Fisiológico do Ciclo** | BottomSheet: `CycleGuideSheet` (em `TodayScreen`) | Único: barra `AuraAssistantBar` em `Hoje` | 2º gatilho duplicado `AuraStoryCard("Assistente de Saúde")` |
| **Avisos Clínicos, Privacidade & Suporte** | Overlay/Sheet: `ClinicalHelpSheet` (`AppOverlay.CLINICAL_HELP`) | Linha `"Sobre, avisos clínicos e ajuda"` na aba `Casal` | Redirecionamento errado de `"Ajuda"` para `COUPLE_PERMISSIONS` |

### 3.2 Contratos de Métodos em `BrioAppController`

```kotlin
enum class DiarySectionFilter { ALL, FLOW, MOODS, BODY, LIBIDO, NOTES }

// Navegação canônica para o Diário sem duplicação de sheets truncados
fun openDailyLog(
    date: LocalDate = activeTodayDate,
    section: DiarySectionFilter = DiarySectionFilter.ALL,
)

// Navegação canônica para Relação Íntima com data contextual
fun openIntimacyLog(date: LocalDate = activeTodayDate)

// Navegação mensal real do Calendário (suporta virada de ano Dezembro <-> Janeiro)
fun shiftCalendarMonth(deltaMonths: Int)
fun jumpCalendarToToday()

// Marcação/desmarcação idempotente de dia menstrual no Calendário
fun toggleMenstrualDay(date: LocalDate, defaultFlow: FlowLevel = FlowLevel.MEDIO)

// Upsert/remoção idempotente de relação rápida no Calendário (sem soma infinita!)
fun setQuickIntimacyForDate(date: LocalDate, orgasmBucket: Int?) // null = remover; 1 = teve relação; 2 = 2 orgasmos; 3 = 3+

// Verificação centralizada de autorização visual para perfil parceiro (Zero-Trust UI)
fun canPartnerAccess(category: ShareCategory): Boolean

// Dispensa persistida do check-in menstrual por data
fun dismissMenstrualCheckInForToday()
val shouldShowMenstrualCheckIn: Boolean

// Contagem real de itens recebidos não lidos para badge do sino
val unreadIncomingCount: Int

// Foto ampliada na galeria (in-window lightbox, sem Dialog separado que quebra status bar)
var enlargedPhoto: CoupleChatItem.Photo?

// Luminância do topo/base para sincronizar ícones de bateria/rede no Android Edge-to-Edge
val isDarkTopSystemBar: Boolean
val isDarkBottomSystemBar: Boolean

// Retorno hierárquico de botão/gesto Voltar (Android Predictive Back & Desktop Esc)
val canHandleBackPress: Boolean
fun handleBackPress(): Boolean
```

---

## 4. Regras de Negócio & Invariantes

- **`INV-01` (Proibição de Controles Placebo e Dados Biométricos Falsos):** Nenhum componente de UI pode exibir métricas fisiológicas estáticas inventadas (`"36,48 °C"`, `"4.820 Passos"`, `"11 semanas · 1 dia"`) nem toggles sem implementação funcional (`"Código de acesso"`, `"Minha meta: Gravidez"`). Quando a usuária não registrou Temperatura Basal ou Teste de LH no dia, `HormonesAndReportScreen` deve exibir `"Não registrada"` com atalho direto `openDailyLog(today, DiarySectionFilter.NOTES)`.
- **`INV-02` (Proibição de Registros Fantasmas / Pré-seleção Não Consentida):** Quando `getDailyLogForDate(date) == null`, `TodayScreen` **jamais** pode renderizar badges fictícias (`"Sensível"`, `"Calma"`, `"Safada"`, etc.) e `DailyLogScreen` **jamais** pode pré-selecionar `"calma"` automaticamente. Estados sem registro exibem empty state claro e neutro.
- **`INV-03` (Abas Primárias Sem Botão Voltar/Fechar):** Nenhuma das 5 telas montadas diretamente como abas raiz de `AuraBottomNav` (`TodayScreen`, `PhasesScreen`, `HormonesAndReportScreen`, `CalendarScreen`, `PrivacyAccountScreen`) pode exibir botão `Voltar (←)` ou `Fechar (✕)` na barra superior. O gesto/botão físico `Back` do Android em abas diferente de `TODAY` permanece retornando para `TODAY` via `MainActivity.kt`.
- **`INV-04` (Coerência Semântica entre Rótulo de CTA e Destino):**
  - Se `ring.cycleDay <= 5`, o CTA do Hero em `TodayScreen` (`"Editar menstruação e fluxo"`) deve abrir `openDailyLog(activeTodayDate, DiarySectionFilter.FLOW)` (onde existem `FlowLevel` e registro/edição de ciclo).
  - No `MenstrualCheckInModal`, tocar em `"Confirmar início do período"` quando `confirmedPeriod == true` **deve** invocar atomicamente `recordCyclePeriod(today, null, FlowLevel.MEDIO)` + `saveDailyLogAndNote(...)` + `dismissMenstrualCheckInForToday()`. Tocar em `"Ainda não"` apenas invoca `dismissMenstrualCheckInForToday()` sem gravar ciclo nem reabrir ao trocar de aba no mesmo dia.
- **`INV-05` (Idempotência de Relação Íntima por Data no Calendário):** `setQuickIntimacyForDate(date, orgasmBucket)` substitui (upsert) ou remove (`orgasmBucket == null`) o registro rápido do ator autenticado naquela data, impedindo que cliques sucessivos em `"Teve relação"` e `"2 orgasmos"` somem `1 + 2 = 3`. Tocar novamente na opção já ativa limpa o registro rápido da data (com confirmação no banner).
- **`INV-06` (Interatividade Honesta na Curva-S e no Calendário):**
  - Em `PhasesScreen`, o rótulo `"Hoje · Dia X"` deve usar `controller.ringState.cycleDay` (nunca `node.day` estático). Tocar em qualquer um dos 4 nós de fase (`Menstruação`, `Folicular`, `Ovulação`, `Lútea`) seleciona `inspectedPhase` e atualiza o card de fisiologia/manejo da tela, distinguindo `"Fase atual · Dia ${ring.cycleDay}"` de `"Explorando · ${node.name}"`.
  - Em `CalendarScreen`, componentes puramente informativos (rituais sugeridos para uma data selecionada) **não** podem usar `BotanicalTips4x3Grid` de 12 botões com `onToggleTip = {}`; devem exibir apenas os 3–4 chips recomendados daquela data (`dayRituals`) sem falso estado clicável, e com título contextual `"Cuidados sugeridos para ${selDate.dayOfMonth}/${selDate.monthNumber}"` (nunca `"Dicas e rituais para hoje"` em outras datas).
- **`INV-07` (Feedback Global Visível):** `AuthenticatedAppShell` em `BrioComposeApp.kt` deve observar `controller.banner` (`UiFeedbackBanner.Success` e `UiFeedbackBanner.Error`), exibi-lo como toast/banner acessível (`LiveRegionMode.Polite`) acima da `AuraBottomNav` (inclusive sobre overlays ativos) e auto-limpá-lo para `UiFeedbackBanner.Idle` após `4_000 ms` ou toque de fechar.
- **`INV-08` (Diretriz de Tom de Voz Afetivo — "Clima Fofo e Cúmplice de Casal, Claro e Correto"):**
  - **Regra Geral:** O app **não** deve soar frio ou hospitalar. Os nomes fofos, acolhedores e românticos que dão alma ao casal são **preservados**. Apenas os apelidos ambíguos, pejorativos ou fora de categoria são lapidados para continuar fofos porém imediatos de entender, enquanto jargões técnicos/frios de programação são trocados por frases carinhosas. Para consultas médicas, a exportação PDF utiliza `clinicalReportLabelPtBr`.

#### `INV-08.A` — Patrimônio Afetivo Mantido (PROIBIDO remover ou esfriar estes nomes fofos)

| Contexto | Nomes Fofos Preservados Integralmente |
| :--- | :--- |
| **Espaços & Identidade do Casal** | `"Ciclo a Dois"`, `"Nosso Espaço"`, `"Nosso cantinho"` (chat de fotos e sinais), `"Um carinho de longe"` (envio de cutucadas), `"Novidades do casal"`, `"Seus sinais, guardados aqui"`, `"Cutucadas e indiretas"` |
| **Cutucadas (`CoupleConnectionScreen`)** | `"Modo chamego"` (*"Hoje eu aceito abraço demorado"*), `"Convite secreto"` (*"Que tal nosso cantinho favorito?"*), `"Saudade boa"`, `"Pausa a dois"` (*"Dez minutinhos só nossos?"*), `"Beijo pendente"`, `"Hoje no meu ritmo"`, `"Você escolhe"`, `"Só um sinal"` |
| **Mimos, Vontades & Bem-Estar** | `"Chamego sem expectativa sexual"`, `"Carinho sem pressa"`, `"Abraço longo e seguro"`, `"Carente de afeto"`, `"Chocolatinho"` (`doce`), `"Salgadinho crocante"` (`salgado`), `"Sono gostoso"` (`sono_reparador`), `"Pele viçosa (glow)"` (`pele_radiante`), `"Fisgada ovulatória"` (`dor_ovulatoria`) |

#### `INV-08.B` — Nomes Fofos Atuais que Estavam Ruins/Confusos → Lapidados no Mesmo Clima Fofo + Termo para PDF Médico

| Chave (`key` intacta) | Nome Atual (Problema) | Novo `labelPtBr` na UI (Fofo, Cúmplice & Claro) | `clinicalReportLabelPtBr` (Só no PDF Médico) |
| :--- | :--- | :--- | :--- |
| `inchaco` | `"Bolotinha"` *(soa pejorativo com o corpo e não indica retenção)* | **`"Corpo inchadinho"`** | `"Inchaço / Retenção hídrica"` |
| `acne` | `"Pele brilhosa"` *(confunde com `"Pele viçosa (glow)"` e esconde espinhas)* | **`"Pele sensível (acne)"`** | `"Acne / Oleosidade"` |
| `cansaco` | `"Preguicinha"` *(sozinho não diferencia preguiça boa de fadiga do ciclo)* | **`"Preguicinha e cansaço"`** | `"Fadiga / Cansaço"` |
| `constipacao` | `"Barriguinha lenta"` *(repetitivo/infantil demais)* | **`"Intestino preguiçoso"`** | `"Constipação intestinal"` |
| `intestino_solto` | `"Barriguinha solta"` *(repetitivo/infantil demais)* | **`"Barriga sensível (solta)"`** | `"Trânsito intestinal acelerado"` |
| `apetite_elevado` | `"Fominha boa"` *(na TPM a fome metabólica nem sempre parece "boa")* | **`"Fominha a mais"`** | `"Apetite aumentado"` |
| `nausea` | `"Estômago sensível"` *(vago: não deixa claro enjoo)* | **`"Enjoadinha / Estômago sensível"`** | `"Náusea / Enjoo"` |
| `insonia` | `"Sono picado"` *(bom, mas ganha precisão leve)* | **`"Sono picado ou leve"`** | `"Insônia / Sono fragmentado"` |
| `filme_ninho` | `"Filme e conforto em casa"` *(pode abraçar melhor o tom de casal)* | **`"Filminho e ninho em casa"`** | `"Repouso domiciliar"` |
| `safada` | `"Safada"` *(jogada em Sintomas Físicos ao lado de tontura e fixa na Home vazia)* | **`"Fogosinha / No clima"`** *(exibida na aba/grupo de **Libido & Clima**, nunca como badge falsa sem registro)* | `"Libido elevada"` |

#### `INV-08.C` — Textos Frios, Secos ou Jargões Técnicos → Reescritos com Carinho e Clareza de Casal

| Local | Texto Atual (Frio / Técnico / Errado) | Novo Texto Canônico (Clima de Casal + Correto) |
| :--- | :--- | :--- |
| `TodayScreen.kt:189` | `"Prioridade ${it.priority} · $text"` | Selo carinhoso por camada (sem número): **`"Pedido do coração · $text"`** (P1), **`"Cuidado especial hoje · $text"`** (P2), **`"Sintonia a dois · $text"`** (P3), **`"Dica da fase · $text"`** (P4) |
| `TodayScreen.kt:375` | `"Privacidade opt-in"` | **`"No tempinho dela"`** (*"Por enquanto, esses detalhes estão guardados só para ela — ou o compartilhamento está em uma pausa rápida."*) |
| `TodayScreen.kt:625` | `"Assistente Aura"` | **`"Guia do Ciclo & Casal"`** |
| `CalendarScreen.kt:266` | `"Teve sexo"` | **`"Momento a dois"`** (seguido de `"2 orgasmos"`, `"3+ orgasmos"`, `"Sem registro"`) |
| `PrivacyAccountScreen.kt:99` | `"Configurações"` (na aba `"Casal"`) | **`"Nosso Espaço & Conta"`** |
| `PrivacyAccountScreen.kt:245` | `"Lembretes"` *(invertia `discreetMode` por engano)* | **`"Avisos discretos na tela"`** (*"Protege a intimidade de vocês ocultando termos sensíveis nos alertas"*) |
| `PrivacyAccountScreen.kt:251` | `"Ajuda"` *(abria `COUPLE_PERMISSIONS` duplicado)* | **`"Cuidado clínico, privacidade e ajuda"`** (abre `CLINICAL_HELP`) |
| `PrivacyAccountScreen.kt:335,354` | `"Ela (Titular)"` / `"Ele (Parceiro)"` | **`"${userName.ifBlank { "Meu ciclo" }}"`** / **`"Meu par"`** |
| `BrioCanvasGraphics.kt:1971,2010` | `"por ele"` / `"Cancelado por ele"` *(ríspido)* | **`"mimo do par"`** / **`"ajustado com carinho"`** |
| `CouplePermissionsScreen.kt:115` | `"Visão Parceiro(a) · RLS filtrado"` / `"Titular dos dados · Opt-in granular"` | **`"Visão do seu par · Só o que foi compartilhado"`** / **`"Seu ciclo, seu ritmo · Você escolhe o que dividir"`** |
| `CouplePermissionsScreen.kt:129` | `"SQLCipher + Postgres 17"` | **`"Segredos protegidos só entre vocês"`** (ou **`"Conectados no Nosso Espaço"`** quando vinculado) |
| `PrivacyAccountScreen.kt:511` / `Controller` | `"(CA10)"`, `"Bloqueio CA06: ..."`, `"(CA02)"` | Sem códigos `CAxx`: **`"Vocês estão conectados! Tudo começa privado até você escolher o que dividir."`** / **`"Esse detalhe é individual — cada um registra o seu próprio momento."`** |
| `DailyLogScreen.kt:468` | `"Tornar esta nota visível ao parceiro (apenas se sintomas estiver liberado)"` | **`"Dividir esta notinha com meu par (precisa ter Sintomas liberado)"`** |
| `BrioAppController.kt:639,958` | `"...enfileirado para sincronização"` / `"...via API (N bytes)"` | **`"Tudo anotado com carinho no seu diário."`** / **`"Seu resumo do ciclo já está prontinho."`** |
| `AuraHomeComponents.kt:105` | `AuraBreadStrokeIcon` *(pão de forma)* | **`AuraBellStrokeIcon` / `CHAT_HEART`** (sino delicado com ponto coral somente quando `unreadIncomingCount > 0`) |

- **`INV-09` (Contraste Dinâmico da Barra de Status e Navegação Android — Bateria, Rede e Relógio Sempre Visíveis):**
  - `MainActivity.kt` + `res/values/styles.xml` (`Theme.BrioLove`) habilitam `enableEdgeToEdge` transparente (sem scrim cinza/escuro cobrindo o topo) e atualizam via `SideEffect` o `WindowInsetsControllerCompat`:
    - `isAppearanceLightStatusBars = !controller.isDarkTopSystemBar`
    - `isAppearanceLightNavigationBars = !controller.isDarkBottomSystemBar`
  - `isDarkTopSystemBar` é `true` exclusivamente quando `darkThemeEnabled == true`, `enlargedPhoto != null`, ou `(activeOverlay == null && activeTab == AppPrimaryTab.MORE && mossPhasesEnabled)`. Em todas as superfícies claras (`#FDF8F1` marfim, rosa menstrual claro, azul ovulatório claro), `isAppearanceLightStatusBars` é `true`, renderizando ícones escuros nítidos para bateria, sinal de rede, Wi-Fi e relógio.
  - O `Box` raiz de `BrioComposeApp` pinta o fundo atrás de `WindowInsets.safeDrawing` com a exata cor da superfície ativa do topo (`StudioBg`, `BgMoss`, `Color(0xF5000000)`, `BrioPalette.BgIvory` ou `animatedPhaseScheme.bg`), eliminando faixas de cor destoantes sob a barra de status.
- **`INV-10` (Isolamento de Gestos de Toque/Scroll e Retorno Hierárquico `handleBackPress`):**
  - `AuraSlider` e `AuraDayScrubber` utilizam `detectHorizontalDragGestures` (proibido `detectDragGestures` bidirecional dentro de `verticalScroll`), garantindo que o gesto de rolar a tela verticalmente nunca seja capturado por sliders.
  - `NotificationCenterScreen` e `CoupleConnectionScreen` renderizam diretamente na camada modal `AnimatedContent` de `BrioComposeApp` (sem `Dialog` de tela cheia aninhado, eliminando `DialogWindow` separada e duplo `windowInsetsPadding(WindowInsets.safeDrawing)`).
  - `handleBackPress()` resolve o gesto de voltar na ordem estrita: `enlargedPhoto != null` (fecha foto) -> `NUDGE_INBOX`/`PHOTO_INBOX` (volta à `NOTIFICATION_CENTER`) -> `COUPLE_CHAT` (volta a `PARTNER_NUDGES`) -> demais overlays (`activeOverlay = null`) -> abas `!= TODAY` (`activeTab = TODAY`).

---

## 5. Conformidade LGPD & Segurança (Zero-Trust)

- **Mapeamento de Dados Sensíveis (Art. 5º, II e Art. 11 da LGPD — Lei 13.709/2018):**
  - Dados de ciclo menstrual, sintomas físicos, muco cervical, temperatura basal, exames hormonais, humor, notas privadas e vida sexual (`IntimacyEventRecord`, orgasmos, métodos contraceptivos) constituem **dados pessoais sensíveis de saúde e vida sexual (PHI)**.
- **Guarda Zero-Trust Multi-Abas na Visão `parceiro` (`canPartnerAccess`):**
  - Quando `activeRole == "parceiro"`:
    - Se `isLinkPaused == true`, **todas** as 4 abas clínicas (`Hoje`, `Fases`, `Meu Corpo`, `Calendário`) devem renderizar o `PartnerPrivacyCard` informando pausa temporária, sem vazar curvas, dias férteis, calendário, orgasmos ou diário.
    - `PhasesScreen` exige `canPartnerAccess(ShareCategory.FASES) == true`.
    - `HormonesAndReportScreen` exige `canPartnerAccess(ShareCategory.FASES)` para a curva fisiológica e `canPartnerAccess(ShareCategory.EXAMES)` para a lista de `labResults` (ocultando sempre o formulário de inserção e exportação clínica da titular).
    - `CalendarScreen` filtra marcadores de ciclo por `ShareCategory.FASES`, resumo de humor por `ShareCategory.HUMOR`, sintomas por `ShareCategory.SINTOMAS` e corações/contagem de relação por `ShareCategory.RELACOES`, bloqueando botões de mutação (`Marcar menstruação`, `Abrir diário`) para o parceiro.
    - `PrivacyAccountScreen` oculta para o parceiro controles exclusivos de saúde da titular (`Contraceptivo hormonal`, `Importar histórico`, `Exportar resumo clínico`), mantendo visíveis apenas perfil/avatar do parceiro, vínculo, conexão/cutucadas, modo discreto, tema e exclusão da própria conta.
- **Proteção contra Desativação Acidental do Modo Discreto:**
  - A correção do rótulo `"Lembretes"` para `"Modo discreto nos avisos"` (com descrição explícita do efeito na privacidade de banners) elimina a falha de UX onde a pessoa usuária desativava o mascaramento de privacidade acreditando estar desligando notificações.
- **Mascaramento e Ausência de Vazamento em Logs/Banners:**
  - Nenhum banner global (`UiFeedbackBanner`) ou alerta interno (`inAppNotification`) pode exibir conteúdo de nota privada, foto ou detalhes clínicos/sexuais em texto aberto.

---

## 6. Edge Cases & Modos de Falha

1. **Virada de Ano na Navegação do Calendário (`shiftCalendarMonth`):**
   - Navegar para trás em Janeiro (`month = 1, delta = -1`) deve atualizar atomicamente para `Dezembro` de `calendarYear - 1`; navegar para frente em Dezembro (`month = 12, delta = +1`) deve avançar para `Janeiro` de `calendarYear + 1`, limpando `selectedCalendarDay` para o dia `1` (ou `today` se o mês alvo contiver `today`).
2. **Ciclos Longos ou Irregulares (> 28 dias) no Scrubber Hormonal e na Curva-S:**
   - `HormonesAndReportScreen` deve limitar o range do `AuraDayScrubber` a `1..maxOf(28, prediction.medianCycleLengthDays)` e `ring.cycleDay.coerceAtLeast(1)`, evitando truncar o indicador no Dia 28 quando a usuária estiver no Dia 31.
3. **Abertura e Fechamento de `DailyLogScreen` com Notas Existentes:**
   - Ao abrir `DailyLogScreen` para `targetDate`, se já existir nota em `privateNotes` para aquela data, o texto e a flag `shared` devem ser carregados no estado inicial; ao clicar em `"Salvar"`, os dados são persistidos, o overlay fecha (`activeOverlay = null`, `dailyLogTargetDate = null`, `dailyLogInitialSection = ALL`) e o `UiFeedbackBanner.Success` confirma a gravação no shell.
4. **Concorrência / Cliques Rápidos no Registro Rápido de Relação (`CalendarScreen`):**
   - Tocar repetidamente na mesma pill de relação (`"Teve relação"`, `"2 orgasmos"`, `"3+ orgasmos"`) remove o evento daquela data; trocar de `"Teve relação"` para `"2 orgasmos"` atualiza o registro existente do usuário na data sem duplicar entradas em `intimacyEvents`.
5. **Contraste WCAG 2.2 AA no Modo Escuro (`darkThemeEnabled = true`):**
   - O container de overlays em `BrioComposeApp.kt` e todos os cards editoriais (`AuraEditorialCard`, sheets, `PrivacyAccountScreen`, `CouplePermissionsScreen`, `IntimacyScreen`, `DailyLogScreen`, `NotificationCenterScreen`, `CoupleConnectionScreen`) devem usar tokens adaptativos do tema (`BrioPalette.BgIvory` / `BrioPalette.SurfaceCard` resolvidos conforme `darkThemeEnabled`) em vez de `Color.White` fixo, garantindo contraste mínimo `4.5:1` em textos normais.
6. **Envio de Cutucada/Foto Offline ou Sem Autenticação (`AUTH_FLOW_ENABLED = false`):**
   - Quando `jwtToken == null` em `CoupleConnectionScreen`, tocar em um cutuco ou foto exibe imediatamente o `UiFeedbackBanner` visível dentro do próprio Dialog/Shell orientando que é necessário vincular e autenticar o casal para envio remoto, ou registra em modo local de prévia sem falha silenciosa.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

| ID | Cenário Gherkin (`Dado / Quando / Então`) | Arquivo de Teste Alvo |
| :--- | :--- | :--- |
| `AC-01` | **Dado** que a usuária está em qualquer uma das 5 abas raiz (`Hoje`, `Fases`, `Meu Corpo`, `Calendário`, `Casal`), **Quando** a tela é renderizada, **Então** não existem botões `"Voltar"` ou `"Fechar"` na TopBar de abas primárias, `AppOverlay.HORMONES_REPORT` não existe mais, e a `AuraHomeTopBar` de `Hoje` exibe apenas `"Conexão do casal"` e `"Notificações"` (com ícone de sino `AuraBellStrokeIcon` e sem ícone de pão de forma ou calendário duplicado). | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt` |
| `AC-02` | **Dado** que a titular está nos dias `1..5` do ciclo na tela `Hoje`, **Quando** toca no CTA `"Editar menstruação e fluxo"` do Hero, **Então** o controlador abre `AppOverlay.DAILY_LOG` com `dailyLogInitialSection == DiarySectionFilter.FLOW` para `activeTodayDate` (e não um sheet sem campos de menstruação), e não existem cards `AuraQuickLogCard` ou 2º card `"Assistente de Saúde"` duplicados na rolagem. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt` |
| `AC-03` | **Dado** que não existe `DailyLogEntry` salvo para `activeTodayDate`, **Quando** `TodayScreen` e `DailyLogScreen` são abertas, **Então** nenhuma badge falsa (`"Safada"`, `"Sensível"`, `"Calma"`, etc.) é exibida na Home e nenhum humor (`"calma"`) vem pré-selecionado sem ação da usuária. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt` |
| `AC-04` | **Dado** que a titular vê o `MenstrualCheckInModal` e confirma `"Sim, estou"` com um sentimento, **Quando** toca em `"Confirmar e registrar"`, **Então** `recordCyclePeriod` é executado para `today`, a data é gravada em `dismissed_menstrual_checkin_date`, e alternar entre abas e voltar para `Hoje` no mesmo dia não reabre o modal. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt` |
| `AC-05` | **Dado** que a usuária deseja enviar uma cutucada ou foto ao par, **Quando** toca no botão `"Conexão do casal"` na TopBar de `Hoje`, no CTA de resposta da `NotificationCenterScreen`, ou no card `"Conexão & Cutucadas"` da aba `Casal`, **Então** `CoupleConnectionScreen` (`AppOverlay.PARTNER_NUDGES`) abre corretamente e permite alternar para `COUPLE_CHAT` e fechar sem loops. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt` |
| `AC-06` | **Dado** que a usuária abre a aba `Casal` (`PrivacyAccountScreen`), **Quando** inspeciona todas as seções, **Então** não existem controles falsos (`"Minha meta"` / `"MODO GESTAÇÃO ATIVO"`, `"Código de acesso"`), não existem linhas duplicadas (`"Gráficos e relatórios"`, `"Ciclo e ovulação"`, 2º card `"Avatares do Casal"`), `"Modo discreto nos avisos"` substitui o rótulo enganoso `"Lembretes"`, e `"Sobre, avisos clínicos e ajuda"` abre `AppOverlay.CLINICAL_HELP` em vez de `COUPLE_PERMISSIONS`. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt` |
| `AC-07` | **Dado** que a usuária está no Dia 21 (Fase Lútea) e abre a aba `Fases` (`PhasesScreen`), **Quando** visualiza a Curva-S e depois toca no nó `"Folicular"`, **Então** o nó ativo exibe `"Hoje · Dia 21"` (e não `"Dia 18"` fixo) e o card inferior atualiza para exibir a fisiologia da Fase Folicular em modo de exploração. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt` |
| `AC-08` | **Dado** que a usuária abre a aba `Meu Corpo` (`HormonesAndReportScreen`), **Quando** inspeciona os indicadores e exames, **Então** não aparecem valores falsos (`"36,48 °C"` ou `"4.820 Passos"`), a TCB reflete o valor real do diário (ou estado `"Não registrada"`), o scrubber permite inspecionar dias do ciclo, e as seções de Exames Laboratoriais (`addLabResult`) e Exportação Clínica (`PDF`/`JSON`) estão funcionais. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt` |
| `AC-09` | **Dado** que a usuária está na aba `Calendário` (`CalendarScreen`) em Janeiro de 2027, **Quando** toca em `"Mês anterior"` e seleciona uma data para marcar `"Teve relação"` seguido de `"2 orgasmos"`, **Então** o calendário recua para Dezembro de 2026 e `orgasmCountOn(date)` retorna exatamente `2` (upsert idempotente, nunca `3`), podendo ser limpo ao tocar novamente ou em `"Sem registro"`. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt` |
| `AC-10` | **Dado** que `activeRole == "parceiro"` e todas as `sharePermissions` estão `false` (ou `isLinkPaused == true`), **Quando** o parceiro navega pelas abas `Hoje`, `Fases`, `Meu Corpo`, `Calendário` e `Casal`, **Então** nenhuma fase, janela fértil, sintoma, orgasmo, exame ou controle exclusivo da titular é exibido em nenhuma aba. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/PartnerPrivacyGuardAuditTest.kt` |
| `AC-11` | **Dado** o catálogo `ClinicalCycleTaxonomy` e as telas do casal, **Quando** auditados os rótulos na UI e no gerador de relatório médico, **Então** os nomes fofos consagrados (`"Modo chamego"`, `"Convite secreto"`, `"Nosso cantinho"`, `"Chamego sem expectativa sexual"`, `"Chocolatinho"`, `"Salgadinho crocante"`, `"Sono gostoso"`) permanecem intactos, os nomes confusos/pejorativos são substituídos pelas versões fofas e claras (`"Corpo inchadinho"`, `"Pele sensível (acne)"`, `"Preguicinha e cansaço"`, `"Intestino preguiçoso"`, `"Barriga sensível (solta)"`, `"Fominha a mais"`, `"Fogosinha / No clima"` na seção de Libido), o relatório PDF usa `clinicalReportLabelPtBr`, nenhum jargão técnico (`"Prioridade 1"`, `"SQLCipher"`, `"Postgres 17"`, `"RLS filtrado"`, `"CA02"`, `"CA06"`, `"CA10"`) aparece na UI, e todo `UiFeedbackBanner` é exibido com voz acolhedora no `AuthenticatedAppShell`. | `mobile/shared/src/commonTest/kotlin/com/briolove/shared/t6t7/ClinicalTaxonomyAndHormonesTest.kt` |
| `AC-12` | **Dado** o app rodando em Android/Desktop com gestos de navegação e barras do sistema, **Quando** a usuária alterna entre telas claras, `Fases` em modo Musgo, Tema Escuro e sub-níveis de overlays (`COUPLE_CHAT`, `NUDGE_INBOX`, `enlargedPhoto`), **Então** `isDarkTopSystemBar` reflete exatamente a luminância do topo (garantindo bateria e rede escuras em fundo claro e brancas em fundo escuro), `handleBackPress()` retorna um nível por vez sem fechar tudo abruptamente, e `AuraSlider` captura apenas arrasto horizontal sem travar rolagem vertical. | `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/NavigationAndDedupAuditTest.kt` |
