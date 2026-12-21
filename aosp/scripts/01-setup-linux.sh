#!/usr/bin/env bash
set -euo pipefail

# Step 1 on rented Ubuntu 24.04/22.04 x86_64 Linux build machine.
# Installs AOSP build dependencies, repo tool, ccache, and checks RAM/disk/KVM.

echo "=== Host check ==="
uname -a
nproc
free -h
df -h /
if [ -e /dev/kvm ]; then
  echo "OK: /dev/kvm available (Cuttlefish acceleration supported)"
else
  echo "WARNING: /dev/kvm NOT found (Cuttlefish will be unavailable or very slow)"
fi

echo "=== Installing Ubuntu packages for AOSP ==="
sudo apt-get update
sudo apt-get install -y \
  git-core gnupg flex bison build-essential zip curl zlib1g-dev \
  libc6-dev-i386 x11proto-core-dev libx11-dev lib32z1-dev libgl1-mesa-dev \
  libxml2-utils xsltproc unzip fontconfig python3 python-is-python3 \
  ccache rsync bc lzop libssl-dev libncurses-dev jq

echo "=== Installing repo CLI ==="
mkdir -p "$HOME/.local/bin"
curl -sL https://storage.googleapis.com/git-repo-downloads/repo -o "$HOME/.local/bin/repo"
chmod a+x "$HOME/.local/bin/repo"
export PATH="$HOME/.local/bin:$PATH"
grep -q '.local/bin' "$HOME/.bashrc" || echo 'export PATH="$HOME/.local/bin:$PATH"' >> "$HOME/.bashrc"

echo "=== Configuring ccache (100 GB) ==="
export USE_CCACHE=1
export CCACHE_EXEC=/usr/bin/ccache
ccache -M 100G || true
grep -q 'USE_CCACHE' "$HOME/.bashrc" || cat >> "$HOME/.bashrc" <<'EOF'
export USE_CCACHE=1
export CCACHE_EXEC=/usr/bin/ccache
EOF

echo "=== Done! Next: run ./02-sync-and-build-cuttlefish.sh ==="
