# CMF Phone 1 Top Daily Apps & Sideport Recipe Plan

Verified read-only from `00120647Y003635` (`dumpsys usagestats` + `pm list packages`) on 2026-12-22, combined with the user's explicit top-apps list.

Sideport reference architecture: `https://github.com/HarlenPostill/Sidekit` (**MIT**, license saved in [SIDEKIT_MIT_LICENSE.txt](SIDEKIT_MIT_LICENSE.txt)).

## Priority Apps (Usage + User List)

| Priority | App | Package ID (verified) | Usage Time | Mode | Notes |
| --- | --- | --- | --- | --- | --- |
| 1 | WhatsApp | `com.whatsapp` | 166h 53m | `Projected` (chat list / thread recipe) | #1 most-used app; notification reply bridge |
| 2 | Instagram | `com.instagram.android` | 111h 11m | `Original` (or `Projected` DMs only) | Media-heavy feed/reels; float back toggle optional |
| 3 | YouTube (Morphe) | `app.morphe.android.youtube` | 62h 19m | `Original` | User uses Morphe YouTube, NOT stock `com.google.android.youtube` |
| 4 | Chrome | `com.android.chrome` | 42h 36m | `Original` / WP 8.1 IE shell later | Web rendering stays native |
| 5 | Reddit | `com.reddit.frontpage` | 37h 07m | `Projected` (feed/post recipe) | Ideal list/detail Metro WP 8.1 transformation |
| 6 | Phone (Dialer) | `com.google.android.dialer` | 24h 11m | `Projected` (recents/contacts recipe) | Matches WP 8.1 Phone hub |
| 7 | Clock | `com.google.android.deskclock` | 14h 24m | `Projected` (alarms/timer pivot) | Matches WP 8.1 Alarms pivot |
| 8 | Maps | `com.google.android.apps.maps` | 12h 56m | `Original` | Vector map canvas stays native |
| 9 | Gmail | `com.google.android.gm` | 11h 14m | `Projected` (inbox/thread recipe) | Bonus from Digital Wellbeing |
| 10 | Snapchat | `com.snapchat.android` | 10h 31m | `Original` | Camera-first UI |
| 11 | Google Pay | `com.google.android.apps.nbu.paisa.user` | 6h 18m | `Original` | Never wrap/overlay banking/UPI flows |
| 12 | Photos | `com.google.android.apps.photos` | 6h 04m | `Original` (or gallery pivot) | Photo-grid viewer |
| 13 | Nothing Camera | `com.nothing.camera` | 4h 39m | `Original` | Stock camera pipeline |
| 14 | Threads | `com.instagram.barcelona` | 4h 32m | `Projected` (text feed recipe) | Bonus from Digital Wellbeing |
| 15 | Drive | `com.google.android.apps.docs` | 4h 17m | `Projected` (file list recipe) | Matches WP 8.1 Files hub |
| 16 | Messages | `com.google.android.apps.messaging` | User list | `Projected` (SMS/RCS list recipe) | Matches WP 8.1 Messaging hub |
| 17 | Spotify | `com.spotify.music` | User list | `Projected` (now-playing / playlist recipe) | Matches WP 8.1 Music hub |
| 18 | Keep Notes | `com.google.android.keep` | User list | `Projected` (notes list recipe) | Matches WP 8.1 Notes/OneNote |
| 19 | Play Store | `com.android.vending` | User list | `Original` / store pivot | App installs |
| 20 | Calculator | `com.google.android.calculator` | User list | `Original` / native WP 8.1 calc | Fast standalone |

## Recommended Sideport Porting Order
1. **Batch 1 (MVP text/list engines — highest WP 8.1 payoff!):** `com.google.android.keep`, `com.reddit.frontpage`, `com.google.android.apps.messaging`, `com.whatsapp` (chat list/messages).
2. **Batch 2 (Communication & files):** `com.google.android.gm`, `com.google.android.dialer`, `com.google.android.deskclock`, `com.google.android.apps.docs`.
3. **Batch 3 (Media & social):** `com.spotify.music`, `com.instagram.barcelona`.
4. **Always `Original` mode (never intercept sensitive/camera/GPU views):** `com.google.android.apps.nbu.paisa.user`, `com.fampay.in`, `net.one97.paytm`, `com.nothing.camera`, `com.google.android.apps.maps`, `app.morphe.android.youtube`, `com.instagram.android`, `com.snapchat.android`.
