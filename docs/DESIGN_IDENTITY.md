# BeadCheck — Design Identity (`docs/DESIGN_IDENTITY.md`)

- **Package:** `com.northfield.beadcheck`
- **Archetype:** **Industrial Fab-Shop Arc & Steel Gauge** (Tactile Instrument precision engineered for welding helmets, shop lighting, and gloved hands)
- **UX Navigation Paradigm:** **Dual-Axis Parameter Matrix & Critic**
  - **Matrix:** Live 2-axis Process (`GMAW MIG`, `GTAW TIG`, `SMAW Stick`, `FCAW Flux`) × Alloy/Gauge (`Mild Steel`, `Stainless`, `Aluminum` · `24ga`–`1/2"`) workspace anchored by a high-contrast digital weld-telemetry readout strip (`Amps / Volts / IPM / CFH / Polarity / Cup`).
  - **Bead Tuner:** Embedded interactive cross-section visualizer where voltage trim, wire-speed/amp trim, and travel speed reshape bead crown, root penetration, toe undercut, and spatter in real time.
  - **Critic:** Root-cause offline defect library + Pro Gemini 2.5 Flash multimodal weld-bead photo critic with one-tap dial-correction apply.
  - **Fleet & WPS:** Machine fleet dial presets, CSV/JSON export, and Pro printable Shop Procedure (WPS) PDF card + optional multi-tenant cloud sync.

## Color System (Verified `>= 4.5:1` WCAG AA Light & Dark Contrast)

- **Light Surface (Shop Blueprint Paper):** `#F2F4F7` · Card Surface: `#FFFFFF` · Elevated Container: `#E4E8EE` · On-Surface Ink: `#10141B` · Secondary Ink: `#424B57`
- **Dark Surface (Arc-Shielded Gunmetal):** `#0F1318` · Card Surface: `#171D25` · Elevated Container: `#202833` · On-Surface Ink: `#F1F5F9` · Secondary Ink: `#9AA5B4`
- **Primary Accent (Electric Arc Blue):**
  - Light Primary: `#0D5CE6` (`onPrimary = #FFFFFF`, contrast >= 5.6:1) / Brand Key `#2979FF` for dark-on-light containers & graphic strokes
  - Dark Primary: `#5B9BFF` (`onPrimary = #061A3A`, contrast >= 7.2:1)
- **Secondary Accent (Molten Hazard Amber):**
  - Light Secondary: `#B85600` (`onSecondary = #FFFFFF`, contrast >= 4.8:1) / Graphic Spark `#F57C00`
  - Dark Secondary: `#FF9E3D` (`onSecondary = #2A1200`, contrast >= 8.9:1)
- **Semantic Status:**
  - Optimal Bead (`#137333` Light / `#4ADE80` Dark)
  - Caution / Cold Lap (`#B06000` Light / `#FBBF24` Dark)
  - Critical / Burn-Through / Undercut (`#C5221F` Light / `#F87171` Dark)
- **Material You Dynamic Color:** Optional toggle in Settings (default `false` so BeadCheck's signature Arc Blue + Molten Amber palette always leads).

## Typography Pairing

- **Headers & Machine Readouts:** `Chakra Petch` (`Regular`, `Medium`, `SemiBold`, `Bold`) bundled in `res/font/` — angular machined geometry matching digital welder front panels.
- **Numeric Telemetry (`Amps / Volts / IPM / CFH`):** `JetBrains Mono` (`Regular`, `Medium`, `Bold`) with `fontFeatureSettings = "tnum"` on every numeric metric so numbers never jitter during slider scrubs.
- **150% Font Scale Resilience:** Flexible `FlowRow` / `widthIn` / `heightIn(min = 48.dp)` chips, multi-line `maxLines = 3` labels with `TextOverflow.Ellipsis`, and vertically scrollable containers so `fontScale = 1.5f` never clips controls.

## Signature Interactive Control & Motion

- **Interactive Bead-Profile Cross-Section & Arc-Tuning Slider (`BeadProfileCanvas`):** Custom Compose `Canvas` drawing chamfered base-metal plates, molten fusion root depth, convex/flat/concave crown bezier, heat-affected zone (HAZ) gradient halo, toe undercut notches, and animated/parametric spatter droplets.
- **Haptics:** `HapticFeedbackType.TextHandleMove` when crossing defect risk thresholds or stepping alloy gauges; `HapticFeedbackType.LongPress` when saving a weld recipe or applying an AI critic fix.

## Native Android Superpowers

1. **Jetpack Glance Home-Screen Quick Weld Parameter Widget (`BeadCheckGlanceWidget`):** Shows active process, alloy, thickness, Amps, Volts, IPM, and Gas CFH right on the home screen, updating live when the user tunes or switches presets.
2. **High-Contrast Shop-Glove Mode:** Toggle in workspace top bar and Settings expanding matrix buttons to `56dp–64dp` minimum height with high-contrast bordered telemetry tiles for welding gloves.
3. **Static App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for `MIG Matrix`, `TIG Matrix`, and `AI Bead Critic`.
