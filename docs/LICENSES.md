# Third-Party Licenses & Attribution (`docs/LICENSES.md`)

Track every external library, font, snippet, and reference resource here before shipping or committing code.

## Planned / Verified Dependencies

| Asset / Repo | Author / Source | License | Status | Notes |
| --- | --- | --- | --- | --- |
| **Selawik** font (`selawkl.ttf`, `selawksl.ttf`, `selawk.ttf`, `selawksb.ttf`, `selawkb.ttf`) | Microsoft / Aaron Bell (Monotype) | **SIL OFL 1.1** (verified 2026-12-21) | **Bundled** in `design/src/main/res/font/` | Open-source metric-compatible replacement for Segoe UI. Full license saved at `docs/SELAWIK_OFL_LICENSE.txt`. |
| **Sidekit / Sideport** | Harlen Postill (`https://github.com/HarlenPostill/Sidekit`) | **MIT** (verified 2026-12-21) | **Approved to fork** | Retain copyright and MIT license notice for any copied/adapted code. |
| **ztOS / ztMETRO** | Zerone Laboratories (`https://github.com/Zerone-Laboratories/ztOS`) | **GPL-3.0-or-later** root / **GPL-2.0-or-later** in `ztmetro.c` & `zrnmetrocore.*` (verified 2026-12-21) | **Reference & motion-spec study** (cloned shallowly into gitignored `upstream/ztOS/`) | Timing/math constants extracted to `docs/DESIGN_SPEC.md`. Re-implement cleanly in Kotlin/GLES to avoid license tangles; do not redistribute GPL code under a non-GPL license. |
| **Windows Phone Toolkit** | Microsoft / Outercurve (historical) | **Ms-PL** [R, verify before any port] | Reference only | Do not copy code until exact license file is verified. |
| **Open Sans** (fallback font) | Steve Matteson / Google Fonts | **SIL OFL 1.1** [R, verify] | Not yet bundled | Fallback only if Selawik lacks a glyph/script. |

## Do NOT bundle / distribute (public builds)
- Segoe UI / Segoe WP fonts.
- Microsoft / Windows Phone icons, logos, four-pane logo, wallpapers, ringtones, boot animations.
  - *Private-use exception (2026-12-21, human instruction):* bottom nav bar Start emblem uses a drawn WP 8.1 perspective four-pane mark strictly for private local testing. Swap back to an original mark before any public release.
- Reference screenshots/recordings in `/Users/ashishdulapalli/tiles-phone/reference/` are strictly for private fidelity comparison — never commit or ship them in APKs.
