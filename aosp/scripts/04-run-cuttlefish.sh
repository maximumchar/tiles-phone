#!/usr/bin/env bash
set -euo pipefail

# Step 4: Launch Cuttlefish matching CMF Phone 1 screen dimensions (1080×2400 @ 420 dpi).
# On your Mac, connect with:
#   ssh -L 8443:localhost:8443 user@YOUR_SERVER_IP
# Then open https://localhost:8443 in Chrome/Safari!

AOSP_ROOT="${AOSP_ROOT:-$HOME/aosp}"
cd "$AOSP_ROOT"

if [ ! -e /dev/kvm ]; then
  echo "ERROR: /dev/kvm not present on this host." >&2
  exit 1
fi

# Ensure Cuttlefish host packages are active if built in-tree
if [ -z "${ANDROID_HOST_OUT:-}" ]; then
  echo "Tip: source build/envsetup.sh && lunch <target> before running launch_cvd."
  exit 1
fi

launch_cvd \
  --display0=width=1080,height=2400,dpi=420,refresh_rate_hz=120 \
  --memory_mb=4096 \
  --cpus=4 \
  --daemon

echo "=== Cuttlefish launched! Open https://localhost:8443 via SSH tunnel ==="
adb devices -l
