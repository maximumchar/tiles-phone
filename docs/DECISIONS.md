# Decisions Log (`docs/DECISIONS.md`)

Record non-obvious architectural, device, and design decisions here with date and evidence.

## 2026-12-21 — Phase 0 kickoff & device verification

1. **Workspace location:** `/Users/ashishdulapalli/tiles-phone/` (git repo, `main` branch). Working name `Tiles`; avoid "Metro", "Windows", "Windows Phone", "Microsoft", "Segoe" in shipped names/strings/assets.
2. **Real device bootloader is LOCKED (correction to original plan):**
   - Verified via ADB:
     - `ro.boot.verifiedbootstate=green`
     - `ro.boot.flash.locked=1`
     - `ro.boot.vbmeta.device_state=locked`
   - Decision: **Keep bootloader locked, never root, never flash.** Build purely as Layer A on stock Nothing OS.
3. **Device OS is Nothing OS 4.1 (Android 16 / SDK 36):**
   - `ro.nothing.version.id=4.1`, `ro.build.display.id=B4.1-261028-1606`, `ro.build.id=BP2A.250605.031.A3`, security patch `2026-11-01`.
   - Stock Android 17 is not shipping for CMF Phone 1 (`tetris`) [S].
   - Decision: Compile Layer A against **`compileSdk = 36`**, keep APIs compatible with API 37.
4. **Stock camera preserved:**
   - `com.nothing.camera` v`16.1.00.93.20` (`versionCode=161009320`, `minSdk=34`, `targetSdk=36`).
   - Decision: Never remove, replace, or modify its data or permissions. Always launch in Original mode.
5. **Existing third-party launcher & accessibility service observed:**
   - Default HOME: `bitpit.launcher/.ui.HomeActivity` (Niagara Launcher).
   - Enabled a11y service: `org.kde.kdeconnect_tp/org.kde.kdeconnect.KdeConnectAccessibilityService` (`accessibility_enabled=1`).
   - Implication: Gives us an immediate baseline to check FamApp (`com.fampay.in`) and UPI apps (`GPay`, `BHIM`, `super.money`, `Paytm`) against both a custom launcher and an active accessibility service.
6. **Build JDK pinned to JDK 21 (JBR 21.0.11):**
   - Host default `java` is Temurin 25.0.4.1, which is incompatible/untested with cached Gradle 8.11.1.
   - Decision: Use `/Users/ashishdulapalli/Library/Java/JavaVirtualMachines/jbr-21.0.11/Contents/Home` for all Gradle builds.
7. **Host build scope (MacBook Air M5, 16 GB RAM, 67 GB free disk):**
   - Great for Layer A + Android Emulator (Hypervisor.Framework accel verified).
   - Not enough RAM/disk for local AOSP Layer B builds (requires Linux, 32+ GB RAM, 300+ GB disk).
8. **Handoff logging policy:**
   - Per human request, `/Users/ashishdulapalli/tiles-phone/plan.md` §14 is updated after **every prompt** and stays completely self-contained.
9. **Verified Android 16 restricted-settings appop:**
   - Confirmed directly on device: `ACCESS_RESTRICTED_SETTINGS` (not `RESTRICTED_SETTINGS_ALLOWED`).

## Open decisions (updated 2026-12-21)
- **DECIDED — Banking baseline:** All 5 installed payment apps (`FamApp`, `GPay`, `BHIM`, `super.money`, `Paytm`) work with Niagara + KDE Connect a11y service; human explicitly deprioritized banking/root-hiding in favor of maximum WP 8.1 OS authenticity.
- **DECIDED — Fidelity target:** Pure **Windows Phone 8.1 (Nokia Lumia)** replica (not W10M hybrid drift), with ztOS-grade 3D animations as **#1 priority**.
- **DECIDED — Tile grid default:** **3 medium columns across (= 6 small cells, WP 8.1 large-screen mode)** — matches 6.67" `1080×2400` and ztOS default; optional 2-column toggle.
- **DECIDED — Sideport reuse:** **Fork Sideport logic (MIT)** for third-party app re-rendering.
- **DECIDED — Distribution:** **Private use only**, pushed to a **private GitHub repo** (needs `gh` CLI installed/authed or empty repo URL from human).
- **DECIDED — Carrier:** **Jio** (for VoLTE/VoWiFi checks on any future ROM).
- **DECIDED — Home / Start icon (private-use human override, 2026-12-21):** Human explicitly authorized using the classic WP 8.1 perspective four-pane Start emblem in the bottom nav bar for this **private-use-only** project. (Replace with original glyph before any public release.)
- **DECIDED — Emulator-first gate before unlock:** Human confirmed bootloader stays **LOCKED** until everything works completely fine on the Mac emulator first.
- **DECIDED — Full AOSP ROM Fork is the PRIMARY goal (2026-12-21):** Human explicitly wants core AOSP source code modified directly (ColorOS / OneUI / HyperOS style), NOT a launcher sitting on top of stock Android. Existing Gradle app stays as the verified WP 8.1 motion/UI seed (`TilesLauncher` + `Selawik` + `ztOS` motion math). Compiling AOSP requires a **Linux x86_64 machine (32–64 GB RAM, 350–450+ GB SSD)** — not feasible locally on this MacBook Air M5 (16 GB / 67 GB free).
- **DECIDED — Active $0 Execution Path (Path 2, 2026-12-21):** Human cannot rent a paid Linux VM right now and picked **Path 2**: build real system-wide WP 8.1 mods **100% locally on Mac** using **RRO Framework Overlays** (`:overlay-framework`), **Magisk/KernelSU Selawik system font module** (`system-mod/magisk-selawik-font/`), and **LSPosed/Xposed SystemUI + global WindowManager Turnstile hooks** (`:system-hooks`) — tested on a **rootable `google_apis` (`userdebug`) emulator FIRST** before ever unlocking/rooting/flashing the CMF Phone 1! (`aosp/` toolkit remains saved in git if free cloud credits or a Linux box become available later.)
- **STILL OPEN:**
  - Does the user also drop the **stock Nothing camera** requirement if pursuing a custom Android ROM (Layer B), or must `com.nothing.camera` still work?
  - Top **5–10 daily apps** for Phase 5 recipes (user asked what recipes are — explained in reply).
  - Compute for Layer B AOSP ROM build: MacBook Air M5 (16 GB RAM, 67 GB free) **cannot** compile full AOSP locally — will user rent/use a Linux build box (32+ GB RAM, 300+ GB disk) once Layer A+/motion engine works, or start with Layer A+ and emulator first?
  - Explicit approval before ANY bootloader unlock / wipe / flash (bootloader is still **LOCKED**).
  - Whether to install `cmdline-tools` + Android 16 (`android-36`) emulator system image vs using existing `Medium_Phone_API_37.0` AVD.
