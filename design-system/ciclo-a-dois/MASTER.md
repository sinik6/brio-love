# Design System Master File — Ciclo a Dois (Aura × Flo Híbrido)

> **LOGIC:** Ao construir uma página, primeiro consulte `design-system/aura-flo/README.md`
> e o HTML de referência `design-system/aura-flo/aura_flo_design_system_h_brido_1.html`.
> Se um arquivo de página existir em `pages/`, ele **sobrepõe** este Master.
> Tokens autoritativos: `design-system/aura-flo/README.md` + `BrioPalette` no app.

---

**Project:** Ciclo a Dois
**Generated:** 2026-12-09
**Category:** Period & Cycle Tracker (casal, offline-first)
**Token files:** `tokens.json` (W3C Design Tokens Community Group JSON).

---

## Global Rules

### Color Palette

| Role | Hex | CSS Variable | Uso |
|------|-----|--------------|-----|
| Fundo Marfim | `#FDF8F1` | `--bg-ivory` | Fundo de todas as telas claras |
| Apricot / Damasco | `#F9E8D2` | `--bg-apricot` | Containers quentes |
| Âmbar / Ocre (Primária) | `#D88B30` | `--accent-amber` | Fase lútea/folicular, CTA, ativos |
| Âmbar Ink (AA) | `#915711` | `--accent-amber-ink` | Texto sobre marfim |
| Coral Flo (Menstruação) | `#E86480` | `--accent-coral` | Menstruação, notificações |
| Coral Ink (AA) | `#B32F4D` | `--accent-coral-ink` | Texto sobre marfim |
| Turquesa Fértil (Ovulação) | `#22B5C4` | `--accent-teal` | Ovulação / janela fértil |
| Teal Ink (AA) | `#0E7682` | `--accent-teal-ink` | Texto sobre marfim |
| Musgo Noturno | `#3B3F2D` | `--bg-moss` | Modo escuro / artboard 03 |
| Musgo Profundo | `#26291C` | `--bg-moss-deep` | Gradiente inferior do escuro |
| Estrogênio | `#EE5A28` | `--hormone-estrogen` | Spline hormonal |
| Progesterona | `#D8902E` | `--hormone-progesterone` | Spline hormonal |
| Testosterona | `#2B55D4` | `--hormone-testosterone` | Spline hormonal |
| Tinta Escura | `#25221E` | `--ink-dark` | Títulos / texto principal |
| Tinta Média | `#6E665C` | `--ink-muted` | Texto secundário (AA) |

**Color Notes:** Marfim quente + damasco + âmbar; coral para menstruação; turquesa para fertilidade.
**Regra Zero:** sem roxo/lavanda genérico, sem preto puro.

### Typography

- **Heading Font:** Cormorant Garamond (embutida no app via `Res.font`)
- **Body Font:** Plus Jakarta Sans (embutida no app via `Res.font`)
- **Mood:** editorial, quente, clínico com conforto, zero "templatizado"
- **Google Fonts (referência HTML):** `Cormorant+Garamond` + `Plus+Jakarta+Sans` + `JetBrains+Mono`

### Geometry & Effects

| Token | Valor | Uso |
|-------|-------|-----|
| `--card-radius` | `22px` | Cards editoriais |
| `--warm-shadow` | `0 10px 30px rgba(138,102,58,.08)` | Elevação quente de cards |
| `--orb-glow` | `0.72` | Halo ambiente do topo |
| `--story-ring` | `1` | Anel gradiente dos story cards |
| `--ios-spring` | `cubic-bezier(0.22,1,0.36,1)` | Curva de interação iOS |
| `--topbar-h` | `52px` | Barra superior (inspector) |

### Shadow Depths

| Level | Value | Usage |
|-------|-------|-------|
| `--shadow-sm` | `0 3px 10px rgba(138,102,58,.07)` | Pill CTA hero |
| `--shadow-md` | `0 6px 16px rgba(216,139,48,.35)` | Tip ativa âmbar |
| `--shadow-lg` | `0 10px 30px rgba(138,102,58,.08)` | Cards editoriais |
| `--shadow-xl` | `0 32px 64px rgba(0,0,0,.75)` | Frames de artboard no studio |

---

## Component Specs

### Buttons (Pills)
```css
.hero-cta-pill {
  display: inline-flex; align-items: center; gap: 6px;
  border: 1px solid rgba(216,139,48,0.28);
  background: rgba(255,255,255,0.88);
  color: var(--ink-dark);
  font-size: 11px; font-weight: 600;
  padding: 6px 14px; border-radius: 999px;
  box-shadow: 0 3px 10px rgba(138,102,58,0.07);
}
```

### Cards
```css
.editorial-card {
  background: #FFFFFF;
  border-radius: var(--card-radius); /* 22px */
  padding: 14px 15px;
  box-shadow: var(--warm-shadow);
  border: 1px solid rgba(138,102,58,0.08);
}
```

### Tip Icon Circle (halo sem layout shift)
```css
.tip-icon-circle {
  width: 40px; height: 40px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
}
.tip-item.active-halo .tip-icon-circle {
  background: rgba(242,206,160,0.44);
  box-shadow: 0 0 0 4px rgba(242,206,160,0.18);
}
```

### Bottom Nav (5 abas)
```css
.app-tabbar {
  height: 64px;
  background: rgba(255,255,255,0.94);
  border-top: 1px solid rgba(138,102,58,0.1);
  display: grid; grid-template-columns: repeat(5, 1fr);
}
.tab-btn.active { color: var(--ink-dark); font-weight: 700; }
.app-tabbar.moss-bar .tab-btn.active { color: #F5E6CE; }
```

---

## Style Guidelines

**Style:** Editorial Hibrido Aura × Flo
**Keywords:** marfim quente, linha fina botânica, serif editorial, fluidez iOS, clínico com conforto
**Best For:** apps de saúde do ciclo menstrual / fertilidade para casais

**Key Effects:** spring iOS (dampingRatio no-bounce), halo 40px sem layout shift,
gradientes sutis (damasco/coral/turquesa), foco visível âmbar, contraste AA 4.5:1.

---

## Anti-Patterns (Do NOT Use)

- ❌ Material 3 `NavigationBar` / `Scaffold` / `OutlinedTextField` genérico
- ❌ `FontFamily.Serif/SansSerif` do SO (fontes devem ser embutidas)
- ❌ Emojis como ícones — sempre `Canvas`/`Path` vetorial
- ❌ Paddings inflados M3, `tonalElevation`, roxo/lavanda genérico
- ❌ Preto puro (`#000`) em texto ou superfícies
- ❌ Layout-shifting hovers (usar `graphicsLayer`/`scale` com spring)
- ❌ Baixo contraste (mínimo 4.5:1 no claro e escuro)
- ❌ Estados sem transição (150–300ms) e foco invisível

---

## Pre-Delivery Checklist

- [ ] Zero emojis como ícones (ícones vetoriais `Canvas`)
- [ ] Fontes embutidas (Cormorant Garamond / Plus Jakarta Sans), nunca serif do SO
- [ ] Contraste texto 4.5:1 (claro e escuro)
- [ ] Alvos de toque ≥ 40dp (48dp na nav)
- [ ] `contentDescription`/`semantics` nos ícones e gráficos
- [ ] Sem Material 3 NavigationBar / Scaffold / OutlinedTextField
- [ ] Screenshots headless `AllScreensScreenshotTest` batem com os artboards
- [ ] 390×844 fixo (`resizable=false`) sem overflow horizontal
