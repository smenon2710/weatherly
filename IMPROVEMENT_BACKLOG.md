# SkySpeak — Improvement Backlog

**Compiled:** 2026-10-06, against `main` at `14af251` (versionCode 16 / 1.0.15, then in Production review — published at 100% by 2026-10-27). **Updated 2026-11-03:** versionCode 17 (1.0.16) published to Production 2026-10-29; its finished rows moved to `IMPROVEMENTS.md`. **Updated 2026-12-07:** versionCode 18 (1.0.17) built from `79ee282` and published to Internal Testing; its finished rows moved to `IMPROVEMENTS.md`, release steps in `PLAYSTORE_LAUNCH.md`. **Updated again 2026-12-07:** versionCode 19 (1.0.18) went Internal → Closed → Production (submitted at 100%); C2 and the store-listing item closed. **Live in Production 2026-12-07.**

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
the status notification comes back by itself after an update (`9d3bd20`, see `IMPROVEMENTS.md`).
Still open:

| # | Problem | Where | Fix |
|---|---|---|---|
| C1 | **On-device chat: two paths not yet seen on a screen** (2026-12-06). PREPARING (Nano downloading) and OWN_KEY are unit-tested for the choice only. C1(c) is fixed (see `IMPROVEMENTS.md`). | `ChatViewModel` | Check both before release where a phone allows it. |
| C3 | **Umbrella answer and chat strip quote different rain chances** (seen 2026-12-07, Miami, versionCode 19 release build on the emulator; older than 19). The strip above the chat said "5% rain in 6h"; the Umbrella chip answered "only a 22% chance of rain". Both are right for what they measure — `rainChance()` takes the larger of the next 6 hours and today's remaining-hours `precipProbMax`, the strip only the next 6 hours — but side by side they look like a contradiction. | `WeatherAdvisor.rainChance()`; `ChatScreen.kt` `WeatherContextStrip` | Say which window the number covers ("22% chance of rain later today"), or quote the next-6-hours figure and mention the later chance separately. Add a test that the two never show unexplained different numbers. Target versionCode 20. |
| S1 | **Extra blank space at the bottom of the weather screen** (reported 2026-12-11, since versionCode 19). When chat moved from the top row to a floating button, a fixed `Spacer(Modifier.height(72.dp))` was added after `AttributionFooter` so the button can't cover the footer. On top of the footer's own 16dp vertical padding, this leaves a visibly empty band at the end of the page. The button also hides while scrolling down, so at the bottom it often isn't there to need the room. | `WeatherScreen.kt` (the spacer after `AttributionFooter`, about line 747) | Measure the band on the Pixel and the emulator first. Then size the gap to the button only (56dp button + 20dp offset, minus the footer's own padding), or put the footer beside the button instead of under it. Check at font scale 1.3, with gesture and 3-button navigation, and with the button shown and hidden. Target versionCode 20. |
| — | **Not yet seen on a screen:** the "Couldn't check weather alerts right now" line (R1b) needs NWS to fail while the forecast loads; the R5 animation fix only shows after days of uptime. | — | Watch for both in testing. |

---

## 2. Privacy and policy

Fix `docs/privacy.html`, the in-app disclosure text and the Play Console declaration together —
they are meant to say the same thing. The page corrections made for versionCode 17 are recorded in
`IMPROVEMENTS.md`.

| Problem | Where | Fix |
|---|---|---|
| Nothing open. Reverse geocoding in the background path was dropped for versionCode 18 (2026-12-07; see `IMPROVEMENTS.md`), so the in-app disclosure and the Play Console declaration — "only to Open-Meteo and the U.S. National Weather Service" — are now accurate as written; `docs/privacy.html` says so per version. | — | Re-check the Play Console declaration against the page when versionCode 18 is submitted. |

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
- **Check now that 19 is live:** that the store page shows the new full description and the Data
  safety section lists Diagnostics and Device or other IDs; that `docs/privacy.html` on GitHub
  Pages is the 2026-12-07 version.

---

## 4. Product improvements

Not started. Roughly smallest first.

### 4a. Added 2026-12-11: notification detail, absolute humidity and illness risk, hybrid units

Requested 2026-12-11. **Getting it right matters more than shipping it:** each item is checked
against how AccuWeather and The Weather Channel (weather.com) handle the same thing, and against the
published research behind it. If the app can't back a figure, it leaves the figure out rather than
show a guess. Each item starts with that research, written up in `IMPROVEMENTS.md` or a short note,
before any code.

| # | Item | Notes | Reference check first | Effort |
|---|---|---|---|---|
| N1 | **More detail in the status notification** | Today `WeatherNotifier.notifyWeatherStatus()` shows only "temp° · condition" and "Current location · H:… L:…". Candidates: feels-like, the next rain/snow start ("Rain likely from 4 PM", from the same hourly data `PrecipPeriods` uses), wind/gusts when notable, UV and AQI when high, the active alert name, and "Updated 3:40 PM". Use `BigTextStyle` for the expanded view and keep the collapsed line short. Every figure must match what the app shows for the same fetch. The text comes only from the background worker's current-location fetch, so no new data or permission is needed. | Which fields AccuWeather's and weather.com's persistent notifications show, and in what order. Keep to what fits Android's collapsed and expanded layouts. | 1 day |
| H1 | **Absolute humidity, with a cold and flu risk note** | Absolute humidity (g/m³) can be worked out from temperature and relative humidity (or dew point), both of which the app already has, so no new API is needed. The research link: influenza survival and spread rise when absolute humidity is low (Shaman & Kohn, PNAS 2009, and later work; verify the citation and thresholds before quoting). Show it in the Humidity detail sheet. A risk line ("Dry air: conditions favour cold and flu spread") goes in only if the thresholds come from published research. AccuWeather's cold and flu index uses a 5-level scale (Low…Extreme), but its formula isn't public, so don't copy its levels as if they were ours. Wording must not read as medical advice ("conditions favour spread", not "you will get sick") and must say weather isn't the cause; this follows the safety-tone guardrail chat already uses. Decide whether the chat should mention it as well. | AccuWeather's "Cold & Flu" pages and the AccuWeather API's Common Cold/Flu index categories. weather.com's health/"Cold & Flu" content. The absolute-humidity–influenza papers for the actual thresholds. Formula check: Magnus-form saturation vapour pressure, compared against a known calculator. Add unit tests in both unit systems. | 1–2 days plus research |
| U1 | **Hybrid units: °C with mph (and other mixes)** | `UnitSystem` is a two-value enum (METRIC/IMPERIAL) that sets temperature, wind, precipitation, snow, distance and tide units together, and Open-Meteo is asked for them that way (`apiTemp`/`apiWind`/`apiPrecip`). The goal is per-quantity units: at least temperature (°C/°F) and wind (km/h, mph, plus m/s and knots if the reference apps offer them) chosen separately, with METRIC/IMPERIAL kept as presets. This touches every unit-sensitive path, so it is not just a Settings change: `toCelsius()`/`WeatherAdvisor.toC`/`toKmh`, `windToKmh`, `tempColor()`, the widget, notifications, the chat prompt's unit labels, the `"lat,lon,units"` cache key, and the `ForecastCache` JSON. That is exactly where R2 and the range-bar bug came from. Consider doing the field-naming cleanup below first. | AccuWeather's and weather.com's unit settings: which quantities can be set separately, and which presets they offer. (A quick search on 2026-12-11 couldn't confirm whether AccuWeather lets you set units one by one; check in the apps.) Add tests for every mixed combination: thresholds must give the same advice whatever unit is shown. | 2–3 days |

| Item | Notes | Effort |
|---|---|---|
| Share current weather (#30) | Share button in the header; plain-text summary via `ACTION_SEND`. No new dependency. | Half a day |
| In-app review prompt (#35, remainder) | The Settings "Rate on Google Play" link exists. Still open: the Play In-App Review API, triggered after a good interaction. | Half a day |
| Play Store screenshot overlays (#34) | Short text callouts on the screenshots; asset work only. | Half a day |
| TALL widget blank space | TALL still shows empty space at its nominal size; XLARGE was fixed (B27), the others weren't. Margins are tight, so check for clipping. | Half a day |
| More local advice intents | Cycling, gardening, outdoor events in `WeatherAdvisor`. | 1 day |
| Onboarding walkthrough (#33) | 2–3 first-launch screens (chat, widget, notifications), skippable, "seen" flag in `PreferencesStore`. | 1–2 days |
| Daily digest notification | One morning notification with high/low and the top tip. Deliberately left out of the first notifications release. | 1–2 days |
| Dead code removal (2026-10-12) | `WeatherData.tips` and `buildTips()` are computed and cached on every fetch but never rendered (only `DayEntry.tips` is). Also unused: the `MetricTile` composable, `OpenRouterApi`, `NetworkModule.openRouterApi` and `ChatCompletionResponse` (chat uses the raw streaming call). Removing `WeatherData.tips` changes the cached JSON shape — old caches still load, since Moshi ignores unknown keys. | Half a day |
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
