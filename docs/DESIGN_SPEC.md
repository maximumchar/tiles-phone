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

## 5. Tiles, App Bar, Motion — To Be Measured `[M]`
- Tile cell size (4-col vs 6-col), exact 8.1 tile gap `[V]`, tile corner radius = `0` `[S]`.
- App Bar collapsed & expanded heights `[M]`.
- Signature tile-position-aware launch & exit animation angles, rotation axes, stagger delays, durations, easing `[M]` from reference recordings + WP Toolkit source.
- Turnstile, Swivel, Slide, Tilt parameters `[M]`.
