#!/usr/bin/env bash
set -euo pipefail

# Step 3: Apply Tiles AOSP patch series and copy vendor/tiles overlay into $AOSP_ROOT.
# Usage: AOSP_ROOT=~/aosp ./03-apply-patches.sh

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
AOSP_ROOT="${AOSP_ROOT:-$HOME/aosp}"
PATCH_ROOT="$REPO_ROOT/aosp/patches"
VENDOR_SRC="$REPO_ROOT/aosp/vendor/tiles"

if [ ! -d "$AOSP_ROOT/.repo" ]; then
  echo "ERROR: $AOSP_ROOT does not look like an AOSP checkout (.repo missing)" >&2
  exit 1
fi

echo "=== Copying vendor/tiles into $AOSP_ROOT/vendor/tiles ==="
mkdir -p "$AOSP_ROOT/vendor"
rsync -a --delete "$VENDOR_SRC/" "$AOSP_ROOT/vendor/tiles/"

echo "=== Checking for patches under $PATCH_ROOT ==="
if [ ! -d "$PATCH_ROOT" ]; then
  echo "No patches directory yet — skipping patch application."
  exit 0
fi

find "$PATCH_ROOT" -type f -name "*.patch" | sort | while read -r patch; do
  rel="${patch#$PATCH_ROOT/}"
  project_dir="$(dirname "$rel")"
  target="$AOSP_ROOT/$project_dir"
  if [ ! -d "$target/.git" ]; then
    echo "WARNING: skipping $rel (no git repo at $target)" >&2
    continue
  fi
  echo "Checking patch: $rel -> $project_dir"
  if git -C "$target" apply --reverse --check "$patch" 2>/dev/null; then
    echo "  Already applied, skipping."
  else
    git -C "$target" am --3way "$patch"
    echo "  Applied."
  fi
done

echo "=== Patch application complete ==="
