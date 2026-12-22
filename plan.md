# Tiles (CMF Phone 1) — Master Plan & Handoff

> **READ THIS FIRST (FOR EVERY NEW AGENT / CONVERSATION)**
>
> - **Workspace root:** `/Users/ashishdulapalli/tiles-phone/` (put ALL project files here; do not scatter files into `~/Downloads`, Desktop, or `/tmp`).
> - **Original untouched plan copy:** `/Users/ashishdulapalli/tiles-phone/docs/ORIGINAL_PLAN.md` (originally from `/Users/ashishdulapalli/Downloads/Metro Phone Plan.md`).
> - **MANDATORY HANDOFF RULE (HUMAN REQUIREMENT):** After **every single prompt**, update the **"14. Handoff & Session Log"** section at the bottom of THIS file (`plan.md`) with:
>   1. What you did (files created/edited, commands run).
>   2. What worked (verified results, exact values).
>   3. What failed / gotchas discovered.
>   4. What **NOT** to do (dead ends, wrong assumptions, traps).
>   5. Exact current state & git status.
>   6. What to do next (specific, actionable).
>   The human only passes `plan.md` to new conversations when switching accounts/limits, so `plan.md` must stay completely self-contained.
> - **PRIMARY TRACK (CORRECTED BY HUMAN, 2026-12-21): FULL AOSP ROM FORK — NOT "just a launcher on top of stock Android"!**
>   - Human explicitly clarified they want to **modify AOSP source code directly** (like ColorOS, OneUI, HyperOS): `frameworks/base` (SystemUI, Lock Screen, Status Bar, Action Center, Nav Bar, Volume Overlay, Power Curtain, Fonts, Flat Widgets/Tilt), **`WindowManager/Shell` global Turnstile & tile-launch transitions for ALL apps**, `packages/apps/Settings`, default `priv-app` Start launcher (`TilesLauncher`), and `TilesIME`.
>   - **Current `maximumchar/tiles-phone` Gradle app** is NOT the final product — it is our **verified design/motion prototype + future preinstalled AOSP system app codebase** (Selawik OFL fonts + exact `ztOS` 3D motion constants already built & verified on emulator!).
>   - **Why AOSP hasn't been cloned/compiled yet (HARDWARE LIMIT):** This MacBook Air M5 has **16 GB RAM, 67 GB free disk, macOS ARM64**. AOSP requires a **Linux x86_64 host** with **32–64 GB RAM** and **350–450+ GB free disk** (macOS host compilation is unsupported by Google).
>   - **Bootloader/flash gate (UNCHANGED):** Stay on virtual device / emulator (**Cuttlefish** or **AVD built from our modified AOSP**) until the modified ROM works completely fine; ONLY then unlock/flash CMF Phone 1 (`00120647Y003635`, currently **LOCKED**) with explicit approval + off-device backup + verified stock restore!
> - **Current Phase:** **Path 2 LIVE on `Tiles_API_36_Root` — WP 8.1 native NavBar icons + functions BUILT in `:system-hooks`!**
>   - **Active on emulator:** `com.tiles.overlay.framework` + `com.tiles.overlay.systemui` (`STATE_ENABLED`, sharp `0dp` QS tiles/brightness/notifications/volume fill), system-wide **Selawik font**, **Cobalt `#0050EF` Monet preset**, persistent Dark Mode, 3-button nav, `com.tiles.app` as DEFAULT `HOME`!
>   - **`:system-hooks` upgraded with full WP 8.1 native NavBar icons + actions** (verified Android 16 IDs `id/back`, `id/home`, `id/recent_apps`):
>     - Left (`←`, `Wp81BackDrawable`): tap = Back, **long-press = Recents / App Switcher** (`IStatusBarService.toggleRecentApps`)!
>     - Center (`Wp81StartDrawable`, private build): tap = Start/Home!
>     - Right (`🔍`, `Wp81SearchDrawable`): **tap = Search** (`ACTION_SEARCH` → `com.tiles.app` All Apps / web search fallback), long-press = Recents backup!
>   - **Next milestone:** Root `Tiles_API_36_Root` ramdisk with **Magisk + Zygisk + LSPosed** (`rootAVD`), enable **`:system-hooks`**, and capture live screenshots proving the **WP 8.1 native NavBar + zero-radius dialogs + global Turnstile swings**!
>   - CMF Phone 1 (`00120647Y003635`) stays safely **LOCKED** & untouched until emulator passes completely & human approves.
> - **Private GitHub Repo:** **`https://github.com/maximumchar/tiles-phone`** (`git@github.com:maximumchar/tiles-phone.git`, account `maximumchar`, SSH auth configured via `gh` CLI).
> - **UPDATED HUMAN DIRECTION (2026-12-21):**
>   - **Target:** **Pure Windows Phone 8.1 (Nokia Lumia)** full replica — **#1 priority is animations** (match `ztOS` quality!).
>   - **Grid:** **3 medium columns across (= 6 small cells, WP 8.1 large-screen mode)** — chosen for 6.67" `1080×2400` (optional 2-col toggle).
>   - **Banking/UPI:** Human confirmed all 5 installed apps work today AND said banking/root-hiding is NOT a blocker anymore — wants a **true custom Android OS/ROM** as close to Windows Phone 8.1 as possible (with full Android app compatibility). *(Hard stop still applies: NEVER unlock/flash/wipe/root without explicit per-step human approval + backup + stock restore check!)*
>   - **Sideport:** **Fork his logic (MIT).**
>   - **GitHub:** **DONE** — private repo `https://github.com/maximumchar/tiles-phone` (`maximumchar`, `gh` CLI installed & authed over SSH).
>   - **Carrier:** **Jio** (VoLTE/VoWiFi checks on any future ROM).
>   - **`ztOS` reference analyzed (`upstream/ztOS`, gitignored, 12 MB sparse clone):** Not Android (Arch Linux ARM + Wayland `ztMETRO` C/GLES2 shell for Galaxy S9), so it cannot flash to CMF Phone 1 (`mt6878`). **HOWEVER**, we extracted its **exact Lumia-measured WP 8.1 animation constants, 3D projection (`FOV=34°`), `uixrender.dll` `wp_log`/`wp_exp` formulas, launch/exit tile choreography, and turnstile timings** into `docs/DESIGN_SPEC.md` §5!
>   - **Reference pack received:** 8 WP 8.1 screenshots + `ZTOS Best Windows Phone Recreation.mp4` (138s, 718×1280 @ 30fps) in `reference/set-a-wp81/` (gitignored).
> - **CRITICAL REAL-DEVICE CORRECTIONS (2026-12-21, measured via ADB):**
>   - **Bootloader is LOCKED** (`ro.boot.verifiedbootstate=green`, `ro.boot.flash.locked=1`, `ro.boot.vbmeta.device_state=locked`). Earlier text said "already unlocked (human-reported)" — **that was wrong on the actual phone.** Do NOT unlock it (it wipes the phone!).
>   - **Nothing OS version is `4.1`**, not `4.0` (`ro.nothing.version.id=4.1`, `ro.build.display.id=B4.1-261028-1606`, Android 16 / SDK 36, security patch `2026-11-01`).
>   - **Active default launcher is already third-party:** `bitpit.launcher/.ui.HomeActivity` (Niagara Launcher). Stock launcher `com.nothing.launcher` is also installed.
>   - **An accessibility service is already enabled:** `org.kde.kdeconnect_tp/org.kde.kdeconnect.KdeConnectAccessibilityService` (`accessibility_enabled=1`).
>   - **Stock camera (DO NOT TOUCH):** `com.nothing.camera` v`16.1.00.93.20` (`versionCode=161009320`, `minSdk=34`, `targetSdk=36`).
>   - **Must-work UPI/payment apps found installed:** `com.fampay.in` (FamApp — top priority), `com.google.android.apps.nbu.paisa.user` (GPay), `in.org.npci.upiapp` (BHIM), `money.super.payments` (super.money), `net.one97.paytm` (Paytm).
>   - **Host machine:** MacBook Air, Apple M5 (`arm64`), 16 GB RAM, **67 GB free disk** — suitable for **Layer A + Android Emulator** (Hypervisor.Framework accel works). **NOT** suitable for local Layer B AOSP builds (plan requires 32+ GB RAM, 300+ GB disk, Linux).
>   - **JDK gotcha:** Default shell `java` is Temurin **25.0.4.1**, but Gradle 8.11.1 (cached) needs **JDK 21**. Use JBR 21: `/Users/ashishdulapalli/Library/Java/JavaVirtualMachines/jbr-21.0.11/Contents/Home`.

---

# Project Plan: Tile-Based "Metro" OS for the CMF Phone 1

Working name: **Tiles** (placeholder). Do not use "Metro", "Windows", "Windows Phone", "Microsoft", "Segoe", or the four-pane Windows logo anywhere in names, strings, icons, or assets.

This is the single master plan. It replaces `METRO_ANDROID_PLAN.md` and folds in `SIDEKICK_ANALYSIS.md` (the analysis of Sidekit/Sideport).

Evidence tags used below:
- **[S]** sourced: read from a page fetched while writing this plan (links in Appendix A).
- **[R]** recalled from memory, not verified. The agent must verify before relying on it.
- **[M]** must be measured on the actual phone or from reference captures.
- **[V]** taken from the human's own reference video (a transcript the human supplied); it reflects the human's taste and observations, so treat it as requirements, not as measured specs.
- **[S]** may also point to preview-build coverage listed in Appendix A.

---

## 0. Rules for the agent (read first)

1. Work phase by phase. Do not start a phase until the previous phase's acceptance criteria are met and the human confirms.
2. **Hard stops needing explicit human approval every time:** unlocking the bootloader (it wipes the phone), any `fastboot flash`/`fastboot erase`, factory resets, anything touching the modem/baseband/persist partitions, installing a ROM. Never do these on assumption.
   - The human has approved experimenting on their **primary phone** (they have no second phone) and will **not accept a replacement camera app**. This approval covers Layer A work: installing and uninstalling our apps, setting the launcher as default, enabling the accessibility service and notification access. It does **not** cover unlocking, flashing, or wiping; those still need approval each time, plus the ROM trial protocol in section 8.0.
   - Never remove or replace the stock Nothing camera app, and never touch its data or the camera permissions of other apps.
   - **Never root the phone** (no Magisk, no patched boot images, no root-hiding tools). **Bootloader is actually LOCKED** (verified 2026-12-21 via `getprop`); leave it locked. Banking apps must keep working.
   - **Must-work apps: FamApp (top priority) and the human's UPI apps.** Any change that stops one of them from opening, logging in, or paying is rolled back or put behind an exclusion before anything else continues. Never hide or fake the accessibility service from these apps; if one refuses to run with it enabled, turn the service off visibly (see Phase 5, payment-safe mode).
3. Do not invent Android APIs, manifest attributes, build flags, partition names, or fastboot commands. Check current docs (developer.android.com, source.android.com) or the device's own repos. If unsure, say so and propose how to verify.
4. **Never invent design numbers.** Every Metro measurement used in code must be tagged [S], [R]-then-verified, or [M] in `docs/DESIGN_SPEC.md`, with its source. If a number cannot be sourced or measured, ask the human for a reference screenshot.
5. Develop in an emulator first (section 2.2). On an emulator you can take your own screenshots and read logs with `adb`; do that instead of asking the human. You cannot see the real phone: when something needs on-phone or visual checking there, stop and give the human exact steps and what to send back (screenshots, `adb logcat`).
6. Commit small and often; every commit builds. Keep `docs/DECISIONS.md` (non-obvious choices and why) and `docs/LICENSES.md` (every dependency, asset, and code snippet with its license).
7. Ask before choosing: which Windows Phone version to match, the target Android base, app list, anything needing a paid service.
8. **Update `plan.md` Section 14 (Handoff & Session Log) after every single prompt** (what was done, what worked, what failed, what NOT to do, current state, and exact next steps). Keep `plan.md` completely self-contained so any future conversation can pick up seamlessly from `plan.md` alone.

---

## 1. Goal and fidelity target

Make the CMF Phone 1 look and behave as close as possible to a real Windows Phone, in this priority order: (1) look, (2) motion, (3) interaction model, (4) first-party app set.

**Reference target: the "ideal Windows 10 Mobile" (the hybrid).** The human's goal is what the Windows 10 *technical preview* promised: the look, motion, and consistency of **Windows Phone 8.1**, plus the best *capabilities* that Windows 10 Mobile added. The guiding rule is:

> **Windows 10's capabilities, wearing Windows Phone 8.1's skin.**

Anything Windows 10 Mobile added is built in the 8.1 visual language (lowercase page titles, pivots and panoramas, app bar, tile flip motion, 8.1 tile spacing), never in the 10-style hamburger-menu, Android-like look. Dark theme by default. Use WP 8.0 details where 8.1 isn't documented.

The target comes from the human's own point of view (a video comparing the two, summarized below) and from press coverage of the preview builds. **Confirmed by the human: the ideal is the preview builds closest to Windows Phone 8.1, meaning the earliest ones.** In this plan that is the **first preview (build 9941) as the anchor, and the second preview (build 10051) as the upper limit.** Features that first appeared in later builds (the 10080 build and after) are **optional extras, off by default, and not part of the v1 fidelity target.** The agent must not drift toward the final Windows 10 Mobile look when filling gaps; when in doubt, choose what 8.1 did.

### 1.1 Hybrid feature table

Source tags: **[V]** = from the human's reference video transcript; **[S]** = sourced from preview-build coverage (links in Appendix A); **[R]** = recalled, verify; **[M]** = measure from captures.

**Keep from Windows Phone 8.1 (these define the look and feel)**
| Item | Detail | Source |
| --- | --- | --- |
| Clean, personal look | Not corporate or "boring work device"; colorful, personality-driven | [V] |
| Consistent UI everywhere | System and first-party apps all use the swipe (pivot/panorama) interface, not a mix of styles | [V] |
| Tile spacing | The 8.1 spacing (slightly larger than Windows 10 Mobile's); looks good even with a plain solid-color Start | [V] |
| Solid-color Start | Must look good with an accent color and *no* background image | [V] |
| Launch animation | Opening an app flips the tiles away, **dynamically, based on where the tapped tile is**, then the app appears; leaving an app flips tiles back, again relative to the app's tile. Windows 10 Mobile's plain zoom to screen center is the thing to avoid, including its splash-screen detour | [V] |
| Tile flip personality | Live tiles flip and animate as a core part of the UI | [V] |
| Pivot and panorama navigation | Used in the system apps (calendar, battery, settings and so on) | [V] |

**Take from Windows 10 Mobile / the technical preview (capabilities, in 8.1 style)**
| Item | Detail | Source |
| --- | --- | --- |
| Background image behind Start | Full-size photo behind tiles, as a choice next to solid color | [S] first preview |
| Tile transparency slider | **Optional, off by default.** Slider that makes Start tiles more or less transparent. First seen in build 10080, later than the human's ideal; add in Phase 9 only if asked | [S] later preview |
| Wider color palette | **Optional, off by default.** More colors than the 20 accents of 8.1 (exact list [M]). First seen in build 10080; v1 uses the 20 accents | [S] later preview |
| Redesigned Action Center | Interactive notifications (dismiss an alarm, inline reply by text or voice); collapsed row of quick actions plus an expanded view with up to three rows (8.1 had four programmable quick actions) | [S] first preview |
| Denser Settings | Reorganized, denser, easier-to-scan layout, **but inside the 8.1 pivot chrome**, because the preview's Settings was noted as feeling different from the rest of the OS | [S] first preview |
| Keyboard improvements | Virtual cursor "nubbin" for moving through text; period, comma, and emoji keys on the first page; language switch by press-and-hold on the &123 key | [S] first and second preview |
| Dictation | Live speech-to-text with automatic punctuation | [S] first preview |
| App switcher | Hold Back to open; grid layout on large phones; up to 15 recent apps; works in landscape | [S] second preview |
| Messaging, Phone, People refresh | New visual design (in 8.1 style); voice-call button in the conversation's app bar | [S] second preview |
| Mail and Calendar | Combined app with email/calendar toggle; customizable swipe gestures on mail | [S] second preview |
| Photos | Single view of local photos and cloud photos; tile picks up the theme color and shows pictures | [S] first and second preview |
| Music Now Playing | **Optional, off by default.** Swipe between songs. First seen in build 10080 | [S] later preview |
| Store | **Out of v1 scope.** The new Store design came in build 10080; an app browser or F-Droid-style front end can be revisited later if the human asks | [S] later preview |
| More expandable Start | Windows 10 Mobile let users expand tiles/spacing in ways 8.1 did not; the video's wording is ambiguous, so confirm what the human means | [V, ambiguous] |

**Reject from Windows 10 Mobile (do not copy)**
- The Android-like icon-and-launcher look, hamburger-menu apps, mixed visual styles between apps [V].
- Corporate, flat-gray, "work device" styling [V].
- Zoom-to-center app launch and exit [V].
- Tighter tile spacing [V].
- Bugs introduced by unnecessary features [V]: every added capability needs a stability test.

**Fidelity definition:** a person shown a screenshot or screen recording of Tiles next to the reference should have trouble telling them apart at a glance, and every screen should feel like part of one OS. Each phase has a fidelity check (section 9).

**Honest limit:** third-party apps keep their own layouts. Re-rendering (section 7) gets the popular ones close; the rest get Metro system chrome, font, and transitions around untouched app content. The consistency the human values (the same swipe UI everywhere) is therefore only fully achievable for our first-party apps and the re-rendered ones.

---

## 2. Target device: CMF Phone 1 (codename `tetris`)

Facts (measured via ADB on 2026-12-21 unless tagged otherwise):
- Model / Product / Device: `A015` / `TetrisIND` / `Tetris` (`Nothing`, board `Tetris`, hardware `mt6878`, CPU ABI `arm64-v8a`) **[M, verified 2026-12-21]**.
- SoC MediaTek Dimensity 7300, **8 GB RAM** (`7.2G` usable), **128 GB storage** (`108G` `/data`, `23G` free), microSD slot, 5000 mAh battery **[M for RAM/storage; S for SoC/SD/battery]**.
- Stock software: **Android 16 (SDK 36)**, **Nothing OS 4.1** (`ro.nothing.version.id=4.1`, `ro.build.display.id=B4.1-261028-1606`, `ro.build.id=BP2A.250605.031.A3`, security patch `2026-11-01`), fingerprint `Nothing/TetrisIND/Tetris:16/BP2A.250605.031.A3/2610281606:user/release-keys` **[M, verified 2026-12-21]**.
- Display: **1080×2400**, density **420 dpi** (`2.625` px/dp), refresh rates **60.0 Hz / 120.00001 Hz** (active mode `2` = 120 Hz), display cutout top inset **`106 px`** (`Rect(454, 0 - 540, 106)`), rounded corners radius **`96 px`** all four corners, HDR types `[2, 3, 4]`, physical DPI `330.506 × 411.891` **[M, verified 2026-12-21]**. AMOLED means a black dark theme saves battery; make dark the default.
- Aspect ratio is 20:9 (`1080×2400`), far taller than Windows Phone's 15:9 or 16:9. Start and list screens get extra rows. Design for that explicitly (section 4.12).
- Navigation mode: `2` (gesture navigation) **[M, verified 2026-12-21]**.
- **Bootloader state (VERIFIED 2026-12-21): LOCKED!**
  - `ro.boot.verifiedbootstate=green`
  - `ro.boot.flash.locked=1`
  - `ro.boot.vbmeta.device_state=locked`
  - `ro.boot.slot_suffix=_b`, `ro.boot.dynamic_partitions=true`, `ro.crypto.state=encrypted`
  - *(Note: earlier plan said "already unlocked (human-reported)" — that is FALSE on the connected device. Do NOT unlock.)*
- **Pre-existing launcher & accessibility state (2026-12-21):**
  - Default launcher: `bitpit.launcher/.ui.HomeActivity` (Niagara Launcher). Stock `com.nothing.launcher` also present.
  - Enabled accessibility service: `org.kde.kdeconnect_tp/org.kde.kdeconnect.KdeConnectAccessibilityService` (`accessibility_enabled=1`).
- **Stock camera:** `com.nothing.camera` v`16.1.00.93.20` (`versionCode=161009320`, `minSdk=34`, `targetSdk=36`). **Never touch.**
- **Detected UPI/payment packages:** `com.fampay.in` (FamApp), `com.google.android.apps.nbu.paisa.user` (GPay), `in.org.npci.upiapp` (BHIM), `money.super.payments` (super.money), `net.one97.paytm` (Paytm).

Custom-ROM state (as of Dec 2026) [S: thecustomrom.com]:
- No LineageOS listing for `tetris`.
- Community builds exist: VoltageOS (Android 17, build Nov 13 2026), BlissRoms (Android 17), Evolution X (Android 16), and /e/OS (Android 16, marked official).
- Kernel source mirror (unofficial account on gitea) is Android common kernel 6.1 line with MediaTek BSP, last merged for Nothing OS 2.6 [S]. Nothing also has a GitHub org (NothingOSS).
- Bootloader unlock procedure on this phone [S: /e/ install page]: enable OEM unlocking in Developer options, `adb reboot bootloader`, `fastboot flashing unlock` (approve with Volume Up), then `fastboot flashing unlock_critical`, then reboot. **It wipes the phone.** /e/ lists the bootloader as not lockable with their ROM.

Decision: **build over the existing Nothing OS 4.1 (Android 16) with Layer A. Leave the bootloader LOCKED, do not root, and do not flash anything.** The human wants the stock Nothing camera preserved (section 2.1) and relies on banking apps. A ROM only comes back into play at the Phase 7 gate, under the 8.0 trial protocol (and note unlocking would wipe the phone!).

**Android version target (decided by the human): Android 17 preferred for Layer B, Android 16 as the fallback.**
- Stock Nothing OS 4.1 (Android 16) is the last major OS update for CMF Phone 1 [S].
- Layer A (stock phone) runs on **Android 16** (compile against API 36, avoid APIs newer than needed, keep compatible with API 37).

### 2.1 Development base

**DECISION (human constraint, Dec 2026): the stock Nothing camera must be preserved.** Default: **build and run Layer A on stock Nothing OS 4.1 (Android 16), and do not unlock the bootloader.**
- In Layer A the stock camera (`com.nothing.camera`) stays untouched: it gets a tile, opens in Original mode (never re-rendered), and keeps working normally.
- Layer B (custom ROM) stays optional and gated on Phase 7 + section 8.0 protocol.
- **Alternative path (NOT the default):** Phase 1.5 ROM bring-up before launcher/a11y work — only if the human gives up the stock camera or acquires a second phone.

### 2.2 Emulator first, phone second

Flow: build and test in emulators; put things on the phone only after the emulator passes.
- **Layer A is an app (APK).** Installing it is reversible with no unlock, flash, or wipe.
- **Host environment (measured 2026-12-21):**
  - MacBook Air, Apple M5 (`arm64`), 16 GB RAM, 67 GB free disk.
  - Android SDK: `/Users/ashishdulapalli/Library/Android/sdk`
    - `platforms/android-36`, `platforms/android-37.0`
    - `build-tools/34.0.0`, `build-tools/36.0.0`
    - `platform-tools` (`adb`, `fastboot`)
    - `emulator` v`37.2.13.0` (`Hypervisor.Framework OS X Version 27.3` accel OK!)
    - `system-images/android-37.0/google_apis_playstore/arm64-v8a/`
    - **Missing (optional to add for API 36 AVD):** `cmdline-tools` and `system-images/android-36/google_apis_playstore/arm64-v8a/`
  - Existing AVD: `Medium_Phone_API_37.0` (`1080×2400`, `420 dpi`, `arm64-v8a`, `hw.cpu.ncore=1`, `hw.ramSize=2048` — matches real phone screen dimensions/density, runs API 37 / Android 17).
  - JDKs: Temurin `25.0.4.1` (default — **do NOT use for Gradle 8.11.1!**), JetBrains Runtime **`21.0.11`** at `/Users/ashishdulapalli/Library/Java/JavaVirtualMachines/jbr-21.0.11/Contents/Home` (**use this!**).
  - Cached Gradle wrapper: `gradle-8.11.1-bin` in `~/.gradle/wrapper/dists`.
  - Helper script: `/Users/ashishdulapalli/tiles-phone/scripts/emulator-shot.sh`.

Rules:
1. Match the branch for any future Layer B work.
2. Emulator pass is not a phone pass: judge frame times (60 fps min, 120 Hz target), touch feel, haptics, real-app accessibility trees, and battery on the real phone.
3. Screen profile matches `1080×2400` @ `420 dpi` (real phone).
4. Hardware acceleration is ON (Hypervisor.Framework verified).
5. Some third-party apps refuse emulators; test them on the real phone.

---

## 3. What each layer can and cannot do

| Capability | Layer A (app on stock Nothing OS 4.1) | Layer B (custom ROM) |
| --- | --- | --- |
| Start screen, live tiles, All Apps list | Yes (as the home app) | Yes, built in |
| System font Selawik everywhere | Only inside our own screens | Yes, system-wide |
| Lock screen | No (system-owned) | Yes |
| Status bar / notification shade / Action Center | No. Can only build an in-launcher notifications screen | Yes |
| Navigation bar (Back, Start, Search buttons) | Partly: hide Android's with gesture navigation and draw our own bar inside our screens | Yes |
| Turnstile/swivel/slide transitions for every app | Only our screens and re-rendered apps | Yes, framework-level |
| Third-party apps look like Metro | Re-render popular apps through accessibility; others stay as-is | Same, plus virtual-display options and system-signed service |
| Keyboard | Yes (custom IME, user enables it) | Yes, default |
| Banking/UPI apps | Risk: some apps block when an accessibility service is on | Risk: unlocked bootloader and Play Integrity |

---

## 4. Design specification ("the Metro bible")

Working spec lives in `/Users/ashishdulapalli/tiles-phone/docs/DESIGN_SPEC.md` (skeleton created 2026-12-21).

### 4.1 Units and scale
- Design in **WP units**: 1 unit = WP 480-wide logical pixel [R].
- On CMF Phone 1 (`1080×2400` @ `420 dpi`): **fit-width scaling** `unit = 1080 / 480 = 2.25 px/unit` (`2.25 / 2.625 = 0.85714 dp/unit`) [M-derived].
- Total height in WP units: `2400 / 2.25 = 1066.67 units` (~266.67 extra units over WP's 800-unit screen). Top display cutout `106 px = 47.11 WP units`; corner radius `96 px = 42.67 WP units`.
- Touch targets: recommended 9 mm, minimum 7 mm, minimum spacing 2 mm, visual size 60–100% of target [S].

### 4.2 Grid and margins [S]
- Left margin 12 or 24 units; content, titles, and headers align to it; right margin matches if used.
- Spacing is a multiple or subdivision of 12 units.
- Official debug grid (MetroGridHelper): 25×25-unit squares inside 24 units of padding, 12 units apart. **Build as a debug overlay.**
- Scrollable content ends with 95 units of bottom padding.
- Default WP 8 page template values: title panel margin `12,17,0,28`; page title margin `9,-7,0,0`; content panel margin `12,0,12,0` [R, verify].

### 4.3 Typography
- Use **Selawik** (Microsoft open-source Segoe-metric-compatible font, **SIL OFL 1.1**, verified 2026-12-21): `selawkl.ttf` (Light 300), `selawksl.ttf` (Semilight 350), `selawk.ttf` (Regular 400), `selawksb.ttf` (Semibold 600), `selawkb.ttf` (Bold 700). Fallback: Open Sans.
- Official size resources [S] in WP units (`pt = units × 0.75`): Small 18.667 (14pt), Normal 20 (15pt), Medium 22.667 (17pt), MediumLarge 25.333 (19pt), Large 32 (24pt), ExtraLarge 42.667 (32pt), ExtraExtraLarge 72 (54pt), Huge 186.667 (140pt).
- Styles [S]: Title1 = Semilight at ExtraExtraLarge; also Title2, Title3, Normal, Subtle, Small, Large, ExtraLarge, Huge, GroupHeader, Accent, Contrast.
- Rules [S]: minimum font 15pt; **page titles lowercase; section titles ALL UPPERCASE**; list item text at least 12 units tall. Enforce case in composables.

### 4.4 Color
- WP 8 20 accents [S]: Lime `A4C400`, Green `60A917`, Emerald `008A00`, Teal `00ABA9`, Cyan `1BA1E2`, Cobalt `0050EF`, Indigo `6A00FF`, Violet `AA00FF`, Pink `F472D0`, Magenta `D80073`, Crimson `A20025`, Red `E51400`, Orange `FA6800`, Amber `F0A30A`, Yellow `E3C800`, Brown `825A2C`, Olive `6D8764`, Steel `647687`, Mauve `76608A`, Taupe `87794E`.
- Theme color roles [S]: Background, Foreground, Chrome, Subtle, ContrastBackground, ContrastForeground, Accent, Disabled, Semitransparent. Exact dark/light hex values: **[M]** from reference captures. Dark background is black-based; avoid pure `#000000` or `#FFFFFF` as a *tile* background [S].

### 4.5 Start screen and tiles
- Tile templates [S]: Flip, Iconic, Cycle. Sizes: Small, Medium, Wide. Start Medium, resizable to Small; Wide optional [S].
- Medium = 2×2 small cells, Wide = 4×2 small cells, gaps = 12 units [R]. WP 8.0 = 4 cells across; WP 8.1 = 6-cell mode on large screens [R]. Prototype both on 1080-wide screen.
- Rules [S]: no rounded corners, no 3D; Flip/Cycle tiles show theme color through transparent logo space; Iconic may use brand color; Count badge on all tiles; wide only for content updated at least weekly.
- Behaviors [R]: staggered random live-tile flips, press-tilt, long-press edit mode, drag to reorder, arrow button to All Apps.
- Start backgrounds (hybrid): (1) solid accent color with 8.1 spacing [V]; (2) full-size photo behind tiles with parallax [S]. Optional (off by default, post-10051): transparency slider, wider palette.
- Tile spacing token matches 8.1 (not 10 Mobile tighter spacing) [V].
- All Apps list [R]: alphabetical, letter group headers, jump grid, accent square + white glyph icon, search button.
- Names on tiles lowercase [R, verify].

### 4.6 Pivot and Panorama [S]
- Pivot: ≥2 pages. Panorama: ≤5 sections, portrait only, wraps around, never nest Pivot↔Panorama, no panning controls inside.
- Parallax speeds: title slower than content, background slowest, sections 1:1 with finger. App Bar minimized on panorama. App Bar height: **[M]**.

### 4.7 Motion
- **Signature app launch & exit [V]:** tapping a tile flips *other* tiles away dynamically based on the tapped tile's position, then app appears at that tile's position; exit reverses relative to that tile. NO zoom-to-center or splash-screen detour. Exact angles/stagger/durations/easing: **[M]** from reference recordings + WP Toolkit source.
- Page transitions [S]: Turnstile, Swivel, Slide, Tilt. No color change for touch feedback [S].
- Progress indicators: dotted-line style [R].

### 4.8–4.12 System chrome, Keyboard, Settings/dialogs, Sound/haptics, Tall screen
- Status bar, lock screen, hybrid Action Center (collapsed row + expanded up to 3 rows, interactive notifications & inline reply), toast, dialogs, volume overlay, original 3-button bar glyph. Details **[M]**.
- Keyboard (Phase 6): flat dark keys, lowercase labels, suggestion row, cursor nubbin, period/comma/emoji on first page, long-press `&123` language switch, dictation. Details **[M]**.
- Settings pivot ("system", "applications"), On/Off toggle word, full-screen list pickers, full-width dialogs.
- Original sounds only; short light touch-down haptics.
- Tall screen (20:9 = 1066.67 WP units vs 800): prefer more tile rows; record choice in `docs/DECISIONS.md`.

---

## 5. Legal and branding
- Avoid "Metro" in the shipped product name/strings/icons/assets. Use neutral terms ("tiles", "flat design").
- No Segoe fonts, Windows Phone icons, logos, wallpapers, sounds, or screenshots in shipped builds. Original assets only.
- Code reuse: Sidekit (`HarlenPostill/Sidekit`, MIT — verified 2026-12-21, targets JDK 21 & compileSdk 37); WP Toolkit (Ms-PL, verify before porting). Record all in `docs/LICENSES.md`.

---

## 6. Architecture (Layer A)

Language: Kotlin. UI: Jetpack Compose (custom component library; drop to Views if animation limits block exact transitions).
Compile target: **API 36 (Android 16)** (keep compatible with API 37).

Gradle modules:
`:design`, `:launcher`, `:a11y-engine`, `:ui-model`, `:interpreter`, `:recipes`, `:bridge`, `:apps-*`, `:ime`, `:app`.

### 6.1 Sideport reuse / model notes (MIT)
- `NodeReader`/`UiNode` (worker thread, skip invisible, cap 700 nodes / depth 48, stable handles).
- `ListStitcher`, JSON recipes, in-app Inspector, `TYPE_ACCESSIBILITY_OVERLAY` (opaque, non-focusable until text field), Notification/Media `Bridge`, per-app Projected vs Original toggle.
- Model slots adapted for Tiles: `title`, `pivot[]`, `appBar{buttons, menuItems}`, `content[]`. Redraw latency target: ~200 ms. Empty/unlabelled tree → automatic fallback to Original mode.

### 6.2 Verified Android 16 sideloaded accessibility notes (2026-12-21)
- Android 13–16 blocks sideloaded apps from enabling Accessibility Services / Notification Listeners by default ("Restricted setting").
- Manual UI bypass: trigger the block → Settings → Apps → App info → 3-dot menu → **Allow restricted settings** → verify PIN/biometric → return to Accessibility and toggle on.
- Verified real appop name on this phone (`Nothing OS 4.1 / Android 16`): **`ACCESS_RESTRICTED_SETTINGS`** (confirmed via `adb shell cmd appops get ... ACCESS_RESTRICTED_SETTINGS`).
  - ADB command if 3-dot menu is missing: `adb shell appops set <package_name> ACCESS_RESTRICTED_SETTINGS allow` (do NOT confuse with fake name `RESTRICTED_SETTINGS_ALLOWED`).

---

## 7. Phases, tasks, acceptance criteria

### Phase 0 — Setup, safety, and measurements *(CURRENT — mostly done, waiting on human)*
- [x] Create workspace folder `/Users/ashishdulapalli/tiles-phone/` and initialize git.
- [x] Measure connected device via ADB (`wm size`, `wm density`, refresh rates, cutout, corners, Android/Nothing OS version, bootloader state, stock camera, active launcher, active a11y service, UPI apps).
- [x] Check host environment & emulator accel (Mac M5, 16 GB, 67 GB free, Hypervisor.Framework OK, JBR 21, SDK 36/37, Gradle 8.11.1 cached).
- [x] Verify Sidekit repo/license (MIT), Selawik font weights/license (SIL OFL 1.1), Android 16 `ACCESS_RESTRICTED_SETTINGS` appop, and Nothing OS restore options.
- [x] Draft `docs/RECOVERY.md`, `docs/DECISIONS.md`, `docs/LICENSES.md`, `docs/DESIGN_SPEC.md` skeleton, `scripts/emulator-shot.sh`.
- [ ] **Human answers** Phase 0 questions (Section 12).
- [ ] **Human banking/UPI tolerance test** (test FamApp `com.fampay.in`, GPay, BHIM, super.money, Paytm right now with existing KDE Connect a11y service + Niagara launcher, AND with an overlay app if available).
- [ ] **Human reference captures** placed in `reference/set-a-wp81/`, `reference/set-b-w10tp/`, `reference/recordings/`.
- [ ] **Scaffold Gradle multi-module skeleton** + CI + build & install minimal app on emulator (and then phone after emulator passes).
- [ ] Review `docs/DESIGN_SPEC.md` skeleton and decide: fork Sideport logic or rewrite?
- [ ] Optional: install Android 16 (`android-36`) emulator system image via `cmdline-tools` if exact API 36 emulator is desired (current AVD `Medium_Phone_API_37.0` is API 37).

### Phase 1 — Design system and fidelity harness
Tokens, components, transitions, MetroGridHelper debug overlay (24/12/25), component catalog, golden-screenshot fidelity harness on emulator.

### Phase 1.5 — ROM base and bring-up *(SKIPPED — default path is stock Nothing OS 4.1)*

### Phase 2 — Start screen and launcher
Live tiles, resize, reorder, edit mode, accent picker, All Apps + letter jump, solid & photo-parallax backgrounds, 8.1 spacing token, **tile-position-aware launch/exit animation**.

### Phase 3 — Accessibility engine
Service, reader, model, interpreter, action dispatch, overlay, inspector, ListStitcher, recipes loader.

### Phase 4 — First-party apps
Phone/People, Messaging, Settings (pivot), Camera (launches stock `com.nothing.camera`!) & Photos, Calendar/Mail, Alarms & Clock, Calculator, Notes/Wallet, Music, Maps handoff.

### Phase 5 — Third-party re-render
Bridge first, top 5–10 recipes, generic template, auto-fallback, **payment-safe mode** (visible on/off toggle; test FamApp first).

### Phase 6 — Metro keyboard (IME)
Flat keyboard, suggestion row, cursor nubbin, punctuation/emoji on page 1, `&123` long-press language switch, dictation.

### Phase 7 — Layer A polish and decision gate
In-launcher Action Center approximation, app switcher grid, profiling, backup/restore, `docs/LAYER_B_GO_NO_GO.md`.

### Phase 8 — Layer B: custom ROM for `tetris` *(only if GO; requires Linux 32GB/300GB machine + full approval + camera trial)*

### Phase 9 — Final fidelity audit and release hardening

---

## 8. Layer B details (deferred — see `docs/ORIGINAL_PLAN.md` §8 for full text)
Requires Linux build machine (32+ GB RAM, 300+ GB disk), explicit human approval for every destructive step, verified official stock restore package, off-device backup, and **stock Nothing camera working** on candidate ROM. **Remember: bootloader is currently LOCKED, so unlocking WILL wipe the phone.**

---

## 9. Fidelity QA
Reference pack layout inside `/Users/ashishdulapalli/tiles-phone/reference/`:
- `set-a-wp81/`: ~25 WP 8.1 screenshots (Start dark/light/3 accents, edit mode, All Apps, jump grid, lock screen, Action Center, toast, Settings pivots, People, Messaging, Phone, Photos, Music, Calendar, Keyboard, dialog, progress dots, expanded app bar).
- `set-b-w10tp/`: earliest W10TP builds (9941–10051 only) capability screenshots.
- `recordings/`: WP 8.1 opening/closing apps from tiles in multiple positions (top-left, bottom-right, wide, small), Start entrance, tile flips, turnstile, back, pivot swipe, panorama parallax, edit mode, Action Center pull.

Harness: golden screenshots on emulator, Metro grid overlay, motion log, lint rules (lowercase page titles, uppercase section titles, sharp tile corners, no pure `#000000`/`#FFFFFF` tile bg, min 15pt), `docs/FIDELITY.md` scorecard.

---

## 10–11. Key improvements & risks
Summary in `docs/ORIGINAL_PLAN.md` §§10–11. Top risks: banking/UPI apps detecting a11y services (test FamApp first!), empty a11y trees (auto-fallback), app updates breaking recipes, scope creep, legal branding, Nothing OS 4.1 system-layer bugs, **bootloader locked** (do not unlock!).

---

## 12. Questions for the human (Phase 0 — MOSTLY ANSWERED 2026-12-21)
1. **Expandable Start & target:** **ANSWERED** — Pure **Windows Phone 8.1 (Nokia Lumia)** replica; animations are #1 priority.
2. **Daily driver / banking:** **ANSWERED** — All 5 installed apps (`FamApp`, `GPay`, `BHIM`, `super.money`, `Paytm`) work today; human deprioritized banking in favor of a full WP 8.1 Android OS.
3. **Carrier:** **ANSWERED** — **Jio** (Android 16 / Nothing OS 4.1 measured).
4. **Top 5–10 apps** for Phase 5 recipes — **OPEN** (human asked what recipes are; explained in Session 2 reply).
5. **Tile grid preference:** **DECIDED BY AGENT** — **3 medium columns across (6 small cells, WP 8.1 large-screen mode)** for 6.67" `1080×2400` (matches ztOS default); 2-col toggle optional.
6. **Reference pack:** **RECEIVED** — 8 WP 8.1 images + `ZTOS Best Windows Phone Recreation.mp4` in `reference/set-a-wp81/`.
7. **Distribution:** **ANSWERED** — **Private use only**, push to a **private GitHub repo**.
8. **Sideport reuse:** **ANSWERED** — **Fork Sideport's logic (MIT)**.
9. **Camera constraint & bootloader:** **OPEN** — Confirm whether dropping banking also drops the **"must keep stock Nothing camera"** requirement for a custom ROM (Layer B). Bootloader is still **LOCKED**; unlocking wipes data and requires explicit approval.
10. **Build machine for Layer B custom Android ROM:** **OPEN** — MacBook Air M5 (16 GB RAM, 67 GB free) **cannot** compile full AOSP locally (needs Linux, 32+ GB RAM, 300+ GB SSD). Does the human have / want to rent a Linux build box (e.g. cloud VM) for the full ROM, while we build & nail the **ztOS-exact OpenGL ES 2 / Compose WP 8.1 shell & animations** locally first?
11. **GitHub setup:** **DONE** — `gh` installed & authenticated as `maximumchar` over SSH; private repo created at `https://github.com/maximumchar/tiles-phone`.

---

## 13. Definition of done
- **Layer A:** installs on stock Nothing OS 4.1; Start and All Apps match reference within agreed scores; first-party apps cover daily basics; top apps work through Metro view with clean fallback; keyboard works; docs for build/install/services; all licenses recorded.
- **Layer B (if ever approved):** unmodified base passes bring-up checklist; stock Nothing camera works; lock screen, status bar, shade, nav bar, fonts, transitions match reference; rebasable patch series; recovery tested.

---

## 14. Handoff & Session Log (UPDATE AFTER EVERY PROMPT)

### Session 1 — 2026-12-21 (Phase 0 kickoff)
- **What was done:**
  - Read `/Users/ashishdulapalli/Downloads/Metro Phone Plan.md` in full (528 lines).
  - Connected phone via USB debugging (`00120647Y003635`); initially `unauthorized`, authorized during turn.
  - Measured real CMF Phone 1 (`TetrisIND` / `A015`) specs via read-only ADB commands (display, refresh rates, cutout, corners, Android/Nothing OS version, bootloader/vbmeta props, storage/RAM, stock camera, active launcher, active accessibility service, installed UPI apps).
  - Inspected host macOS environment (CPU/RAM/disk, Android SDK contents, AVDs, Java JDKs, Gradle cache, emulator Hypervisor.Framework acceleration).
  - Verified online facts: Sidekit (`HarlenPostill/Sidekit`, MIT, JDK 21), Selawik font weights & SIL OFL 1.1 license, Android 16 sideloaded a11y restriction + verified exact appop name `ACCESS_RESTRICTED_SETTINGS` directly on the phone, Nothing OS restore tooling (`nothing_archive` / `nothing_flasher` fastboot scripts).
  - Created workspace `/Users/ashishdulapalli/tiles-phone/` with subdirs `docs/`, `scripts/`, `reference/{set-a-wp81,set-b-w10tp,recordings}/`, initialized `git` (`main` branch).
  - Copied untouched original plan to `docs/ORIGINAL_PLAN.md`.
  - Created self-contained `plan.md`, `docs/DECISIONS.md`, `docs/LICENSES.md`, `docs/RECOVERY.md`, `docs/DESIGN_SPEC.md`, `scripts/emulator-shot.sh`, and `.gitignore`.
- **What worked:**
  - ADB device authorization and full read-only spec dump succeeded cleanly.
  - Hypervisor.Framework virtualization confirmed working (`emulator-check accel` returned `accel`, exit 0).
  - Existing `Medium_Phone_API_37.0` AVD already matches real screen (`1080×2400`, `420 dpi`, `arm64-v8a`).
  - `ACCESS_RESTRICTED_SETTINGS` confirmed directly on device via `adb shell cmd appops get`.
  - `gradle-8.11.1-bin`, `platforms/android-36`, `build-tools/36.0.0`, and `jbr-21.0.11` are all already present locally!
- **What failed / surprises:**
  - **First ADB check showed `unauthorized`** until user approved the USB debugging popup.
  - **Initial `web_search` returned a wrong appop name (`RESTRICTED_SETTINGS_ALLOWED`)** — caught and verified against the live phone; real appop is `ACCESS_RESTRICTED_SETTINGS`.
  - **Bootloader state mismatch:** original plan assumed unlocked bootloader, but live `getprop` shows **`LOCKED`** (`green`, `flash.locked=1`, `vbmeta.device_state=locked`).
  - **Nothing OS version mismatch:** live phone is on **Nothing OS 4.1** (`B4.1-261028-1606`, patch `2026-11-01`), not 4.0.
  - `cmdline-tools` (`sdkmanager`/`avdmanager`) and `system-images/android-36` are NOT installed yet (only `android-37.0` system image exists).
  - `gradle` and `gh` are not on `$PATH`.
  - `git` repo initialized and committed (`a154406` / amended with latest log).
- **What NOT to do:**
  - **Do NOT** assume the bootloader is unlocked — it is **LOCKED**. Do NOT unlock, flash, or root.
  - **Do NOT** run Gradle 8.11.1 with default system `java` (Temurin **25.0.4.1**); explicitly set `JAVA_HOME=/Users/ashishdulapalli/Library/Java/JavaVirtualMachines/jbr-21.0.11/Contents/Home`.
  - **Do NOT** use fake appop `RESTRICTED_SETTINGS_ALLOWED`; real name is `ACCESS_RESTRICTED_SETTINGS`.
  - **Do NOT** touch `com.nothing.camera`, its data, or its permissions.
  - **Do NOT** attempt local AOSP Layer B builds on this MacBook Air (only 16 GB RAM, 67 GB free disk).
  - **Do NOT** name anything "Metro", "Windows", "Windows Phone", "Microsoft", or "Segoe" in shipped code/strings/assets.
  - **Do NOT** move past Phase 0 into launcher/Phase 1–2 code before the human answers the Phase 0 questions and confirms the banking tolerance test.
- **Current state:**
  - Workspace: `/Users/ashishdulapalli/tiles-phone/` (git initialized on `main`, Phase 0 docs committed).
  - Real phone connected: `00120647Y003635` (no changes made to phone — 100% read-only inspection so far).
  - Waiting on: human answers to Section 12 questions, FamApp/UPI baseline test confirmation, and approval to scaffold the Gradle project + install API 36 emulator image (or use existing API 37 AVD temporarily).
- **Exact next steps:**
  1. Read human answers to Section 12 questions (record them in `plan.md` §12 and `docs/DECISIONS.md`).
  2. Confirm baseline banking/UPI test results (FamApp, GPay, BHIM, super.money, Paytm with Niagara + KDE Connect a11y service; plus overlay test if available).
  3. Set up Gradle multi-module skeleton (`:app`, `:design`, `:launcher`, `:a11y-engine`, `:ui-model`, `:interpreter`, `:recipes`, `:bridge`, `:ime`) using JDK 21 (`jbr-21.0.11`), `compileSdk = 36`, Gradle 8.11.1, Jetpack Compose.
  4. Verify whether to use existing `Medium_Phone_API_37.0` AVD or install `cmdline-tools` + `android-36` arm64 Play Store system image (check disk space first: currently 67 GB free).
  5. Build minimal skeleton APK, run on emulator with `scripts/emulator-shot.sh`, capture screenshot, verify zero errors, then install on phone (`00120647Y003635`) and verify Phase 0 acceptance criteria.
  6. Update this Section 14 log after the next prompt!

### Session 2 — 2026-12-21 (Human pivot to pure WP 8.1 + ROM goal + `ztOS` deep dive)
- **What was done:**
  - Recorded human answers: all 5 banking/UPI apps work today; pure WP 8.1 (Nokia Lumia) target; fork Sideport (MIT); private GitHub repo; carrier is **Jio**; human strongly wants a full custom **Android ROM** as close to WP 8.1 as possible with **ztOS-level animations as #1 priority**.
  - Inspected `/Users/ashishdulapalli/tiles-phone/reference/set-a-wp81/`: found **8 WP 8.1 screenshots** + **`ZTOS Best Windows Phone Recreation.mp4`** (`718×1280`, 30fps, 138.4s, 26.5 MB). Viewed all 8 images + generated an `ffmpeg` 7×4 contact sheet of the video in scratch storage.
  - Sparse-cloned `Zerone-Laboratories/ztOS` (`--depth 1 --filter=blob:none --no-cone`) into gitignored `/Users/ashishdulapalli/tiles-phone/upstream/ztOS/` (**12 MB** only).
  - Extracted **exact Lumia-measured WP 8.1 motion constants & easing equations** from `ztmetro/ztmetro.c` and `ztmetro/core/zrnmetrocore.{h,c}` (FOV `34°`, `wp_g`/`wp_log`/`wp_exp` from `uixrender.dll`, `LAUNCH_BEZIER(0.2,0,0,1)`, `TILT_DEG=14°`, `TILE_OUT_DEG=88°`, `TILE_IN_DEG=69.8°`, `TILE_ROW_MS=50`, `TILE_LEFT_MS=51`, `TILE_SMALL_EARLY_MS=33`, `TILE_LAST_LATE_MS=70`, `TILE_TAPPED_WAIT_MS=80`, `TILE_OUT_LIFE_MS=180`, `TURN_GAP_MS=110-170`, `APP_IN_MS=300-520`, `ROW_OUT_MS=128`, `ROW_IN_MS=180`, `ROW_STAGGER_MS=33`, `SHADE_MS=260`, toast `300/199 ms`). Saved full spec in `docs/DESIGN_SPEC.md` §5.
  - Found CMF Phone 1 (`tetris`) custom ROM repos: official `NothingOSS/android_kernel_6.1_nothing_mt6878` + `CMF-Phone1` org (`android_device_mediatek_sepolicy_vndr`, `android_device_nothing_Tetris-kernel`, `android_hardware_mediatek`, `vendor_mica`, `frameworks_native` — pushed Dec 2025, `16-qpr2` / `lineage-23.x`).
  - Checked GitHub SSH auth (`~/.ssh/id_ed25519` exists, `Host key verification failed` — non-interactive; `gh` CLI is NOT installed).
  - Updated `.gitignore` (added `upstream/`), `docs/DESIGN_SPEC.md`, `docs/DECISIONS.md`, `docs/LICENSES.md`, and `plan.md`.
- **What worked:**
  - `git clone --depth 1 --filter=blob:none` + `--no-cone` sparse checkout bypassed GitHub REST API rate limit and pulled only 12 MB of `ztOS`.
  - All 8 WP 8.1 images and the `ffmpeg` contact sheet loaded and look crystal clear.
  - Exact Lumia 820 / WP 8.1 animation math extracted cleanly from `ztmetro.c`.
  - `ffmpeg`, `ffprobe`, `yt-dlp`, `brew`, `curl`, `jq` are all installed.
- **What failed / gotchas:**
  - GitHub unauthenticated REST API hit rate limit (`403 rate limit exceeded`) after the first 2 calls — use `git` clone or authenticated `gh` instead.
  - First `git sparse-checkout set` failed because cone mode rejects filenames (`README.md`, `ztmetro/ztmetro.c`) — fixed with `--no-cone`.
  - `ssh -T git@github.com` failed non-interactive host key verification; `gh` CLI not installed.
  - `ztOS` is **Arch Linux ARM + Wayland (`wlroots` + C/GLES2)**, NOT Android, and runs Android apps via Waydroid — **cannot** flash to CMF Phone 1 (`mt6878`).
  - `ztOS` license is `GPL-3.0-or-later` root / `GPL-2.0-or-later` in `ztmetro.c` — re-implement cleanly in Kotlin/GLES, don't blindly copy GPL code into an MIT/mixed codebase.
  - `CMF-Phone1` org repos inspected are from **Dec 2025** (`16-qpr2`) — check newer `tetris` trees (VoltageOS/Bliss/EvoX/eOS) before any ROM build.
- **What NOT to do:**
  - **Do NOT** commit `upstream/` (nested git repo) or `reference/` (private screenshots/video) to GitHub!
  - **Do NOT** try to port Arch Linux `ztOS` directly onto `mt6878` (no mainline Linux support). Use `ztOS` as our **animation/math/UX blueprint** and build on **Android**!
  - **Do NOT** unlock bootloader / flash / wipe / root without explicit step-by-step approval + off-device backup + verified stock Nothing OS 4.1 restore package.
  - **Do NOT** try to compile AOSP locally on this MacBook Air M5 (16 GB RAM, 67 GB free disk).
  - **Do NOT** use JDK 25 for Gradle 8.11.1 — use JBR 21.0.11.
- **Current state:**
  - Workspace: `/Users/ashishdulapalli/tiles-phone/` (updated docs committed locally; **not pushed to GitHub yet**).
  - `upstream/ztOS` (12 MB, gitignored) ready for animation & layout study.
  - Real phone untouched (`00120647Y003635`, bootloader LOCKED).
- **Exact next steps:**
  1. Confirm with human: (a) stock camera dropped or kept for ROM? (b) top 5–10 apps for recipes? (c) start building the **animation-first Tiles Android shell** locally (with `ztOS`-exact `FOV=34°` + `wp_log`/`TILE_OUT_DEG=88°` 3D motion renderer, ready to become a ROM system app later!) while deciding on a Linux cloud build box for full AOSP Layer B ROM compilation? (d) install `gh` (`brew install gh`) or share an empty private GitHub repo URL to push?
  2. Immediately scaffold the Gradle multi-module Android project (`JAVA_HOME=jbr-21.0.11`, `compileSdk=36`, Kotlin + Jetpack Compose + **custom OpenGL ES 2 / 4×4 matrix tile-motion engine**!).
  3. Build & verify **Phase 1 prototype**: exact `ztOS`-spec Start screen (3 medium cols / 6 small cells, Selawik font, WP 8.1 dark theme, press-tilt `Log(10)`, **tile-position-aware 3D launch/exit**, turnstile) on the emulator with `scripts/emulator-shot.sh`, then on the CMF Phone 1 at **120 Hz**!
  4. Download Selawik font TTFs (SIL OFL 1.1) and verify/record license notice.
  5. Update this Section 14 log after the next prompt!
### Session 3 — 2026-12-21 (Animation-first prototype built + emulator boosted + private GitHub pushed)
- **What was done:**
  - Recorded explicit human gate: *"we will unlock bootloader and flash when I can be sure that it works completely fine on an emulator on my Mac."* Kept phone bootloader **LOCKED** and untouched.
  - Checked cached Gradle artifacts (`gradle-8.11.1-bin`, AGP `8.7.3`, Kotlin `2.0.21`, Compose BOM `2025.02.00`, `core-ktx:1.15.0`, `activity-compose:1.10.0`, `lifecycle-runtime-ktx:2.8.7`, `material3:1.3.1`).
  - Downloaded **Microsoft Selawik 1.01** (`selawk.ttf`, `selawkb.ttf`, `selawkl.ttf`, `selawksb.ttf`, `selawksl.ttf`) from official GitHub release + saved `docs/SELAWIK_OFL_LICENSE.txt` (`SIL OFL 1.1`).
  - Built multi-module Android project:
    - `:design` (`WpTokens.kt`, `WpMotion.kt`, `WpPrimitives.kt`): fit-width 480-unit scaling (`2.25 px/unit`), 20 WP 8 accents, Selawik font families, `PageTitle` (lowercase), `SectionTitle` (UPPERCASE), sharp WP 8.1 `WpToggle`, `WpProgressDots`, `WpGridDebugOverlay` (24/12/25), **`WpTiltContainer` (`14°`, `Log(10)` release)**, **exact `ztOS` motion equations** (`wpG`, `wpLog`, `wpExp`, `launchBezier(0.2,0,0,1)`, `backEaseOut`, `computeTileExitDelayMs`).
    - `:launcher` (`TileModel.kt`, `TileGlyphs.kt`, `StartScreen.kt`): 6-small-cell (= 3 medium col) WP 8.1 Start screen, original geometric white glyphs & original 3-tile Start mark, staggered live-tile 3D flips, **signature `88°` left-edge tile-position-aware exit & return animation** (bottom-up, right-before-left, `80 ms` tapped-tile linger, black beat), alphabetical All Apps list, WP 8.1 bottom nav bar.
    - `:app` (`AndroidManifest.xml`, `MainActivity.kt`): edge-to-edge host (`compileSdk=36`, `minSdk=30`, `targetSdk=36`), WP 8.1 Settings pivot (`system`/`apps`) with 20-accent picker, `Motion slow-mo (0.25x)` switch, `MetroGridHelper overlay` switch, Action Center preview, Turnstile demo pages, real app launching.
  - Compiled `:app:assembleDebug` using **JBR 21.0.11** + cached Gradle `8.11.1` → **FIRST-TRY `BUILD SUCCESSFUL in 1m 27s`** (`app-debug.apk`, 22 MB).
  - First emulator run hit `"System UI isn't responding"` because `Medium_Phone_API_37.0` was configured with `hw.cpu.ncore=1` / `hw.ramSize=2048`. Boosted AVD config to **`hw.cpu.ncore=4`, `hw.ramSize=4096`**, rebooted, and kicked off re-capture (`task-143`, in progress).
  - Authenticated `gh` as **`maximumchar`** (SSH), created **private GitHub repo `https://github.com/maximumchar/tiles-phone`**, committed Android project, and pushed `main` to `origin`.
- **What worked:**
  - `Selawik_Release.zip` direct release download returned HTTP 200 (bypassed GitHub REST API rate limit).
  - First-try multi-module Gradle build succeeded with zero code errors!
  - `gh auth status` verified `maximumchar` with SSH protocol; private repo created cleanly.
- **What failed / gotchas:**
  - First emulator run froze SystemUI because `hw.cpu.ncore=1` and `hw.ramSize=2048` are too small for Android 17 Play Store AVD — bumped to `4` cores / `4096` MB.
  - `adb wait-for-device` prints `error: more than one device/emulator` when the real phone is plugged in too — always pass `-s <serial>` (`emulator-5554` or `00120647Y003635`).
  - AGP `8.7.3` prints a harmless warning about `compileSdk = 36` (tested up to 35); can suppress or upgrade AGP later when online/needed.
  - Catch before compile: `Color(0xFF99FFFFFF.toInt())` had 10 hex digits — fixed to `Color(0x99FFFFFF)`.
  - `microsoft/Selawik` repo source tree has no compiled `.ttf` files — grab them from GitHub Releases `1.01/Selawik_Release.zip`.
- **What NOT to do:**
  - **Do NOT** run `adb wait-for-device` without `-s <serial>` when both phone and emulator are connected.
  - **Do NOT** shrink `Medium_Phone.avd` back to 1 CPU core / 2 GB RAM.
  - **Do NOT** commit `upstream/`, `reference/`, `local.properties`, or `build/` to GitHub.
  - **Do NOT** unlock bootloader / flash / wipe until emulator passes completely AND human gives explicit approval.
- **Current state:**
  - Build: `app/build/outputs/apk/debug/app-debug.apk` (22 MB, builds clean with JBR 21 + Gradle 8.11.1).
  - GitHub: `https://github.com/maximumchar/tiles-phone` (private, `main` pushed).
  - Emulator: `emulator-5554` (`Medium_Phone_API_37.0`, boosted to 4 cores / 4 GB RAM) capturing verification screenshots (`task-143`).
  - Real phone: `00120647Y003635` untouched, bootloader LOCKED.
- **Emulator verification (`v3-start.png`, `v3-allapps.png`, `v2-allapps.png` = Settings pivot, `v3-action.png`):**
  - **Boosted 4-core/4 GB emulator succeeded:** `5.1s` cold launch, ZERO crashes, live-tile 3D flips caught mid-perspective (`messaging` & `calendar`), `SETTINGS / system apps` pivot + sharp `On/Off` switches + 5×4 20-accent grid + `All Apps` alphabetical list with accent square glyphs & letter headers all render cleanly!
  - **3 minor visual polish items spotted on screenshots (fix next):**
    1. Small `mail` tile count badge `1` slightly overlaps the envelope glyph top-right corner.
    2. Bottom-middle gap under `calculator` + `files` (row 9 cols 2–3 empty — add 2 more small tiles or rearrange).
    3. `All Apps` letter header glyph (`c`, `d`, `g`, `m`) sits slightly close to bottom border; top header strip (`action center ▾`) tap target sits slightly below `y=130` due to status-bar inset (`v3-action.png` tapped Start instead).
- **Exact next steps:**
  1. Fix the 3 minor visual polish items above + capture Action Center & `0.25x` slow-mo mid-exit `88°` launch-swing screenshots on the emulator.
  2. Install and test `app-debug.apk` on the real CMF Phone 1 (`-s 00120647Y003635`) ONLY after emulator polish looks crisp — verify 120 Hz animation feel and tune timings!
  3. Build Phase 1/2 next features: tile edit mode (shrink, unpin, resize S/M/W, drag-reorder), persistence (`DataStore`), photo background with parallax, letter jump grid in All Apps, and **Sideport (MIT)** fork into `:a11y-engine`.
  4. Update this Section 14 log after the next prompt!

### Session 4 — 2026-12-21 (Animation overhaul + visual polish + WP 8.1 Start emblem + mid-flight verification)
- **What was done:**
  - Diagnosed why Back/Home animations felt flat/janky:
    1. `navigateBackToStart()` snapped straight to Start with no outgoing Turnstile swing or black beat.
    2. `cameraDistance` used `boxSize.height` (200 px) and `/ (density * 14f)` instead of full `viewportHeightPx` / `(density * 72f)`, causing severe trapezoid fisheye warping on wide tiles.
    3. Return entrance used one uniform normalized progress instead of ztOS's per-tile millisecond reverse choreography with `Log(10)` deceleration and jitter.
  - Fixed `WpMotion.kt` (`cameraDistanceDp` exact `FOV=34°` formula, `BACK_GAP_MS=110f`, `TURN_GAP_MS=120f`, `APP_IN_MS=320f`, `APP_OUT_MS=230f`).
  - Rewrote `StartScreen.kt` with unified viewport perspective camera (`~20.8f`), per-tile staggered millisecond return (`69.8° -> 0°`, `TILE_IN_DEPTH=0.182`, `wpLog(10)` settle, organic jitter), fixed small `mail` tile badge overlap (glyph shifts bottom-left & shrinks when `count > 0`), filled bottom-middle row with `recorder` + `games` (zero empty holes), improved `All Apps` letter header padding.
  - Rewrote `MainActivity.kt` with **full bi-directional Turnstile exit (`80°` left-edge swing, `230 ms`) → pure-black beat (`110 ms`) → staggered Start tile return**, plus taller `scale.wp(34f)` Action Center header strip.
  - Replaced `OriginalStartGlyph` in `TileGlyphs.kt` with the classic **WP 8.1 perspective four-pane Start emblem** per explicit human permission for this **private-use-only** project (logged override in `docs/DECISIONS.md` and `docs/LICENSES.md`).
  - Rebuilt (`BUILD SUCCESSFUL in 29s`), reinstalled on `emulator-5554`, verified **mid-flight motion screenshots** with `0.25x` slow-mo (`v5-action-real.png`, `v5-settings-exit-mid.png`, `v5-start-return-mid.png`, `v5-start-exit-mid.png`, `v4-start.png`, `v5-allapps.png`).
  - Committed and pushed to private repo `https://github.com/maximumchar/tiles-phone`.
- **What worked:**
  - `v4-start.png` — WP 8.1 Start button looks crisp and authentic, `mail` badge overlap gone, bottom row symmetrical, live-tile flips look solid with zero fisheye warp.
  - `v5-settings-exit-mid.png` — Settings page swings away cleanly on its left edge when Back/Home is pressed.
  - `v5-start-return-mid.png` — Exact Lumia/ztOS staggered per-tile return swing (bottom rows land first, middle rows angled in 3D behind them, top-right `clock` swinging in).
  - `v5-start-exit-mid.png` — Exact bottom-up, right-before-left `88°` exit swing (`files`/`recorder`/`games` already departed, `weather` & `calculator` swinging edge-on toward viewer, `settings` waiting to linger alone!).
  - `v5-action-real.png` — Action Center opens cleanly at exact top header bounds `[0, 38][1080, 139]`.
- **What failed / gotchas:**
  - Real CMF Phone 1 (`00120647Y003635`) was disconnected during this turn (`adb: device not found`) — install there once reconnected so human can judge 120 Hz feel directly.
  - `screenrecord --time-limit 4` on the emulator produced only a 40 KB file (`v4-motion-sheet.png` skipped), so direct `0.25x` slow-mo timed `screencap` frames were used instead — worked super cleanly!
  - `uiautomator dump` caught the real `action center ▾` clickable bounds `[0, 38][1080, 139]` (earlier tap at `y=155` missed just below it).
- **What NOT to do:**
  - **Do NOT** pass an individual tile's height to `WpMotion.cameraDistanceDp()` — ALWAYS pass the full viewport height (`screenHeightPx` / `constraints.maxHeight`).
  - **Do NOT** ship the four-pane WP 8.1 Start emblem in any public release without replacing it first.
  - **Do NOT** skip the outgoing Turnstile + black beat on Back/Home.
  - **Do NOT** unlock bootloader / flash / wipe until emulator passes completely AND human gives explicit approval.
- **Current state:**
  - APK: `app/build/outputs/apk/debug/app-debug.apk` (builds clean in ~29s incremental with JBR 21 + Gradle 8.11.1).
  - Emulator: `emulator-5554` running latest v4 build (note: slow-mo `0.25x` was toggled ON for screenshot capture — toggle it off in Settings for normal speed!).
  - Real phone: disconnected during turn; untouched, bootloader LOCKED.
- **Exact next steps:**
  1. When human plugs CMF Phone 1 back in, run `adb -s 00120647Y003635 install -r app/build/outputs/apk/debug/app-debug.apk` and get feedback on real **120 Hz** motion feel & tuning!
  2. Next build milestone (Phase 2): **Start tile edit mode** (long-press shrink, unpin, resize Small/Medium/Wide, drag-to-reorder), **persistent tile layout + accent color (`SharedPreferences`/JSON)**, **photo wallpaper with parallax**, and **All Apps letter jump grid**.
  3. Next architecture milestone (Phase 3): **fork Sideport (MIT)** logic from `https://github.com/HarlenPostill/Sidekit` into `:ui-model`, `:interpreter`, `:recipes`, `:bridge`, `:a11y-engine` modules!
  4. Remember to test/turn off `Motion slow-mo (0.25x)` when testing real-time feel.
  5. Update this Section 14 log after the next prompt!
### Session 5 — 2026-12-21 (Explicit pivot to FULL AOSP ROM FORK)
- **What was done:**
  - Human clarified clearly: wants a **full modified AOSP ROM** (like ColorOS / OneUI / HyperOS editing core Android source), **NOT** just a launcher on top of stock Android.
  - Confirmed technical/legal facts: AOSP (Apache 2.0) explicitly permits full modification of SystemUI, WindowManager/Shell transitions, Lock Screen, Status Bar, Action Center, Nav Bar, Settings, fonts, and widgets. (Only commercial GMS/Play Services certification has Google restrictions.)
  - Documented the exact **AOSP Patch Map** for future Linux build work:
    - `frameworks/base/data/fonts/` → **Selawik** system-wide replacing Roboto.
    - `frameworks/base/core/res/res/` → zero-radius flat widgets, kill Material ripples & dynamic color, add WP 8.1 Press Tilt (`14°`, `Log(10)`) & 20-accent palette.
    - `frameworks/base/packages/SystemUI/` → WP 8.1 Lock Screen, Status Bar, Action Center (tilting quick-action quads + notifications), Nav Bar (Back, WP 8.1 Start, Search), Volume Overlay, Power-down Curtain.
    - `frameworks/base/libs/WindowManager/Shell/` & `services/core/java/com/android/server/wm/` → **global framework-level Turnstile & tile-position-aware launch/exit transitions** for EVERY Android app (using the exact `ztOS` constants in `docs/DESIGN_SPEC.md` §5!).
    - `packages/apps/Settings/` → WP 8.1 `SETTINGS / system | apps` pivot UI.
    - `packages/apps/TilesLauncher/` → our existing `:design`/`:launcher` work preinstalled as `priv-app` default HOME.
    - `packages/apps/TilesIME/` → WP 8.1 flat dark keyboard.
  - Updated `plan.md` header and `docs/DECISIONS.md` to make **Full AOSP ROM Fork** the primary project track (keeping the existing Gradle prototype as the design/motion reference + system-app seed).
- **What worked:**
  - All `ztOS` Lumia-measured motion constants (`FOV=34°`, `wpLog(10)`, `TILE_OUT_DEG=88°`, `TURN_OUT_DEG=80°`, `BACK_GAP_MS=110`, stagger timings) and bundled **Selawik** fonts are already verified and ready to port straight into AOSP Java/Kotlin (`WindowManager/Shell`, `SystemUI`, `TilesLauncher`).
- **What failed / hardware blockers:**
  - Cannot clone/compile AOSP on this MacBook Air M5 (**macOS ARM64, 16 GB RAM, 67 GB free disk** — Google dropped macOS AOSP host support; full AOSP needs Linux x86_64, 32–64 GB RAM, 350–450+ GB SSD).
  - Note: Do NOT waste time trying to compile AOSP locally on this Mac!
- **What NOT to do:**
  - **Do NOT** pitch a launcher-only app as the final goal — the human explicitly wants a **full custom AOSP ROM**.
  - **Do NOT** attempt `repo init` / AOSP checkout on this Mac's 67 GB free disk.
  - **Do NOT** unlock bootloader / flash / wipe CMF Phone 1 (`00120647Y003635`) until the **modified AOSP build** passes cleanly on **Cuttlefish / emulator** AND human explicitly approves!
- **Current state:**
  - Primary goal: **Full AOSP ROM Fork** (`TilesOS` / `Tiles` working name).
  - Existing private repo: `https://github.com/maximumchar/tiles-phone` (contains verified motion spec, Selawik fonts, and WP 8.1 launcher/settings prototype).
  - Phone: `00120647Y003635` (bootloader LOCKED, untouched).
  - Waiting on: **Human decision on Linux build machine** (rent cloud VM vs spare Linux PC) AND whether to start drafting the **AOSP patch architecture + `git` overlay repo structure + Cuttlefish scripts** right now while choosing a build box.
- **Exact next steps:**
  1. Human chooses Linux build box (e.g. cloud VM with 32–64 GB RAM + 400 GB SSD, Linux x86_64, Ubuntu 22.04/24.04) — or confirms if they have a spare Linux PC.
  2. Pick exact AOSP base branch matching CMF Phone 1 (`tetris`) trees (`android-16` / `lineage-23.x` with `NothingOSS/android_kernel_6.1_nothing_mt6878` + active `tetris` device/vendor trees, vs `android-17` / VoltageOS).
  3. Initialize a clean **AOSP patch-series repo** (e.g. `patches/` covering `frameworks/base`, `packages/apps/Settings`, `build/make`, plus `vendor/tiles/` for Selawik fonts, boot animation, accents, `TilesLauncher`).
  4. First Linux milestone: compile stock unmodified **Cuttlefish (`aosp_cf_x86_64_only_phone-userdebug`)**, boot it, verify `adb` + browser viewer (`https://localhost:8443`), then apply **Patch 1 (Selawik system-wide)** → **Patch 2 (Flat widgets + WP 8.1 Nav Bar + Status Bar)** → **Patch 3 (Global WindowManager/Shell Turnstile transitions!)** → **Patch 4 (Action Center + Lock Screen + Settings)**.
  5. Only after the full modified AOSP runs smoothly on Cuttlefish/emulator: port onto `tetris` device trees, verify Jio VoLTE/VoWiFi + backup + stock restore, get explicit human approval, unlock & flash!
  6. Update this Section 14 log after the next prompt!

### Session 6 — 2026-12-21 (Turnkey AOSP build & Cuttlefish toolkit created)
- **What was done:**
  - Human confirmed they will **rent a Linux machine** and told agent to pick the easiest base branch & proceed.
  - Chose **Android 16** as target AOSP base (matches CMF Phone 1 stock Nothing OS 4.1 generation, kernel 6.1, and existing `CMF-Phone1` `16-qpr2` / `lineage-23.x` community trees — fewer HAL mismatches than Android 17).
  - Created full turnkey AOSP workspace under `aosp/`:
    - `aosp/RENT_VM_GUIDE.md` — min/recommended VM specs (Ubuntu 24.04 x86_64, 32–64 GB RAM, 400–600 GB NVMe, `/dev/kvm` for Cuttlefish), provider options, SSH browser tunnel instructions.
    - `aosp/PATCH_ROADMAP.md` — ordered patch queue `0000` (Cuttlefish baseline) → `0001` (Selawik system-wide) → `0002` (flat zero-radius widgets + 20 WP 8 accents) → `0003` (WP 8.1 Status Bar + Nav Bar) → `0004` (global `WindowManager/Shell` Turnstile & tile-launch transitions for ALL apps!) → `0005` (Lock Screen + Action Center + Volume + Power Curtain) → `0006` (`TilesLauncher` `priv-app` default HOME) → `0007` (`Settings` pivot overhaul) → `0008` (`TilesIME` + `tetris` port).
    - `aosp/scripts/01-setup-linux.sh` — Ubuntu packages, `repo`, `ccache` (100 GB), `/dev/kvm` check.
    - `aosp/scripts/02-sync-and-build-cuttlefish.sh` — `repo init --partial-clone` + `repo sync` + Cuttlefish build (configurable `AOSP_BRANCH`, checks active `android-16` tags via `git ls-remote`).
    - `aosp/scripts/03-apply-patches.sh` — idempotent `git am --3way` patch applier + `vendor/tiles` rsync.
    - `aosp/scripts/04-run-cuttlefish.sh` — launches Cuttlefish matching CMF Phone 1 (`1080×2400`, `420 dpi`, `120 Hz`, `4096 MB`, `4` CPUs).
    - `aosp/vendor/tiles/` — bundled Selawik TTFs (`selawk*.ttf`) + `SIL OFL 1.1` license + `tiles.mk`.
  - Validated all 4 bash scripts with `bash -n`, committed & pushed to private `https://github.com/maximumchar/tiles-phone`.
- **What worked:**
  - All 4 Linux scripts passed `bash -n` cleanly.
  - Selawik TTFs copied into `aosp/vendor/tiles/fonts/` ready for Patch `0001`.
- **What failed / gotchas:**
  - Do NOT hardcode a guessed `android-16.0.0_rXX` tag before checking `git ls-remote` on the Linux box (`02-sync-and-build-cuttlefish.sh` defaults to `android-latest-release` and prints the exact `git ls-remote` command to pin Android 16).
  - Verify `TARGET` lunch name (`aosp_cf_x86_64_only_phone-trunk_staging-userdebug` vs release target) right after `source build/envsetup.sh` on the synced branch.
  - Double-check `/dev/kvm` exists on any cloud VM before paying for a full sync if planning to run Cuttlefish directly on it.
- **What NOT to do:**
  - **Do NOT** run `01-setup-linux.sh` or `02-sync-and-build-cuttlefish.sh` on this Mac.
  - **Do NOT** unlock/flash CMF Phone 1 (`00120647Y003635`) until modified AOSP passes on Cuttlefish AND human explicitly approves.
- **Current state:**
  - Repo: `https://github.com/maximumchar/tiles-phone` (private, `main` pushed) — completely ready for `git clone` on the rented Linux box!
  - Local Android prototype (`:design`, `:launcher`, `:app`) remains intact and verified on Mac `emulator-5554`.
  - Waiting on: human renting Linux box & sharing connection/output to begin Patch `0000` (Cuttlefish baseline) → Patch `0001`–`0008`.
- **Exact next steps:**
  1. Rent Ubuntu 24.04 x86_64 machine per `aosp/RENT_VM_GUIDE.md` and SSH in with `-L 8443:localhost:8443`.
  2. Clone `git@github.com:maximumchar/tiles-phone.git ~/tiles-phone` and run `01-setup-linux.sh`.
  3. Check exact `android-16` tag via `git ls-remote`, confirm `lunch` target, run `02-sync-and-build-cuttlefish.sh`, verify unmodified Cuttlefish at `https://localhost:8443`.
  4. Build Patch `0001` (Selawik system-wide) → `0002` (flat widgets + 20 accents) → `0003` (Status + Nav Bar) → `0004` (Global `WindowManager/Shell` Turnstile!) → `0005`–`0008`, committing each `.patch` back into `aosp/patches/` and pushing to GitHub!
  5. Update this Section 14 log after the next prompt!

### Session 7 — 2026-12-21 (Budget reality check — $0 alternatives to renting a Linux box)
- **What was done:**
  - Human honestly shared they cannot afford to rent a paid Linux VM right now and asked for another way.
  - Laid out the 3 genuine **$0 engineering paths** that still deliver a real system-wide WP 8.1 Android experience:
    1. **Free-tier cloud credits (true AOSP compile):** Use free trial credits (e.g., GCP / Azure — verify current trial terms at signup) to spin up a temporary 32-core / 64 GB RAM / 500 GB SSD Ubuntu VM, run our already-ready `aosp/scripts/`, build modified Android 16 + Cuttlefish, save patches/images, and delete the VM before credits run out.
    2. **Prebuilt image / RRO + SystemUI/WindowManager hooks ($0, 100% local on this Mac!):** Zero 400 GB compile! Build real Android **RRO (Runtime Resource Overlay)** APKs (flat widgets, zero corner radius, 20 WP 8 accents, kill dynamic color), swap **`Selawik` system font**, replace **SystemUI / Lock Screen / Action Center / Nav Bar / Volume / Power Curtain**, AND hook **WindowManager transitions** globally via a custom **LSPosed/Xposed module** (or patched prebuilt `system.img` / GSI). Note: earlier "no root" rule came from banking apps, which human explicitly deprioritized in Session 2. Everything gets tested inside a **Mac emulator FIRST** before ever unlocking/rooting/flashing the real phone!
    3. **Continue perfecting `Tiles` apps (`TilesLauncher`, tile edit mode, photo parallax, Sideport MIT re-rendering, `TilesIME`)** right here on `emulator-5554` — zero wasted code because both Path 1 and Path 2 use those exact apps as the core OS UI.
  - Also briefly noted why GitHub Actions free runners (4 vCPU / 16 GB RAM / ~14 GB disk) cannot compile full AOSP (great for building our APKs, RROs, and LSPosed modules though!).
  - Updated `plan.md` header and pushed to `maximumchar/tiles-phone`.
- **What worked:**
  - Existing `aosp/` toolkit remains cleanly preserved in GitHub if the human ever grabs free cloud credits or a Linux PC later.
  - Local Mac `emulator-5554` (`4` cores / `4 GB` RAM) builds & runs our APK in ~29s incremental — completely $0!
- **What failed / constraints:**
  - No budget for paid cloud Linux VM right now.
  - MacBook Air M5 (16 GB RAM, 67 GB free) cannot hold/compile full 400 GB AOSP locally.
- **What NOT to do:**
  - **Do NOT** tell the human to pay for a server they can't afford.
  - **Do NOT** try to compile full AOSP on GitHub Actions free runners (~14 GB free disk).
  - **Do NOT** unlock, root, or flash the real CMF Phone 1 (`00120647Y003635`) until everything passes cleanly on the emulator AND human explicitly approves.
- **Current state:**
  - Repo: `https://github.com/maximumchar/tiles-phone` (private, `main` pushed).
  - Phone: `00120647Y003635` (bootloader LOCKED, untouched).
  - Waiting on: human picking **$0 Path 1 (free-trial cloud VM for full AOSP)**, **Path 2 ($0 Mac-local RRO overlays + LSPosed/SystemUI/WM hooks)**, or **Path 3 (keep building `TilesLauncher` + Sideport + edit mode first)**.
- **Exact next steps:**
  1. Based on human's pick:
     - If **Path 2 (recommended $0 system-wide path!):** scaffold `:system-hooks` (LSPosed/Xposed module for global `WindowManager` Turnstile + SystemUI WP 8.1 Status Bar / Nav Bar / Action Center / Lock Screen / Volume) + `:overlays` (RRO APKs for flat zero-radius widgets + 20 WP 8 accents + Selawik font module), test on a **rooted `google_apis` emulator image**!
     - If **Path 1:** guide creating a free-trial Ubuntu VM, then run `aosp/scripts/01` → `04`.
     - If **Path 3:** build Start tile edit mode (long-press, resize S/M/W, unpin, drag-reorder), persistence, photo parallax, All Apps letter jump grid, and fork Sideport (MIT).
  2. Update this Section 14 log after the next prompt!

### Session 8 — 2026-12-21 (Path 2 chosen — RRO Overlay + LSPosed System Hooks + Selawik Magisk module built)
- **What was done:**
  - Human picked **Path 2 (`$0` Mac-local system-wide WP 8.1)**.
  - Verified real Android 16 (SDK 36) framework resource names directly inside `~/Library/Android/sdk/platforms/android-36/data/res/values/{config,dimens,colors}.xml` (`config_dialogCornerRadius`, `config_buttonCornerRadius`, `dialog_corner_radius`, `config_shortAnimTime`, `config_mediumAnimTime`, `config_longAnimTime`, `system_accent1_100..600`, `system_neutral1_800..1000`).
  - Checked `emulator-5554` rootability: `ro.build.type=user`, `ro.debuggable=0` (`google_apis_playstore` image cannot `adb root` / remount natively — documented rootable `google_apis` AVD setup).
  - Verified `https://api.xposed.info/` returns HTTP 200 for `de.robv.android.xposed:api:82`.
  - Built and compiled **3 real system-wide WP 8.1 artifacts** (added `:overlay-framework` and `:system-hooks` to `settings.gradle.kts`):
    1. **`:overlay-framework`** (`overlay-framework/build/outputs/apk/debug/overlay-framework-debug.apk`, `8.8 KB`) — RRO targeting `android`: `0dp` corners, `180/250/380 ms` timings, Cobalt `#0050EF` accent ramp, AMOLED black neutrals.
    2. **`:system-hooks`** (`system-hooks/build/outputs/apk/debug/system-hooks-debug.apk`, `2.3 MB`) — LSPosed/Xposed module (`xposed_init`, `xposedscope` = `android` + `com.android.systemui`, safe try/catch guards): zero-radius `GradientDrawable` hook in SystemUI, WP 8.1 perspective four-pane Start button emblem (`Wp81StartDrawable`) + AMOLED black NavBar hook, global `Activity.onResume` 3D left-edge Turnstile `Camera` animation with `wpLog(10)` easing across user apps, plus `HooksStatusActivity`.
    3. **`system-mod/magisk-selawik-font/`** + zipped `system-mod/tiles-selawik-font-v1.zip` (`123 KB`, gitignored binary) — Magisk/KernelSU module replacing Roboto Regular/Bold/Thin/Light/Medium with **Selawik (SIL OFL 1.1)**.
  - Created `system-mod/EMULATOR_ROOT_GUIDE.md` with exact commands for `cmdline-tools` + rootable `system-images;android-36;google_apis;arm64-v8a` AVD.
- **What worked:**
  - First-try Gradle build of `:overlay-framework:assembleDebug` + `:system-hooks:assembleDebug` succeeded in **17s**!
  - `api.xposed.info` Maven repo resolved `de.robv.android.xposed:api:82` cleanly.
  - `tiles-selawik-font-v1.zip` packaged cleanly (`123 KB`).
- **What failed / gotchas:**
  - Existing `Medium_Phone_API_37.0` AVD is a `user` (`ro.debuggable=0`) Play Store image, so it cannot enable privileged RROs / `adb root` / Magisk directly without installing a `google_apis` (`userdebug`) image or patching ramdisk via `rootAVD`.
  - Do NOT forget to keep `Hooks` try/catch-guarded — an unhandled exception in `com.android.systemui` causes bootloops/SystemUI crash loops.
  - `system-hooks` uses `Activity.onResume` Turnstile animation as v1; true seamless open/exit with black beat & tile bounds requires hooking `WindowManager`/`Transition` or coordinating with `TilesLauncher` (next hook milestone!).
- **What NOT to do:**
  - **Do NOT** enable/flash `:system-hooks` or `tiles-selawik-font-v1.zip` on the real CMF Phone 1 until tested end-to-end on a rooted Android 16 emulator AND human explicitly approves!
  - **Do NOT** commit `system-mod/*.zip` (binary build artifact, gitignored).
- **Current state:**
  - All 4 Gradle modules build cleanly (`:design`, `:launcher`, `:app`, `:overlay-framework`, `:system-hooks`).
  - Magisk font module source committed; zip built locally (`123 KB`).
  - Repo: `https://github.com/maximumchar/tiles-phone` (private, `main` pushed).
  - Real phone: `00120647Y003635` untouched, bootloader LOCKED.
- **Exact next steps:**
  1. Ask human permission to install `android-commandlinetools` (`brew install --cask android-commandlinetools`) + `system-images;android-36;google_apis;arm64-v8a` (`~2 GB` download, plenty of room on 67 GB free disk) to create rootable `Tiles_API_36_Root` AVD!
  2. Boot `Tiles_API_36_Root` with `-writable-system`, run `adb root && adb remount`, install & enable **`com.tiles.overlay.framework`**, push **Selawik system fonts**, take before/after screenshots of Android Settings, dialogs, and buttons to confirm system-wide WP 8.1 look!
  3. Root the emulator with Magisk + Zygisk + LSPosed (via `rootAVD`), install **`com.tiles.hooks`**, verify NavBar Start emblem + zero-radius SystemUI QS tiles + global Turnstile swings across real apps, and iterate against `reference/set-a-wp81/`!
  4. In parallel, keep building `TilesLauncher` (tile edit mode, resize/reorder/persistence, photo parallax) + **Sideport (MIT)** fork.
  5. *(End of Session 8)*

### Session 9 — 2026-12-21 (Path 2 LIVE on rooted Android 16 emulator!)
- **What was done:**
  - Installed `android-commandlinetools` via Homebrew cask (`sdkmanager`, `avdmanager`).
  - Downloaded **`system-images;android-36;google_apis;arm64-v8a`** into `~/Library/Android/sdk/` (disk free: `67Gi` → `62Gi`).
  - Stopped old Play Store AVD (`Medium_Phone_API_37.0`) and created **`Tiles_API_36_Root`** (`1080×2400 @ 420 dpi`, `4` CPU cores, `4096` MB RAM, `google_apis` `userdebug`).
  - Booted with `-writable-system`, confirmed `uid=0(root)` / `ro.build.type=userdebug` / `ro.debuggable=1` / Android `16`.
  - Captured stock baseline (`r16-before-settings.png`).
  - Ran `adb disable-verity` → reboot → `adb remount` → `/system`, `/vendor`, `/product`, `/system_ext` all mounted **RW via overlayfs**!
  - Replaced `/system/fonts/Roboto-Regular.ttf` & `RobotoStatic-Regular.ttf` with **Selawik (`selawk.ttf`)** (backed up original to `/data/local/tmp/Roboto-Regular.orig.ttf`).
  - Pushed `overlay-framework-debug.apk` to **`/product/overlay/TilesWP81/TilesWP81.apk`**, rebooted, and enabled `com.tiles.overlay.framework` (`STATE_ENABLED`, **15/15 IDMAP entries mapped** to `framework-res.apk`!).
  - Verified **`cmd overlay fabricate`** also works live as root for color overlays (`TilesWP81Accent`, `TilesWP81Accent100`, `TilesWP81Neutral900`, `TilesWP81Neutral800`).
  - Installed `Tiles` (`app-debug.apk`) — cold launch dropped to **`1.346s`**!
  - Captured & visually verified `r16-after-settings.png`, `r16-after-qs.png`, `r16-rro-settings.png`, `r16-rro-qs.png`, and `r16-after-tiles.png`.
- **What worked:**
  - **System-wide Selawik font rendered LIVE everywhere** in stock Android 16 Settings, Quick Settings, clock, and notifications!
  - **Real `/product/overlay/TilesWP81/TilesWP81.apk` enabled with 15/15 IDMAP mappings** (`0dp` corners, `180/250/380 ms` timings, Cobalt `#0050EF`, AMOLED black neutrals).
  - `Tiles_API_36_Root` is WAY faster than API 37 Play Store (`1.35s` cold launch, snappy reboots!).
- **What failed / gotchas:**
  - Homebrew `avdmanager` didn't see `~/Library/Android/sdk` (`Valid system image paths are: null`) — fixed cleanly by writing `~/.android/avd/Tiles_API_36_Root.ini` and `config.ini` directly matching the standard AVD format.
  - `adb install` of a non-platform-signed RRO fails (`INSTALL_FAILED_INTERNAL_ERROR`) — fixed cleanly by pushing it to **`/product/overlay/TilesWP81/TilesWP81.apk`** via `adb remount`!
  - On `google_apis` Android 16, `Roboto-Regular.ttf` + `RobotoStatic-Regular.ttf` govern system font rendering (plus `RobotoFlex-Regular.ttf` exists — keep an eye on variable-weight headings).
  - `cmd overlay fabricate` rejects dimen type `0x05` (`dataType out of range [16, 31]`); use real `/product/overlay/` APK for dimens/integers!
  - Quick Settings tiles in `r16-rro-qs.png` are **still pill-rounded** because Android 16 `SystemUI` defines its own internal tile radii — that is exactly why **`:system-hooks` (LSPosed)** is the next step!
  - `r16-rro-settings.png` stayed light theme after reboot (`cmd uimode night yes` needs `settings put secure ui_night_mode 2` / Display settings check).
- **What NOT to do:**
  - **Do NOT** try `adb install` for framework RRO APKs without platform signing — push to `/product/overlay/` (or package as a Magisk module on real devices).
  - **Do NOT** touch the real CMF Phone 1 (`00120647Y003635`) until the full rooted emulator stack (`RRO + Selawik + LSPosed + TilesLauncher`) passes end-to-end AND human approves.
- **Current state:**
  - Running emulator: `emulator-5554` (`Tiles_API_36_Root`, writable overlayfs, **Selawik font LIVE**, **`com.tiles.overlay.framework` `STATE_ENABLED`**, `com.tiles.app` installed).
  - Disk free: **`62Gi`**.
  - Repo: `https://github.com/maximumchar/tiles-phone` (private, `main` pushed).
  - Real phone: `00120647Y003635` untouched, bootloader LOCKED.
- **Exact next steps:**
  1. Add a **SystemUI RRO overlay** (`:overlay-systemui` targeting `com.android.systemui`) overriding verified QS tile & brightness bar corner radii + pure AMOLED black shade background (no root hook lag!).
  2. Install **Magisk + Zygisk + LSPosed** on `Tiles_API_36_Root` (via `rootAVD`), enable **`:system-hooks`**, switch emulator to **3-button navigation**, and verify:
     - Sharp `0dp` Quick Settings tiles & notifications
     - WP 8.1 perspective four-pane Start emblem in the real Android 16 NavBar
     - Global 3D Turnstile swing opening stock Settings / Chrome / Contacts!
  3. Set `Tiles` (`com.tiles.app`) as default Home app on `Tiles_API_36_Root` and start building **Start tile edit mode + persistence + photo parallax + Sideport (MIT) fork**.
  4. Force persistent Dark Mode (`settings put secure ui_night_mode 2`) & replace `RobotoFlex-Regular.ttf` / bold weights cleanly if needed.
  5. *(End of Session 9)*

### Session 10 — 2026-12-22 (`:overlay-systemui` live — sharp `0dp` QS tiles, brightness bar & volume fill + Default HOME!)
- **What was done:**
  - Pulled real **`SystemUIGoogle.apk`** (`42 MB`) from `Tiles_API_36_Root` and dumped its resource table via `aapt2` (zero invented names!).
  - Confirmed exact Android 16 `NavigationBarView` class name inside DEX: **`com.android.systemui.navigationbar.views.NavigationBarView`** (already matches `:system-hooks`!).
  - Created & compiled **`:overlay-systemui`** (`overlay-systemui/src/main/res/values/wp81_systemui.xml`, `12.7 KB` APK) targeting `com.android.systemui` (`qs_corner_radius`, `qs_footer_action_corner_radius`, `notification_corner_radius*`, `rounded_slider_*`, `volume_dialog_*`, `qs_tile_ripple_color`, `shade_panel_fallback`, `global_actions_*`, `m3_sys_color_dark_primary*`, `material_dynamic_*`).
  - Expanded **`:overlay-framework`** with verified Android 16 `system_background_dark`, `system_surface_*_dark`, `system_primary_*`, `system_on_primary_*` tokens (`#000000` AMOLED + `#0050EF` Cobalt + `#FFFFFF` text).
  - Pushed both APKs to `/product/overlay/TilesWP81/` and `/product/overlay/TilesSystemUI/`, enabled persistent Dark Mode (`settings put secure ui_night_mode 2`), switched to 3-button nav (`navigation_mode = 0`), and set **`com.tiles.app/.MainActivity` as real system DEFAULT `HOME`**.
  - Updated `app/src/main/java/com/tiles/app/MainActivity.kt` to hide our duplicate in-app `WpNavigationBar` when Android 3-button nav (`navigation_mode == 0`) is active. Rebuilt (`14s`), reinstalled, and verified visually!
- **What worked:**
  - **`r16-flat-qs.png` / `r16-cobalt-qs.png` — MASSIVE VISUAL WIN:** Android 16 Quick Settings tiles (`Internet`, `Bluetooth`, `Flashlight`, `Modes`, `Alarm`, `Airplane mode`, `Device controls`, `Wallet`), brightness bar, and expanded notifications (`Set a screen lock`) ALL turned into **razor-sharp `0dp` WP 8.1 rectangles on pure AMOLED `#000000` in Selawik**!
  - **`r16-flat-volume.png`:** Volume slider progress bar turned sharp `0dp`!
  - Both `[x] com.tiles.overlay.framework` and `[x] com.tiles.overlay.systemui` show `STATE_ENABLED` with full IDMAPs.
  - `com.tiles.app/.MainActivity` confirmed as system DEFAULT `HOME`, and duplicate bottom nav bar cleanly eliminated!
- **What failed / gotchas:**
  - `adb shell settings put secure theme_customization_overlay_packages '{"..."}'` printed `Bad arguments` because `adb shell` strips inner quotes — escape JSON or write via a small shell script / double-quoted escaped string next turn!
  - Active QS tiles (`Internet`, `Bluetooth`) stayed pastel blue because Android 16's runtime Monet palette (`theme_customization_overlay_packages` + WallpaperColors) overrides static `system_accent1_*` colors — needs the escaped Monet `preset` JSON or `:system-hooks` LSPosed hook.
  - Outer volume dialog shell & collapsed silent notification card still have rounded corners from Android 16's Compose/Material shapes — LSPosed `:system-hooks` (`GradientDrawable` + view hook) handles those next!
  - Power menu long-press (`input keyevent --longpress 26`) didn't trigger GlobalActions on the emulator (likely assistant/keyguard mapping).
- **What NOT to do:**
  - **Do NOT** pass raw unescaped JSON quotes directly to `adb shell settings put ...` — escape them or send via `adb shell "settings put ... '{\"k\":\"v\"}'"`.
  - **Do NOT** render two nav bars when `navigation_mode == 0` (already guarded in `MainActivity.kt`).
  - **Do NOT** touch the real CMF Phone 1 (`00120647Y003635`) until the full rooted emulator stack passes AND human explicitly approves.
- **Current state:**
  - Emulator `Tiles_API_36_Root` (`emulator-5554`): `userdebug` root, **Selawik font LIVE**, **both RROs `STATE_ENABLED`**, **Dark Mode persistent**, **3-button nav active**, **`Tiles` is DEFAULT `HOME`**.
  - Repo: `https://github.com/maximumchar/tiles-phone` (private, `main` pushed).
  - Real phone: `00120647Y003635` untouched, bootloader LOCKED.
- **Exact next steps:**
  1. Fix escaped `theme_customization_overlay_packages` command (Cobalt `#0050EF`, `VIBRANT` preset) & verify QS tiles flip from pastel blue to **electric Cobalt `#0050EF`**.
  2. Install **Magisk + Zygisk + LSPosed** on `Tiles_API_36_Root` (via `rootAVD`), install & enable **`:system-hooks`**, verify:
     - **WP 8.1 perspective four-pane Start emblem** inside the REAL Android 16 3-button NavBar!
     - Remaining pill shapes flattened (volume dialog, silent notif card, Settings cards)!
     - Global 3D Turnstile swing across stock apps!
  3. Build **Start tile edit mode** (long-press, resize S/M/W, unpin, drag-reorder), persistence, and photo parallax inside `:launcher`.
  4. *(End of Session 10)*

### Session 11 — 2026-12-22 (WP 8.1 native NavBar icons + functions + Cobalt Monet preset!)
- **What was done:**
  - Recorded explicit human requirement: **replace native Android navigation bar icons AND their functions with WP 8.1 equivalents** (`docs/DESIGN_SPEC.md` §5.7 + `plan.md`).
  - Verified exact button IDs directly inside Android 16 `SystemUIGoogle.apk`: **`id/back` (`0x7f0a0111`)**, **`id/home` (`0x7f0a03eb`)**, **`id/recent_apps` (`0x7f0a06e8`)**.
  - Properly applied escaped **`theme_customization_overlay_packages`** Cobalt (`#0050EF`, `VIBRANT`, `preset`) JSON on `Tiles_API_36_Root` and verified in **`r16-monet-qs.png`** (QS accents `AndroidWifi` / `On` / arrows flipped straight to `#0050EF` Cobalt!).
  - Created **`Wp81BackDrawable.kt`** (`←` thin arrow) & **`Wp81SearchDrawable.kt`** (`🔍` thin magnifying glass) in `:system-hooks`.
  - Upgraded **`TilesXposedEntry.kt`** `hookSystemUiWp81NavBar`:
    - Hooks both `onFinishInflate` and `updateNavButtonIcons` on `com.android.systemui.navigationbar.views.NavigationBarView`.
    - Left (`id/back`): `Wp81BackDrawable`, tap = Back, **long-press = Recents** (`IStatusBarService.toggleRecentApps`).
    - Center (`id/home`): `Wp81StartDrawable`, tap = Home / Start.
    - Right (`id/recent_apps`): `Wp81SearchDrawable`, **tap = Search** (`ACTION_SEARCH` targeting `com.tiles.app`, web search fallback), long-press = Recents backup.
    - Paints `NavigationBarView` pure **AMOLED `#000000`**, strips button ripple backgrounds.
  - Added `ACTION_SEARCH` intent-filter + `open_search` routing in `app/AndroidManifest.xml` and `MainActivity.kt` so native WP 8.1 Search opens `AllApps` directly.
  - Verified reachability of `newbit1/rootAVD`, `topjohnwu/Magisk`, and `JingMatrix/LSPosed` on GitHub (`HTTP 200/301/302`).
  - Rebuilt `:system-hooks:assembleDebug` + `:app:assembleDebug`, installed both on `Tiles_API_36_Root`, pushed to `maximumchar/tiles-phone`.
- **What worked:**
  - Escaped Monet JSON succeeded cleanly — `r16-monet-qs.png` confirms real Cobalt `#0050EF` active accents!
  - All 3 native NavBar button IDs verified directly from `SystemUIGoogle.apk`.
  - `rootAVD`, `Magisk`, and `JingMatrix/LSPosed` all reachable for the emulator root step next!
- **What failed / gotchas:**
  - `:system-hooks` APK is compiled & installed on `Tiles_API_36_Root`, **NOT yet active** until Magisk + Zygisk + LSPosed are installed into the emulator ramdisk via `rootAVD`.
  - Note `JingMatrix/LSPosed` returned HTTP `301` redirect — check redirect target URL when downloading release zip.
  - `r16-monet-qs.png` shows the active QS tile *background* is still light lavender tint (Material 3 `colorPrimaryContainer` tonal palette) — once LSPosed is active, we can hook the active QS tile background directly to solid **`#0050EF` Cobalt with white text**!
- **What NOT to do:**
  - **Do NOT** forget to pass `open_search` / `ACTION_SEARCH` when replacing `recent_apps` — keep long-press Back as the primary Recents gesture and long-press Search as backup.
  - **Do NOT** touch the real CMF Phone 1 (`00120647Y003635`) until the full rooted emulator stack passes end-to-end AND human approves.
- **Current state:**
  - Build: `:system-hooks`, `:app`, `:overlay-framework`, `:overlay-systemui`, `:launcher`, `:design` all build cleanly.
  - Emulator `Tiles_API_36_Root` (`emulator-5554`): Selawik + both RROs + Cobalt Monet + Dark Mode + 3-button nav + `Tiles` default HOME + `:system-hooks` APK installed (awaiting LSPosed activation).
  - Real phone: `00120647Y003635` untouched, bootloader LOCKED.
- **Exact next steps:**
  1. Shallow-clone `newbit1/rootAVD` into gitignored `upstream/rootAVD/`, patch `Tiles_API_36_Root` `ramdisk.img` with **Magisk**, install **Zygisk + LSPosed** (`JingMatrix/LSPosed`), reboot emulator.
  2. Enable **`:system-hooks`** in LSPosed (`android` + `com.android.systemui` + target user apps), reboot/restart SystemUI, and visually verify:
     - Native **WP 8.1 `←` | `⊞` | `🔍` NavBar icons** + **long-press Back → Recents** + **tap Search → Tiles All Apps**!
     - Active QS tiles painted solid **Cobalt `#0050EF` + white text**!
     - Outer volume dialog & collapsed silent notif card flattened to `0dp`!
     - Global 3D Turnstile swing opening stock Android apps!
  3. Build **Start tile edit mode** (long-press, resize S/M/W, unpin, drag-reorder), persistence, and photo parallax inside `:launcher`.
  4. *(End of Session 11)*

### Session 12 — 2026-12-22 (Magisk v31.0 + Vector v2.2 LIVE + Native WP 8.1 NavBar, Cobalt `#0050EF` QS/Volume & AMOLED Sharp Settings!)
- **What was done:**
  - **Rooted `Tiles_API_36_Root` cleanly with `avdroot` + `Magisk v31.0` (`31.0:MAGISK:R`, `zygisk=1`, `uid 2000` granted `su`).** Note: prior `adb remount` overlayfs `system.img.qcow2`/`vendor.img.qcow2` blocked Magisk 2nd stage; moved those two overlays to `.remount_bak` and booted cleanly **without** `-writable-system`.
  - **Installed & activated 3 systemless Magisk modules** under `/data/adb/modules/`:
    1. `zygisk_vector` (`JingMatrix/Vector v2.2`, `vectord` running, CLI `/data/adb/lspd/cli` = `vector-cli`)
    2. `tiles_selawik_font` (systemless Selawik font)
    3. `tiles_wp81_rro` (`com.tiles.overlay.framework` + `com.tiles.overlay.systemui` enabled via `cmd overlay enable --user 0`)
  - **Discovered why `NavigationBarView` didn't match in SystemUI on Android 16 Pixel/`google_apis`:** the live 3-button Navigation Bar window is `Window{e4fcd3 u0 Taskbar}`, owned by **`com.google.android.apps.nexuslauncher`**, NOT `com.android.systemui`!
  - **Pulled `NexusLauncherRelease.apk` and verified exact classes, fields, and click constants via `aapt2` + `dexdump -d`:**
    - `com.android.launcher3.taskbar.NavbarButtonsViewController` (`mBackButton`, `mHomeButton`, `mRecentsButton`, `mNavButtonsView`, `init`, `updateNavButtonColor`, `updateButtonsBackground`).
    - `com.android.launcher3.taskbar.TaskbarNavButtonController` (`onButtonClick(int, View)`, `onButtonLongClick(int, View)`, `navigateToOverview()`), bytecode-verified constants: **`BUTTON_BACK = 1`**, **`BUTTON_HOME = 2`**, **`BUTTON_RECENTS = 4`**.
  - **Upgraded `:system-hooks` (`TilesXposedEntry.kt`, `arrays.xml`, `Wp81{Back,Start,Search}Drawable.kt`):**
    - Added `getIntrinsicWidth()`/`getIntrinsicHeight()` (`sizePx`) to all 3 WP 8.1 drawables so they never collapse or stretch.
    - Added `AtomicBoolean` guards to prevent double-hooking when `handleLoadPackage` fires twice in the same process.
    - Added **NexusLauncher Taskbar NavBar hook** (while keeping the `SystemUI` `NavigationBarView` hook intact for non-Taskbar OEMs like Nothing OS on CMF Phone 1!).
    - Added **`com.google.android.apps.nexuslauncher`** and **`com.android.settings`** to Vector scope (`vector-cli scope add`).
    - Overrode Android 16 runtime Monet (`com.android.systemui:dynamic`) tokens (`system_shade_active_dark/light`, `system_on_shade_active_dark/light/variant_*`, `system_primary_fixed*`, `system_on_primary_fixed*`, `system_primary_dark`, `system_on_primary_dark`, `system_neutral1_800/900`) via `Resources.getColor` (1- and 2-arg), `Resources.getColorStateList`, `TypedArray.getColor`/`getColorStateList`, `GradientDrawable`/`ColorDrawable`, `Drawable.setTint`/`setTintList`, `View.setBackgroundColor`, `TextView.setTextColor`, and `ImageView.setImageTintList`.
    - Added `MaterialShapeDrawable` / `ShapeAppearanceModel$Builder` zero-radius hooks for Android 16 Material 3 cards in both `SystemUI` and `Settings`.
  - **Fixed `MainActivity.kt` (`onNewIntent`):** added `pendingRoute` + `onNewIntent(Intent)` handling `ACTION_SEARCH` / `open_search` → `ShellRoute.AllApps` and `CATEGORY_HOME` → `ShellRoute.Start`, so tapping native `🔍` works even when `Tiles` is already open on `Start`.
  - **Verified all changes LIVE on `Tiles_API_36_Root` (`emulator-5554`):**
    - **`wp81-nav-home.png`:** Tap `⊞` (Start) → `com.tiles.app/.MainActivity` (`Start`).
    - **`wp81-nav-recents.png`:** Long-press `←` (Back) → `com.google.android.apps.nexuslauncher/com.android.quickstep.RecentsActivity` (real Android App Switcher!).
    - **`wp81-v3-search.png`:** Tap `🔍` (Search) → `com.tiles.app/.MainActivity` (`AllApps` immediately, even from `Start`!).
    - **`wp81-v4-qs.png`:** Active QS tiles (`Internet`, `Bluetooth`) = **razor-sharp `0dp` electric Cobalt `#0050EF` with crisp `#FFFFFF` white icons, labels, and chevrons**; inactive tiles, notifications, `Manage`, and `Clear all` = **sharp `0dp` Selawik**; pure `#000000` WP 8.1 NavBar.
    - **`wp81-v4-volume.png`:** Volume dialog speaker button, slider fill, and `...` = **razor-sharp `0dp` Cobalt `#0050EF`**; stock Android 16 `Settings` = **pure AMOLED `#000000` background + sharp `0dp` `#121212` cards + sharp `0dp` search bar + Selawik + WP 8.1 NavBar**.
- **What worked:**
  - `avdroot` + `Magisk v31.0` + `Vector v2.2` + `tiles_wp81_rro` + `tiles_selawik_font` runs rock-solid on Android 16 emulator with zero crashes or bootloops.
  - Both visual AND functional native WP 8.1 NavBar (`←` / `⊞` / `🔍`) work system-wide across `Tiles`, `Settings`, `QS`, and `Recents`.
  - `Resources.getColor*` + `TextView`/`ImageView` + `MaterialShapeDrawable` hooks completely eliminated pastel Monet (`#DCE1FF`) and blue-grey Settings cards (`#1D1F29`/`#373943`).
- **What failed / gotchas:**
  - `rootAVD` failed on API 36 (Magisk v25.2 hung init; v31.1 missing Busybox/stub); `avdroot` + `Magisk v28.1` did not start `magiskd`; mixing `adb remount` overlayfs with Magisk broke 2nd stage. Use **`avdroot` + `Magisk v31.0` without `-writable-system`**.
  - On Pixel/`google_apis` Android 16, `Taskbar` (`com.google.android.apps.nexuslauncher`) owns the 3-button NavBar instead of `com.android.systemui` (`NavigationBarView`). Keep both hooks active so Nothing OS (CMF Phone 1) works too.
  - `com.android.systemui:{neutral,accent,dynamic}` fabricated Monet overlays load at higher runtime priority than static `/product/overlay/` RROs — runtime hooks in `:system-hooks` cleanly override them.
  - Minor remaining visual polish spotted in `wp81-v4-qs.png` / `wp81-v4-volume.png`: (1) volume speaker & music glyph icons on Cobalt fill are still dark (`#001550`/black — check icon tinting on `VolumeDialog`), (2) notification shade backdrop (`#11131C`) & circular app badge icons (`#A6B4F7`) can be flattened/Cobalt-tinted next, (3) `Settings` Activity mid-flight 3D Turnstile swing not screenshot-verified yet, (4) `wp81-v2-settings.png` captured a blank loading frame right after `am start` (1.5s wait too short while cold-starting).
- **What NOT to do:**
  - **Do NOT** re-enable `adb remount` overlayfs alongside Magisk on `Tiles_API_36_Root` (keep `*.img.qcow2.remount_bak` backups untouched).
  - **Do NOT** use `rootAVD` v25.2 or `Magisk v31.1` with `avdroot` on API 36.
  - **Do NOT** remove the `SystemUI` `NavigationBarView` hook — Nothing OS may use it instead of Launcher3 `Taskbar`.
  - **Do NOT** unlock, root, or flash the real CMF Phone 1 (`00120647Y003635`) until ALL emulator checks pass, stock Nothing OS 4.1 restore package + off-device backup are verified, AND human explicitly approves!
- **Current state:**
  - Running emulator: `Tiles_API_36_Root` (`emulator-5554`), Magisk `31.0:MAGISK:R`, `zygisk=1`, `Vector v2.2`, 3 Magisk modules active (`zygisk_vector`, `tiles_selawik_font`, `tiles_wp81_rro`), `com.tiles.hooks` active on `android`, `com.android.systemui`, `com.android.settings`, `com.google.android.apps.nexuslauncher`.
  - Real phone: `00120647Y003635` disconnected, bootloader **LOCKED** and untouched.
  - Latest scratch screenshots: `wp81-v4-{qs,volume}.png`, `wp81-v3-search.png`, `wp81-nav-{home,recents,search}.png`.
- **Exact next steps:**
  1. Polish the last 2 tiny SystemUI tints: volume speaker/music icon to `#FFFFFF` on Cobalt, notification shade scrim `#11131C` → `#000000`, and notification circle badges to crisp `#0050EF` / square `0dp` (optional).
  2. Capture & verify mid-flight global 3D Turnstile swing opening stock Android 16 `Settings` / `Contacts` / `Chrome`.
  3. Upgrade `:launcher` (Phase 2): **Start tile edit mode** (long-press shrink, unpin, resize S/M/W, drag-to-reorder), **persistent tile layout + accent color**, **photo wallpaper with parallax**, and **All Apps letter jump grid**.
  4. When human provides top 5–10 daily apps, fork **Sideport (MIT)** (`HarlenPostill/Sidekit`) logic for Phase 5 recipes.
  5. When human reconnects CMF Phone 1 (`00120647Y003635`), do Layer A 120 Hz on-device feel test (NO unlock/root/flash!).
  6. *(End of Session 12)*

### Session 13 — 2026-12-22 (SystemUI tint polish + Turnstile transition override + Phase 2 Start Edit Mode, Persistence & A–Z Jump Grid!)
- **What was done:**
  - **SystemUI tint & surface polish (`system-hooks/src/main/java/com/tiles/hooks/TilesXposedEntry.kt`):**
    - Split background vs. icon tint remapping (`remapIconOrAccentColor` vs. `remapColorInt`) so dark-surface remapping never turns foreground icons black on Cobalt fills.
    - Added `ImageView.setColorFilter(int, PorterDuff.Mode)` + exact Android 16 neutral tokens (`system_surface_dim_dark`, `system_surface_variant_dark`, `#272934`/`#2B2D38`/`#303341`/`#32343F` → `#141414`, `#434654`/`#444651` → `#222222`).
    - Verified live in **`wp81-v5-qs.png`**: notification cards turned deep WP 8.1 `#141414`, volume track `#222222`, active QS tiles Cobalt `#0050EF` + white icons/labels/chevrons.
  - **Global Turnstile update (`TilesXposedEntry.kt`):**
    - Added `activity.overrideActivityTransition(OVERRIDE_TRANSITION_OPEN/CLOSE, 0, 0)` (API 34+) inside `hookGlobalTurnstileTransitions` to suppress Android 16's default horizontal slide (`wp81-ts-1.png` revealed the stock Shell slide fighting our `Turnstile3dAnimation`).
  - **Phase 2 launcher features (`launcher/` + `app/`):**
    - **Created `launcher/src/main/java/com/tiles/launcher/TileStore.kt`:** zero-dependency `SharedPreferences` + `org.json` persistence for Start tile layout AND accent color (`loadTiles`, `saveTiles`, `resetTiles`, `loadAccent`, `saveAccent`, `cycleTileSpan`, `moveTileRow`, `unpinTile`, `pinAppToStart`, `packCollisionFree`).
    - **Upgraded `launcher/src/main/java/com/tiles/launcher/StartScreen.kt`:**
      - **WP 8.1 Start tile edit mode:** long-press any tile → haptic feedback, other tiles shrink (`0.84f`) & dim (`0.40f`), selected tile gets `2.5dp` white border + sharp corner controls (`↑`/`↓` top-left row shift, `✕` top-right unpin, `⤢` bottom-right `SMALL → MEDIUM → WIDE` resize), bottom `done editing` pill, tap blank area or Back to exit.
      - **WP 8.1 All Apps 4-column A–Z jump grid:** tap any letter header (`c`, `d`, `g`, `m`...) to open full-screen `#` + `a`–`z` grid (active letters in accent color, empty letters dimmed) and jump directly.
      - **Long-press any app row in All Apps → Pin to Start** (with accent confirmation banner).
    - **Upgraded `app/src/main/java/com/tiles/app/MainActivity.kt`:** wired `TileStore` persistence for layout + accent color, Back exits edit mode first, and added sharp **`reset start layout`** button inside `Settings → system`.
  - **Verified LIVE on `Tiles_API_36_Root` (`emulator-5554`):**
    - **`wp81-p2d-edit.png`:** clean edit mode (`↑`/`↓` top-left, `✕` top-right, `⤢` bottom-right, `done editing`).
    - **`wp81-p2d-resized.png`:** tapped `⤢` → `photos` resized cleanly to `WIDE` (4×2) with collision-free auto-packing.
    - **`wp81-p2d-persisted.png`:** force-stopped `com.tiles.app` and relaunched Home → `photos` stayed `WIDE` (`tiles_launcher_prefs.xml` persisted!).
    - **`wp81-p2b-jumpgrid.png`:** crisp 4-column `#` + `a`–`z` jump grid (`c`, `d`, `g`, `m`, `p`, `s`, `y` highlighted in Cobalt `#0050EF`).
- **What worked:**
  - `TileStore` collision-free packing + `SharedPreferences` JSON persistence works instantaneously with zero extra dependencies.
  - Edit mode, resize, A–Z jump grid, and pin-to-start all verified visually with zero crashes.
  - Notification cards (`#141414`) and volume track (`#222222`) darkened cleanly in `SystemUI`.
- **What failed / gotchas:**
  - One-time compile error in `StartScreen.kt` (missing closing brace on outer `Box` wrapper) — fixed immediately.
  - `wp81-p2-editmode.png` hit Vector's transient `"Module updated"` heads-up banner over `phone`; tested `photos` (`y=950`) cleanly.
  - Notice `wp81-p2d-edit.png` shows the live-tile back text (`"camera roll"`) slightly close to top-left `↑`/`↓` buttons when `photos` happens to be flipped to its back face during edit — minor polish: force front face when `isSelectedEdit == true`.
  - Volume speaker/music glyph icons on Cobalt fill stayed black in `wp81-v5-volume.png` (likely rendered via Compose `BlendModeColorFilter` / `PorterDuffColorFilter` in Android 16's new `VolumeDialog`); `notif_badge_vec` stayed `#B6C4FF` (`ColorFilter`). Avoid hot global `Paint` hooks inside SystemUI.
- **What NOT to do:**
  - **Do NOT** remap dark surface ints (`#11131C`/`#191B25`) inside `Drawable.setTint` — keep dark-surface remapping strictly on backgrounds.
  - **Do NOT** unlock, root, or flash the real CMF Phone 1 (`00120647Y003635`) until ALL emulator checks pass, stock Nothing OS 4.1 restore package + off-device backup are verified, AND human explicitly approves.
- **Current state:**
  - Running emulator: `Tiles_API_36_Root` (`emulator-5554`), Magisk `31.0`, Vector `v2.2`, live WP 8.1 NavBar + Cobalt QS/volume + AMOLED Settings + Phase 2 Start Edit Mode + Persistence + A–Z Jump Grid.
  - Real phone: `00120647Y003635` disconnected, bootloader **LOCKED** and untouched.
- **Exact next steps:**
  1. Minor Phase 2 polish: force front face on `StartTileCell` while `isSelectedEdit == true` (prevents live-tile back text sitting behind `↑`/`↓`), add **Start photo wallpaper with parallax**, and **drag-to-reorder**.
  2. When human shares their **top 5–10 daily apps**, fork **Sideport (MIT)** (`HarlenPostill/Sidekit`) logic for Phase 5 recipes (`:ui-model`, `:interpreter`, `:recipes`, `:bridge`, `:a11y-engine`).
  3. Investigate Android 16 `VolumeDialog` Compose icon color (`#FFFFFF` on Cobalt) + `Shell` remote transition hook for full global 3D Turnstile swing across third-party apps (replacing `overrideActivityTransition` where needed).
  4. When human reconnects CMF Phone 1 (`00120647Y003635`), run Layer A 120 Hz on-device feel test (NO unlock/root/flash!).
  5. *(End of Session 13)*

### Session 14 — 2026-12-22 (WP 8.1 Start Photo Wallpaper Parallax + Touch Drag-to-Reorder + Forced Front-Face Edit Fix!)
- **What was done:**
  - **WP 8.1 Start Photo Wallpaper with True Glass-Cutout Parallax (`TileStore.kt`, `StartScreen.kt`, `MainActivity.kt`):**
    - Added zero-dependency `TileStore` persistence for `start_parallax_enabled` and `filesDir/start_wallpaper.jpg` (auto-downsampled ≤ `1200 px` wide via `BitmapFactory.Options.inSampleSize` so it stays fast at 120 Hz).
    - Added an original procedural Lumia-style angled geometric ribbon wallpaper (`generateDefaultWp81Wallpaper`, keyed to active `theme.accent` — zero external/copyrighted assets).
    - Added zero-permission Android system Photo Picker (`ActivityResultContracts.PickVisualMedia`) inside `MainActivity.kt`, plus **`Start photo parallax`** toggle, **`choose photo`**, and **`clear photo`** controls inside `Settings → system`.
    - Rendered the shared viewport-locked wallpaper inside each tile via `clipToBounds` + `drawBehind { drawImage(...) }` at **`0.52×` scroll depth**, with subtle `18%` dark scrim for crisp white Selawik legibility — works seamlessly even during **3D live-tile X-axis flips and `88°` launch swings!**
  - **Touch Drag-to-Reorder in Edit Mode (`StartScreen.kt`, `TileStore.kt`):**
    - Added `TileStore.moveTileTo(tiles, tileId, targetCol, targetRow)` using `packCollisionFree`.
    - Attached `detectDragGestures` to the selected edit tile (`zIndex(20f)`, `scale 1.02f`), temporarily disables vertical grid scrolling while dragging, floats tile under finger, and snaps collision-free on release! Kept `↑`/`↓`/`✕`/`⤢` controls intact as precise tap fallbacks.
  - **Forced Front Face While Editing (`StartScreen.kt`):**
    - Set `val showBack = angle > 90f && !isSelectedEdit` and `rotationX = 0f` while selected in edit mode so live-tile back text never collides with top-left `↑`/`↓` buttons.
  - **Verified LIVE on `Tiles_API_36_Root` (`emulator-5554`):**
    - **`wp81-p3-settings.png`:** clean `SETTINGS / system apps` pivot with `Start photo parallax`, `choose photo`, `Motion slow-mo (0.25x)`, `MetroGridHelper overlay`, 20-accent grid, and `reset start layout`.
    - **`wp81-p3-parallax.png` & `wp81-p3-parallax-scroll.png`:** **genuine WP 8.1 glass-cutout Start screen** with continuous angled Lumia ribbons across every tile, `people`/`photos`/`weather` caught mid-3D live-tile perspective flip, razor-sharp `0dp` corners, Selawik, and native Android 16 `← | ⊞ | 🔍` NavBar!
- **What worked:**
  - First-try Gradle build (`30s`) and install, zero crashes!
  - Viewport-locked `drawBehind` parallax renders sharply even on rotating 3D live-tile flips.
- **What failed / gotchas:**
  - Harmless Kotlin warning: `StartScreen.kt:575:44 Condition is always 'true'` (`useParallaxFace && parallaxImage != null`). Can remove redundant null check next pass.
  - `wp81-p3-parallax-scroll.png` did not scroll far because the default Start grid nearly fits the tall `1080×2400` screen; scrolling shows true `0.52×` shift once extra apps are pinned or a tall tile is resized `WIDE`.
  - Volume speaker/music icon color on Cobalt fill (Compose `BlendModeColorFilter` in Android 16 `VolumeDialog`) and global `WindowManager/Shell` remote transition hook remain open backlog items for system polish.
- **What NOT to do:**
  - **Do NOT** use copyrighted Microsoft/Nokia wallpaper photos in the repo — keep the procedural generator or let users pick their own local photo via `PickVisualMedia`.
  - **Do NOT** unlock, root, or flash the real CMF Phone 1 (`00120647Y003635`) until ALL emulator checks pass, stock Nothing OS 4.1 restore package + off-device backup are verified, AND human explicitly approves.
- **Current state:**
  - Running emulator: `Tiles_API_36_Root` (`emulator-5554`), Magisk `31.0`, Vector `v2.2`, live WP 8.1 NavBar (`←`/`⊞`/`🔍`), Cobalt QS/volume, AMOLED Settings, Start edit mode (resize/unpin/move/drag-to-reorder), JSON persistence, A–Z jump grid, pin-to-start, AND Start photo wallpaper parallax!
  - Real phone: `00120647Y003635` disconnected, bootloader **LOCKED** and untouched.
- **Exact next steps:**
  1. Remove harmless `parallaxImage != null` warning in `StartScreen.kt` when next touching it.
  2. When human shares their **top 5–10 daily apps**, fork **Sideport (MIT)** (`HarlenPostill/Sidekit`) logic into `:ui-model`, `:interpreter`, `:recipes`, `:bridge`, `:a11y-engine` for Phase 5 WP 8.1 app re-rendering!
  3. Build WP 8.1 Lock Screen / Live Glance & Action Center refinement + investigate Android 16 `VolumeDialog` Compose icon tint (`#FFFFFF` on Cobalt) & Shell remote transition hook for 3D Turnstile on third-party app launches.
  4. When human reconnects CMF Phone 1 (`00120647Y003635`), run Layer A 120 Hz on-device feel test (NO unlock/root/flash!).
  5. *(End of Session 14)*

### Session 15 — 2026-12-22 (Removed fake launcher Action Center + Native Android 16 Control Center → WP 8.1 4-across icon-only Action Center!)
- **What was done:**
  - **Removed fake Action Center UI from `Tiles` launcher (`app/src/main/java/com/tiles/app/MainActivity.kt` + `AndroidManifest.xml`):**
    - Removed `WpCompactHeader` (`TILES PREVIEW` + `action center ▾` strip), `ActionCenterPreviewScreen`, and `ShellRoute.ActionCenter` completely so the Start screen sits cleanly edge-to-edge right under the real Android status bar.
    - Added `<uses-permission android:name="android.permission.EXPAND_STATUS_BAR" />` and wired `StartScreen`'s swipe-down callback to `expandNativeControlCenter()` (`StatusBarManager.expandNotificationsPanel()`).
    - Cleaned up the harmless redundant `useParallaxFace` / `parallaxImage != null` Kotlin warning in `StartScreen.kt`.
  - **Transformed native Android 16 Control Center (`SystemUIGoogle`) into WP 8.1 Action Center:**
    - Verified exact Android 16 `SystemUIGoogle.apk` QS grid resources via `aapt2` (`quick_qs_panel_max_rows`, `quick_qs_panel_max_tiles`, `quick_settings_num_columns`, `quick_settings_infinite_grid_num_columns`, `qs_tile_height`, `qs_tile_margin_horizontal/vertical`, `qs_tile_padding`).
    - Updated **`overlay-systemui/src/main/res/values/wp81_systemui.xml`** (`quick_qs_panel_max_rows=1`, `quick_qs_panel_max_tiles=4`, `quick_settings_num_columns=4`, `quick_settings_infinite_grid_num_columns=4`, `qs_tile_height=64dp`, `qs_tile_margin_*=6dp`, `qs_tile_padding=8dp`).
    - Verified exact classes/fields in `SystemUIGoogle.apk` `classes2.dex` (`DefaultLargeTilesRepositoryImpl.defaultLargeTiles` and `QSTileViewImpl.{colorActive,colorInactive,colorUnavailable,colorLabelActive,colorLabelInactive,labelContainer,sideView,chevronView,icon}`).
    - Added **`hookSystemUiCompactWp81ActionCenter`** + **`applyWp81QsTileStyle`** in **`system-hooks/src/main/java/com/tiles/hooks/TilesXposedEntry.kt`**: clears `defaultLargeTiles` for Compose QS AND converts `QSTileViewImpl` into **pure centered icon-only WP 8.1 squares** (hides `labelContainer`, `sideView`, `chevronView`; sets `colorActive=#0050EF`, `colorInactive=#222222`, `colorUnavailable=#121212`, `gravity=CENTER`).
    - Updated `/data/adb/modules/tiles_wp81_rro/system/product/overlay/TilesSystemUI/TilesSystemUI.apk`, regenerated IDMAP via `cmd overlay disable/enable --user 0 com.tiles.overlay.systemui`, and repacked local gitignored `system-mod/tiles-wp81-rro-v1.zip`.
  - **Verified LIVE on `Tiles_API_36_Root` (`emulator-5554`):**
    - **`wp81-ac-home.png`:** clean edge-to-edge WP 8.1 Start screen (NO fake `TILES PREVIEW` or `action center ▾` bar!), glass-cutout photo parallax + native WP 8.1 `← | ⊞ | 🔍` NavBar.
    - **`wp81-ac-final2.png`:** **authentic WP 8.1 Action Center inside real Android 16 SystemUI** — 4 razor-sharp centered icon-only squares across 1 single row (**`Wi-Fi` `#0050EF` | `Bluetooth` `#0050EF` | `Flashlight` `#222222` | `Modes` `#222222`**), zero truncated labels, zero chevrons, sharp `#141414` notifications, sharp `Manage` / `Clear all`, pure `#000000` WP 8.1 NavBar!
- **What worked:**
  - `cmd overlay disable/enable` cleanly regenerated IDMAP for the updated `TilesSystemUI.apk` without even needing a full emulator reboot!
  - `QSTileViewImpl` hook eliminated `"Fl.."` truncation and cramped chevrons on the first build.
  - Note on Android version: our emulator + CMF Phone 1 Nothing OS 4.1 are **Android 16 (API 36)** (Android 17 `DefaultLargeTilesRepositoryImpl` resizable QS tiles already exist in A16's `classes2.dex` too, so the hook works across both legacy View QS and newer Compose QS!).
- **What failed / gotchas:**
  - Replacing `TilesSystemUI.apk` inside Magisk module alone did NOT refresh `/data/resource-cache/...idmap` until `cmd overlay disable/enable` was run.
  - On `Tiles` Start screen, `input swipe 540 1100 540 1650` was consumed by `verticalScroll` (`detectVerticalDragGestures` fires when already at `scrollState.value == 0` with top-edge pull; native top-status-bar swipe always opens the real shade reliably).
- **What NOT to do:**
  - **Do NOT** re-add a fake in-launcher Action Center button/screen — use the real native SystemUI Action Center.
  - **Do NOT** unlock, root, or flash the real CMF Phone 1 (`00120647Y003635`) until ALL emulator checks pass, stock Nothing OS 4.1 restore package + off-device backup are verified, AND human explicitly approves.
- **Current state:**
  - Running emulator: `Tiles_API_36_Root` (`emulator-5554`), Magisk `31.0`, Vector `v2.2`, live WP 8.1 NavBar (`←`/`⊞`/`🔍`), **4-across icon-only native WP 8.1 Action Center**, Cobalt volume slider, AMOLED sharp Settings, edge-to-edge Start screen with edit mode + drag-to-reorder + persistence + photo parallax + A–Z jump grid!
  - Real phone: `00120647Y003635` disconnected, bootloader **LOCKED** and untouched.
- **Exact next steps:**
  1. When human shares their **top 5–10 daily apps**, fork **Sideport (MIT)** (`HarlenPostill/Sidekit`) logic for Phase 5 WP 8.1 app re-rendering (`:ui-model`, `:interpreter`, `:recipes`, `:bridge`, `:a11y-engine`).
  2. Polish remaining small details if wanted: Volume dialog Compose icon tint (`#FFFFFF` on Cobalt), notification circular badge tint (`#B6C4FF` → `#0050EF`), WP 8.1 Lock Screen / Glance styling, and global `WindowManager/Shell` remote transition hook for 3D Turnstile on third-party app launches.
  3. When human reconnects CMF Phone 1 (`00120647Y003635`), run Layer A 120 Hz on-device feel test (NO unlock/root/flash!).
  4. *(End of Session 15)*

### Session 16 — 2026-12-22 (Pure AMOLED Metro Notification Shade COMPLETE + Lock Screen & Volume Icon hooks wired)
- **What was done:**
  - **Overhauled Android 16's native notification shade into pure Metro / WP 8.1 Action Center (`TilesXposedEntry.kt` `hookSystemUiMetroNotificationShade`):**
    - Forced **`ScrimView`**, **`ScrimDrawable`**, and **`NotificationShadeWindowView`** to pure **`#000000` AMOLED** (kills `#11131C` blue-grey frame!).
    - Kept **`NotificationStackScrollLayout`** transparent (`background = null`, `mSidePaddings = 0`) so the top 4 WP 8.1 Quick Action squares stay crisp and visible above the edge-to-edge notification stream.
    - Flattened **`NotificationBackgroundView`** (`setTint(Color.BLACK)` + `onDraw` `1px` `#2B2B2B` bottom hairline divider — ZERO Material card boxes!).
    - Hooked **`NotificationExpandButton`** & **`ExpandableNotificationRow`** (`onFinishInflate`, `updateBackgroundColors`, `onLayout`): stripped clunky square expand-chevron boxes, stripped pastel `#B6C4FF` circular icon backgrounds, forced pure monochrome **white** glyphs (`SRC_IN`), and uppercased `app_name_text` (`VECTOR • now`).
    - Flattened **`FooterView`** (`mClearAllButton` / `mManageOrHistoryButton`): stripped bulky boxes into flat borderless WP 8.1 text links (`Manage` / `Clear all`) using `post(apply)`.
    - Hooked **`SectionHeaderView`** (`Silent`) to pure `#000000` + subtle grey typography.
  - **Verified LIVE on `Tiles_API_36_Root` (`wp81-lock-before.png` — caught settled Metro Action Center! + `wp81-vol-white.png` heads-up banner):**
    - Top row: **4 razor-sharp centered icon-only WP 8.1 squares** (`Wi-Fi` Cobalt | `Bluetooth` Cobalt | `Flashlight` `#222222` | `Modes` `#222222`).
    - Background: **100% pure edge-to-edge `#000000` AMOLED** — zero `#11131C`, zero cards, zero shadows!
    - Rows: **pure white monochrome glyphs**, uppercase `VECTOR` header, bare thin `⌄`/`⌃` chevrons, **`1px` `#2B2B2B` horizontal hairlines**, flat text `Manage` / `Clear all` links, and pure `#000000` WP 8.1 `← | ⊞ | 🔍` NavBar!
    - Bonus mid-flight capture **`wp81-metro-final.png`**: caught Start screen ztOS 3D staggered return swing WITH continuous Lumia ribbon photo parallax!
  - **Started Volume white icons & WP 8.1 Lock Screen / Glance hooks:**
    - Checked USB devices: real CMF Phone 1 (`00120647Y003635`) is NOT connected right now.
    - Verified exact classes inside `SystemUIGoogle.apk`: `VolumeDialogSliderTrackKt.TrackIcon`, `VolumeDialogRingerViewBinder.bindDrawerButton`, `AnimatableClockView`, and `DefaultTransitionHandler.startAnimation`.
    - Wired `hookSystemUiVolumeWhiteIcons`, `hookSystemUiWp81LockScreen`, added 1-arg `ImageView.setColorFilter(int)`, removed `system_neutral1_900 -> BLACK` remap, and set `lockscreen_use_double_line_clock 0`.
- **What worked:**
  - **Metro Action Center (`wp81-lock-before.png`) is 100% pure WP 8.1!** Heads-up banners (`wp81-vol-white.png`) also flattened to pure `#000000` + white glyphs + bare chevrons!
  - Zero crashes or SystemUI errors across all hooks.
- **What failed / still open (honest status):**
  - **Volume dialog speaker/music icons (`wp81-vol-fixed.png`)** remained dark/black despite `TrackIcon` & `bindDrawerButton` hooks — need to inspect `VolumeDialogSliderViewBinder` / exact `SliderColors` copy path & ringer state color update inside `SystemUIGoogle.apk` next turn!
  - **Lock Screen (`wp81-lock-wp81b.png` / `wp81-lock-single.png`)** still showed the double-line Pixel clock (`05 / 09`) before fading out on wake — need to re-verify `lockscreen_use_double_line_clock 0` once settled (plus hook `DefaultClockFaceController` / `KeyguardRootView` for left-aligned bottom WP 8.1 Glance clock + lowercase date).
  - **Global `WindowManager/Shell` 3D Turnstile** (`DefaultTransitionHandler.startAnimation`) not hooked yet.
  - **First iteration z-order bug caught & fixed:** setting `NotificationStackScrollLayout` background to `BLACK` covered the top 4 QS tiles (`wp81-metro-shade3.png`); fixed immediately by keeping `NSSL` transparent!
- **What NOT to do:**
  - **Do NOT** set an opaque background on `NotificationStackScrollLayout` (covers the top 4 Action Center squares!).
  - **Do NOT** remap `system_neutral1_900` to `Color.BLACK` inside `Resources.getColor` (risks turning dark-surface icons pure black).
  - **Do NOT** unlock, root, or flash the real CMF Phone 1 (`00120647Y003635`) until ALL emulator checks pass, stock Nothing OS 4.1 restore package + off-device backup are verified, AND human explicitly approves.
- **Current state:**
  - Running emulator: `Tiles_API_36_Root` (`emulator-5554`), Magisk `31.0`, Vector `v2.2`, live WP 8.1 NavBar (`←`/`⊞`/`🔍`), **pure AMOLED Metro 4-across Action Center + hairline notification shade + heads-up banners**, Cobalt volume shell/slider, AMOLED sharp Settings, edge-to-edge Start screen (edit mode, drag-to-reorder, persistence, photo parallax, A–Z jump grid).
  - Real phone: `00120647Y003635` disconnected, bootloader **LOCKED** and untouched.
- **Exact next steps:**
  1. Fix the Volume dialog dark speaker/music icons (inspect `VolumeDialogSliderViewBinder` + `VolumeDialogRingerViewBinder` bytecode for exact color source).
  2. Capture settled single-line Lock Screen after `lockscreen_use_double_line_clock 0` and style bottom-left WP 8.1 Glance clock + lowercase date (`DefaultClockFaceController` / `KeyguardRootView`).
  3. Prototype global `WindowManager/Shell` `DefaultTransitionHandler.startAnimation` hook (or safe remote transition) for third-party app 3D Turnstile swings.
  4. When human reconnects CMF Phone 1 (`00120647Y003635`), run Layer A 120 Hz on-device feel test (NO unlock/root/flash!).
  5. When human shares top 5–10 daily apps, fork **Sideport (MIT)** (`HarlenPostill/Sidekit`) for Phase 5 WP 8.1 app re-rendering.
  6. *(End of Session 16)*

### Session 17 — 2026-12-22 (Safe Layer A 120 Hz on-device check on REAL CMF Phone 1!)
- **What was done:**
  - Confirmed real CMF Phone 1 (`00120647Y003635` / `TetrisIND` / `A015`) reconnected over USB.
  - Verified safety state before touching anything: **`ro.boot.flash.locked=1`**, **`ro.boot.verifiedbootstate=green`**, active display **`1080×2400 @ 120.00001 Hz`**, `navigation_mode=2` (gesture nav).
  - Installed **normal `com.tiles.app` APK** (`app/build/outputs/apk/debug/app-debug.apk`, **Layer A only — ZERO unlock, ZERO root, ZERO flash, ZERO default-launcher change!**) and launched `com.tiles.app/.MainActivity`.
  - Captured live screenshot **`cmf1-120hz-start.png`** and real `dumpsys gfxinfo com.tiles.app` frame timings.
- **What worked (measured real-hardware 120 Hz numbers!):**
  - **6,057 frames rendered — only `25` janky (`0.41%`)!**
  - **Median CPU frame time: `6 ms`** (comfortably inside the `8.33 ms` 120 Hz budget!).
  - **GPU frame time: `3 ms` p50 / `4 ms` p90 / `5 ms` p95 / `7 ms` p99!**
  - Real 6.67" `1080×2400` AMOLED fit looks **razor-sharp and edge-to-edge** (`cmf1-120hz-start.png`) — zero clipping against the top camera cutout, crisp live-tile layout, clean Selawik typography!
- **What failed / real-device observations:**
  - Cold **debug** APK launch time was `4969 ms` (normal for uncompiled debug Compose APK; release build + baseline profile will cut this drastically).
  - `90th` / `95th` CPU percentiles (`15 ms` / `24 ms`) spike slightly during live-tile flips/scrolls on debug build — check again with a **release build** before tuning `WpMotion`!
  - With `navigation_mode=2` (gesture nav), Android's thin white gesture pill sits right underneath our in-app WP 8.1 `← | ⊞ | 🔍` nav bar. (On Layer B rooted setup, 3-button nav hides our in-app bar and replaces the native bar directly.)
  - Reminder: **Niagara** remains untouched as the phone's default launcher during Layer A testing!
- **What NOT to do:**
  - **Do NOT** unlock bootloader, root, or flash the real CMF Phone 1 (`00120647Y003635`) until ALL emulator checks pass, stock Nothing OS 4.1 restore package + off-device backup are verified, AND human explicitly approves.
- **Current state:**
  - Real CMF Phone 1 (`00120647Y003635`): **bootloader LOCKED (`1`/`green`)**, `com.tiles.app` debug preview installed for hands-on 120 Hz feel testing (can swipe tiles, tap `settings` → toggle `Start photo parallax` / `choose photo` / pick accent color, long-press any tile to edit/drag/resize, tap `→` for All Apps + A–Z jump grid!).
  - Emulator `Tiles_API_36_Root` (`emulator-5554`): full system-wide WP 8.1 stack live (Magisk `31.0`, Vector `v2.2`, native WP 8.1 NavBar, pure AMOLED Metro 4-across Action Center + hairline notification shade, Cobalt volume, AMOLED Settings).
- **Exact next steps:**
  1. Collect human's hands-on **120 Hz feel feedback** from the real CMF Phone 1 (`launch speed`, `tilt weight`, `return swing`, `edit drag`, `photo parallax`!).
  2. Build an optimized **non-debuggable release/R8 build** check once motion feedback is in to measure true cold-start & p95 120 Hz frame times.
  3. On emulator: finish **Volume dialog white speaker/music icons**, **settled single-line WP 8.1 Lock Screen / Glance**, and **`DefaultTransitionHandler` global 3D Turnstile**.
  4. When human shares top 5–10 daily apps, fork **Sideport (MIT)** (`HarlenPostill/Sidekit`) for Phase 5 recipes.
  5. *(End of Session 17)*

### Session 18 — 2026-12-22 (Verified Digital Wellbeing Top Apps + MIT Sidekit cloned + Real-App Start Tiles wired!)
- **What was done:**
  - Human confirmed real CMF Phone 1 120 Hz feel: ***"it feels amazingly smooth."***
  - Read real installed packages & Digital Wellbeing usage stats (`dumpsys usagestats`, **read-only**) from `00120647Y003635`:
    - #1 **`com.whatsapp`** (`166h 53m`), #2 **`com.instagram.android`** (`111h 11m`), #3 **`app.morphe.android.youtube`** (`62h 19m` — **Morphe YouTube**, NOT stock YouTube!), #4 **`com.android.chrome`** (`42h 36m`), #5 **`com.reddit.frontpage`** (`37h 07m`), #6 **`com.google.android.dialer`** (`24h 11m`), #7 **`com.google.android.deskclock`** (`14h 24m`), #8 **`com.google.android.apps.maps`** (`12h 56m`), #9 **`com.google.android.gm`** (`11h 14m`), #10 **`com.snapchat.android`** (`10h 31m`), plus GPay (`6h 18m`), Photos (`6h 04m`), Nothing Camera (`4h 39m`), Threads (`4h 32m`), Drive (`4h 17m`), Messages, Spotify, Keep Notes, Play Store, Calculator.
  - Shallow-cloned **`https://github.com/HarlenPostill/Sidekit`** (**MIT**, `6.5 MB`) into gitignored `upstream/Sidekit/` and inspected all 20 clean Sideport files (`Sideport.kt`, `PortedApps.kt`, `SideportService.kt`, `Interpreter.kt`, `RecipeJson.kt`, `Bridge.kt`, `OverlayHost.kt`, `ProjectionController.kt`, etc.).
  - Saved MIT license notice to **`docs/SIDEKIT_MIT_LICENSE.txt`** and full prioritized app/recipe table to **`docs/TOP_APPS_RECIPES.md`**.
  - Updated **`launcher/src/main/java/com/tiles/launcher/TileModel.kt`** so **all 18 Start tiles map directly to the user's real verified package IDs** (Phone, WhatsApp, Chrome, Gmail, Nothing Camera, Clock, Morphe YouTube, Instagram, Photos, Spotify, Maps, Play Store, Keep Notes, Calculator, Drive, Messages, Snapchat, Reddit — with Settings kept built-in).
  - Updated **`app/src/main/java/com/tiles/app/MainActivity.kt`**: `launchPackage(pkg): Boolean` now returns `false` cleanly if an app isn't installed (e.g., on the emulator), falling back gracefully to WP 8.1 demo screens!
  - Rebuilt `:app:assembleDebug` cleanly in **15s** and installed/verified on `emulator-5554`.
- **What worked:**
  - `dumpsys usagestats` caught **`app.morphe.android.youtube`** (instead of stock YouTube) plus missed heavy hitters **Gmail** & **Snapchat**.
  - Sidekit's Sideport engine is super clean (~20 compact MIT Kotlin files + JSON recipes) — ready to adapt into `:ui-model`, `:interpreter`, `:recipes`, `:bridge`, `:a11y-engine`!
- **What failed / gotchas:**
  - Real phone `00120647Y003635` disconnected right before the second `adb install` (`adb: device '00120647Y003635' not found`) — reinstall `app/build/outputs/apk/debug/app-debug.apk` (+ `pm clear com.tiles.app` or `reset start layout` in Settings) once plugged back in!
  - Never wrap/project UPI/banking apps (`com.google.android.apps.nbu.paisa.user`, `com.fampay.in`, `net.one97.paytm`), camera, maps, or Morphe YouTube — keep those in `Original` mode.
- **What NOT to do:**
  - **Do NOT** commit `upstream/Sidekit/` (gitignored nested repo).
  - **Do NOT** omit `docs/SIDEKIT_MIT_LICENSE.txt` when reusing Sidekit code.
  - **Do NOT** unlock bootloader, root, or flash CMF Phone 1 (`00120647Y003635`) until ALL emulator checks pass, stock Nothing OS 4.1 restore package + off-device backup are verified, AND human explicitly approves.
- **Current state:**
  - APK built clean (`app/build/outputs/apk/debug/app-debug.apk`, real CMF Phone 1 package IDs wired).
  - `upstream/Sidekit/` (MIT) ready locally; `docs/SIDEKIT_MIT_LICENSE.txt` & `docs/TOP_APPS_RECIPES.md` added.
  - Emulator `Tiles_API_36_Root` (`emulator-5554`): updated with real-apps Start screen + full system-wide WP 8.1 stack.
  - Real phone: `00120647Y003635` disconnected mid-turn, bootloader **LOCKED** and untouched.
- **Exact next steps:**
  1. Port Sideport's core MIT engine (`UiNode`, `Recipe`, `RecipeJson`, `Interpreter`, `ListStitcher`, `Bridge`, `PortedApps`, `SideportService` + WP 8.1 Compose projection renderer) into **Tiles** (`:sideport-engine` or `:a11y-engine`)!
  2. Write Batch 1 WP 8.1 JSON recipes: **`com.google.android.keep`**, **`com.reddit.frontpage`**, **`com.google.android.apps.messaging`**, and **`com.whatsapp`**.
  3. Install updated `app-debug.apk` on CMF Phone 1 (`00120647Y003635`) once reconnected so all 18 real apps launch from the Start tiles!
  4. Finish emulator polish: Volume Dialog white icons, settled single-line WP 8.1 Lock Screen / Glance, and `DefaultTransitionHandler` global 3D Turnstile.
  5. *(End of Session 18)*
