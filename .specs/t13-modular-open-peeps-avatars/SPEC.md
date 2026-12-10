# SPEC: Sistema Modular de Avatares Customizáveis e Ícones Editoriais (Estilo Open Peeps)

- **Slug:** `t13-modular-open-peeps-avatars`
- **Status:** Draft (Gate 0 — Aguardando confirmação para iniciar dev)
- **Plataformas:** Kotlin Multiplatform (`:shared` + `:composeApp`) e Preview Web (`backend/web/index.html`)

---

## 1. Contexto & Objetivo

### Problema
Os perfis da **Titular** e do **Parceiro** (na tela de Casal, Ajustes e Cutucadas) ainda não possuem avatares visuais customizáveis. Imagens estáticas por usuário aumentam o peso do banco e não permitem personalização leve offline-first.

### Escopo Incluído (`IN`)
- Sistema modular de avatares vetoriais customizáveis em camadas no estilo **Open Peeps / Notion Editorial Cute**:
  - Contorno padrão: `stroke = #18181B`, `strokeWidth = 3.5` (em `viewBox="0 0 200 200"`), `strokeLinecap = round`, `strokeLinejoin = round`;
  - Cores foscas e sólidas (paletas pastéis de fundo, tons de pele, cabelos naturais e roupas foscas — zero gradientes 3D);
  - Recorte circular (`<clipPath>` / `CircleShape`).
- Persistência leve apenas do JSON `AvatarConfig` no `:shared` (`user_avatars` local / preferências) para Titular e Parceiro;
- Renderizador em camadas (`AvatarRenderer` no Web SVG e `BrioAvatarCanvas` no Compose) na ordem exata:
  `Fundo -> Roupa -> Pescoço/Orelhas/Cabeça -> Expressão -> Barba -> Cabelo -> Acessórios`;
- Modal/sheet de customização (`AvatarCustomizerSheet`) com preview em tempo real, barra de presets rápidos e seletores em pílula/círculo para cada atributo;
- Presets rápidos pré-montados para Titular e Parceiro.

### Escopo Excluído (`OUT`)
- Upload de fotos reais ou armazenamento de PNG/WEBP por usuário no servidor;
- Dependência de rede externa em tempo de execução (tudo vetorial e local).

### Impacto Sistêmico
- `:shared`: novo pacote `com.briolove.shared.avatar` (`AvatarConfig`, `AvatarPalettes`, `AvatarPresets`);
- `:composeApp`: `BrioAvatarCanvas` + `AvatarCustomizerSheet` integrados em `PrivacyAccountScreen` e `PartnerNudgeSheet`;
- `backend/web/index.html`: `renderOpenPeepsAvatarSvg(config, size)` + modal de customização de avatar nos Ajustes/Casal.

---

## 2. Modelos de Domínio & Persistência

### Modelo `AvatarConfig` (`:shared` & JSON Web)

| Campo | Tipo | Valores Permitidos / Regra | Descrição |
| :--- | :--- | :--- | :--- |
| `presetId` | `String?` | `NULLABLE` | ID do preset rápido selecionado (opcional) |
| `bg` | `String` | Hex `#RRGGBB` da paleta pastel | Cor de fundo circular |
| `skin` | `String` | Hex `#RRGGBB` da paleta de pele | Tom de pele |
| `hairColor` | `String` | Hex `#RRGGBB` da paleta de cabelo | Cor do cabelo/barba |
| `outfitColor` | `String` | Hex `#RRGGBB` da paleta de roupa | Cor da blusa/roupa |
| `hair` | `AvatarHair` | `curto`, `topete`, `crespo`, `ondulado`, `coque`, `franja`, `careca` | Estilo de cabelo |
| `expression` | `AvatarExpression` | `sorriso`, `tranquilo`, `alegre`, `piscando`, `serio` | Expressão facial |
| `beard` | `AvatarBeard` | `nenhuma`, `bigode`, `cavanhaque`, `cheia` | Estilo de barba |
| `accessory` | `AvatarAccessory` | `nenhum`, `oculos_redondo`, `oculos_quadrado`, `fone` | Acessório |

### Persistência
- Armazenado localmente como JSON serializado (`kotlinx.serialization`) por papel (`titular` e `parceiro`) sem envio de binários.

---

## 3. Contratos de API & Interfaces

### 3.1 Contrato Kotlin (`:shared`)
```kotlin
@Serializable
data class AvatarConfig(
    val presetId: String? = null,
    val bg: String,
    val skin: String,
    val hairColor: String,
    val outfitColor: String,
    val hair: AvatarHair,
    val expression: AvatarExpression,
    val beard: AvatarBeard = AvatarBeard.NENHUMA,
    val accessory: AvatarAccessory = AvatarAccessory.NENHUM,
)
```

### 3.2 Contrato Visual & Coordenadas Unificadas (`0 0 200 200`)
- Centro da cabeça: `cx = 100`, `cy = 96`
- Linha dos olhos: `cy = 92`
- Base do pescoço: `y = 124`
- Ordem fixa de camadas: `bg -> outfit -> neck/ears/head -> expression -> beard -> hair -> accessory`

---

## 4. Regras de Negócio & Invariantes

1. **Renderização 100% Local e Instantânea:** Nenhuma requisição de rede externa para gerar ou exibir avatares.
2. **Extensibilidade por Dicionário:** Adicionar novo corte de cabelo, expressão, barba ou acessório exige apenas nova entrada no enum/dicionário de paths mantendo a mesma âncora (`cy = 92`, `y = 124`).
3. **Estética Editorial Limpa:** Zero gradientes e zero sombras 3D dentro do SVG/Canvas do avatar; apenas preenchimentos foscos e traço `#18181B` (`3.5`px em `200×200`).
4. **Fallback Determinístico:** Caso a usuária ainda não tenha customizado o avatar, aplicar automaticamente o preset padrão da Titular ou do Parceiro.

---

## 5. Conformidade LGPD & Segurança (Uso Pessoal do Casal)

- **Privacidade:** O `AvatarConfig` contém apenas escolhas estilísticas vetoriais (`bg`, `hair`, `expression`), sem dados biométricos ou fotos reais.
- **Uso Local-First:** Persistido no armazenamento local do dispositivo do casal, sem exposição pública.

---

## 6. Edge Cases & Modos de Falha

- **JSON de avatar corrompido ou com chave desconhecida:** Fallback seguro para `AvatarPresets.defaultTitular()` / `AvatarPresets.defaultPartner()` sem lançar exceção na UI.
- **Cor hex inválida informada manualmente:** Validar regex `^#[0-9A-Fa-f]{6}$` com fallback para a cor padrão da paleta.
- **Tamanhos pequenos (ex.: `28dp` na barra ou `84dp` no modal):** Escalar proporcionalmente a partir do `viewBox 0 0 200 200` preservando legibilidade do traço.

---

## 7. Critérios de Aceite & Matriz TDD (Gherkin)

### `AC-01` — Serialização & Fallback Seguro de `AvatarConfig`
- **Dado** um `AvatarConfig` válido e também um JSON corrompido/incompleto
- **Quando** `AvatarConfigCodec.decodeOrDefault` é executado
- **Então** o JSON válido preserva todos os 9 atributos e o JSON inválido retorna o preset padrão sem crash
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/avatar/AvatarConfigTest.kt`

### `AC-02` — Cobertura Completa de Variações e Paletas
- **Dado** todos os valores de `AvatarHair` (7), `AvatarExpression` (5), `AvatarBeard` (4) e `AvatarAccessory` (4)
- **Quando** o renderizador e os presets são validados
- **Então** todas as chaves possuem geometria registrada e todas as cores das paletas estão em hex válido `#RRGGBB`
- **Teste alvo:** `mobile/shared/src/commonTest/kotlin/com/briolove/shared/avatar/AvatarConfigTest.kt`

### `AC-03` — Customização em Tempo Real no Compose & Web
- **Dado** a tela de Casal/Ajustes aberta no Compose ou Preview Web
- **Quando** a usuária altera cabelo, expressão, barba, acessório ou aplica um preset rápido
- **Então** o preview circular `200×200` atualiza instantaneamente e persiste o `AvatarConfig` ao salvar
- **Teste alvo:** `mobile/composeApp/src/desktopTest/kotlin/com/briolove/app/AvatarCustomizerUiTest.kt`
