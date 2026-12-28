# BeadCheck (`bead-check`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #76 of 150 (Wave 3 · Position #16/30)
- **Package ID:** `com.northfield.beadcheck`
- **Google Play Title (`<= 30` chars):** `BeadCheck: Weld Setup & Critic`
- **Cluster & Pillar:** `B3` — Home Defect, Mechanical, Agronomy, Weld & Surface AI Visual Troubleshooters (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `bead-check-u07bd`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `bead-check`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bead-check`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Dial MIG/TIG/Stick machine settings and diagnose weld-bead defects offline.
- **Competitor Gap Verified:** Leading Play welding setup apps (Miller Weld Setting, WeldChart) rely on dated Material 2 UIs with banner ads, provide no visual weld-bead defect critique (undercut, porosity, cold lap, tungsten inclusion), and cannot save shop-specific machine dial presets across devices.
- **Primary ASO Keyword:** `welding settings calculator`
- **Secondary ASO Keywords:** `mig wire speed chart`, `weld defect guide`, `tig amperage chart`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Dual-Axis Parameter Matrix & Critic**
- **Design Archetype:** Industrial Fab-Shop Arc & Steel Gauge
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F2F4F7` · Dark Surface: `#0F1318`
  - Primary Accent: `#2979FF` · Secondary Accent: `#F57C00`
- **Typography Pairing:** Chakra Petch (Machine Readouts) + JetBrains Mono (Amps / Volts / IPM / CFH) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Bead-Profile Cross-Section & Arc-Tuning Slider (scrub volts/IPM/travel speed to visualize live bead crown, root penetration, undercut, and spatter zones)
- **Native Android Superpower:** Glance Home-Screen Quick Weld Parameter Widget & High-Contrast Shop-Glove Mode
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Deterministic welding parameter engine covering GMAW (MIG short-circuit/spray), GTAW (TIG AC/DC), SMAW (Stick 6010/6011/6013/7018), and FCAW across mild steel, stainless, and aluminum (24ga to 1/2" plate) — computing amperage, voltage, wire-feed IPM, electrode/cup size, polarity, and gas CFH plus bead-defect root-cause trees.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline MIG/TIG/Stick/Flux-Core setup matrix for steel, stainless, and aluminum (24ga to 1/2") with zero ads
- Interactive bead-profile cross-section visualizer showing how voltage, wire speed, and travel angle alter penetration and undercut
- Visual weld-defect troubleshooting guide (porosity, undercut, lack of fusion, burn-through) with corrective dial steps
- Single-welder machine preset card with metric/imperial toggle and instant text/CSV recipe export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`beadcheck_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`beadcheck_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`beadcheck_pro_lifetime`): `$59.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal weld-bead photo critic outputting actionable +/- voltage, wire-speed IPM, and shielding-gas fixes
- Multi-device shop backup & sync via Firebase Auth (Google Sign-In) and Cloud Firestore
- Printable Shop Procedure / Weld Recipe PDF card with joint geometry, filler spec, gas CFH, and inspection notes
- Multi-machine welder fleet profiles (Lincoln/Miller/Hobart dial-scale mapping) and bead-audit pass/fail history
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash multimodal weld-bead photo critic diagnosing toe undercut, wormhole porosity, cold lap, and heat-affected-zone discoloration into concrete parameter adjustments (+/- Volts, IPM, travel speed, gas CFH).
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/welder_machines`, `users/{uid}/weld_recipes`, `users/{uid}/bead_audits`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-mig-tig-setup-matrix.yaml`
- `.maestro/02-bead-defect-profile-tuner.yaml`
- `.maestro/03-pro-ai-bead-critic-and-wps-pdf.yaml`
