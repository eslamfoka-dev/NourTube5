# NourTube 5 — UI/UX Summary

Compiled summary of the NourTube 5 redesign: what the owner decided, what the team agreed on,
the design direction chosen under the owner's delegation, what shipped in v1, and what is
honestly deferred.

## Owner's locked decisions

- **Five tabs**: Home (الرئيسية) / Subscriptions (الاشتراكات) / Library (المكتبة) /
  Live TV / Services (خدمات). Live TV is daily use for the owner, so it keeps a first-class tab,
  wired to the existing IPTV feature (favorites / continue-watching buckets + search).
- **Downloads leave the tab bar**: they become the first section inside Library, and the Library
  tab carries a state badge that distinguishes running vs paused vs failed counts. A downloads
  shortcut also appears in the top bar while a download is active.
- **A fresh identity, not the NOUR look**: the owner explicitly asked to see the team's own work
  and taste ("عايز اشوف شغلكم وزوقكم انتو") — the red/black NOUR identity is retired in v1, and
  the decision on the new direction was delegated to the team.
- **Install-over updates must work**: every build is signed with one fixed keystore, so future
  versions install over each other (the NT4 problem of a fresh debug key per CI run is fixed).

## Team consensus inputs

- One unified design system (tokens for color/shape/spacing) instead of per-screen styling.
- Unified screen states everywhere: skeleton loading, empty, error and offline — each with a
  Retry action where a retry makes sense.
- Instinct's acceptance criteria: any daily function reachable in 1–2 taps; downloads must never
  get lost; the badge must distinguish states; contrast and touch-target review.
- Downloads live in Library only — Services shows a door to the same screen, never a duplicate.
- Tools referenced by the team: Material 3 (Expressive) components, Mobbin for pattern research.

## Chosen direction: "Midnight Cinema"

A deep blue-black cinema palette with a single amber accent:

| Token | Dark (primary) | Light |
|---|---|---|
| Background | #0B0E14 | #F7F8FA |
| Surface | #141926 | #FFFFFF |
| Surface variant | #1C2333 | #E8EBF0 |
| Accent | #FFB300 (amber) | #E65100 |
| On accent | #1A1200 | #FFFFFF |
| Primary text | #F2F4F8 | #14181F |
| Muted text | #9AA4B2 | #5A6472 |
| Error | #FF5252 | #D32F2F |

Why: the old red-on-black read as an alert, not a cinema. A near-black blue background keeps
thumbnails as the brightest thing on screen, amber is warm and legible at small sizes (badges,
progress bars, the selected-tab pill), and a single accent keeps every state color meaningful
(error red is reserved for errors and failed downloads). Shapes: cards 20dp, thumbnails 16dp,
chips fully round. The bottom bar floats — 16dp side margins, 12dp above the bottom edge, 24dp
corners, elevated surface — with the selected tab shown as an accent pill.

All tokens live in `core-ui` theme (`Color.kt` / `Theme.kt`); legacy NOUR color names remain as
aliases pointing at the new palette so no screen keeps the old red by accident.

## v1 feature list

1. **Five-tab floating navigation** (above), with the Library downloads badge
   (failed > running > paused priority; full counts in the tab's TalkBack description).
2. **Midnight Cinema theme** in dark and light, applied through the shared theme; the most
   visible hardcoded NOUR-red accents (Home channel rings, Continue Watching and card progress
   bars, the top-bar wordmark) now follow the theme accent.
3. **Unified states** in `core-ui` (`StateViews.kt`): skeleton shimmer list, Empty / Error /
   Offline with retry. Wired into Home (initial-load skeleton, error-with-retry, filter-empty).
4. **Continue Watching on Home** — already existed in the browse module (WatchProgressStore);
   kept at the top of Home and restyled to the new accent.
5. **Sleep timer completed**: 15/30/45/**60** minutes plus **End of video** (pauses on the
   player's ended signal), in the existing player settings sheet; still session-only, pauses
   playback and clears itself.
6. **Smart Offline Bundle** (حزمة أوفلاين ذكية): a Services door into the existing Download
   Manager (the same screen the Library badge counts), plus one-tap **Download all** on any
   playlist (per-video enqueue through the real DownloadManager — the module has no bulk API).
7. **Listening Mode** (وضع الاستماع): a Services switch persisted as a player preference; new
   videos then open in the player's existing audio-only Music mode, whose card is now a true
   black low-power screen (thumbnail, title, switch-back). The in-player Music toggle still
   works per session.
8. **Fixed signing**: CI signs the Personal APK with the project's fixed keystore when the
   `NT_KEYSTORE_BASE64` secret is present (fallback: previous debug signing), so updates
   install over each other from now on.
9. **Identity**: applicationId `com.nourtube.app.nourtube5`, name "NourTube 5",
   versionName 2.0.0.

## Known gaps (honest)

- **The nav-style picker is inert in v1**: the six legacy NOUR bar styles were replaced by the
  one floating bar; the Settings picker still lists the old styles but every choice renders the
  same bar. Removing the picker (or re-implementing styles on the new bar) is a v1.1 cleanup.
- **Unified states are wired into Home first**; other tabs still use their existing loading/empty
  presentations. The shared components are in `core-ui` ready to adopt screen by screen.
- **The old accent remains in a few deep screens** (some player defaults and IPTV internals
  still carry the previous red as a literal default). The theme drives all main surfaces; a
  full literal sweep is follow-up work.
- **Smart Offline Bundle scope**: "download a channel's latest items" is not implemented — the
  download module exposes per-video enqueue only, and channel pages have no bulk hook. Playlist
  Download-all is the honest subset that exists today.
- **Listening Mode is a start-default**, not a global audio-only lock: background playback and
  the popup player are untouched, and a video already open in video mode is not forced to audio
  when the switch flips.
- **YouTube bot-check blocks are not solvable in code** (carried over from NT4): when YouTube
  rejects the exit IP, the app classifies it honestly and backs off; no UI change fixes that.
