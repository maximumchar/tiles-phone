# Renting a Linux Build Machine for Tiles AOSP (`aosp/RENT_VM_GUIDE.md`)

MacBook Air M5 (16 GB RAM, 67 GB free, macOS ARM64) cannot compile AOSP. Use a rented **Linux x86_64** machine for all ROM builds and **Cuttlefish** virtual-device testing.

## Required Specs
| Tier | vCPU | RAM | Disk (NVMe SSD) | OS | Notes |
| --- | --- | --- | --- | --- | --- |
| **Minimum** | 8–12 | **32 GB** (+32 GB swap) | **400 GB** | Ubuntu 24.04 LTS x86_64 | Works, slower first build (~3–5 hrs) |
| **Recommended** | **16–32** | **64 GB** | **500–600 GB** | Ubuntu 24.04 LTS x86_64 | Smooth first build (~45–90 min), fast incremental (~5–15 min) |

## Must-Have Feature for Cuttlefish (Emulator on Linux)
- **Nested virtualization / KVM support** (`ls -l /dev/kvm` must exist!) if you want to run Cuttlefish directly on the rented box and view it in your Mac browser.
  - Bare-metal / dedicated servers almost always have `/dev/kvm`.
  - On cloud VMs (GCP/Azure/some VPS), make sure nested virtualization is enabled when creating the instance.

## Good Cost-Effective Options
- **Hetzner** (dedicated AX42 / AX52 or CCX53/CCX63 cloud) — fast NVMe, `/dev/kvm` on dedicated, great price/performance.
- **GCP / AWS / Azure** — easy nested virtualization + stop VM when idle (you still pay for disk while stopped).
- **Vast / RunPod / bare-metal hourly** — cheap burst builds if they give full root + 500 GB disk (check KVM availability first).

## After Renting — Connect to Your Mac
1. SSH in from your Mac with Cuttlefish viewer port-forward:
   ```bash
   ssh -L 8443:localhost:8443 user@YOUR_SERVER_IP
   ```
2. Clone this private repo (using your GitHub SSH key or PAT):
   ```bash
   git clone git@github.com:maximumchar/tiles-phone.git ~/tiles-phone
   cd ~/tiles-phone/aosp/scripts
   ```
3. Share the SSH setup (or run the scripts yourself & tell the agent the output) so we execute:
   - `./01-setup-linux.sh`
   - `./02-sync-and-build-cuttlefish.sh`
   - `./03-apply-patches.sh`
   - `./04-run-cuttlefish.sh` → open **`https://localhost:8443`** on your Mac browser!

## Cost-Saving Tip
- AOSP incremental builds reuse `out/` and `ccache`. Keep the 500 GB disk attached while actively iterating, and shut down/destroy the VM once you have downloaded the signed ROM images & saved all `aosp/patches/` to GitHub (`maximumchar/tiles-phone`).
