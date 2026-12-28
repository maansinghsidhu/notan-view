# NotanView (`notan-view`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #90 of 150 (Wave 3 · Position #30/30)
- **Package ID:** `com.northfield.notanview`
- **Google Play Title (`<= 30` chars):** `NotanView: Plein Air Finder`
- **Cluster & Pillar:** `C5` — Filmmaking, Writing, Miniature Painting, Tabletop & Visual Art Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `notan-view-35949`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `notan-view`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#notan-view`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Live 5-value notan viewfinder, golden-spiral composition HUD & pigment palette cards for plein-air artists.
- **Competitor Gap Verified:** Plein-air painters and urban sketchers rely on physical plastic View Catchers or apps like PleinScout that lock custom value maps behind recurring subscriptions and suffer from outdoor screen glare and cluttered weather/map bloat instead of an instant high-contrast tonal viewfinder.
- **Primary ASO Keyword:** `value finder plein air painting`
- **Secondary ASO Keywords:** `notan app artists android`, `golden spiral camera grid sketching`, `grayscale value study viewfinder`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **CameraX Live HUD Workbench**
- **Design Archetype:** Matte Charcoal Field Easel & High-Contrast Sunlit HUD
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F2F0EC` · Dark Surface: `#121412`
  - Primary Accent: `#2D5A4C` · Secondary Accent: `#D48C46`
- **Typography Pairing:** DM Serif Display (Display) + Work Sans (UI) + JetBrains Mono (Value % & Aspect Ratios) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Real-time GPU/RenderEffect tonal posterization viewfinder with edge-thumb threshold arc dial & rotatable golden-spiral reticle
- **Native Android Superpower:** Lock-screen / Hardware Volume-Key Shutter & Quick Settings Tile to snap a 5-value study immediately without removing painting gloves
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline CameraX YUV luminance shader pipeline rendering real-time 2-step Notan (adjustable black/white threshold), 3/5/9-step Munsell/posterized grayscale value maps, and red/green optical isolator filters; vector composition reticles (Rule of Thirds, Golden Spiral, Baroque/Sinister Diagonals, 1:1.414/4:5/16:9 crop masks); and physical pigment tube mix-ratio card notes.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline live CameraX 2-step Notan & 5-value grayscale viewfinder with high-contrast sunlight mode (zero login)
- Gesture-adjustable Rule of Thirds, Golden Spiral & Dynamic Symmetry crop overlays
- Offline Pigment Palette Card log (record watercolor/oil tube mixes & paper notes per spot)
- Export clean side-by-side Original + 5-Value Study PNG comparison sheet

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`notanview_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`notanview_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`notanview_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash Notan Mass Critique & Limited-Palette Pigment Mixing Advisor
- Cloud sketchbook archive & tablet/phone studio sync via Google Sign-In & Firestore
- Printable PDF Plein-Air Field Study Sheet (Value Map + Grid + Pigment Notes) & high-res PNG/TIFF pack
- Custom 2-to-12 value step presets, historical study light-ratio analytics, and palette comparison matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Composition & Value-Mass Critique: evaluates a captured thumbnail/value study for focal-point contrast, light/shadow grouping (notan balance), and recommended limited-palette pigment mixing recipe (e.g., Ultramarine + Burnt Sienna).
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`sketch_studies`, `pigment_palettes`, `composition_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-notanview-value-steps.yaml`
- `.maestro/02-notanview-composition-grid.yaml`
- `.maestro/03-notanview-pigment-card-export.yaml`
