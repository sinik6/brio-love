# SPEC: Tema noturno Aura

- **Slug:** `t15-dark-mode`
- **Status:** APPROVED
- **Plataformas:** Compose Multiplatform (`:composeApp`)

## 1. Contexto & Objetivo

Adicionar tema escuro de primeira classe para uso noturno confortável, mantendo a identidade Brio: fundos ameixa-carvão quentes, superfícies em camadas e acentos rosé, âmbar e azul de fase. Claro continua sendo o padrão inicial.

### Escopo incluído (`IN`)
- Aplicar cores semânticas claras/escuras no shell, navegação, controles e superfícies compartilhadas.
- Preservar acentos de fases com luminosidade ajustada para fundos escuros.
- Preferência manual claro/escuro persistente localmente e respeitando o controle de tema existente.
- Contraste mínimo WCAG AA para texto normal (4.5:1) e elementos visuais (3:1).

### Fora de escopo (`OUT`)
- Redesign das telas ou troca automática por horário.
- Alteração de dados clínicos, sincronização ou tema do preview web.

## 2. Modelos de Domínio & Persistência

- Preferência local `dark_theme_enabled`: boolean, default `false`, escopo por dispositivo/instalação. Não sincronizada com parceiro.
- Não criar tabela remota; usar armazenamento local de preferências já existente.

## 3. Contratos de API & Interfaces

- Sem API remota.
- UI: opção de aparência em Conta com estados acessíveis `Claro` e `Escuro`, toque mínimo 48dp e estado selecionado anunciado semanticamente.
- `BrioTheme(darkTheme: Boolean)` mapeia tokens semânticos de fundo, superfície, texto, contorno, navegação e fase.

## 4. Regras de Negócio & Invariantes

1. Preferência manual vence o tema do sistema.
2. Mudança de tema atualiza a tela sem reiniciar e não muda layout nem conteúdo.
3. Nenhuma tela compartilhada pode manter texto escuro sobre fundo escuro ou texto claro sobre fundo claro.
4. Cores de fase devem continuar distinguíveis sem depender apenas de matiz.

## 5. Conformidade LGPD & Segurança

- Preferência visual não é dado sensível; fica apenas no armazenamento local já usado pela aplicação, sem telemetria.

## 6. Edge Cases & Modos de Falha

- Preferência ausente ou inválida: usar claro.
- Restauração de dados sem a preferência: usar claro.
- Alternância rápida: aplicar o último estado sem flicker ou reinicialização.
- Texto ampliado e telas pequenas: rótulo e controle permanecem legíveis e tocáveis.

## 7. Critérios de Aceite & Matriz TDD

### AC-01 — Paletas acessíveis
- **Dado** tema claro ou escuro
- **Quando** a paleta semântica é selecionada
- **Então** fundos, texto, contornos, superfícies e acentos de fase retornam valores próprios do modo
- **Teste alvo:** `mobile/composeApp/src/commonTest/kotlin/com/briolove/app/theme/BrioThemeTest.kt`

### AC-02 — Preferência persistida
- **Dado** que a usuária escolheu tema escuro
- **Quando** o controller é recriado com o mesmo armazenamento local
- **Então** escuro permanece selecionado sem alterar o estado compartilhado com parceiro
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/BrioAppControllerTest.kt`

### AC-03 — Mudança reativa
- **Dado** o app aberto em tema claro
- **Quando** a usuária seleciona escuro em Conta
- **Então** shell e navegação refletem a paleta escura imediatamente
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/AllScreensScreenshotTest.kt`
