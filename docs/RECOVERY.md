# Device Recovery & Safety Notes (`docs/RECOVERY.md`)

> **CURRENT STATUS: NO FLASHING, NO UNLOCKING, NO ROOTING.**
> Layer A only installs/uninstalls regular APKs. The bootloader on this CMF Phone 1 (`00120647Y003635`) is **LOCKED** (verified 2026-12-21). This document exists for safety and for completeness before any future destructive step could ever be considered.

## 1. Verified Device Baseline (2026-12-21)
- Model: CMF Phone 1 (`A015`, codename `Tetris`, product `TetrisIND`)
- SoC / Hardware: MediaTek Dimensity 7300 (`mt6878`)
- OS: **Nothing OS 4.1**, **Android 16 (SDK 36)**
- Build Display ID: `B4.1-261028-1606`
- Build ID: `BP2A.250605.031.A3`
- Security Patch: `2026-11-01`
- Fingerprint: `Nothing/TetrisIND/Tetris:16/BP2A.250605.031.A3/2610281606:user/release-keys`
- Verified Boot State: **`green`**
- Flash Locked: **`1`** (LOCKED)
- VBMeta Device State: **`locked`**
- Active Slot: **`_b`** (A/B dynamic partitions)
- Encryption: **`encrypted`**
- Stock Camera: `com.nothing.camera` v`16.1.00.93.20` (`versionCode=161009320`)
- Original Default Launcher (at start of project): `bitpit.launcher/.ui.HomeActivity` (Niagara Launcher)
- Stock Launcher: `com.nothing.launcher/com.android.searchlauncher.SearchLauncher`
- Pre-existing Accessibility Service: `org.kde.kdeconnect_tp/org.kde.kdeconnect.KdeConnectAccessibilityService`

## 2. Layer A Rollback (Instant, Zero Data Loss)
If anything in our Layer A app misbehaves:
1. Restore default launcher:
   `adb shell cmd package set-home-activity bitpit.launcher/.ui.HomeActivity`
   *(or `com.nothing.launcher/com.android.searchlauncher.SearchLauncher` for stock).*
2. Turn off our accessibility service visibly in **Settings → Accessibility**, or reset via ADB (only after verifying exact component string):
   - Always keep KDE Connect's service intact unless the human explicitly asks to disable it.
3. Uninstall our app:
   `adb uninstall <our.package.name>`
4. Re-test FamApp (`com.fampay.in`) and UPI apps immediately if any payment issue occurred.

## 3. Future Layer B / Stock Firmware Restore Notes (NOT APPROVED — RESEARCH ONLY)
- Community fastboot restore packages exist via GitHub (`nothing_archive` by spike0en + `nothing_flasher` scripts using `payload_dumper_go`), and third-party mirrors list SP Flash Tool / Nothing Flash Tool packages.
- **Warning per plan §0 & §8.0:** Treat unofficial mirrors with suspicion. Before ANY bootloader unlock or flash, the human must:
  1. Verify an official/trusted matching stock Nothing OS 4.1 (`TetrisIND` / `B4.1-261028-1606` or newer) package exists.
  2. Back up all photos, chats, 2FA/authenticator apps, and UPI setup **off the phone** and verify the backup.
  3. Understand that **unlocking the bootloader wipes all user data** and some ROMs note the bootloader may not be relockable.
  4. Accept MediaTek brick risk explicitly in writing below.
  5. Note: A Windows PC is typically needed for MediaTek/Nothing Flash Tool packages if ever soft-bricked beyond fastboot.

## 4. Human Risk Acceptance (Layer B only — UNSIGNED)
- [ ] Not requested / not approved. Stay on Layer A with locked bootloader.
