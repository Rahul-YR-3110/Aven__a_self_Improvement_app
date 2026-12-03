---
name: "Aven — Calm Focus & Wellness"
description: "A tactile, privacy-first Material 3 design system pairing soothing sage pine and misty seafoam ambient glow backgrounds with translucent frosted surfaces for calm, all-in-one offline productivity."
---

## Overview

Aven is a privacy-first, offline-first Android wellness and all-in-one productivity companion. The design system evokes deep calm, unhurried clarity, and gentle focus—helping users feel immediately at ease the moment they enter the app. Designed for daily check-ins, mindful breathing interventions, habits, tasks, and hydration, the interface pairs an **ambient sage-and-seafoam glowing gradient background** with **translucent frosted cards** in both Light and Dark mode.

Style-wise, Aven blends **Material 3 Tactile Minimalism** with **pill-forward soft geometry** and **soft atmospheric depth**: generous `24px` card radii, full-pill primary buttons, translucent surface-container cards over layered radial glows, and understated micro-interactions that respect the user's attention.

## Colors

The palette anchors on a soothing **Sage Pine** primary (`#2F6A50` light / `#A2D1B7` dark) paired with a tranquil **Misty Seafoam** secondary (`#39666E` light / `#A0CED7` dark) for hydration, streaks, and mindful breathing states, and a gentle **Warm Clay** tertiary (`#865335` light / `#FFCDB2` dark) for reflections and soft attention cues.

- **Primary:** Soothing Sage Pine for primary actions, active navigation states, and focus rings.
- **Secondary:** Misty Seafoam for positive habit streaks, hydration progress, and breathing guidance.
- **Tertiary:** Warm Clay for mood reflections and gentle milestones.
- **Ambient Glow Backgrounds:**
  - **Light Mode:** Soft oat-mint wash (`#F4F8F5` → `#F7FAF8` → `#FBF6F1`) layered with luminous **Sage Pine** (`rgba(118, 192, 152, 0.52)`), **Misty Seafoam** (`rgba(116, 186, 202, 0.48)`), and **Warm Sand** (`rgba(218, 176, 142, 0.44)`) radial glows.
  - **Dark Mode:** Deep moss-slate base (`#0C0F0D`) layered with calm **Sage Pine** (`rgba(47, 106, 80, 0.38)`), **Misty Seafoam** (`rgba(57, 102, 110, 0.34)`), **Soft Mint** (`rgba(162, 209, 183, 0.16)`), and subtle **Warm Clay** (`rgba(134, 83, 53, 0.16)`) radial glows.
- **Frosted Card Surfaces:** Translucent `surface-container-lowest/80` (`#FFFFFF` at 80%) in light mode and `surface-container-low/75` (`#101412` at 75%) in dark mode with `backdrop-blur-md` so the ambient glow diffuses softly behind cards while preserving crisp text contrast.

```yaml
colors:
  success: "#2F6A50"
  on-success: "#E6FFEF"
  warning: "#865335"
  on-warning: "#FFF7F5"
  info: "#39666E"
  on-info: "#ECFCFF"
  light:
    primary: "#2F6A50"
    on-primary: "#E6FFEF"
    primary-container: "#21533D"
    on-primary-container: "#E6FFEF"
    secondary: "#39666E"
    on-secondary: "#ECFCFF"
    secondary-container: "#BCEBF4"
    on-secondary-container: "#2A5860"
    tertiary: "#865335"
    on-tertiary: "#FFF7F5"
    tertiary-container: "#FEBA96"
    on-tertiary-container: "#63361B"
    error: "#A83836"
    on-error: "#FFF7F6"
    error-container: "#FFDAD7"
    on-error-container: "#6E0A12"
    background: "#F9FAF7"
    on-background: "#2E3431"
    surface: "#F9FAF7"
    surface-dim: "#D6DBD7"
    surface-bright: "#F9FAF7"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F2F4F1"
    surface-container: "#EBEFEB"
    surface-container-high: "#E5E9E5"
    surface-container-highest: "#DEE4DF"
    on-surface: "#2E3431"
    surface-variant: "#DEE4DF"
    on-surface-variant: "#5B605D"
    outline: "#767C78"
    outline-variant: "#AEB3AF"
    inverse-surface: "#0C0F0D"
    inverse-on-surface: "#E1E7E2"
    inverse-primary: "#C0FFDD"
  dark:
    primary: "#A2D1B7"
    on-primary: "#1C4835"
    primary-container: "#305B47"
    on-primary-container: "#BEEED3"
    secondary: "#A0CED7"
    on-secondary: "#15464E"
    secondary-container: "#0F4149"
    on-secondary-container: "#99C7D0"
    tertiary: "#FFCDB2"
    on-tertiary: "#6E3F23"
    tertiary-container: "#FEBA96"
    on-tertiary-container: "#63361B"
    error: "#FA746F"
    on-error: "#490006"
    error-container: "#871F21"
    on-error-container: "#FF9993"
    background: "#0C0F0D"
    on-background: "#E1E7E2"
    surface: "#0C0F0D"
    surface-dim: "#0C0F0D"
    surface-bright: "#282D2B"
    surface-container-lowest: "#101412"
    surface-container-low: "#101412"
    surface-container: "#161B18"
    surface-container-high: "#1C211E"
    surface-container-highest: "#212724"
    on-surface: "#E1E7E2"
    surface-variant: "#212724"
    on-surface-variant: "#A7ACA8"
    outline: "#717773"
    outline-variant: "#434946"
    inverse-surface: "#F9FAF7"
    inverse-on-surface: "#2E3431"
    inverse-primary: "#3C6853"
```

## Typography

Anchor uses **Manrope** for geometric, approachable headlines, **Source Sans 3** for high-legibility body copy and journaling reflections, and **Source Code Pro** for tabular countdown timers, hydration milliliters, and streak counters. Every level above `32px` defines a `-mobile` counterpart for `390px` Android screens.

```yaml
typography:
  display-lg:
    fontFamily: "Manrope"
    fontSize: 40px
    fontWeight: 700
    lineHeight: 48px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Manrope"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Manrope"
    fontSize: 34px
    fontWeight: 700
    lineHeight: 40px
    letterSpacing: -0.25px
  headline-lg-mobile:
    fontFamily: "Manrope"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 30px
    letterSpacing: -0.2px
  headline-md:
    fontFamily: "Manrope"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 26px
    letterSpacing: -0.1px
  title-lg:
    fontFamily: "Manrope"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Manrope"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Source Sans 3"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "Source Sans 3"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Source Sans 3"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Source Sans 3"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0.2px
  label-sm:
    fontFamily: "Source Sans 3"
    fontSize: 11px
    fontWeight: 600
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-lg:
    fontFamily: "Source Code Pro"
    fontSize: 28px
    fontWeight: 600
    lineHeight: 34px
    letterSpacing: -0.5px
  mono-md:
    fontFamily: "Source Code Pro"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile-first single-column layout calibrated for a `390px` Android viewport with `20px` horizontal page margins, `16px` card gutters, and a persistent bottom navigation bar (`72px` height) on core destination screens. An `8px` base grid (with a `4px` micro-step) governs all padding and gaps.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 24px
  page-margin: 20px
```

## Elevation & Depth

Hierarchy pairs **ambient glowing gradient backgrounds** with **translucent frosted surface-container cards** (`surface-container-lowest/80` + `backdrop-blur-md` in light mode; `surface-container-low/75` + `backdrop-blur-md` in dark mode), subtle `1px` `outline-variant/50` hairlines, and soft ambient shadows (`shadow-sm`). Keep borders delicate so the sage-and-seafoam glow stays calm and airy.

## Shapes

Tactile pill-forward geometry: primary cards use `24px` (`rounded-2xl`) corners, nested wells and list rows use `16px` (`rounded-xl`), inputs use `16px` (`rounded-xl`), and primary buttons, chips, and badges use full pill radii (`9999px`).

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 16px
  lg: 20px
  xl: 24px
  2xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Motion is calm, deliberate, and responsive. Button presses and toggles resolve in `120ms`, card expansions and collapsible sections ease smoothly in `220ms`, and the 10-second mindful breathing ring uses a steady `4000ms` inhale/exhale rhythm. Honor `prefers-reduced-motion` and animate only `transform`, `opacity`, and color.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
  breath-cycle:
    duration: 4000ms
    delay: 0ms
    timingFunction: ease-in-out
```

## Voice & Content Strategy

- **Tone of voice:** Calm, encouraging, and grounded. Write like a thoughtful friend, never a drill sergeant or a clinical chart ("Take a breath before opening Instagram", not "WARNING: Distraction detected").
- **Capitalisation:** Sentence case for headings, labels, and body copy; Title Case only for proper nouns and app names.
- **Terminology:** Always say "Mindful Pause" (not "Lockout"), "On-Device" (not "Cloud-Synced"), and "Streak" (for consecutive habit days).
- **Button and action labels:** Action-oriented verb phrases ("Get Started", "Log 250 ml", "Save Reflection", "Continue to App").
- **Numbers and units:** Use `tabular-nums` for all timers (`00:10`), hydration volumes (`1,500 / 2,500 ml`), and streak counts (`12 days`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Toggle** → `@components/toggle.html` — `toggle-standard`, `toggle-label`, `toggle-description`
