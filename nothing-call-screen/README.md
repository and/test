# Dot Screen — call screening for Android (Nothing Phone)

A native Android app that silences spam and unknown callers automatically,
the way iPhone's "Silence Unknown Callers" works. It's built on Android's
public `CallScreeningService` API — the same mechanism used by Truecaller,
Hiya, and Google's own Phone app — and styled for Nothing OS's black/white,
dot-matrix look.

Everything runs on-device: there is no network call, no cloud number
lookup, no analytics. Rules and call history live in local Room/DataStore
storage only.

## What it does

- Registers as a selectable **call screening app** (`RoleManager.ROLE_CALL_SCREENING`,
  Android 10+). Once you grant that role from the Home tab, Android asks
  this app to allow/reject every incoming call before the phone rings.
- **Rules tab**: toggle "allow known contacts", "silence unknown numbers",
  "silence hidden caller ID", and whether blocked calls are logged/notified
  at all ("silently block") — plus your own block/allow list (exact number
  or prefix match, e.g. block a whole `+1900` range or always allow a
  specific number).
- **History tab**: every screened call with the decision (allowed / blocked
  / silenced) and the reason it was made, newest first.
- Decisions are evaluated from an in-memory snapshot of your rules so the
  screening callback can respond immediately, without blocking on disk I/O.

## What it deliberately does *not* do

iPhone 17 / Pixel-style "live call screening" — where the phone answers,
plays a synthesized "who's calling and why" prompt, and transcribes the
caller's spoken reply in real time — requires being the **default Dialer**
app (`InCallService`) and access to the live call audio path, which most
OEMs (including Nothing) restrict or don't expose reliably to third-party
apps. That feature is not implemented here; this app uses the same
allow/block/silence primitives that every real third-party Android call
screener is limited to. The architecture (see `ScreeningEngine`) is
structured so a `Call.Details`-based live-screening flow could be added
later if you want to explore that path on a rooted/AOSP build.

## Project layout

```
app/src/main/kotlin/dev/dotscreen/callscreening/
├── DotScreenApp.kt              Application: wires DB + settings into ScreeningRules
├── screening/
│   ├── DotScreenCallScreeningService.kt   the CallScreeningService itself
│   ├── ScreeningEngine.kt                 pure allow/block/silence decision logic
│   └── ScreeningRules.kt                  in-memory cache (settings + rules)
├── data/                          Room entities/DAOs, DataStore settings, contacts lookup
└── ui/                            Jetpack Compose screens (Home, History, Rules)
```

## Building

Requires Android Studio (Koala+) or the Android SDK/command-line tools —
this repo only contains source, not a fetched SDK.

```
./gradlew assembleDebug
```

Then install on your Nothing Phone (or any Android 10+ device) and, from
the Home tab, tap **"Set as call screening app"** to grant the role.

> This project was written and reviewed in an environment without network
> access to Google's Maven repository, so it has **not** been compiled
> against the real Android SDK. The code has been carefully hand-checked
> against the current Compose/Room/DataStore APIs, but run `./gradlew
> assembleDebug` yourself and fix anything the compiler flags before relying
> on it.

## Permissions

- `READ_CONTACTS` (optional, requested at runtime only when you enable
  "Allow known contacts") — used solely to check whether an incoming
  number matches a saved contact.

No `INTERNET` permission is requested; there's nothing for this app to
phone home to.
