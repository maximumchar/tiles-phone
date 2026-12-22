# Design Specification (`docs/DESIGN_SPEC.md`) — Skeleton

Every measurement used in code must carry an evidence tag:
- **[S]** sourced from documentation (see `plan.md` Appendix A).
- **[M]** measured directly on the CMF Phone 1 or from reference captures.
- **[R]** recalled from memory — **verify before finalizing**.
- **[V]** requirement from the human's reference video transcript.

Product naming rule: **Never** use "Metro", "Windows", "Windows Phone", "Microsoft", "Segoe", or the four-pane Windows logo in code, strings, icons, or assets. Working name: **Tiles**.

---

## 1. Device & Scale Constants [M, verified 2026-12-21]

| Token | Value | Source |
| --- | --- | --- |
| Physical width | `1080 px` | `[M]` `adb shell wm size` |
| Physical height | `2400 px` | `[M]` `adb shell wm size` |
| Display density | `420 dpi` (`2.625 px/dp`) | `[M]` `adb shell wm density` |
| Refresh rates | `60.0 Hz`, `120.00001 Hz` (default/active: 120 Hz) | `[M]` `dumpsys display` |
| Display cutout (top) | `106 px` (`Rect(454, 0 - 540, 106)`) | `[M]` `dumpsys display` |
| Corner radius | `96 px` (all 4 corners) | `[M]` `dumpsys display` |
| WP design width | `480 WP units` | `[R]` WP WVGA logical width |
| Fit-width scale | **`2.25 px / WP unit`** (`1080 / 480`) | `[M-derived]` |
| DP per WP unit | `0.85714 dp / WP unit` (`2.25 / 2.625`) | `[M-derived]` |
| Screen height (WP units) | **`1066.67 WP units`** (`2400 / 2.25`, +266.67 vs 800) | `[M-derived]` |
| Top cutout (WP units) | `47.11 WP units` (`106 / 2.25`) | `[M-derived]` |
| Touch target recommended | `9 mm` (min `7 mm`, min spacing `2 mm`, visual 60–100%) | `[S]` |

## 2. Grid & Margins

| Token | Value (WP units) | Source |
| --- | --- | --- |
| Left/right margin | `12` or `24` | `[S]` |
| Spacing increment | multiple/subdivision of `12` | `[S]` |
| Debug grid square | `25 × 25` inside `24` padding, `12` gap | `[S]` MetroGridHelper |
| Scroll bottom padding | `95` | `[S]` |
| Title panel margin | `12, 17, 0, 28` | `[R, verify]` |
| Page title margin | `9, -7, 0, 0` | `[R, verify]` |
| Content panel margin | `12, 0, 12, 0` | `[R, verify]` |

## 3. Typography (`Selawik`, SIL OFL 1.1)

Font files (verified 2026-12-21): `selawkl.ttf` (Light 300), `selawksl.ttf` (Semilight 350), `selawk.ttf` (Regular 400), `selawksb.ttf` (Semibold 600), `selawkb.ttf` (Bold 700).

| Token | WP units | Points (`×0.75`) | PX (`×2.25`) | Source |
| --- | --- | --- | --- | --- |
| Small | `18.667` | `14 pt` | `42 px` | `[S]` |
| Normal (min body) | `20` | `15 pt` | `45 px` | `[S]` |
| Medium | `22.667` | `17 pt` | `51 px` | `[S]` |
| MediumLarge | `25.333` | `19 pt` | `57 px` | `[S]` |
| Large | `32` | `24 pt` | `72 px` | `[S]` |
| ExtraLarge | `42.667` | `32 pt` | `96 px` | `[S]` |
| ExtraExtraLarge (Title1) | `72` | `54 pt` | `162 px` | `[S]` |
| Huge | `186.667` | `140 pt` | `420 px` | `[S]` |

Case rules `[S]`:
- **Page titles:** lowercase (enforced by composable).
- **Section titles:** ALL UPPERCASE (enforced by composable).
- List item text: ≥12 WP units tall.

## 4. Color Palette

### 20 WP 8 Accent Colors `[S]`
| Name | Hex | Name | Hex |
| --- | --- | --- | --- |
| Lime | `#A4C400` | Crimson | `#A20025` |
| Green | `#60A917` | Red | `#E51400` |
| Emerald | `#008A00` | Orange | `#FA6800` |
| Teal | `#00ABA9` | Amber | `#F0A30A` |
| Cyan | `#1BA1E2` | Yellow | `#E3C800` |
| Cobalt | `#0050EF` | Brown | `#825A2C` |
| Indigo | `#6A00FF` | Olive | `#6D8764` |
| Violet | `#AA00FF` | Steel | `#647687` |
| Pink | `#F472D0` | Mauve | `#76608A` |
| Magenta | `#D80073` | Taupe | `#87794E` |

### Theme Color Roles `[S names; hex values TBD]`
- Background, Foreground, Chrome, Subtle, ContrastBackground, ContrastForeground, Accent, Disabled, Semitransparent: **`[M]` measure from Set A reference captures**.
- Default theme: Dark (AMOLED battery savings). Avoid pure `#000000` or `#FFFFFF` as a *tile* background `[S]`.

## 5. Tiles, App Bar, Motion — Sourced from `ztOS` (`Lumia 820` 60fps & `WP 8.1` 30fps captures + `uixrender.dll`)

> Verified 2026-12-21 by inspecting `Zerone-Laboratories/ztOS` (`ztmetro/ztmetro.c` & `ztmetro/core/zrnmetrocore.{h,c}`), which timed these constants directly off real Lumia recordings and `UIXMobile` / `uixrender.dll`. Re-implement cleanly in Kotlin/Compose/GLES; tune final feel at 120 Hz on the CMF Phone 1.

### 5.1 Start Grid Decision (CMF Phone 1, 6.67" `1080×2400`)
- **Default: 3 medium columns across (= 6 small cells across, WP 8.1 large-screen mode)** — matches Lumia 1520/930 proportions and `ztOS` default (`columns = 3`).
- Optional toggle: 2 medium columns (4 small cells, WP 8.0 style).

### 5.2 Projection & Easing Equations `[S: ztOS]`
- **Single perspective projection:** vertical FOV = **`34°`** (`FOV_DEG = 34`). Every tile, bar, and page is a textured quad with a 4×4 model matrix under one perspective camera.
- **WP `uixrender.dll` easing curve:**
  - `g(t, b) = (b^t - 1) / (b - 1)` (equals `t` when `b == 1`)
  - `Exp(w) = g(t, w)` (accelerating)
  - `Log(w) = g(t, 1 / w)` (decelerating; `Log(10)` lifts a pressed tile!)
- **Launch Bezier:** `cubic-bezier(0.2, 0.0, 0.0, 1.0)` (`LAUNCH_BEZIER_X1=0.2, Y1=0.0, X2=0.0, Y2=1.0`).
- **Live-tile rock-back overshoot:** back-ease-out (`c1 = 1.70158 * overshoot / 0.1`, `c3 = c1 + 1`, `1 + c3*(t-1)^3 + c1*(t-1)^2`).
- **Exponential ease-out (default):** `(1 - 2^(-10*t)) / (1 - 1/1024)` (and reversed for ease-in).

### 5.3 Press Tilt `[S: ztOS]`
| Constant | Value | Note |
| --- | --- | --- |
| `TILT_DEG` | `14°` | Max lean toward finger |
| `TILT_LIFT` | `40 pt` | Max far-end rise |
| `PRESS_SINK` | `0.045` (`MAGNET_SINK = 0.12` center press) | Share of eye distance |
| `TILT_IN_MS` | `70–90 ms` | Press down |
| `TILT_OUT_MS` | `200 ms` | Release on `Log(10)` |
| `MAGNET_RANGE` | `188 pt` | WP 250 px on 480-wide screen |

### 5.4 Signature Tile-Position-Aware Launch & Exit `[S: ztOS]`
| Constant | Value | Note |
| --- | --- | --- |
| `TILE_OUT_DEG` | `88°` | Tile swings edge-on around its **left edge**, right edge toward viewer |
| `TILE_OUT_DEPTH` | `0.09` | Share of eye distance pulled closer |
| `TILE_OUT_LIFE_MS` | `180 ms` | Single tile exit life (Lumia raw was 85 ms; 180 ms gives ~1.0 deg/ms symmetry) |
| `TILE_OUT_SWEEP_L / R` | `0.047 / 0.098` | Horizontal sweep left, share of screen width |
| `TILE_ROW_MS` | `50 ms` | Stagger from bottom row up |
| `TILE_LEFT_MS` | `51 ms` | Left neighbor departs after right neighbor |
| `TILE_SMALL_EARLY_MS` | `33 ms` | Small tiles depart sooner |
| `TILE_LAST_LATE_MS` | `70 ms` | Top-left tile departs later |
| `TILE_TAPPED_WAIT_MS` | `80 ms` | Tapped tile lingers alone before exiting |
| `TILE_TAPPED_LIFE_MS` | `out_ms × (55/85)` | Tapped tile's quicker exit (~116 ms at 180 ms base) |
| `TILE_IN_DEG` | `69.8°` | Returning tiles start turned away |
| `TILE_IN_DEPTH` | `0.182` | Share of eye distance behind screen |
| `TILE_JITTER_MS / SPEED / TRAVEL` | `6 ms / 0.05 / 0.15` | Subtle organic per-tile variation |
| `TURN_GAP_MS / BACK_GAP_MS` | `110–170 ms` | Black beat between Start leaving and app swinging in |
| `APP_IN_MS` | `300–520 ms` | App swings in from behind (`TURN_IN_DEG = 80°`) |
| `APP_OUT_MS` | `250 ms` | App swings away on close (`TURN_OUT_DEG = 80°`) |
| `LAUNCH_MS / FLIP_DEG / XFADE_MS` | `380 ms / 180° / 300 ms` | Alternate splash-flip constants (`ztmetro.c:22364`) |

### 5.5 Page Turnstile (In-App Rows) `[S: ztOS]`
| Constant | Value | Note |
| --- | --- | --- |
| `ROW_OUT_MS` | `128 ms` | `UIXMobile TurnstileForwardOut` |
| `ROW_IN_MS` | `180 ms` | Incoming row |
| `ROW_STAGGER_MS` | `33 ms` | Between consecutive rows |
| `ENTER_STAGGER_MS / ROW_MS / TITLE_MS` | `28 / 190 / 200 ms` | App first-page entrance |
| `ENTER_HOLD_MS` | `60 ms` | Before a touch may cut entrance short |
| `GAP_MS` | `120 ms` | Black gap between pages |
| `TURN_OUT_DEG / TURN_IN_DEG` | `50° / 80°` | Row swing around left edge |

### 5.6 Chrome Timings `[S: ztOS]`
- Action Center shade settle: `SHADE_MS = 260 ms`, `SHADE_TOP = 50`, `SHADE_SIDE = 4`, `SHADE_GAP = 3`, 4 quick actions across (each a tilting quad).
- Toast: swivel in `300 ms`, swivel out `199 ms`.
- Still to measure `[M]` from `reference/set-a-wp81/` captures: exact dark/light theme role hex values, exact tile gap & WP 8.1 App Bar height, exact Nav Bar height & glyphs.

### 5.7 Native Android Navigation Bar — WP 8.1 Icons & Functions (Human Requirement, 2026-12-22)
Replace Android's native 3-button nav icons AND actions via `:system-hooks` (or AOSP Patch `0003`):
| Slot (`SystemUIGoogle.apk` ID) | WP 8.1 Icon | Tap Action | Long-Press Action |
| --- | --- | --- | --- |
| Left (`id/back`) | Thin left arrow (`←`, `Wp81BackDrawable`) | Back | **Recents / App Switcher** (`IStatusBarService.toggleRecentApps`) |
| Center (`id/home`) | Perspective 4-pane Start mark (`Wp81StartDrawable`, private build) | Home / Start | Reachability / Voice (future) |
| Right (`id/recent_apps`) | Thin magnifying glass (`🔍`, `Wp81SearchDrawable`) | **Search** (`com.tiles.app` search / `ACTION_WEB_SEARCH`) | Recents backup |
