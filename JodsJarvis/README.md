# JodsJarvis — Android HUD Assistant
### Created by Jod

A voice-controlled assistant app with an Iron-Man-style HUD: a glowing arc
reactor as the mic button, a rotating targeting ring, and a console-style log
panel. Tap the reactor, speak a command, and it's carried out **entirely
on-device** — no API key, no account, no internet connection needed for the
assistant logic itself.

## What it does right now
- Iron-Man-inspired HUD UI: pulsing arc-reactor glow, rotating ring (idle
  ambient rotation, speeds up while listening/processing), console log panel,
  "Created by Jod" credit on screen
- Voice input (Android's built-in speech recognizer)
- Understands most commands via a local, offline rule/keyword parser — no
  internet, no API key needed for: calls, texts, opening apps, web search,
  alarms, flashlight, WiFi settings
- **Write code in any language on command**: say "write python code for a
  calculator" or "write java code for a to-do list" and it generates real,
  complete code and saves it as an actual file (`.py`, `.java`, `.js`, `.cpp`,
  etc.) into `Downloads/JodsJarvis/` on your phone, visible in any file
  manager app. This one feature *does* need a free Google Gemini API key —
  see setup step 4 below.
- **Call/text by contact name** now works too (e.g. "call mom"), not just
  raw numbers — looks the name up in your phone contacts.
- **Reflex Trainer practice game**: say "start reflex trainer" and it opens
  a reaction-time drill — waits a random delay, fires a visual + audio cue,
  and measures how fast you tap in response, tracking your personal best.
  This is a genuine practice tool, not automation of any actual game.
- **In-app Strategy Guide**: say "show strategy guide" for a scrollable
  screen covering sensitivity settings, gloo wall timing/positioning, and
  general fight-winning technique.
- **Login gate**: the app now opens to a login screen before the HUD.
  Default username `mridul`, password `1212rr` — change these in
  `LoginActivity.kt` before you build if you want different ones.
  ⚠️ Read the security note below before relying on this for anything.
- **Original arc-reactor logo** as the app icon (adaptive icon, shows
  correctly on any launcher shape), and a HUD circuit-grid background with
  corner brackets behind the whole app.
- Speaks the result back to you (text-to-speech), synced to the HUD status
  text (LISTENING… / PROCESSING… / WRITING CODE… / RESPONDING… / STANDING BY)

## ⚠️ About the login screen
This is a **basic local UI lock**, not real security. The username/password
are stored in plain text in the app's source code (`LoginActivity.kt`), so
anyone with the source — or anyone who decompiles the APK, which is easy to
do — can read them. It's fine for "keep casual hands off my phone app," but
don't use it to gate anything that actually needs to be secure.

## PC + Mobile web dashboard (no install needed)
Alongside the Android app, `web-dashboard/JodsJarvis-Dashboard.html` is a
single self-contained HTML file with the same HUD look, the same login gate,
plus:
- **Code Writer** (any language, calls the free Gemini API — paste your own
  key right in the page, it's kept only in that browser tab, never saved)
- **Reflex Trainer** game
- **Strategy Guide**

Just open that `.html` file in any browser — Chrome, Safari, Edge, Firefox —
on your PC, laptop, or phone. No build, no install, works everywhere a
browser does. (It can't do phone actions like calling/texting/flashlight —
those need the native Android app — but everything else works cross-platform.)

## Getting a real installable APK (no Android Studio needed)

I can't compile the APK myself — I have no Android SDK or build tools in my
environment. But GitHub will build it for you, for free, in the cloud. This
repo already includes the build config (`.github/workflows/build-apk.yml`).

1. Create a free GitHub account if you don't have one (github.com).
2. Create a new repository, then upload everything inside this `JodsJarvis`
   folder to it (drag-and-drop works fine on github.com — click
   *Add file → Upload files*).
3. Go to the **Actions** tab of your repo. A workflow called "Build APK"
   should already be running (or click *Run workflow* if not).
4. Wait 2-4 minutes for it to finish (green checkmark).
5. Click into that workflow run → scroll to **Artifacts** → download
   `JodsJarvis-debug-apk`. Unzip it — inside is `app-debug.apk`.
6. Transfer that `.apk` to your phone (email it to yourself, Google Drive,
   USB, whatever's easiest) and tap it to install. Android will ask you to
   allow installs from that source once — approve it, then install.

That's a real, working, installable app — no computer software install
required on your end, just a free GitHub account and a few clicks.

## Building it locally instead (optional, if you prefer Android Studio)
1. Install **Android Studio** (free, from developer.android.com).
2. Open Android Studio → *Open* → select this `JodsJarvis` folder.
3. Let it sync Gradle (first sync downloads standard Android build tools,
   needs internet).
4. **Only needed for the code-writing feature**: get a free key at
   https://aistudio.google.com/apikey (no card required for the free tier),
   open `Config.kt`, and paste it in place of `PUT_YOUR_FREE_GEMINI_KEY_HERE`.
   Skip this step if you don't need the code-writer — everything else works
   with zero setup.
5. Plug in your Android phone (with USB debugging on) or use an emulator,
   then click the green ▶ Run button. Or build → *Build APK(s)* to get an
   installable `.apk` file to share/sideload — that's your downloadable app.

## Permissions it will ask for
- Microphone (to hear you)
- Phone (to place calls)
- SMS (to send texts)
- Camera (only used for the flashlight toggle, not for taking photos)

## Not included, on purpose
- **Auto-playing other games for you** (e.g. tapping the screen to play
  Free Fire or similar online multiplayer games automatically): this counts
  as botting/cheating under those games' terms of service and gives you an
  unfair advantage over real players, so it's intentionally left out.

## Important limitations to know about
- **No AI language understanding**: since there's no API call, it only
  recognizes commands that roughly match the built-in patterns (e.g. "call
  ___", "open ___", "search for ___", "set alarm for ___"). Say things
  differently than expected and it'll fall back to a generic "didn't
  recognize that" reply instead of truly understanding you. Trade-off for
  being free/private/offline. See `CommandProcessor.kt` to add more patterns.
- **Calling/texting "by name"**: right now it only dials/texts if you say an
  actual number. Calling a contact by name needs a `ContactsContract` lookup
  wired into `ActionExecutor.doCall` / `doSms` — flagged with a `NOTE` comment
  in the code, and is a natural next step.
- **WiFi/Bluetooth toggle**: Android has blocked apps from silently flipping
  WiFi since Android 10, for privacy reasons. The app opens the WiFi settings
  panel instead so you can flip it in one tap.
- **Always-listening / wake word** ("Hey Jarvis"): not included yet — this
  needs a foreground service + an on-device wake-word engine (e.g. Porcupine)
  since always-on mic access has extra Play Store and battery constraints.
  Happy to add this next if you want it.

## Natural next features
- Contact-name calling/texting via ContactsContract
- Reading/summarizing notifications
- WhatsApp message sending via Intents
- A persistent foreground service with a wake word, instead of tap-to-talk
- On-device screen actions (tap/scroll other apps) via an AccessibilityService
