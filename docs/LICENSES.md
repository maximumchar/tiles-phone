# Third-Party Licenses & Attribution (`docs/LICENSES.md`)

Track every external library, font, snippet, and reference resource here before shipping or committing code.

## Planned / Verified Dependencies

| Asset / Repo | Author / Source | License | Status | Notes |
| --- | --- | --- | --- | --- |
| **Selawik** font (`selawkl.ttf`, `selawksl.ttf`, `selawk.ttf`, `selawksb.ttf`, `selawkb.ttf`) | Microsoft / Aaron Bell (Monotype) | **SIL OFL 1.1** (verified 2026-12-21) | Not yet bundled | Open-source metric-compatible replacement for Segoe UI. Preserve OFL copyright/license text when bundled. |
| **Sidekit / Sideport** | Harlen Postill (`https://github.com/HarlenPostill/Sidekit`) | **MIT** (verified 2026-12-21) | Pending decision (fork vs rewrite) | If any code is copied/adapted, retain copyright and MIT license notice. |
| **Windows Phone Toolkit** | Microsoft / Outercurve (historical) | **Ms-PL** [R, verify before any port] | Reference only | Do not copy code until exact license file is verified. |
| **Open Sans** (fallback font) | Steve Matteson / Google Fonts | **SIL OFL 1.1** [R, verify] | Not yet bundled | Fallback only if Selawik lacks a glyph/script. |

## Do NOT bundle / distribute
- Segoe UI / Segoe WP fonts.
- Microsoft / Windows Phone icons, logos, four-pane logo, wallpapers, ringtones, boot animations.
- Reference screenshots/recordings in `/Users/ashishdulapalli/tiles-phone/reference/` are strictly for private fidelity comparison — never commit or ship them in APKs.
