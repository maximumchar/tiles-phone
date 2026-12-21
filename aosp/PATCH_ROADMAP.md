# AOSP Patch Series Roadmap (`aosp/PATCH_ROADMAP.md`)

**Target base:** **Android 16** (chosen to match CMF Phone 1 stock Nothing OS 4.1 generation, kernel 6.1, and existing `CMF-Phone1` `16-qpr2` / `lineage-23.x` community trees — fewer HAL/blob mismatches than Android 17).
Exact branch/tag is selected and recorded in `docs/DECISIONS.md` when syncing on the Linux box.

All visual & timing constants come from [`../docs/DESIGN_SPEC.md`](../docs/DESIGN_SPEC.md) (Lumia 820 / WP 8.1 captures via `ztOS`, unified `FOV = 34°`, `wp_log(10)`, `TILE_OUT_DEG = 88°`, `TURN_OUT_DEG = 80°`, `BACK_GAP_MS = 110 ms`).

## Ordered Patch Queue (One Clean Feature Per Commit / Patch)

| # | AOSP Repo(s) | What Changes | Emulator Pass Check |
| --- | --- | --- | --- |
| **0000** | *(unmodified baseline)* | Sync & compile stock `aosp_cf_x86_64_only_phone-userdebug` | Boots to Cuttlefish `https://localhost:8443`, `adb shell` works |
| **0001** | `frameworks/base/data/fonts/` + `vendor/tiles/fonts/` | Install **Selawik** (Light, Semilight, Regular, Semibold, Bold; SIL OFL 1.1) and map as system default sans-serif replacing Roboto | System clock, Settings, notifications all render in Selawik |
| **0002** | `frameworks/base/core/res/res/` | Zero-radius flat widgets, kill Material ripples & dynamic Monet color, AMOLED black dark default, **20 WP 8 accent colors** | Buttons, toggles, dialogs, checkboxes are flat sharp-cornered |
| **0003** | `frameworks/base/packages/SystemUI/` | WP 8.1 **Status Bar** (clean icons, minimal battery/signal/clock) + **Navigation Bar** (Back, WP 8.1 Start emblem, Search) | Nav bar & status bar match Set A screenshots at `1080×2400` |
| **0004** | `frameworks/base/libs/WindowManager/Shell/` + `services/core/java/com/android/server/wm/` | **Global framework-level Turnstile & tile-position-aware launch/exit transitions** for ALL Android apps (`88°`/`80°` left-edge swings, `110 ms` black beat, `Log(10)` settle) | Every app (Chrome, Settings, Contacts, etc.) opens/closes with WP 8.1 swing |
| **0005** | `frameworks/base/packages/SystemUI/` | WP 8.1 **Lock Screen** (large Selawik Light clock, date, swipe up) + **Action Center** (4+12 tilting quick actions, interactive notifications) + **Volume Overlay** + **Power-down Curtain** | Pull-down shade, lock screen, volume slider, power menu all match WP 8.1 |
| **0006** | `vendor/tiles/` + `packages/apps/TilesLauncher/` | Preinstall our **Tiles** launcher (`:design` + `:launcher`) as `priv-app` default `HOME` with `privapp-permissions` and broadcast tile-bounds hook to Patch `0004` | Boots straight to 6-cell WP 8.1 Start screen; tapping any tile triggers global swing |
| **0007** | `packages/apps/Settings/` | WP 8.1 **`SETTINGS / system | apps` pivot** replacing Android Settings layout, accent picker connected to system overlay | Every top-level setting category lives in pivot/lowercase style |
| **0008** | `packages/apps/TilesIME/` + `device/nothing/tetris` | Flat dark WP 8.1 keyboard (cursor nubbin, lowercase keys) + port patch series onto CMF Phone 1 (`tetris`) trees (`NothingOSS/android_kernel_6.1_nothing_mt6878`) | Cuttlefish full pass FIRST → then human backup/approval → `tetris` bring-up (incl. Jio VoLTE/VoWiFi) |

## Branding / License Note
- **Private-use build only** while using the perspective four-pane WP 8.1 Start emblem (replace with original geometric glyph before any public release).
- Selawik fonts are **SIL OFL 1.1** (`docs/SELAWIK_OFL_LICENSE.txt`).
- Re-implement all `ztOS` motion math cleanly in Java/Kotlin (no GPL code copied into Apache 2.0 AOSP framework files).
