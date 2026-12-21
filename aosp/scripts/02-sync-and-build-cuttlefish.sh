#!/usr/bin/env bash
set -euo pipefail

# Step 2: Sync unmodified Android 16 AOSP baseline and build Cuttlefish x86_64 target.
# Override env vars if desired:
#   AOSP_ROOT=~/aosp AOSP_BRANCH=android-16.0.0_r1 ./02-sync-and-build-cuttlefish.sh
#
# NOTE: Verify the exact active Android 16 branch/tag before syncing:
#   git ls-remote --heads https://android.googlesource.com/platform/manifest | grep -E 'android-16|latest'

AOSP_ROOT="${AOSP_ROOT:-$HOME/aosp}"
AOSP_BRANCH="${AOSP_BRANCH:-android-latest-release}"
TARGET="${TARGET:-aosp_cf_x86_64_only_phone-trunk_staging-userdebug}"
JOBS="${JOBS:-$(nproc)}"

mkdir -p "$AOSP_ROOT"
cd "$AOSP_ROOT"

if [ ! -d ".repo" ]; then
  echo "=== Initializing AOSP manifest: $AOSP_BRANCH ==="
  echo "Tip: check available Android 16 tags with:"
  echo "  git ls-remote --heads https://android.googlesource.com/platform/manifest | grep android-16 | tail -n 10"
  repo init --partial-clone -b "$AOSP_BRANCH" -u https://android.googlesource.com/platform/manifest
fi

echo "=== Syncing AOSP (this takes a while on first run) ==="
repo sync -c -j"$(nproc --ignore=2 2>/dev/null || echo 4)" --no-tags --no-clone-bundle

echo "=== Building unmodified Cuttlefish baseline: $TARGET ==="
set +u
source build/envsetup.sh
lunch "$TARGET"
set -u

export USE_CCACHE=1
export CCACHE_EXEC=/usr/bin/ccache
m -j"$JOBS"

echo "=== Unmodified baseline built! Next: ./03-apply-patches.sh or ./04-run-cuttlefish.sh ==="
