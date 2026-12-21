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
   - **Never root the phone** (no Magisk, no patched boot images, no root-hiding tools). The bootloader is already unlocked (human-reported); leave it as is. Banking apps must keep working.
   - **Must-work apps: FamApp (top priority) and the human's UPI apps.** Any change that stops one of them from opening, logging in, or paying is rolled back or put behind an exclusion before anything else continues. Never hide or fake the accessibility service from these apps; if one refuses to run with it enabled, turn the service off visibly (see Phase 5, payment-safe mode).
3. Do not invent Android APIs, manifest attributes, build flags, partition names, or fastboot commands. Check current docs (developer.android.com, source.android.com) or the device's own repos. If unsure, say so and propose how to verify.
4. **Never invent design numbers.** Every Metro measurement used in code must be tagged [S], [R]-then-verified, or [M] in `docs/DESIGN_SPEC.md`, with its source. If a number cannot be sourced or measured, ask the human for a reference screenshot.
5. Develop in an emulator first (section 2.2). On an emulator you can take your own screenshots and read logs with `adb`; do that instead of asking the human. You cannot see the real phone: when something needs on-phone or visual checking there, stop and give the human exact steps and what to send back (screenshots, `adb logcat`).
6. Commit small and often; every commit builds. Keep `docs/DECISIONS.md` (non-obvious choices and why) and `docs/LICENSES.md` (every dependency, asset, and code snippet with its license).
7. Ask before choosing: which Windows Phone version to match, the target Android base, app list, anything needing a paid service.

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

Facts:
- SoC MediaTek Dimensity 7300, 6 or 8 GB RAM, 128 or 256 GB storage, microSD slot, 5000 mAh battery [S: e Foundation page].
- Stock software history: shipped on Nothing OS 2.6 (Android 14) [S: kernel repo README names OS 2.6], moved to Android 15 in early 2025 [S: 9to5Google/Android Central headlines], and Android 16 / Nothing OS 4.0 stable began rolling out in late December 2025 [S: GSMArena].
- Display: about 6.67-inch AMOLED, 2400x1080, 120 Hz [R]. **[M]** Run `adb shell wm size`, `wm density`, and read `dumpsys display`. AMOLED means a black Metro dark theme also saves battery. Make dark the default.
- Aspect ratio is about 20:9, far taller than Windows Phone's 15:9 or 16:9. Start and list screens get extra rows. Design for that explicitly (section 4.12).

Custom-ROM state (as of Dec 2026) [S: thecustomrom.com]:
- No LineageOS listing for `tetris`.
- Community builds exist: VoltageOS (Android 17, build Nov 13 2026), BlissRoms (Android 17), Evolution X (Android 16), and /e/OS (Android 16, marked official). The listing doesn't mark VoltageOS or Bliss as official, though VoltageOS's download file name says OFFICIAL; check.
- Kernel source mirror (unofficial account on gitea) is the Android common kernel 6.1 line with MediaTek BSP, last merged for Nothing OS 2.6 [S]. Nothing also has a GitHub org (NothingOSS). Check there first for the authoritative, newer sources.
- **Current state (human-reported, Dec 2026): the bootloader is already unlocked, the phone is not rooted, and the human's banking apps work in this state.** Verify rather than assume [R]: `adb shell getprop ro.boot.verifiedbootstate` (orange usually means unlocked) and `ro.boot.flash.locked`. Record the result in `docs/DECISIONS.md`.
- Bootloader unlock procedure on this phone [S: /e/ install page]: enable OEM unlocking in Developer options, `adb reboot bootloader`, `fastboot flashing unlock` (approve with Volume Up), then `fastboot flashing unlock_critical`, then reboot. **It wipes the phone.** /e/ lists the bootloader as not lockable with their ROM. Fastboot entry: hold Volume Up + Power. The page doesn't cover A/B slots, vbmeta, or relocking; research those before any flashing.

Decision: **build over the existing Nothing OS 4.0 (Android 16) with Layer A. Leave the bootloader as it is (already unlocked), do not root, and do not flash anything.** The human wants the stock Nothing camera preserved (section 2.1) and relies on banking apps that work today on unlocked, unrooted stock. A ROM only comes back into play at the Phase 7 gate, under the 8.0 trial protocol.

**Android version target (decided by the human): Android 17 preferred, Android 16 as the fallback.**
- The phone's stock software is Android 16 (Nothing OS 4.0), and **it is the last official OS update.** Verified Dec 2026 [S: TechRepublic, Android Update Tracker, Nothing Community]: Nothing OS 5.0 (Android 17) excludes the Nothing Phone 1, Nothing Phone 2, and **CMF Phone 1**, because they "reached the end of major software support." The CMF Phone 1 was promised 2 major Android updates (Android 15 and 16, both delivered) plus 3 years of security patches; an August 2026 security update shipped. The sources give no end date for patches (3 years from the July 2024 launch suggests about mid-2027, which is my inference, not a stated date). **So Android 17 is only reachable through a custom ROM.**
- The human reports that Nothing OS 4.0 on this phone has many UI bugs that will never be fixed now that support has ended. I have not independently verified the bug claim (the support status above is verified), but the human owns the phone, so treat it as a working assumption.
- So: **Layer A (stock phone) runs on Android 16.** **Layer B targets Android 17**, using the community Android 17 builds for `tetris` as the starting point (VoltageOS and BlissRoms are listed on Android 17, Nov 2026 [S]). If Android 17 cannot pass the bring-up checklist (section 8.3), **fall back to Android 16** (/e/OS and Evolution X are listed on Android 16 [S]) and record the reason in `docs/DECISIONS.md`.
- Layer A must run correctly on both 16 and 17: compile against the Android 16 SDK, avoid APIs newer than needed, and re-test the accessibility service and overlay window on 17 as soon as a 17 build is running, because accessibility and overlay rules change between Android versions.

### 2.1 Development base

**DECISION (human constraint, Dec 2026): the stock Nothing camera must be preserved.** So the default is: **build and run Layer A on stock Nothing OS 4.0 (Android 16), and do not unlock the bootloader.** Reasons:
- /e/OS's build for this phone does not include Nothing's original camera app; users there use Open Camera, and one reported the original app was "more versatile" and "better for night photos" (/e/ community thread, Feb to Mar 2025). Alternatives people suggested are HedgeCam and a GCam port. These reports are about /e/OS and are dated early 2025 (Android 15 era); I found **no** reports about the camera on the Android 16 or 17 community ROMs (VoltageOS, Bliss, Evolution X), so their camera status is unknown, not known-good.
- Nothing's camera processing also changed between its own Nothing OS updates (community thread on Nothing OS 4.1), so even "stock" is a moving target.
- In Layer A the stock camera stays untouched: it gets a tile, opens in Original mode (never re-rendered), and keeps working normally.

Consequences:
- Nothing OS UI bugs stay in the system layer (status bar, shade, lock screen, settings), since Layer A cannot replace those. Our launcher and apps replace the launcher-level bugs. Layer A should detect and ignore known Nothing OS glitches, and the agent must not assume a glitch is our fault before reproducing it on a second path (for example with the Tiles launcher disabled).
- **Layer B (custom ROM) becomes optional and gated on a camera test**, see Phase 7 and section 8.0. The human has said: no replacement camera app is acceptable, and there is no second phone, but experimenting on the primary phone is fine. So the only acceptable camera result is **Nothing's own camera app working on the ROM with its image processing**, and any ROM trial is a reversible experiment on the primary phone under the protocol in 8.0.
- Android 17 stays unreachable on this phone unless the human accepts the ROM trade-off.

Options considered (Dec 2026, bootloader already unlocked, no root):
1. **Build over Nothing OS 4 without root (Layer A): the default.**
2. **Modify Nothing OS in place** (root, Magisk, patched system or boot images): rejected. It would break the human's banking apps or force root-hiding tricks.
3. **Replace it with a ROM (Layer B):** gated on the camera and banking tests in section 8.0. Not an "entirely new OS from scratch": it means modifying AOSP and porting it to this phone.
4. **Optional extras for Layer A, no root [R, verify]:** one-time adb-granted permissions (for example `WRITE_SECURE_SETTINGS`) or a wireless-debugging helper such as Shizuku could remove some setup friction. Research only; test with the banking apps before adopting.

The rest of this section (the analysis behind the earlier recommendation) is kept as the **alternative path**, for use only if the human gives up the stock camera or later tests a ROM under 8.0.

The question: build and test Layer A on stock Nothing OS 4.0, or on a clean AOSP-based ROM?

Why stock Nothing OS is a poor development base:
- It is a dead end: no Android 17 ever, and per the human, unfixed UI bugs.
- Layer B is built on AOSP, not on Nothing OS. Overlay windows, accessibility behavior, launcher defaults, and system UI quirks on Nothing OS may not match what we get later, so work validated there may need redoing.
- A buggy system layer makes failures ambiguous: a glitch in our overlay could be our code or Nothing's SystemUI, and the agent cannot see the screen to tell.

Why it is still tempting: no bootloader unlock, no wipe, camera and carrier features work, and UPI and banking apps are likelier to keep working.

**Alternative path (NOT the default; only if the human gives up the stock camera or has a second phone):** pull the ROM-base decision forward instead of leaving it for Phase 8.
- Phase 0 and Phase 1 (design system, component catalog, fidelity harness) are plain app work and can start on stock Nothing OS right away. They do not depend on the system layer.
- **New Phase 1.5, before the launcher and accessibility work:** choose the ROM base (section 8.1, Android 17 first, Android 16 fallback), back up, unlock, flash the *unmodified* base, and pass the bring-up checklist (8.3). Every flash and unlock still needs the human's explicit approval and a written recovery plan first (`docs/RECOVERY.md`).
- Phases 2 to 7 (launcher, accessibility engine, apps, keyboard) are then developed and tested on that base, so Layer A is built against the same Android that Layer B will use.
- Layer A stays an installable app, so it still works on any phone; the ROM phase (Phase 8) then only adds the system pieces (lock screen, status bar, shade, framework transitions).

**Cost the human must accept for this path:** the phone wipes at unlock, stock Nothing OS and its camera tuning are replaced, UPI and banking apps may fail Play Integrity (test before relying on it, and keep a second phone for payments if needed), and updates depend on a community maintainer. If that is too much, the fallback is to stay on stock Android 16 for Layer A only, treating its bugs as known noise, and re-validate everything once a ROM is flashed.

Status: settled by the human's camera constraint above. The default path is stock Nothing OS for Layer A.

### 2.2 Emulator first, phone second (the human's proposal, adopted)

Flow: build and test in emulators; put things on the phone only after the emulator passes.

Two different meanings of "put it on the phone":
- **Layer A is an app (APK).** Putting it on the phone is just installing it: no unlock, no flashing, no wipe, fully reversible. So for Layer A the flow is emulator, then phone, phase by phase.
- **Flashing only applies to Layer B (the ROM).** The emulator cannot answer the camera question (it has no Nothing camera hardware, vendor libraries, or tuning), so the reversible trial in section 8.0 stays the gate before any flash.

Three environments:

| Environment | Used for | Cannot verify |
| --- | --- | --- |
| **Android Emulator (AVD in Android Studio)**: Google Play system image for Android 16, with a custom device profile that matches the phone's resolution and density [R, verify] | All Layer A phases: design system, launcher, accessibility engine, first-party apps, keyboard; deterministic golden screenshots; UI tests; notification-listener tests with test notifications | Speed, 120 Hz smoothness, touch feel, haptics, Nothing OS behavior, camera, apps that refuse emulators, real-account behavior |
| **Cuttlefish (Google's AOSP virtual device)** or the AOSP emulator target | Layer B UI work: SystemUI, framework overlays, fonts, window transitions, lock screen, Settings, shade | Camera, modem and VoLTE, sensors, drivers, anything vendor-specific |
| **The real phone** | Install Layer A after the emulator passes; judge feel and performance; Layer B only through the 8.0 trial | n/a |

Facts about Cuttlefish [S: source.android.com, fetched Dec 2026]: it needs virtualization on the host (KVM); host CPU x86_64 or ARM64; install steps use Debian-style packages; prebuilt images come from ci.android.com (for example `aosp_cf_x86_64_only_phone-userdebug`, or `aosp_cf_arm64_only_phone-userdebug`); it is started with `launch_cvd` and viewed in a browser at https://localhost:8443; it shows up in `adb` like a real device. The page I read does **not** state macOS or Windows support, RAM or disk needs, or how to set a custom resolution (it links to separate display pages), so the agent must check those. Building AOSP yourself: the docs point to the `android-latest-release` branch.

Why this is worth doing:
- **The agent can see the screen.** With `adb` it can take screenshots, dump the UI tree, and read logcat from an emulator on its own, which removes the "cannot see the phone" bottleneck and makes the fidelity harness (section 9.2) deterministic [R].
- **A clean base with no Nothing OS bugs**, and no risk to the phone while we iterate. A crash or boot loop in an emulator costs nothing.
- **Most Layer B work is device-independent** (SystemUI, framework, fonts, transitions). Only bring-up and the camera need the phone, so the one risky step shrinks to a single, well-defined test.

Rules:
1. **Match the branch.** Develop Layer B against the same Android branch and QPR as the ROM base we may later use, or the patches will not port cleanly. Google now publishes AOSP source only twice a year (Q2 and Q4, from 2026) [S: Android Authority, Jan 2026], and recommends building against `android-latest-release` [S]. A community ROM's base may lag that, so record the exact base and commit.
2. **Emulator pass is not a phone pass.** Every phase also gets an on-phone check: frame times (target 60 fps, ideally 120 Hz), touch feel, haptics, the accessibility trees of the human's real apps on Nothing OS, and battery. Do not judge animation feel on the emulator; record timings in code and judge feel on the phone.
3. **Match the screen.** Run `wm size`, `wm density`, and read the refresh rate on the phone first, then create the emulator profile from those numbers.
4. **Hardware acceleration must be on** (host virtualization), or the emulator is too slow to be useful. If the host cannot do it, tell the human instead of working around it.
5. Emulator apps: some third-party apps refuse to run on emulators, and Play Store sign-in may be needed. Use built-in apps plus a few that work, and leave the rest for on-phone testing.

---

## 3. What each layer can and cannot do

| Capability | Layer A (app on stock Nothing OS) | Layer B (custom ROM) |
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

Layer A alone gets roughly a convincing launcher plus re-rendered apps. The lock screen, status bar, shade, and system-wide transitions that make it feel like a real OS need Layer B.

---

## 4. Design specification ("the Metro bible")

The agent writes this as `docs/DESIGN_SPEC.md` in Phase 1. Starting values:

### 4.1 Units and scale
- Design in **WP units**: 1 unit = the Windows Phone 480-wide logical pixel [R]. WP 8 used scale factors of about 1.5x (720p) and 1.6x (WXGA) over WVGA [R].
- On the CMF Phone 1, default **fit-width scaling**: `unit = screenWidthPx / 480` (1080 / 480 = 2.25 px per unit). This keeps every Metro proportion exact. Extra height becomes extra rows.
- Keep one global scale constant so the human can tune size. Check touch targets against the physical rule: recommended 9 mm, minimum 7 mm, minimum spacing 2 mm between elements, visual size 60-100% of the target [S].

### 4.2 Grid and margins [S]
- Left margin 12 or 24 units; content, titles, and headers align to it; right margin matches if used.
- Spacing is a multiple or subdivision of 12 units.
- Official debug grid (MetroGridHelper): 25x25-unit squares inside 24 units of padding, 12 units apart. **Build this as a debug overlay** and use it in every fidelity check.
- Scrollable content ends with 95 units of bottom padding.
- Default WP 8 page template values: title panel margin 12,17,0,28; page title margin 9,-7,0,0; content panel margin 12,0,12,0 [R, verify].

### 4.3 Typography
- Typeface family names in WP: Segoe WP (regular), Light, Semilight, Semibold [S]. Segoe is not redistributable. Use **Selawik** (Microsoft's open-source Segoe-metric-compatible font, SIL OFL) in Light, Semilight, Regular, Semibold [R, verify weights and license]. Fallback: Open Sans.
- Official size resources [S], in WP units (convert pt = units x 0.75): Small 18.667 (14pt), Normal 20 (15pt), Medium 22.667 (17pt), MediumLarge 25.333 (19pt), Large 32 (24pt), ExtraLarge 42.667 (32pt), ExtraExtraLarge 72 (54pt), Huge 186.667 (140pt).
- Style names to mirror [S]: Title1 = Semilight at ExtraExtraLarge (the big page title); also Title2, Title3, Normal, Subtle, Small, Large, ExtraLarge, Huge, GroupHeader, Accent, Contrast.
- Rules [S]: minimum font 15pt; **page titles lowercase; section titles ALL UPPERCASE**; list item text at least 12 units tall.
- Enforce case in the component library (a `PageTitle` composable lowercases its text) so screens cannot get it wrong.

### 4.4 Color
- Accent colors (WP 8 list, name and hex) [S]: Lime A4C400, Green 60A917, Emerald 008A00, Teal 00ABA9, Cyan 1BA1E2, Cobalt 0050EF, Indigo 6A00FF, Violet AA00FF, Pink F472D0, Magenta D80073, Crimson A20025, Red E51400, Orange FA6800, Amber F0A30A, Yellow E3C800, Brown 825A2C, Olive 6D8764, Steel 647687, Mauve 76608A, Taupe 87794E.
- Theme color roles to implement [S names]: Background, Foreground, Chrome (status and app bar), Subtle, ContrastBackground, ContrastForeground, Accent, Disabled, Semitransparent. Exact dark/light hex values: **[M]** from reference captures (Microsoft's pages give names only). Dark background is black-based; guidance says avoid pure #000000 or #FFFFFF as a *tile* background [S].
- Respect user theme and accent changes everywhere, with adequate contrast in every combination [S].

### 4.5 Start screen and tiles
- Tile templates [S]: Flip, Iconic, Cycle. Sizes: Small, Medium, Wide. All tiles start Medium and must be resizable to Small; Wide is optional [S].
- Geometry (relationships; **[M]** pixel values from captures): Medium = 2x2 small cells, Wide = 4x2 small cells, gaps between tiles are 12 units [R]. WP 8.0 had 4 small cells across; WP 8.1 added a 6-cell mode on large screens [R]. Prototype both on the 1080-wide phone and pick one.
- Rules [S]: no rounded corners, no 3D; Flip and Cycle tiles show the theme color through transparent logo space; Iconic tiles may use a brand color; no loud colors, ads, relative timestamps, or urgent real-time info; the Count badge exists on all tiles; wide tile only for content updated at least weekly.
- Behaviors to implement [R, verify against captures]: staggered random live-tile flips, press-tilt, long-press to enter edit mode (tiles shrink slightly, unpin button, resize arrow), drag to reorder, an arrow button at the right edge of the Start screen that goes to All Apps.
- **Start backgrounds (hybrid):** (1) plain accent color, which must look good on its own with the 8.1 spacing [V]; (2) a full-size photo behind the tiles [S], scrolling with parallax as in 8.1 [R]. **Optional, off by default (first seen in build 10080, later than the human's ideal):** (3) a tile transparency slider [S]; (4) a palette wider than the 20 accents above [S], exact extra colors [M]. Test the two v1 backgrounds with several accents.
- Tile spacing is the 8.1 value, not Windows 10 Mobile's tighter one [V]. Make the gap a single token so the human can compare variants side by side during Phase 2.
- All Apps list [R]: alphabetical, letter group headers, tap a letter for a jump grid, app icon as an accent-colored square with a white glyph, search button.
- Names on tiles are lowercase [R, verify].

### 4.6 Pivot and Panorama [S]
- Pivot: at least two pages. Panorama: no more than five sections; portrait only; wraps from the last section back to the first; do not nest a Pivot in a Panorama or the reverse; no panning or scrolling controls (like a map) inside a section.
- Panorama layers move at different speeds: the title slower than the top content layer, the background slowest; sections move 1:1 with the finger. Title is not animated in size and not dependent on the background. Background image 480 to 1024 wide by 800 tall, dark, low contrast. Restore the last viewed section on return.
- App Bar: set to Minimized on a panorama; common actions (refresh, search, settings) go in the App Bar; its options may change with the panorama pane [S]. App Bar height: **[M]**.

### 4.7 Motion
- **App launch and exit (the signature motion) [V]:** tapping a tile flips the *other* tiles away in a pattern that depends on where the tapped tile sits on screen, then the app appears at that tile's position; leaving the app flips the tiles back the same way, relative to that app's tile. No zoom-to-center and no splash-screen detour. This needs a launch-transition layer in the launcher that knows the tapped tile's bounds, and in Layer B a framework-level hook so it applies to every app. The exact flip pattern, rotation axis, stagger, durations, and easing are **[M]**: derive them from the reference screen recordings and the open-source toolkit, then record them in the spec. Treat this as the highest-priority motion to get right.
- Page transitions [S]: **Turnstile** between contextually different areas, **Swivel** for partial and transient UI, **Slide** for sets of options with no forward navigation, **Tilt** for pressed controls and list items. No color change for touch feedback [S].
- Exact durations, easing, and rotation angles: **do not guess.** Read the open-source Windows Phone Toolkit transition source (Ms-PL license) and record the values in the spec [R that it exists and is Ms-PL; verify]. If unavailable, request a reference screen recording from the human and time it frame by frame.
- Progress indicators: determinate and indeterminate, the dotted-line style across the top [R].

### 4.8 System chrome (Layer B or in-app approximations)
- Status bar/system tray, lock screen (large clock, date, notification counters, swipe up to unlock), Action Center (swipe down; **hybrid**: a collapsed row of quick-action tiles that expands to up to three rows [S]; notifications list with **interactive notifications**, meaning dismiss an alarm and **reply inline by text or voice** without opening the app [S]; clear all), toast notifications, message dialogs, volume overlay, and the three-button bar (Back, Start, Search). Build the Start glyph as an **original** shape, not the Windows logo. Details **[M]** from captures.

### 4.9 Keyboard
- Flat dark keys, lowercase key labels, suggestion row above keys, key press popups, emoji and number layers. Built as an IME in Phase 6. Details **[M]**.
- Hybrid additions [S]: a virtual cursor ("nubbin") for moving through text; period, comma, and emoji keys on the first page; press-and-hold on the &123 key to switch language (with an option to replace the emoji key with the language switch); live speech-to-text dictation with automatic punctuation.

### 4.10 Settings, dialogs, controls
- Settings is a pivot ("system", "applications") with lowercase titles; toggles show an On/Off word next to the switch [R, verify]; list pickers are full-screen lists; dialogs are full-width message boxes with text buttons. Build every control in the component library before building screens.

### 4.11 Sound and haptics
- Original ringtones, notification sounds, keypad clicks, boot sound. Do not use Microsoft's. Haptics: short light taps on touch-down for keyboard and tiles; tune on-device.

### 4.12 Tall-screen adaptation
- 20:9 gives roughly 266 extra units of height at fit-width scaling (2400 / 2.25 = 1066 units tall versus WP's 800) [derived]. Options to test: more tile rows (preferred), or larger top/bottom breathing space. Record the choice in `docs/DECISIONS.md`.

---

## 5. Legal and branding
- Avoid the name "Metro" in the product. Microsoft itself dropped the word, reportedly after a naming dispute [R]. Use neutral terms ("tiles", "flat design").
- No Segoe fonts, Windows Phone icons, logos, wallpapers, sounds, or screenshots in the shipped product. Original icons and wallpapers only. Reference screenshots are for private fidelity checks, not redistribution.
- Code reuse: Sidekit is MIT (keep the copyright and license notice with any copied code; it is by Harlen Postill). Windows Phone Toolkit is Ms-PL (if any code is ported, keep its notice). Record in `docs/LICENSES.md`.
- This is not legal advice. Public release of a close visual clone may carry risk; keep a private-use default and ask the human before publishing.

---

## 6. Architecture (Layer A)

Language: Kotlin. UI: Jetpack Compose with a custom component library (confirm in Phase 0; drop to custom Views where Compose animation limits block exact transitions).

Gradle modules:
- `:design` - tokens (accents, themes, type scale, units), components (Tile, LiveTile, Pivot, Panorama, AppBar, ListItem, Toggle, Dialog, Toast, ProgressDots), transitions, grid debug overlay.
- `:launcher` - Start, All Apps, edit mode, live tile engine.
- `:a11y-engine` - accessibility service, node reader, action dispatch (adapted from Sideport).
- `:ui-model` - immutable node tree and screen model.
- `:interpreter` - generic rules and the recipe engine.
- `:recipes` - JSON recipes for specific apps (assets, plus user-loadable folder).
- `:bridge` - notification and media-session fast path.
- `:apps-*` - first-party apps (Phase 4).
- `:ime` - Metro keyboard (Phase 6).
- `:app` - wiring, onboarding, settings.

### 6.1 Reuse from Sideport (MIT) [S: our analysis]
Decide in Phase 0: fork its logic (faster, keep the MIT notice) or rewrite from the analysis (cleaner). Parts worth reusing or reproducing:
- `NodeReader`/`UiNode`: copies the live accessibility tree into an immutable model on a worker thread; skips invisible nodes; caps at 700 nodes and depth 48; keeps live-node handles so actions can be sent back; same view keeps the same handle across reads so unchanged screens cause no redraw.
- `ListStitcher`: apps only expose on-screen rows, so scroll the real app and merge each window of rows into one long list by aligning on shared row keys; scroll back to a row that has left the screen before tapping it.
- Recipes: JSON per app (package, optional activity name, `whenPresent`, title, hide, list, item title and secondary, actions, options, priority) using selectors like `id:send`, `text~:allow`, `desc:More options`, `class:EditText`. App-specific beats global. Loadable from the phone without a rebuild.
- Inspector: an in-app "export this screen's node tree as JSON" button, so recipes are written from real screens.
- Overlay: a full-screen accessibility overlay window (`TYPE_ACCESSIBILITY_OVERLAY`), opaque, not focusable until a text field is on screen; the real app stays running underneath. Idle service subscribes to no events.
- Bridge: read chats from notifications (they carry inline reply actions) and media from media sessions, so messaging and music work without reading the app's screen.
- Per-app Projected or Original mode with a small button to switch back (games, maps, camera).

### 6.2 What must differ for Metro
- Sideport's screen model has at most 2 actions plus an Options key and turns bottom-nav tabs into options. Tiles needs **Pivot headers from tabs**, an **App Bar** (icon buttons with labels on expand), and a **page title/section** structure. Redesign the model output slots: `title`, `pivot[]`, `appBar{buttons, menuItems}`, `content[]`.
- Their redraw latency is about 200 ms (180 ms minimum gap between reads). Set our target at 200 ms for v1, measure, then improve.
- Add handling for apps that block or expose nothing: detect an empty or unlabelled tree and fall back to Original mode automatically.

### 6.3 Data flow
1. Accessibility events (throttled, not debounced) trigger a read on a worker thread.
2. Reader snapshots the top application window into the node model.
3. Interpreter applies the matching recipe, else generic rules, producing the Metro screen model.
4. Compose renders it in the overlay with Metro components.
5. A tap resolves to the latest read's row key, then `performAction` (click, long-click, set text, scroll) on the live node; Back and Home use global actions.

---

## 7. Phases, tasks, acceptance criteria

### Phase 0 - Setup, safety, and measurements
- Confirm with the human: the hybrid target (settled: earliest previews, builds 9941 to 10051, with the 8.1 skin; see section 1.1), dark default, daily-driver vs project, banking/UPI needs, the app list.
- Back up the phone. Obtain official stock firmware or restore tooling for the CMF Phone 1 and verify its source; a mirrored fastboot ROM exists on SourceForge, but treat unofficial mirrors with suspicion and prefer Nothing's own tools. Write `docs/RECOVERY.md` **before** any unlock.
- Measure the device [M]: `wm size`, `wm density`, refresh rate, Android build and security patch, current Nothing OS version.
- Verify Android restrictions on sideloaded accessibility services for this Android version (restricted-settings flow, accessibility-tool declaration) and document onboarding steps. Target: Android 16 now (the phone's stock version), with Android 17 compatibility checked later (see section 2).
- Stock Android 17 for the CMF Phone 1: checked, it will not happen (see section 2). Nothing to do except note it in `docs/DECISIONS.md`.
- Request reference captures from the human (section 9.1).
- Repo skeleton, CI, `docs/`.
- Decision: fork Sideport logic or rewrite.
- **Banking tolerance test (do this first, before building anything):** the human enables any existing third-party accessibility service and opens each banking and UPI app, then repeats with a different default launcher and with an app that draws overlays. Record which apps complain, block, or log out. This decides whether the re-rendering approach is safe for those apps, and which need a per-app exclusion. **FamApp (FamPay) is the must-work app**; test it first and in every combination (service on or off, default launcher changed or not, overlay drawn or not). The human reports that UPI apps in general work on the phone today; the aim is that they still do afterwards. I found no public information on how FamApp reacts to accessibility services, so treat it as unknown until tested. Every later phase repeats a short version of this test before the service is enabled for daily use.
- Set up the emulator environment (section 2.2): check the host can run it with hardware acceleration, create an Android 16 emulator profile that matches the phone's measured screen, and write a script that boots it, installs the app, and captures a screenshot, so every later phase can be checked without the phone.
- Acceptance: skeleton builds and installs on the phone; measurements and recovery doc written; human has reviewed `docs/DESIGN_SPEC.md` skeleton.

### Phase 1 - Design system and fidelity harness
- Implement tokens, components, transitions, grid overlay, and a component catalog screen.
- Build the fidelity harness (section 9.2) *now*, so every later phase is measured. Take the golden screenshots on the emulator profile (section 2.2), so they are repeatable; compare against the phone for the final check.
- Acceptance: catalog matches reference captures within tolerances; grid overlay lines up with MetroGridHelper rules (24 padding, 25-unit squares, 12 spacing); animation timings logged.

### Phase 1.5 - ROM base and bring-up (NOT in the default path; skip unless the human chooses the alternative in section 2.1)
- Follow section 8.1 (pick the base, Android 17 first), 8.2 (bring-up sequence), and 8.3 (checklist), but stop at an **unmodified, working base**. No Tiles changes go into the ROM yet.
- Write `docs/RECOVERY.md` and have the human confirm they can restore the phone before the unlock.
- Acceptance: the unmodified base passes the bring-up checklist, including VoLTE on the human's carrier; the human has tested their must-have apps (UPI, banking) and decided whether the phone can stay a daily driver. If not, fall back to stock Android 16 for Layer A.

### Phase 2 - Start screen and launcher
- Start with live tiles, resize, reorder, edit mode, accent picker, All Apps list with letter jump, set as default home app.
- Backgrounds: solid color and photo with parallax; 8.1 tile spacing as one token. (Transparency slider and wider palette are optional extras, not part of this phase's acceptance.)
- **Tile-position-aware launch and exit animation** (section 4.7), built as a reusable transition layer, with a debug view that shows the tapped tile's bounds and the per-tile delay.
- Acceptance: usable as daily launcher for 3 days; 60 fps minimum (120 Hz target) in profiling; tile layout survives reboot; fidelity score meets target for Start and All Apps.

### Phase 3 - Accessibility engine
- Service, reader, model, interpreter, action dispatch, overlay, inspector, ListStitcher, recipes loader.
- Acceptance: operate Settings and one simple third-party app entirely through the overlay; latency measured and reported.

### Phase 4 - First-party apps (native, no scraping)
Priority: Phone and People hub, Messaging (SMS), Settings (system/applications pivots), Camera and Photos, Calendar, Alarms and Clock, Calculator, Wallet-like notes, Music, a Maps handoff. Base logic on AOSP apps where possible; give each a Panorama or Pivot UI per the spec.
- Hybrid capabilities, all in 8.1 chrome: Messaging with a voice-call button in the app bar; a combined Mail and Calendar app with a toggle and customizable swipe gestures on mail; Photos that shows local photos (and cloud photos if the human wants an account); Music in the 8.1 style (swipe-between-songs on Now Playing is an optional extra); Settings reorganized into the denser layout inside the pivot chrome.
- Each app gets a "feels like one OS" check: same title style, same app bar, same transitions as every other app [V].
- Acceptance per app: its 5 core tasks work; fidelity check passes.

### Phase 5 - Third-party re-render
- Order: (1) Bridge for messaging and music; (2) recipes for the human's top 5 to 10 apps; (3) generic Metro template for everything else; (4) automatic fallback to Original mode.
- Banking and UPI: test with the service enabled before promising anything. Some banking apps refuse to run when an unrecognized accessibility service is active. Keep a per-app exclusion list, and never try to bypass secure windows.
- **Payment-safe mode.** An app can see that an accessibility service is enabled even when it is idle, so excluding an app from re-rendering is not enough for apps that refuse to run with any such service on. For those, add a launcher tile or toggle that turns the engine off before the app opens (an accessibility service can disable itself [R, verify `disableSelf()`]), and turns it back on afterwards. Turning it back on needs either a trip through Settings or a one-time adb grant of `WRITE_SECURE_SETTINGS` [R, verify], which does not need root. This is an honest on/off switch, not a way to hide the service. FamApp is the first app to test it with.
- Acceptance: for each supported app, 5 common tasks work end to end; clean fallback elsewhere.

### Phase 6 - Metro keyboard (IME)
- Flat keyboard, suggestion row, layers, haptics, language support the human needs, user dictionary stored locally.
- Virtual-cursor nubbin, punctuation and emoji on the first page, press-and-hold language switch on the &123 key, and dictation with automatic punctuation (evaluate on-device speech recognition options and their license and privacy implications first).
- Acceptance: a day of normal typing without losing text; latency acceptable.

### Phase 7 - Layer A polish and decision gate
- In-launcher Action Center approximation using the notification listener: collapsed and expanded quick-action rows (up to three), interactive notifications with inline reply through the reply action that messaging notifications already carry, clear all.
- In-launcher app switcher: grid layout, up to 15 recent apps, landscape, opened by a long press on our Back control (Layer A can only approximate this; the real gesture is Layer B).
- Settings, crash and battery profiling, onboarding, backup/restore of tile layout.
- Write `docs/LAYER_B_GO_NO_GO.md`: what Layer A cannot do, ROM benefits, risks (section 8), estimated effort, **and the camera question**: does the stock Nothing camera (or an acceptable replacement) work on the candidate ROM? The human has no second phone and will not accept a replacement camera app, so the only passing result is Nothing's own camera app working on the ROM; the way to find out is the reversible trial in section 8.0. **Human decides.** Default answer if the stock camera does not work on the ROM: no-go, restore stock, and stay on Layer A.

### Phase 8 - Layer B: custom ROM for `tetris` (only if go)
See section 8.

### Phase 9 - Final fidelity audit and release hardening
- Full side-by-side comparison, fix list, battery and heat check, long-run stability, documentation, license audit. Private-use build first.

---

## 8. Layer B details for the CMF Phone 1

Prerequisites: a Linux build machine (assume 32 GB RAM or more, 300+ GB free disk), ccache, a recovery plan tested on paper, a spare phone if this is a daily driver, and the human's explicit approval for each destructive step.

### 8.0 ROM trial protocol (reversible experiment on the primary phone)

Purpose: answer one question, "does the stock Nothing camera work on a candidate ROM?", without committing to the ROM. Only run this after the human approves, and only after Layer A is working well enough that a ROM is worth the risk.

Before flashing anything:
1. Verify an **official stock firmware** package and restore procedure for the CMF Phone 1 exists, and do a dry run of every step except the flash. Unofficial mirrors are not enough on their own.
2. Full backup of everything the human cares about (photos, chats, authenticator and 2FA apps, UPI setup). Flashing a different ROM normally wipes user data [R]; the backup must be copied off the phone and checked.
3. The bootloader is already unlocked (human-reported), so the unlock is not a new cost. Research and record (do not assume): the phone's current DRM level (Widevine) and whether a ROM would change it; warranty terms; and, most important, **test the human's banking and UPI apps on the ROM.** They work today on unlocked stock; a different ROM changes the build identity and device certification, which these apps may check, and the result is unknown until tested. If they fail, restore stock.
4. Know the brick risk: MediaTek phones are usually recoverable with the vendor flashing tools, but this is not guaranteed. The human accepts that risk in writing in `docs/RECOVERY.md`.

Trial: flash the unmodified candidate base (8.1, 8.2), then test the camera first, before anything else. Test Nothing's own camera app specifically (it is not in /e/OS builds; whether the other ROMs ship it, or whether it can be installed with its vendor libraries, is **unknown**). Judge photo quality, night mode, video, and all lenses against the stock phone, using the same scenes. **If the stock camera does not work properly, restore stock firmware immediately and record the result.** Only if it passes do the remaining bring-up checks (8.3) and then the integration work (8.4).

### 8.1 Choose the base (decision doc, `docs/ROM_BASE.md`)
LineageOS does not officially support `tetris`, so do **not** assume "start from LineageOS." Evaluate:
1. Fork a community ROM that already boots `tetris` (VoltageOS, Evolution X, or BlissRoms): fastest to a booting system; depends on one maintainer's trees and release cadence. Their pages do not link the device trees, so the agent must find the maintainers' repositories and check licenses and recency.
2. Build AOSP or LineageOS with community device, vendor, and kernel trees (for example the ones /e/OS uses; /e/ publishes a `tetris` kernel device tree on its GitLab): more control; more integration work.
3. Use Nothing's published sources (NothingOSS org) if complete enough for the target Android version.
**Android version rule (set by the human): try Android 17 first, use Android 16 if 17 is not workable.** Choose the base whose device, vendor, and kernel trees are current for the version. An Android 17 base is acceptable only if the *unmodified* build passes the whole bring-up checklist in 8.3 (calls and VoLTE, data, camera, fingerprint, sensors, charging, and so on). If it fails on anything that cannot be fixed with reasonable effort, switch to an Android 16 base and record why. Also record the maintainers' contact points, the exact commit of every tree used, and which Android 16 and 17 bases were considered.

### 8.2 Bring-up sequence (human approves each flash)
1. Take a full backup; confirm recovery tooling works; read the community ROM's own install notes.
2. Unlock the bootloader (wipes data). Research A/B slots, vbmeta/AVB, and what to flash before doing it.
3. Build or download an **unmodified** base ROM, flash it, and run the bring-up checklist (8.3). Do not change anything until the unmodified build passes.
4. Only then add our changes, one at a time.

### 8.3 Bring-up checklist (India-relevant)
Calls and SMS, mobile data, **VoLTE and VoWiFi on the human's carrier (Jio/Airtel etc.)**, Wi-Fi, Bluetooth, GPS, NFC, camera (all lenses, video, **and whether the stock Nothing camera app and its image processing work at all; if not, the human must explicitly accept the loss or the base is rejected**), fingerprint or face unlock, audio and speaker, sensors, charging, 120 Hz display, haptics, microSD, USB-C, reboot and sleep stability. Anything broken on the base stays broken.

### 8.4 Integration tasks, in order
Develop and test items 2 to 9 on an AOSP virtual device first (section 2.2), on the same branch as the chosen ROM base. Only afterwards port the patch series onto the device base and flash it, under the 8.0 protocol.
1. Preinstall Tiles launcher, accessibility engine, and IME as system apps (privapp-permissions, default-permission grants, preset default home and IME roles); remove accessibility onboarding friction.
2. Fonts: replace the system fonts with Selawik; disable dynamic Material color.
3. Framework resources and overlays: accent system, flat widget styles, system dialogs, ripple replaced by tilt.
4. Status bar, notification shade as the hybrid Action Center (collapsed and three-row expanded quick actions, interactive notifications with inline reply), lock screen, and recents as a grid app switcher opened by long-pressing Back (up to 15 apps, landscape).
5. Navigation bar: Back, Start, Search buttons with an original Start glyph.
6. Framework window transitions: turnstile and swivel for activity open/close so every app gets them.
7. Settings app restyle (or ship our own Settings as the default).
8. Boot animation, wallpapers, sounds (all original).
9. Optional: render third-party apps on a secondary virtual display and show only the Metro view (needs system privileges).
10. Keep all changes as a clean patch series on top of the base so rebasing onto new releases is realistic; write the rebase procedure.

### 8.5 Risks specific to this phone
- The bootloader is already unlocked and banking apps work on stock, so the new risk is the ROM itself: an uncertified build and different device identity can make Google Pay, banking, and some UPI apps fail or demand re-verification. Test before relying on the phone daily.
- Not lockable with some ROMs (per /e/), so security posture changes permanently. Tell the human plainly.
- MediaTek vendor blobs and a GKI 6.1 kernel with MediaTek BSP: new Android versions can break camera, modem, or sensors; the community maintainer is a single point of failure.
- Android 17 specifically: the stock firmware and Nothing's published kernel source are from the Android 14 to 16 era, so an Android 17 build may be running older vendor blobs or kernel pieces under a newer framework. Treat any Android 17 oddity (camera, modem, sleep or battery drain) as a reason to test the Android 16 base before assuming our code is at fault.
- OTA updates from Nothing stop working on a custom ROM; updates come from the ROM maintainer or our own builds.
- Warranty and legal terms of unlocking: tell the human to check.

---

## 9. Fidelity QA

### 9.1 Reference pack (the human supplies)
Two sets, labelled by version, so the agent never mixes looks:
- **Set A, the skin:** about 25 screenshots from a real Windows Phone 8.1 (or a clearly labelled emulator).
- **Set B, the added capabilities:** screenshots and recordings from the **earliest** Windows 10 technical preview builds only (build 9941 and build 10051, the ones closest to 8.1; do not use the later builds), covering the background image behind Start, the redesigned Action Center with interactive notifications and three quick-action rows, Settings, keyboard with the nubbin cursor, app switcher grid, and the refreshed Messaging, People, Mail, Calendar, and Photos. Used for *what* features do, not for how they are styled.
- Plus, for the signature motion, **screen recordings of 8.1 opening and closing apps from tiles in several positions** (top-left, bottom-right, wide tile, small tile). The flip pattern depends on the tapped tile's position, so one recording is not enough.

Set A list: Start (dark and light, 3 accents), Start edit mode, All Apps, jump grid, lock screen, Action Center, notification toast, Settings (both pivots), People hub, Messaging thread, Phone dialer, Photos hub, Music, calendar, keyboard (letters, symbols), message dialog, progress dots, app bar expanded. Plus screen recordings of: Start entrance animation, tile flips, opening an app (turnstile), going back, pivot swipe, panorama parallax, tile edit mode, Action Center pull.

### 9.2 Harness
- Golden screenshots of every screen at fixed state in CI, compared against the reference pack through a side-by-side and overlay viewer (the human reviews; no auto-pass on subjective fidelity).
- Debug overlays: Metro grid (24/12/25), safe margins, touch-target size check against the mm rules.
- Motion log: record each transition's duration and easing and diff against values in `docs/DESIGN_SPEC.md`.
- Lint rules: page titles lowercase, section titles uppercase, no rounded corners on tiles, no pure black or white tile backgrounds, minimum 15pt text.
- Scorecard per screen in `docs/FIDELITY.md`: layout, type, color, motion, interaction (0-3 each). Phase gates require a minimum score agreed with the human.

### 9.3 General testing
- Unit tests for the interpreter using recorded node-tree fixtures (anonymized, no real messages or accounts).
- Manual per-app checklists in `docs/TEST_CHECKLIST.md`.
- Battery and thermal check over 24 hours of mixed use.

---

## 10. Improvements added in this version
1. Single reference version and a numeric fidelity harness instead of "make it look like Metro."
2. Fit-width unit scaling (480 units) so proportions are exact on a 1080-wide screen, with a tall-screen strategy.
3. Official Microsoft numbers (grid, margins, type scale, accent list, touch rules, transitions) pulled in, tagged by confidence, with a path to get the rest from the open-source toolkit and reference captures.
4. Notification and media-session Bridge so chat and music apps work before any screen scraping.
5. JSON recipes plus an on-device inspector so adding an app is a data change, not a rebuild.
6. ListStitcher-style scrolling aggregation and key-based row resolution (fixes tapping rows that scrolled away).
7. Layer A first on stock Nothing OS; ROM work gated behind a go/no-go and a recovery plan.
8. Dark theme default (AMOLED battery saving).
9. India-specific checks: VoLTE/VoWiFi on the human's carrier, UPI and banking behavior with accessibility services and unlocked bootloaders.
10. Original asset pipeline (icons, sounds, wallpapers, boot animation) to avoid Microsoft assets.
11. A written hybrid rule ("Windows 10's capabilities, wearing Windows Phone 8.1's skin") with keep, take, and reject tables, taken from the human's own comparison and from coverage of the preview builds.
12. The signature tile-position-aware launch and exit animation is treated as a first-class, tested component, not a polish item, because the human singled it out as what 10 Mobile got wrong.

---

## 11. Risks
- Apps that expose no accessibility data: automatic fallback to Original mode.
- Lag or desync between the real app and the Metro view: throttled reads, partial updates, a visible reload action.
- App updates break recipes: prefer stable view IDs, version recipes, keep fixtures.
- Banking apps detecting accessibility services: per-app exclusions.
- Platform changes to accessibility rules across Android versions: pin the target and test on update.
- Scope creep: the app list in Phase 5 is the scope.
- Legal: section 5.

---

## 12. Questions for the human (ask in Phase 0)
1. Settled: the ideal is the earliest previews (build 9941 as the anchor, build 10051 as the limit), with the 8.1 skin. Still open: in your video, what did you mean by "more spacing ... you can expand those" on Windows 10 Mobile (more columns, bigger tiles, or something else)? Also, should the optional extras from later builds (transparency slider, wider palette) stay off for good, or be added at the end?
2. Daily driver or experiment? Do you rely on UPI/banking apps on this phone?
3. Your carrier (for VoLTE/VoWiFi checks) and the Android version currently on the phone.
4. Your top 5 to 10 apps.
5. Tile grid preference: 4 small cells across (8.0) or 6 (8.1 large-screen mode)?
6. Can you supply the reference pack in section 9.1?
7. Private use only, or a public release later?
8. Fork Sideport's logic (MIT) or rewrite?
9. Settled: stay on stock Nothing OS to keep the stock camera (section 2.1); no replacement camera app is acceptable; there is no second phone; experimenting on the primary phone is fine (covers Layer A, not unlocking). Banking: the human relies on banking apps, which work today with the bootloader unlocked and no root; never root (section 0). Settled: UPI apps in general work today, and FamApp is the must-work app. Still open: any bank apps besides FamApp that must keep working? Some refuse to run while an accessibility service is enabled, so the plan starts with a tolerance test (Phase 0) and adds per-app exclusions.
10. Which computer will do the building (operating system, CPU, RAM, free disk)? The Android Studio emulator is the easy part [R: runs on Windows, macOS and Linux]; Cuttlefish and AOSP builds are Linux-first, and AOSP builds want a lot of RAM and disk [R: about 32 GB RAM and 300 GB or more of disk]. If the computer cannot do the heavy part, we can limit the plan to Layer A and the emulator.

---

## 13. Definition of done
- **Layer A:** installs on stock Nothing OS; Start and All Apps match the reference within agreed scores; first-party apps cover the daily basics; the top apps work through Metro view with clean fallback; Metro keyboard works; docs for build, install, and enabling services; all licenses recorded.
- **Layer B (if approved):** unmodified base passes the bring-up checklist; lock screen, status bar, shade, navigation bar, fonts, and framework transitions match the reference; changes are a rebasable patch series; recovery documented and tested.

---

## Appendix A - Sources (read while writing this plan)
- e Foundation, CMF Phone 1 (tetris): https://doc.e.foundation/devices/tetris
- e Foundation install procedure: https://doc.e.foundation/devices/tetris/install
- Custom ROM list for tetris: https://thecustomrom.com/devices/nothing/tetris
- VoltageOS for tetris: https://thecustomrom.com/roms/voltageos/tetris
- Kernel source mirror (unofficial account): https://gitea.com/Krtonia/kernel_nothing_tetris
- Nothing GitHub org (check for authoritative sources): https://github.com/NothingOSS
- GSMArena, CMF Phone 1 Android 16 / Nothing OS 4.0: https://www.gsmarena.com/cmf_phone_1_cmf_phone_2_pro_android_16_nothing_os_4_stable_update-news-70868.php
- Microsoft, UX/UI guidelines for Windows Phone 8 (archive): https://learn.microsoft.com/en-us/archive/blogs/africaapps/uxui-guidelines-for-windows-phone-8
- Microsoft, Panorama control design guidelines: https://learn.microsoft.com/en-us/previous-versions/windows/apps/hh202912(v=vs.105)
- Microsoft, Tile design guidelines: https://learn.microsoft.com/en-us/previous-versions/windows/apps/jj662929(v=vs.105)
- Microsoft, Theme resources for Windows Phone (font names and sizes): https://learn.microsoft.com/fr-fr/previous-versions/windows/apps/ff769552(v=vs.105)
- Accent color list used in Windows Phone 8: https://kodyaz.com/windows-phone-8/accent-color-list-used-in-windows-phone-8.aspx
- Sidekit repository (MIT): https://github.com/HarlenPostill/Sidekit
- Neowin, what's new in the first Windows 10 technical preview for phones: https://www.neowin.net/news/what039s-new-in-the-first-windows-10-technical-preview-for-phones/
- TechCrunch, hands-on with the first Windows 10 phone preview: https://techcrunch.com/2015/02/12/hands-on-with-the-windows-10-technical-preview-for-phones/
- Windows Central, what's new in build 10051 for phones: https://www.windowscentral.com/here-what-new-windows-10-technical-preview-phones
- Neowin, what's new in Windows 10 Mobile build 10080: https://www.neowin.net/news/here039s-what039s-new-in-windows-10-mobile-build-10080/
- Wikipedia, Windows 10 Mobile version history (not read in full; use to map build numbers to features): https://en.wikipedia.org/wiki/Windows_10_Mobile_version_history
- Reference video transcript supplied by the human (the 8.1 versus Windows 10 Mobile comparison), used for the [V] items
