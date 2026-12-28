# NotanView — Design Identity & Visual Craft Specification

## 1. Archetype & Brand Mood
- **Archetype:** *Matte Charcoal Field Easel & High-Contrast Sunlit HUD*
- **Mood:** Tactile plein-air studio instrument built for outdoor painters, urban sketchers, and landscape illustrators squinting at sunlit subjects through gloved hands. Zero decorative bloat, crisp optical markings, high-contrast legibility under direct sun or dim studio lamps.

## 2. Color System (WCAG AA >= 4.5:1 Verified)
- **Light Mode ("Sunlit Field Paper"):**
  - `background` / `surface`: `#F2F0EC` (Warm Cotton Rag Paper)
  - `surfaceContainer`: `#ECE9E2`, `surfaceContainerHigh`: `#E2DDD4`, `surfaceVariant`: `#D9D4C8`
  - `onBackground` / `onSurface`: `#151815` (~15.8:1 contrast on `#F2F0EC`)
  - `onSurfaceVariant`: `#434942` (~8.2:1 contrast on `#F2F0EC`)
  - `primary`: `#2D5A4C` (Deep Verdigris Easel Green — ~6.9:1 on `#F2F0EC`), `onPrimary`: `#FFFFFF` (~8.0:1)
  - `primaryContainer`: `#CFE3DB`, `onPrimaryContainer`: `#0F2921`
  - `secondary`: `#8A4F16` (Burnt Sienna Ochre — ~5.5:1 on `#F2F0EC`), `onSecondary`: `#FFFFFF`
  - `secondaryContainer`: `#F7DFC4`, `onSecondaryContainer`: `#381D04`
  - `tertiary`: `#D48C46` (Warm Ochre Highlight Accent for dark-ink badges/dials with `#1D1206` ink)
  - `error`: `#A62626`, `onError`: `#FFFFFF`
- **Dark Mode ("Matte Charcoal Viewfinder"):**
  - `background` / `surface`: `#121412` (Matte Charcoal Frame)
  - `surfaceContainer`: `#1B1E1B`, `surfaceContainerHigh`: `#242824`, `surfaceVariant`: `#2C312C`
  - `onBackground` / `onSurface`: `#F2F0EC` (~15.8:1 contrast on `#121412`)
  - `onSurfaceVariant`: `#C2C7BE` (~9.8:1 contrast on `#121412`)
  - `primary`: `#7BC4AC` (Luminous Celadon — ~8.8:1 on `#121412`), `onPrimary`: `#09241B`
  - `primaryContainer`: `#2D5A4C`, `onPrimaryContainer`: `#E3F4EE`
  - `secondary`: `#D48C46` (Warm Ochre Gold — ~6.4:1 on `#121412`), `onSecondary`: `#231403`
  - `secondaryContainer`: `#4B3014`, `onSecondaryContainer`: `#F9DFC2`
  - `error`: `#F28B82`, `onError`: `#3B0907`
- **Material You Dynamic Color:** Optional toggle in Settings (default `false` so the signature Matte Charcoal / Field Paper easel palette renders on first launch).

## 3. Typography Pairing
- **Display (`display*`, `headline*`):** `DM Serif Display` (`res/font/dm_serif_display.ttf`) — editorial studio authority.
- **UI & Body (`title*`, `body*`, `label*`):** `Work Sans` (`res/font/work_sans.ttf`) — clean, generous aperture legibility up to `150%` `fontScale`.
- **Technical Metrics (`tnum`):** `JetBrains Mono` (`res/font/jetbrains_mono.ttf`) with `fontFeatureSettings = "tnum"` on value mass percentages, threshold angles, contrast ratios, and aspect ratios.

## 4. Navigation Paradigm: CameraX Live HUD Workbench
- Zero generic bottom-navigation tabs. The app launches straight into the full-bleed **Live HUD Viewfinder Workbench**:
  - Top translucent HUD rail (`statusBarsPadding()`) for active Value Mode status, Sunlight Contrast Boost, Studies Archive, Pigment Cards, and Settings/Pro Sync.
  - Center full-bleed Viewfinder Canvas: live CameraX `PreviewView` + YUV luminance processor when camera is active, or seamless built-in **Plein-Air Reference Studio** (procedural Coastal Headland, Alpine Barn, Olive Grove + Gallery photo import) when offline/unpermitted/no-camera.
  - Signature interactive `Canvas`: **NotanThresholdArcCanvas** (edge-thumb semi-circular arc dial with haptic 5%-detent ticks) + **CompositionReticleOverlay** (Rule of Thirds, rotatable 0°/90°/180°/270° Golden Spiral, Baroque/Sinister Diagonals, 1:1.414 / 4:5 / 16:9 crop masks).
  - Bottom Field Easel Strip (`navigationBarsPadding()`): Value step mode selector chips, Reticle & Spiral rotation controls, tactile Shutter button, Pigment Card quick-log, and Gemini 2.5 Flash Critique trigger.

## 5. Signature Native Android Superpowers
1. **Gloved Hardware Volume-Key Shutter:** Pressing Volume Up/Down in the Workbench snaps a 5-value study immediately without removing painting gloves.
2. **Quick Settings Tile (`NotanTileService`):** Launches straight into 5-Value Plein-Air Study mode from the Android shade.
3. **Jetpack Glance Home Widget (`NotanQuickStudyWidget`):** Displays latest study light/shadow ratio and 1-tap launches into 2-Step Notan or 5-Value Study.
4. **App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for `2-Step Notan` and `5-Value Study`.
