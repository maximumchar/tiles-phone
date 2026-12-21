# Rooted Emulator Setup Guide (`system-mod/EMULATOR_ROOT_GUIDE.md`)

Your current `Medium_Phone_API_37.0` AVD uses the `google_apis_playstore` **`user` build** (`ro.debuggable=0`), which blocks Magisk/LSPosed/overlay root commands. To test **all system-wide WP 8.1 mods for `$0`** before ever touching your CMF Phone 1:

## 1. Install `cmdline-tools` + Rootable Android 16 (`google_apis`) Image
```bash
# Option A: via Homebrew (or Android Studio SDK Manager)
brew install --cask android-commandlinetools

# Accept licenses and install the debuggable Android 16 arm64 image
sdkmanager --licenses
sdkmanager "system-images;android-36;google_apis;arm64-v8a"

# Create a matching CMF Phone 1 profile (1080×2400 @ 420 dpi, 4 cores, 4 GB RAM)
avdmanager create avd \
  -n Tiles_API_36_Root \
  -k "system-images;android-36;google_apis;arm64-v8a" \
  -d "pixel_7"
```
*(After creating, bump `hw.lcd.width=1080`, `hw.lcd.height=2400`, `hw.lcd.density=420`, `hw.cpu.ncore=4`, `hw.ramSize=4096` in `~/.android/avd/Tiles_API_36_Root.avd/config.ini`.)*

## 2. Boot With Writable System & Root
```bash
~/Library/Android/sdk/emulator/emulator \
  -avd Tiles_API_36_Root -writable-system -no-snapshot-load -no-audio &
adb -s emulator-5554 root
adb -s emulator-5554 remount
```

## 3. Install & Enable All 3 Tiles System-Wide Artifacts
1. **RRO Framework Overlay** (`0dp` corners, WP 8.1 Cobalt accents, AMOLED black, `180/250/380 ms` timings):
   ```bash
   adb -s emulator-5554 install -r overlay-framework/build/outputs/apk/debug/overlay-framework-debug.apk
   adb -s emulator-5554 shell cmd overlay enable --user 0 com.tiles.overlay.framework
   ```
2. **System-Wide Selawik Font (`SIL OFL 1.1`):**
   - Flash `system-mod/tiles-selawik-font-v1.zip` in Magisk (after running `rootAVD` with Zygisk + LSPosed), **OR** push directly onto the writable emulator's `/system/fonts/`!
3. **LSPosed System Hooks** (zero-radius SystemUI chrome, WP 8.1 perspective Start button emblem, global `WindowManager` Turnstile swings across ALL apps):
   ```bash
   adb -s emulator-5554 install -r system-hooks/build/outputs/apk/debug/system-hooks-debug.apk
   ```
   Enable **Tiles System Hooks** in LSPosed → tick **System Framework (`android`)** & **System UI (`com.android.systemui`)** + any user apps for Turnstile transitions → reboot emulator!
4. **Tiles Launcher** (`app/build/outputs/apk/debug/app-debug.apk`):
   Set as default Home app inside the emulator!
