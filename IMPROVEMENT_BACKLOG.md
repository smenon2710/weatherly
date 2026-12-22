# SkySpeak — Improvement Backlog

**Compiled:** 2026-10-06, against `main` at `14af251` (versionCode 16 / 1.0.15, then in Production review — published at 100% by 2026-10-27). **Updated 2026-11-03:** versionCode 17 (1.0.16) published to Production 2026-10-29; its finished rows moved to `IMPROVEMENTS.md`. **Updated 2026-12-07:** versionCode 18 (1.0.17) built from `79ee282` and published to Internal Testing; its finished rows moved to `IMPROVEMENTS.md`, release steps in `PLAYSTORE_LAUNCH.md`. **Updated again 2026-12-07:** versionCode 19 (1.0.18) went Internal → Closed → Production (submitted at 100%); C2 and the store-listing item closed. **Live in Production 2026-12-07.** **Updated 2026-12-12:** for versionCode 20, V1–V7 (cards and sheets), N1 (status notification) and H1(a) (dry-air threshold, and the chat gets the new data) are done and recorded in `IMPROVEMENTS.md`; the checks they still need before release are in section 1.

Everything still open, in one place. Pulled from `IMPROVEMENTS.md`, `NOTIFICATIONS_ROADMAP.md`,
`PREMIUM_UX_ROADMAP.md`, `AI_ROADMAP_NEXT_VERSION.md`, `PLAYSTORE_LAUNCH.md`, a same-day review
note, and two documents since removed (`premium_widget_strategy.md`,
`USER_FEEDBACK_2026-09-09.md` — both in git history), with duplicates merged.

The remaining files are the history (what was done, why, how it was verified). This file is only the
to-do list: when an item is finished, delete it here and record the detail in `IMPROVEMENTS.md`.

**How the code items were checked:** each one in sections 1 and 2 was looked up in the source on
2026-10-06 and is still present at the line given. Nothing was run — no build, no tests, no
device. The IDs (R1, V5, #28 …) are the ones used in the source documents.

**Re-checked 2026-10-12** against `main` at `90de198` (same code as `14af251`): every item in
sections 1 and 2 is still present at the line given, and the unit tests pass (54/54). That
read-through added the items marked "(2026-10-12)" below; none of them was reproduced on a device.

---

## 1. versionCode 20 — next fixes

versionCode 17 (1.0.16) was published to Production at full rollout on 2026-10-29 (Submission 29);
its fixes are recorded in `IMPROVEMENTS.md`. The versionCode 18 fixes made on 2026-12-06/07 (R1b,
R5, R6, A2, A10, C1a/b/d, the background geocoding fix, the Settings and alert-sheet layout) are
recorded there too, as is C1(c). versionCode 19 (1.0.18) shipped the chat fixes (C2) and the
2026-12-07 additions; it was submitted to Production at 100% the same day. Already done for 20:
the status notification comes back by itself after an update (`9d3bd20`), and C3 (chat rain
chances) and S1 (the blank band at the bottom of the weather screen) were fixed 2026-12-11 — see
`IMPROVEMENTS.md`.
Still open:

| # | Problem | Where | Fix |
|---|---|---|---|
| C1 | **On-device chat: two paths not yet seen on a screen** (2026-12-06). PREPARING (Nano downloading) and OWN_KEY are unit-tested for the choice only. C1(c) is fixed (see `IMPROVEMENTS.md`). | `ChatViewModel` | Check both before release where a phone allows it. |
| — | **Device checks still open after the 2026-12-14 run** (results in `IMPROVEMENTS.md`, "versionCode 20 device checks"): the Visibility card's Fog cause (no fog code anywhere checked that night); the chance-only Precipitation chart; the status notification's UV, AQI and alert lines (only rain and gusts were showing); the chat's new data over many runs and through OpenRouter. | — | Watch for these in testing. |
| — | **Status notification icon (2026-12-15) not yet seen in the real shade**, nor posted by the 30-minute worker; all 39 icons were checked on light and dark cards by `NotificationQaActivity` (see `IMPROVEMENTS.md`). | — | Post the test set (`--ez post true`) and look at it in light and dark theme. |
| — | **New widget (2026-12-21): partly seen on the real home screen.** The medium size was checked on the Pixel's Onyx launcher after the cropping fix; the other sizes only in `WidgetQaActivity` (see `IMPROVEMENTS.md`). Not yet seen: the three picker entries (small/medium/large) in the Onyx launcher, the bigger small layout on the home screen, the large size on the home screen, a light-theme daytime sky (dark text on pastel), an active alert in the insight line, and the ↻ refresh. | — | Add each size to the home screen in daytime and at night. |
| — | **Not yet seen on a screen:** the "Couldn't check weather alerts right now" line (R1b) needs NWS to fail while the forecast loads; the R5 animation fix only shows after days of uptime. | — | Watch for both in testing. |

**Release readiness, checked 2026-12-15** against `main` at `d02fc54`: no known bug is left unfixed
for versionCode 20. `test` (218/218), `lint` (0 errors, 49 warnings — `UseKtx` style hints, version
nags and the known `BatteryLife`) and `bundleRelease` all pass. Still to do before uploading:

1. Bump `app/build.gradle.kts` to versionCode 20 / versionName 1.0.19 (still 19 / 1.0.18).
2. Write the versionCode 20 release notes (Play's 500-character limit): °C · mph units, the card and
   sheet redesign (V1–V7), Illness activity (CDC), the status notification's detail and condition
   icon, the one-chart Precipitation sheet, the 7-day day sheet, 30dp corners, the new widget.
3. Build the release, `jarsigner -verify`, sanity-install. The Pixel has only the debug app now, so
   the release build installs without a signature clash — uninstall it afterwards so it doesn't block
   the Play Store copy.
4. Check that GitHub Pages serves the 2026-12-11 `docs/privacy.html` (CDC and the NWS state lookup),
   and re-read the Data safety form against it.
5. Internal → Closed → Production as always; Closed testing review time decides whether
   Production can be the same day.
6. Before releasing on top of 19: look at Android Vitals for versionCode 19.

---

## 2. Privacy and policy

Fix `docs/privacy.html`, the in-app disclosure text and the Play Console declaration together —
they are meant to say the same thing. The page corrections made for versionCode 17 are recorded in
`IMPROVEMENTS.md`.

| Problem | Where | Fix |
|---|---|---|
| Nothing open. Reverse geocoding in the background path was dropped for versionCode 18 (2026-12-07; see `IMPROVEMENTS.md`), so the in-app disclosure and the Play Console declaration — "only to Open-Meteo and the U.S. National Weather Service" — are now accurate as written; `docs/privacy.html` says so per version. | — | Nothing to do: the declaration was re-checked with the versionCode 19 submission (2026-12-07). Re-check whenever location use changes. |

---

## 3. Release and Play Console follow-ups

No code needed unless a check turns something up.

- **Non-Pixel testing of notifications.** Never done; the battery-exemption prompt is a
  mitigation, not a substitute. Ask a few Closed Testing testers on Samsung/Xiaomi/OnePlus to
  confirm checks fire on a normal day.
- **Paths not yet run on any device:**
  - the disclosure flow for a user who never granted ordinary location;
  - a real severe-alert notification, and an NWS update arriving without a false "ended";
  - the background-location disclosure flow as a whole ("compiles; not yet run on a device");
  - whether the widget's scheduled refresh falls back to cache without "Allow all the time";
  - haptic patterns (timings are a first pass);
  - `ForecastBriefing` wording on a real screen;
  - the Extreme UV insight — no location reached UV 11 in September; retry near the December
    solstice with a high-altitude Southern Hemisphere site.
- **Known gap:** granting background location directly in system Settings while on the Weather
  screen doesn't trigger an immediate check; it waits up to 30 minutes.
- **Android Vitals:** watch crash and ANR rate for versionCode 19, live in Production since
  2026-12-07 (at 100%, so there was no staged rollout to stop at) — halt the rollout
  from the Production release page if 1.0.18 shows a crash or ANR spike. Re-check
  Policy → App content after rollout; `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` may still be queried.
- **V5 — "Optimised resource shrinking isn't enabled"** is still flagged despite
  `optimization { enable = true }`. Experiment: remove the legacy `isShrinkResources` line, confirm
  the build output changes, upload and re-check.
- **Pixel 9 Pro and the Play Store build.** Since 2026-12-07 the phone runs the Play Store install
  of versionCode 19 (Internal Testing, opted in), signed with Play's app-signing key, so no locally built APK installs over it
  (see `CLAUDE.md`'s "Test device vs. Production"). Debug builds now use the `.debug` app id and
  install beside it.
- **Shared OpenRouter key.** Dead since 2026-12-06 (401 "User not found"); only versionCode 17
  and earlier use it. versionCode 19 is live in Production (2026-12-07), so delete it now in the
  OpenRouter dashboard. (The Data safety form was updated with the 19 submission, including Google ML Kit's
  diagnostics — `PLAYSTORE_LAUNCH.md` section 4.)
- **versionCode 20 privacy check:** `docs/privacy.html` (dated 2026-12-11) adds CDC open data
  (`data.cdc.gov`, no user data sent) and the NWS state lookup. The Data safety form should need no
  change — no new data type is collected or shared — but re-read it against the page when 20 is
  submitted.
- **Check now that 19 is live:** that the store page shows the new full description and the Data
  safety section lists Diagnostics and Device or other IDs; that `docs/privacy.html` on GitHub
  Pages is the 2026-12-07 version.

---

## 4. Product improvements

Not started. Roughly smallest first.

### 4a. Added 2026-12-11: notification detail, absolute humidity and illness risk, hybrid units

N1 (status notification detail) was done 2026-12-12 — see `IMPROVEMENTS.md`.

Requested 2026-12-11. **Getting it right matters more than shipping it:** each item is checked
against how AccuWeather and The Weather Channel (weather.com) handle the same thing, and against the
published research behind it. If the app can't back a figure, it leaves the figure out rather than
show a guess. Each item starts with that research, written up in `IMPROVEMENTS.md` or a short note,
before any code.

| # | Item | Notes | Reference check first | Effort |
|---|---|---|---|---|
| H1 | **Cold and flu context — remaining phases** | Plan agreed 2026-12-11 after reviewing a research note that proposed 0–10 "flu / allergy / migraine" scores: keep the facts, drop invented scores. **Done for versionCode 20 (see `IMPROVEMENTS.md`):** phase 1, air moisture in the Humidity sheet with a cautious dry-air sentence below 6 g/kg; phase 2, CDC's weekly respiratory-illness level for the US state — split out of the Humidity sheet into its own "Illness activity" card and sheet on 2026-12-12. (a) done 2026-12-12: the threshold is Barreca & Shimshack 2012's 6 g/kg, so the measure is now g/kg — see `IMPROVEMENTS.md`. The chat part of (c) was done with it (the chat gets the moisture line and the CDC level; the day insights still don't). **Still open:** (b) phase 3, optional: a pressure-change sentence using the 24-hour change (`past_hours=24`), worded as "some people notice headaches", no migraine score — the Pressure sheet's trend (V3, `PressureTrend`) is the place for it; (c) maybe let the day insights mention very dry air or a High/Very High CDC level. **Not doing:** combined 0–10 scores (made-up weights; AccuWeather's formula isn't public, so it can't be "replicated"); allergy/pollen until a real US pollen source exists (Open-Meteo pollen is Europe-only; Google's Pollen API is paid past a free allowance); Delphi `fluview` (V3 stopped serving data after 2026-09-22). | Threshold citation; for (c), wording reviewed like the alerts rules. | Half a day each |
| U1 | **More unit choices (remainder)** | °C · mph (`UnitSystem.HYBRID`) shipped for versionCode 20 (2026-12-11, see `IMPROVEMENTS.md`). Still open if wanted: setting each quantity separately (e.g. m/s or knots for wind, km visibility with mph wind). The Weather Company's API offers four fixed sets (English, Metric, Metric SI with m/s, Hybrid UK), so a fourth preset (m/s) may be enough. | Check whether AccuWeather and The Weather Channel apps let you set units one by one. | 1 day |

### 4b. Added 2026-12-11: chart and card review (V1–V7)

From a user-eye smoke test of every main-screen card and detail sheet on the Pixel 9 Pro (debug
build, Franklin Township, overcast and dry, 9 °C, 2026-12-11). Aim: every card on the main screen
says something on the day it's shown; cards that are empty most days go, or appear only when they
matter. The Wind sheet (compass, colour-coded bars, legend) and the Daylight sheet are the model —
visual first, a sentence or two of text. V1–V7 were all done 2026-12-12 (see `IMPROVEMENTS.md`); this section can go once the
versionCode 20 release notes are written.

Keep as they are: Next 24 hours, 7-day forecast, Daylight (card and sheet), Wind sheet, the
UV | Humidity | Wind strip, the Humidity sheet (air only since the 2026-12-12 split) and the Illness
activity card. Main-screen order since V1, V2 and V6 (done): hero → next 24 hours → 7-day →
precipitation (only when coming) → daylight → UV | humidity | wind → air quality + pressure trend →
illness activity (US only) → moon (+ visibility when poor) → tides.

### 4c. Other product ideas

| Item | Notes | Effort |
|---|---|---|
| Share current weather (#30) | Share button in the header; plain-text summary via `ACTION_SEND`. No new dependency. | Half a day |
| In-app review prompt (#35, remainder) | The Settings "Rate on Google Play" link exists. Still open: the Play In-App Review API, triggered after a good interaction. | Half a day |
| Play Store screenshot overlays (#34) | Short text callouts on the screenshots; asset work only. | Half a day |
| More local advice intents | Cycling, gardening, outdoor events in `WeatherAdvisor`. | 1 day |
| Onboarding walkthrough (#33) | 2–3 first-launch screens (chat, widget, notifications), skippable, "seen" flag in `PreferencesStore`. | 1–2 days |
| Daily digest notification | One morning notification with high/low and the top tip. Deliberately left out of the first notifications release. | 1–2 days |
| Dead code removal (remainder) | `WeatherData.tips` and `buildTips()` are computed and cached on every fetch but never rendered (only `DayEntry.tips` is). Removing `WeatherData.tips` changes the cached JSON shape — old caches still load, since Moshi ignores unknown keys. (`MetricTile`, `OpenRouterApi`, `NetworkModule.openRouterApi` and `ChatCompletionResponse` were removed 2026-12-11.) | Half a day |
| Field naming cleanup | `currentTempC`, `windKmh` and similar hold values in the user's unit, not the unit in the name. This is the trap behind R2 and the earlier range-bar bug. IDE rename across about 15 files; cached JSON keys need care. | 1 day |
| Localization (#28) | `strings.xml` holds only the app name. Around 60 strings to extract. The hour labels are parsed by code and must stay `Locale.US` until that parsing is replaced. | 1–2 days |

---

## 5. Documentation cleanup

Done 2026-10-06 (see the last entry in `IMPROVEMENTS.md`). The `CLAUDE.md` "`TipBanner` source
data" paragraph was corrected 2026-10-28. Nothing open.

---

## 6. Needs a decision or a spike first

| Question | What's known | Next step |
|---|---|---|
| Keep, scale back or expand AI chat? | "Isn't used much" can't be confirmed — the app has no analytics by design. Removing free-form chat touches the SkySpeak name. Since versionCode 18 chat costs nothing to run (Gemini Nano on the phone, or the user's own key), so cost no longer argues for removing it; but only recent flagships have Nano, so most users get the quick answers only. | Decide on judgment. Voice input stays shelved until this is settled. |
| Retrofit 3 / OkHttp 5 | Retrofit 2.11 and OkHttp 4.12 are still maintained; both have a new major version (3.0.0 / 5.5.1). Little gain for this app. | Upgrade together when convenient; check the debug logging interceptor and R8 rules. |
| AI forecasting (WeatherNext 2 via Open-Meteo's Ensemble API) | Available on the free tier, including a pre-computed ensemble mean. No published comparison against the `best_match` model the app uses now. | Half-day spike: compare ensemble mean with `best_match` for a few real locations. |
| Paid data and monetization | Minute-level "rain in 15 minutes" alerts, a second forecast provider and the premium-widget subscription all need a paid source, and a paid app loses Open-Meteo's free non-commercial tier. Raised separately in three documents. | One decision: does the app stay free on Open-Meteo? If yes, close all three. |
| True blur for cards (`RenderEffect`, API 31+) | Alpha-only translucent cards were tried and reverted. Real blur is untested and needs a fallback for API 26–30. | Short on-device spike, or shelve. |
| AGSL mesh-gradient background | Needs API 33+ with a fallback below. | Prototype only if the blur spike goes ahead. |
| Tilt-responsive particles | Shelved 2026-09-04, not rejected. | None until picked up. |
| Rename the `com.example.weatherly` package | Not needed by Play; adds release risk. | Leave unless a technical need appears. |

---

## 7. Closed — don't reopen without new information

- Lock-screen widgets; "semantic lifestyle context" (liability) — dropped 2026-09-04.
- Radar screen — removed as low value.
- Alpha-blended translucent cards — tried and reverted (true blur is the separate open question above).
- Widget showing the day's high in the morning (B26) — by design.
- Vitals V1 and V4 — cleared. V2/V3 (edge-to-edge deprecations) come from `androidx.activity`'s
  own compatibility code on the latest stable version; nothing to fix here.
- User feedback of 2026-09-09: offline caching and tap-to-ask chips already existed; deterministic
  extreme-UV and freeze warnings were added the same day.
