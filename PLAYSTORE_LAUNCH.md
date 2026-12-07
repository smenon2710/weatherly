# Weatherly — Play Store Launch Guide

> Solo developer, cost-efficient path.

---

## Cost Summary

| Item | Cost |
|---|---|
| Google Play Console registration | **$25 one-time** |
| Open-Meteo (weather data) | **Free** — non-commercial only (see Monetization section) |
| Privacy policy hosting (GitHub Pages) | **Free** |
| OpenRouter API | **Free model on a shared build-time key** — $0 while calls stay on a free model; see "AI Assistant Cost & the Build-Time Key" below |
| Backend / server | **None needed** — pure client app |

**Minimum to ship: $25.**

---

## Blocking — Must Fix Before Google Accepts the App

### 1. Change the Application ID

`com.example.*` is flagged by Google as a test/example package and will be rejected.

In `app/build.gradle.kts`:
```kotlin
applicationId = "com.sujith.weatherly"   // or io.github.yourhandle.weatherly
```

> **Warning:** Once published you can never change the application ID. Pick something that represents you.

---

### 2. Privacy Policy (mandatory — app uses location)

`ACCESS_FINE_LOCATION` + data sent to Open-Meteo and optionally OpenRouter requires a hosted privacy policy. Google blocks the listing without one.

**Free approach:**
1. Generate a policy at [privacypolicygenerator.info](https://www.privacypolicygenerator.info).
2. Create `docs/privacy.html` in your repo, enable GitHub Pages → becomes `https://yourusername.github.io/weatherly/privacy`. Free.
3. Paste the URL into Play Console → Store listing → Privacy policy.

**Constraint discovered 2026-07-13: this repo must stay public.** GitHub Pages does not serve sites from private repositories on the Free plan — briefly making this repo private (for pre-launch confidentiality) took the privacy policy URL offline while it was live in the Play Console closed-testing listing, and the Pages configuration itself was cleared (not just paused), requiring a manual re-creation via the API (`POST /repos/{owner}/{repo}/pages`) after reverting back to public. **Do not flip this repo to private again while the privacy policy URL is referenced in Play Console**, unless one of these is done first: (a) split `docs/privacy.html` into its own small dedicated public repo and update the Play Console privacy policy URL to point there, or (b) upgrade to GitHub Pro (~$4/month), which allows Pages to serve from private repos.

---

### 3. Release Signing Keystore

> **Critical:** Back up the `.jks` file and passwords somewhere safe (e.g. a password manager). If you lose the keystore you can never push updates to the same listing.

**Generate keystore:**
```bash
keytool -genkey -v -keystore weatherly-release.jks \
  -alias weatherly -keyalg RSA -keysize 2048 -validity 10000
```

**Wire into `app/build.gradle.kts`:**
```kotlin
signingConfigs {
    create("release") {
        storeFile = file("../weatherly-release.jks")
        storePassword = localProps.getProperty("STORE_PASSWORD")
        keyAlias = "weatherly"
        keyPassword = localProps.getProperty("KEY_PASSWORD")
    }
}

buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

Add passwords to `local.properties` (already gitignored):
```
STORE_PASSWORD=your_store_password
KEY_PASSWORD=your_key_password
```

---

### 4. Data Safety Form (Play Console)

**✅ Last submitted 2026-07-16** (Location Approximate + Precise, shared/App functionality;
User queries, optional/App functionality). **Needs updating before this release** — background
location collection (the two new optional notification features) isn't reflected yet, and should
say the same story as the Background Location declaration above rather than a narrower one, so a
reviewer cross-referencing both doesn't see a contradiction. Play Console's form has no field to
name individual third-party recipients (Open-Meteo, NWS) — it only captures data type/shared/
purpose, so checking "Shared: Yes, App functionality" for Location is the complete disclosure
Console requires; the specific recipient names live in `docs/privacy.html` instead.

**Confirmed 2026-10-05:** the developer stepped through the live Data Safety form and found no
"background" option for location, so nothing was changed there — the existing Location answers
(collected, shared, optional, App functionality) stand, and the background detail lives in the
Location permissions declaration and `docs/privacy.html`. The paragraph below is kept as the
earlier open question.

**On whether the Data Safety form itself has a distinct "background" checkbox:** not confirmed —
unlike everything else in this section (checked against the live form as of the last
submission), this specific point hasn't been verified against the *current* Play Console UI,
which changes over time. Check for it directly when the form is open; if no such field exists,
the practical fix is making sure the **purpose/description text** for Location explicitly
mentions the two background features below, so the form and the separate Background Location
declaration tell a consistent story either way.

Fill out in Play Console → Store listing → Data safety. Summary (see the detailed draft answers
below for the full form flow):

| Data type | Collected | Shared with third parties | Purpose |
|---|---|---|---|
| Approximate location | Yes, including in the background if the user opts into either notification feature below | Yes (Open-Meteo, to fetch the forecast; National Weather Service, to check for active weather alerts — U.S. locations only) | App functionality |
| Precise location | Yes, including in the background if the user opts into either notification feature below | Yes (Open-Meteo, to fetch the forecast; National Weather Service, to check for active weather alerts — U.S. locations only) | App functionality |
| User queries (chat) | Optional | Yes (OpenRouter), only when a key is configured | App functionality |

**Change for versionCode 19 going to Production (2026-12-07) — ML Kit diagnostics.** Found
while preparing the Production release: `com.google.mlkit:genai-prompt` (the on-device AI) brings
Google's `datatransport` logger, which sends Google diagnostics — a `JobInfoSchedulerService` job
was seen scheduled under SkySpeak on the Pixel. Per
[Google's ML Kit data disclosure](https://developers.google.com/ml-kit/android-data-disclosure)
(last modified 2025-05-14): device make/model/OS, package name and app version, per-installation
identifiers, configured languages, performance metrics, API configuration, input/output sizes and
error codes, "used for diagnostics and usage analytics", encrypted in transit, not transferred to
third parties. No setting turns it off. No Firebase Installations or Remote Config in the build.
Versions up to 1.0.16 had no ML Kit. Add to the form:

| Data type | Collected | Shared | Optional? | Purpose |
|---|---|---|---|---|
| App info and performance → Diagnostics | Yes | No (Google processes it as the SDK provider) | No (required) | Analytics |
| Device or other IDs | Yes | No | No (required) | Analytics |

Keep everything else (Location; User queries — optional, shared with OpenRouter only with the
user's own key). Encrypted in transit: Yes. `docs/privacy.html` (dated 2026-12-07) describes it.

**Change for versionCode 18 (on-device chat, 2026-12-06):** the app no longer ships an OpenRouter
key. Chat questions are answered by Gemini Nano on the phone where available, and go to OpenRouter
only if the user enters their own key in Settings. Proposed form answer for User queries: keep
**Collected: optional** and **Shared: Yes (OpenRouter), App functionality**, since a user with their
own key still sends questions there; on-device processing alone isn't "collection" in Play's
definition, but the own-key path is. Update it when versionCode 18 goes to Production, not before —
earlier versions still send every AI question to OpenRouter. `docs/privacy.html` already describes
both (dated 2026-12-06; it names the version each sentence applies to).

*(Corrected from an earlier draft: location **is** shared with Open-Meteo — the app has no backend, so coordinates go directly from device to Open-Meteo's API. This matches `docs/privacy.html`. Updated 2026-07-16 to add the National Weather Service as a third recipient of location data. Updated again 2026-09-09 to reflect background collection for the new opt-in notification features — see `NOTIFICATIONS_ROADMAP.md`.)*

<details>
<summary>Detailed draft answers, matching Play Console's actual form flow (expand)</summary>

**Note:** Google's exact wording/categories shift between Console versions — treat this as a starting draft to copy from, not a guarantee it matches pixel-for-pixel. Cross-check against the live form before submitting.

**Top-level questions:**
- *Does your app collect or share any of the required user data types?* → **Yes**
- *Is all of the user data collected by your app encrypted in transit?* → **Yes** (every API call — Open-Meteo, OpenRouter, National Weather Service — goes over HTTPS)
- *Do you provide a way for users to request that their data be deleted?* → **No account exists, so there's no server-side data tied to a user identity to delete.** All app data (cache, preferences, on-device API key) lives in local app storage and is removed on uninstall. If Console requires an affirmative answer here, note in the form that data deletion is handled via app uninstall since no account/backend exists.

**Per data type:**

| Data type | Collected? | Shared? | Purpose | Optional? | Ephemeral? |
|---|---|---|---|---|---|
| Approximate location | Yes — including in the background, but only if the user has separately opted into "Alert Notifications" or "Weather Status Notification" in Settings (both off by default) and granted the additional "Allow all the time" location permission those require | Yes — Open-Meteo, and National Weather Service (U.S. locations only, for active weather alerts) | App functionality | Yes — a manual city search works without ever granting location permission at all, and the two background features require two further explicit opt-ins beyond the base permission | Not claimed — don't check "ephemeral" unless you've confirmed Open-Meteo's/NWS's own retention policy |
| Precise location | Same as above | Yes — Open-Meteo, and National Weather Service (U.S. locations only, for active weather alerts) | App functionality | Same as above | Same as above |
| Other user-generated content *(free-form chat text)* | Yes, only if the user opens AI chat and a key is configured | Yes — OpenRouter (and whichever model OpenRouter routes to) | App functionality | Yes — the quick-suggest chips work without any chat text ever being sent | No |

**Data types with no data to declare (leave unchecked):** Personal info (name/email/etc. — never collected), Financial info (the donation link opens an external Razorpay page in the browser; the app itself never collects or processes payment details), Health & fitness, Photos/videos, Audio, Contacts, Calendar, Messages (SMS/email), Web browsing history, Device/other IDs, App info & performance (no analytics or crash-reporting SDK in the codebase).

</details>

**Consistency check before submitting:** the wording above should tell the same story as the
Background Location declaration's justification text (see "Background Location Declaration —
Draft Justification" further down this doc) — both should describe the same two opt-in features,
the same "off by default, two separate explicit grants required" scope, and the same third
parties (Open-Meteo, NWS). If either gets edited independently before submission, re-check the
other for drift.

---

### 4a. Remaining "App content" Declarations (Play Console)

The rest of the items under Play Console → Policy → App content, beyond Data safety and Content rating above. Same caveat as the Data Safety draft: Google's exact wording shifts between Console versions — cross-check against the live form.

| Section | Answer |
|---|---|
| Set privacy policy | `https://smenon2710.github.io/weatherly/privacy.html` |
| Sign-in details | No — app doesn't require sign-in (no account system exists anywhere in the codebase) |
| Ads | No — app doesn't contain ads (no ad SDK anywhere in the project) |
| Target audience | 18 and over only; explicitly **not** designed for or targeting children under 13 — keeps the app out of Google Play Families Policy, which this app isn't built to comply with (no COPPA handling, collects location) |
| Government apps | No |
| Financial features | No — the donation link opens an external Razorpay page in the device browser; the app itself never handles payment details, loans, crypto, or in-app transactions |
| Health | No |
| Category | Weather |
| Contact details | Email: developer's contact address (see account details); phone/website optional |

**Content rating questionnaire** (separate flow, IARC-based):
- Category: Utility/Productivity/Reference — not Games
- Violence, sexual content, profanity, controlled substances, gambling: None
- User-generated content shared with other users: No — chat text is private per-user, sent only to OpenRouter for processing, never shown to or shared with other app users
- Shares user's location: Yes — with third parties (Open-Meteo; National Weather Service for U.S. locations) for app functionality, not for social/advertising purposes
- Expected outcome: **Everyone**

---

## Store Listing Content (Draft)

Character counts verified — safe to paste directly into Play Console.

**Approved by 2026-12-07:** the Play Store on the Pixel shows "SkySpeak: Weather Chat" by "Scorp Labs Apps". `README.md`'s heading and `docs/privacy.html` were renamed the same day.

**Listing update, 2026-11-03 — under Google review (since approved, see above).** Changed in Play Console; the store shows the
old values until each change is approved:

| Item | Before | After | Status |
|---|---|---|---|
| Developer name | Scorp#1 | Scorp Labs Apps | Under Google review; the store shows "Scorp#1" until approved |
| App title | SkySpeak: Premium Weather Chat | SkySpeak: Weather Chat | Sent for review |
| Short description | Ad-free forecasts, a live weather view, and an AI assistant. No account needed. | Built-in AI weather chat: ask about rain, outfits & plans, plus live alerts | Sent for review |

Once the title is approved, rename the app in `README.md`'s heading and in `docs/privacy.html`
(opening paragraph and footer) — not before, since GitHub Pages serves `main` straight away. The
in-app name (`app_name` in `strings.xml`) is plain "SkySpeak" and needs no change.

**App title** (30 char limit): `SkySpeak: Weather Chat` — 22 characters. (Previously
`SkySpeak: Premium Weather Chat`, exactly 30.)

**Short description** (80 char limit, 75 used):
```
Built-in AI weather chat: ask about rain, outfits & plans, plus live alerts
```
(Previously: `Ad-free forecasts, a live weather view, and an AI assistant. No account needed.`)

**Developer name:** `Scorp Labs Apps` (previously `Scorp#1`).

**Full description for versionCode 19** (4000 char limit, 2660 used; written 2026-12-07 — paste before or with the Production release). The 2026-09-09 text below it said the assistant answers open questions for everyone and "No analytics or crash-reporting SDKs"; since versionCode 18 open questions need on-device AI or the user's own key, and Google's ML Kit (which runs the on-device AI) sends Google diagnostics:
```
SkySpeak is a clean, ad-free weather app for people who want an accurate forecast without the clutter, plus a weather assistant for the planning questions a forecast alone can't answer.

WHAT YOU GET
• Current conditions, the next 24 hours and a 7-day forecast at a glance
• A full-screen animated sky (rain, snow, fog, clouds, thunder and more) that matches the real conditions
• Rain and snow shown as what they are: separate, real amounts, not one vague "precipitation" figure
• A round daylight dial that shows where you are in the day and the time to sunset or sunrise, with a week of sunrise and sunset times one tap away
• Air quality, pressure, visibility, wind, humidity, UV and moon phase, plus tide times for U.S. coastal places
• Official National Weather Service warnings, watches and air quality alerts, with clear start and end times (U.S. locations)
• Optional notifications: a heads-up when a severe weather alert starts or ends where you are, or an ongoing current-conditions notification. Both are off until you turn them on
• A home-screen widget that adapts to its size and the time of day
• Your choice of app font, from eight open fonts including Ubuntu, Fira Sans and JetBrains Mono
• Works offline: your last forecast is saved, so the app never opens to a blank screen

WEATHER ASSISTANT
Quick questions like "Do I need an umbrella?" or "Should I wear a jacket?" are answered instantly on your phone from your own forecast.

For open questions like "Best day this week for a long run?" or "Is Saturday good for a hike?", SkySpeak uses the AI model built into many recent Android phones (Gemini Nano on Pixel 9 and newer, recent Galaxy flagships and others). It runs on your phone: it's free, works offline, and what you type doesn't leave the phone. On other phones you can add your own OpenRouter key in Settings to get AI answers.

PRIVACY BY DESIGN
• No account or sign-up
• No ads and no advertising tracking
• Your location is used only to get your forecast and, if you turn on notifications, to check in the background. It is never sold or shared for marketing
• Google's on-device AI library sends Google basic diagnostics (device model, app version, performance figures), as described in the privacy policy
• The full privacy policy is linked in Settings and on our website

ABOUT THE DATA
Forecasts come from Open-Meteo, a free and open weather data provider, credited at the bottom of the weather screen. Weather alerts come from the U.S. National Weather Service, and tide times from NOAA.

SkySpeak is free, with no paywalled features. If you find it useful, an optional "Support the developer" link is there, never required.
```

**Previous full description** (updated 2026-09-09 to cover the new notification features — replaced by the text above):
```
SkySpeak is a clean, ad-free weather app built for people who just want accurate forecasts without the clutter — plus an AI assistant for the planning questions a forecast alone can't answer.

WHAT YOU GET
• Current conditions, next 24 hours, and a 7-day forecast in one glance
• A full-screen animated weather view — rain, snow, fog, clouds, and more — so conditions read at a glance instead of buried in numbers
• Rain and snow shown as what they actually are: real, separate amounts — not one vague "precipitation" figure that could quietly mean either
• Air quality, pressure, visibility, wind, humidity, sunrise/sunset, and moon phase — all in one screen
• Official National Weather Service advisories — severe warnings, watches, and air quality alerts — shown clearly at a glance (U.S. locations)
• Optional notifications: get alerted when a severe weather advisory starts or ends near you, or keep an ongoing conditions notification up to date in the background — both entirely opt-in, off by default
• A home-screen widget that adapts its layout to size and time of day
• Works offline: your last forecast is cached, so the app never opens to a blank screen

AI WEATHER ASSISTANT
Quick-tap questions like "Do I need an umbrella?" or "Should I wear a jacket?" are answered instantly, on-device, using your actual forecast — no account, no network call, no cost. For more open-ended planning questions — "Best day this week for a long run?", "What should I pack for a weekend trip?" — the assistant uses your forecast as context to give a real answer, not just raw numbers.

PRIVACY BY DESIGN
• No account or sign-up required
• No ads, no ad SDK, no tracking for advertising purposes
• No analytics or crash-reporting SDKs
• Your location is used only to fetch your forecast, plus — only if you turn on the optional notification features above — periodically in the background to keep them up to date. Never sold or shared for marketing, either way
• Full privacy policy available on our website

ABOUT THE DATA
Forecasts come from Open-Meteo, a free and open weather data provider, attributed at the bottom of the weather screen. Weather advisories come from the National Weather Service, the official U.S. government forecasting agency.

SkySpeak is free to use with no paywalled features. If you find it useful, an optional "Support the developer" link is available — entirely optional, never required.

Whether you're deciding what to wear this morning or planning a weekend outdoors, SkySpeak gives you the forecast and the judgment to go with it.
```

*(Character count re-verified 2026-10-05: 2558/4000. The privacy-policy line was changed that day from
"available in-app and on our website" to "available on our website": the app has no in-app link to
the policy. This text is what was pasted into Play Console on 2026-10-05.)*

**Category:** Weather

---

## Small Fixes Before Submitting

### 5. Move Logging Interceptor to Debug-Only

`logging-interceptor` should not be in release builds — it can leak network traffic and keys.

In `app/build.gradle.kts`:
```kotlin
// before
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// after
debugImplementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
```

**Important:** a runtime `if (BuildConfig.DEBUG) { ... }` guard around the interceptor setup is *not* enough — the `okhttp3.logging.HttpLoggingInterceptor` import itself still needs to resolve at compile time, and it won't exist on the release classpath once the dependency is `debugImplementation`-only. This breaks `bundleRelease`/`assembleRelease` with an "Unresolved reference" error. The actual fix is a `src/debug` / `src/release` source-set split — see `NetworkModule`'s `addDebugLogging()` extension in `data/remote/DebugLogging.kt` (debug: adds the interceptor; release: no-op, never imports the class at all).

---

### 6. Build as AAB, Not APK

Google requires Android App Bundles (`.aab`) for all new app submissions.

In Android Studio: **Build → Generate Signed Bundle / APK → Android App Bundle → select release signing config → Finish.**

---

## Store Listing Assets (one-time effort)

| Asset | Spec | Free tool |
|---|---|---|
| App icon | 512×512 PNG | ✅ Done — `store_assets/ic_launcher_512.png`, rendered from the same vector design as the adaptive launcher icon |
| Feature graphic | 1024×500 PNG | ✅ Done — `store_assets/feature_graphic.png` |
| Phone screenshots | 2–8, min 1080px tall, ≤2:1 aspect ratio, no alpha | ✅ Re-shot 2026-07-17 against the current build (animated background, both themes) — `store_assets/screenshot-0{1..5}-*.png`: weather-dark, weather-light, chat-dark, chat-light, settings-light. Raw captures were 1280×2856 (2.23:1, over the ≤2:1 limit) with transparent rounded corners (device-frame artifact) — cropped to 1280×2560 (exact 2:1, top-anchored) and alpha-flattened onto black before saving. Old `screenshot-01-weather.png`/`screenshot-02-chat.png`/`screenshot-03-radar.png` removed (`git rm`, recoverable from history). Still need uploading to Play Console — see the Launch Checklist. |
| Short description | ≤80 characters | — |
| Full description | ≤4000 characters | — |
| Category | Select "Weather" | — |
| Content rating | Questionnaire in Console | Will be "Everyone" |

**Screenshot tip:** Run on a Pixel 6 emulator, take screenshots via the emulator toolbar, pull with `adb pull /sdcard/Pictures/`.

---

## Monetization & Open-Meteo Licensing (Critical)

Open-Meteo's free tier is **non-commercial use only**. If you charge for the app, run ads, or accept in-app purchases, you must buy a commercial API plan starting at **$29/month**.

**Decision: Option A (donation model).** The app stays free with no paywalled features, so it remains within Open-Meteo's non-commercial terms. A "☕ Support the developer" link was added to `AttributionFooter` (`ui/components/WeatherComponents.kt`), pointing to a hosted Razorpay Payment Page rather than the in-app Checkout SDK — no backend or API keys were introduced into the client. The destination link itself is not duplicated in documentation; it lives only in the app source.

### Option A — Donation model (stay free, $0/month)
List the app for free, add a donation link (Ko-Fi, Buy Me a Coffee, or a Razorpay Payment Page) in the app. Because no features are paywalled and the app remains free, you stay within Open-Meteo's non-commercial terms. Recommended for a solo launch.

### Option B — Paid download ($0.99–$1.49 one-time)
Charge a one-time fee. You must buy the $29/month Open-Meteo commercial plan. After Google's 15% cut you need roughly **30–40 new downloads per month just to break even** — hard to sustain without marketing.

### Option C — Switch weather API
Replace Open-Meteo with a weather API that permits commercial use on a free tier (e.g. WeatherAPI, OpenWeatherMap free plan). Trade-off: these require API keys, have lower rate limits, and return fewer parameters than Open-Meteo.

---

## AI Assistant Cost & the Build-Time Key

**Superseded in versionCode 18 (2026-12-06):** there is no build-time key any more. Free-form chat
runs on Gemini Nano on the phone (cost $0, no network) where AICore offers it, and on OpenRouter
only with the user's own key; otherwise the app says AI answers aren't available on that phone. The
daily cap is gone with the shared key. The shared key itself was found dead on 2026-12-06
(OpenRouter: 401 "User not found"), so AI chat in versionCode 17 already fails for everyone without
their own key — the "isn't available right now" message. Once versionCode 18 is in Production,
delete the old key in the OpenRouter dashboard if it still exists. What follows is the history.

*(Rewritten 2026-10-05. This section used to say free-form chat ran only on a user-supplied key
and that the build-time key was empty — neither matches how the app is built and described now.)*

- **Quick-suggest chips** (jacket, umbrella, etc.), and typed questions that match one of them,
  run entirely locally via `WeatherAdvisor.kt` — cost $0.
- **Free-form chat** uses the user's own OpenRouter key if they entered one in Settings;
  otherwise it falls back to `BuildConfig.OPENROUTER_API_KEY`, i.e. whatever
  `OPENROUTER_API_KEY` was in `local.properties` when the build was made. Settings tells users
  without their own key that they are "Using the app's built-in key", and `CLAUDE.md` treats that
  shared key as the normal case.
- **What protects the shared key inside the app:** a 20-message daily cap, the off-topic
  pre-filter, and the model lock (a model override only applies once the user has their own key).
  All three are client-side.
- **What they don't cover:** the key is a string in the APK and can be extracted by decompiling
  it; anyone who does that can call OpenRouter directly, past every in-app limit. The only real
  control is on OpenRouter's side — give the key used for release builds a hard credit limit (or
  no credits at all, so it can only ever reach free models), and rotate it if usage looks wrong.
  Check this before each release build rather than assuming it is still set.
- **Status, 2026-10-05:** the developer set a $2 credit limit on the key used for release builds
  (reported, not something visible from this repo). Whether the limit is a lifetime cap or one
  that resets periodically wasn't confirmed — a resetting limit caps each period, not the total.

---

## Release Track Requirements (New Developer Accounts)

Since late 2023, Google requires **new personal developer accounts** to run a **closed test with at least 20 opted-in testers for 14 continuous days** before Production access is granted. This account was just created and identity-verified, so it almost certainly applies — Console will not offer a direct path to Production until this gate is cleared, regardless of how complete the store listing is.

**Practical sequence:**
1. **"Finish setting up your app"** checklist on the app dashboard — bundles Data safety, content rating, app content declarations (ads, target audience, news/government apps), and store listing. Do this first; it gates everything else.
2. **Internal testing track** — upload the signed AAB here first. No review wait, instant availability, good for a final sanity check (e.g. your own email) before wider eyes see it.
3. **Closed testing track** — same AAB, add a tester list of ≥20 opted-in emails (a Google Group works), let it run 14 continuous days. This is the actual gate for Production.
4. **Production** — once Console shows production access unlocked, promote the tested release and submit for review.

This means realistic public availability is **~2+ weeks out**, not a few days, once the store listing itself is finished — budget for the mandatory closed-testing window.

---

## Android 16 (API 36) Target SDK Requirement (surfaced 2026-07-21)

While the Production access application (see below) was still pending review, Play Console's Policy status page separately flagged: **"App must target Android 16 (API level 36) or higher."** This is unrelated to the Production access gate — it's Google's annual target-API-level policy (every app must target within one year of the latest Android release) — but it has its own hard deadline: **action by 2026-08-31, or the app loses the ability to publish *any* update** (existing Closed Testing/Production listings stay live and installable; only new releases are blocked). It does not retroactively affect the pending Production access review.

**Fix:** Bumped `compileSdk` 35 → 36 and `targetSdk` 35 → 36 in `app/build.gradle.kts`, shipped as **versionCode 11 / 1.0.10**. Low-risk change for this codebase specifically — edge-to-edge (the main behavioral change API 36 enforces) was already handled correctly (`enableEdgeToEdge()` in `MainActivity`, fixed for the API 35 edge-to-edge requirement back in B5), and the app has no NDK/native code, no foreground services, and no other component types affected by Android 16 behavior changes.

Verified before committing, same bar as every prior release:
- `assembleDebug`, `bundleRelease` (R8 + resource shrink + signing), and `lint` all `BUILD SUCCESSFUL` with `compileSdk`/`targetSdk` 36 — no new errors, same 33 pre-existing lint warnings as before the bump.
- `jarsigner -verify` on the signed `app-release.aab`: `jar verified`, cert valid through 2053 (same keystore, unaffected by the SDK bump).
- **Real on-device sanity install** on a freshly-booted **API 36 emulator** (`Medium_Phone_API_36.0` AVD) — the first release verified on the actual target API level rather than just an older emulator/device: fresh install, granted location, confirmed `target_sdk_version=36` in `nativeloader` logs, a real forecast loaded and the animated background rendered correctly, navigated Weather → Chat → Settings (confirmed Settings shows "Version 1.0.10"), zero `FATAL EXCEPTION`/crashes in logcat across the full session. Uninstalled and emulator shut down after.

---

## Launch Checklist

- [x] Change `applicationId` away from `com.example.*` (`io.github.smenon2710.skyspeak`)
- [x] Add `isShrinkResources = true` to release build type
- [x] Move `logging-interceptor` to `debugImplementation`
- [x] Generate release keystore, back it up securely, wire into Gradle
- [x] Write and host privacy policy (GitHub Pages — https://smenon2710.github.io/weatherly/privacy.html)
- [x] Decide on monetization model (donation model — Razorpay Payment Page link added)
- [x] Build signed AAB (not APK)
- [x] Create Play Console account ($25, paid, identity verification complete)
- [x] Create app entry in Play Console (package name `io.github.smenon2710.skyspeak`) — now on "Finish setting up your app" dashboard
- [x] Fill out Data Safety form (completed via "Finish setting up your app" flow) — re-submitted 2026-07-16 to reflect the National Weather Service as a location-sharing third party (see section 4 above)
- [x] Complete content rating questionnaire (completed via "Finish setting up your app" flow — outcome: Everyone)
- [x] Store listing assets ready in `store_assets/` — 3 screenshots (1280×2560, 2:1, no alpha), 512×512 icon, 1024×500 feature graphic — verified against Play Console upload spec (upload to Play Console still needed)
- [x] Set category to Weather, write short + full description (completed via "Finish setting up your app" flow)
- [x] Finish remaining "Finish setting up your app" declarations — privacy policy URL, sign-in details, ads, target audience, government apps, financial features, health, contact details
- [x] Upload signed AAB to Internal testing track, sanity-check install — caught and fixed two real bugs this way (B4 in `IMPROVEMENTS.md`: silently-failing radar screen from a ProGuard/Moshi interaction; a stale Razorpay payment link)
- [x] *Closed 2026-10-06 (doc cleanup): the 14-day closed test completed and Production access was granted 2026-07-27.* Original entry: **In progress:** Closed testing started 2026-07-07 via track with Google Group `skyspeak-testers` as the tester list. 20-tester threshold cleared — 25 testers opted in as of 2026-07-13, continuously enrolled for 6 days. 14-continuous-day clock is running; ETA for completion ~2026-07-21 (see Release Track Requirements above)
- [x] versionCode 6 / 1.0.5 uploaded to the Closed testing track — surfaced the edge-to-edge and native-debug-symbol Play Console warnings, both since fixed (B5 in `IMPROVEMENTS.md`)
- [x] versionCode 7 / 1.0.6 published to the Closed testing track (2026-07-13) — bundles the Settings screen (items 25/35/36), a security fix for the OpenRouter key field (B9), and four layout bugs found via tester feedback and on-device testing (B6–B8, plus two header-crowding rounds)
- [x] versionCode 8 / 1.0.7 published to the Closed testing track (2026-07-16) — bundled the NWS weather-advisories feature (severity-colored cards, detail sheets, AI-chat awareness, resolution tracking), the `docs/privacy.html`/Data Safety disclosure update for the new National Weather Service data recipient (see section 4 above), and a design-audit pass (B10–B13 in `IMPROVEMENTS.md`: unit-inconsistent temp-bar colors, alert-card placement/notification-confusion fixes, and same-event/same-area alert deduplication). Did not reset the 14-day closed-testing clock (same as the versionCode 6→7 update)
- [x] **versionCode 9 / 1.0.8 — built, verified, and published to the Closed Testing track (2026-07-17).** Removes the radar map (low perceived value, plus its `osmdroid` dependency/permission/ProGuard rule) and replaces it with a full-screen animated weather background (26 real-data-driven conditions). Also fixes real rain/snow-accuracy bugs: `WeatherAdvisor.umbrella()` could recommend an umbrella on snow days; the Precipitation tile/chat context/detail chart didn't distinguish rain from snow at all; `SparklineTile` auto-scaled percentage charts so a 10–25% day and an 80–100% day looked visually identical. Two more bugs found via on-device testing of this same build, both fixed (B16/B17 in `IMPROVEMENTS.md`): a translucent "frosted glass" card fill produced visibly patchy seams (reverted to opaque cards); the animated background's rain/snow/sleet/hail/wind particles were drawn in white, invisible against light mode's pale gradient (now theme-aware).
  - [x] Signed `app-release.aab` built locally (Gradle 9.4.1 + Android Studio's bundled JBR + the project's own `weatherly-release.jks`, since this repo has no checked-in `gradlew`) and verified with `jarsigner -verify` (cert valid through 2053, matching the keystore's original validity)
  - [x] Sanity-installed the release-signed build on a running emulator (not just the AAB build succeeding) — fresh install, granted location, confirmed a real forecast loaded (South Brunswick Township, NJ), the animated background rendered correctly for the live condition, an active NWS Air Quality Alert card displayed correctly, hourly/7-day cards were fully opaque with no bleed-through, no radar icon in the header, and a clean logcat with zero crashes — the same kind of check that originally caught B4
  - [x] Screenshots re-shot 2026-07-17 against the current build — see the Store Listing Assets table above
  - [x] *Closed 2026-10-06 (doc cleanup): superseded — Closed Testing has since carried every release through versionCode 16.* Original entry: **In progress:** rollout to the `skyspeak-testers` Closed Testing track submitted in Play Console — does not reset the 14-day tester clock (same as the versionCode 6→7→8 updates)
  - [x] **Confirmed stale and fixed, 2026-07-27 (post-launch):** the live Store listing's full description was still the pre-radar-removal, pre-NWS-alerts text — verified by pasting the actual live "About this app" copy and diffing it against this doc's draft. It described a "Live precipitation radar with play/pause and a frame scrubber" (removed entirely 2026-07-17) and the old static hero gradient, while omitting the NWS severe-weather-alerts feature (shipped 2026-07-16) and the rain-vs-snow accuracy work entirely. Corrected description pasted into Play Console → Store presence → Main store listing and submitted for review. Screenshot count confirmed correct (5, matching `store_assets/`) but individual screenshot *content* wasn't independently verified beyond the count. Data safety summary card on the live listing showed only "Location" (not chat data) — not confirmed as an actual form gap vs. just an abbreviated public-facing summary; worth a direct check of the Data Safety form in Console next time it's open
- [x] **versionCode 10 / 1.0.9 — built, verified, and published to the Closed Testing track (2026-07-17).** Ships the Alert Display Redesign (B18 in `IMPROVEMENTS.md`): `AlertBannerList`/`ResolvedAlertCard` shrink to a single-line severity strip, `DetailSheet.AlertList` becomes a tappable summary-row chooser instead of stacking full alert content, and `DetailSheetContent` gains a `verticalScroll` safety net so no sheet type can silently crop content again.
  - [x] Signed `app-release.aab` built locally (same Gradle 9.4.1 + Android Studio JBR + `weatherly-release.jks` toolchain as versionCode 9) and verified with `jarsigner -verify` (`jar verified`, cert valid through 2053)
  - [x] Sanity-installed a matching signed release APK on a running emulator — fresh install, granted location, confirmed a real forecast loaded (South Brunswick Township, NJ). This location happened to be carrying two live simultaneous NWS alerts (a Severe Flood Watch + an Air Quality Alert) at build time, which made this an unusually strong sanity check: exercised the exact new alert-redesign code path end to end — the compact strip with its two severity dots, tapping through to the new `DetailSheet.AlertList` chooser, and drilling into the full `AlertDetailContent` for the Flood Watch — with zero crashes/exceptions in logcat throughout
  - [x] No store screenshot re-shoot needed — checked all 5 current screenshots in `store_assets/`; none show an active NWS alert (the weather screenshots use a non-US location, outside NWS coverage), so none are made stale by the alert UI change
  - [x] Uploaded `app-release.aab` to Play Console → Closed Testing (`skyspeak-testers` track) — does not reset the 14-day tester clock (same as versionCode 6→7→8→9)
- [x] Applied for Production access — submitted 2026-07-20, 21:50 (Play Console). Status: "We have your application for production access — we're reviewing your application form. We'll email the account owner with an update. This usually takes seven days or less, but may occasionally take longer."
- [x] **Google Play production access granted — confirmed in Play Console dashboard 2026-07-27** ("Congratulations! Your app has been granted Google Play production access"). Cleared in ~7 days, right at Google's own ETA.
- [x] **versionCode 11 / 1.0.10 promoted to Production and PUBLISHED — 2026-07-27, 6:47 PM** (Submission ID 14, promoted directly from the existing Closed Testing release rather than re-uploading the AAB, release name left as the auto-picked "11 (1.0.10)"). Play Console's Submission activity log shows status **Published** — this is SkySpeak's first-ever public Play Store release.
- [x] **Confirmed live via Play Console dashboard, ~10 minutes post-publish:** rollout at **100%** ("Latest production release · 100% · Phones and tablets, +2 more"), "You have no unpublished changes," 1 install / 100% install base, `View on Play` link active on the app header. Dashboard banner: "App update published. Users should see changes immediately, but this may take longer."
- [x] *Closed 2026-10-06 (doc cleanup): explained by the stale Internal Testing track found 2026-08-03 (see that entry); the current re-check is the versionCode 15 item below.* Original entry: **Open — needs re-check, don't assume resolved:** the dashboard's "Monitor and improve" panel still shows **"Action by 31 Aug: Update your target API level by 31 August 2026 to release updates to your app"** even with versionCode 11 (targetSdk 36) live. Most likely just Play Console's policy re-scan lagging behind a 10-minute-old release, but not yet confirmed — check **Policy → App content / Policy status** directly for the target SDK level the live release is being evaluated against, and don't consider this requirement cleared until that page confirms it.
- [ ] Ongoing: watch **Monitor and improve → Android vitals** (crash rate, ANR rate, average rating — all showing "–" as of publish, expected with only 1 install so far) over the next 1–2 weeks as real installs accumulate. This is the only crash/ANR signal available, since the app has no crash-reporting SDK of its own.
- [ ] **Android vitals flagged 5 "recommended actions" (Technical quality / User experience) within 10 minutes of the Production release going live** — none are policy violations or block publishing, but see the full investigation and fix plan in `IMPROVEMENTS.md`'s "Open — Android Vitals Findings, First Production Release (2026-07-27)" section (V1–V5). Short version: 4 of the 5 (stale `androidx.fragment` transitive version, an edge-to-edge display warning, deprecated edge-to-edge APIs, missing bitmap downsampling) all trace back to this app's AndroidX/Compose dependency stack (`compose-bom`, `core-ktx`, `activity-compose`, `glance-appwidget`, `play-services-location`) being well over a year stale — none of the flagged deprecated calls exist in this app's own source, confirmed via grep. The 5th (R8 "optimised resource shrinking") needs the correct current AGP flag confirmed before touching `build.gradle.kts`, since a wrong guess risks silently breaking the signed release build. Not yet implemented as of this checklist entry — read `IMPROVEMENTS.md` before starting that work.
- [x] **versionCode 11 / 1.0.10 — built, verified, and ready to upload (2026-07-21).** Bundles three things beyond versionCode 10: the Android 16 (API 36) target SDK compliance fix (`compileSdk`/`targetSdk` 35 → 36, see the section above), and two light-theme hero-legibility bug fixes (B20/B21/B22 in `IMPROVEMENTS.md`) — hero text color contrast against `WeatherBackground`'s animated scene, hero font weight, and a follow-up contrast fix for night+cloudy conditions specifically, the last one caught by this release's own sanity-install process rather than user report.
  - [x] Signed `app-release.aab` built via `bundleRelease` (Gradle 9.5.0 + AGP 9.3.0 + Android Studio JBR + `weatherly-release.jks`) and verified with `jarsigner -verify` (`jar verified`, cert valid through 2053)
  - [x] Sanity-installed the actual signed release APK (`assembleRelease`, same signing/R8/minification as the AAB) on a fresh API 36 emulator — Franklin Park, NJ. First pass caught B22 live: at this location's real (nighttime) local time, Overcast text was still using the light-backdrop dark-text pair against what `conditionGradient` actually paints as a dark navy sky, pixel-sampled at ~2.3:1 contrast. Fixed, rebuilt, reinstalled, reverified on the identical repro (~4.68:1 after). Then navigated Weather → Chat → Settings (Settings correctly showed "Version 1.0.10") with zero crashes throughout
  - [x] Uploaded `app-release.aab` to Play Console → Closed Testing (`skyspeak-testers` track), 2026-07-22 — does not reset the 14-day tester clock (same as versionCode 6→7→8→9→10). Uploaded ahead of Production access being granted, as a real-tester safety net for the hero-fix UI changes before this becomes the first-ever Production release — not a hard requirement, since the closed-testing tenure gate was already cleared before the Production access application, and Google's own Android 16 notice treats testing tracks as optional ("you can test your app using internal, closed, or open testing" before publishing to production)
  - [x] *Closed 2026-10-06 (doc cleanup): superseded by the versionCode 15 policy re-check below.* Original entry: Confirm in Play Console that the "App must target Android 16" policy issue clears once this build is live on the track
- [x] **Discovered 2026-08-03 — the target-API warning was still live a full week after versionCode 11's Production publish**, now with specific text: "Your highest non-compliant target API level is Android 15 (API level 35)." Specific enough to rule out re-scan lag. Root cause, confirmed via Play Console's "Latest releases and bundles" screen: the **Internal Testing track had never been updated past versionCode 4 (1.0.3, targetSdk 35)** — still "Available to internal testers," 0% install base, but an active release. Google's target-API policy check evidently scans every active track, not just Production, so a forgotten Internal Testing release kept tripping the warning even with versionCode 11 (targetSdk 36) at 100% on Closed Testing and Production.
- [x] Attempted to fix by promoting versionCode 11 to Internal Testing directly. Blocked two ways: uploading the same AAB as a new artifact failed ("Version code 11 has already been used" — Play Console requires versionCodes unique app-wide, not per-track), and "Promote release" from Closed Testing/Production didn't list Internal Testing as a destination (promotion only goes "up" the ladder). **Process fix, applies to every release from here on: upload to Internal Testing first, then promote up through Closed Testing → Production** — the reverse of how versionCode 6 through 11 were all actually shipped (uploaded straight to Closed Testing, Internal Testing left stale).
- [x] **versionCode 12 / 1.0.11 — built and verified 2026-08-03.** Bundles the fix for three of the five Android Vitals findings (V1–V3): dependency bump across `compose-bom`, `core-ktx`, `activity-compose`, `lifecycle-runtime/viewmodel-compose`, `play-services-location`, plus AGP 9.3.0 → 9.3.1 (see `IMPROVEMENTS.md`'s "Dependency Refresh" section for exact versions and why the very latest `core-ktx`/`lifecycle` releases had to be rejected — both now require `compileSdk 37`). `assembleDebug`/`lint`/`bundleRelease` all `BUILD SUCCESSFUL`, `jarsigner -verify` → jar verified (cert valid to 2053-11-16), `assembleRelease` produced a signed installable APK. On-device sanity install performed by the user directly (no device/emulator available in the agent's own environment for this release): confirmed version string, clean Weather/Chat/Settings navigation, location permission flow, theme/unit toggles, edge-to-edge rendering, and chat streaming, no crashes. One pre-existing widget layout bug found during the sanity pass (B24 in `IMPROVEMENTS.md`) — confirmed unrelated to this release's changes, deferred to the next (widget-redesign) release.
- [x] **Uploaded to Internal Testing, 2026-08-03** — `app-release.aab` (versionCode 12) rolled out successfully, per the corrected sequencing above (Internal Testing first this time). Console flagged one new non-blocking warning during upload — "This App Bundle contains native code, and you've not uploaded debug symbols" — investigated and confirmed benign before proceeding; see `IMPROVEMENTS.md`'s Dependency Refresh section for the root cause.
- [x] Promoted 12 (1.0.11) → **Closed testing - Track_1** via "Promote release" (same artifact, no re-upload, no versionCode conflict) — confirmed good.
- [x] Promoted 12 (1.0.11) → **Production**, staged rollout starting at 20% (2026-08-03), rather than the first-launch release's immediate 100% — this is the app's first post-launch Production update, so a staged rollout was used deliberately to leave a window for Vitals to surface anything before full exposure.
- [x] **Checked Android Vitals at 20% rollout (4 installs):** user-perceived crashes and ANRs both flat at 0 for the full Aug 3–4 window; crash rate/ANR rate showed "Data unavailable" (Play Console needs more session volume than 4 installs provides before it computes a rate); "Issues affecting the most users" — no results. Clean so far, though not a strong statistical signal given the tiny sample.
- [x] **Increased rollout to 100%, 2026-08-04** — given the clean vitals data so far and this release's low functional risk (dependency-version bump only, no behavior/feature changes, already sanity-tested on-device before shipping). versionCode 12 / 1.0.11 is now fully live in Production.
- [x] *Closed 2026-10-06 (doc cleanup): superseded by the versionCode 15 policy re-check below.* Original entry: Re-check **Policy → App content / Policy status** now that all three tracks (Internal, Closed, Production) are on versionCode 12 / Target SDK 36, to confirm the Android 16 warning has actually cleared.
- [x] *Closed 2026-10-06 (doc cleanup): superseded — Vitals watching carries forward to the current release.* Original entry: Watch Android Vitals over the following days as real install volume grows past what 4 installs can tell you — this is when the crash/ANR rate numbers should actually start populating.
- [x] **versionCode 13 / 1.0.12 — built and verified 2026-08-04.** Bundles the remaining two Android Vitals fixes (V1: `androidx.fragment` pin; V5: `optimization { enable = true }` DSL, both confirmed via direct experimentation, not guessed) plus a full widget redesign: alert indicator, condition-aware gradient background, real app icons replacing system emoji, a user-controlled transparency setting (Settings → Widget Background), a new `TALL` breakpoint and `defaultWeight()`-based layout fix for B24 (the widget's blank-space bug), a `HourEntry.feelsLikeC` model addition, and XLARGE detail rows with more vivid widget-only icon colors (design referenced from another weather app's widget, using this app's own wording). Full detail in `IMPROVEMENTS.md`'s "versionCode 13: Vitals Fixes + Widget Redesign" section. Verified: `assembleDebug`/`lint`/`bundleRelease`/`assembleRelease` all `BUILD SUCCESSFUL`, all 26 existing unit tests still pass (relevant since `HourEntry` is a shared model), `jarsigner -verify` → jar verified, installed and smoke-tested (launch, navigation, Settings toggle) directly via `adb` against a real emulator with zero crashes in logcat.
- [x] **Widget visual QA completed 2026-08-13.** A debug-only `WidgetQaActivity` harness (self-hosts `WeatherWidget` via a real `AppWidgetHost`, no launcher drag/drop needed — left in the repo, reusable, `app/src/debug/`) rendered the widget across its size breakpoints with real network data. See `IMPROVEMENTS.md`'s "Completed (investigation) — Widget Visual QA, versionCode 13" for full detail.
- [x] **Cache-reuse bug — fixed and verified.** `WeatherWidget.loadWeather()` was creating a fresh `WeatherRepository` (and its 30-minute cache) on every `provideGlance()` call — fixed with a shared companion-object instance. Verified via `assembleDebug`/`lint`/the full unit test suite passing, and by re-running the QA harness and confirming every tier after the first now resolves within 6s instead of needing the full 25-50s fetch every time.
- [x] **Breakpoint downgrade — fixed and verified, in two passes.** Pass 1: added a `MARGIN` constant to `WeatherWidget.kt` shrinking every breakpoint except SMALL below its true target size, giving Responsive matching headroom against whatever inset it was failing to clear. Binary-searched the value with the QA harness: 8dp wasn't enough (MEDIUM still downgraded); 16dp fixed selection for all six tiers — but then clipped content in MEDIUM/TALL/WIDE/LARGE, since shrinking the declared size also shrinks the layout canvas those composables were tuned to fit (Glance can't decouple the two). Pass 2: tightened padding, spacing, and font sizes throughout those four composables (and the shared Focus/header/strip composables they call) to fit the smaller canvas. Re-ran the QA harness at every breakpoint's original target size afterward: **all six tiers now render their own correct layout with no clipping**, confirmed visually. Not independently verified: the MORNING/NIGHT variants of the shared Focus composables (only DAYTIME was checked — no root access on this AVD to change the system clock), though DaytimeFocus was the more cramped of the three originally and renders clean now, so there's reasonable but unconfirmed confidence in the other two. `assembleDebug`/`lint`/the full unit test suite/a full signed `bundleRelease` all pass. Full detail in `IMPROVEMENTS.md`.
- [x] *Closed 2026-10-06 (doc cleanup): fixed 2026-08-24 — the widget now renders `ForecastCache` first and refreshes behind it (see `IMPROVEMENTS.md`, "Widget Stale-While-Revalidate").* Original entry: **No stale-while-revalidate — confirmed real, NOT fixed.** The widget always blocks on a fresh network fetch before showing anything, even when `ForecastCache` has valid recent data sitting right there. The cache-reuse fix means this now only bites on a fresh process (reboot, app update, low-memory kill) rather than on every single update, but it's still a real gap — up to a minute of blank spinner on a fresh process despite good cached data being instantly available.
- [x] **Three more bugs found and fixed via real on-device testing (Pixel 9 Pro, 2026-08-13)**, after sideloading the versionCode 13 build with the fixes above:
  - Long location names were hard-clipped mid-character (Glance's `Text` has no ellipsize support at all) — fixed by showing only the city name in the widget.
  - The widget mirrored whatever city was last searched in-app instead of the device's actual current location — fixed by always resolving live GPS.
  - Added a manual refresh glyph (30-min auto-refresh already existed but can't be sped up). Hit a genuine, not-fully-explained Glance/RemoteViews bug where a custom bitmap icon rendered as entirely invisible in one specific spot despite being provably correct — worked around with a `Text`-based glyph instead, which renders reliably. Full story in `IMPROVEMENTS.md`.
  - All re-verified via the QA harness (all six tiers, no clipping, refresh glyph present); `assembleDebug`/`lint`/unit tests/a full signed `bundleRelease` all pass. **Not yet verified**: that tapping the refresh glyph on a real device actually triggers a refresh — needs a real tap, not just a visual check.
- [x] **versionCode 13 / 1.0.12 uploaded to Internal Testing, then promoted to Closed Testing — Track_1 (2026-08-13).** Source committed (`224f84d` on top of `5b4b529`) and pushed to `origin/main` before upload. Followed the corrected sequencing (Internal Testing first, direct upload since this versionCode had never been uploaded to any track; then "Promote release" up to Closed Testing — same artifact, no re-upload, no versionCode conflict).
- [x] **versionCode 13 / 1.0.12 promoted to Production (2026-08-13).** Same day as the Internal Testing upload and Closed Testing promotion — went Internal → Closed → Production without an extended observation window on Closed Testing this time. Watch Android Vitals on Production over the following days, same as every prior release. Known still-open items, none release-blocking but worth watching for as real installs accumulate: no stale-while-revalidate (widget blocks on a fresh fetch on a cold process instead of showing cache immediately), the MORNING/NIGHT widget focus variants unverified beyond DAYTIME, and the manual-refresh button's actual tap-to-refresh behavior unverified on a real device (only its visual presence was confirmed via the QA harness).
- [x] **versionCode 14 / 1.0.13 — built and verified 2026-08-24.** Bundles a full round of widget real-device polish (B27–B31 in `IMPROVEMENTS.md`, found and fixed via direct testing on the user's own Pixel 9 Pro, not just the emulator): XLARGE's empty-space fix (3-day outlook, later removed again per user feedback), LARGE-tier clipping fix (B28), the `Column container cannot have more than 10 elements` Glance bug root-caused and fixed (B29 — traced to `MorningFocus`/`DaytimeFocus`/`NightFocus` flattening multiple elements into `MediumWidget`/`TallWidget`'s parent Column with no wrapper of their own), and a second real-device feedback round (B30/B31): 6 hourly entries on LARGE, theme-aware temperature-based text colors matching the in-app forecast bars, a real "Updated Xm ago" clipping bug fixed (`TallWidget`/`MediumWidget` both overflowing their own nominal sizes), and unified hourly time/temperature text to one consistent large size across every tier. Verified: `assembleDebug`/`lint`/`test` (26/26 passing) all `BUILD SUCCESSFUL`; `bundleRelease`/`assembleRelease` both `BUILD SUCCESSFUL`; AAB verified via `jarsigner -verify` → `jar verified` (same keystore, cert valid to 2053-11-16); APK verified via `apksigner verify` → verifies (v2 scheme); `aapt2 dump badging` confirmed `versionCode='14' versionName='1.0.13'` embedded correctly. Sanity-installed the actual signed release APK directly on the user's real Pixel 9 Pro via `adb` (not just the emulator) — Weather/Chat/Settings all navigated cleanly, Settings confirmed "Version 1.0.13", zero exceptions in logcat, and the real home-screen widget (showing genuinely stale cached data, "Updated 15h ago") confirmed the full B27–B31 fix chain working correctly in the wild: 6 color-coded hourly entries, no 3-day outlook, staleness label visible.
- [x] **Uploaded to Internal Testing, 2026-08-24.**
- [x] **Promoted 14 (1.0.13) → Closed testing - Track_1 (2026-08-24)** via "Promote release" (same artifact, no re-upload, no versionCode conflict).
- [x] **versionCode 14 / 1.0.13 promoted to Production.** Held on Closed Testing for a monitoring period first (unlike versionCode 13's same-day Internal → Closed → Production), then promoted via Play Console → Production → Promote release once ready.
- [x] *Closed 2026-10-06 (doc cleanup): superseded — stale-while-revalidate was fixed 2026-08-24 and Vitals watching carries forward to the current release. The MORNING/NIGHT widget variants and the refresh button's tap behaviour were not recorded as verified on a real device.* Original entry: Watch Android Vitals on Production over the following days, per the usual process. Known still-open items carried over from versionCode 13, none release-blocking but worth re-checking now that versionCode 14 is the live release: no stale-while-revalidate (widget blocks on a fresh fetch on a cold process instead of showing cache immediately), the MORNING/NIGHT widget focus variants unverified beyond DAYTIME, and the manual-refresh button's actual tap-to-refresh behavior unverified on a real device (only its visual presence was confirmed via the QA harness).
- [x] **versionCode 15 / 1.0.14 — built and verified 2026-09-01.** A new feature (local time in the hero and locations sheet) plus six real bug fixes, all driven by direct real-device reports rather than inspection alone — see `IMPROVEMENTS.md`'s versionCode 15 entry for full detail on each: humidity detail sheet jumping on scroll (`ModalBottomSheet` partial-expansion stop fighting the content's own `verticalScroll`), an OpenRouter model-override exploit (any user on the shared build-time key could redirect calls to a paid model), chat markdown showing as literal asterisks (client-side rendering added — a prompt-only fix wasn't reliable enough), off-topic chat messages burning a real billed OpenRouter call before being declined, light-mode hero legibility for H/L and feels-like (three escalating rounds — a night/rain-and-snow color gap, then a genuinely under-WCAG-floor color the code's own doc comment had described as already fixed, then a text-shadow for the residual gap flat-color contrast math can't solve against an *animated* background), and a spurious "Couldn't connect" network error that turned out to be `WeatherRepository.getWeather()` catching and swallowing a normal Kotlin coroutine `CancellationException` and misreporting it as a network failure — found by adding exception logging after a real user report survived a manual retry, not by guessing. Verified: `assembleDebug`/`lint`/`test` all `BUILD SUCCESSFUL` (one new lint warning introduced and fixed in the same session — `ConstantLocale` in the new `util/LocalTime.kt`); `bundleRelease`/`assembleRelease` both `BUILD SUCCESSFUL`; AAB verified via `jarsigner -verify` → `jar verified` (same keystore, cert valid to 2053-11-16); APK verified via `apksigner verify` → verifies (v2 scheme); `aapt2 dump badging` confirmed `versionCode='15' versionName='1.0.14'` embedded correctly. Every fix was sideloaded and sanity-tested individually on the reporting user's real Pixel 9 Pro as it shipped (signature-matched release builds updating in place over the Play Store install, no data loss) rather than batched and tested once at the end — the final combined build was then also confirmed working end-to-end via a real screenshot at Atlantic City, NJ, at night, during genuinely rainy/Overcast conditions with an active NWS Severe Thunderstorm Watch, showing local time, the alert banner, and legible hero text together in one shot.
- [x] **Uploaded to Internal Testing (2026-09-01)**, per the corrected sequencing established after versionCode 11's target-SDK policy-check surprise (see the "Discovered 2026-08-03" entry above) — Internal Testing first, direct upload since this versionCode had never been uploaded to any track. Play Console's pre-submission checks reported no blocking issues.
- [x] **Promoted 15 (1.0.14) → Closed testing - Track_1 (~2026-09-03)** via "Promote release" (same artifact, no re-upload, no versionCode conflict) — confirmed via Play Console dashboard (Closed testing → Track_1 showing "15 (1.0.14)," 33 hours before the 2026-09-04 dashboard check below).
- [x] **versionCode 15 / 1.0.14 promoted to Production and confirmed live at 100% rollout (~2026-09-04)** — confirmed via Play Console dashboard screenshot: "Latest production release · 15 (1.0.14) · 2 hours ago," roll-out percentage 100%. Total release installs / install base both read 0 / 0.0% at check time (too fresh to have accumulated any; 20 installs shown is the cumulative app total across all releases). Release crash rate / ANR rate both "–" (no data yet). **This supersedes versionCode 11 (1.0.10) as the live Production release** — do not report versionCode 11 as current in any future session; see the superseded entry above and `CLAUDE.md`'s launch-status section (also updated this session).
- [ ] Watch Android Vitals (crash rate, ANR rate, average rating) on versionCode 15 over the following days/weeks as real install volume accumulates — both currently unpopulated ("–"), same pattern as every prior fresh release.
- [ ] Re-check **Policy → App content / Policy status** now that Internal, Closed, and Production all carry versionCode 15 / targetSdk 36, to confirm no stale-track policy warning resurfaced (the same class of issue that bit versionCode 11 — see "Discovered 2026-08-03" above).
- [ ] **Android Vitals findings investigated 2026-09-01, both tagged to release 14 (1.0.13), neither release-blocking:**
  - *"Edge-to-edge may not display for all users" / "app uses deprecated APIs" (`Window.setStatusBarColor`/`setNavigationBarColor`/`LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`)* — deobfuscated via the release build's own R8 mapping file: the flagged calls originate entirely from `androidx.activity`'s own `EdgeToEdgeApi26`/`EdgeToEdgeApi29`/`EdgeToEdgeApi35` internal classes (`enableEdgeToEdge()`'s own backward-compatibility shim for API 26–34, where the modern edge-to-edge API doesn't exist), not from this app's code. Confirmed `androidx.activity:activity-compose:1.13.0` (the current pin) is already the latest stable release — no newer version to bump to. Effectively unactionable without dropping `minSdk` below 35 entirely, which isn't worth it. Likely affects most apps using `enableEdgeToEdge()` for pre-Android-15 support.
  - *"Optimised resource shrinking isn't enabled"* — `app/build.gradle.kts`'s `optimization { enable = true }` (added for versionCode 13) is, per AGP's own DSL source (`com.android.build.api.dsl.Optimization`), documented to enable both code shrinking and resource optimization together, matching the existing code comment. Why Play Console still flags it for release 14 is unresolved — possibly the legacy `isShrinkResources = true` line (kept alongside the new DSL for a lower-risk, additive change) is taking precedence over the newer AAPT2-based "optimized" resource shrinker specifically. Not investigated further this session (non-blocking, would need a real upload/re-scan cycle to test any change) — worth a dedicated experiment in a future release: try removing the legacy line and confirming the optimized shrinker's build output artifacts change before re-checking Vitals.

---

## Planning: Shipping the Notifications Feature to Production (planned 2026-09-09; live in Production at 100%, confirmed 2026-10-27)

> Not a decision, not started — a plan to work from. Covers the background-alert/weather-status
> notifications built this session (`WeatherAlertWorker`, `ACCESS_BACKGROUND_LOCATION`, the two
> Settings toggles, the missing-permission prompt), currently sideload-only. See
> `NOTIFICATIONS_ROADMAP.md` for the feature's own design history — this section is specifically
> about the path to Production, which that doc deliberately deferred.

### The core gate: Google Play's Background Location Policy

This is the one item that can single-handedly block the whole release, so it comes first.
`ACCESS_BACKGROUND_LOCATION` is one of Google Play's "restricted permissions" — shipping an app
that requests it requires completing a **separate declaration in Play Console** (Policy → App
content → Permissions), on top of the ordinary app review:
- Must justify why the feature genuinely needs *background* access, not just foreground —
  straightforward here, since the entire point is checking weather while the app is closed.
- Historically requires a short screencast demonstrating the feature in actual use, showing the
  background-location-dependent behavior.
- This review is separate from, and can take longer than, ordinary release review — budget real
  calendar time, not just a build-and-upload cycle.
- A rejection blocks *this* release specifically until resolved and resubmitted, not necessarily
  the whole app, but plan for the possibility of a round-trip.

**Do this first, before investing further polish time** — if this comes back with pushback on the
justification, it reshapes everything below it (e.g., might argue for scoping v1 to alert
notifications only, dropping the ongoing status notification, if that reads as the harder case to
justify).

### Technical pre-flight (must happen before any Play Console work)

- [x] **R8/WorkManager risk — fixed and verified, 2026-09-09.** Added
  `-keep class com.example.weatherly.notifications.** { *; }` to `proguard-rules.pro` (matching
  the existing pattern for `data.model.**`). Built a real signed `assembleRelease` (R8 minified,
  `weatherly-release.jks`), verified via `apksigner verify` (V2 signer, matches the existing
  keystore) and `aapt2 dump badging`. Installed on the reporting user's real device — required
  uninstalling the previously-installed debug build first (different signing key, confirmed via
  a clean `INSTALL_FAILED_UPDATE_INCOMPATIBLE` before proceeding, not assumed) — and confirmed
  live: enabling "Weather Status Notification" produced `WM-WorkerWrapper: Starting work for
  com.example.weatherly.notifications.WeatherAlertWorker` → `Worker result SUCCESS` (unmangled
  class name) and a real posted notification via `dumpsys notification`, matching every prior
  debug-build test exactly. The one genuine unknown this pre-flight item existed to catch is
  closed.
- [x] `versionCode`/`versionName` bumped 15/1.0.14 → 16/1.0.15, 2026-09-09 — fully re-verified at
  the new numbering (not just `assembleDebug`): fresh `assembleRelease`, `apksigner verify` (same
  keystore), `aapt2 dump badging` confirming `versionCode='16' versionName='1.0.15'` embedded
  correctly, installed as an in-place update on the real device (same signing key as the prior
  test build, no uninstall needed this time — app data/prefs persisted through the update
  correctly), Settings → About confirmed "Version 1.0.15" in the running app, and the
  WeatherAlertWorker → SUCCESS → posted-notification chain reconfirmed end to end on this exact
  build via `dumpsys`.
- [x] **Full standard release verification — done 2026-10-05, on commit `aa8540c`** (AGP 9.4.1;
  includes the alert-tracking fixes, the background-location disclosure flow, the ask-once
  battery prompt and the `Locale.US` time-label fix made the same day — see `CLAUDE.md`). Clean
  build: `test` (43/43 — `WeatherAdvisorTest` 38, new `AlertTrackerTest` 5), `lint` (54 warnings,
  no errors), `bundleRelease` and `assembleRelease` all `BUILD SUCCESSFUL`. `jarsigner -verify` on
  the AAB → `jar verified` (cert valid to 2053-11-16). `apksigner verify` on the APK → verifies
  (v2), signer SHA-256 matching `weatherly-release.jks`. `aapt2 dump badging` →
  `versionCode='16' versionName='1.0.15'`, minSdk 26, targetSdk 36. `WeatherAlertWorker` kept its
  unmangled name through R8 (checked in the dex and `mapping.txt`).
- [x] **Sanity install of that release APK on the API 36 emulator, 2026-10-05.** Replaced an old
  debug build there (signature mismatch). Clean launch with zero app crashes in logcat; city
  search returned results and a full forecast loaded (Miami); turning Alert Notifications on
  showed the notification prompt → the in-app "Allow background location?" disclosure → the
  system page offering "Allow all the time"; after granting, Settings showed "Granted"; the
  "Allow background location" button was absent while both toggles were off; `WeatherAlertWorker`
  ran and returned SUCCESS. **Not covered there:** the headless emulator never produced a location
  fix, so current-location loading and an actually-posted alert/status notification were not
  exercised.
- [x] **Same APK installed on the Pixel 9 Pro, 2026-10-05**, as an in-place update over the
  2026-09-09 release-signed test build (same versionCode, app data kept). Launched with no crash
  in logcat; nothing was checked visually (the screen capture came back black — phone likely
  locked). Notification, fine-location and background-location permissions were already granted
  on this phone from the earlier testing.
- [x] **Re-verified 2026-10-05 on commit `d83ee1f`** (adds the Forecast Insight briefing — see
  `CLAUDE.md`; supersedes the `aa8540c` artifacts above. **Itself superseded the same day:** the
  next commit reworked the briefing's "Looking ahead" section, so rebuild and re-run these checks
  from the current `main` before uploading). Same clean
  build and checks: `test` 51/51 (`WeatherAdvisorTest` 38, `AlertTrackerTest` 5,
  `ForecastBriefingTest` 8), `lint` 54 warnings / no errors, `bundleRelease` + `assembleRelease`
  `BUILD SUCCESSFUL`, `jarsigner -verify` → `jar verified`, `apksigner verify` → verifies (v2,
  same keystore SHA-256), `aapt2` → `versionCode='16' versionName='1.0.15'`, targetSdk 36,
  `WeatherAlertWorker` kept by R8, briefing and disclosure text present in the dex. Installed on
  the Pixel 9 Pro in place and launched with no crash in logcat. **No visual check of this
  build anywhere:** the phone was locked, and the emulator's system process hung before the
  sheet could be opened — no emulator sanity pass was completed for `d83ee1f`.
- [x] **Re-verified 2026-10-05 on commit `6a25d2e`** (the "Looking ahead" rework) — **this is the
  current build to upload.** Same clean build and checks as the two entries above: `test` 54/54
  (`WeatherAdvisorTest` 38, `AlertTrackerTest` 5, `ForecastBriefingTest` 11), `lint` 54 warnings /
  no errors, `bundleRelease` + `assembleRelease` `BUILD SUCCESSFUL`, `jarsigner -verify` →
  `jar verified`, `apksigner verify` → verifies (v2, same keystore SHA-256), `aapt2` →
  `versionCode='16' versionName='1.0.15'`, targetSdk 36, `WeatherAlertWorker` kept by R8, new
  briefing text present in the dex. Installed on the Pixel 9 Pro in place; launched with no
  crash in logcat. **Still no visual check of this build** (phone locked; no emulator pass).
- [x] **Re-verified 2026-10-05 on commit `5142dc6`** (one small change after the hand check
  below: turning Alert Notifications off now clears the background tracked-alert list) — **this
  is the current build to upload.** Same clean build and checks: `test` 54/54, `lint` 51
  warnings / no errors, `bundleRelease` + `assembleRelease` `BUILD SUCCESSFUL`,
  `jarsigner -verify` → `jar verified`, `apksigner verify` → verifies (v2, same keystore
  SHA-256), `aapt2` → `versionCode='16' versionName='1.0.15'`, targetSdk 36,
  `WeatherAlertWorker` kept by R8. Installed on the Pixel 9 Pro in place; launched with no crash
  in logcat (the app's only warning lines were two Android runtime "Missing inline cache" JIT
  notices, which are harmless), and a screen capture showed a current-location forecast loaded
  (Franklin Township, NJ). The hand check below was done on `6a25d2e`, not this
  build; the one changed behaviour (off → on again does not announce stale "ended" alerts) has
  not been exercised on a device.
- [x] **Re-verified 2026-10-05 on commit `f280b5f`** (adds: an immediate background check as
  soon as background location is granted, and system Back from Settings returning to the weather
  screen instead of closing the app) — **this is the current build to upload**, superseding the
  `5142dc6` entry below. Same clean build and checks: `test` 54/54, `lint` 54 warnings / no
  errors, `bundleRelease` + `assembleRelease` `BUILD SUCCESSFUL`, `jarsigner -verify` →
  `jar verified`, `apksigner verify` → verifies (v2, same keystore SHA-256), `aapt2` →
  `versionCode='16' versionName='1.0.15'`, targetSdk 36, `WeatherAlertWorker` kept by R8.
  Installed on the Pixel 9 Pro in place: launched with no crash, Back from Settings returned to
  the weather screen. The two fixes were exercised over adb on the same phone just before, on a
  release build of the same source: granting "Allow all the time" from the Weather-screen
  reminder and from Settings (one toggle only) each started a worker run at once, with the
  status notification posted ~15 seconds later; the disclosure dialog appeared on toggle-on; no
  reminder or grant button appeared with both toggles off; turning a toggle off removed the
  ongoing notification.
- [x] **versionCode 16 / 1.0.15 (`f280b5f`) uploaded to Internal Testing and rolled out,
  2026-10-05 12:01** — Console shows "Available to internal testers". Only message at upload:
  the usual non-blocking "contains native code, no debug symbols" warning
  (`libandroidx.graphics.path.so`, from Compose — same as versionCode 12 onward). Console did
  **not** raise the background-location or battery-optimization permissions at this stage.
- [x] **Location permissions declaration filled in, 2026-10-05.** It appeared under App content →
  "Need attention" once the Internal Testing release was live. Console now lists it under
  "Actioned" as **"Ready to send for review"** — i.e. saved but not yet submitted — covering
  `ACCESS_BACKGROUND_LOCATION`, `ACCESS_COARSE_LOCATION` and `ACCESS_FINE_LOCATION`. Answers
  used: app purpose (weather app: conditions, forecast, NWS alerts for the user's location);
  feature needing background location (Alert Notifications, opt-in, ~30-minute on-device check
  with the app closed, no server, in-app disclosure first; also updates the optional status
  notification); and the screencast link.
- [x] **Data Safety form reviewed in Console, 2026-10-05** — no background option exists; no
  change needed (see section 4).
- [x] **Store description pasted into Console's Main store listing, 2026-10-05** — the draft above,
  with the privacy-policy line corrected.
- [x] **Declaration and listing changes sent for review, 2026-10-05** (developer-reported, via
  Publishing overview). Awaiting Google's result — the location declaration review is separate
  from release review and has historically taken from a few days to 2+ weeks; the outcome is
  emailed to the account owner.
- [x] **Declaration screencast recorded and uploaded, 2026-10-05.** 60 s, recorded on the
  Pixel 9 Pro on the `5142dc6` build — before the immediate-check fix, so it enables a second
  toggle after granting to trigger the notification; still an accurate depiction of the flow.
  Personal details on the test device (home screen, other apps' notifications, quick-settings
  tiles, town name) were blurred before upload. Uploaded to YouTube as an unlisted video titled
  "SkySpeak – Background location demo" on the developer's channel. **The link is deliberately
  not written here:** this repo is public (it has to be, for the privacy-policy page), and an
  unlisted link is only private while it stays unpublished. Find it in YouTube Studio. YouTube
  published it as a Short; use the standard `youtube.com/watch?v=…` form of the link in the Play
  Console declaration (confirmed working by the developer) so it opens in the normal player.
- [x] **Hand-checked on the Pixel 9 Pro by the developer, 2026-10-05, on the `6a25d2e` release
  build** — reported good, covering the five checks asked for: the Forecast Insight sheet's new
  sections (including "Looking ahead") read well and fit; a current-location forecast loads; the
  Weather Status notification appears with the app closed; the battery-optimization dialog stays
  gone after "Not Now"; and, after setting location back to "While using the app", the
  Weather-screen reminder shows the new disclosure and leads to "Allow all the time". This is the
  visual check the three build entries above were missing.
- [x] **versionCode 16 / 1.0.15 promoted to Closed testing - Track_1 and published, 2026-10-05
  1:44 PM** (Submission ID 26, status "Published" — from the Submission activity screenshot of
  2026-10-06). Same artifact as Internal Testing. The store-listing change is Submission ID 25
  (2026-10-05 12:23 PM), also "Published".
- [x] **versionCode 16 / 1.0.15 promoted to Production and sent for review, 2026-10-06 12:12 PM**
  (Submission ID 27, status **"In review"** as of that day). Same artifact (`f280b5f`). This went
  in ahead of two steps in the Sequencing list below: R1 (next item) is unfixed and in this
  build, and no non-Pixel tester has reported on the notifications. versionCode 17 has not been
  started.
- [x] **versionCode 16 / 1.0.15 published in Production at 100% rollout** — confirmed 2026-10-27
  from the Submission activity screen (Submission 27: "Published") and the developer's report of
  the full rollout shown in Play Console. The exact publish date wasn't recorded (between
  2026-10-06 and 2026-10-27). The planned staged rollout was not used. Publication implies the
  Location permissions declaration was accepted. versionCode 15 is superseded.
- [x] **App content checked, 2026-10-06** (screenshots): "Need attention" is empty ("You've
  caught up with everything"); "Actioned" lists 11 declarations, with Location permissions last
  edited 5 Oct 2026 and Data safety 16 Jul 2026. Console shows no issue against the location
  declaration. That is not the same as an approval notice — none has been recorded; watch the
  account owner's email and the Submission 27 result.
- [ ] **Found by a code read-through 2026-10-05, not fixed, present in this build:** a failed
  NWS request is treated as "no alerts", so the background worker can post a false "\<event\> has
  ended" notification for an alert still in effect, and then re-announce it. Was meant to be
  fixed before promoting to Production; the build went to Production without it and is live at
  100%, so the fix now ships as versionCode 17. **Fixed on `main` 2026-10-27 (`f3a07a5`), not yet checked on a device** — see the R1 row in `IMPROVEMENT_BACKLOG.md`. See `IMPROVEMENT_BACKLOG.md` (R1),
  which also lists the lower-priority findings (R2–R8) and privacy-policy wording to correct.
- [ ] **Not tested anywhere:** the path for a user who never granted ordinary location (the
  disclosure's "Continue" should ask for foreground location first, then background). Also not
  yet observed: a real severe-alert notification, and an NWS update arriving without a false
  "ended" notification — both need a live alert at the device's location; `AlertTrackerTest`
  covers the logic.
- [x] Manifest permissions read against the built APK, 2026-10-05: `POST_NOTIFICATIONS`,
  `ACCESS_BACKGROUND_LOCATION` and `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` are present as intended.
  The merged manifest also carries `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`
  and `FOREGROUND_SERVICE`, added by WorkManager rather than declared by this app — expect them
  in Play Console's permission list.

### Testing gap: this has only ever run on one Pixel

Every test this session — the emulator work and the real-device work — happened on a Pixel
(stock Android, relatively lenient background-execution policy) or a Pixel-class emulator. OEM
skins with aggressive battery/background management (Samsung, Xiaomi, OnePlus, and others) are
well known to kill or throttle background `WorkManager` jobs far more aggressively than stock
Android, independent of anything this app does correctly. Before Production:
- [ ] Recruit at least a few Closed Testing testers specifically to exercise the notification
  toggles on non-Pixel hardware, and report back whether checks actually fire on their normal
  daily-use schedule (not just immediately after toggling, which this session's testing already
  covers well). Real non-Pixel device access still hasn't happened — this remains open.
- [x] **Mitigation shipped, 2026-09-09** (doesn't replace the testing above, but reduces the
  real-world failure rate regardless of what it finds): a battery-optimization exemption nudge.
  `PowerManager.isIgnoringBatteryOptimizations()` + `Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`
  (the standard, Google-documented one-tap request for apps with genuine background work), surfaced
  two ways — a new Settings → "Battery Optimization" card, and a second tier on the same
  proactive Weather-screen dialog that already catches missing Background Location (shown only
  once that's resolved, so at most one setup dialog appears at a time). Verified end-to-end on a
  real release build: the real system "Let app always run in background?" dialog fires correctly,
  granting it updates `dumpsys deviceidle whitelist` immediately, and both the in-app dialog and
  the Settings card correctly stop asking once exempted.
  - **New Play Store policy consideration, found via `./gradlew lint` (not just `assembleDebug`,
    which doesn't run this check):** Android's own `BatteryLife` lint rule flags
    `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` as a Play Store Content Policy-reviewed permission —
    same general shape as `ACCESS_BACKGROUND_LOCATION`'s review, though not necessarily as heavy.
    Left as a visible (non-blocking) lint warning rather than suppressed, since it's a genuine,
    correct reminder for whoever handles Play Console submission — this app's real background
    notification use case is a legitimate justification, but that case needs making explicitly
    when the time comes, not assumed.

### Data Safety form + Privacy Policy updates

- [x] **Data Safety form draft updated, 2026-09-09** (see section 4 above): both Location rows now
  call out background collection, scoped to the two opt-in notification features, third-party
  recipients unchanged (Open-Meteo, NWS). Still needs the actual live-Console submission — this is
  a doc draft, not yet pasted into Play Console — and one open question flagged there: whether the
  current Console UI has a distinct background-collection checkbox or just a purpose/description
  field; check live before submitting.
- [x] **`docs/privacy.html` updated, 2026-09-09**: added a dedicated "Background location access"
  section explaining the two opt-in features, the separate "Allow all the time" permission prompt
  each requires, and the ~30-minute periodic check via WorkManager; the per-data-type table and
  third-party-services list both now distinguish foreground vs. background collection. Also
  removed stale RainViewer/OpenStreetMap radar references left over from `RadarScreen`'s removal
  (see CLAUDE.md) — those services haven't received any data since, so leaving them listed as
  recipients was itself a latent accuracy gap, found while doing this pass. Live at
  `https://smenon2710.github.io/weatherly/privacy.html` once pushed — GitHub Pages serves straight
  from this repo, so no separate publish step beyond the normal commit/push.
- [x] **Store listing full description updated, 2026-09-09** (see the Store Listing Content
  section above): added a "WHAT YOU GET" bullet for the two opt-in notification features and
  reworded the "PRIVACY BY DESIGN" location line so it no longer reads as foreground-only.
  Re-verified at 2569/4000 characters — safe to paste as-is. Not yet re-pasted into the live Play
  Console listing itself — that's the one remaining user-side action here.

### Sequencing (not a commitment)

1. Add the ProGuard keep rule; verify a signed release build actually works end-to-end on a real
   device (the technical pre-flight above) — cheapest way to find a showstopper before investing
   in the policy/store-listing work around it.
2. Update Data Safety form + privacy policy + store description together, so they stay consistent
   with each other rather than drifting.
3. Submit the Background Location declaration in Play Console — expect this to be the longest
   pole, so start it as early as the feature is technically solid, not right before a planned
   release date.
4. Internal → Closed Testing (per the established sequencing from versionCode 11's lesson,
   documented earlier in this file) — recruit non-Pixel testers specifically for this round, given
   the OEM background-execution gap above.
5. Only promote to Production once: the background-location declaration is approved, non-Pixel
   testers confirm real-world delivery, and Vitals on Closed Testing look clean.
6. Staged rollout on Production (not immediate 100%, mirroring versionCode 12's precedent) —
   this release carries more real behavioral risk (a new dangerous permission, background
   execution) than most prior releases, which is exactly the kind of change staged rollout exists
   for.

### Decision, 2026-09-09: Production is the goal, target 10–15 days

Question 1 above is resolved. This reshapes the plan materially: the Background Location
declaration is the one item with external turnaround time neither of us controls (historically
anywhere from a few days to 2+ weeks, sometimes needing a resubmission round if the
justification/video isn't accepted the first time) — that has to go in **immediately**, with
everything else below running in parallel while it's under review, not sequentially after it.
Everything else in this doc's own history (Internal → Closed → Production promotion for a build
already technically ready) has been fast for this app specifically — see versionCode 13's
same-day Internal→Closed→Production, versionCode 15's ~3-day version — so the declaration review
is genuinely the risk to the 10–15 day window, not the rest of the process.

**Immediate next action: draft and submit the Background Location declaration this week.**
Needs, per Google's own form: a clear written justification (this app's is straightforward — the
whole point of the feature is checking weather while the app is closed) and typically a short
screencast demonstrating the feature actually depending on background access. Worth drafting the
justification text and a recording plan now rather than waiting for the rest of the checklist to
be "done."

**Given the timeline, two follow-up decisions worth making now rather than mid-crunch:**

2. **Daily digest stays out of this release.** It's unbuilt, and building + testing it would eat
   directly into the 10–15 day window for no benefit to the review itself (the declaration is
   about the *permission*, not which specific features use it — alert + status notifications
   already justify it on their own). Ship what's built; the digest can follow in a later release
   once this one is live and stable.
3. **Fallback scope if the review pushes back:** if Google's review specifically challenges the
   justification, drop the ongoing "Weather Status Notification" (ambient, harder to justify as
   *requiring* background access specifically) and resubmit with just the alert notifications
   (event-driven, more straightforward case) rather than losing the whole timeline to a
   back-and-forth on both features at once. Not expected to be needed — noted now so it's a fast
   decision instead of a scramble if it comes up.

### Background Location Declaration — Draft Justification (2026-09-09)

> Google's exact form fields and wording shift between Console versions — same caveat as every
> other draft in this doc. This is written to cover the substance Google's policy consistently
> asks for (core feature, user benefit, why foreground access isn't sufficient, scope/frequency of
> use, data handling), organized so it can be mapped onto whichever specific fields the live form
> presents, not copy-pasted verbatim without checking against the actual form first.

**Core feature requiring background location access**

SkySpeak includes two related, user-enabled, opt-in notification features (both off by default):
1. **Severe Weather Alert notifications** — notifies the user when a new severe or extreme
   National Weather Service advisory is issued for their location, or when a previously active
   one clears.
2. **Weather Status notification** — an ongoing, low-priority notification showing current
   conditions at the user's location, refreshed periodically.

Both run on a periodic background check (roughly every 30 minutes, subject to standard Android
system throttling) that resolves the device's current location to fetch weather/alert data for
that location.

**Why this cannot work with foreground-only location access**

The entire value of both features is reaching the user *without* them having the app open. A
weather-alert notification that could only check conditions while the user is already looking at
the app provides no value over the user just looking at the weather screen directly — there would
be nothing left for the notification to add. SkySpeak has no backend server and no push
infrastructure (no FCM channel); it is a purely client-side app that talks directly to free,
public weather and government-alert APIs (Open-Meteo, api.weather.gov). The only way to check for
new conditions while the app is closed is a background job that can resolve the device's location
at that time — there is no server-side alternative to fall back to.

**How this benefits the user**

- Real, official government severe-weather-advisory awareness (NWS warnings — flood, severe
  thunderstorm, extreme heat, etc.) delivered proactively, without the user needing to remember to
  open the app during a hazardous-weather event.
- Ambient convenience: current conditions visible directly from the notification shade.

**Explicit, narrow opt-in — not automatic or default**

- Both features are off by default. The user must explicitly enable each one, individually, in
  Settings.
- Enabling either one shows an in-app prominent disclosure ("SkySpeak collects location data to
  enable Alert Notifications and the Weather Status Notification even when the app is closed or
  not in use…", naming Open-Meteo and the National Weather Service as the only recipients), and
  only on "Continue" the standard Android system "Allow all the time" location dialog — the app
  never requests background location eagerly on launch or as a side effect of any other flow. It
  is requested only once the user has turned on one of these two toggles; the Settings "Allow
  background location" button and the Weather-screen reminder dialog show the same disclosure and
  likewise only appear while a toggle is on. (Matches the code as of 2026-10-05 —
  `SettingsScreen.kt`'s `BACKGROUND_LOCATION_DISCLOSURE`; before that the toggle only requested
  notification permission and this paragraph described a flow the app didn't have.)
- Settings shows the current grant status at all times, and the user can revoke access (via
  system Settings) or simply turn the toggles back off at any time, with no other loss of app
  functionality — every other part of the app works fully without this permission.

**Scope and frequency of use**

- A periodic check roughly every 30 minutes (subject to Android's own Doze/App Standby
  throttling) — not a continuous location stream, and not `requestLocationUpdates`-style tracking.
- Each check resolves a single current/last-known location fix, used only to make weather-data API
  calls for that coordinate.

**Data handling**

- No backend server of any kind — coordinates go directly from the device to Open-Meteo and the
  National Weather Service over HTTPS, the same third parties (and the same transport) already
  disclosed for this app's existing, already-approved foreground location use.
- Location is not logged, stored beyond the immediate API call, sold, or shared for advertising or
  analytics — the app has no analytics or crash-reporting SDK of any kind.

---

### Video demonstration — shot list (2026-09-09 draft)

Google's review typically expects a short screen recording showing the feature genuinely
depending on background access, not just the permission being requested. Suggested sequence:

1. **Show the toggle is off by default.** Open Settings, show "Alert Notifications" and "Weather
   Status Notification" both Off, and "Background Location" showing as not yet granted.
2. **Turn a toggle on.** Tap "Alert Notifications" → On. Show the `POST_NOTIFICATIONS` system
   prompt appearing and being granted.
3. **Show the in-app disclosure.** It appears on its own right after the notification prompt —
   the "Allow background location?" dialog. Hold on it long enough to be readable (reviewers look
   for this specifically), then tap "Continue".
4. **Grant "Allow all the time"** on the real system location-permission page — show this
   specific screen, since it's the crux of what's being justified.
5. **Close the app entirely** (swipe it away from Recents, not just background it) to make clear
   no foreground process is running.
6. **Wait for (or force) a background check**, then show a real notification arriving in the
   shade while the app was fully closed — this is the single most important shot, since it's the
   direct demonstration that the feature requires background access to do what it claims.
7. **Tap the notification** to show it opens back into the app, closing the loop.

Recording this needs a moment with either a live severe weather alert somewhere, or (more
practically) the Weather Status Notification toggle, since that one doesn't depend on a real
severe-weather event happening to exist during recording — showing step 6 with the ongoing status
notification updating after the app was fully closed is likely the cleaner, more reliably
reproducible demonstration for the video.

---

## versionCode 17 (1.0.16) — fixes release (built 2026-10-27)

**Contents:** the versionCode 17 rows in `IMPROVEMENT_BACKLOG.md` section 1 marked fixed (R1, R2,
R2a, R3, R4, R7, R8, R8a, load and search races, denied-location reload, chip busy guard, chat
error wording) plus, from section 2, the Settings privacy-policy link and the user's OpenRouter
key kept out of device backups. Not in it: R5, R6, A2, A10 and the rest of section 2.

- [x] **Built and verified 2026-10-27** from `9baaddb` plus the version bump (`versionCode = 17`,
  `versionName = "1.0.16"`) committed with this entry. `clean test bundleRelease assembleRelease`
  succeeded; unit tests 81/81 (debug and release variants); `jarsigner -verify` → `jar verified`
  (CN=SM); `apksigner verify` → v2 signer SHA-256 `d625f19f…` (same release key as the Pixel's
  installed copy); `aapt2` → `versionCode='17' versionName='1.0.16'`, targetSdk 36; merged manifest
  carries `fullBackupContent` and `dataExtractionRules`; `WeatherAlertWorker` kept by R8. `lintDebug`
  on the same source showed no errors and no warnings from the new code.
- [x] **Sanity install on the Pixel 9 Pro, 2026-10-27 9:32 PM** — the installed copy's signer was
  confirmed as `d625f19f…` first, then `adb install -r` of the release APK → `Success`; the phone
  now reports versionCode 17 / 1.0.16. Launched with no crash in the crash log and the process
  still running after 8 s. The forecast screen itself wasn't seen (the notification shade was open
  over it) — that's part of the device check below.
- [x] **Published to Internal Testing, 2026-10-27** (`17 (1.0.16)`, release notes below). One
  non-blocking warning, the usual "This App Bundle contains native code, and you've not uploaded
  debug symbols": the bundle still carries only `libandroidx.graphics.path.so` (all four ABIs,
  pulled in by Compose UI), checked with `unzip -l` on this AAB — the same benign cause recorded in
  `IMPROVEMENTS.md` at versionCode 12. No errors.
- [x] **Published to Closed Testing (Track_1), 2026-10-27 22:02** (same `17 (1.0.16)` bundle, promoted after
  Internal Testing).
- [x] **Production — published 2026-10-29 3:15 AM at full rollout** (Submission ID 29, "Start
  full rollout", submitted 2026-10-28 9:25 AM; Play Console screenshot shared 2026-11-03).
  Promoted from Closed Testing (same `17 (1.0.16)` bundle). Replaces versionCode 16. The code
  freeze is over; new code changes start with versionCode 18.
- [x] **Device check, 2026-10-28** — the developer tested the versionCode 17 build on the Pixel 9 Pro and reported no issues. Which individual checks were run wasn't itemised; R1 can't be exercised by hand and rests on `AlertTrackerTest`. Original list: (`IMPROVEMENT_BACKLOG.md` section 1, "Signed-build checks before
  shipping 17"), plus: a saved own key survives the update and chat still uses it; the Settings
  privacy row opens the policy.
- [x] **`docs/privacy.html` corrections published 2026-10-27** (`181974d`, live on GitHub Pages):
  NOAA and the phone's geocoder as recipients, the built-in AI key and Settings key field, what
  chat sends, either notification feature → NWS, the widget, device backups.
- [x] **Backup sentence added 2026-11-03:** "Your OpenRouter API key is never included in a
  backup." is now in the page's uninstall paragraph, with the "Last updated" date moved to
  November 3, 2026.
- [ ] **Still to do in Play Console:** re-check the Location permissions declaration (still says "only Open-Meteo and the
  U.S. National Weather Service") and the Data safety form against the updated page.

**Release notes (en-US, 480/500 characters):**

```
• Fixed: a brief connection problem could say a weather alert had ended when it hadn't
• Wind and visibility advice now match in mph and km/h
• Snow is no longer described as rain
• "Now" in the hourly forecast matches the current temperature
• Switching cities or searching quickly always shows your latest choice; search tells you when it can't connect
• Chat: "this week" planning questions now reach the assistant, with clearer error messages
• Privacy policy link in Settings
```

## versionCode 18 (1.0.17) — on-device AI chat release (built 2026-12-07)

**Contents:** chat on the phone's Gemini Nano with no built-in OpenRouter key (`4d8e7e5`); Kotlin
2.5 / Compose BOM 2026.12 / compileSdk 37.1 (`a889bf5`); targetSdk 37 (`556de3b`); the
background-geocoding privacy fix, R1b, R5, R6, A2, A10, C1(a/b/d), the new Settings and alert-sheet
layouts (`dfb2f52`); C1(c) (`91c145f`). Details in `IMPROVEMENTS.md`.

- [x] **Built and verified 2026-12-07** from `79ee282` (the version bump: `versionCode = 18`,
  `versionName = "1.0.17"`). `clean test lint bundleRelease assembleRelease` succeeded; unit tests
  124/124; lint nothing new. `jarsigner -verify` → `jar verified`, upload key SHA-256 `d625f19f…`;
  `aapt2` → `versionCode='18' versionName='1.0.17'`, targetSdk 37. The bundle's code contains no
  `sk-or-` key, no debug-only classes (`NanoSpikeActivity`, `WidgetQaActivity`,
  `HttpLoggingInterceptor`), and does contain ML Kit GenAI. AAB SHA-256 begins `4c48c6ff74657054`.
- [x] **Sanity install on the emulator, 2026-12-07** — the release APK installed with `adb install
  -r` as an upgrade over the emulator's 1.0.15 copy (same upload key); saved place, notification
  settings and cached forecast carried over; Settings showed 1.0.17 and the new layout; chat showed
  the no-on-device-AI note (correct for an emulator); no crashes. Not installed on the Pixel: its
  Play Store copy is signed with Play's key, so a local build can't update it.
- [x] **Published to Internal Testing, 2026-12-07** (`18 (1.0.17)`). Console warnings at upload
  weren't recorded.
- [ ] **Device check on the Pixel 9 Pro** after the Play Store update: Settings → About shows
  1.0.17; the alert sheet; chat answers with the "On-device AI" caption; "Will it rain this
  evening?" gets the built-in answer; the four Settings groups; the status notification, if on,
  says "Current location".
- [ ] **Before Production:** update the Data safety form — chat questions no longer go to
  OpenRouter by default (only with the user's own key), and background checks no longer use the
  phone's geocoder. Re-check the Location permissions declaration against `docs/privacy.html`
  (pushed with `dfb2f52`); its wording "only to Open-Meteo and the U.S. National Weather Service"
  is now accurate for the background path.
- [ ] Closed Testing, then Production (same bundle, promoted).
- [ ] **After Production:** delete the old shared OpenRouter key in the OpenRouter dashboard.

**Release notes drafted (en-US):**

```
• AI chat now runs on your phone's built-in AI where available — free, works offline, and nothing you type leaves your phone
• Clearer weather-alert details, with start and end times up front
• Tidier Settings
• Rain questions like "will it rain this evening?" now answered precisely
• Fixes for time-of-day visuals in other time zones, the widget's location, and accessibility
```

## versionCode 19 (1.0.18) — chat fixes found in versionCode 18's Internal Testing (planned 2026-12-07; live in Production at 100%, 2026-12-07)

**Decision (2026-12-07):** versionCode 18 is **not** promoted to Closed Testing. Internal testing
turned up on-device AI answers built from the wrong day's forecast; the fixes ship as versionCode
19, which replaces 18 on Internal Testing and is the build that goes on to Closed and Production. 18 stays on Internal only until 19
replaces it there (a forgotten Internal release once kept a policy warning alive).

**What's in 19 on top of 18:** a cleaner weather-screen top (tap the place name to switch
places; chat is a floating button at the bottom right), a round daylight dial near the top of the
details with a 7-day sunrise/sunset sheet, an app font setting (the Onyx launcher's eight open Linux fonts,
plus Default) and a Settings screen rebuilt as a short list of pages with one-line summaries;
chat answers about a named date ("Dec 10", "Thursday") come from
that day; a date past the forecast is answered "no forecast yet"; "tonight" / "tomorrow
afternoon" have their own temperature, feel word and wind; the best outdoor day breaks a rain tie
on wind. Details in `IMPROVEMENTS.md` ("Chat Answers for a Named Date…" and "Chat: Parts of
the Day…").

### Stage 0 — finish the fixes (before any build)
- [ ] Every issue seen in versionCode 18 testing listed in `IMPROVEMENT_BACKLOG.md` section 1, and
  fixed or explicitly deferred.
- [ ] Chat check on the Pixel (debug build, `NanoSpikeActivity`, 15 questions, phone unlocked; AICore
  allows roughly 10–30 requests before a pause, so run in two halves if needed). **Pass:** every
  answer uses the right day and part of the day, quotes numbers that are in WEATHER DATA, names the
  right advisory, and declines the off-topic question. Save the report next to the release record.
- [ ] `test` and `lint` pass; `IMPROVEMENTS.md` and `CLAUDE.md` updated; committed and pushed.

### Stage 1 — build 19 and put it on Internal Testing
- [x] **Built 2026-12-07** from the version-bump commit after `6715598` (`versionCode = 19`,
  `versionName = "1.0.18"`). `clean test lint bundleRelease assembleRelease` succeeded; unit tests
  158/158; lint no errors, nothing new. Before the build: the 15 chat questions answered correctly
  on the Pixel across the 2026-12-07 spike runs, plus the daylight question (3/3), and a full smoke
  test (`IMPROVEMENTS.md`, "versionCode 19 Smoke Test Fixes").
- [x] **Verified:** `jarsigner -verify` → `jar verified`, upload key SHA-256 `d625f19f…`; `aapt2`
  → `versionCode='19' versionName='1.0.18'`, targetSdk 37. The bundle contains no `sk-or-` key, no
  debug-only classes (`NanoSpikeActivity`, `WidgetQaActivity`, `HttpLoggingInterceptor`), does
  contain ML Kit GenAI, the eight fonts and their six licence files. AAB SHA-256 begins
  `b3a9faa45965e0e3`.
- [x] **Sanity install on the emulator:** the release APK installed with `adb install -r` over the
  emulator's 1.0.17 copy; the saved place (Miami) and the alert-notification setting carried over;
  Settings showed 1.0.18 and the new pages; font licences, the daylight dial and its 7-day sheet,
  and a chat quick answer all worked; no crash or ANR in logcat.
- [x] **Uploaded to Internal Testing, 2026-12-07** with the short release notes below (the first draft was over Play's 500-character limit). Console warnings weren't recorded.
- [x] **On the Pixel from the Play Store, 2026-12-07 12:46** — `versionCode=19`, `1.0.18`, installer `com.android.vending`, signed with Play's app-signing key (`0309e0fe…`) with a source stamp. The update only came through once the phone's account was added to the Internal testers list and opted in; it had shown "You're a beta tester" without offering the update. The debug build was uninstalled from the phone.
- [x] ~~**Get it onto the Pixel from the Play Store.**~~ (On 2026-12-07 the phone still had versionCode
  17 — 18 never reached it.) Make sure the phone's Google account is on the Internal Testing
  list, open the opt-in link, then update from the Play Store. Never sideload over the Play copy.

### Stage 2 — Internal → Closed (gate: all of these on the Play Store install)

**All checks passed on the Pixel 9 Pro's Play Store install of 1.0.18, 2026-12-07** (reported by the user).

- [x] Settings → About shows 1.0.18; the main list's summaries match what each page shows; Back
  goes page → list → weather; the privacy link and Font licenses open.
- [x] Weather screen: tapping the place name opens saved places; the chat button opens chat,
  hides while scrolling down and comes back on scrolling up; the gear opens Settings.
- [x] Daylight dial: the dot matches the time of day (also for a city in another time zone, and
  after dark, when it counts down to sunrise); tapping it lists 7 days of sunrise and sunset.
- [x] Appearance → pick a bundled font: the weather screen, chat, day detail and sheets all use it;
  "Big temperature" off restores the thin hero numerals; back to Default restores everything.
- [x] Chat: an AI reply carries the "On-device AI" caption; "Will it rain this evening?" gets the
  built-in answer; "will the weather be good on <a date 3 days out>" names that date; "Best day
  this week for a long run?" isn't a windy or advisory day when a calmer dry day exists.
- [x] The alert sheet, if an alert is active (start and end times, readable sections).
- [x] The widget updates and shows where the phone is, not a browsed city.
- [x] Notifications, if on: the status notification says "Current location".
- [x] Day detail, locations sheet, unit switch, Back from every screen; no crash or ANR.
- [x] **Promoted to Closed testing and sent for review, 2026-12-07.** Same bundle (19, 1.0.18). Console asked for the release notes again on promotion; the same short notes were pasted. Was: Play Console → Testing → Closed testing → *Promote release* from Internal (same bundle,
  no rebuild).

### Stage 3 — Closed Testing (about 5–7 days)

**Available to Closed testers, 2026-12-07** (passed Google's review the same day).
Closed is for wider eyes, especially phones that aren't Pixels.
- [ ] Ask testers on Samsung / OnePlus / Xiaomi to check: chat (on-device if their phone has it,
  otherwise the "needs on-device AI or your own key" note), notifications firing on a normal day,
  the widget.
- [ ] Watch Console's pre-launch report and Android Vitals for the closed track.
- [ ] **Gate to Production:** no crash or ANR attributable to 19; no wrong-day or invented-number
  chat answer reported; any issue found either fixed (→ versionCode 20, back to Stage 1) or written
  down as deferred.

### Stage 4 — Production
- [x] **Documentation, 2026-12-07:** `docs/privacy.html` adds Google ML Kit's diagnostics, renames
  the app; new full store description (Store Listing Content); Data safety answers (section 4,
  "Change for versionCode 19"). Location permissions declaration: no change — it never named the
  geocoder, and background checks still send location only to Open-Meteo and the NWS.
- [x] **Submitted to Production, 2026-12-07, at 100% rollout** (the user's choice, instead of the
  planned 20% → 50% → 100%), with the Data safety form (Diagnostics and Device or other IDs added)
  and the new full description, all in one review. Same bundle, 19 (1.0.18), same short release
  notes.
- [x] **Live in Production, 2026-12-07** — approved the same day; the user saw 1.0.18 on the
  Play Store that evening. Exact publish time and submission ID weren't recorded. It replaces
  versionCode 17 (1.0.16).
- [x] ~~Promote the closed release to Production as a **staged rollout**:~~ went to 100% directly (above). Was: 20% → watch Vitals 1–2
  days → 50% → 100%. Production chat is broken for everyone on 17 (dead shared key), so don't
  stall between steps without a reason.
- [x] `CLAUDE.md`'s launch status updated and the release recorded here (2026-12-07).
- [ ] Delete the old shared OpenRouter key in the OpenRouter dashboard — nothing in Production
  uses it now; only phones still on 17 or earlier call it, and it already answers 401.
- [ ] Check the live store page: the new full description, and Data safety listing Diagnostics and
  Device or other IDs.
- [ ] Watch Android Vitals for 1.0.18 over the next days (went straight to 100%, so halting the
  rollout is the only lever).

**Release notes (en-US, as published — under Play's 500-character limit):**

```
• AI chat runs on your phone's built-in AI where available: free, offline, private
• More accurate chat answers for specific days and times
• New font choices and a round daylight dial
• Simpler Settings; tap the place name to switch places
• Clearer alert details, plus widget, time zone and accessibility fixes
```

---

## Release history moved from `CLAUDE.md` (2026-10-06)

These paragraphs sat in `CLAUDE.md`'s "Play Store launch status" section until 2026-10-06 and were moved
here unchanged, so "above"/"below" in them refer to their old position. `CLAUDE.md` keeps only the
current state.

**Superseded — versionCode 15 (1.0.14) was LIVE in Production until versionCode 16 replaced it (published at 100%, confirmed 2026-10-27), confirmed at 100% rollout as of 2026-09-04 (Play Console dashboard: "Latest production release," 100%, screenshotted ~2 hours post-promotion).** Promotion sequence, per the corrected Internal→Closed→Production order established after versionCode 11's target-SDK surprise (see below): uploaded to Internal Testing 2026-09-01 → promoted to Closed Testing (Track_1) ~2026-09-03 (33 hours before the 2026-09-04 dashboard check) → promoted to Production ~2026-09-04, landing at 100% rollout directly (dashboard showed 0 installs/0.0% install base for the release itself at check time — too fresh to have accumulated any, alongside 20 cumulative app installs). This **replaces versionCode 11 (1.0.10) as the live Production release** — see below for that release's own history, now superseded. Release crash rate / ANR rate both showed "–" (no data yet) at check time; re-check Android Vitals once real install volume accumulates, per the usual process every release follows. Bundles: a live-updating local-time display (hero + locations sheet, driven by `WeatherData.timezone`/`SavedPlace.timezone`, both already returned by Open-Meteo's existing forecast/geocoding responses), a day/night fix for `skyColor()`/`heroBackdropIsDark()` (rain/snow/fog used the same bright daytime tone at night in light theme — a real, previously-unfixed gap distinct from the Overcast contrast fix below), a hero text-shadow for H/L and Feels-like (flat-color contrast alone wasn't enough against the *animated* background), a genuine WCAG-floor fix for `heroTextColors()`'s light-backdrop secondary color (old value measured under 4.5:1 against Overcast specifically, despite reads as "fixed" in the doc comment), inline markdown rendering in chat (the model doesn't reliably follow the "no markdown" prompt rule), a local pre-filter blocking obviously-off-topic chat messages before they reach OpenRouter at all, OpenRouter model-override gating (a stored model choice only takes effect once the user has their own key — previously any user could redirect calls to a paid/`auto` model on the shared build-time key), a `ModalBottomSheet` fix for the humidity detail sheet jumping on scroll, and — the significant one — `WeatherRepository.getWeather()` was catching and swallowing `CancellationException` (a normal, expected coroutine event whenever a fetch is superseded/torn down) and reporting it to the user as a fake "Couldn't connect" network error; found via added exception logging after a real user report, fixed by rethrowing cancellation immediately, matching the pattern `ChatViewModel` already used correctly. See `IMPROVEMENTS.md`'s versionCode 15 entry for full detail and on-device verification notes.

**Superseded — versionCode 11 (1.0.10) was LIVE in Production from 2026-07-27, 6:47 PM until versionCode 15's promotion above.** It was promoted from Closed Testing and published (Play Console Submission ID 14, status "Published"; dashboard confirmed 100% rollout, "no unpublished changes," `View on Play` active) — the app's first-ever public Play Store release. Timeline: Production access applied for 2026-07-20, 21:50 → granted 2026-07-27 → promoted and published same day. versionCode 11 also happened to be the Android 16 (API 36) target-SDK compliance build (`compileSdk`/`targetSdk` bumped 35 → 36, required by 2026-08-31), so the first Production release was already compliant with that separate policy deadline — **the dashboard's "update your target API level" warning outliving that release turned out to be a real stale-track issue, not scan lag** (see the "Discovered 2026-08-03" entry in `PLAYSTORE_LAUNCH.md`: a forgotten Internal Testing release stuck on versionCode 4/targetSdk 35 kept tripping the policy check even with versionCode 11 live elsewhere — fixed by adopting the Internal→Closed→Production upload order every release since versionCode 12 has followed, including 15 above). Full checklist, decisions, and rationale live in `PLAYSTORE_LAUNCH.md` — **read that file before resuming launch work**, don't rely on this summary alone. Quick orientation:

- Done: `applicationId` migration, release keystore + signing config (`local.properties` also needs `STORE_PASSWORD`/`KEY_PASSWORD` for release builds — see `local.properties.template`), privacy policy (hosted, GitHub Pages), donation-model monetization decision, Play Console account created and paid, Data Safety form and content rating questionnaire both submitted, Closed Testing running since 2026-07-07 (`skyspeak-testers` Google Group, 25 testers).
- Store assets (icon, feature graphic, 5 screenshots) are committed in `store_assets/` — see `render_feature_graphic.py` there for how the feature graphic was generated (reproducible, no Android Studio needed). Screenshots were re-shot 2026-07-17 against the current animated-background build; two real spec violations were found and fixed in the raw captures (2.23:1 aspect ratio over Play Console's ≤2:1 limit, and transparent rounded corners from the device-frame screenshot tool needing alpha flattening) before they were usable. None show an active NWS alert (non-US location), so the versionCode 10 alert-redesign didn't require a re-shoot.
- The versionCode 9 release AAB was built and verified entirely from the command line (see "Build & run" above for how, given there's no checked-in Gradle wrapper) — `jarsigner -verify` plus a real sanity-install (fresh install, granted location, confirmed a live forecast and the animated background rendered, zero crashes in logcat), not just a successful compile. versionCode 10 followed the identical process, plus an unusually strong sanity check: the sanity-install location happened to have two live simultaneous NWS alerts active, which exercised the new alert-redesign UI (strip → chooser → detail drill-down) end to end with zero crashes.
- Historical note (resolved): the paragraph above describes versionCode 11's original launch sequence; that release has since been superseded in Production by versionCode 15 (see the top of this section). Real bugs continue to surface from actual on-device testing rather than inspection alone — see `IMPROVEMENTS.md`'s B-numbered entries for the running record; this is treated as expected and valuable, not a sign something is wrong with the process.
- Still open as of versionCode 15's promotion: watch Android Vitals (crash/ANR rate, both showing "–" — no data yet) as real install volume accumulates on this release; re-check **Policy → App content / Policy status** to confirm nothing regressed now that Internal/Closed/Production all carry versionCode 15.
