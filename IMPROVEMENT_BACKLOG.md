# SkySpeak — Improvement Backlog

**Compiled:** 2026-10-06, against `main` at `14af251` (versionCode 16 / 1.0.15, then in Production review — published at 100% by 2026-10-27). **Updated 2026-11-03:** versionCode 17 (1.0.16) published to Production 2026-10-29; its finished rows moved to `IMPROVEMENTS.md`. **Updated 2026-12-07:** versionCode 18 (1.0.17) built from `79ee282` and published to Internal Testing; its finished rows moved to `IMPROVEMENTS.md`, release steps in `PLAYSTORE_LAUNCH.md`.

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

## 1. versionCode 18 — next fixes

versionCode 17 (1.0.16) was published to Production at full rollout on 2026-10-29 (Submission 29);
its fixes are recorded in `IMPROVEMENTS.md`. The versionCode 18 fixes made on 2026-12-06/07 (R1b,
R5, R6, A2, A10, C1a/b/d, the background geocoding fix, the Settings and alert-sheet layout) are
recorded there too, as is C1(c). Still open:

| # | Problem | Where | Fix |
|---|---|---|---|
| C2 | **versionCode 18 is not promoted** (2026-12-07): its chat used the wrong day for named dates, "tonight" and "tomorrow afternoon", and picked a windy advisory day as the best day out. Fixed (see `IMPROVEMENTS.md`); ships as versionCode 19 together with the user-requested additions of 2026-12-07: the font setting, the new Settings layout, the cleaner weather-screen top and the daylight dial. All 15 spike questions answered correctly on the Pixel across the 2026-12-07 runs; re-run the full set on the release build before Closed. | Release | Follow `PLAYSTORE_LAUNCH.md` "versionCode 19". Add any other issue seen in 18 here first. |
| C1 | **On-device chat: two paths not yet seen on a screen** (2026-12-06). PREPARING (Nano downloading) and OWN_KEY are unit-tested for the choice only. C1(c) is fixed (see `IMPROVEMENTS.md`). | `ChatViewModel` | Check both before release where a phone allows it. |
| C3 | **Umbrella answer and chat strip quote different rain chances** (seen 2026-12-07, Miami, versionCode 19 release build on the emulator; older than 19). The strip above the chat said "5% rain in 6h"; the Umbrella chip answered "only a 22% chance of rain". Both are right for what they measure — `rainChance()` takes the larger of the next 6 hours and today's remaining-hours `precipProbMax`, the strip only the next 6 hours — but side by side they look like a contradiction. | `WeatherAdvisor.rainChance()`; `ChatScreen.kt` `WeatherContextStrip` | Say which window the number covers ("22% chance of rain later today"), or quote the next-6-hours figure and mention the later chance separately. Add a test that the two never show unexplained different numbers. Target versionCode 20. |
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

- **Store listing changes under review (2026-11-03).** Developer name Scorp#1 → Scorp Labs Apps,
  app title → "SkySpeak: Weather Chat", new short description — see `PLAYSTORE_LAUNCH.md`'s
  "Store Listing Content". When each is approved, record it there; once the title is approved,
  rename the app in `README.md`'s heading and `docs/privacy.html` (opening paragraph and footer).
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
- **Android Vitals:** watch crash and ANR rate for versionCode 17 (Production since 2026-10-29). Re-check
  Policy → App content after rollout; `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` may still be queried.
- **V5 — "Optimised resource shrinking isn't enabled"** is still flagged despite
  `optimization { enable = true }`. Experiment: remove the legacy `isShrinkResources` line, confirm
  the build output changes, upload and re-check.
- **Pixel 9 Pro and the Play Store build.** Since 2026-10-29 the phone runs the Play Store install
  of versionCode 17, signed with Play's app-signing key, so no locally built APK installs over it
  (see `CLAUDE.md`'s "Test device vs. Production"). Debug builds now use the `.debug` app id and
  install beside it.
- **versionCode 18 (1.0.17) — in Internal Testing since 2026-12-07, not to be promoted.** Chat
  issues found in it are fixed for versionCode 19 (1.0.18), which goes Internal → Closed →
  Production per `PLAYSTORE_LAUNCH.md`'s "versionCode 19" section.
- **Shared OpenRouter key (versionCode 18).** It was found dead on 2026-12-06 (401 "User not
  found"), so AI chat in versionCode 17 fails for everyone without their own key until 18 ships.
  Before 18 goes to Production: update the Data safety form — chat questions no longer go to
  OpenRouter by default, and background checks no longer use the phone's geocoder.
  After 18 is in Production: update the Data safety "User queries" answer (see
  `PLAYSTORE_LAUNCH.md` section 4) and delete the old key in the OpenRouter dashboard if it exists.

---

## 4. Product improvements

Not started. Roughly smallest first.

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
