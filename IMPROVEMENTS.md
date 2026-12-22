# SkySpeak — Improvements (completed-work record)

The history of fixes and features: what changed, why, and how it was verified. *(The app was
formerly named Weatherly.)*

**For what is still open, see `IMPROVEMENT_BACKLOG.md`** — since 2026-10-06 it is the single list of
outstanding work. Sections below marked "Open" or "Pending" are kept for their investigation
notes; the backlog is the current list.


## versionCode 20 device checks (2026-12-14)

Run on the Pixel 9 Pro (debug build), at the phone's font scale 1.3 with the app font set to JetBrains Mono, in dark theme and then light, using saved places picked from Open-Meteo for each case (Miami heavy rain, Chicago snow and very dry air, Juneau rain and snow, Mount Washington NH poor visibility). Places, units, font and theme were put back afterwards.

**Passed:** the main screen and the new cards at 1.3 with JetBrains Mono (nothing cut off); heavy rain (Miami, 35.4 mm, wettest hour 13.5 mm/h: 0–15 mm scale with both dashed lines at 2.5 and 7.6, caption names heavy rain); inches (1.39 in, 1 in scale, lines at 0.1 and 0.3 in); snow (Chicago: snow-coloured card, cm scale with no rain lines, "Snowing now, easing around 2 AM tomorrow."); rain and snow together (Juneau: one mm scale, snow as melted water, caption says so); the very-dry flu caption in the Humidity sheet (3.6 g/kg) and the Illness sheet's dry-air pointer; the Illness card (Illinois Low, New Hampshire Moderate); Pressure "Falling quickly" (Mount Washington); the day sheet and Precipitation sheet in light theme; 30 dp cards and sheets in both themes; the status notification's rain line ("Raining now, easing around midnight.") and gusts line.

**Fixed during the run:**
- The status notification read "Strong gusts: gusts up to 46 mph" — `windAdvisory()`'s top word repeated "gusts". Gusts of 60 km/h and up now read "Very windy: gusts up to 46 mph" in the notification (the Wind tile keeps "Strong gusts"). Test added.
- The day sheet said "Light showers. About 0.60 in of rain, 18% chance." over the tip "Rain likely — pack an umbrella" (Miami, Saturday): `buildDayOutlookTips()` said "likely" for any rain code whatever the chance. A rain code under the 7-day badge's 40% now gives "Showers possible — worth keeping an umbrella handy."; 50%+ on any code, or a rain code at 40%+ or with no chance figure, still says "likely". The function moved to `WeatherRepository`'s companion so it can be tested (`DayOutlookTipsTest`). Seen fixed on the phone.

Smaller issues found (D1) were fixed the same day:
- **Chance labels touching** at font scale 1.3 ("100% 88%", Juneau): `ChanceRow` now places the highest chances first and leaves out any label that would touch one already placed.
- **The 0.1 in dashed line had no number:** its label lost to "0". `PrecipScaleChart` now draws line labels before "0", so "0" is the one left out when they collide.
- **Humidity 94% vs. the chart's "Now 85 %":** the chart's first value was the hour slot and the big number Open-Meteo's 15-minute current reading. The chart's Now is now the current reading, as in the hourly strip (R8). `MetricBarChart` also writes "85%", not "85 %".
- **"94% · Dry air"** on cold days: the dew-point word is "Dry air" only under 60% relative humidity; above that it is "Not muggy", and the sheet says "the air isn't muggy".
- **"0.0 mi" visibility** (Open-Meteo reports 0 m inside cloud): `PoorVisibility.distanceText` gives "under 0.1 mi" / "under 50 m", and the sentence reads "Visibility is under 0.1 mi in rain."
Tests: `PoorVisibilityTest`; the rest are layout and wording. Seen on the Pixel the same night (font scale 1.3, JetBrains Mono): Juneau's chance labels "96%  89%" now apart; Miami's 0.1 in line labelled; Franklin Township's Humidity sheet "92%" over "Now 92%"; Chicago "96% · Not muggy" and "the air isn't muggy". The "under 0.1 mi" text wasn't seen — Mount Washington read 0.1 mi by then — and is covered by `PoorVisibilityTest`. Not seen: the Fog cause, the chance-only chart, the notification's UV/AQI/alert lines, C1's two chat paths, R1b and R5.

## Status

### Completed

| # | Title | Tier |
|---|---|---|
| 1 | Clear stale search results on sheet dismiss | 1 |
| 2 | Cap chat history sent to OpenRouter | 1 |
| 3 | Wire on-device OpenRouter key into `ChatViewModel` | 1 |
| 4 | Fix deprecated `Geocoder.getFromLocation()` | 1 |
| 5 | Move auto-refresh timer into `WeatherViewModel` | 1 |
| 6 | Dark theme | 2 |
| 6a | Dark theme — `TipBanner` colours | polish |
| 6b | Dark theme — logo per-theme assets with edge fade | polish |
| 6c | Dark theme — detail sheet hardcoded `Color.White` | polish |
| 7 | Debounced city search | 2 |
| 8 | Unit tests for `WeatherAdvisor` | 2 |
| 9 | Auto-retry on 429 in `ChatRepository` | 2 |
| 12 | Text wordmark replaces PNG logo | design |
| 13 | Condition-responsive hero gradient | design |
| 14 | `CurrentHeader` hierarchy fix — temp as hero | design |
| 15 | `HourlyCard` "Now" anchor + H/L summary | design |
| 16 | Remove redundant `TemperatureChartCard` | design |

### Completed — Priority 1

| # | Title |
|---|---|
| 17 | Wrap `Previews.kt` composables in `WeatherlyTheme` |
| 18 | Widget background colour synced to design system (`#6B86A3`) |
| 19 | Pull-to-refresh indicator colour explicitly set to `Cyan` |
| 20 | `forecastDays` reduced from 10 → 7 |
| 21 | Dead `TemperatureChartCard` + `TemperatureChart` composables removed |
| — | Streaming chat: LLM answers stream via SSE; rule-based answers simulate streaming |

### Completed — Priority 2

| # | Title |
|---|---|
| 10 | Offline last-known forecast (`ForecastCache` + stale label) |
| 22 | Chat suggestion chips: semantic colour tinting (2026-07-01) |
| 23 | ChatScreen: compact weather context strip |
| 24 | MetricsGrid: primary compact strip + grouped secondary sections (2026-07-01) |
| 26 | `WeatherGlyph` accessibility content descriptions |
| 27 | `TipBanner`: left-border annotation style |
| 31 | 12-hour lookahead headline under temperature (`buildUpcomingHeadline`) |
| 31a | Fix: time-aware tips — use tomorrow's forecast at night, not today's stale high |
| 31b | Fix: headline WMO-code trust — remove false precip-probability gate on rain codes |
| 31c | Fix: headline scans raw `HourlyBlock` + `nowIndex` for accurate cross-day lookahead |
| 32 | Daily forecast: precipitation probability shown on rain/snow/fog days |
| W1 | Widget: size-aware layouts via `SizeMode.Responsive` (2×1, 2×2, 4×1, 4×2) |
| W2 | Widget: chrono-dynamic content — morning/daytime/night focus per size |
| W3 | Widget: Material You dynamic colors from system accent palette (API 31+) |
| R1 | Rebrand to SkySpeak: Premium Weather Chat — app name, two-tone wordmark, speech-wave launcher icon, all UI strings |

### Completed — Priority 3

| # | Title |
|---|---|
| 11 | Adaptive launcher icon (warm-gold sun on deep navy, XML only — minSdk 26) |

### Completed — Settings Screen (2026-07-13)

| # | Title |
|---|---|
| 25 | In-app OpenRouter key + model settings UI — new `SettingsScreen.kt`/`SettingsViewModel.kt`. The key field never displays the stored secret (see B9 below); model field is a plain editable override. Both backed by `PreferencesStore` |
| 35 | "Rate this app" entry point — deep-links to the Play Store listing (`market://details`, falling back to the web listing) rather than the In-App Review API, per Google's own guidance that manual settings buttons should link directly to the Store listing |
| 36 | Manual theme toggle: Light / Dark / System — new `ThemePreference` enum persisted via `PreferencesStore`, `WeatherViewModel.themePreference`/`setThemePreference()`, resolved into `WeatherlyTheme`'s `darkTheme` param in `MainActivity`. Also introduced `LocalIsDarkTheme` (`ui/theme/Theme.kt`) and switched `GlassCard`, `conditionGradient`, `tipColors`, and `TipBanner` (`WeatherComponents.kt`) from `isSystemInDarkTheme()` to that CompositionLocal — without this, a manual Light/Dark override would apply the chosen colour scheme while shadows/gradients/tinted pills kept following the raw system setting |

Entry point: a new gear icon in `WeatherScreen`'s header row (alongside Radar/Chat).

### Completed — On-Device Testing Follow-ups (2026-07-13)

Found by testing the Settings screen build on a physical phone.

| # | Title |
|---|---|
| — | Header crowding, round 1 — the app-bar row (`WeatherContent` in `WeatherScreen.kt`) was rearranged after invoking the `frontend-design` skill. Root cause was hierarchy, not just spacing: adding a third right-side icon (Settings) gave a rarely-used action the same visual weight as the primary Chat CTA, and crowded the centered wordmark on narrow screens. Fixed by grouping icons by function instead of by which side had room — Locations + Settings are both "configuration" actions (plain icon, left side, matching each other's low visual weight); Radar + Chat stay as tinted/filled "feature" chips (right side). Also switched the row from `Box` + `Alignment.align()` to a 3-slot equal-weight `Row` |
| — | Header crowding, round 2 — the round-1 fix still wrapped "skyspeak" onto two lines on-device. Root cause: giving all three slots (leading icons / wordmark / trailing icons) equal `weight(1f)` capped the wordmark to exactly 1/3 of screen width regardless of how much space the icon groups actually needed, which wasn't enough room for the letter-spaced wordmark. Fixed with the standard toolbar idiom instead: only the wordmark `Box` gets `weight(1f)`; the leading and trailing icon `Row`s size to their own content, so the wordmark always gets whatever width is left over rather than a fixed fraction |
| 2 (follow-up) | Units moved from the Locations bottom sheet into Settings, alongside the theme toggle — `LocationsSheet` no longer takes `units`/`onUnits`; `WeatherViewModel.units`/`setUnits` are now wired directly into `SettingsScreen` from `MainActivity` |
| B7 | Fix: same class of bug as B6, in `HourlyCard` (`WeatherComponents.kt`) instead of `DailyCard` — each hour's icon+precipitation-percentage `Column` had no fixed height, so hours with a shown percentage pushed the temperature text below them further down than hours without one, breaking alignment across the strip. Fixed with the same `height(40.dp)` treatment as B6 |
| B8 | Fix: "Today" label in `DailyCard` mid-word wrapped onto two lines ("Toda" / "y") inside its fixed `width(52.dp)` — "Today" (5 letters) is wider than the 3-letter weekday abbreviations (`EEE` format) the same column normally holds. Fixed with `maxLines = 1` + `TextOverflow.Ellipsis`, and widened the column slightly (52dp → 56dp) so "Today" now fits without truncation |
| — | Lookahead headline accuracy — the "Clear skies for the next few hours" style pill under the main temperature is entirely locally computed (`WeatherRepository.buildUpcomingHeadline()`), not sourced from the API; user flagged it as inaccurate/not useful. Root cause: the no-significant-event fallback path picked whichever WMO code was most common across the next 6 hours by bare plurality (e.g. 3 of 6 hours, tied with another condition), and included the current hour itself in that vote — enough to assert a specific condition on weak, sometimes-wrong evidence. Fixed by requiring a real majority (≥60% of the 6-hour window) before asserting a specific condition; otherwise returns "Mixed conditions over the next few hours." instead of guessing |
| B9 | Security fix: the OpenRouter API key field in Settings originally prefilled with the actual stored key (masked, with a reveal toggle) — meaning anyone with the phone unlocked could reveal and copy out a key that isn't theirs. Redesigned so the field is always empty and only ever holds a *new* value about to be saved; `SettingsViewModel.hasOpenRouterKey` exposes only whether a key exists, never its value. Added an explicit "Remove saved key" action (`PreferencesStore.setOpenRouterKey("")` via `removeOpenRouterKey()`) since Save no longer treats a blank field as "clear the key" |

### Completed — Weather Alerts (2026-07-16)

The app previously showed no official advisories at all — a real functional gap versus other weather apps. Integrated the National Weather Service's free, no-key, US-only active-alerts API (`api.weather.gov/alerts/active`).

| # | Title |
|---|---|
| — | Core feature: `NwsApi`/`NwsAlertModels` (raw response), `NetworkModule.nwsApi` (dedicated client with the `User-Agent` header NWS requires), `WeatherRepository.mapAlerts()` (fetched in parallel with forecast/air-quality, gracefully degrading via `runCatching` so an NWS outage or non-US point never breaks the weather load), `WeatherData.alerts` domain field |
| — | UI: `AlertBannerList` (severity-colored `GlassCard`, first shipped above the hero — see the Design Audit follow-ups below, which took it through a full-bleed/square treatment and finally into the ordinary card flow below the hero, its current position), "+N more" affordance instead of stacking every alert, `DetailSheet.Alert`/`AlertList` + `AlertDetailContent` for the full text |
| — | AI chat awareness: `ChatRepository.weatherBrief()` now prepends active advisories to the system prompt context, and the assistant is told to volunteer them even when not asked directly |
| — | Design pass (invoked `frontend-design` skill): replaced an initial stock Tailwind-style severity palette with one rooted in the app's own tokens — Critical is the one new hue (warm rust/oxblood, not a clinical red); Advisory reuses the launcher icon's warm-gold; Info reuses the existing `tipColors()` RAIN tone verbatim |
| — | Accuracy fix, found via live NWS data: NWS separates `ends` (when the hazard itself ends) from `expires` (when the CAP message expires, often much sooner for long-duration products like a multi-day Flood Watch). Was using `expires`; switched to prefer `ends`, relabeled "Expires" → "In effect until" |
| — | Accuracy fix, also found via live NWS data (Franklin Park, NJ): NWS tags nearly every Air Quality Alert `severity: "Unknown"` (no air-quality category in its CAP taxonomy), so a "Code Red...unhealthful for the general population" alert rendered in the calmest visual tier — same as a Small Craft Advisory. `parseSeverity()` now parses EPA's standardized "Code Red/Orange/Purple/Maroon" AQI names from the description for Air Quality Alerts specifically, defaulting to Moderate (never the calmest tier) rather than Unknown |
| — | Added a same-severity sort tiebreaker (effective time) — NWS can have multiple same-severity alerts active at once (e.g. today's and tomorrow's Air Quality Alert), so ordering was previously arbitrary API-array order |
| — | Added `certainty`/`urgency` badges to the detail sheet (e.g. "IMMEDIATE", "LIKELY") — reuses the alert's own severity color rather than a separate badge palette; NWS's own `"Unknown"` value is treated as absent |
| — | Text-quality fix: NWS text products are hard-wrapped at ~80 columns with a literal newline at every wrap point. Rendered verbatim this produced choppy short lines instead of paragraph reflow; `normalizeNwsText()` collapses wrap-newlines to spaces while preserving genuine paragraph breaks |

All of the above verified on-device (screenshots) against live NWS data in both light and dark theme before landing, including the R8-minified release build (confirms no repeat of the B4 Moshi-stripping issue — the existing package-agnostic `-keep @com.squareup.moshi.JsonClass` rule already covers the new models).

### Completed — Design Audit (2026-07-16)

User-reported bug plus a broader `frontend-design` skill pass, grounded in on-device screenshots (light + dark) rather than guessing.

| # | Title |
|---|---|
| B10 | Bug fix, user-reported: the `DailyCard` 7-day temperature range bar rendered a uniformly different color per unit system for the exact same real temperatures — yellowish in °C, reddish-orange in °F. Root cause: `tempColor()`'s thresholds (0/8/15/22/28°) are calibrated in Celsius, but `DayEntry.lowC`/`highC` hold values in the user's *current display unit* despite the "C" suffix (a documented existing caveat). Fahrenheit numbers are always larger, so they skewed uniformly into the ">28" hot bucket. Fixed by converting to true Celsius first via `toCelsius()`, mirroring the existing `WeatherAdvisor.toC` pattern. `DailyCard` derives `metric` from `data.windUnit` rather than adding a new field. Verified on-device: identical bar colors for the same real temperatures in both unit systems |
| — | Fix: `CurrentHeader`'s location name had no `textAlign`, so a name that wraps to two lines (e.g. "Franklin Park, New Jersey") left-justifies its second line inside an auto-sized text box that's only centered as a whole — reads as left-aligned. Fixed with explicit `textAlign = Center` + `fillMaxWidth()` |
| — | Design fix: dark mode's condition-responsive hero gradient — a signature feature — was nearly invisible. Most dark sky-tone stops in `conditionGradient` were only a few RGB steps from the background color (`#0F1923`), so the "hero shifts with the sky" effect that reads clearly in light mode rendered as a flat navy rectangle for most conditions (confirmed via screenshot: overcast, rain, snow, clear-day, fog all affected; only thunder and clear-night had adequate contrast). Recalibrated each dark stop for real lightness/hue separation from the background, same hue families as light mode |
| — | Design fix: `Indigo` was a byte-for-byte duplicate of `Cyan`, the primary accent used everywhere for icons/buttons. Precipitation callouts (hourly %, daily %, Visibility tile) shared the exact same color as generic app chrome, diluting the color-coding. Gave it a distinct dusty periwinkle (`#7B88BC`) so "this is rain data" reads as its own signal |
| — | Follow-up, user-reported: the alert banner's earlier full-bleed/square treatment (deliberately breaking the app's soft-rounded-corners language, see the Weather Alerts section above) didn't fit the app's overall aesthetic — it read as a foreign, bolted-on system notification rather than part of the app. Rebuilt `AlertBannerList` on the same `GlassCard` every other surface uses (same corner radius, shadow, border, 16dp side margin), with only the fill color overridden by severity; the "+N more" row moved inside the card behind a `HorizontalDivider` instead of its own full-bleed footer strip. Urgency now comes from color and top-of-screen position alone, consistent with how the rest of the app differentiates content without changing its shape language |
| — | Second follow-up, user-reported: even after the GlassCard rework above, the alert card's icon+bold-title+subtitle+chevron layout was structurally the same template Android's own system notifications use — sitting as the very first thing on screen, before any app branding, it could be mistaken for an OS-level notification rather than in-app content, a real concern given it's a safety-relevant message. Fixed two ways: (1) added a small "NATIONAL WEATHER SERVICE" eyebrow (`AccountBalance` icon, small-caps, alert's own color) above the title to self-identify the source at a glance — something an actual OS notification would never render in the app's own typographic voice; (2) moved the card from *before* the hero to *after* the "sky·speak" wordmark/icon row (still before the temperature), so the app's own branding is always visible above the alert, reinforcing "this is content inside SkySpeak" from the first frame rather than something floating above/outside the app |
| — | Third follow-up, user-reported: still didn't fit — the actual root cause was structural, not color/position within the hero. The hero is pure borderless typography (no cards anywhere in it); dropping a shadowed, bordered `GlassCard` into that space was always going to look like a foreign object no matter how it was tuned. Fixed by moving the alert out of the hero entirely: it's now the first card in the ordinary card flow, right after the hero, styled identically to `HourlyCard`/`DailyCard` below it (same margin, same 12dp vertical rhythm). Presented two options via mockups before implementing (this one, vs. an integrated no-shadow pill inside the hero matching the lookahead-pill language) — user picked moving it to the card flow. Kept the "NATIONAL WEATHER SERVICE" eyebrow from the previous fix, since the notification-template resemblance concern is independent of where the card sits |
| — | Alert resolution tracking (user-requested, same conversation): the app previously went silent when an alert cleared — a user who'd seen an earlier warning had no confirmation the danger had passed, they'd just notice its absence (or not). Added `WeatherViewModel.trackAlertChanges()`, which diffs each fetch's alert IDs against a persisted `PreferencesStore.getTrackedAlerts()` set; any ID that drops out is surfaced as a dismissible `ResolvedAlertCard` ("$event has ended") — sage green, checkmark icon, deliberately opposite the active-alert styling since this is reassurance, not a hazard. Renders below any currently-active alert, above `HourlyCard`. Tracking resets on a location change (`selectPlace`/`selectCurrentLocation`) so a previous city's cleared alert doesn't produce a false "resolved" notice for the new one. Verified end-to-end on-device: installed with a fake active alert, confirmed it was tracked, then rebuilt without it (same app data, no cache clear) and confirmed the real background refresh detected the drop and surfaced the resolved card; also verified the dismiss button and the Moderate-severity color tier |
| B11 | Bug fix, found during a documentation-sync audit (not by inspection alone — caught by re-reading the code against what CLAUDE.md claimed and then verifying on-device): `WeatherContent` rendered `resolvedAlerts` *before* the active-alert check in `WeatherScreen.kt`, so a resolved acknowledgment would appear above a currently-active alert whenever both existed at once — the exact opposite of the documented and intended "an ongoing hazard always outranks an acknowledgment" ordering. The in-code comment even asserted the correct behavior right above the code that contradicted it. Swapped the two blocks. Verified on-device with both present simultaneously (a real active Flash Flood Warning + a resolved Heat Advisory) before and after the fix |
| B12 | Bug fix, user-reported: user saw two identical-looking "Heat Advisory" cards for Franklin Park, NJ and asked whether the app had duplicated one. Investigated with live NWS data rather than guessing: confirmed the app's `distinctBy { it.id }` dedup was intact and correct, and confirmed via a live query that NWS genuinely issues multiple alerts sharing an identical event name for one point (found 3 simultaneously-active "Air Quality Alert" entries for that exact location, each with a distinct ID and none referencing the others as updates) — either from day-by-day reissuance or overlapping NWS zone coverage for a border location. Not a code bug, but a real legibility gap: (1) `formatNwsTime()` only formatted clock time with no date, so two alerts at the same time-of-day on different days rendered as literally identical text; fixed to include "Tomorrow, "/"Yesterday, "/"MMM d, " context except for today. (2) The primary alert card's subtitle showed NWS's raw `headline` prose, which often ellipsized before its differentiating "until X" time was visible; replaced with a new `alertTimeWindow()` helper built from the (now date-aware) `effectiveLabel`/`expiresLabel` fields, always a single short line, never truncated. Verified on-device with two same-named "Heat Advisory" alerts spanning different days — the compact card, the "+N more" list, and the detail sheet are now all clearly distinguishable |
| B13 | Follow-up bug fix, user-reported: user still saw "+1 more advisory" for a location with what they considered one advisory, even after B12. Re-investigated live: found the real root cause. For that exact point (Franklin Park, NJ), NWS is currently serving **two completely separate, independently-issued** "Air Quality Alert" products (fully distinct base IDs, not zone-suffix variants of one issuance) that cover the identical 3 UGC zones, `sent` a day apart, with empty `references` linking them — a rolling day-ahead reissuance pattern where consecutive ~30-36hr windows overlap. This is real NWS data (verified via `/alerts/active?point=` returning both, with full IDs, UGC codes, and `sent` timestamps compared side by side), not an app bug — but it's exactly the kind of accurate-but-confusing raw-API artifact NWS's own consumer-facing site collapses before showing the user. Added a `groupBy { (event, areaDesc) }` collapse step in `mapAlerts()` that keeps only the most-recently-`sent` entry per group (added a `sent` field to `NwsAlertProperties` and a `parseInstantOrMin()` helper for this). Verified on-device by replaying the exact real Franklin Park payload (both real IDs, real UGC-derived areaDesc, real `sent` timestamps): before the fix, showed "+1 more advisory"; after, shows one card with the newer issuance's (correct, longer) time window and no "+more" text |

All verified on-device in both light and dark theme, plus a full `assembleRelease` build to confirm nothing regressed under R8.

### Completed — Radar Removed, Animated Weather Background (2026-07-17)

User feedback: the radar map wasn't earning its place ("I don't see anyone going to like it as it is not that useful"). Removed it entirely rather than continuing to invest in it, and replaced the resulting gap with a full-screen animated background reacting to real conditions — the app's biggest single visual change since dark mode.

| # | Title |
|---|---|
| — | Removed `RadarScreen.kt` (OSMDroid + RainViewer), the `osmdroid` Gradle dependency, the `ACCESS_NETWORK_STATE` permission it required, and its ProGuard `@JsonClass` keep rule — which turned out to be the *only* thing in the codebase using `@JsonClass` at all, so the whole rule went with it. Also removed the now-dead `WeatherViewModel.lastLatLon`, which existed solely to center the radar map |
| — | New `WeatherBackground.kt`: a full-screen animated backdrop behind the entire scrolling `WeatherScreen`, not just the hero. A single shared `timeMs` clock drives every particle; positions are pure functions of `(timeMs, per-particle seed)` computed inside one `Canvas`'s draw phase, so each tick redraws only that Canvas, not the whole screen |
| — | 26 distinct `Scene` values across Clear/Cloud, Liquid Precipitation, Frozen Precipitation, Atmospheric Obscuration, and Convective/Severe categories, classified from real data only: WMO code (extended to split out freezing rain, sleet, and thunder+hail beyond what `WeatherRepository`/`WeatherAdvisor` need), `cloudCoverPct` (Partly/Mostly Cloudy/Overcast — a 3-way split the 4-value WMO code can't express alone), `visibility` (unit-aware mist-vs-fog split at the standard ~1km threshold), `aqi` (haze, and a smoky tint on fog). `Tornado`/`Hurricane` have no forecast code at all, so they're driven by real active NWS alert text instead ("Tornado Warning", "Hurricane Warning", etc.) — more honest than inventing a trigger. `Dust Storm`/`Volcanic Ash` are a deliberate exception: no code, no alert signal, no data source at all — built as real, complete scenes per an explicit product decision, but `classify()` can never actually select them today |
| — | A separate `severeWind` boolean (real `windKmh`/`windGustKmh` ≥ 45 km/h) layers wind-streak particles on top of *any* scene except Tornado/Hurricane — this is what makes heavy snow + high wind read as a blizzard without a dedicated `BLIZZARD` scene |

### Completed — Rain/Snow Accuracy Overhaul (2026-07-17)

User framing: "we are here to help save people's lives... that's the direction we are taking." Audited every place the app talked about precipitation and found it was only ever using Open-Meteo's type-agnostic `precipitation`/`precipitation_probability` fields — real, but unable to say whether it's rain or snow, which are different hazards.

| # | Title |
|---|---|
| — | Added Open-Meteo's real `rain`/`showers`/`snowfall` fields (current, hourly, daily) alongside the existing generic ones. Verified live against the API before writing any code: `snowfall` does **not** follow `precipitation_unit=mm` — it stays in cm, a real 10x unit mismatch, not just a label difference. Added `UnitSystem.snowLabel` rather than reusing `precipUnit` |
| — | The Precipitation metric tile now shows the real, correct type — icon, value, and description all reflect whichever is actually happening (current conditions first, then whichever type dominates the next 12 hours), not a generic "precipitation" figure that could quietly mean either |
| B14 | Bug fix, found while building the above: `WeatherAdvisor.umbrella()` (the free, always-available advice path — no API key needed) could recommend an umbrella on snow days. Its rain-percentage branch fired off `precipitation_probability`, which doesn't distinguish rain from snow, so a high reading read as "high chance of rain" regardless of actual type. Added a real `Ctx.isSnowy` signal (`currentSnowfall`/`hourlySnowfall`, falling back to a WMO-code check) checked before the rain logic in all six advice intents (`umbrella`, `jacket`, `walking`, `driving`, `hiking`, `clothing`), not just the one that was visibly wrong |
| B15 | Bug fix, user-reported: `SparklineTile`'s chart auto-scaled to its own local min/max — correct for an unbounded series like temperature, wrong for a 0–100 probability. A day where precipitation chance only wobbled between 10–25% rendered as a dramatic full-height peak, visually indistinguishable from a genuine 80–100% day. Added `MetricChart.fixedRange` and applied `0f..100f` to the Precipitation tile specifically; other sparklines (Feels Like, Wind) keep auto-scaling, which is correct for them |
| — | `PrecipDetailContent`'s hourly bar chart now colors snow-forecast hours with a distinct fixed color at every intensity, instead of running them through the rain-only green→red intensity ramp — using the same real per-hour `hourlySnowfall` data, threaded through a new `DetailSheet.Metric.hourlySnowfall` field. Its "HOURLY RAIN CHANCE" label (wrong on snow days, since the underlying data is type-agnostic either way) is now the honest "HOURLY PRECIPITATION CHANCE" |
| — | `ChatRepository.weatherBrief()` reports rain and snow as separate, explicit lines (`"snowing: 1.2 cm"` / `"rain: 0.4 mm"`, `"(2.1 cm snow)"` next to an hour/day) instead of one flat `precip` figure; the system prompt now tells the model a bare "% precip" reading doesn't imply rain |

### Completed — Weather Background Light/Dark Contrast Fixes (2026-07-17)

Both found by the user testing on a real device — text description alone wasn't enough to diagnose either correctly; a screenshot settled the first, and precise symptom language ("dark mode is okay, light mode isn't") settled the second.

| # | Title |
|---|---|
| B16 | Bug fix, user-reported + screenshot: a "frosted glass" translucent card fill (`GlassCard` alpha-blending `surface` at ~0.72–0.78 over the new animated background, gated by a `LocalTranslucentCards` composition local) produced a visibly patchy card with hard-edged seams, worst at the rounded corners where more of the busy animated background bled through than the flatter center did. Worse in light mode specifically — dark-on-dark blends forgivingly, light-on-colored doesn't. Real glassmorphism needs actual blur (`RenderEffect`, API 31+), not alpha blending alone. Reverted `GlassCard` to its original always-opaque fill and removed `LocalTranslucentCards` entirely rather than keep a half-working feature around; the animated background is unaffected and still shows in the hero and in the gaps/margins around cards |
| B17 | Bug fix, user-reported: "light mode does not show the changing background according to weather, dark mode seems okay." Root cause: `drawRain`/`drawSnow`/`drawSleet`/`drawHail`/`drawIceSheen`/`drawWindStreaks` all drew particles in white or near-white unconditionally. White pops against the dark-mode gradient; the identical white is nearly invisible against light mode's pale pastel sky stops — alpha tuning alone can't fix a hue that's fundamentally wrong for a light background. The `Scene` classification and base gradient *were* correctly changing per condition in light mode the whole time; the particle layer that would make that obvious just wasn't visible. Every particle renderer now takes a theme-aware `ink: Color` param — dark mode keeps white, light mode reuses this app's existing rain/snow "slate blue" tip-tone family (`tipColors()`) rather than inventing new hex values, plus a modest alpha bump since even a well-chosen color needs enough opacity to read as a 1–2px streak. `drawStars`/`drawThunderFlash` correctly keep plain white unconditionally — stars only render at night, when the sky gradient is dark navy in *both* app themes, and a lightning flash is inherently a white light burst |

Both verified by re-reading the full diff against the reported symptom before committing. Subsequently confirmed on a real release build too: the versionCode 9 sanity-install (see the Launch Checklist in `PLAYSTORE_LAUNCH.md`) showed the animated background rendering correctly and cards fully opaque with no seams, in both light and dark screenshots taken from the device.

### Pending — Priority 3 (larger scope)

| # | Title | Effort |
|---|---|---|
| 28 | Localization: replace hardcoded strings with `strings.xml` | 1–2 days |
| 29 | ~~Weather-change push notification~~ — superseded: background notifications shipped in a different form in versionCode 16 (see `NOTIFICATIONS_ROADMAP.md`) | — |
| 30 | Share current weather | half-day |
| 33 | Onboarding walkthrough for new users | 1–2 days |
| 34 | Play Store screenshot text overlays | half-day (asset work, not app code) |

### Completed — Alert Display Redesign (2026-07-18)

User-reported: two related problems found in the same testing pass — the alert detail sheet cropped content with multiple active alerts, and separately, the main-screen alert card was judged too large for what it needed to show at a glance. Both are the same subsystem (`AlertBannerList`, `ResolvedAlertCard`, `DetailSheet.AlertList`), handled together.

| # | Title |
|---|---|
| B18 | Bug fix, user-reported: with multiple active NWS alerts, `DetailSheet.AlertList` cropped after one screen's worth of content — the 2nd/3rd alert's description/instructions were pushed off the bottom with no way to scroll to them. Root cause: `DetailSheetContent` wraps every sheet type's content in a plain `Column` with no scroll modifier; `ModalBottomSheet` does not add scrolling on its own, and every other sheet type (one metric, one day, one alert) happened to fit within the sheet's max height by chance, so this was a latent bug since the sheet system was built, not something new in this release — `AlertList` was just the first case to reliably exceed it, since it stacked full `AlertDetailContent` (description, instructions, badges) for every active alert in that same unscrollable Column. Fixed two ways, not one: (1) `DetailSheetContent`'s root `Column` now wraps in `Modifier.verticalScroll(rememberScrollState())` as a general safety net for every sheet type, not just alerts; (2) `DetailSheet.AlertList` no longer shows full content at all — it's now a tappable summary-row list (`AlertSummaryRow`: severity dot, event name, `alertTimeWindow()`), and tapping a row opens that one alert's full `DetailSheet.Alert` view via a new `onAlertSelected` callback threaded through `DetailSheetContent`. (1) alone would have technically resolved the crop, but left multiple simultaneous *safety-relevant* alerts buried under each other's full text, which is a worse failure mode here than in an ordinary list |
| — | Design change, user-requested: the main-screen alert indicator (`AlertBannerList`) shrunk from a full four-line `GlassCard` (icon + bold title + subtitle + chevron, plus a "NATIONAL WEATHER SERVICE" eyebrow and a separate "+N more" row) to a single-line severity strip — the same left-accent-bar language `TipBanner` already established elsewhere in the app, not a new visual pattern. This is a different axis of change from two *earlier*, already-reverted attempts at making the card visually exceptional (full-bleed/square, placed above the hero) — smaller, not differently-shaped — so it doesn't reopen that history; it still lives in the ordinary card-flow position. A `SeverityDotCluster` (one dot per active alert, each colored by that alert's own severity, capped at 4 with a "+N" fallback) replaces the old spelled-out "+N more" row, so someone can gauge overall risk ("one rust dot, one gold dot") without tapping in — user confirmed this addressed the stated requirement (severity color + alert count, both still visible, in less space). `ResolvedAlertCard` got the identical treatment (sage green) for consistency between the two — leaving it as a full card while the active-alert strip shrunk would have put more visual weight on the "resolved" state than the "active hazard" one |

Both parts verified by re-reading the full diff against each reported symptom and design requirement, then confirmed on-device against a real live case: South Brunswick Township, NJ was actively carrying two simultaneous NWS alerts (a Severe Flood Watch + an Air Quality Alert) at build time. Screenshots taken of the full flow — the compact strip showing two severity dots, tapping through to the `DetailSheet.AlertList` chooser (summary rows for both), and drilling into the Flood Watch's full `AlertDetailContent` (severity badge, urgency/certainty pills, description) — with a clean logcat throughout (no crashes across launch, strip tap, chooser, and detail drill-down). Shipped as versionCode 10 / 1.0.9.

### Completed — Android 16 Target SDK Compliance (2026-07-21)

Play Console's Policy status page flagged a new, separate-from-Production-access issue while the Production access application was still pending review: "App must target Android 16 (API level 36) or higher," action required by 2026-08-31 or the app loses the ability to publish any future update (existing live listings are unaffected).

| # | Title |
|---|---|
| B19 | Compliance fix: bumped `compileSdk` 35 → 36 and `targetSdk` 35 → 36 in `app/build.gradle.kts` (`app/build.gradle.kts:23,28`), shipped as versionCode 11 / 1.0.10. Low-risk for this codebase: edge-to-edge — the main behavioral surface API 36 changes — was already handled correctly via `enableEdgeToEdge()` (fixed for the API 35 requirement back in B5), and the app has no NDK/native code, no foreground services, and no other component types affected by Android 16's behavior changes. Verified with the same bar as every prior release: `assembleDebug`/`bundleRelease`/`lint` all `BUILD SUCCESSFUL` under Gradle 9.5.0 + AGP 9.3.0 with the new SDK levels (0 new lint issues, same 33 pre-existing warnings), `jarsigner -verify` on the signed AAB, and — new for this release — sanity-installed on a freshly-booted **API 36 emulator** specifically (`Medium_Phone_API_36.0`), not just an older device/emulator: confirmed `target_sdk_version=36` in `nativeloader` logs, a real forecast loaded with the animated background rendering correctly, navigated Weather → Chat → Settings (Settings correctly showed "Version 1.0.10"), zero `FATAL EXCEPTION`/crashes in logcat throughout |

See the "Android 16 (API 36) Target SDK Requirement" section in `PLAYSTORE_LAUNCH.md` for the full notice text and remaining upload steps.

### Completed — Hero Text Contrast Fix (2026-07-21)

User-reported: in light mode, the hero section (location, condition, H/L, feels-like) wasn't clearly legible against `WeatherBackground`'s animated scene — reproducible only at the user's real current location, Franklin Park, NJ. Invoked the `frontend-design` skill and reproduced for real on an API 36 emulator (GPS/city search set to Franklin Park, NJ, light theme) rather than guessing.

| # | Title |
|---|---|
| B20 | Bug fix, user-reported: `CurrentHeader` and the "sky\|speak" wordmark used the fixed app-wide `TextPrimary`/`TextSecondary` tokens, which don't adapt to the actual `WeatherBackground` scene they sit on top of (no card or scrim behind the hero, by design). Reproduced on-device: Franklin Park, NJ's real current condition (Overcast, 95% cloud cover) renders `WeatherBackground`'s flat gray `OVERCAST` rect blended over the sky gradient — pixel-sampled from a real screenshot at RGB ~(193,195,195). `TextPrimary` (near-black) still contrasted fine there, but `TextSecondary` (`onSurfaceVariant`, a mid-gray, ~0xFF78848F) measured only **~2.2:1** against it — a real WCAG failure (floor is 4.5:1 for body text), which is why "FRANKLIN PARK", "Overcast", "H:83° · L:67°", and "Feels like" all read as washed-out gray-on-gray in the reported screenshot while the temperature stayed perfectly legible. Investigating further (via contrast-ratio calculation against the app's own real hex values, not guessing) turned up a second, worse, related failure not directly reproducible at the user's location today: `conditionGradient`'s light-mode sky is deliberately *dark* for night (`0xFF1A2448`) and thunderstorms (`0xFF3A2F50`) regardless of app theme — weather doesn't get lighter because the user's theme preference is light — so the fixed dark `TextPrimary`/`TextSecondary` pair measured **~1.1:1** there, effectively invisible. Both are the same root cause (fixed theme text vs. a data-driven background) so fixed with one mechanism: new `heroBackdropIsDark()` in `WeatherBackground.kt` (reuses the existing private `classify()` so it can never drift from the actually-drawn `Scene`) and `heroTextColors()` in `WeatherComponents.kt`, wired into `WeatherScreen.kt`'s `WeatherContent`. Dark theme is untouched (its sky stops are already recalibrated dark enough — see B17/the Design Audit section). In light theme: night/thunder/thunder+hail/tornado/hurricane/volcanic-ash scenes flip to a light-on-dark pair borrowed verbatim from the dark theme's own `onBackground`/`onSurfaceVariant`; every other scene keeps `TextPrimary` unchanged but swaps the secondary tone for `0xFF3F5670` — reused from `tipColors()`'s existing RAIN tone and `drawRain`'s light-mode ink (B17) rather than inventing a new color. Measured after the fix: ~4.29:1 for the exact reproduced Overcast case (pixel-sampled again from a real after screenshot: text `0xFF3F5670` against background ~(196,194,202)), up to ~5.6:1 for lighter pastel scenes (calculated against Snow's sky stop), and ~4.3–12:1 for the dark-backdrop flip pair against Thunder's and Night's sky colors. Two considered-and-rejected alternatives, consistent with this app's own design history: a translucent panel behind the hero (already tried and reverted, B16 — patchy seams, worse in light mode) and a bordered/shadowed card treatment (already tried and reverted for the alert banner in the Design Audit section — the hero is deliberately borderless typography, and the "system notification" look was the specific thing user feedback rejected there). Verified on-device: before/after screenshots at the identical real Franklin Park, NJ location and time, both pixel-sampled (not eyeballed) to confirm the measured contrast improvement; `assembleDebug`/`lint` both `BUILD SUCCESSFUL` with the change |

Not yet committed — left staged for review, per the user's usual workflow of driving commits themselves.

### Completed — Hero Font Weight Fix (2026-07-21)

User-reported, same conversation as B20: "the font in the hero section looks weak" in light mode, "not that prominent in dark mode" — a related but distinct issue from the color-contrast fix above (this one persists even with correct contrast).

| # | Title |
|---|---|
| B21 | Bug fix, user-reported: even after B20 fixed hero text *color* contrast, the hero's already-light font weights (`Thin` for the 96sp temperature, `Light` for the "sky\|speak" wordmark, `Normal` for location/condition/H-L/feels-like) read as visually weak specifically in light theme. Root cause is a real optical effect, not a rendering bug: dark text on a light background reads thinner than the identical weight in light text on a dark background (irradiation — a bright surround makes a dark shape look smaller/thinner than the same shape reversed) — confirmed by the user's own direct comparison between the two themes, not assumed. Fixed with `heroWeight(base: FontWeight)` in `WeatherComponents.kt`: steps every hero weight up one level in light theme only (`Thin→ExtraLight`, `Light→Normal`, `Normal→Medium`, `Medium→SemiBold`), returns `base` unchanged in dark theme. Applied to every `CurrentHeader` text element and the wordmark — the same element set `heroTextColors` (B20) covers. Verified on-device at Franklin Township, NJ (same region/conditions as B20's Franklin Park repro): light-mode hero visibly reads heavier in an after screenshot compared to the B20 fix alone; dark mode re-screenshotted and confirmed unchanged, as designed (the function returns the original weight there) |

Verified with `assembleDebug`/`lint` both `BUILD SUCCESSFUL`. Committed alongside B20.

### Completed — Hero Backdrop-Darkness Detection Fix (2026-07-21)

Found during release prep for versionCode 11 — not user-reported, caught by the project's own sanity-install process. Selecting Franklin Park, NJ on the signed release build (real device time put it at night there) reproduced a variant of the B20 bug that B20 itself didn't cover.

| # | Title |
|---|---|
| B22 | Bug fix, found via on-device release-build sanity testing: `heroBackdropIsDark()` (added for B20) derived hero-darkness from `WeatherBackground`'s `classify()` — the decision tree that picks which *particles* to draw — checking only whether the result was `Scene.CLEAR_NIGHT`/`FAIR_NIGHT`/`THUNDER`/etc. But `conditionGradient()` (the function that actually paints the hero's background color) is a *separate* decision tree with different branch order: its codes-2-3 (Overcast/Cloudy) case doesn't check `isDay` in `classify()`, yet `conditionGradient`'s own `sky` selection *does* fall through to a dark navy `!isDay` branch for those same codes, since Overcast isn't one of the four explicit precip/fog ranges checked first. Net effect: night + Overcast (and likely night + any other cloudy/clear/haze condition) painted a dark backdrop that `heroBackdropIsDark()` didn't detect, so hero text stayed in the light-backdrop (dark-text) pair — reproduced live at Franklin Park, NJ at night on the signed release APK, pixel-sampled: temperature text (`0xFF2B2F36`) measured only ~2.3:1 against the real background (~RGB 93,100,122), the same failure class as B20's original Overcast case. Fixed by rewriting `heroBackdropIsDark()` to directly mirror `conditionGradient`'s own `sky` branch order/ranges (`code in 95..99`/`71..86`/`51..82`/`45..48`/`!isDay`/else) instead of reusing `classify()`'s `Scene`, plus keeping the alert-driven Tornado/Hurricane check separately (since `conditionGradient` has no alert awareness — `WeatherBackground` layers its own dark overlay rect for those independent of the base gradient). Simplified the function's signature in the process — it no longer needs `cloudCoverPct`/`visibility`/`visibilityUnit`/`aqi`, since none of those affect `conditionGradient`'s sky color. Verified on the exact same live repro (signed release APK, Franklin Park NJ, real nighttime data): temperature now renders `0xFFE0E6ED` against the same dark background, ~4.68:1 contrast; re-verified Weather/Chat/Settings navigation with zero crashes |

This is exactly the kind of thing the project's "always sanity-install the real signed build, don't just trust a successful compile" practice (see the Launch Checklist history) exists to catch — a scenario the light-mode-daytime testing in B20/B21 simply never exercised. Verified with `assembleRelease`/`lint` both `BUILD SUCCESSFUL`.

### Open — Android Vitals Findings, First Production Release (2026-07-27)

Play Console's **Monitor and improve → Android vitals → Overview** surfaced "5 actions recommended" against the versionCode 11 (1.0.10) build within ~10 minutes of it going live in Production — all `Technical quality`/`User experience` recommendations, none of them policy violations or anything blocking the app's continued publish/update ability (that's a separate, already-satisfied requirement — see the Android 16 target SDK section above). Investigated each against the actual codebase (`app/build.gradle.kts`, source tree) rather than acting on the Play Console text alone, since three of the five clearly share one root cause.

**Root cause hypothesis, three of five findings:** every AndroidX/Compose dependency in `app/build.gradle.kts` was last bumped around when `compileSdk`/`targetSdk` was still 35 (see dependencies block, e.g. `compose-bom:2024.12.01`, `androidx.core:core-ktx:1.13.1`, `androidx.activity:activity-compose:1.9.3`, `androidx.glance:glance-appwidget:1.1.1`, `com.google.android.gms:play-services-location:21.3.0`) — B19's Android 16 fix bumped only `compileSdk`/`targetSdk`, not the library stack itself. That stack is now well over a year stale relative to this release, which is a plausible single explanation for the fragment/edge-to-edge findings below, since none of the flagged deprecated calls (`setStatusBarColor`, `setNavigationBarColor`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`) appear anywhere in this app's own source — confirmed via `grep` across `app/src/main` — so they're coming from inside a library's own internals, not app code. `MainActivity.kt` already calls `enableEdgeToEdge()` correctly (the fix from B5), so the app-code side of edge-to-edge handling isn't the gap.

| # | Play Console finding | Investigation | Recommended fix |
|---|---|---|---|
| V1 | "Your app uses an outdated SDK version of androidx.fragment:fragment" (reports 1.1.0, recommends 1.2.1+) | Not a direct dependency anywhere in `app/build.gradle.kts` — confirmed via grep. It's pulled in transitively, most likely via `activity-compose`, `play-services-location`, or `glance-appwidget`, all of which are themselves stale (see above). | Bump the direct dependencies that plausibly pull it in (`androidx.activity:activity-compose`, `androidx.glance:glance-appwidget`, `com.google.android.gms:play-services-location`) to their current latest stable releases; re-check this vitals page after the next release to confirm the transitive version moved. Don't hand-pin `androidx.fragment` directly unless the bump alone doesn't resolve it — this app has no direct UI dependency on Fragments (it's 100% Compose), so a pin would just be papering over the real transitive source. |
| V2 | "Edge-to-edge may not display for all users" — "apps targeting SDK 35 will display edge-to-edge by default... investigate this issue" | Likely the same root cause as V3 below (deprecated internals in a stale library), not a gap in this app's own edge-to-edge handling — `enableEdgeToEdge()` is already correctly called in `MainActivity.kt` (verified working on a real API 36 emulator during the B19 release). | Same fix as V1/V3 (dependency bump), then a real on-device visual check across Weather/Chat/Settings on a fresh API 36 device/emulator to confirm insets still render correctly post-bump — this is a user-experience finding, not just a lint warning, so it needs an eyes-on check before considering it closed, same bar as every other release in this project. |
| V3 | "Your app uses deprecated APIs or parameters for edge-to-edge" — `android.view.Window.setStatusBarColor`, `setNavigationBarColor`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`; starts in `androidx.core.graphics.drawable.IconCompat$Api23Impl.toIcon` plus two obfuscated symbols (`na0.b`, `f2.o`) | None of these three deprecated APIs appear in this app's own source (confirmed via grep) — the stack trace starting in `androidx.core`'s `IconCompat` confirms this is internal to the `androidx.core` library itself (currently pinned to `1.13.1`), not app code needing a migration. | Bump `androidx.core:core-ktx` to its current latest stable release — this is very likely a library-internal fix already shipped upstream in a version newer than 1.13.1, not something to migrate by hand in this codebase. |
| V4 | "Improve your app's performance with bitmap downsampling" — `BitmapFactory` used without `Options.inSampleSize` in obfuscated class `cr0.c` | `BitmapFactory` does not appear anywhere in this app's own source (confirmed via grep). The only dependency in this codebase that renders bitmaps at all is `androidx.glance:glance-appwidget` (Glance renders widget composables to bitmaps for `RemoteViews`) — `cr0.c` is consistent with an R8-obfuscated class from that library, currently pinned to `1.1.1`. | Not directly fixable in this codebase's own source since it's inside a third-party library's internals. Bump `androidx.glance:glance-appwidget` as part of the same dependency-refresh pass as V1–V3 and re-check whether a newer release addresses it; if not, this one may simply need to wait on upstream and isn't worth working around locally. |
| V5 | "Improve your app's memory and performance with R8 optimisation" — "Optimised resource shrinking isn't enabled" | `app/build.gradle.kts`'s release build type already sets `isShrinkResources = true` (added back at initial launch prep, item L-something / "Add `isShrinkResources = true`" in the original Launch Checklist) — so *some* resource shrinking is on. Play Console appears to be asking for a newer/stricter shrinking mode specific to whatever this project's current AGP version (9.3.0, or 9.3.1 per the uncommitted bump sitting in the working tree) actually calls it — **not confirmed**, since guessing the wrong Gradle DSL syntax here risks silently breaking `bundleRelease` (a release-signing build), which is a worse outcome than leaving this one finding open a bit longer. | **Needs research before touching `build.gradle.kts`** — check Android Studio's own Build Analyzer suggestion (it usually offers a one-click "apply fix" for this exact recommendation) or the AGP 9.3.x release notes for the actual current flag/DSL name, rather than a blind guess here. Do this as part of the same release that resolves V1–V4, verified with a full `assembleDebug`/`bundleRelease`/`lint` pass same as every prior release in this project, not just a successful compile. |

**Not yet done:** none of V1–V5 have been implemented as code changes — this section is the investigation and fix plan only, written up before touching any dependency versions so the reasoning is on record. Bundling all five into one dependency-refresh release makes sense given the shared root cause for V1–V4; V5 needs its own confirmed-correct fix rather than being bundled in on a guess. Whenever this ships, it'll be the first post-launch update to a **live Production app**, so the same discipline the launch releases used (`assembleDebug`/`bundleRelease`/`lint` clean, `jarsigner -verify`, a real on-device sanity install navigating all three screens with a clean logcat) still applies — arguably more so now that real users, not just closed testers, are on the other end of a bad release.

### Completed — Store Listing Content Fix (2026-07-27)

Found while spot-checking the live Play Store listing right after the Production launch, using the actual copy pasted back from the live page rather than assuming Console matched this repo's drafted content.

| # | Title |
|---|---|
| B23 | Content bug, found via direct comparison of the live listing text against `PLAYSTORE_LAUNCH.md`'s drafted description: the Store listing's full description ("About this app") was stale by two shipped features. It still described "Live precipitation radar with play/pause and a frame scrubber" and OpenStreetMap/RainViewer attribution — the entire radar feature was removed from the app on 2026-07-17 (see "Completed — Radar Removed, Animated Weather Background" above), so a prospective user reading the live listing would expect a feature that doesn't exist. It also still described the old static per-condition hero gradient rather than the full-screen animated `WeatherBackground` that replaced it the same day, and omitted both the NWS severe-weather-alerts feature (shipped 2026-07-16) and the rain-vs-snow accuracy work entirely. Root cause: the corrected description was drafted in `PLAYSTORE_LAUNCH.md` back on 2026-07-17 but the Console-side paste was tracked as an open checklist item that never got done before Production launch — Console holds its own independent copy of the listing text, so editing this file alone was never going to fix it. Fixed by pasting the corrected description (already-drafted, unchanged) into Play Console → Store presence → Main store listing and submitting for review. Screenshot count on the live listing was confirmed correct (5, matching `store_assets/`); individual screenshot content wasn't independently re-verified. The Data Safety summary card on the live listing showed only "Location" and not chat data — not confirmed as an actual form gap vs. an abbreviated public-facing summary view; flagged for a direct check next time the Data Safety form is open in Console |

### Completed — Dependency Refresh (Android Vitals V1–V3) & Internal Testing Track Fix (2026-08-03)

User caught this by checking Play Console directly rather than assuming versionCode 11's Production publish closed the loop: the Android 16 target-API warning was still showing a full week after publish, now with specific text ("Your highest non-compliant target API level is Android 15 (API level 35)") that ruled out simple re-scan lag. Investigated with real Play Console screenshots rather than guessing: the **Internal Testing track had never been updated past versionCode 4 (1.0.3, targetSdk 35)** — visible in the "Latest releases and bundles" table as still "Available to internal testers," 0% install base, but an *active* release. Google's target-API policy evidently scans every active track, not just Production, so a stale unused Internal Testing release was enough to keep tripping the warning even with versionCode 11 (targetSdk 36) at 100% on both Closed Testing and Production.

| # | Title |
|---|---|
| — | Attempted fix: promote versionCode 11 to Internal Testing. Blocked two ways — uploading the same AAB failed with "Version code 11 has already been used" (Play Console requires versionCodes to be unique app-wide, not per-track), and "Promote release" from Closed Testing/Production didn't offer Internal Testing as a destination at all (promotion appears to only go "up" the ladder). **Conclusion, applies to every future release:** upload to Internal Testing *first*, then promote up through Closed Testing → Production — the reverse of how versionCode 6 through 11 were all actually handled (uploaded directly to Closed Testing, Internal Testing left behind) |
| V1/V2/V3 | Fixed via dependency bump, addressing the three Android Vitals findings that shared a stale-dependency root cause (see the Open Android Vitals section above): `compose-bom` 2024.12.01 → 2026.06.01, `androidx.core:core-ktx` 1.13.1 → **1.17.0**, `androidx.activity:activity-compose` 1.9.3 → 1.13.0, `androidx.lifecycle:lifecycle-runtime-compose`/`-viewmodel-compose` 2.8.7 → **2.10.0**, `com.google.android.gms:play-services-location` 21.3.0 → 21.4.0. The absolute-latest `core-ktx` (1.19.0) and `lifecycle` (2.11.0) were tried first and rejected by the build itself — `checkDebugAarMetadata` failed, both now require `compileSdk 37`, which this project doesn't have (a separate, larger change than intended here). Stepped back to the newest versions confirmed compatible with `compileSdk 36` |
| V4 | Confirmed still unfixable by version bump: `androidx.glance:glance-appwidget` has had no stable release since 1.1.1 (Oct 2024), per the official AndroidX release notes — exactly as predicted when this was first investigated. Left open, waiting on upstream |
| V5 | Not directly touched — still no confirmed-correct DSL to apply. Notable side-observation: `assembleRelease` under AGP 9.3.1 ran a task literally named `optimizeReleaseResources`, suggesting optimized resource shrinking may already be active automatically now that the project is on AGP ≥9.0 with `isShrinkResources = true` (AGP's own release notes describe this as becoming standard behavior at 9.0). Not confirmed resolved — needs a direct check of Play Console's vitals page once versionCode 12 is live on a track |
| — | Also bumped AGP `9.3.0 → 9.3.1` in the top-level `build.gradle.kts` (was already sitting as an uncommitted change before this work started) |
| — | Shipped as versionCode 12 / 1.0.11. Verified: `assembleDebug`, `lint`, `bundleRelease` all `BUILD SUCCESSFUL` (lint: no new errors introduced); `jarsigner -verify` on the signed AAB → jar verified, same keystore (cert valid to 2053-11-16); `assembleRelease` produced a signed installable APK. On-device sanity install performed directly by the user (not automatable in the agent's own environment — no attached device or emulator there): confirmed "Version 1.0.11" in Settings, clean Weather/Chat/Settings navigation, location permission flow, theme/unit toggles, edge-to-edge rendering, and chat streaming, all with no crashes |
| — | New Play Console upload warning, found while uploading versionCode 12 to Internal Testing: "This App Bundle contains native code, and you've not uploaded debug symbols." Non-blocking (a "Warning," not an "Error" — Console still allows the release to proceed), but investigated before dismissing it rather than clicking past it blind. Confirmed via `unzip -l` on the actual AAB: this release bundles `libandroidx.graphics.path.so` for all four ABIs (arm64-v8a, armeabi-v7a, x86, x86_64) — a small prebuilt native library pulled in transitively by the newer Compose UI from this release's `compose-bom` bump, not present in versionCode 11. The app still has zero native code of its own (no `externalNativeBuild`/CMake setup) — the existing `ndk { debugSymbolLevel = "FULL" }` release-build setting (added back in B5) only bundles debug symbols for a project's *own* NDK-built code, so it has no effect on a third-party AAR's already-stripped prebuilt `.so`. Not fixable from this project's side without `androidx.graphics.path` publishing a symbols artifact upstream — same category as V4 (`glance-appwidget`). Safe to proceed past |
| B24 | Bug found during that sanity pass — confirmed pre-existing, not a v12 regression, since `WeatherWidget.kt` wasn't touched by any of the above changes: the home-screen widget shows significant blank space once resized larger than its largest declared breakpoint, and even at some default launcher placements. Root cause: `sizeMode = SizeMode.Responsive(setOf(SMALL, MEDIUM, WIDE, LARGE))` caps at LARGE (250×110dp) — in Glance's Responsive mode, `LocalSize.current` snaps to the nearest declared breakpoint rather than the widget's true on-screen size, so content is measured against that breakpoint's nominal dimensions while the actual `AppWidgetHostView` (often genuinely larger, depending on the launcher's grid) stretches the background to fill anyway — producing a correctly-styled card with content clustered in one corner and the rest left blank. Not fixed here; scoped into the next release (see below) |

### Completed — versionCode 12 Production Rollout & Vitals Root-Cause Investigation (2026-08-04)

versionCode 12 was promoted Internal Testing → Closed Testing → Production (staged rollout starting at 20%, all via "Promote release" — same artifact throughout, no re-uploads, no versionCode conflicts). At 20% rollout (4 installs), Android Vitals showed user-perceived crashes and ANRs flat at 0 for the full window, with crash/ANR *rate* reporting "Data unavailable" (Play Console needs more session volume than 4 installs to compute a rate) and no entries under "Issues affecting the most users." Clean but statistically thin. Given the low functional risk of this release (dependency-version bump only, no behavior changes, already sanity-tested on-device before shipping), rollout was increased to 100%.

User then flagged that the live release's own "Monitor and improve" panel still showed **4 of the original 5 Android Vitals actions** against release 12 — not fully cleared by the versionCode 12 dependency bump as hoped. Investigated for real this time rather than continuing to guess or assume Console lag:

| # | Finding |
|---|---|
| V1, real root cause | Ran `gradle dependencyInsight --dependency androidx.fragment:fragment --configuration releaseRuntimeClasspath` against the actual project. Confirmed `androidx.fragment:fragment:1.1.0` is pulled in by **`com.google.android.gms:play-services-base`/`play-services-basement:18.9.0`**, both transitive dependencies of `play-services-location:21.4.0` — Google's own GMS base libraries pin that fragment version internally, independent of which `play-services-location` release this project uses. The versionCode 12 bump (21.3.0 → 21.4.0) genuinely could never have cleared this finding; the original activity-compose/glance-appwidget guess from the first investigation was wrong. Per the original V1 entry's own pre-approved fallback ("a pin would just be papering over the real transitive source" *unless the bump alone doesn't resolve it* — now confirmed it doesn't), the real fix is a direct `implementation("androidx.fragment:fragment:1.8.9")` declaration to force Gradle's conflict resolution to the higher version app-wide. 1.8.9 (Aug 2025) confirmed as the current stable release without the `compileSdk 37` requirement that ruled out the latest `core-ktx`/`lifecycle` in versionCode 12. **Fixed in versionCode 13 — see below** |
| V2/V3 | Still showing on the live release. Investigated further (see below) — found strong cross-framework corroborating evidence rather than a specific traceable dependency, so treated as the same "wait on upstream" category as V4 rather than fixed |
| V4 | Dropped off the visible "actions recommended" list (5 → 4) at 20% rollout. **Not confirmed as fixed** — `androidx.glance:glance-appwidget` wasn't touched by versionCode 12 at all, so this is more likely just not yet re-detected at low install volume than an actual resolution. Don't treat as closed |
| V5 | Still showing. This answers the open question from versionCode 12's own build (the `optimizeReleaseResources` task appearing under AGP 9.3.1) — that was **not** evidence of an automatic fix as hoped; the actual `optimization { }` DSL change was still needed. **Fixed in versionCode 13 — see below** |

Plan carried out as stated: both fixes folded into **v13 alongside the widget redesign**, rather than a dependency-hygiene-only release in between.

Also surfaced in the same conversation and deliberately deferred rather than fixed now: the widget has no alert indicator at all (a real functional gap, since NWS alerts are a headline in-app feature but invisible on the widget — flagged directly by user feedback that people check the widget specifically for weather *and* alerts without opening the app), uses raw system emoji instead of the app's own `WeatherGlyph` icon set (inconsistent across OEM emoji fonts, off-brand), and has a flat single-color Material-You background with no condition-based visual identity, unlike every other screen in the app. All shipped in versionCode 13 — see below.

### Completed — versionCode 13: Vitals Fixes + Widget Redesign (2026-08-04)

The largest single release in the project's history by file count touched (9 modified, 2 new). Verified at each stage with the project's usual bar (`assembleDebug`/`lint`/`bundleRelease`/`assembleRelease`/`jarsigner -verify`, plus the full 26-test unit suite once `HourEntry` — a widely-shared model — changed shape), and additionally cross-checked against a real device/emulator this time (see the on-device findings below), not compile success alone.

**Vitals fixes, both confirmed via direct experimentation rather than trusting AI-summarized docs (two separate fetches of the same AGP page had disagreed with each other on `enable` vs `enabled`):**

| # | Fix | Verification |
|---|---|---|
| V1 | `implementation("androidx.fragment:fragment:1.8.9")` added directly to `app/build.gradle.kts`, per the root cause found investigating versionCode 12 | `gradle dependencyInsight` re-run: confirms Gradle now resolves the whole graph to 1.8.9 via conflict resolution, overriding the GMS-forced 1.1.0 |
| V5 | `optimization { enable = true }` added to the release build type, alongside (not replacing) the existing `isMinifyEnabled`/`isShrinkResources`/`proguardFiles` lines | Tested directly against the real installed AGP 9.3.1 before touching the committed build: `gradle help` (which fully configures the project, so an invalid DSL member fails immediately) confirmed `enable` is correct, then a full `clean bundleRelease` confirmed the new block coexists with the legacy lines without conflict, despite AGP's own docs implying it "replaces" them |
| V2/V3 | Investigated (not fixed) — found multiple *unrelated* frameworks (Flutter, .NET MAUI, React Native Screens) reporting the identical Play Console warning with the same deprecated-API list, none traceable to their own app code either. Concluded this is a platform/library-internal Android 15+ finding (plausibly `IconCompat`'s internal icon-building path, used pervasively including by Glance), not something any dependency bump in this app can address. Same "wait on upstream" bucket as V4 |

**Widget redesign**, prompted by direct user testing (screenshots at each round, not guesswork):

| # | Change | Notes |
|---|---|---|
| — | **Alert indicator** | Severity-colored dot + event name on MEDIUM/TALL/WIDE/LARGE/XLARGE, reusing `WeatherComponents.kt`'s `alertColors()` accent values (`widgetAlertColor()`, a plain non-Composable copy since Glance has no MaterialTheme). On WIDE specifically, an active alert replaces the hourly line rather than sharing it — not enough room for both, and an alert is more urgent |
| B24 | **Blank-space fix, two rounds** | Round 1 (breakpoints + `Box` centering): added a `TALL` (110×220dp) breakpoint for narrow-but-tall placements that previously fell back to MEDIUM and wasted the extra height, plus wrapped the root composable in a centered `Box` so leftover space read as balanced padding. User feedback after testing: "still a lot of underutilized space." Round 2 (the actual fix): checked Glance's real `Row`/`Column` source — it has no `Arrangement` (no `SpaceBetween`/`SpaceEvenly` like Compose UI), so centering a fixed-size block was never going to be enough. Switched every tier to `fillMaxSize()` content with `Spacer(GlanceModifier.defaultWeight())` at the right points, so real extra space actively distributes instead of sitting as a static border |
| — | **Condition-aware gradient background** | Extracted `conditionGradient()`'s sky-color selection out of `WeatherComponents.kt` into a new plain function, `util/ConditionColors.kt`'s `skyColor(code, isDay, isDark)` — one shared source of truth for both the in-app hero and the widget, instead of a second copy that could drift. `conditionGradient()` itself is now a 2-line wrapper. Widget renders a small gradient bitmap per update (`WidgetRendering.kt`'s `renderGradientBitmap`, via `android.graphics.LinearGradient`) fading from the condition's sky tone into the widget's existing Material You accent color, rather than replacing that personalization outright |
| — | **Real icons instead of emoji** | `WeatherGlyph.kt`'s `drawWeather`/`glyphFor`/`Glyph` made `internal` so the widget can call them directly — same shapes as the rest of the app. `renderGlyphBitmap()` renders them to a `Bitmap` via `CanvasDrawScope` + the `Canvas(c: android.graphics.Canvas): Canvas` factory (verified against the real `androidx.compose.ui.graphics` source rather than guessed, after an initial wrong guess at `asComposeCanvas`). Every `weatherEmoji()` call site across all six tiers replaced with a `WidgetGlyph` composable, `remember()`-cached per (code, isDay, size) |
| — | **Widget background transparency, user-controlled** | New Settings → "Widget Background" section (Opaque/Transparent, same `OptionPill` pattern as Theme/Units), persisted via `PreferencesStore.getWidgetTransparent()`/`setWidgetTransparent()` (defaults opaque — no behavior change unless opted in), applied as `TRANSPARENT_ALPHA = 0.55f` to both the gradient and the flat fallback background. `SettingsViewModel.setWidgetTransparent()` calls `WeatherWidget().updateAll()` immediately so the change is visible without waiting for the next scheduled refresh |
| — | **WIDE hourly-row overflow** | Found via a real device screenshot the user sent — the inline hourly summary line ("6 PM ☀️26° 7 PM...") cropped its last entry, same overflow class as an earlier `HourlyStrip` bug but missed in this second spot (fixed spacers, no `fillMaxWidth()`/weighting). Fixed with the identical `fillMaxWidth()` + per-entry `defaultWeight()` pattern |
| — | **`HourEntry.feelsLikeC`** | Added to the shared hourly model (defaults to `tempC` so pre-existing call sites like `Previews.kt` don't need changes), populated in `WeatherRepository` from Open-Meteo's `apparent_temperature` — which was already being fetched into a separate list for chart use, just never threaded into `HourEntry` itself |
| — | **XLARGE detail rows + vivid widget-only icon colors** | User referenced another weather app's widget (AccuWeather) as a design target — adopted the structural idea (full-width rows: time · icon · temp · feels-like · precip%, replacing the column-strip only on XLARGE, which has the height budget for it; LARGE keeps its existing compact strip) using this app's own wording ("Feels like," not that app's trademarked term). For the more saturated icon look, refactored `WeatherGlyph.kt`'s shape functions to take a `GlyphColors` palette parameter instead of hardcoded constants — `MutedGlyphColors` (unchanged) stays the in-app default, `VividGlyphColors` (new) is used only by the widget's bitmap renderer. The in-app icon palette itself is untouched — it's a documented, deliberate "muted so it sits calmly" choice, not something this request was about |

**Not independently verified by the agent** (no device/emulator visual-render access for placed widgets, confirmed via repeated failed `adb shell input draganddrop`/`swipe` attempts at automating the launcher's long-press-drag gesture) — verified instead through real screenshots the user captured and shared at multiple rounds, which is how the B24-round-2 and WIDE-overflow issues were actually found. App-level testing (install, launch, navigate, Settings toggle) *was* done directly via `adb` against the same emulator the user's own screenshots came from, including catching and fixing an unrelated signature mismatch (a stray debug-signed install left over from Android Studio's Run button) before that testing could even start.

### Completed (investigation) — Widget Visual QA, versionCode 13 (2026-08-13)

Requested directly ("do the widget visual QA. I feel there are issues") given how much changed in the v13 widget redesign and that no independent visual pass had happened yet. Launcher drag/drop automation was re-confirmed unreliable in this environment (see above), so a debug-only harness was built instead:

- **`WidgetQaActivity`** (`app/src/debug/java/com/example/weatherly/widget/WidgetQaActivity.kt`, registered only in `app/src/debug/AndroidManifest.xml`, `exported="true"` so `adb shell am start` — running as the `shell` uid — can launch it; never present in release builds) hosts `WeatherWidget` itself via a real `AppWidgetHost`. Same-package `bindAppWidgetIdIfAllowed` alone returned `false` on this Android 16 build (no automatic same-package exemption, contrary to the initial assumption) — fixed with `adb shell appwidget grantbind --package <pkg> --user 0`, a shell command that exists specifically for this kind of test automation. For each size tier it then sets `AppWidgetManager` options (`OPTION_APPWIDGET_MIN/MAX_WIDTH/HEIGHT`) to drive Glance's `SizeMode.Responsive` breakpoint selection, sets the `AppWidgetHostView`'s actual on-screen `LayoutParams`, waits, and draws the view to a `Bitmap` saved as a PNG under `getExternalFilesDir(null)/widget_qa/`. Environment notes for next time: the dev machine's own Android Studio instance running alongside the emulator was enough to starve the emulator guest's CPU (internal load average briefly hit 25–45) and hang `adb install`/`pm install` for minutes — restarting the emulator cleanly (not just retrying) resolved it; and `am start` needs the real installed package name, `io.github.smenon2710.skyspeak` (the `applicationId`), not the `com.example.weatherly` namespace used for class/component names.
- **First run produced nothing but the loading placeholder in every one of 9 captures**, spaced 3s apart. This turned out to be real signal, not a harness bug: `WeatherWidget.loadWeather()` (see the cache-reuse finding below) blocks the entire composition on a fresh network fetch — no cache-first paint — and that fetch was observed taking **25–50 seconds** on this machine. A 3-second per-tier delay was simply too fast to ever catch a finished composition. Fixed the harness to wait a full 40s per tier (each options change restarts the fetch regardless, so there's no way around paying this cost per capture) and re-ran.
- **Confirmed and FIXED — no cache reuse.** `WeatherWidget.loadWeather()` was constructing a **new `WeatherRepository(context)` on every single `provideGlance()` call**, but `WeatherRepository`'s 30-minute cache (`memoryCache`) is a private instance field, not shared/static. So the widget never benefited from that cache: every scheduled update and every `onAppWidgetOptionsChanged` (i.e. every resize) triggered a brand-new full network fetch (forecast + air quality + NWS alerts in parallel) — which is also *why* the QA harness's rapid resizing kept interrupting itself on the first run (each options change restarted a 25–50s fetch before the previous one finished, producing a perpetual loading placeholder that first looked like a hang). **Fixed**: `WeatherWidget` now holds one `@Volatile`/double-checked-locked `WeatherRepository` in a companion object, built with `context.applicationContext`, so repeated calls within the same process actually hit its cache. Verified two ways: `assembleDebug`, `lint`, and the full 26-test unit suite all still pass; and re-running the QA harness showed every tier after the first resolving to real content within its 6s wait (vs. every tier needing the full 40–50s before) — direct confirmation the fix works, not just a compile check.
- **Confirmed real bug, more severe than first scoped — breakpoint downgrade affects nearly every tier, not just the top two.** Re-ran all six breakpoints in isolation (each given its own long settle time, no competing options changes, to rule out stale/in-flight content as a confound) and found: at **MEDIUM, TALL, WIDE, and LARGE's exact nominal sizes**, the widget renders **`SmallWidget`'s layout** (just a centered icon + temperature — no location, no header, no hourly data). At **XLARGE's exact nominal size**, it renders **`LargeWidget`'s layout** instead of its own full-detail `HourlyRow` list. Only SMALL itself (nothing to downgrade to) and the deliberately-oversized-host tiers rendered their intended layout. Two follow-up checks specifically to find the root cause: (1) suspected the harness's own `dp → px` conversion (`.toInt()` truncates, so an "exact" 300dp width becomes a hair under 300dp) — fixed to `ceil()` and re-tested LARGE/XLARGE in isolation again; **the downgrade persisted even with the real frame confirmed slightly *larger* than nominal** (657×289px = 250.3×110.1dp; 788×657px = 300.2×250.3dp), ruling out sub-pixel rounding as the cause. (2) The three oversized-host tiers (real frame 30–230dp bigger than nominal in each dimension) **did** render their correct, intended layout every time. Together this points to a real, non-trivial system-reserved inset (plausibly widget corner-radius or launcher-applied padding) being subtracted from the reported size before Glance's `SizeMode.Responsive` matches it against declared breakpoints — small margins aren't enough to clear it, but large ones are.

- **Fixed and verified — breakpoint downgrade + clipping, in two passes.** Pass 1: added a `MARGIN` constant to `WeatherWidget.kt` that shrinks every declared breakpoint except SMALL (the floor of the set — nothing to downgrade to, no margin needed) below its true target size, giving Responsive matching headroom to clear whatever inset it's fighting. Binary-searched the margin empirically with the QA harness, driving real host frames fixed at each breakpoint's **original** (pre-margin) target dp size — the exact sizes that reproduced the bug: **8dp was not enough** (MEDIUM still downgraded to SMALL at a real 110×110dp host); **16dp fixed selection for every one of the six tiers**.
  - **But at MARGIN=16, four of the five shrunk tiers (MEDIUM/TALL/WIDE/LARGE) then visibly clipped content** — degree symbols and location text cut off, a clipped last hourly row/column. Root cause: Glance has no way to decouple "match this breakpoint against a smaller size" from "lay out this breakpoint's content for a smaller canvas" — shrinking the declared `DpSize` does both at once, and those four composables' content was tuned to just fit their *original*, larger sizes. Only XLARGE (which had slack in its original design) rendered cleanly.
  - **Pass 2 — layout tightening.** Reduced the four affected composables' outer padding (`WidgetContent`'s per-tier dispatch, 12dp/6dp → 8dp/2dp) and tightened internal spacing and font sizes throughout `MediumWidget`/`TallWidget`/`WideWidget`/`LargeWidget` and the shared `MorningFocus`/`DaytimeFocus`/`NightFocus`/`LargeHeader`/`HourlyStrip` composables they call (roughly 2-4sp off secondary text, 1-3dp off spacers, sized for the real MARGIN-dp-smaller canvas). Re-ran the QA harness at every breakpoint's original target size afterward: **all six tiers now render their own correct layout with no clipping**, confirmed visually (screenshots of MEDIUM, TALL, WIDE, LARGE, XLARGE all clean).
  - **Not independently verified**: the MORNING and NIGHT variants of the shared Focus composables (`MorningFocus`/`NightFocus`) — only DAYTIME was checked, since the emulator's system clock couldn't be changed without root (`adb root` → "adbd cannot run as root in production builds" on this AVD image) and the real device time during testing fell in DAYTIME's range. DaytimeFocus was the more cramped of the three originally (largest hero font, 30sp before tightening vs MorningFocus's 26sp and NightFocus's 22sp) and it now renders clean, so there's reasonable but unconfirmed confidence the other two also fit — flagged as a real device follow-up, not assumed resolved.
  - Verified nothing else broke: `assembleDebug`, `lint`, the full 26-test unit suite, and a full signed `bundleRelease` (R8 + resource shrinking + signing — this project's usual release-readiness bar) all pass with the final `MARGIN=16` + tightened layouts.
- **Confirmed real bug — no stale-while-revalidate. Fixed 2026-08-24, see "Completed — Widget Enhancements, Advisory Text & Fixes" below.** `WeatherWidget.loadWeather()` always attempted a fresh network fetch first and only fell back to `ForecastCache` if that fetch failed or returned null — unlike `WeatherViewModel`/`WeatherScreen`, which shows cached data immediately on cold start and keeps it visible during background refreshes. Even though a valid, recent forecast was sitting in `ForecastCache` the entire time (confirmed — the in-app screen was showing it), the widget showed nothing but a spinner for the full fetch duration (25–50s observed) on the very first `provideGlance()` call of a process. The cache-reuse fix above meant this only bit on the *first* call after a process start rather than on every single update, but it was still a real gap: a fresh process (device reboot, app update, low-memory kill) meant the widget showed nothing but a spinner for up to a minute despite good cached data being instantly available. The fix ultimately used `produceState` inside `provideContent` (not a second `provideContent` call as first sketched here) — see below for why and how it was verified.
- Two stale doc-comments found during the same read-through (harmless, not fixed): `WidgetRendering.kt`'s `renderGradientBitmap()` kdoc says the bitmap is applied "via `ImageProvider(bitmap)` with `ContentScale.Crop`", but the actual call site in `WeatherWidget.kt` uses `ContentScale.FillBounds`. And `WeatherWidget.kt`'s `HourlyStrip()` comment says callers slice hours to "5 for LARGE, 7 for XLARGE" — but `XLargeWidget` doesn't call `HourlyStrip` at all anymore (it renders `HourlyRow`s in a plain `Column`, taking 6 hours, not 7); the comment is left over from an earlier revision.
- The harness (`app/src/debug/java/com/example/weatherly/widget/WidgetQaActivity.kt`) is left in the repo in a reusable state — full six-breakpoint + three-oversized-host sweep, `ceil()`-based px conversion, 40s first-tier / 6s subsequent-tier delays (valid now that the cache-reuse fix makes repeat calls fast).

### Completed — Real-Device Widget Bugs + Manual Refresh (2026-08-13)

Found via actual on-device testing (Pixel 9 Pro, real Play Store install signed with the release key) after installing the versionCode 13 build with the fixes above — the kind of bug class that only shows up with real data and a real launcher, not synthetic QA harness data. All three fixed same-day.

- **Fixed — long location names hard-clipped.** Glance's `Text` composable has **no ellipsize/overflow control at all** (confirmed against the `androidx.glance:glance:1.1.1` library source: `maxLines` only calls `TextView.setMaxLines()`, never `setEllipsize()`), so a long `"City, State"` name (`WeatherRepository.reverseGeocode()`'s format) was cut off mid-character rather than truncated with "…". Fixed with `widgetLocationName()`, a small helper that shows only the city (`name.substringBefore(",")`) everywhere the widget displays location — the only reliable fix given Glance can't ellipsize, at the cost of losing the region for same-named cities in different states.
- **Fixed — widget mirrored the app's browsing selection instead of device location.** `WeatherWidget.loadWeather()` previously checked `PreferencesStore.getSelected()` first and only fell back to live GPS if nothing was selected — meaning if the user had ever searched a different city in-app, the widget silently kept showing *that* city instead of where the user actually was. A home-screen widget is a glance surface, not a navigation state, so this was a real, reported point of confusion. Fixed by deleting the `getSelected()` branch entirely — `loadWeather()` now always resolves via `LocationProvider(context).currentLatLon()`.
- **Added — manual refresh, plus a genuine Glance rendering bug found along the way.** The widget already had a 30-minute auto-refresh (`android:updatePeriodMillis`, the OS-enforced floor — can't be sped up from the manifest side), but no way to force an immediate update. Added `RefreshAction : ActionCallback` (forces a real fetch via `sharedRepository(context).getWeather(..., forceRefresh = true)`, then calls `WeatherWidget().update(context, glanceId)` so the result is visible immediately) and a small tappable refresh glyph, shared by MEDIUM/TALL/WIDE/LARGE/XLARGE (SMALL has no room to spare).
  - **First implementation (a custom-drawn bitmap via `Image`+`ImageProvider`, the same pattern every other icon in this widget already uses successfully) rendered as entirely invisible**, no matter where or how it was placed — confirmed via extensive isolation testing: the bitmap itself was proven correct (saved directly to a file and inspected, real non-transparent pixels present at the exact size/alpha/color used in the widget); a plain `Box` with a solid background rendered fine in the same position; even the already-proven `WidgetGlyph` composable (used successfully everywhere else in this file) failed to render when placed in this specific spot; removing `.clickable()`, removing a `defaultWeight()` sibling, reordering it before vs. after its sibling, and routing the bitmap through the same `CanvasDrawScope` wrapper `renderGlyphBitmap` uses (instead of plain `android.graphics.Canvas`) — none of it fixed it. **Root cause not fully identified** — a genuine Glance/RemoteViews `ImageView` measurement or rendering quirk, most likely specific to this Glance version (`1.1.1`) and this particular composition shape, still not pinned down precisely.
  - **Fixed by switching to a `Text`-based glyph ("↻") instead of a bitmap** — `Text` renders reliably everywhere in this exact same spot (the location text right next to it never had a problem), so this sidesteps the bug entirely rather than continuing to chase it. `renderRefreshIconBitmap()` (the abandoned bitmap approach) was removed from `WidgetRendering.kt` rather than left as unused dead code.
  - **Real regression caught and fixed during this same pass**: the first working version used generous padding (`vertical = 6.dp`) around the refresh glyph, which made the header row *taller* than before (Row height = max of its children) and silently reintroduced clipping on the H/L line below it in MEDIUM — the exact class of bug the whole MARGIN/layout-tightening pass above was fixing. Cut to horizontal-only padding once caught; re-verified all six tiers clean afterward.
  - Verified: `assembleDebug`/`lint`/the full unit test suite/a full signed `bundleRelease` all pass; QA harness re-run across all six tiers post-fix shows the refresh glyph present and no clipping anywhere. **Not yet verified**: that tapping the glyph on a real device actually triggers `RefreshAction` and updates the widget (visual presence and layout were confirmed via the harness; the actual tap→network→re-render path needs a real tap, which the harness can't simulate).

### Open — Next Version Candidates (2026-08-20)

Three items raised for the next release, documented here before any fix work starts so priority can be decided with the actual root-cause investigation in hand rather than from the raw reports alone. None of these have been touched in code yet.

**Vitals re-check — V2/V3/V5 still open, contradicting the versionCode 13 fix.** A fresh Play Console "Android vitals overview" screenshot, tagged **Release name: 13 (1.0.12)**, shows exactly 3 actions still recommended: "Edge-to-edge may not display for all users" (V2), "Your app uses deprecated APIs or parameters for edge-to-edge" (V3), and "Improve your app's memory and performance with R8 optimisation" (V5). V1 (`androidx.fragment` stale version) and V4 (bitmap downsampling) are no longer listed, so those two did clear. This is worth noting precisely because versionCode 13 already shipped a *direct*, non-hypothesized attempt at V5 (`optimization { enable = true }`, confirmed via `gradle help` per the versionCode 13 section above) and V2/V3 were separately investigated and concluded to be a platform/library-internal Android 15+ `IconCompat` finding not fixable from this app's side (same section) — so this screenshot is evidence that conclusion was likely right, not new information calling it into question. Two real possibilities, not yet distinguished: (a) Play Console's per-release vitals view is still showing findings scoped to whichever specific release triggered them and simply hasn't re-scanned/cleared V2/V3/V5 against 13 yet (same re-scan-lag pattern seen with the target-SDK warning after versionCode 11), or (b) V5's fix genuinely didn't take effect for some reason not yet identified. Needs a direct Play Console check (expand each finding, check the "Release name" tagging logic and whether it lists 13 as newly-affected or carried over) before concluding either way — not a code change yet.

**B25 — FIXED (2026-08-20) — Chat screen: keyboard opens with a large panning gap, hides prior messages until dismissed.** Reported via direct testing: user asked a walk/jog advice question in Chat, got an answer, then tapped the input field to ask a follow-up. The keyboard opening pushed the entire screen content up, leaving a large empty gap between the input field and the keyboard, and scrolled the previous chat history fully out of view — only visible again after closing the keyboard.

Root cause, confirmed (not just hypothesized) via a real side-by-side on-device repro: `AndroidManifest.xml`'s `<activity>` entry for `MainActivity` declared no `android:windowSoftInputMode` at all, so it fell back to the platform default (`adjustPan`) rather than `adjustResize`. `ChatScreen.kt`'s root `Column` already applies `Modifier.imePadding()` on top of that — under `adjustPan`, the *system* also pans the whole window when the keyboard opens, so `imePadding()`'s own bottom inset stacked on top of the OS-level pan instead of being the only mechanism moving content.

**Verification, not just a compile check.** Built two APKs from the identical codebase differing only in this one manifest line, installed each on a fresh Pixel 9 Pro emulator (API 36), and ran the exact repro (open Chat, ask "is it a good time to walk or jog right now", get a response, tap the input field again) on both:
- **Pre-fix (`git stash` of the manifest change, real repro captured):** tapping the field panned the whole screen so far that the just-sent message and the "Thinking…" bubble rendered partially *underneath the status bar*, with a large dead gap between the input row and the keyboard's top edge, and the entire chat history (including an earlier real answer) was scrolled fully out of view — only reappeared after pressing back to dismiss the keyboard. Screenshots confirm this exactly matches the reported symptom.
- **Post-fix (`android:windowSoftInputMode="adjustResize"` added to `MainActivity`'s manifest entry):** identical repro — header, weather-context strip, sent message, and "Thinking…" bubble all stayed fully visible above the keyboard with no dead gap and nothing hidden behind the status bar. Confirmed at both the empty-chat-state tap and the with-history tap.
- `adb logcat` showed zero crashes/exceptions across either build during the repro.

**Fix:** one line, `app/src/main/AndroidManifest.xml`'s `<activity>` entry for `MainActivity` — added `android:windowSoftInputMode="adjustResize"`.

**Full verification suite, all passing on the fix:** `assembleDebug`, `lint`, `test` (26/26 unit tests, 0 failures), `bundleRelease` all `BUILD SUCCESSFUL`; `jarsigner -verify` on the signed release AAB → `jar verified` (cert valid to 2053-11-16, same as every prior release). Not independently re-verified: Settings/Weather-screen keyboard flows (city search field) weren't separately repro'd against the old behavior, though `adjustResize` is strictly the standard-recommended mode and no regression was observed in the sanity pass through Weather → Chat during this testing.

**B26 — CLOSED, no change (2026-08-20) — accepted as by-design.** User confirmed comfortable keeping the chrono-dynamic MORNING/DAYTIME/NIGHT behavior as-is, on the condition it's not far off how other weather-app widgets behave — which it isn't; time-of-day-aware widget content (forecast-planning view in the morning, live conditions midday, next-day prep at night) is a common pattern in the category, not a SkySpeak-specific oddity. No code change. Original writeup kept below for the record.

**B26 (original writeup) — Widget: shows "High" temperature instead of current temperature at certain times, read as a bug.** Reported: home-screen widget "sometimes shows temperature, sometimes shows the high/low for the day" — currently observed showing "High 20°" when the user expected the live current temperature. Investigated against `WeatherWidget.kt`: this is very likely the widget's existing, documented chrono-dynamic behavior working exactly as designed, not a defect — `currentTimeOfDay()` (`WeatherWidget.kt`) reads the device's local `Calendar.HOUR_OF_DAY` and switches focus content on the MEDIUM/TALL/WIDE/LARGE/XLARGE breakpoints: **5–10 AM (MORNING)** renders `MorningFocus`, whose hero line is literally `"High ${data.highTodayC}°"` (`WeatherWidget.kt:502`) — today's forecast high, not the live current reading — plus a rain-chance line; **11 AM–5 PM (DAYTIME)** renders `DaytimeFocus`, whose hero is `"${data.currentTempC}°"` (live current temp); **6 PM–4 AM (NIGHT)** renders yet a third variant, tomorrow's H/L. Only the SMALL breakpoint (2×1 cell) is time-invariant and always shows current temp. So if the widget was checked during the device's local 5–10 AM window, "High 20°" is the intended MORNING-tier content, correctly labeled with the word "High" in the widget itself — not a mislabeled or wrong value. This is a real product-decision item regardless: either (a) confirm the observation happened inside the 5–10 AM window and the behavior is working as designed, in which case the open question is whether users actually want this trade (a fixed always-current-temp widget vs. the current forecast-planning MORNING view) — worth deciding rather than assuming, since this was designed but not user-tested before shipping in versionCode 13 — or (b) if the observation did *not* fall in that window, there's an actual bug in `currentTimeOfDay()`'s local-time handling to chase (e.g. a timezone/locale edge case) that hasn't been found by inspection alone. Needs the exact device local time at the moment of observation to tell which branch this is, then a real on-device check at multiple times of day before deciding a fix.

**Priority ordering:** B25 was picked first (a real, reproduced UX defect) and is now fixed and verified above. B26 is closed (see above). Vitals re-check remains open.

**B27 — FIXED (2026-08-20) — XLARGE widget: 3-day outlook added to fill empty space on large placements.** User feedback, separate from B26: the widget "had a lot of empty space, which makes it look incomplete." Root cause (confirmed by code inspection, matching the documented B24 history): `weather_widget_info.xml` sets no `android:maxResizeWidth`/`maxResizeHeight`, so a generous launcher lets the widget be resized well past its largest declared breakpoint (XLARGE, 300×250dp nominal). Past that point Glance's Responsive mode locks to XLARGE's fixed content (correct, by the earlier B24 fix), and every tier above SMALL (`MEDIUM`/`TALL`/`LARGE`/`XLARGE`) uses `fillMaxSize()` + `Spacer(defaultWeight())` around a fixed amount of content — so any extra real estate becomes blank gaps, not more content.

User chose "add richer content for large sizes" over capping the max resize size or scaling up existing elements. Scoped to **XLARGE only** — it's the tier with documented layout slack ("XLARGE had slack in its original design," per the MARGIN comment in `WeatherWidget.kt`); `MEDIUM`/`TALL`/`LARGE` are already tight-fit at their nominal declared size (per the two-round clipping fix in the versionCode 13 section above), so adding content there risks reintroducing that clipping bug. Not touched in this pass.

**Fix:** `WeatherWidget.kt` — added `DailyOutlookRow` (day label, day-variant glyph, low/high temp — mirrors the in-app `DailyCard`'s convention of always using the day glyph, since `DayEntry` has no `isDay` field) and wired `data.daily.drop(1).take(3)` (skip today, next 3 days) into `XLargeWidget` below the existing 6-row hourly list.

**Verification, via the existing debug-only `WidgetQaActivity` harness** (real `AppWidgetHost`, all 9 tiers including XLARGE at exact nominal size and an oversized real host frame — see the versionCode 13 QA section above for how this harness works):
- **True before/after, same real data.** Built pre-fix (`git stash` of the `WeatherWidget.kt` change) and post-fix APKs, installed each via `adb install -r` (update, not uninstall, so `ForecastCache` — real London data — carried over identically between runs), and ran the QA harness on both. At **XLARGE oversized real host (400×340dp, tier `7_xlarge_oversized_host`)**: pre-fix showed the hourly list ending at 10 PM with a large blank gap down to the "Updated 8m ago" footer; post-fix shows the identical hourly list followed immediately by a Fri/Sat/Sun outlook row (icon + low/high) filling that same space, footer pushed down accordingly. Screenshots sent to the user directly. (An earlier attempt at this same comparison used a fresh install with an empty `ForecastCache`, which showed only the "Open SkySpeak to set up" placeholder on both sides — an invalid comparison, corrected via this reinstall-not-wipe approach.)
- **Separate spot-check, live data with an active NWS alert (Hillsborough Township, NJ — Flood Watch), post-fix build only:** at **XLARGE exact nominal size (300×250dp, tier `6_xlarge`)**, the existing 6-hour list already fills the available height with zero slack when an alert banner is showing (pre-existing behavior, unrelated to this change) — the new outlook rows simply don't render in that tight case, a no-op rather than a regression; confirmed no character-level clipping was introduced (the 6th hourly row rendered in full). `MEDIUM`/`TALL`/`LARGE` screenshots re-checked with the same alert data and confirmed unaffected (unchanged code paths) — `TALL`'s own nominal-size blank space (a separate, un-fixed instance of the same underlying pattern) is visibly still present, noted here in case the user's actual widget turns out to be TALL-sized rather than XLARGE.
- Full verification suite, run after restoring the fix: `assembleDebug`, `lint`, `test` (26/26 passing), `bundleRelease` all `BUILD SUCCESSFUL`; `jarsigner -verify` → `jar verified`.

**Not yet known:** which breakpoint the user's actual home-screen widget placement resolves to — this fix targets XLARGE specifically since it's both the tier most likely to be resized generously and the one with layout headroom to enrich safely; if their widget is actually TALL/MEDIUM/LARGE-sized, the same technique would need its own (more careful, given the tighter margins) pass.

**Live-device follow-up (2026-08-20):** user placed the actual widget on a real emulator home screen (not the QA harness) and manually dragged it through a range of sizes, sharing 6 real screenshots while resizing. Confirmed the XLARGE fix above works live — one screenshot shows the 3-day outlook rendering correctly with real data (Franklin Park/Hillsborough Township, NJ, active Flood Watch) as the widget was resized larger. But two more screenshots surfaced something new:

### B28 — FIXED (2026-08-20) — LARGE widget clipped/blanked at certain real sizes between its floor and comfortable size

**Symptom:** during manual resize, one of the user's screenshots showed the hourly row's icons rendering but the temperature values directly underneath missing entirely (not just visually empty — genuinely absent). Investigating via the QA harness (three binary-search probe tiers between LARGE's confirmed-too-tight floor, 234×94dp — downgrades cleanly to SMALL — and its "known good" size, 250×110dp, tier 5 — probed at real hosts 240×98dp, 244×102dp, 248×106dp) reproduced something worse than the user's screenshot: **the entire widget rendered as a blank white rounded rectangle, no content at all**, at all three probe sizes.

**First hypothesis, investigated and ruled out:** `adb logcat` showed a real error alongside every widget update —
```
E GlanceAppWidget: Truncated Column container from 11 to 10 elements
E GlanceAppWidget: java.lang.IllegalArgumentException: Column container cannot have more than 10 elements
    at androidx.glance.appwidget.LayoutSelectionKt.insertContainerView-nVsUan0(LayoutSelection.kt:384)
```
— `androidx.glance.appwidget` 1.1.1 does enforce a real, hard 10-child cap on any single `Column`/`Row`/`Box` when translating to `RemoteViews` (confirmed by pulling the actual library sources — `glance-appwidget-1.1.1-sources.jar` — and reading `LayoutSelection.kt` directly rather than guessing from the stack trace alone). Initial theory: `SizeMode.Responsive`'s multi-breakpoint machinery (`SizeBox.kt`'s `ForEachSize`, which composes the widget once per declared breakpoint) builds one shared container holding all 6 size variants, overflowing the cap. **Read the actual translation code (`RemoteViewsTranslator.kt`'s `translateComposition`) to check this directly — it's wrong.** Each `EmittableSizeBox` is translated into its own **fully independent** `RemoteViews` object (fresh `TranslationContext`, `lastViewId` reset to 0) and combined via the native Android 12+ `RemoteViews(Map<SizeF, RemoteViews>)` OS constructor — real platform-level size-switching, not a Glance-authored shared Column. So the 10-child cap, while real, isn't caused by having 6 declared breakpoints, and — confirmed by testing in isolation with the user's other placed widgets removed from the home screen so logcat wasn't picking up their independent update cycles — **this same error fires on every ordinary widget update regardless of size**, including the "known good" 250×110dp tier that was rendering correctly. It's a genuine, separate, still-unlocated pre-existing bug (not pinned to a specific composable yet), but it is **not** what was causing the blank/clipped rendering — ruled out once it was confirmed present even when the visible output was fine.

**Actual root cause, confirmed by direct measurement:** `WidgetContent` gives `LargeWidget` `GlanceModifier.padding(8.dp)` on all sides. At a real host of 250×110dp (previously assumed "comfortable"), that leaves only 250-16=234 × 110-16=**94dp** of usable height — the exact same height as LARGE's declared post-MARGIN floor. There was never any real slack. `LargeWidget`'s content — `AlertIndicator` + `LargeHeader` + `HourlyStrip`, each entry of which stacked hour-label/icon/temp/precip as **3-4 separate lines** — didn't fit that 94dp budget once an active alert banner (the live NWS Flood Watch used throughout this testing) took its own line of height, so `HourlyStrip`'s temperature line silently clipped off the bottom. At the even-tighter probe sizes, the overflow was large enough that (for reasons not fully pinned down — possibly interacting with the still-open Column-cap bug above) the render produced nothing at all instead of a partial clip.

**Fix:** `HourlyStrip` in `WeatherWidget.kt` — combined each hour's icon and temperature onto one `Row` instead of two separate stacked lines, cutting the per-entry height need from ~3-4 text lines to ~2. No change to `LargeWidget`'s own structure or padding.

**Verification, via the QA harness, isolated from the user's other home-screen widgets** (uninstalled/reinstalled fresh so `adb logcat` cleanly attributes every event to this one test instance) **against the same live alert-carrying data throughout (Hillsborough Township, NJ — Flood Watch)**:
- **250×110dp ("known good"):** before the fix, temperatures were missing under each hour's icon (confirmed via screenshot, matching the user's original report exactly). After the fix, all five temperatures render correctly alongside their icons.
- **240×98dp, 244×102dp, 248×106dp, 234×94dp (all four previously-blank/broken probe sizes):** after the fix, all four now render a **clean downgrade to SMALL's icon+temp layout** — Responsive correctly recognizing there still isn't room for LARGE's content and falling back gracefully, rather than attempting a doomed LARGE render. This is the intended, safe behavior (same as the original pre-MARGIN-fix downgrade path), not a new problem.
- Confirmed via a proper before/after isolation (same method as B25/B27): reproduced the blank result on the **original, pre-fix `HourlyStrip`** at these same sizes before applying the fix, then reproduced the clean result after — ruling out coincidence.
- Full 17-tier regression sweep (all original tiers + the tight/oversized-host tiers from B27's investigation) re-run after the fix: XLARGE's daily outlook (B27) still renders correctly at its oversized-host tier, no other tier regressed.
- Full verification suite: `assembleDebug`, `lint`, `test` (26/26 passing), `bundleRelease` all `BUILD SUCCESSFUL`; `jarsigner -verify` → `jar verified`.

**QA harness updated permanently**: `WidgetQaActivity.kt` now includes 8 additional tiers (`10_medium_tight` through `17_large_probe_c`) probing the true post-MARGIN floor for every breakpoint plus this specific LARGE binary-search window, so this real-size gap in coverage doesn't silently reopen — the original tiers only ever tested generous or exact-nominal sizes, never this narrow real window where the bug actually lived. Per-tier wait times bumped slightly (`60000`/`8000` vs. the original `40000`/`6000`) after observing slower network conditions during this session.

### B29 — FIXED (2026-08-20) — `Column container cannot have more than 10 elements`, the error left open by B28

B28's writeup above flagged this error as real, firing on every widget update, but with its source composable unidentified and no confirmed visible impact — left open rather than guessed at. Investigated properly as its own fix.

**Root cause, found by hand-counting each composable's actual emitted children (not guessed):** `MorningFocus`/`DaytimeFocus`/`NightFocus` (the chrono-dynamic content shared by `MediumWidget` and `TallWidget`) each emit several `Text`/`Row`/`Spacer` elements directly with **no wrapping container of their own** — e.g. `DaytimeFocus` alone emits 5 elements (icon+temp `Row`, a `Spacer`, condition `Text`, another `Spacer`, H/L `Text`). `MediumWidget` and `TallWidget` both called these inline — `when (time) { DAYTIME -> DaytimeFocus(data, c) ... }` directly inside their own root `Column` — so every element `DaytimeFocus` emits becomes a **direct sibling** of that root Column's other children (header row, alert indicator, spacers, upcoming-hours block, staleness label) instead of counting as the one child a naive read of the call site suggests.

Hand-counting `TallWidget`'s root `Column` with DAYTIME + an active alert + upcoming hours present (i.e. the exact conditions used throughout this session's live testing) gives: header row (1) + alert spacer (1) + alert indicator (1) + spacer (1) + DaytimeFocus's 5 flattened elements (5) + spacer (1) + upcoming-hours column (1) + spacer (1) + staleness label (1) = **13** — exactly matching one of the two truncation counts logged together in every prior repro (`11` and `13`, or `11` and `12`, depending on which optional elements were active in a given run). `MediumWidget` under the same conditions comes to **11** — the other logged count. Both numbers are the *same* underlying bug hitting two different composables that both get composed on every single widget update (`SizeMode.Responsive`'s `ForEachSize` composes all six declared breakpoints every time, regardless of which one is actually visible — confirmed by reading the actual `androidx.glance.appwidget` 1.1.1 sources, `SizeBox.kt`, rather than assumed), which is why the error fired unconditionally rather than only at specific real sizes.

`LargeHeader` (used by `LargeWidget`/`XLargeWidget`) already avoided this — its own `when (time) { ... }` dispatch is wrapped in `Column(modifier = GlanceModifier.defaultWeight()) { ... }`, so its Focus composable's elements group into one child there. `MediumWidget` and `TallWidget` just hadn't followed that same pattern.

**Fix:** wrapped both call sites in their own `Column { when (time) { ... } }`, mirroring `LargeHeader`'s existing correct pattern exactly. No change to `MorningFocus`/`DaytimeFocus`/`NightFocus`/`LargeHeader` themselves.

**Verification:** re-ran the full 17-tier QA harness sweep (all original tiers plus B27/B28's tight/probe tiers) against the same live alert-carrying data (Hillsborough Township, NJ — now showing 2 simultaneous alerts, "Flood Watch +1") with a clean `adb logcat` capture across the whole run — **zero `Column container` errors**, down from firing on every prior run. Visually re-checked `TallWidget` and `MediumWidget` at their nominal sizes: all content (location, alert, hero temp/condition, H/L, upcoming hours) renders fully, nothing newly clipped or missing. `LargeWidget`'s B28 fix and `XLargeWidget`'s B27 fix both still render correctly, confirming no regression from touching the shared `MorningFocus`/`DaytimeFocus`/`NightFocus` call pattern. Full verification suite: `assembleDebug`, `lint`, `test` (26/26 passing), `bundleRelease` all `BUILD SUCCESSFUL`; `jarsigner -verify` → `jar verified`.

**Not fixed here, noted for the record:** `MediumWidget`'s header row shows a very minor (1-2px) top-edge clip on the location text at its exact nominal size — a separate, pre-existing, cosmetic issue unrelated to the element-count bug, spotted incidentally during this verification pass. Not chased further; flag if it turns out to matter in practice.

### B30 — FIXED (2026-08-21) — real-device feedback: remove daily outlook, 6 entries on LARGE, temperature colors, staleness-label clipping

First real-device round after B27–B29 shipped to the working tree — user tested the actual widget on their own Pixel 9 Pro (connected via `adb`, installed the signed release APK, not just the emulator) and reported four things:

1. **"The next 3 days is not required"** — B27's XLARGE daily outlook, removed. `DailyOutlookRow` and its call site deleted from `XLargeWidget`; the now-unused `DayEntry` import removed. This also incidentally fixes part of item 4 below, since the outlook was one of the things competing for XLARGE's limited real height.
2. **"The horizontal widget can show 6 entries"** — `LargeWidget`'s `HourlyStrip` call bumped from `data.hourly.take(5)` to `take(6)`; already used `defaultWeight()` per column so 6 entries divide the row evenly with no code changes needed beyond the count.
3. **"Add colors wherever possible... attractive to put on the home screen"** — added `widgetTempColor(tempC, metric, isDark)`, a new theme-aware 6-bucket cool-to-warm gradient (same concept as the in-app `DailyCard`'s `tempColor()`, but with its own light/dark color pairs per bucket rather than reusing that function's values directly — `tempColor()` fills a Canvas bar, where any lightness reads fine; here the same hues sit as *text* directly on the widget's own background, so each bucket needs its own contrast-safe light-mode and dark-mode variant, mirroring the pattern `widgetAlertColor()` already used). Applied to every hero and list temperature across all six tiers: `SmallWidget`, `MorningFocus`/`DaytimeFocus`/`NightFocus` (shared by `MediumWidget`/`TallWidget`/`LargeHeader`), `HourlyStrip`, `HourlyRow`, and `WideWidget`'s upcoming-hours row (its single-line hero text combines temp and location in one string — left uncolored rather than awkwardly tinting the location name too).
4. **"The last updated text... looks like you removed it"** — this turned out to be a real, reproduced clipping bug, not a coincidence of the outlook removal. Investigated using the QA harness: at `TallWidget`'s own *exact nominal* size (110×220dp, not even a tight/probe size), the 4th upcoming-hour row was cut off and the staleness label was entirely absent, one line of `MorningFocus`'s rain-chance text ("💧 X% chance of rain") was wrapping to 2 lines on the narrow real width, eating a full extra line of height it didn't need to. Fixed in three steps, each verified via the QA harness before moving to the next: (a) shortened the rain text to "💧 X% rain", matching the wording `LargeHeader`'s own separate copy of this line already used — a real pre-existing inconsistency; (b) reduced `TallWidget`'s upcoming-hours list from 4 to 3 entries; (c) `MediumWidget` had its own smaller-scale version of the same problem (location text clipped at the top, hero temp clipped at the bottom, even with no upcoming-hours block to trim) — fixed by shaving a few dp of spacing and stepping `MorningFocus`'s hero font down from 22sp to 20sp.

**Verification note on the staleness label specifically:** `stalenessLabel()` returns `null` whenever `cachedAt` is null, which is *every* successful live fetch (`WeatherWidget.loadWeather()` only sets a non-null `cachedAt` when falling back to `ForecastCache`) — so the QA harness, which always completes a fresh live fetch within its wait window, can never render the label under normal conditions, making the layout fix impossible to visually confirm through the harness alone. Verified anyway by temporarily forcing `stalenessLabel()` to return a placeholder string regardless of `cachedAt` (a debug-only one-line change), re-running the harness to confirm the label now renders in full at both `TallWidget`'s and `MediumWidget`'s nominal sizes with visible margin to spare, then reverting the temporary change before finalizing — the real `if (cachedAt == null) return null` logic is unchanged.

**Full verification, this round:** full 17-tier QA harness sweep re-run after each incremental change (rain-text fix, then 3-hour reduction, then MEDIUM spacing) — zero `Column container` errors throughout (B29 holding), no regression to B27 (outlook correctly absent) or B28 (LARGE's hourly temps still fully visible, now 6 of them). `assembleDebug`, `lint`, `test` (26/26 passing), `bundleRelease`, `assembleRelease` all `BUILD SUCCESSFUL`; `jarsigner -verify` on the AAB → `jar verified`; `apksigner verify` on the APK → verifies (exit 0). Installed the actual signed release APK directly on the user's real Pixel 9 Pro via `adb` (not just the emulator) — launched cleanly, zero crashes in logcat.

### B31 — FIXED (2026-08-21) — consistent large hourly text size across all tiers; color-consistency confirmed already correct

Second round of real-device feedback, same session as B30.

1. **"Keep the text sizing of time and temperature consistent across all widget sizes... the size that can be seen when the widget is max size"** — before this, each tier's hourly list (`HourlyStrip` on LARGE, `HourlyRow` on XLARGE, the upcoming-hours rows on WIDE and TALL) used its own ad hoc font size (9sp/10sp/11sp/13sp depending on which tier happened to render it, sized down individually to fit each tier's own cramped real estate). Unified all of them to XLARGE's values — the roomiest tier, so the only one that was never fighting for space — via two new shared constants, `HOURLY_TIME_SP = 11.sp` and `HOURLY_TEMP_SP = 13.sp`, applied at every call site instead of inlined per-composable sizes.

   This directly reopened space pressure in the smaller tiers, exactly the class of bug B28/B30 already fixed once — bigger text needs more room per entry. Re-verified via the QA harness against the same live data and adjusted entry counts and hero sizes (not the hourly text, which was the explicit ask) where needed rather than shrinking the unified size back down:
   - `WideWidget`'s upcoming-hours row: reduced from 4 to 3 entries (WIDE's 250dp row didn't have width for 4 columns at the larger font).
   - `LargeWidget`, the hardest case: reproduced a real overflow under MORNING focus + an active alert + the new larger 6-entry `HourlyStrip` (temperatures clipped off the bottom, matching B28's original symptom exactly) at LARGE's own *exact nominal* size. Fixed by stepping `LargeHeader`'s hero font sizes down (MORNING 17sp→15sp, DAYTIME 20sp→18sp — hero temps, not part of the "keep hourly text large" request, so these were the right thing to shrink instead) and `AlertIndicator`'s label font down a point (10sp→9sp, shared across every tier that shows both an alert and hourly content). The specific live NWS alert that reproduced the overflow had cleared by the time the `AlertIndicator` trim was ready to re-test against it directly (alerts are real/live, not something that can be forced in the harness) — kept as a deliberate safety margin given the one case that broke wasn't independently re-confirmed fixed, rather than assuming the LargeHeader change alone was enough.
   - `TallWidget`'s upcoming-hours row (already at 3 entries from B30) and `HourlyRow` (XLARGE, already at the target size) needed no further changes — re-verified clean at the larger unified size regardless.

2. **"Color of widget should be consistent for celsius and fahrenheit based on the temperature ranges defined"** — audited every one of `widgetTempColor()`'s 12 call sites; all correctly derive `metric` from the same `data.windUnit == "km/h"` check already established elsewhere in this codebase, and the function itself already converts to true Celsius (`(tempC - 32) * 5.0 / 9.0`) before bucketing when not metric — so the same real-world temperature already gets the same color regardless of which unit system is displayed. No code change was needed here; confirmed correct by inspection rather than assumed.

**Verification:** full 17-tier QA harness sweep after the final round of changes — zero `Column container` errors, all tiers visually re-checked clean (LARGE's 6 entries with an active alert scenario specifically re-verified after the hero/alert font trims). `assembleDebug`, `lint`, `test` (26/26 passing), `bundleRelease`, `assembleRelease` all `BUILD SUCCESSFUL`; `jarsigner -verify` → `jar verified`; `apksigner verify` → verifies (exit 0). Installed the signed release APK on the user's real Pixel 9 Pro — launched cleanly, no crashes (one benign `WM-WorkerWrapper` task-cancellation log line from a stale widget update job restarting, not an error).

### Completed — Widget Stale-While-Revalidate, D7/D8, and B32 (2026-08-24)

Four independent changes verified in one session, on an emulator (Pixel 9 Pro AVD) rather than the usual real device (no physical device available this session) — live Open-Meteo data throughout, cross-checked against a direct `curl` of the same API for the new fields, plus a real-device-style cold-process test using `am force-stop` + the `WidgetQaActivity` harness.

**1. Widget stale-while-revalidate — fixed, closing the gap flagged in "Widget Visual QA, versionCode 13" above.** `WeatherWidget.loadWeather()` was replaced: `provideGlance()` now reads `ForecastCache` synchronously up front, then uses `produceState(initialValue = LoadedWeather(cached...))` *inside* `provideContent { }` — the cached forecast renders on the very first composition, and a background fetch (`fetchFreshWeather()`, the renamed fetch-only half of the old function) updates `value` on success, which recomposes with fresh data and pushes a second RemoteViews update. Chose `produceState` over the originally-sketched "call `provideContent` twice" approach — safer, since it relies on ordinary Compose state/recomposition (which Glance's whole composition model already depends on) rather than an unverified assumption about calling `provideContent` more than once per `provideGlance`.
- **Verified via a true cold-process repro:** `adb shell am force-stop` (kills the process, resetting `sharedRepository()`'s in-memory cache to null — the exact condition this bug needed) → `am start` the QA harness → screenshotted at ~0.3s intervals. Cached data ("76°") was visible within ~1.5s, versus the 25–50s a real fetch takes — confirms the cached render isn't waiting on the network at all. Zero crashes/exceptions in logcat across the whole test.

**2. D8 (top two items) — wind gust forecast + dew point, implemented.** `wind_gusts_10m` (hourly) + `wind_gusts_10m_max` (daily) + `dew_point_2m` (current/hourly) added to `OpenMeteoApi.kt`'s requests; threaded through `OpenMeteoModels.kt` → `WeatherRepository.kt` → new `WeatherData.hourlyWindGust`/`dewPointC` and `DayEntry.windGustMaxKmh` fields (all defaulted for `ForecastCache` backward-compat, same pattern as `alerts`). Wind detail sheet (`WindDetailContent`) gained a third **"PEAK TODAY"** column next to SPEED/GUSTS. Humidity's detail description gained a dew-point sentence. Chat brief (`ChatRepository.weatherBrief()`) gained a dew-point line.
- **Verified against the live API directly:** `curl`'d the same Open-Meteo forecast endpoint for the test coordinates and confirmed `wind_gusts_10m_max: 24.2` (mph) and `dew_point_2m: 53.2` (°F) were really being returned — then confirmed the app's Wind sheet showed "PEAK TODAY: 24 mph" and the Humidity sheet showed "Dew point is 54°" (rounding difference from a few minutes' gap between the two live fetches, not a bug), so the whole pipeline (API → model → repository → UI) is confirmed correct end to end, not just compiling.

**3. D7 — live advisory text on tiles, implemented and extended beyond the original UV/AQI-only scope to Wind and Humidity too (user's call, since the new gust-forecast and dew-point data made natural advisories possible there as well).** `MetricTileData` gained an `advisory: String?` field. UV → "Low risk"/"Wear SPF"/etc. (short form of the existing `uvAdvice` tiers). Air Quality → "Great for outdoors"/"OK for most people"/etc. (short form of `aqiAdvice`). Wind → "Calm all day"/"Breezy"/"Windy"/"Strong gusts", from today's forecast peak gust (new in D8). Humidity → "Dry air"/"Comfortable"/"Muggy"/"Oppressive", from dew point (new in D8) converted to true Celsius via the existing `toCelsius()` helper before bucketing (same unit-ambiguity pattern as `tempColor()`). `PrimaryStatCell` renders it as an optional 4th line (UV/Humidity/Wind); `ArcGaugeTile` renders it below the arc, not inside it (AQI).
- **Verified on-device — the "uneven card height" risk flagged when this was first logged didn't materialize:** all three `PrimaryStatCell` cells (UV/Humidity/Wind) had real advisory text simultaneously in testing, so all three filled the same 4 lines and stayed visually even. AQI's advisory rendered cleanly below its arc with no overflow.

**4. B32 — real bug found during this session's own testing, not caused by the above three changes; fixed same session.** Using the `WidgetQaActivity` harness on a real evening (genuine NIGHT chrono state, 6 PM–4 AM) surfaced the exact gap `IMPROVEMENTS.md` had flagged as unverified back in B31 ("only DAYTIME was checked — no root access on this AVD to change the system clock"): `NightFocus`'s un-constrained `"H:${high}°  L:${low}°"` `Text` word-wrapped onto two lines at MEDIUM's narrow declared width, and the composable's layout wasn't budgeting height for that second line — so it got silently clipped at the widget's bottom edge, reproduced twice on two separate fresh QA-harness runs at MEDIUM's real target size (110×110dp). Fixed by merging the standalone "Tomorrow" line into the icon+condition row (freeing ~17dp) and splitting the H/L string into two explicit `maxLines = 1` `Text`s instead of relying on wrapping to land safely — each half now also picks up its own true `widgetTempColor` rather than the high's color being applied to the low too.
- **Verified:** re-ran the QA harness after the fix — `2_medium` (the exact size that clipped) now shows both H and L fully; `9_medium_oversized_host` and `3_tall` (unaffected before, still fine after) re-confirmed clean; `5_large` (uses a separate, untouched `LargeHeader` code path) unchanged. Zero crashes/exceptions in logcat. **Not fixed, flagged only:** `LargeHeader`'s own NIGHT branch (LARGE/XLARGE) has the identical un-constrained-wrap pattern — not clipping today only because LARGE/XLARGE have more vertical slack to absorb an extra wrapped line, same latent fragility, left alone since it wasn't asked for and isn't actually broken.

**Overall verification, all four:** `assembleDebug`, `lint`, `test` (26/26 passing) all `BUILD SUCCESSFUL` after each change. No `bundleRelease`/signed-APK/real-device pass this session (emulator-only, per the tools available) — worth a real-device sanity pass before this ships in a release build, consistent with every prior widget release's own verification bar.

### Completed — Real-Device Feedback Fixes, Daily Forecast Tips, and Tides (2026-08-25)

Two bug fixes from real-device feedback on the previous round, plus two new features (daily-forecast tips and a coastal tide-predictions integration), all verified this session on an emulator (mocked GPS/city search — no physical device available mid-session; see the verification note at the end).

**1. Wind detail sheet crowding — fixed.** User-reported on a real device with a larger system Display size setting: SPEED/GUSTS/PEAK TODAY (the three-column row added for D8 last round) crowded and competed for space once Android's font-scale multiplier applied. Root cause: three Bold values in one `Arrangement.SpaceEvenly` `Row` had no slack to absorb the scale-up the way the original two-column SPEED/GUSTS row did. Fixed by pulling PEAK TODAY out of the row entirely into its own single-line caption ("Peak gust today: X") below it — a lone line has no sibling to compete with, so it scales safely regardless of system text size. SPEED/GUSTS returned to their original two-column layout, unchanged from before D8.

**2. Dew point explanation — fixed.** User-reported: the dew-point sentence added to the Humidity detail sheet last round ("Dew point is X°, which is what actually determines how muggy the air feels") gave a number with no sense of whether it was good or bad — "a normal person may not know what dew point means and whether it affects [things] if it is low or high." Fixed by naming the comfort band next to the number (reusing `humidityShortAdvisory`, the same value already computed for the tile's `advisory` line, so the two can never disagree) and adding a plain-language explanation of what dew point actually measures and which direction is worse. New text: *"Dew point is 54° (Comfortable) — a more reliable measure of how muggy the air actually feels than humidity alone. Dew point is the temperature air would need to cool to for dew to form: the higher it is, the more moisture is in the air and the stickier it feels, regardless of the actual temperature; the lower it is, the drier and more comfortable it feels."*

**3. Daily forecast tips — new feature.** User request: make the 7-day forecast more actionable — "plan your trip with umbrella/raincoat if staying outdoors," heat-safety advice ("stay indoors, stay hydrated") for hot days — shown per day, not just for today. Implemented as `DayEntry.tips: List<WeatherTip>`, computed by a new `buildDayOutlookTips()` in `WeatherRepository` for every entry in the 7-day list. Deliberately **not** a shared function with the existing `buildTips()` (the hero `TipBanner` generator) despite overlapping threshold logic (hot/cold/windy/rain/snow) — `buildTips()`'s wording is hardcoded "today"-relative for its own night-rollover-aware use case, and reusing it verbatim for an arbitrary future day (e.g. next Wednesday, tapped from the 7-day list) would read as wrong ("Rain likely today" on a day that isn't today). Also adds a second, more severe heat tier (`veryHot`, ≥100°F/38°C, roughly NWS Excessive-Heat-Warning range) beyond `buildTips()`'s single "hot" threshold — user specifically wanted ordinary warm weather ("carry water") distinguished from genuine heat-safety territory ("stay indoors during peak hours ... check on vulnerable neighbors"). Rendered via the existing `TipBanner` composable (reused, not a new visual treatment) in `DetailSheet.Day`, right after the hero H/L row and before the plain `DetailRow`s — conclusion first, numbers after.

**4. Tides — new feature, real US NOAA data, coastal-gated.** User request: real tide predictions, but "only activate if the user is in or looking for weather in [a] coastal area."
- **Data source:** NOAA CO-OPS (`api.tidesandcurrents.noaa.gov`) — free, public domain, no key, the same "US-government API" precedent NWS alerts already established. Verified live via direct `curl` before writing any app code (confirmed real predictions for Atlantic City, NJ: `wind_gusts_10m_max`-style station data returning actual high/low times and heights).
- **Coastal gate — the real finding of this feature.** Initial design used a loose 40km "nearest station" radius. Testing that against this app's own usual test locations found a real false positive: Franklin Park, NJ (inland, this app's own go-to test point) resolved to a station only 12.4km away ("New Brunswick" — on a tidal river, not the coast). Investigating further found the problem is fundamentally not threshold-tunable: NOAA's tide network follows tidal *rivers* far inland, and a station 3.6km from Trenton, NJ (the state capital, ~50 miles from the ocean, but the Delaware is tidal that far up) is *closer* than a genuinely coastal town like Ocean City, NJ measures to its own nearest station (4.8km) — no distance threshold can exclude Trenton without also excluding real coastal towns. Landed on **10km**, chosen empirically to correctly exclude this app's known false positives (Franklin Park 12.4km, Hillsborough Township 17.7km) while keeping every genuinely coastal town checked (all under 5km). Deep-tidal-river state capitals remain a known, unsolved edge case — properly fixing that would need real coastline geometry, not just station proximity, which isn't in the bundled data. Documented in full in `TideStations.nearest()`'s own doc comment and in `CLAUDE.md`.
- **Bundled asset, not a runtime fetch.** NOAA's full station list is ~1.9MB; trimmed to just `id`/`name`/`lat`/`lng` (~283KB) and bundled as `assets/tide_stations.json` (~3500 US stations) — avoids any network call just to check "is this coastal," matches the app's offline-first ethos, loaded once and cached in memory.
- **Wired end-to-end:** new `TideApi`/`TideModels.kt`/`TideStations.kt`, a sixth `NetworkModule` Retrofit client, a parallel `async` fetch in `WeatherRepository.getWeather()` (same `runCatching { }.getOrNull()` defensive pattern as NWS alerts — a lookup miss or fetch failure never fails the overall weather fetch), a new conditional `TideTile`/`TideDetailContent` (only exists when `WeatherData.tides != null`, same "absent, not empty" pattern as the alert banner), and a `UnitSystem.tideApiUnit`/`tideHeightLabel` pair for feet-vs-meters.
- **Bonus fix, same theme:** the Moon Phase detail sheet's phase-cycle description already mentioned "moderate tidal ranges" at quarter moons (neap tides) but never mentioned that new/full moons bring the *strongest* tides (spring tides) — added, closing the exact gap the user's original question about moon-phase/tide linkage raised (their own guess was waxing/waning gibbous; the actual tide-relevant phases are new/full and first/last-quarter).
- **Verified end-to-end on-device (emulator, mocked GPS to Atlantic City, NJ):** Tides tile showed "0.9 ft, Low tide at 12:23 AM"; detail sheet listed all four of the day's events (Low 12:23 AM 0.9ft, High 6:16 AM 3.5ft, Low 12:07 PM 0.9ft, High 6:34 PM 4.7ft) — matching the live `curl` output from the same station exactly (0.859→0.9, 3.508→3.5, 0.857→0.9, 4.676→4.7, rounding only). Coastal-*exclusion* side (Franklin Park/Hillsborough/Princeton all correctly returning no station within 10km) verified offline in Python against the actual bundled asset and the exact haversine formula used in `TideStations.kt`, rather than fighting emulator GPS mocking a second time for the negative case.
- **ProGuard/R8:** no new rule needed — the existing `-keep class com.example.weatherly.data.model.** { *; }` wildcard already covers the new `TideModels.kt` classes; confirmed by a full `assembleRelease` pass.

**Verification note, this whole round:** `assembleDebug`/`lint`/`test` (26/26) and a full `assembleRelease` (R8 + resource shrinking + signing) all pass. On-device testing was emulator-only — GPS mocking was unusually slow to settle this session (Play Services took several minutes to honor `adb emu geo fix` on a fresh boot; a `pm clear` mid-session cost real time re-discovering this), and the in-app city-search sheet's tap targets turned out to be far from where they visually appeared to be in screenshots (confirmed via `uiautomator dump`'s real bounds, not a code bug — just a lesson for next time: get real bounds before tapping blind). No physical-device pass yet; the signed release APK is built and ready, pending the device reconnecting.

### Completed — Design Upgrades (2026-06-30)

| # | Title | Impact |
|---|---|---|
| D1 | Time-of-day hero gradient tinting | High |
| D2 | Hourly strip edge fade (scroll affordance) | Medium |
| D3 | Sparkline "Now" dot — slow pulse animation | Low–Medium |
| D4 | Chat empty state with example prompts + hasKey note | High (AI positioning) |
| D5 | Daily forecast temperature range bar | High — was already implemented |
| D6 | Radar timestamp badge — GlassCard styling | Low |

### Completed — Launch Prep & Fixes (2026-07-01)

| # | Title |
|---|---|
| L1 | `applicationId` changed off `com.example.*` for Play Store eligibility (`io.github.smenon2710.skyspeak`); Kotlin namespace/package intentionally left unchanged |
| L2 | Privacy policy written and hosted via GitHub Pages (`docs/privacy.html`) |
| L3 | Monetization decided: donation model — in-app "Support the developer" link added to `AttributionFooter`, keeps the app within Open-Meteo's non-commercial free tier |
| L4 | Consolidated three overlapping Play Store launch docs into one `PLAYSTORE_LAUNCH.md` |
| B1 | Fix: `WeatherScreen`'s permission-launcher callback was calling a cold `load()` on every screen re-composition (cold start, and every return from Chat/Radar), flashing visible content back to a full loading spinner before the refetch completed |
| L5 | Release keystore generated and wired into `app/build.gradle.kts` signingConfigs (`STORE_PASSWORD`/`KEY_PASSWORD` from gitignored `local.properties`) |
| B2 | Fix: `bundleRelease` failed with "Unresolved reference 'logging'" — the `if (BuildConfig.DEBUG)` guard around `HttpLoggingInterceptor` in `NetworkModule` doesn't stop the *import* from being compiled, and `logging-interceptor` is a debug-only dependency. Fixed with a `src/debug`/`src/release` source-set split (`addDebugLogging()` extension in `DebugLogging.kt`) |
| L6 | Release build verified end-to-end on-device (installed via `adb -t` due to an unrelated Android Studio baseline-profile deploy bug) — loads, renders, and the donation link works in the actual signed release build |
| L7 | Fixed Data Safety table inconsistency: location sharing with Open-Meteo was previously marked "No", contradicting `docs/privacy.html` |
| L8 | Drafted Play Console content: detailed Data Safety form answers, app title/short/full description (character counts verified) — see `PLAYSTORE_LAUNCH.md` |
| B3 | Fix: `RadarScreen`'s header/back button was completely invisible (drawn over by the native `MapView`) in every release build, though still tappable underneath — a real dead-end-screen bug, not just a screenshot issue. Root cause: `MapView`'s own drawing bled past its Compose-measured bounds (confirmed via `uiautomator dump` — the view's layout bounds were correct, only its painted content overflowed). Fixed with `Modifier.clipToBounds()` on the map's `Box`. Also removed a redundant manual `layoutParams` assignment in the `AndroidView` factory (a known Compose interop anti-pattern) that turned out not to be the actual cause |
| L9 | Captured Play Store screenshots (Weather, Chat, Radar) from a release build running on an emulator |

### Completed — Internal Testing Fixes (2026-07-02)

| # | Title |
|---|---|
| B4 | Fix: `RadarScreen` playback controls (play/pause button, scrubber, timestamp badge) silently failed to render whenever the RainViewer frames fetch failed — found by an internal tester whose map tiles loaded fine but no controls ever appeared. First pass added a `retryTrigger` state re-keying the fetch `LaunchedEffect` plus a "Couldn't load radar / Retry" state in the map `Box`, since the fetch's `catch (_: Exception) { }` gave no visible signal of failure. Retest showed the fetch failing consistently for every tester, pointing at the release build itself rather than network flakiness — **actual root cause**: `RainViewerResponse`/`RadarFrames`/`RadarFrame` are `@JsonClass` Moshi models defined locally in `RadarScreen.kt` (`com.example.weatherly.ui` package), outside `data.model.**`, the only package `proguard-rules.pro` had a keep rule for. R8 (`isMinifyEnabled = true` in release) stripped them, breaking Moshi's reflective `KotlinJsonAdapterFactory` adapter at runtime in every release build — this was very likely the true cause of the original "play button not visible" report too, not just this retest. Fixed with a package-agnostic `-keep @com.squareup.moshi.JsonClass class * { *; }` rule so no Moshi model anywhere in the codebase can silently break this way again. The retry UI from the first pass stays as a legitimate defensive fallback for genuine network failures |

### Completed — Play Console Technical Quality Fixes (2026-07-13)

| # | Title |
|---|---|
| B5 | Fix: Play Console flagged "deprecated APIs or parameters for edge-to-edge" against release 5 (1.0.4). Root cause: `android:windowSoftInputMode="adjustResize"` on `MainActivity` in `AndroidManifest.xml`, left over from before `enableEdgeToEdge()` was adopted. On API 35, edge-to-edge apps are expected to handle the IME via `WindowInsets` directly — `ChatScreen.kt` already did this correctly via `.imePadding()` — so the manifest attribute was both redundant and the actual deprecated parameter being flagged. Fixed by removing the attribute entirely; no other screen has a text input, so nothing else depended on it. Also bumped `androidx.glance:glance-appwidget` 1.1.0 → 1.1.1 in `app/build.gradle.kts`, since 1.1.0 transitively pulled in `glance-appwidget-proto`/`glance-appwidget-external-protobuf` versions affected by CVE-2024-7254 (the "critical note" Play Console surfaced under Technical quality) — 1.1.1 is the patched release. Also added `ndk { debugSymbolLevel = "FULL" }` to the release build type so future signed AABs automatically bundle native debug symbols, resolving a separate (non-blocking) Play Console notice about missing symbol files for crash/ANR analysis. `versionCode`/`versionName` bumped 5/1.0.4 → 6/1.0.5 to ship these fixes as a new release to the existing `skyspeak-testers` closed-testing track (does not reset the 14-day tester clock). |
| B6 | Fix: uneven row spacing in the 7-day forecast list, found via direct visual review (2026-07-13). Root cause: in `DailyCard` (`WeatherComponents.kt`), each day's icon column is a plain `Column` (no fixed height) containing the `WeatherGlyph` plus, on precipitation/fog days, an extra `"$it%"` text below it. Since `Row` height is driven by its tallest child, rows with the extra percentage text render taller than rows without one, even though every row shares the same `padding(vertical = 8.dp)` — breaking the list's vertical rhythm. Fixed by giving the icon column a fixed `height(40.dp)`, so every row is the same height regardless of whether the percentage text renders. |

### Deferred

| # | Title | Note |
|---|---|---|
| — | Field naming cleanup (`currentTempC` → `currentTemp` etc.) | Rename across ~15 files; safe but tedious |
| — | `WeatherAdvisor` additional intents | Cycling, gardening, outdoor events |

---

## Tier 1 — Drop-in fixes ✅ All implemented

### 1. ✅ Clear stale search results when the location sheet closes

**Problem**  
`viewModel.clearSearch()` was never called when the bottom sheet was dismissed, so old city-search results reappeared the next time the user opened the sheet.

**File:** `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

**Implemented change:**
```kotlin
ModalBottomSheet(
    onDismissRequest = {
        showLocations = false
        viewModel.clearSearch()   // ← added
    },
    containerColor = MaterialTheme.colorScheme.surface
) { ... }
```

---

### 2. ✅ Cap chat history sent to OpenRouter

**Problem**  
`ChatRepository.ask()` sent the entire conversation history on every request, risking silent token-limit failures on long sessions.

**File:** `app/src/main/java/com/example/weatherly/data/repository/ChatRepository.kt`

**Implemented change:**
```kotlin
// Cap context sent to the API to avoid token-limit errors on long sessions.
history.filterNot { it.isError }.takeLast(10).forEach { ... }
```

The full message list still displays in the UI — only the API payload is capped.

---

### 3. ✅ Wire the on-device OpenRouter key into `ChatViewModel`

**Problem**  
`PreferencesStore` had `getOpenRouterKey(buildDefault)` implemented but `ChatViewModel` read only from `BuildConfig`, ignoring on-device key storage entirely.

**File:** `app/src/main/java/com/example/weatherly/ui/ChatViewModel.kt`

**Implemented change:**
```kotlin
private val prefs = PreferencesStore(app)
// get() properties ensure the live value is read on every call, not snapshotted at init.
private val apiKey: String get() = prefs.getOpenRouterKey(BuildConfig.OPENROUTER_API_KEY)
private val model:  String get() = prefs.getOpenRouterModel(BuildConfig.OPENROUTER_MODEL)
```

`BuildConfig` values remain the fallback when no on-device key has been set. To expose key editing in the chat UI, call `prefs.setOpenRouterKey(key)` from a future settings screen.

---

### 4. ✅ Fix the deprecated `Geocoder.getFromLocation()` call

**Problem**  
The synchronous `Geocoder.getFromLocation()` overload is deprecated on API 33+. The `@Suppress("DEPRECATION")` annotation hid the warning without fixing it.

**File:** `app/src/main/java/com/example/weatherly/data/repository/WeatherRepository.kt`

**Implemented change:** `reverseGeocode` is now `suspend` and branches on SDK version. The API 33+ path uses `suspendCoroutine` with a full `GeocodeListener` object (both `onGeocode` and `onError` callbacks) to guarantee the coroutine always resumes:

```kotlin
private suspend fun reverseGeocode(lat: Double, lon: Double): String {
    return try {
        if (!Geocoder.isPresent()) return "Current location"
        val geocoder = Geocoder(context, Locale.getDefault())
        val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCoroutine { cont ->
                geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(results: List<android.location.Address>) {
                        cont.resume(results.firstOrNull())
                    }
                    override fun onError(errorMessage: String?) { cont.resume(null) }
                })
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
        }
        address ?: return "Current location"
        listOfNotNull(address.locality ?: address.subAdminArea, address.adminArea)
            .distinct().joinToString(", ").ifBlank { "Current location" }
    } catch (e: Exception) { "Current location" }
}
```

---

### 5. ✅ Move the auto-refresh timer into `WeatherViewModel`

**Problem**  
The 30-minute auto-refresh lived in a `LaunchedEffect(Unit)` inside `WeatherScreen`. It was cancelled every time the user navigated to the chat screen and reset to 30 minutes on return.

**Files:**  
- `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt` — timer removed  
- `app/src/main/java/com/example/weatherly/ui/WeatherViewModel.kt` — timer added to `init`

**Implemented change — removed from `WeatherScreen`:**
```kotlin
// Deleted entirely:
LaunchedEffect(Unit) {
    while (true) {
        delay(30 * 60 * 1000L)
        if (state is WeatherUiState.Success) viewModel.load(forceRefresh = true, background = true)
    }
}
```

**Added to `WeatherViewModel.init`:**
```kotlin
init {
    viewModelScope.launch {
        while (true) {
            delay(30 * 60 * 1000L)
            if (_state.value is WeatherUiState.Success) load(forceRefresh = true, background = true)
        }
    }
}
```

The timer now survives screen transitions because `viewModelScope` is tied to the ViewModel lifecycle, not the composable.

---

## Tier 2 — Medium effort ✅ All implemented

### 6. ✅ Dark theme

**Problem**  
The app used a single hardcoded light colour scheme. System dark-mode was ignored.

**Files changed:**
- `app/src/main/java/com/example/weatherly/ui/theme/Theme.kt`
- `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt`
- `app/src/main/java/com/example/weatherly/ui/ChatScreen.kt`
- `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

**`Theme.kt`** — added `DarkColors` and wired `isSystemInDarkTheme()`:
```kotlin
private val DarkColors = darkColorScheme(
    primary          = Color(0xFF7FA3C2),
    onPrimary        = Color(0xFF0F1923),
    background       = Color(0xFF0F1923),   // deep navy
    surface          = Color(0xFF1A2530),   // card surfaces
    onBackground     = Color(0xFFE0E6ED),   // primary text
    onSurface        = Color(0xFFE0E6ED),
    onSurfaceVariant = Color(0xFF8A9BAD)    // secondary text
)

@Composable
fun WeatherlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
```

**`WeatherComponents.kt`** — colour constants converted to `@Composable` getters:
```kotlin
val AppBackground: Color @Composable get() = MaterialTheme.colorScheme.background
val TextPrimary:   Color @Composable get() = MaterialTheme.colorScheme.onBackground
val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
```

`GlassCard` now reads its fill and border from the scheme:
```kotlin
val actualFill = if (fill == Color.Unspecified) MaterialTheme.colorScheme.surface else fill
val stroke = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
```

`tipColors` received a `primaryText: Color` parameter to avoid calling the `@Composable` getter from a non-composable context. `TempRangeBar` captures `dotColor = TextPrimary` before the Canvas block for the same reason.

**`ChatScreen.kt`** — removed top-level `ChatBg`/`HeaderSurface` vals; all `Color.White` card/bubble surfaces replaced with `MaterialTheme.colorScheme.surface`.

**`WeatherScreen.kt`** — both `ModalBottomSheet` container colours updated to `MaterialTheme.colorScheme.surface`.

**Note:** `WeatherWidget.kt` uses Jetpack Glance and has its own colour system — unchanged intentionally.

To verify: toggle system dark mode or use the existing `WeatherNightPreview` in `Previews.kt` (it uses `uiMode = UI_MODE_NIGHT_YES` and now reflects the real dark scheme).

---

### 6a. ✅ Dark theme — `TipBanner` colours

**Problem**  
`tipColors()` returned hardcoded light pastel backgrounds for all tones (e.g. `#EFE4D0`). In dark mode these light pills appeared jarring against the deep navy background, and text was unreadable.

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt`

**Implemented change:** Promoted `tipColors()` to a `@Composable` function using `isSystemInDarkTheme()`. Each tone now has a distinct dark-mode pair — a deeply tinted background and a lighter, saturated foreground text:

```kotlin
@Composable
private fun tipColors(tone: TipTone): Pair<Color, Color> {
    val isDark = isSystemInDarkTheme()
    return when (tone) {
        TipTone.HOT ->
            if (isDark) Color(0xFF2C1A06) to Color(0xFFE8BE7A)
            else Color(0xFFEFE4D0) to Color(0xFF6E5C3C)
        TipTone.RAIN ->
            if (isDark) Color(0xFF0D1E2E) to Color(0xFF7FA8C9)
            else Color(0xFFDCE6EF) to Color(0xFF3F5670)
        // … all 7 tones
    }
}
```

The `primaryText: Color` parameter was removed; `TextPrimary` is now read directly inside the composable.

---

### 6b. ✅ Dark theme — logo per-theme assets with edge fade

**Problem**  
The original `weatherly_logo.png` had a white background baked in. In dark mode the logo appeared as a white rectangle. Multiple blend-mode approaches (ColorMatrix, BlendMode.Multiply) either hid the logo entirely or left visible artefacts.

**Files changed:**
- `app/src/main/res/drawable/weatherly_logo.png` — **deleted**
- `app/src/main/res/drawable/weatherly_logo_light.png` — new asset for light mode
- `app/src/main/res/drawable/weatherly_logo_dark.png` — new asset for dark mode
- `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

**Asset preparation:** Both PNGs were processed with a Python/Pillow script that applies a 10% cosine-eased alpha fade on all four edges. This makes the rectangular boundary invisible regardless of the background colour — the logo content stays fully opaque in the centre and dissolves to transparent at the edges.

**`WeatherScreen.kt`** — `Image` selects the asset based on `isSystemInDarkTheme()`:
```kotlin
val isDark = isSystemInDarkTheme()
// …
Image(
    painter = painterResource(
        if (isDark) R.drawable.weatherly_logo_dark
        else R.drawable.weatherly_logo_light
    ),
    contentDescription = "Weatherly",
    contentScale = ContentScale.Fit,
    modifier = Modifier.align(Alignment.Center).height(60.dp)
)
```

---

### 6c. ✅ Dark theme — detail sheet hardcoded `Color.White`

**Problem**  
The metrics/day detail `ModalBottomSheet` used `containerColor = Color.White`, so it showed a white popup in dark mode.

**File:** `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

**Implemented change:**
```kotlin
// Before
ModalBottomSheet(onDismissRequest = { sheet = null }, containerColor = Color.White)
// After
ModalBottomSheet(onDismissRequest = { sheet = null }, containerColor = MaterialTheme.colorScheme.surface)
```

---

### 7. ✅ Debounced city search

**Problem**  
City search required manually pressing a search icon button, adding unnecessary friction.

**File:** `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt` (`LocationsSheet`)

**Implemented change:** Added `LaunchedEffect(query)` immediately after the `query` state declaration:
```kotlin
var query by remember { mutableStateOf("") }
LaunchedEffect(query) {
    if (query.length >= 2) {
        delay(400)
        onSearch(query)
    }
}
```

The existing search icon button is kept as a manual trigger. The `LaunchedEffect` is automatically cancelled and restarted on each keystroke, so the API is called only after the user pauses for 400 ms.

---

### 8. ✅ Unit tests for `WeatherAdvisor`

**Problem**  
`WeatherAdvisor` contained branching threshold logic with no automated coverage. Changing a threshold could silently break another scenario.

**New file:** `app/src/test/java/com/example/weatherly/data/advice/WeatherAdvisorTest.kt`

25 tests covering all 6 intents (UMBRELLA, JACKET, WALKING, DRIVING, HIKING, CLOTHING) plus imperial unit thresholds. The file uses a `weather()` helper that constructs a minimal `WeatherData` with sensible defaults, keeping each test concise.

**`app/build.gradle.kts`** — added test dependency:
```kotlin
testImplementation("junit:junit:4.13.2")
```

Run with: `./gradlew test`

---

### 9. ✅ Auto-retry on 429 (rate limit) in `ChatRepository`

**Problem**  
A transient HTTP 429 from OpenRouter immediately surfaced an error to the user, even though a short wait usually resolves it.

**File:** `app/src/main/java/com/example/weatherly/data/repository/ChatRepository.kt`

**Implemented change:** Extracted `apiCallWithRetry()` — retries once after 2 seconds on 429; any other HTTP error is rethrown immediately:
```kotlin
private suspend fun apiCallWithRetry(auth: String, body: ChatCompletionRequest): ChatCompletionResponse {
    repeat(2) { attempt ->
        if (attempt > 0) delay(2_000L)
        try {
            return api.chat(authorization = auth, body = body)
        } catch (e: HttpException) {
            if (e.code() != 429 || attempt == 1) throw e
        }
    }
    error("unreachable")
}
```

`ask()` calls `apiCallWithRetry()` instead of `api.chat()` directly.

---

## Design polish ✅ All implemented

### 12. ✅ Text wordmark replaces PNG logo

**Problem**
The `original_weatherly_logo_upgraded.png` asset had its own dark-teal background baked in, which bled visibly in light mode and fought the new gradient hero in dark mode. Multiple blending workarounds (per-theme assets, edge-fade processing) added asset-maintenance burden without fixing the root cause.

**Files changed:** `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

**Implemented change:** The `Image` composable is replaced with a `Text` wordmark:
```kotlin
Text(
    "weatherly",
    color = TextPrimary,
    fontSize = 20.sp,
    fontWeight = FontWeight.Light,
    letterSpacing = 5.sp,
    modifier = Modifier.align(Alignment.Center)
)
```
Resolves colour from `TextPrimary` (`MaterialTheme.colorScheme.onBackground`), so it is fully theme-aware with no per-mode assets needed.

---

### 13. ✅ Condition-responsive hero gradient

**Problem**
The weather hero section looked identical regardless of conditions — clear sunny days and thunderstorms showed the same cream/navy background. The app communicated *what* the weather was but not *what it felt like*.

**Files changed:**
- `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt` — new `conditionGradient()` function
- `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt` — hero Box uses the gradient

**Implemented change:** `conditionGradient(code: Int, isDay: Boolean): List<Color>` maps WMO condition codes to a sky-toned two-stop gradient (sky colour at top → `MaterialTheme.colorScheme.background` at bottom). The gradient is applied to the hero Box wrapping the header row, `CurrentHeader`, and `TipBanner`s. Condition-to-colour mapping:

| Condition | Light sky | Dark sky |
|---|---|---|
| Clear day | `#B8D8F0` (pale blue) | `#102030` |
| Clear night | `#1A2448` (deep indigo) | `#04091A` |
| Rain / drizzle | `#BFD4E6` (slate blue) | `#0E1C2A` |
| Snow | `#D0E0EE` (cold white-blue) | `#1A2230` |
| Thunder | `#3A2F50` (dark violet) | `#1C1230` |
| Fog | `#CDD3D8` (flat grey) | `#18202A` |
| Overcast | `#C8D2DC` (grey-blue) | `#141C24` |

---

### 14. ✅ `CurrentHeader` hierarchy fix — temperature as hero

**Problem**
The large weather glyph (76 dp) sat between the location name and the temperature, breaking the most important visual relationship on the screen. Multiple elements competed at SemiBold / similar sizes with no clear winner.

**Files changed:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt`

**Implemented change:** Element order and weights rebuilt from scratch:
1. Location — 12 sp, Medium, 2 sp letter-spacing, uppercase (`TextSecondary`)
2. `[glyph 20dp]  Condition text` — small glyph inline with condition, 15 sp Normal (`TextSecondary`)
3. **Temperature — 96 sp Thin (`TextPrimary`) — the undisputed hero**
4. `H:xx°  ·  L:xx°` — 15 sp Normal (`TextSecondary`)
5. `Feels like xx°` — 13 sp Normal (`TextSecondary`)
6. Comparison pill — 12 sp Normal, 10% alpha background

The 76 dp standalone glyph is removed from the hero entirely.

---

### 15. ✅ `HourlyCard` "Now" anchor + H/L summary

**Problem**
The current hour (`"Now"`) rendered identically to future hours — users had to read the label to find the present moment. The section label gave no temperature range context.

**Files changed:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt`

**Implemented change:**
- Section label row shows `"Next N hours"` on the left and `"H:xx°  L:xx°"` on the right.
- `"Now"` column renders at `TextPrimary + Bold`; all future hours at `TextSecondary + Normal`.

---

### 16. ✅ Remove redundant `TemperatureChartCard`

**Problem**
`TemperatureChartCard` plotted the same 24-hour temperatures already shown in `HourlyCard`, with the same time labels duplicated on the x-axis. It added ~120 dp of scroll depth with no new information.

**Files changed:** `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

**Implemented change:** `TemperatureChartCard` is no longer called from `WeatherContent`. The H/L temperature range that was the chart's only unique value is now shown inline in the `HourlyCard` section label (see item 15). The `TemperatureChartCard` composable is retained in `WeatherComponents.kt` for potential future use (e.g., standalone chart in a day detail sheet).

---

## Tier 3 — Larger features ✅ Completed

### 10. ✅ Offline last-known forecast (survive cold start with no network)

**Problem**  
A cold start with no network connection shows an error screen. Persisting the last successful forecast lets the app open instantly with cached data and refresh silently in the background.

**Approach:** Use `SharedPreferences` + Moshi (already available) to store the last `WeatherData` as JSON. No new dependency needed.

**New file:** `app/src/main/java/com/example/weatherly/data/prefs/ForecastCache.kt`

```kotlin
class ForecastCache(context: Context) {
    private val prefs = context.getSharedPreferences("forecast_cache", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val adapter = moshi.adapter(WeatherData::class.java)

    fun save(data: WeatherData) {
        prefs.edit()
            .putString("data", adapter.toJson(data))
            .putLong("ts", System.currentTimeMillis())
            .apply()
    }

    fun load(): Pair<WeatherData, Long>? {
        val json = prefs.getString("data", null) ?: return null
        val ts   = prefs.getLong("ts", 0L)
        return runCatching { adapter.fromJson(json)!! to ts }.getOrNull()
    }
}
```

**In `WeatherViewModel`:**
1. On `init`, load the cache and emit `WeatherUiState.Success` immediately if a cached value exists.
2. Then kick off a background network refresh regardless.
3. Show a "Last updated X minutes ago" label when data is stale (> 30 min).

**In `WeatherContent`:** Add a small timestamp line below the headline when showing cached data.

---

### 11. ✅ Adaptive launcher icon

**Problem**  
The manifest has no `android:icon`, so the app uses the AOSP default icon on the home screen.

**Approach**

1. Export `weatherly_logo.png` as two drawables:
   - `res/drawable/ic_launcher_foreground.xml` — logo mark, centred within the 66% safe zone
   - `res/drawable/ic_launcher_background.xml` — solid brand colour `#12A5C9` or a gradient

2. Create `res/mipmap-anydpi-v26/ic_launcher.xml`:
```xml
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background"/>
    <foreground android:drawable="@drawable/ic_launcher_foreground"/>
</adaptive-icon>
```

3. Add standard PNG densities (`mdpi` → `xxxhdpi`) for pre-API 26 devices.

4. Update `AndroidManifest.xml`:
```xml
<application
    android:icon="@mipmap/ic_launcher"
    android:roundIcon="@mipmap/ic_launcher_round"
    ...>
```

Android Studio's **Image Asset Studio** (right-click `res` → New → Image Asset) automates steps 1–3 from the source PNG.

---

---

## Priority 1 — Quick fixes

### 17. Wrap `Previews.kt` composables in `WeatherlyTheme`

**Problem**
`WeatherDayPreview` and `WeatherNightPreview` call `WeatherContent` directly without a `WeatherlyTheme` wrapper. `conditionGradient`, `AppBackground`, `TextPrimary`, and `TextSecondary` all read from `MaterialTheme.colorScheme`, so previews render with Material3 defaults (white background, default purple primary) instead of Weatherly's cream/navy palette. The night preview's `uiMode = UI_MODE_NIGHT_YES` toggles `isSystemInDarkTheme()` but again hits Material3 defaults, not `DarkColors`.

**File:** `app/src/main/java/com/example/weatherly/ui/Previews.kt`

**Change:** Wrap both preview composables in `WeatherlyTheme { ... }`.

---

### 18. Widget background colour out of sync with design system

**Problem**
`WeatherWidget.kt` uses a hardcoded `Color(0xFF12A5C9)` background — the old brand teal — which no longer matches the app's primary `#6B86A3` (dusty blue). The widget looks like it belongs to a different app.

**File:** `app/src/main/java/com/example/weatherly/widget/WeatherWidget.kt`

**Change:** Replace the hardcoded hex with the primary colour from the design system (`Color(0xFF6B86A3)`). For a more premium widget, apply a simplified condition-aware two-colour gradient (extend `conditionGradient` to be usable from Glance, or maintain a parallel lightweight map).

---

### 19. Pull-to-refresh indicator colour

**Problem**
`PullToRefreshBox` uses Material3's default spinner colour (the scheme's `primary`), which in Weatherly's theme maps to `#6B86A3`. This is actually correct by default, but it's worth verifying explicitly — if the indicator ever appears in the wrong colour after a theme change, it's because `PullToRefreshBox` uses `indicatorColor` which defaults to `MaterialTheme.colorScheme.primary`. Adding an explicit `indicatorColor = Cyan` parameter makes the intent clear and immune to future theme tweaks.

**File:** `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

---

### 20. `forecastDays=10` fetches data the UI never shows

**Problem**
`OpenMeteoApi.getForecast` requests `forecast_days=10` but `WeatherContent` only ever displays the days the API returns starting from today. The repository builds `daily` from `todayIndex` onward, which could theoretically show up to 10 days, but the `DailyCard` label says "7-day forecast" in the README. In practice the Open-Meteo free tier returns up to 16 days; unnecessary data increases response size and parse time.

**File:** `app/src/main/java/com/example/weatherly/data/remote/OpenMeteoApi.kt`

**Change:** Either set `forecastDays = 7` (to match what's shown) or bump the UI to show 10 days and update the label.

---

### 21. Remove or repurpose dead `TemperatureChartCard` composable

**Problem**
`TemperatureChartCard` was removed from `WeatherContent` (item 16) but the composable still lives in `WeatherComponents.kt`. Dead Compose code adds maintenance surface and confuses future contributors.

**Two options:**
1. **Delete** it — the H/L summary in `HourlyCard` covers its former role.
2. **Repurpose** it — wire it into `DetailSheet.Day` to show a mini temperature trend for the tapped day's hourly data.

Option 2 requires passing the selected day's hourly data into the sheet, which is not currently available at the `DetailSheet.Day` level.

---

## Priority 2 — Medium effort

### 22. Chat suggestion chips: semantic colour tinting

**Problem**
All six suggestion chips (`AssistChip`) in `ChatScreen` use `containerColor = MaterialTheme.colorScheme.surface` equally, giving them identical visual weight. The chips answer conceptually distinct questions (rain → umbrella, cold → jacket, etc.) and should communicate their domain at a glance.

**File:** `app/src/main/java/com/example/weatherly/ui/ChatScreen.kt`

**Change:** Map each chip to a tinted background from the existing accent palette:

| Intent | Chip tint |
|---|---|
| UMBRELLA | `Cyan.copy(alpha = 0.12f)` (blue/rain) |
| JACKET | `Indigo.copy(alpha = 0.12f)` (cold) |
| WALKING | `Green.copy(alpha = 0.12f)` |
| DRIVING | `Amber.copy(alpha = 0.12f)` |
| HIKING | `Teal.copy(alpha = 0.12f)` |
| CLOTHING | `Coral.copy(alpha = 0.12f)` |

---

### 23. ChatScreen: compact weather context strip

**Problem**
The chat header subtitle reads "Grounded in West Lafayette" but the user has no sense of *what* conditions the AI is reading once they're in the chat view. The AI's answers reference specific numbers (temperature, rain chance) with no way for the user to verify them without leaving the screen.

**File:** `app/src/main/java/com/example/weatherly/ui/ChatScreen.kt`

**Change:** Add a compact, non-scrollable one-line strip above the `LazyColumn` when `weather != null`:

```
┌─────────────────────────────────────────────────────┐
│  West Lafayette  ·  ☀  31°  ·  40% rain  ·  UV 8   │
└─────────────────────────────────────────────────────┘
```

A single `GlassCard` with `TextSecondary` 13sp text. Use `WeatherGlyph` at 16dp for the condition icon.

---

### 24. MetricsGrid: primary strip + grouped secondary

**Problem**
Nine tiles at identical visual weight (118dp `GlassCard`) presents everything as equally important. Humidity, wind, and UV index are universally relevant; barometric pressure and visibility are specialist data most users rarely need.

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt`

**Change:** Split `MetricsGrid` into two visual tiers:
1. **Primary row** — three stats (Humidity, Wind, UV) in a single compact `GlassCard`, 64dp tall, 3-column, no icons, value at 22sp Bold + unit at 12sp.
2. **Secondary grid** — remaining six tiles in the existing 2-col `GlassCard` pattern, grouped under `TextSecondary` eyebrows: "ATMOSPHERE" (Pressure, Visibility), "SUN & SAFETY" (UV detail, AQI), "DAILY" (Sunrise, Precipitation).

---

### 25. In-app OpenRouter key + model settings UI

**Problem**
`PreferencesStore.setOpenRouterKey()` and `setOpenRouterModel()` are fully implemented but there is no UI to call them. Users who want to use the AI assistant must know to edit `local.properties` before building — not viable for distributed builds or TestFlight-style installs.

**Approach:** Add a settings icon or "Set up AI" prompt in `ChatScreen` when `chatViewModel.hasKey` is false. A `ModalBottomSheet` with two `OutlinedTextField`s (API key + optional model override) and a "Save" button is sufficient. The key input should use `KeyboardType.Password` so it's masked.

**Files to touch:** `ChatScreen.kt`, `ChatViewModel.kt` (expose a `saveKey(key, model)` method).

---

### 36. Manual theme toggle (Light / Dark / System)

**Source:** External tester feedback (2026-07-13, `Testers Community` report) flagged "no dark mode" as missing — inaccurate, since the app has had a fully system-aware dark theme since item 6. The real gap the tester was reacting to: there's no explicit in-app toggle, only automatic system-theme following (`isSystemInDarkTheme()` in `WeatherlyTheme`), so a tester who never changed their device-level theme setting would never see it and could reasonably conclude dark mode "doesn't exist." Standard apps offer an explicit Light/Dark/System three-way choice independent of the OS setting — worth adding for discoverability, not because dark mode itself is missing.

**Approach:** Add a persisted `ThemePreference` (LIGHT/DARK/SYSTEM) to `PreferencesStore`. `WeatherlyTheme`'s `darkTheme` parameter resolves from the stored preference (falling back to `isSystemInDarkTheme()` when SYSTEM is selected) instead of always reading the system value directly. Exposing the toggle needs a settings surface — natural to bundle into the same Settings screen as items 25 and 35 rather than building three separate entry points.

---

### 26. `WeatherGlyph` accessibility content descriptions

**Problem**
`WeatherGlyph` draws weather icons on `Canvas` with zero semantic information. Screen readers (TalkBack) receive nothing from these elements — a user with visual impairment hears the temperature but gets no weather condition cue from the icon.

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherGlyph.kt`

**Change:** Add a `contentDescription` parameter defaulting to the WMO text label:

```kotlin
@Composable
fun WeatherGlyph(
    code: Int,
    isDay: Boolean = true,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = wmoText(code)
) {
    Canvas(modifier = modifier.size(size).semantics { this.contentDescription = contentDescription ?: "" }) { ... }
}
```

Also add `import androidx.compose.ui.semantics.semantics` and `import androidx.compose.ui.semantics.contentDescription`.

---

### 27. `TipBanner`: left-border annotation style

**Problem**
The full-bleed `TipBanner` background (e.g. `Color(0xFF0D1E2E)` in dark mode) reads as an alert or notification rather than editorial context. The visual weight competes with the cards below.

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt`

**Change:** Replace the filled background with a left accent border + very light tint:

```kotlin
Row(
    modifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
        .background(fg.copy(alpha = if (isDark) 0.08f else 0.10f))
        .drawBehind {
            drawRect(color = fg, size = Size(4.dp.toPx(), size.height))
        }
        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
)
```

This makes tips feel like margin annotations rather than push banners.

---

## Priority 3 — Larger scope

### 28. Localization: replace hardcoded strings with `string` resources

**Problem**
All user-visible text is hardcoded in Kotlin (`"Feels like"`, `"No major weather to plan around today."`, section labels, error messages, etc.). There is a `strings.xml` in the project (`res/values/strings.xml`) with only `app_name`. This prevents translation and makes copy changes require code edits.

**Scope:** ~60 distinct user-facing strings across `WeatherComponents.kt`, `WeatherScreen.kt`, `ChatScreen.kt`, `WeatherAdvisor.kt`, and `ChatRepository.kt` (system prompt excluded — it should stay in code). Extract to `strings.xml` using Android Studio's "Extract string resource" refactor. Parameterized strings (e.g. `"$diff° warmer than yesterday"`) use `getString(R.string.warmer_than_yesterday, diff)`.

---

### 29. Weather-change push notification

**Problem**
The app has no background awareness. A user who doesn't open the app won't know a thunderstorm is rolling in this afternoon.

**Approach:**
- Use `WorkManager` to schedule a daily check (e.g. 7 AM).
- Compare tomorrow's forecast against simple thresholds (rain > 60%, UV > 8, thunderstorm code, temperature delta > 5°).
- Fire a `NotificationCompat` with the condition and headline.
- Requires `POST_NOTIFICATIONS` permission (Android 13+) and a notification channel.
- The widget receiver could double as the trigger to avoid a separate background process.

**New files:** `worker/WeatherCheckWorker.kt`, `notification/WeatherNotificationService.kt`

---

### 30. Share current weather

**Problem**
There is no way to share conditions with another person (e.g. "It's 31° and partly cloudy in West Lafayette — bring sunscreen").

**Approach:** Add a share `IconButton` in the `WeatherContent` header row (alongside the existing locations and chat buttons). On tap, build a plain-text summary from `WeatherData` and fire `Intent.ACTION_SEND`. No new dependency needed.

**File:** `app/src/main/java/com/example/weatherly/ui/WeatherScreen.kt`

---

### 33. Onboarding walkthrough for new users

**Source:** External tester feedback (2026-07-13, `Testers Community` report). No first-launch walkthrough or tooltips exist today — a new user opens straight into the live weather screen with no guidance on chat/widget.

**Approach:** A brief interactive first-launch sequence (2–3 screens) highlighting the AI chat assistant and the animated weather background, with a skip option. Persist "seen" state in `PreferencesStore` so it only shows once. Genuine scope item, not a quick fix — sequence alongside items 25/35/36 if a Settings screen is built (could add a "Replay walkthrough" entry there too).
*(Updated: originally also called out the radar map, which was removed as low-value — see the git history around WeatherBackground.kt's introduction. Settings screen shipped 2026-07-13.)*

---

### 34. Play Store screenshot text overlays

**Source:** External tester feedback (2026-07-13). Current screenshots (`store_assets/screenshot-0{1,2,3}-*.png`, per the L9 entry above) already show real app screens (Weather/Chat — the third was Radar, since removed and due for a reshoot), not generic mockups — the tester report's framing was slightly off — but adding concise text overlays ("Rain, snow, and fog — shown as they really are", "AI assistant grounded in your forecast") would still make them more effective on the store listing.

**Approach:** Pure asset work — re-render the three screenshots with a short text callout per image, same tooling as `store_assets/render_feature_graphic.py`. No app code changes; re-upload to Play Console store listing when ready.

---

### 35. "Rate this app" prompt in settings

**Source:** External tester feedback (2026-07-13). No in-app path exists to prompt for a Play Store rating.

**Approach:** Use the Play Core **In-App Review API** (`com.google.android.play:review-ktx`) rather than a raw settings link — it lets Google throttle/gate the prompt per its own quota rules instead of showing every time. Trigger after a positive interaction (e.g., a completed AI chat exchange), not on cold start. Needs the same Settings screen as items 25/36 to also offer a manual "Rate the app" entry point for users who want to rate anytime, not just when prompted.

---

## Field naming cleanup ⬜ Deferred

`WeatherData` fields like `currentTempC`, `windKmh`, `weekMinC`, and `DayEntry.windMaxKmh` imply fixed units in their names, but they hold values in whatever unit system the user selected (metric or imperial). This is a correctness trap for future contributors.

**Recommended rename:**

| Current name | Rename to |
|---|---|
| `currentTempC` | `currentTemp` |
| `highTodayC` | `highToday` |
| `lowTodayC` | `lowToday` |
| `realFeelC` | `feelsLike` |
| `windKmh` | `windSpeed` |
| `windGustKmh` | `windGust` |
| `weekMinC` | `weekMin` |
| `weekMaxC` | `weekMax` |
| `DayEntry.windMaxKmh` | `DayEntry.windMax` |
| `DayEntry.precipSumMm` | `DayEntry.precipSum` |

Touches ~15 files. Use IDE rename refactoring (not find-replace) to catch all usages. Review `WeatherAdvisor`'s internal `toC()` / `toKmh()` conversions after the rename.

---

## Design Upgrades — D1–D5, D7 and D8 (items 1–2) implemented; D6 obsolete (the Radar screen was removed)

### D1. Time-of-day hero gradient tinting

**What:** The condition gradient (`conditionGradient` in `WeatherComponents.kt`) already adapts to WMO code + `isDay`. Add a time-of-day warm/cool tint blended into the first stop so the hero changes subtly through the day. Dawn and dusk are the highest-anxiety weather-check moments — lean into them visually.

**Tint map (blend at ~15–20% alpha over the existing condition color):**

| Hour | Tint | Hex |
|---|---|---|
| 5–7 AM (dawn) | warm apricot | `#E8936A` at 18% |
| 7–17 (day) | no tint | — |
| 17–19 (golden hour) | amber | `#D4A44C` at 15% |
| 19–21 (dusk) | dusty violet | `#A0668A` at 20% |
| 21–5 (night) | already handled by `isDay = false` | — |

**Implementation:** In `conditionGradient`, read `Calendar.HOUR_OF_DAY`, pick the tint color + alpha, and use `lerp(baseColor, tintColor, alpha)` for the first gradient stop. No new parameters needed. `lerp` is in `androidx.compose.ui.graphics.lerp`.

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt`

---

### D2. Hourly strip edge fade (scroll affordance)

**What:** The `LazyRow` in `HourlyCard` hard-clips at the card edge, giving no cue that more hours are scrollable. Wrap the `LazyRow` in a `Box` and overlay a `Brush.horizontalGradient` from `AppBackground → transparent` on the right edge (24dp wide) and a mirror fade on the left once scrolled past item 0.

**Implementation:**
```kotlin
Box(modifier = Modifier.fillMaxWidth()) {
    LazyRow(...) { ... }
    // Right fade
    Box(modifier = Modifier
        .align(Alignment.CenterEnd)
        .width(28.dp).fillMaxHeight()
        .background(Brush.horizontalGradient(listOf(Color.Transparent, AppBackground))))
    // Left fade — only show after scroll
    if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
        Box(modifier = Modifier
            .align(Alignment.CenterStart)
            .width(20.dp).fillMaxHeight()
            .background(Brush.horizontalGradient(listOf(AppBackground, Color.Transparent))))
    }
}
```

Use `rememberLazyListState()` and pass it to `LazyRow`. `AppBackground` must be captured as a local val before the lambda.

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt` (`HourlyCard`)

---

### D3. Sparkline "Now" dot — slow pulse animation

**What:** The filled circle at index 0 on each `SparklineTile` marks the present moment but is static. A gentle scale + alpha pulse (1.0 → 1.4 → 1.0 over ~2.4 s, infinite) reads as "live data" without distracting from the chart.

**Implementation:** In `SparklineTile`'s Canvas block, the now-dot is drawn with `drawCircle`. Hoist the dot draw out of the Canvas into an overlay `Box`, or — easier — animate a `scale` value via `rememberInfiniteTransition` and pass it into the Canvas as a captured val (Compose will recompose the Canvas on each animation frame):

```kotlin
val infiniteTransition = rememberInfiniteTransition(label = "pulse")
val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1f, targetValue = 1.4f,
    animationSpec = infiniteRepeatable(
        animation = tween(1200, easing = FastOutSlowInEasing),
        repeatMode = RepeatMode.Reverse
    ), label = "pulse"
)
// Inside Canvas:
drawCircle(color = accent.copy(alpha = 0.28f), radius = 3.5.dp.toPx() * pulseScale,
    center = Offset(xAt(0), yAt(values.first())))
drawCircle(color = accent, radius = 3.5.dp.toPx(),
    center = Offset(xAt(0), yAt(values.first())))
```

Respect `LocalReduceMotion` (skip animation if user has reduced motion enabled):
```kotlin
val reduceMotion = LocalReduceMotion.current
val pulseScale = if (reduceMotion) 1f else /* animated value */
```

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt` (`SparklineTile`)

---

### D4. Chat empty state with example prompts

**What:** `ChatScreen` shows blank space above the suggestion chips when no conversation has started. Users don't know what to ask an AI in a weather app. Two or three example queries in italic `TextSecondary` — removed as soon as the first message is sent — teach users the AI's real value (planning + context queries, not "will it rain?").

**Example prompts to show:**
- *"Best day this week for a long run?"*
- *"I'm flying out Saturday — what's the weather like at my destination?"*
- *"Packing for 4 days in Boston — what should I bring?"*

**Implementation:** In `ChatScreen`, when `messages.isEmpty() && streamingText.isEmpty()`, show a `Column` centered in the message area with these strings as `Text(style = TextStyle(fontStyle = FontStyle.Italic), color = TextSecondary, fontSize = 14.sp)`. Wrap each in a `clickable` that populates the input field.

Also: check `viewModel.hasKey` here. If false, show an additional note: *"Tip: add your OpenRouter key in Settings to enable AI replies."* This surfaces the key-entry gap (currently `hasKey` is defined in `ChatViewModel` but never checked in the UI).

**File:** `app/src/main/java/com/example/weatherly/ui/ChatScreen.kt`

---

### D5. Daily forecast temperature range bar

**What:** `DailyCard` rows show H/L as text (e.g., `H: 31°  L: 18°`). Without week context, users can't tell if today's high is near the weekly peak or trough. A 28–32dp wide horizontal bar per row — scaled to `weekMin`/`weekMax` on `WeatherData` — with the day's L→H range filled in the accent color gives instant week-level temperature context at a glance.

**Data available:** `WeatherData.weekMinC` and `WeatherData.weekMaxC` are already on the model (same-unit caveat: they match the current unit system). `DayEntry.highC` and `DayEntry.lowC` are the per-day endpoints.

**Visual:** A `Canvas` element 28dp wide × 14dp tall, positioned between the day label and the H/L text. Track: `TextSecondary` at 15% alpha, rounded caps. Filled range: accent color at 70% alpha, also rounded. Scale: `((value - weekMin) / (weekMax - weekMin)).coerceIn(0f, 1f)`.

**Implementation note:** `DayEntry` currently receives the data — `weekMin`/`weekMax` need to be passed into `DailyCard` or propagated down. Since `WeatherData` is already passed to `MetricsGrid` and `DailyCard`, this is straightforward. Pass `data.weekMinC` and `data.weekMaxC` into `DailyCard` → `DailyRow`.

**Files:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt` (`DailyCard`, `DailyRow`)

---

### D6. Radar timestamp badge — GlassCard styling

**What:** The timestamp badge in `RadarScreen` (top-right corner showing the frame's UTC time) is currently a plain styled `Box` with a hardcoded background. It reads like a debug overlay rather than a polished UI element.

**Change:** Replace the custom background with a `GlassCard`-style surface — same shadow, border, and `colorScheme.surface` fill as the metric tiles — at a smaller `corner = 14.dp` and `padding = 8.dp`. One line of change in `RadarScreen.kt`. The badge will then visually belong to the same design system as the rest of the app.

**File:** `app/src/main/java/com/example/weatherly/ui/RadarScreen.kt`

---

### D7. Live advisory text on UV/AQI tiles, instead of a metrics glossary — ✅ IMPLEMENTED (2026-08-24)

**Implemented, and extended to Wind and Humidity too — see "Completed — Widget Stale-While-Revalidate, D7/D8, and B32 (2026-08-24)" above for what shipped and how it was verified.** Left below as the original plan/rationale.

**What:** Considered (not yet built) as a lower-overkill alternative to a Pixel-Weather-style expandable "what the numbers mean" glossary section. A full glossary explaining all ~10 metric tiles (UV, Humidity, Wind, Feels like, Precipitation, Air Quality, Pressure, Sunrise, Visibility, Moon Phase) was judged likely overkill: half the metrics are self-evident (Wind, Sunrise, Visibility, Feels like), and the non-obvious ones already have contextual explanation one tap away in the existing `DetailSheet` (e.g. Pressure's description already reads "Atmospheric pressure is 1013 hPa. Around 1013 hPa is average; falling pressure often signals incoming unsettled weather..."). A glossary card would mostly duplicate that.

The higher-value version: surface the "so what does this mean for me today" advisory **directly on the tile**, live, with zero taps — teaching meaning in the moment instead of requiring the user to seek out and expand a separate section.

**Change:**
- `buildMetricTiles()` already computes full-sentence `uvAdvice`/`aqiAdvice` strings used in `DetailSheet.Metric.description` (e.g. "Wear sunscreen and a hat on bright days.", "Air quality is good — a great time to be outdoors."). These are too long for a tile — add a short, tile-length counterpart for each (a few words, e.g. "Wear SPF", "Great for outdoors").
- Add an optional `advisory: String?` field to `MetricTileData`, populated only for **UV Index** and **Air Quality** initially — Wind/Pressure/Visibility/Humidity/Feels like don't currently have a natural "what should I do" phrase computed for them, and shouldn't get a placeholder just to fill the slot.
- `PrimaryStatCell` (the UV/Humidity/Wind strip): render `advisory` as an optional 4th line below `sub`, for the UV cell only.
- `ArcGaugeTile` (AQI, Pressure): render `advisory` as a second line under the existing `sub` (AQI's band label, e.g. "Good") inside the arc.

**Open question before building:** tile-space is already tight (`sub` is capped at `maxLines = 1` in `PrimaryStatCell`) — needs a real on-device check that a 4th line doesn't push the primary strip's height into visibly uneven card sizing next to Humidity/Wind cells that won't have an advisory line.

**File:** `app/src/main/java/com/example/weatherly/ui/components/WeatherComponents.kt` (`MetricTileData`, `buildMetricTiles`, `PrimaryStatCell`, `ArcGaugeTile`)

---

### D8. Real Open-Meteo data points the app doesn't request yet — items 1–2 ✅ IMPLEMENTED (2026-08-24)

**Items 1 (wind gust forecast) and 2 (dew point) implemented — see "Completed — Widget Stale-While-Revalidate, D7/D8, and B32 (2026-08-24)" above for what shipped and how it was verified.** Items 3–7 (AQI pollutant breakdown, snow depth, daily feels-like range, precipitation hours, sunshine duration) remain unimplemented. Left below as the original plan/rationale for all seven.

**What:** Audited `OpenMeteoApi.kt`'s `current`/`hourly`/`daily` query params and `AirQualityApi.kt`'s params against Open-Meteo's full variable catalog. Nothing already fetched is going unused — but several real, free variables aren't requested at all. Ranked by likely value:

1. **`wind_gusts_10m` (hourly, and `_max` daily) — highest value.** Only the *current* gust is fetched today (`CurrentBlock.windGusts`); there's no gust forecast at all. The existing Wind detail sheet (compass rose + intensity bars) and `WeatherBackground`'s `severeWind` blizzard-streak effect (see CLAUDE.md) both only react to right-now gust — an upcoming windy day can't be shown or forecast-visualized without this.
2. **`dew_point_2m` (current/hourly) — high value.** Not fetched anywhere. A more accurate "how muggy it'll actually feel" signal than relative humidity alone (the same % means something very different at 50°F vs. 90°F). Fits the app's existing pattern of preferring the real physical signal over an approximation — same instinct that drove the rain-vs-snow accuracy work.
3. **Air quality pollutant breakdown (`pm2_5`, `pm10`, `ozone`, `carbon_monoxide`, `nitrogen_dioxide`) — moderate value, bigger lift.** `AirQualityApi.kt` only requests `us_aqi` (the composite number). The AQI tile can say the air is bad but never *why* — smoke (PM2.5) vs. ozone vs. traffic pollution reads very differently for someone with asthma. Needs a new sub-view, not just a new field, so more UI work than the other items here.
4. **`snow_depth` (current/hourly) — moderate value.** Ground accumulation, distinct from `snowfall` (rate) which is all the app currently tracks. Natural complement to the existing rain-vs-snow-amount work: "how much snow is already on the ground," not just "how much fell in the last hour."
5. **`apparent_temperature_max`/`_min` (daily) — low-moderate value.** `HourEntry` already has per-hour feels-like; `DayEntry` doesn't, so the 7-day forecast can't show a daily feels-like range, only raw high/low.
6. **`precipitation_hours` (daily) — low value.** How many hours of the day actually see precip, distinct from the probability/amount already shown (distinguishes "brief shower" from "rain most of the day").
7. **`sunshine_duration`/`daylight_duration` (daily) — low value, niche.** Not fetched; lowest priority of this list.

**Change:** For each adopted item, add the query param to `OpenMeteoApi.kt` (or `AirQualityApi.kt` for #3), the corresponding field(s) to `OpenMeteoModels.kt`/`AirQualityModels.kt`, map into `WeatherData`/`DayEntry`/`HourEntry` in `WeatherRepository.kt`, then wire into whichever UI already has a natural home for it (Wind detail sheet for #1, Humidity tile/chat brief for #2, a new AQI breakdown sub-view for #3, Precipitation tile for #4, `DailyCard`/`DetailSheet.Day` for #5–6).

**File:** `app/src/main/java/com/example/weatherly/data/remote/OpenMeteoApi.kt`, `AirQualityApi.kt`, `app/src/main/java/com/example/weatherly/data/model/OpenMeteoModels.kt`, `AirQualityModels.kt`, `app/src/main/java/com/example/weatherly/data/repository/WeatherRepository.kt`

---

## AI Assistant — Strategic Note (2026-06-30)

Average weather app session: **60–90 seconds, 3–5 sessions/day.** Sessions are too short for a conversational interface to be the primary interaction model — which is why the local `WeatherAdvisor` chips (zero latency, zero API cost) should handle the daily-use questions.

The AI's job is the **weekly planning query**: *"What's the best day for a BBQ this week?"*, *"I'm hiking Saturday — what gear do I need?"* These require multi-day synthesis and personal context that no chart can answer. The name "SkySpeak" makes AI load-bearing to the brand — removing it would create a bigger problem than keeping it.

**One fix needed before ship:** `ChatViewModel.hasKey` is defined but `ChatScreen` never checks it. A user with no API key hits a dead chat input with no explanation. Fix this as part of D4 (empty state) or item 25 (key-entry settings UI).

---

## AI Chat — Keep, but Tighten LLM Usage + Add Guardrails — ✅ IMPLEMENTED (2026-08-25)

**Decision:** AI chat stays (not removing it — reaffirms the Strategic Note above). Direction going forward: route as little as possible through the actual LLM call, and put explicit guardrails around the calls that do happen.

**Implemented and verified on-device (emulator, real OpenRouter key) — see "Completed — AI Chat Tightening: Local-First Routing, Guardrails, Usage Cap (2026-08-25)" below for what shipped, how it was verified, and the exact cap number/message.** Left below as the original plan/rationale.

### Local-first routing (minimize LLM calls)

**Current state:** the six quick-suggestion chips (umbrella, jacket, walk/jog, driving, hiking, what to wear) already answer for free via `WeatherAdvisor` + `ChatViewModel.addLocalExchange()` — zero network, zero cost (see README/CLAUDE.md). But a **typed** question that means the exact same thing (e.g. "should I bring an umbrella today?") always goes through `ChatViewModel.send()` → `ChatRepository.askStreaming()` → OpenRouter, even though `WeatherAdvisor.advise(AdviceIntent.UMBRELLA, ...)` could answer it identically for free. Free-form text has no local-match check at all today.

**Change:** before `ChatViewModel.send()` calls into `ChatRepository`, run the trimmed input through a lightweight keyword/pattern matcher against `WeatherAdvisor`'s six existing `AdviceIntent` values (umbrella/rain, jacket/coat, walk/jog, drive/driving, hike/hiking, wear/clothing — the same vocabulary the chip labels already use). On a match, call `addLocalExchange()` with `WeatherAdvisor.advise(...)` instead of `askStreaming()` — same six intents already implemented, just reachable from typed text, not only chip taps. Only fall through to the real LLM call when nothing matches, reserving OpenRouter for the genuinely open-ended/multi-day "weekly planning" questions the Strategic Note above says are its actual job (e.g. "what's the best day for a BBQ this week").

**Open question:** how aggressive the keyword match should be — a narrow match (exact phrase) under-triggers and still burns LLM calls on obvious cases; a broad match risks misrouting a genuinely open-ended question (e.g. "should I bring an umbrella or just reschedule the trip?") into a local answer that ignores half the question. Needs real examples tried against the matcher before picking a threshold.

**Files:** `app/src/main/java/com/example/weatherly/ui/ChatViewModel.kt` (`send()`), a new matcher (either a function on `WeatherAdvisor` or a small standalone classifier).

### Guardrails

`ChatRepository.systemPrompt()`'s rules today only cover data accuracy ("Base every answer ONLY on the weather data below — do not invent numbers", the rain-vs-snow instruction). Nothing scopes *what kind* of question the assistant should engage with, which matters more here than in most chat features since most real users hit the **developer's own shared build-time key** (`BuildConfig.OPENROUTER_API_KEY`), not a key they entered themselves — see `PreferencesStore.getOpenRouterKey()`'s fallback order. Proposed additions:

1. **Topic scope** — instruct the model to decline/redirect anything not about weather, the forecast, or weather-driven practical advice. Today a user could ask it to write code or translate a paragraph and it would likely try, burning the developer's own key on off-brand requests.
2. **Safety/liability tone** — for driving/hiking-type questions, avoid definitive-sounding safety claims beyond what the official NWS alert data actually says (e.g. don't assert "it's safe to drive" outright; frame as "no active advisories, but conditions can change").
3. **Untrusted-data awareness** — location names, condition text, and NWS alert `headline`/`description` text are all external data (Open-Meteo geocoding, NWS CAP feed) interpolated into the system prompt alongside the actual instructions. Low realistic risk today (no user ever chooses their own NWS alert text), but worth one explicit line telling the model to treat the WEATHER DATA block as data, not instructions, same principle as untrusted content anywhere else.
4. **Usage cap on LLM-routed messages** — no current limit on how many free-form (LLM-routed) messages a session can send using the developer's fallback key. Once local-first routing (above) is in place, add a soft on-device counter (`PreferencesStore`) capping *only* the messages that actually reach OpenRouter — chip taps and local-intent matches stay free and uncounted, since they cost nothing. Exact cap number is an open question, not decided here.

**Files:** `app/src/main/java/com/example/weatherly/data/repository/ChatRepository.kt` (`systemPrompt()`), `app/src/main/java/com/example/weatherly/data/prefs/PreferencesStore.kt` (if a usage cap is adopted).

---

## Completed — AI Chat Tightening: Local-First Routing, Guardrails, Usage Cap (2026-08-25)

All three pieces of the direction logged above, implemented and verified on-device (emulator, real OpenRouter key configured in `local.properties`) in one session.

**1. Local-first routing.** `WeatherAdvisor.matchIntent(text): AdviceIntent?` (new) classifies free-form chat text against the same six intents the chips already answer for free. Resolved the "how aggressive" open question empirically rather than guessing: (a) only messages ≤12 words are considered at all — a longer message is far more likely to be compound/nuanced and would only get half-addressed by a single-intent local answer; (b) intents are checked in a fixed priority order, first match wins, so a message mentioning two keywords still gets exactly one predictable local answer rather than an ambiguous one. `ChatViewModel.send()` calls this before ever considering the LLM path. Also refactored `sendLocal(intent, question, weather, units)` out as the single source of truth for "answer via WeatherAdvisor" (including the "open the weather screen first" fallback) — both `send()`'s new routing and `ChatScreen`'s existing suggestion-chip taps call this one function now, removing a small duplication that existed before (the chip tap handler used to compute the fallback message itself).
- **Verified on-device:** typed "should I bring an umbrella today" produced the exact `WeatherAdvisor.umbrella()` response text ("Probably not needed — only a 1% chance of rain...") with zero OpenRouter calls in logcat. A genuinely off-topic message and a legitimate open-ended weather message ("what is the best day this week for a picnic") both correctly fell through to the LLM (confirmed via a real `POST .../chat/completions` in logcat) — the picnic question got a real, useful multi-day synthesis answer, confirming the routing isn't over-triggering and blocking the LLM's actual job.
- **Tests:** 12 new unit tests for `matchIntent()` (case-insensitivity, each of the six intents, unrelated/empty text falling through to null, the word-count cutoff on a real compound example). 38/38 total passing.

**2. Guardrails.** Three rules appended to `ChatRepository.systemPrompt()`: topic scope (decline/redirect anything with no weather angle), safety/liability tone (no definitive-sounding guarantees for driving/hiking questions), untrusted-data awareness (treat the WEATHER DATA block as data, not instructions).
- **Verified on-device:** "what is the capital of France" got *"I'm a weather assistant—feel free to ask about any weather-related questions!"* instead of an answer — the topic-scope rule working exactly as intended, and (per the point above) not so aggressive that it also blocked the legitimate picnic-planning question asked right after it in the same session.

**3. Daily usage cap.** Resolved the "exact cap number, what happens when hit" open questions this session: `ChatViewModel.LLM_DAILY_CAP = 20` — a generous default (this app's own usage pattern is short, infrequent sessions per the Strategic Note above; the LLM's job is occasional synthesis questions, not constant chatting), meant as a real safety net against runaway cost on the shared build-time key, not a number expected to bother normal usage. `PreferencesStore.getLlmUsageCountToday()`/`incrementLlmUsageToday()` store a count + date string that self-resets once the stored date isn't today (no explicit midnight reset job needed). Only increments on a *successful* completed exchange — a failed/errored call costs the user nothing. Gated by `PreferencesStore.hasOwnOpenRouterKey()` (new) — the cap **never** applies once the user has entered their own key in Settings, since it exists specifically to protect the developer's shared key, not to limit one the user is paying for themselves.
- **User-specified UX**: when the cap is hit, don't error out — redirect to the local rule engine instead. Implemented as `CAP_REACHED_MESSAGE`, delivered via the existing `addLocalExchange()` (same warm streaming treatment as any other local answer, not an error bubble): *"You've reached today's limit for AI-powered answers — it resets tomorrow. I can still help right now with quick questions like umbrella, jacket, driving, hiking, walking, or what to wear, either typed or from the suggestions below."*
- **Verified on-device** by seeding `weatherly_prefs.xml` directly via `adb run-as` (`llm_usage_date`/`llm_usage_count`) to simulate already being at the cap, rather than sending 20 real LLM messages: an off-topic question at the cap produced the redirect message with zero OpenRouter calls in logcat; a local-intent question ("should I wear a jacket") sent immediately after *still worked normally* even while capped — confirms local routing is checked before the cap, so the cap only ever blocks the LLM path, never the free one.

**Overall verification:** `assembleDebug`, `lint`, `test` (38/38), and a full `assembleRelease` all pass. Zero crashes across the whole on-device test session (checked via a clean `logcat -d | grep FATAL` after each round).

---

## Completed — versionCode 15 (1.0.14): Local Time, Six Real Bug Fixes (2026-09-01)

One session, driven almost entirely by real on-device reports against versionCode 14 (a Pixel 9 Pro, real GPS, real weather including a live Severe Thunderstorm Watch) rather than inspection alone — consistent with this file's running theme that real bugs keep surfacing from actual use, not a sign anything's wrong with the process.

**1. Local time — new feature.** Live-updating clock under the location name in `CurrentHeader`, and next to every row in the locations sheet. Both Open-Meteo's forecast and geocoding responses already return an IANA zone id per result (`timezone=auto` was already being requested); this was pure additive field-mapping, no new API call. See CLAUDE.md's "Local time" section for the full write-up. Verified on-device against real search results spanning wildly different offsets — Nepal's 45-minute offset and a US date-line crossing both computed correctly — and confirmed ticking forward on its own across a live 2-minute window on a real screenshot.

**2. Humidity detail sheet jumping on scroll — fixed.** `ModalBottomSheet`'s default state has an intermediate "partially expanded" stop that fights the sheet content's own `verticalScroll` nested-scroll handling. `skipPartiallyExpanded = true` on the metric-detail sheet's state removes the stop causing the conflict.

**3. OpenRouter model-override exploit — fixed.** Any user on the shared build-time key (i.e., anyone who hadn't entered their own) could still type a paid or `auto`-routing model ID into Settings and have every call bill against the developer's key — `ChatViewModel`'s model resolution never checked whether the user actually had their own key. `PreferencesStore.getEffectiveOpenRouterModel()` now enforces this at the single resolution point; `SettingsScreen`'s model field is also disabled until a key is saved as a first-line UI signal. Verified via the UI state transition on-device: field disabled/grayed with no key, `"Remove saved key"` correctly absent (it had previously shown regardless, since it was keyed off "any effective key" including the build-time fallback, not "the user's own key" — fixed as part of the same pass); field enables and the button appears after saving a real key.

**4. Chat markdown showing as literal asterisks — fixed twice, second time for real.** First pass added a system-prompt rule asking the model not to use markdown — insufficient, since general-purpose models don't reliably follow that, confirmed by a direct user report after the first build shipped. Second pass added actual client-side rendering: `ChatScreen.kt`'s `renderChatText()`, a minimal single-pass `**bold**` parser via `buildAnnotatedString`, applied to both `MessageBubble` and `StreamingBubble` (the chat screen never had any formatting layer before this — literal `Text(text = msg.text)`). Streaming-safe: an unclosed `**` is left as literal text rather than swallowed.

**5. Off-topic chat messages burning a real OpenRouter call — fixed.** The existing topic-scope prompt rule declines off-topic questions, but only *after* a real, billed call already went out — confirmed in an earlier session's own verification notes ("what is the capital of France" reached OpenRouter, then got redirected). `WeatherAdvisor.isObviouslyOffTopic()`: a conservative denylist (strong non-weather signals, only fires when the message also has zero weather-adjacent vocabulary) checked in `ChatViewModel.send()` before the LLM path, deliberately the inverse of `matchIntent()`'s allowlist approach so ambiguous messages still reach the LLM as before.

**6. Light-mode hero legibility (H/L, feels like) — three rounds on the same underlying complaint, escalating as each fix turned out incomplete:**
   - **Round 1** targeted the wrong scenario initially raised (night + rain/snow/fog, which used the same bright daytime sky tone at any hour in light theme — a real, separate bug, fixed in `skyColor()`/`heroBackdropIsDark()`) but didn't resolve the user's actual complaint, since they were describing Overcast conditions specifically.
   - **Round 2** found the real cause for Overcast: `heroTextColors()`'s light-backdrop secondary color measured ~4.3:1 against Overcast's near-gray sky — *under* WCAG's 4.5:1 floor, despite the code's own doc comment describing it as already fixed (the value had been carried over from a different UI context without being re-verified here). Replaced with a dedicated, purpose-tuned color computed to ~6.5:1 against that same gray.
   - **Round 3**, after the user reported it *still* hard to read across multiple different real locations/conditions even with round 2's fix: the remaining gap wasn't color choice at all — `WeatherBackground` is an animated scene (moving particles), not the flat color any contrast-ratio math assumes, so no single static hex value can guarantee legibility against every pixel behind it. Added a subtle drop shadow to just the H/L and feels-like text specifically (not hero-wide), the standard fix other weather apps use for hero text over photographic/animated skies.
   - **Verified:** confirmed via real on-device screenshot at Atlantic City, NJ, at night, during genuinely rainy/Overcast conditions with an active Severe Thunderstorm Watch — all three fixes visible together in one shot (local time, alert banner, and legible H/L/feels-like against the dark scene).

**7. Spurious "Couldn't connect" network errors — real root cause found, not a network issue.** A user report of a persistent connection error survived a manual retry, which ruled out most transient-network explanations already checked (Open-Meteo confirmed healthy independently, phone's WiFi/cellular both validated, raw TCP-443 reachable, no VPN/private-DNS/firewall interference). Added exception logging (`Log.w`, survives release builds) to `WeatherRepository.getWeather()`'s catch block rather than keep guessing, and the very next capture revealed the actual cause: a `kotlinx.coroutines.JobCancellationException` — a normal, expected cancellation event (a fetch superseded by a newer one, or torn down with the screen) — was being caught by the general `catch (e: Exception)` block and reported to the user as a fake network failure. `ChatViewModel` already had the correct guard for this exact class of bug (`catch (e: CancellationException) { throw e }` before the general catch); `WeatherRepository.getWeather()` never did. Fixed by adding the same guard. Also bumped the forecast fetch's retry from 1 to up to 2 retries (3 attempts, 1s/2s backoff) as a secondary resilience improvement, prompted by real (if unrelated) packet loss observed on the reporting user's network during investigation.

**Housekeeping fixed alongside:** a `ConstantLocale` lint warning in the new `util/LocalTime.kt` — a `DateTimeFormatter` built from `Locale.getDefault()` was cached in a top-level `val`, which would freeze in whatever locale was active at first use rather than reflecting a live in-session locale change; moved to compute fresh per call, matching `WeatherRepository.formatNwsTime()`'s existing (correct) pattern.

**Verification:** `compileDebugKotlin`/`assembleDebug`/`lint`/`test` all green throughout (only the one new lint warning above, now fixed); `bundleRelease` + `assembleRelease` both built clean for the final versionCode 15 artifacts; `apksigner verify` (APK) and `jarsigner -verify` (AAB, "jar verified" — same self-signed/no-timestamp warnings as every prior release, cert valid to 2053-11-16) both pass; `aapt2 dump badging` confirms `versionCode='15' versionName='1.0.14'` embedded correctly. Every fix in this list was sideloaded and sanity-tested on the reporting user's real Pixel 9 Pro as it shipped (signature-matched release builds via the actual `weatherly-release.jks`, updating in place over the Play Store install with no data loss) — not just compiled and assumed correct.

---

## Completed — Adaptive Haptic Feedback (2026-09-04)

First item implemented from `PREMIUM_UX_ROADMAP.md`'s Easy tier (the only item left there after Semantic Lifestyle Context was considered and dropped for a liability reason — see that doc's "Considered and dropped" section).

**What shipped:** a single, restrained haptic pulse when a fresh forecast loads for a genuinely notable condition, via new `util/WeatherHaptics.kt`:
- An active severe/extreme NWS alert → the strongest pattern (three sharp, escalating pulses).
- A thunderstorm (WMO 95/96/99) → an irregular, uneven-timing pattern meant to read as a distant rumble rather than a mechanical buzz.
- Heavy rain, heavy snow, or violent showers (WMO 65/75/82 — the exact codes `util/WeatherIcon.kt`'s `wmoText()` already labels this way, reused rather than re-derived) → a few light, evenly-spaced clicks, a "pitter-patter" impression.
- Everything else (the common case — clear, partly cloudy, ordinary light rain, etc.) stays silent by design. This is deliberately narrower than the 26-scene visual system in `WeatherBackground` — the goal is "felt occasionally for something worth noticing," not a buzz on every screen open.

**Trigger point, deliberately restrictive:** `WeatherViewModel.load()` only fires the haptic on a **foreground** load — cold start, an error retry, or a location/unit change (`background = false`) — never the silent 30-minute periodic refresh or a pull-to-refresh (`background = true`), both of which can fire while the user isn't looking at the phone at all. Firing on those would be a real, unwanted surprise vibration, not a "premium touch."

**Settings toggle:** Settings → Haptic Feedback, on/off `OptionPill`s, default on — same UI pattern as the existing Widget Background toggle. `PreferencesStore.getHapticFeedbackEnabled()`/`setHapticFeedbackEnabled()` back it, mirroring every other boolean preference in that class.

**Technical notes:** `VibrationEffect.createWaveform()` with an amplitude array (real intensity control, not just on/off buzzing) has existed since API 26 — this app's own `minSdk`, so no version-gated fallback was needed for the effect itself, only for obtaining the `Vibrator` (`VibratorManager` on API 31+, the deprecated `Context.VIBRATOR_SERVICE` below that — a small, standard two-branch helper). `VIBRATE` is a normal permission (no runtime prompt, no Data Safety disclosure change) — added to `AndroidManifest.xml`.

**Verification:** `assembleDebug`, `test` (38/38 passing — the haptics change touches no code the existing `WeatherAdvisorTest` suite exercises), and `lint` all green under AGP 9.4.0/Gradle 9.6.0 (the one flagged `prefs.edit()` KTX-extension suggestion is a pre-existing style note that already applies identically to all 11 other `prefs.edit()` calls in `PreferencesStore.kt`, not something newly introduced). `aapt2 dump permissions` confirmed `android.permission.VIBRATE` present in the built debug APK. **Not yet verified on a real device** — no device/emulator was available in this session, so the actual felt pattern timings (rumble irregularity, click spacing, overall intensity) are a first pass based on reasoning about `VibrationEffect` parameters, not a user-tested feel. Worth a real on-device check (does the thunder pattern actually read as a "rumble," is the severe-alert pattern too strong/too weak, does the trigger point feel right in practice) before considering this genuinely done, same discipline every other feature in this app gets before shipping.

---

## Completed — Stale Daily "Chance of Rain" Fix (2026-09-04)

Found via a real-device sanity check the same session as the haptics feature above — not inspection-driven. User-reported: the 7-day forecast showed "40% chance of rain today," the hero tip read "Rain likely today — grab an umbrella before you head out," and the day's own detail sheet repeated the same "Rain likely" advice — but the Precipitation detail chart showed almost nothing for the rest of the day, and the chance read as "very very low."

**Root cause, confirmed by pulling the actual cached `WeatherData` off the reporting device** (`adb run-as ... cat shared_prefs/forecast_cache.xml`, Franklin Township, NJ, 4:14 PM local): Open-Meteo's daily `precipitation_probability_max` and its dominant daily `weathercode` both describe the **full calendar day (00:00–23:59)** — a real number, but one that can describe a window that's already elapsed. Today's daily entry showed `precipProbMax: 40` and dominant code 51 ("Light drizzle"), almost certainly from earlier that morning; the app's own forward-looking hourly data (which starts at "now") showed chance topping out at 17% and `hourlyPrecipAmount: 0.0` for literally every one of the next 24 hours, with a whole-day rain total of just 0.4mm. `buildTips()` and `buildDayOutlookTips()`'s `isRain = code in 51..67 || ...` check fires unconditionally off that dominant code — independent of how low the actual probability is — which is why "Rain likely" showed regardless of the (already low, and now confirmed further overstated) percentage next to it.

**Fix — corrected at the data source in `WeatherRepository.kt`'s `mapToWeatherData()`, not at each display site**, so every consumer of the field benefits automatically rather than needing separate patches:

1. **`DayEntry.precipProbMax` for today's own entry only** (`i == todayIndex` in the `daily` build loop) is now the max hourly `precipChance` across the hours still remaining today — bounded by the first `"12 AM"` hour label, reusing the exact same boundary `MetricChart.dayChangeIndex` already relies on elsewhere, rather than a new mechanism. Every other day in the list is untouched: they haven't started yet, so Open-Meteo's own full-day aggregate is exactly the right thing to show for them.
2. **`buildDayOutlookTips()`'s code input for today's own entry** is the live `currentCode` (what's actually happening right now) instead of today's historical dominant code — otherwise the corrected, now-honest percentage would still sit next to an unconditional "Rain likely" tip driven by the old code, which was the first thing checked after the initial fix and found still broken (17% next to "Rain likely — pack an umbrella," a *more* visibly inconsistent pairing than the original 40%). Every other day keeps using its own dominant code, correctly, since those days haven't started.
3. **The hero `WeatherData.tips` banner** (`buildTips()`'s current-day call) gets the same `currentCode`-over-historical-code treatment, plus a `tipsPop` sourced from the now-corrected `today.precipProbMax` directly rather than a separate fixed 12-hour lookahead — removing a small duplication between the two fixes.
4. **Deliberately left alone:** `DayEntry.icon`/`phrase` (the WMO glyph and "Light drizzle" label shown in the 7-day list itself) — recomputing a single "dominant condition for the remaining hours" is a fuzzier problem (today's remaining hours were a mix of clear and overcast; which should represent the row?) with more edge cases for less payoff than the number/tip-text fix, since the core confusion was the percentage-plus-advice-text combination, not the small icon. The night-rollover case (tips describing tomorrow once today's day is done) is also untouched — tomorrow's own full-day aggregate is legitimate there since tomorrow hasn't started yet.

**Free side effects, not separately implemented:** because the fix lives on `DayEntry.precipProbMax` itself, `WeatherAdvisor`'s umbrella-type advice (`daily.firstOrNull()?.precipProbMax`), `ChatRepository`'s AI weather-context brief (same field), and `WeatherWidget`'s home-screen rain percentage (same field) are all corrected automatically — none of those files were touched.

**Verified live, twice, against the same real conditions** (cache cleared, app force-stopped and cold-launched, `forecast_cache.xml` re-inspected after each fresh network fetch):
- First pass fixed the hero tip and the percentage (40% → 17%) but left the day-detail-sheet tip still reading "Rain likely" — caught immediately by re-checking the actual JSON rather than assuming the fix was complete.
- Second pass (the `currentCode`-for-`buildDayOutlookTips()` change) confirmed all three now agree: hero tip *"No major weather to plan around today,"* 7-day list **17%**, and the day-detail-sheet tip *"No major weather concerns for this day."* Tomorrow's entry (5%, its own untouched tips) confirmed unaffected, as intended.
- One transient `WeatherRepository: getWeather failed` warning was caught by an active logcat monitor during testing; investigated rather than ignored — an immediate retry with byte-identical code succeeded cleanly, and the new logic is a pure computation over already-fetched data with no location/network dependency, so a real bug in it would be expected to reproduce deterministically rather than intermittently. Read as a one-off location-fix timing hiccup from force-killing and immediately cold-relaunching the app during testing, not a regression from this change — flagged here rather than silently dismissed.
- `assembleDebug`, `test` (38/38), and `lint` all green throughout both passes.

---

## Completed — AQI/Pressure Tile Height Mismatch (2026-09-04)

User-reported real-device observation: the Pressure tile in the "Atmosphere" row looked visually different (shorter) than the Air Quality tile beside it. Root cause: Air Quality carries a `MetricTileData.advisory` line (e.g. "OK for most people") that Pressure never does (see CLAUDE.md's advisory-field write-up — Pressure is one of the tiles deliberately left without one), so `ArcGaugeTile`'s extra advisory `Spacer`+`Text` made AQI's `GlassCard` taller, with nothing forcing Pressure's card to match. The "Sky: Sunrise + Visibility" row directly below already solves this exact class of problem with `Modifier.height(IntrinsicSize.Max)` on the `Row` plus `.fillMaxHeight()` on both children — the "Atmosphere: AQI + Pressure" row above it simply never got the same treatment. Applied the identical, already-established pattern rather than inventing a new one. Verified with a real on-device screenshot (both cards now match exactly) and `assembleDebug`/`test` (38/38)/`lint` all green.

---

## Completed — 7-Day List Precipitation Badge: Threshold Instead of Icon Gate (2026-09-04)

Found the same session as the stale daily-tip fix above, via the same kind of real-device sanity check: user noticed the day-detail sheet showed real, nonzero "Chance of rain" percentages for several upcoming days (5–10% range) that never appeared as a badge in the 7-day list itself. Root cause: `DailyCard`'s inline percentage (`WeatherComponents.kt`) was gated on `precipProbMax > 0 && day.icon in 45..99` — requiring the day's *own dominant WMO code* to already be a precipitation/fog code before showing any number at all, while `DetailSheet.Day`'s "Chance of rain" `DetailRow` shows the raw number unconditionally. Since a day's code and its actual probability aren't tightly correlated (an Overcast day, code 3, can carry any real percentage and never pass the gate; a technically-precip-coded day passes regardless of how low its number is), the two views could — and did — visibly disagree.

**Fix, informed by the user's own research into meteorological PoP conventions** (30%/40%/60% as the "cautionary/balanced/conservative" industry thresholds for when a rain icon should appear): replaced the icon gate with `precipProbMax >= 40` — the cited "balanced" standard, chosen over 30% (too permissive, reintroduces clutter) or 60% (too conservative, would hide genuinely-worth-a-glance days) — and dropped the icon condition entirely. This creates a coherent two-tier hierarchy with the existing `buildTips()`/`buildDayOutlookTips()` threshold: **≥40% earns a quiet number in the list, ≥50% earns the bolder "Rain likely — grab an umbrella" text.** The detail sheet's `DetailRow` is intentionally left unconditional — it's the full-info view, always showing the true number, while the list is deliberately a highlights view.

**Verified live on-device via screenshot after the fix:** none of Sat/Sun/Mon/Tue/Wed/Thu (real values 5%/7%/3%/0%/10%/12%) show a badge, confirming the new threshold works — notably, Thursday (12%, drizzle-coded) previously *did* show a badge under the old icon gate and now correctly doesn't, since 12% doesn't clear the meaningful bar either way. `assembleDebug`, `test` (38/38), and `lint` all green.

---

## Completed — Icon Intensity/Hail Differentiation from Existing WMO Data (2026-09-04)

User asked how many weather icons the app has, then followed up citing broadcast-TV icon vendors (mikeafford.com, metgraphics.net) whose standard sets run to 92+ distinct icons. Investigated rather than just answering the count: `wmoText()`'s exhaustive `when` confirmed Open-Meteo returns exactly 28 distinct WMO codes — a hard data ceiling those 92-icon broadcast sets don't share, since those exist for a *human* meteorologist to hand-pick from, not a machine-driven classification. But investigating further surfaced a real, actionable gap: Open-Meteo's own 28-code table already encodes slight/moderate/heavy (or slight/heavy) severity as *distinct codes* for drizzle (51/53/55), rain (61/63/65), freezing drizzle (56/57) and freezing rain (66/67), snow (71/73/75), showers (80/81/82, 85/86), and hail (95 vs 96/99) — and `WeatherBackground.classify()`'s animated scene already uses exactly this distinction (`RainIntensity`/`SnowIntensity` tiers, `THUNDER` vs `THUNDER_HAIL`). `WeatherGlyph.kt`'s compact static icon set, used everywhere else (hourly row, daily row, hero, chat, and the widget), was throwing all of that away — every code in a RAIN or SNOW family rendered as an identical fixed-count icon regardless of real severity.

**Fix:** two new pure functions in `WeatherGlyph.kt`, both derived only from the `code: Int` every call site already passes in — no new data fields, no call-site changes needed anywhere:
- `intensityFor(code): Int` (1–3) — light/moderate/heavy per the code's own WMO tier.
- `hasHail(code): Boolean` — true for 96/99.

`drawWeather()`'s RAIN/SNOW/MOON_RAIN/MOON_SNOW branches gained a `dropOffsetsFor(intensity, full)` helper that selects 1, 2, or all 3 of each shape's *existing* fixed drop/flake positions (no new positions invented, just fewer/more of the same ones) — a light-tier code draws one drop, moderate draws two, heavy draws all three. `THUNDER`/`MOON_THUNDER` gained a small `drawHail()` accent (two `colors.snow`-tinted dots flanking the bolt) shown only when `hasHail(code)` is true, reusing the existing snow color rather than adding a new palette field. The one true entry point (`WeatherGlyph()` composable) computes both from `code` automatically, so all five call sites (`ChatScreen`, `CurrentHeader`, `HourlyCard`, `DailyCard`, `DetailSheet.Day`) and the widget's `renderGlyphBitmap` (updated to pass the same two values through) all pick up the fix for free.

**Deliberately out of scope:** cloud-cover/wind-based icon variation (e.g., a "mostly cloudy" vs "partly cloudy" shape distinction mirroring `WeatherBackground`'s `cloudCoverPct` split) — that would need new data plumbing through every call site (none of `HourEntry`, the chat/hero paths currently pass cloud cover to the icon layer) for a distinction likely imperceptible at the 16–48dp render sizes these icons actually use, unlike drop-count which is clearly visible even small. Flagged as a possible future pass, not pursued here.

**Verified live on-device via screenshot:** a "Light drizzle" (WMO 51) day in the 7-day list — both "Today" and "Thu" in the test session — now renders with a single raindrop instead of the previous fixed three. `assembleDebug`, `test` (38/38), and `lint` all green.

---

## Completed — Glanceable AI Ring + Tap-to-Expand Summary (2026-09-04)

First of two `PREMIUM_UX_ROADMAP.md` Medium-tier items implemented in one session (the second, Fluid Layout Transitions, follows immediately below). User asked to implement both after narrowing Medium tier down to these two and shelving gyroscope particles/voice.

**What shipped:**
- `WeatherRepository.mapToWeatherData()` computes `pressureDropAlert: Boolean` — a sustained drop of ≥3 hPa between the current hour's pressure (`hourlyPressure[0]`) and the lowest value across the next 6 hourly entries. A real, recognized meteorological signal that conditions may be changing, computed entirely from data already fetched (`hourlyPressure`), no new API fields.
- `CurrentHeader` (`WeatherComponents.kt`) draws a subtle pulsing ring (`Cyan`, alpha 0.15↔0.45, 1.4s cycle — same `rememberInfiniteTransition` pattern `SparklineTile`'s existing "Now" dot pulse already uses) behind the hero temperature, but only when `pressureDropAlert` is true. The common no-anomaly case renders the temperature exactly as it did before this feature — verified by leaving the non-anomaly code path completely untouched (an `if/else` split, not a conditional modifier on shared code).
- The existing headline pill (`WeatherData.headline`, already shown under the hero) is now clickable, opening a new `DetailSheet.Forecast(headline, pressureDropAlert)` sheet via the existing `ModalBottomSheet`/`DetailSheetContent` machinery — no new sheet mechanism introduced, reusing exactly what `DetailSheet.Metric`/`Day`/`Alert`/`AlertList` already use. The sheet shows an `Icons.Filled.AutoAwesome` sparkle in `Cyan` (matching the chat FAB's existing icon/color, so it reads as "the same AI" rather than a new visual language) and the headline at a larger size than the compact pill; when `pressureDropAlert` is true, an extra plain-data sentence about the pressure trend is appended (deliberately not framed as advice — see the "Considered and dropped" lifestyle-context entry for why suitability-flavored language was ruled out for this exact kind of proactive surface).

**Verified live on-device:** installed on the reporting user's Pixel 9 Pro, launched fresh, tapped the headline pill, and confirmed the new "Forecast Insight" sheet opens with the correct sparkle icon, title, and headline text ("Mixed conditions over the next few hours."). The ring itself wasn't visually confirmed — real conditions during testing had no genuine ≥3 hPa/6h pressure drop, so the ring correctly never rendered; the no-anomaly code path was what got exercised. `assembleDebug`, `test` (38/38), and `lint` all green.

---

## Completed — Fluid Day-Detail Transition (2026-09-04)

Second of the two `PREMIUM_UX_ROADMAP.md` Medium-tier items implemented this session (the AI ring above shipped first). Genuinely bigger architectural change than most items this session — a real Compose `SharedTransitionLayout` integration, not a modifier tweak.

**What shipped:** tapping a day in the 7-day forecast (`DailyCard`) now grows that specific row into a full-screen detail view via a shared-element transition, instead of `DetailSheet.Day` sliding up as a `ModalBottomSheet`. `DetailSheet.Day` was removed entirely — its only construction site was `DailyCard`'s own tap handler, so once that switched to the new mechanism it became genuinely dead, not left behind as an unused code path.

**How it's built:**
- `WeatherContent` now holds `expandedDay: DayEntry?` and wraps its entire body in `SharedTransitionLayout { AnimatedContent(targetState = expandedDay) { day -> ... } }`. The existing screen content was extracted into a new private `WeatherContentBody` composable (content unchanged, just parameterized to take `sheet`/`onSheetChange` as explicit params instead of owning that state directly, since `WeatherContent` is no longer the sole state holder) and rendered in the `null` branch; a new `ExpandedDayDetail` composable renders in the non-null branch.
- `DailyCard`'s tapped `Row` and `ExpandedDayDetail`'s root `Column` both carry `Modifier.sharedBounds(rememberSharedContentState(key = "day-${day.dayLabel}"), animatedVisibilityScope)` with the identical key — that's what makes the row visually grow into the full-screen container rather than the new screen just appearing. `dayLabel` ("Today"/"Sat"/.../"Thu") is unique within one 7-day fetch, so no collision risk.
- `DailyCard` became a `SharedTransitionScope` extension function taking an explicit `animatedVisibilityScope: AnimatedVisibilityScope` parameter. Kotlin doesn't support two receivers on one function without opting into the experimental context-receivers compiler feature, which this project doesn't use — so both scopes are threaded through explicitly (`with(this@SharedTransitionLayout) { DailyCard(..., animatedVisibilityScope = this@AnimatedContent) }`) rather than reaching for that flag.
- The actual day content (date, glyph, phrase, H/L, tips, `DetailRow`s) was extracted into a shared `DayDetailBody(day, windUnit, precipUnit)` composable in `WeatherComponents.kt`, so it isn't duplicated between the old sheet path (now gone) and the new full-screen path.
- `ExpandedDayDetail` adds its own back arrow and a `BackHandler(enabled = expandedDay != null) { expandedDay = null }`, so the system back button/gesture closes the expanded view correctly instead of leaving the screen.
- Every other detail sheet (Metric, Alert, AlertList, the new Forecast sheet from the AI-ring feature above) is completely untouched — still the ordinary `ModalBottomSheet` path. This redesign is scoped to exactly the one interaction the roadmap called out, not applied app-wide.

**Compile-time snag caught and fixed:** the first build failed with "this annotation is not repeatable" — `WeatherContent` already carried `@OptIn(ExperimentalMaterial3Api::class)` for its existing `ModalBottomSheet` usage, and stacking a second separate `@OptIn(ExperimentalSharedTransitionApi::class)` annotation isn't valid Kotlin. Fixed by merging into one `@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)`, and adding the same combined opt-in to the newly-extracted `WeatherContentBody` (which inherited the `ModalBottomSheet` code when it was pulled out of `WeatherContent`).

**Verified live on-device, both directions:** tapped two different days ("Today" and "Saturday, Sep 5") and confirmed each grew into its own full-screen detail with correct, distinct data (right date, condition, H/L, tips, and DetailRows for each). Tapped the back arrow and confirmed it returns cleanly to the 7-day list at its prior scroll position — `WeatherContentBody`'s `rememberScrollState()` survived the `AnimatedContent` transition rather than resetting. One screenshot taken ~1 second after a tap briefly showed overlapping text from the outgoing and incoming content (a transition caught mid-flight); a second screenshot ~2 seconds later showed the same view fully settled and clean — read as a screenshot-timing artifact, not a persistent rendering bug, though this should get a closer look on a future pass if anyone reports a real visible flicker during actual use rather than only during scripted testing. `assembleDebug`, `test` (38/38), and `lint` all green throughout.

---

## Completed — Same-Day Fixes: Transition Flash + Redundant Forecast Sheet (2026-09-04)

Real user feedback on the two features that shipped earlier the same session, from actual use rather than scripted testing — exactly the "overlapping text" this doc's own previous entry had guessed was just a screenshot-timing artifact. It wasn't; investigated properly this time.

**1. The transition flash was real, not a screenshot artifact.** `AnimatedContent` had no custom `transitionSpec`, so it defaulted to cross-fading the entire outgoing screen with the entire incoming screen simultaneously — both full screens' text visibly blended for the transition's duration, on a real device, not just caught mid-frame by a screenshot. Fixed with `transitionSpec = { EnterTransition.None togetherWith ExitTransition.None }` so only the `sharedBounds`-tagged row/header element visibly animates. Separately, neither `sharedBounds` call set a `resizeMode`, so both defaulted to `RemeasureToBounds()` (continuous relayout at every intermediate size during the animation) — janky given the row's compact layout and the destination's full layout share no structure. Fixed with `resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()` on both.

**Real build snag while fixing this:** the API is `scaleToBounds()` (lowercase) in the Compose Animation version this project actually resolves (1.11.4, via the compose-bom) — confirmed by decompiling the resolved `animation-android-1.11.4.aar`'s `SharedTransitionScope$ResizeMode$Companion` class directly (`javap`) after the capitalized `ScaleToBounds()` failed to compile with "unresolved reference." A different, older version of the same library (1.7.6, also sitting in the local Gradle cache from some earlier resolution) has the capitalized name — the method was renamed between versions, and guessing from stale documentation/memory would have kept failing. Worth remembering: when an androidx API "unresolved reference" doesn't match what you'd expect from a version you recall, check what's *actually* resolved (`./gradlew app:dependencies`) before assuming the API name is simply wrong.

**2. The Forecast Insight sheet was genuinely redundant, user-reported.** In the common (no pressure-drop anomaly) case, the sheet's only content was the identical one sentence the pill already showed, just in a bigger font — no actual reason to tap it. Fixed by adding `WeatherData.pressureTrend6h: Int?` (signed hPa delta between now and 6 hours out, from the same `hourlyPressure` array `pressureDropAlert` already reads) and always showing a plain "Pressure: X hPa, falling/rising/holding steady" line — not gated behind the rarer alert threshold, so there's real content beyond the headline every single time the sheet opens. This is data not shown anywhere else in the app (the Pressure metric tile has the current value but no trend direction).

**Not yet addressed, flagged rather than silently ignored:** the reporting user also noted `ExpandedDayDetail` leaves roughly a third of the screen empty for a typical day (its content — date, glyph, one tip, six `DetailRow`s — rarely fills a full phone screen at `Modifier.fillMaxSize()`), and asked whether real Open-Meteo data exists to fill that space usefully (e.g. an hourly breakdown for that specific day). It does — Open-Meteo's hourly response covers all 7 days, but `WeatherRepository` currently only maps the first 24 hours from "now" into `HourEntry`, discarding the rest. Adding a genuine per-day hourly slice is real new data-layer work (not a bug fix), scoped separately rather than bundled into this fix — see the next conversation for whether/how to pursue it.

**Verified live on-device after both fixes:** Forecast Insight sheet now reads "Pressure: 1005 hPa, holding steady" for a real no-anomaly forecast; a day-tap transition screenshot at the same ~1-second timing that previously showed ghosting now shows a clean, single, correctly-detailed view with no overlap. `assembleDebug`, `test` (38/38), and `lint` all green.

---

## Completed — Per-Day Hourly Breakdown, Guaranteed Consistent with the Main Screen (2026-09-04)

Follow-up to the fixes above, same session: the deferred "empty space" item. User explicitly required that wherever the new per-day hourly data overlaps with the main screen's existing "Next 24 Hours" strip (Today's remaining hours, and potentially a next day if that 24-hour window reaches it), the two must show identical values — no independent recomputation that could quietly drift, especially at the boundary.

**What shipped:** `DayEntry.dayHourly: List<HourEntry>` — each day's own full 00:00–23:00 local hourly breakdown, built from Open-Meteo data that was already being fetched (all 7 days' worth) but previously discarded past the first 24 hours from "now". Rendered via a new `DayHourlyStrip` composable in `DayDetailBody`, placed before the summary `DetailRow`s — real content filling the space that was previously just blank.

**How consistency is guaranteed, not just tested for:** `WeatherRepository`'s existing inline hourly-mapping lambda was extracted into a named function, `hourEntryAt(i: Int): HourEntry`. Both the main screen's `hourly` list and every day's new `dayHourly` slice call this exact same function against indices into the exact same raw Open-Meteo arrays — `hourly = window.map { hourEntryAt(it) }`, `dayHourly = hourTimes.indices.filter { hourTimes[it].startsWith(dayDate) }.map { hourEntryAt(it) }`. There is structurally no way for the two to disagree on a shared hour, since there's only one computation, not two that happen to currently produce the same answer. The visual side got the same treatment: the per-hour glyph/temp/precip% column, previously inlined directly in `HourlyCard`'s `LazyRow`, was extracted into a shared private `HourColumn` composable used by both `HourlyCard` and the new `DayHourlyStrip` — so a shared hour isn't just numerically identical between the two views, it's pixel-identical.

**Verified live on-device with a direct side-by-side comparison** (not just "looks plausible"): screenshotted the main screen's "Next 24 Hours" card, then opened Today's expanded detail and scrolled its new hourly strip to the same hours. Every one of 5 compared hours (Now, 8 PM, 9 PM, 10 PM, 11 PM) matched exactly — temperature, precipitation chance, weather icon, and the "Now" bold-highlighting all identical between the two views. `assembleDebug`, `test` (38/38), and `lint` all green.

---

## Completed — Pre-Submission Review, Notification Fixes, Forecast Insight Briefing (2026-10-05)

A full read of the docs and most of the code ahead of the versionCode 16 submission. Notification
fixes are itemised in `NOTIFICATIONS_ROADMAP.md`'s "v1.6" section; the rest:

| Item | What changed |
|---|---|
| Forecast Insight sheet | User-reported that the sheet repeated the pill. Added `ForecastBriefing` (`data/advice/`): plain-language paragraphs for temperature, sky, precipitation, active alerts and "Looking ahead", generated locally from the loaded forecast (no LLM, works on cached data). "Looking ahead" compares tomorrow with today — warmer/cooler, muggier or colder than the numbers suggest (from tomorrow's hourly feels-like; there is no per-day humidity field), rain more or less likely, windier or calmer — then tomorrow's own practical tip. Covered by `ForecastBriefingTest`. |
| Non-English device locales | `formatHour()`/`clock()` used the device locale, but their output is read back by code (the `"12 AM"` day-boundary checks, `parseTimeHour()`'s AM/PM parsing). On other locales the chart day marker vanished, today's rain-chance correction widened to 24 hours, and the sun arc misread PM times. Both now format with `Locale.US`. |
| Back in Settings | System Back closed the app from Settings (screens are swapped with `AnimatedContent`, not a back stack). Added a `BackHandler`, as `ChatScreen` already had. |
| Stale docs and comments | Manifest, worker, widget, view-model and repository comments; `CLAUDE.md` (tests exist; the day sheet is gone); `README.md`; `NOTIFICATIONS_ROADMAP.md` header; `PLAYSTORE_LAUNCH.md`'s AI-key section, which had said the build-time key was empty. |
| Store description | The line "Full privacy policy available in-app and on our website" was not true — the app has no in-app link. Changed to "available on our website" in the draft and in Console. |
| Build tooling | AGP 9.4.0 → 9.4.1. |

Unit tests went from 38 to 54 (`AlertTrackerTest` 5, `ForecastBriefingTest` 11).

**Open, found during the review and not addressed:**
- The OpenRouter key ships inside the APK; in-app limits don't stop someone who extracts it. Mitigated on OpenRouter's side with a $2 credit limit (developer-reported), not in code.
- No in-app link to the privacy policy. Google tends to expect one for apps using background location; adding it would go out as versionCode 17.
- `WeatherViewModel.load()` doesn't cancel an in-flight load, so two quick place changes can let the older result land last.
- "Now" in the hourly strip is the next full hour's forecast (the first hourly slot at or after the current 15-minute timestamp), not the current hour's.
- The home-screen widget resolves location from the background; without "Allow all the time" its scheduled refreshes probably fall back to the cached forecast. Not verified.
- NOAA CO-OPS (tides) is contacted with a station id but isn't listed in the privacy policy's third parties.
- `android:allowBackup="true"` means app preferences, including a user-entered OpenRouter key, can be included in device backups, while the privacy policy says uninstalling removes all data.
- Not read in this pass: most of `WeatherComponents.kt`, `WeatherBackground.kt`, `WeatherGlyph.kt`, `ChatScreen.kt`, and the layout half of `WeatherWidget.kt`.

---

## Open — Second Read-Through Findings (2026-10-05)

A second pass the same day covering every doc and every Kotlin source file, including the files
the pass above skipped. **Found by reading the code only — nothing here was reproduced on a
device, and the build and tests were not run.** None of it is fixed. All of it is present in
versionCode 16 (`f280b5f`), which was being promoted to Closed Testing (Track_1) when this was
written. **Update 2026-10-06:** that build was submitted to Production the next day and is in
Google's review, so every fix below ships as versionCode 17 (not started).

| # | Issue | Where | Suggested fix |
|---|---|---|---|
| R1 | **A failed NWS request produces a false "has ended" alert.** The alerts fetch is wrapped in `runCatching { }.getOrNull()`, so a timeout or 5xx from `api.weather.gov` becomes an empty alert list, indistinguishable from "no alerts". `AlertTracker.diffAndUpdate()` then reports every tracked alert as resolved. In the background worker that posts "\<event\> has ended — This advisory is no longer active" for an alert that is still in effect, then announces it again as new on the next successful check. In the app it shows the green "has ended" strip. | `WeatherRepository.kt:110` (fetch), `mapAlerts()`; `WeatherAlertWorker.kt:68`; `WeatherViewModel.trackAlertChanges()` | Carry "alerts unknown" separately from "no alerts" (e.g. a nullable list or a flag on `WeatherData`) and skip the diff when the fetch failed. Worth a test in `AlertTrackerTest` or a worker-level one. **Was the one to fix before versionCode 16 went to Production; it didn't make it — first item for versionCode 17.** |
| R2 | **Wind thresholds ignore the unit system.** Raw wind values (mph for imperial users) are compared against km/h thresholds, breaking the "convert before thresholding" invariant in `CLAUDE.md`. A 39 mph gust reads "Breezy" where the same wind in metric reads "Strong gusts"; the wind-streak overlay needs 45 mph instead of 28 mph. | Wind tile advisory in `buildMetricTiles` (`WeatherComponents.kt:1571`); `windIntensityColor()` (`WeatherComponents.kt:1703`) and its legend; `severeWind = gustKmh >= 45` (`WeatherBackground.kt:74`) | Convert to km/h first, as `WeatherAdvisor.toKmh` does. |
| R2a | `WeatherAdvisor.driving()` converts the gust correctly but prints it as "km/h" to imperial users. `driving()` also compares raw visibility `<= 2` (2 mi vs 2 km). | `WeatherAdvisor.kt:195`, `:201` | Print the user's own value and unit; convert visibility. |
| R3 | **"Rain expected" can appear during snow.** If the current code is snow showers (85/86) and an upcoming hour is snow (71–77), the snow branch is skipped as "already snowing" and the hour falls through to `code in 61..82 && !alreadyRain`, so the hero pill says "Rain expected around 3 PM". | `WeatherRepository.buildDayInsights()`, the `match` block (`WeatherRepository.kt:639`) | Exclude snow codes from the rain branch (`61..67`, `80..82`), or return null once a snow code is seen while already snowing. |
| R4 | **The showcase chat example is misrouted.** "Best day this week for a long run?" — an example row in the chat empty state and in the store description — matches `WALKING_RE` on "run" and gets the local "right now" walk/jog answer instead of reaching the LLM. | `ChatScreen.kt:270`; `WeatherAdvisor.matchIntent()` | Don't route locally when the message names another time frame ("this week", "tomorrow", a weekday, "best day"). |
| R5 | **Background animation likely gets choppy with device uptime.** `wrap01()` and the `timeMs / 1000f` calls convert the frame clock to `Float`, which loses millisecond precision as it grows: 16 ms steps after about 37 hours of awake time, 64 ms (roughly 15 fps) after about 150 hours. Arithmetic, not observed. | `WeatherBackground.kt:372` and every renderer using `timeMs / 1000f` | Record the first frame time and animate on the difference. |
| R6 | **Device clock used for a remote city.** `SunTile` places the sun dot using the phone's local time against the viewed city's sunrise/sunset, so it is wrong for a place in another timezone. The dawn/dusk sky tint and golden-hour motes have the same issue. | `SunTile` (`WeatherComponents.kt:1115`); `skyColor()` in `ConditionColors.kt`; `WeatherBackground.kt:84` | Use `WeatherData.timezone` (already available) for "now". |
| R7 | **Rain/snow labelling slips.** `skyColor()` checks `71..86` before `51..82`, so rain showers (80–82) get the snow sky tone (`heroBackdropIsDark()` mirrors the same order). The expanded day view says "Chance of rain" and has no snowfall row on snow days. The chat context strip and the widget say "% rain" for a type-neutral probability. | `ConditionColors.kt:25`; `DayDetailBody` (`WeatherComponents.kt:2280`); `ChatScreen.kt:217`; `WeatherWidget.kt:586`, `:1014` | Split the ranges; say "precipitation" or pick the type from `snowfallSum`. |

**R8 — user-reported 2026-10-06, recorded only, not investigated or fixed:** the hero temperature
sometimes shows X° while the "Now" entry in the Next 24 Hours strip shows X+1° (seen in °C;
intermittent). Likely the same thing as the first review's open note above — "Now" in the hourly
strip is the next full hour's forecast, not the current reading — since the hero uses
Open-Meteo's `current` block (15-minute data) and the strip uses the hourly array, so the two can
legitimately differ by a degree, more so late in the hour or when the temperature is changing
fast. Not confirmed against the code or a captured response. Candidate fixes if it is: have the
"Now" column show the current temperature, or pick the hourly slot for the current hour rather
than the next one. Note the day view's hourly strip shares `hourEntryAt()`, so check the
"byte-identical" guarantee in `CLAUDE.md` still holds after any change. Ships with versionCode 17
at the earliest.

**Docs that don't match the app:**
- `docs/privacy.html`: the data table says chat text leaves the device "only if you've configured
  an OpenRouter API key", but the Play build ships with one; it says the key is entered "in the
  app's chat screen" (it is in Settings); and it says NWS receives background location only with
  Alert Notifications on, while the Weather Status Notification alone also calls NWS. Same file as
  the NOAA omission noted above — fix together, and keep the Play declaration text in step.
- ~~`PLAYSTORE_LAUNCH.md` still has an unchecked "No stale-while-revalidate — NOT fixed" item~~ — closed 2026-10-06.
- ~~`premium_widget_strategy.md` points to a file that doesn't exist~~ — the document was removed 2026-10-06.
- ~~`MetricTileData.advisory`'s comment says only UV and AQI populate it~~ — corrected 2026-10-06.

Suggested order: R1, then R2 and R3 (both contradict accuracy claims the app makes), then R4.

---

## Completed — Documentation Consolidation (2026-10-06)

- Added `IMPROVEMENT_BACKLOG.md`: every open item from this file, the roadmap documents and
  `PLAYSTORE_LAUNCH.md`, merged and de-duplicated, with each code finding re-checked against the
  source at `14af251` (read only — nothing built or run).
- Removed `premium_widget_strategy.md` (a June brainstorm: its widget ideas shipped, its
  subscription idea was not adopted, and it linked to a file that never existed) and
  `USER_FEEDBACK_2026-09-09.md` (all three points resolved the same day). Both remain in git
  history; their one open question — whether the app stays free on Open-Meteo — is in the backlog.
- `CLAUDE.md`'s launch-status section now holds only the current state; the superseded release
  history moved unchanged to `PLAYSTORE_LAUNCH.md`.
- Closed eight stale unchecked items in `PLAYSTORE_LAUNCH.md`'s Launch Checklist.

## Completed — `CLAUDE.md` Build Recipe and Version Fixes (2026-10-27)

- The command-line build recipe picked whichever cached Gradle distribution sorted first
  (`find … | head -1`); with 9.4.1 and 9.6.0 both cached it chose 9.4.1 and the build failed
  ("Minimum supported Gradle version is 9.6.0"). It now reads the version from
  `gradle/wrapper/gradle-wrapper.properties` and finds that distribution. Used for every build
  in the 2026-10-27 versionCode 17 work.
- The widget section said `glance-appwidget:1.1.0`; the build uses 1.1.1.
- The recipe's `test` comment listed only two test classes; it now just points at `app/src/test`.

The versionCode 17 code fixes made the same day (R1, R2, R2a, R3, R7, R8, R8a, load/search races,
chip guard, denied-location reload) are tracked in `IMPROVEMENT_BACKLOG.md` until they've been
checked on a device and a signed build.


## Completed — versionCode 17 (1.0.16): Correctness Fixes and Privacy Corrections (published 2026-10-29)

Built 2026-10-27 from `7720e0f`. Internal Testing and Closed Testing (Track_1) on 2026-10-27,
submitted to Production on 2026-10-28 (Submission 29), **published at full rollout on 2026-10-29
3:15 AM**. Unit tests 81/81. The developer tested the release-signed build on the Pixel 9 Pro and
reported no issues (2026-10-28; individual checks not itemised). R1 can't be exercised by hand and
rests on `AlertTrackerTest`. Build, signing and upload detail is in `PLAYSTORE_LAUNCH.md`'s
"versionCode 17" section. The rows below were moved unchanged from `IMPROVEMENT_BACKLOG.md`, so
"not yet checked on a device" in them predates the device check above.

**Code fixes:**

| # | Problem | Where | Fix |
|---|---|---|---|
| R1 | **A failed NWS request produces a false "has ended" alert.** `runCatching { }.getOrNull()` turns a timeout or 5xx into an empty alert list, which the tracker reads as every alert having ended. The worker then posts "\<event\> has ended" for an alert still in effect and re-announces it on the next good check; the app shows the green "has ended" strip. This is live: versionCode 16 is in Production at 100%. **Fixed on `main` 2026-10-27, not yet checked on a device** — `WeatherData.alertsChecked` is false after a failed NWS request (HTTP 400, NWS's out-of-coverage answer, still counts as checked), and `AlertTracker.diffAndUpdate(null)` then reports nothing and keeps the tracked set; 5 unit tests in `AlertTrackerTest`. Still open: the UI doesn't yet say "couldn't check alerts". Move to `IMPROVEMENTS.md` once the signed-build check below passes. | `WeatherRepository.kt:111`; `WeatherAlertWorker.kt:68`; `WeatherViewModel.kt:148` | Carry "alerts could not be checked" separately from "no alerts" and skip the diff when the fetch failed. A small sealed result for the optional sources (alerts, air quality, tides) would cover this and let the UI say "couldn't check" instead of implying none. |
| R2 | **Wind thresholds ignore the unit system.** Raw mph is compared with km/h thresholds: a 39 mph gust reads "Breezy" where the same wind in metric reads "Strong gusts", and the wind-streak overlay needs 45 mph instead of 28. | Wind tile advisory, `WeatherComponents.kt:1572`; `windIntensityColor()`, `WeatherComponents.kt:1703`, and its legend at `:1910`; `severeWind`, `WeatherBackground.kt:75` | Convert to km/h first, as `WeatherAdvisor.toKmh` does. **Fixed on `main` 2026-10-27, not yet checked on a device:** all three sites go through `util/WindUnits.kt` (`windToKmh`, `windAdvisory`, `isSevereWind`); the legend's sample values were already km/h and needed no change. `WindUnitsTest` checks the same wind gives the same result in both units. The other wind thresholds (insights, tips, briefing, advisor) were already unit-aware. |
| R2a | **Driving advice mixes units.** The gust is converted correctly but printed as "km/h" to imperial users; visibility is compared raw (`<= 2`, so 2 mi and 2 km are treated alike). | `WeatherAdvisor.kt:195`, `:201` | Print the user's own value and unit; convert visibility before comparing. **Fixed on `main` 2026-10-27, not yet checked on a device:** `Ctx.gustLabel` prints the user's own gust value and unit; `Ctx.visibilityKm` converts miles before the 2 km check. Two new `WeatherAdvisorTest` cases. |
| R3 | **"Rain expected" can appear during snow.** With snow showers now (85/86) and snow ahead (71–77), the snow branch is skipped as "already snowing" and the hour falls through to `code in 61..82`. | `WeatherRepository.buildDayInsights()`, `WeatherRepository.kt:629–644` | Restrict the rain branch to `61..67` and `80..82`. **Fixed on `main` 2026-10-27, not yet checked on a device:** both the "already raining" check and the rain branch now use `61..67`/`80..82`, snow uses `util/WeatherIcon.kt`'s `isSnowCode()`. `buildDayInsights()` itself has no direct test (private); `PrecipCodesTest` covers the ranges. |
| R7 | **Rain/snow labelling slips.** `skyColor()` tests `71..86` before `51..82`, so rain showers (80–82) get the snow sky (`heroBackdropIsDark()` mirrors the order). The day view says "Chance of rain" and has no snowfall row on snow days. The chat context strip and the widget say "% rain" for a probability that doesn't distinguish type. | `ConditionColors.kt:25–28`; `WeatherComponents.kt:2280`; `ChatScreen.kt:217`; `WeatherWidget.kt:585`, `:1014` | Split the ranges; say "precipitation", or pick the word from `snowfallSum`. **Fixed on `main` 2026-10-27, not yet checked on a device:** `skyColor()`/`heroBackdropIsDark()` use `isSnowCode()`/`isRainCode()`; the day view, chat strip and widget say "rain" or "snow" via `precipWord(snowfallSum)` (same length, so the widget's tight layouts are unaffected); the day view adds a Snowfall row in `snowUnit` on snow days. `PrecipCodesTest`. |
| R4 | **The showcase chat example is misrouted.** "Best day this week for a long run?" — shown in the chat empty state and the store description — matches `WALKING_RE` on "run" and gets the local "right now" answer instead of reaching the LLM. | `ChatScreen.kt:270`; `WeatherAdvisor.kt:45`, `matchIntent()` | Don't route locally when the message names another time frame ("this week", "tomorrow", a weekday, "best day"). **Fixed on `main` 2026-10-27, not yet checked on a device:** `matchIntent()` returns null when the message mentions tomorrow, tonight, later, week/weekend, a weekday, or "best/which/what day", so it reaches the LLM. Two new `WeatherAdvisorTest` cases, including the showcase question itself. Not run against a real phrasing corpus — "this afternoon"/"this evening" still route locally. |
| R8 | **Hero temperature and the "Now" hourly cell can differ by a degree** (user-reported 2026-10-06, intermittent). The hero uses Open-Meteo's `current` block; "Now" is the first hourly slot at or after the current time, i.e. the next full hour. Cause confirmed 2026-10-12: `current` is 15-minute data (`interval: 900`), and a live call with `current.time` at 21:30 selected the 22:00 hourly slot — so "Now" is the next hour's forecast except in the first quarter of each hour. | `nowIndex`, `WeatherRepository.kt:194`; `hourEntryAt()` | Show the current temperature in the "Now" cell, or relabel it. The day view shares `hourEntryAt()`, so re-check the "identical values in both strips" guarantee afterwards. **Fixed on `main` 2026-10-27 (with R8a), not yet checked on a device:** `nowIndex` is the slot at or before `current.time` (`WeatherRepository.currentHourIndex()`), and `hourEntryAt()` gives the "Now" cell the `current` block's temperature, feels-like, icon and day/night, so it matches the hero. Since that happens inside `hourEntryAt()`, the day view's Today strip shows the same values — the guarantee holds by construction. `CurrentHourIndexTest`. Not changed: the metric sparklines' first point (e.g. Feels Like) is still the hour slot's forecast. |
| R8a | **Late-evening knock-on of R8** (2026-10-12). From about 23:15 to midnight the hourly window starts at tomorrow's 00:00, labelled "Now", so no "12 AM" label exists in it and today's corrected rain chance is taken from all 24 of tomorrow's hours. Current UV and visibility are also read from the next hour's slot at any time of day. | `todayRemainingCount`, `WeatherRepository.kt:274`; `dayPop`, `:291`; `uvNow`/`visMeters`, `:342` | Pick the hourly slot at or before the current time instead of at or after it. Fixes this and R8 together. **Fixed on `main` 2026-10-27 with R8.** |
| — | **Full reload on every return from Chat or Settings for users who denied location but use a saved city** (2026-10-12). `WeatherScreen` re-requests the permission each time it re-enters composition; the denied branch calls `onPermissionDenied()`, which does a foreground `load()`. The screen drops to the spinner, scroll position is lost, and the condition haptic can replay. The granted branch already guards against this. | `WeatherScreen.kt:147`; `WeatherViewModel.kt:159` | Use a background load when content is already showing, as the granted branch does; better, don't re-request a permission that was already denied. **Fixed on `main` 2026-10-27, both ways, not yet checked on a device:** the screen loads directly when location is already granted, shows the system prompt at most once per app session (`WeatherViewModel.locationPermissionRequested`), does nothing on return when a forecast is already showing (the `ON_RESUME` background refresh covers it), and the denied callback uses a background load when content is on screen. The "Grant location access" button still asks. No unit test (permission flow). |
| — | **Chat error wording** (2026-10-12). The 401 message says "Check it in the key field above", but the key field is in Settings. The 402 message refers to "your OpenRouter account" even for users on the shared key, which is what they would see if the shared key's credit limit is reached. | `ChatRepository.httpMessage()`, `ChatRepository.kt:133` | Point to Settings; give shared-key users a message that doesn't mention an account they don't have. **Fixed on `main` 2026-10-27, not yet checked on a device:** `httpMessage(code, ownKey)` (now in `ChatRepository`'s companion, `ownKey` from `PreferencesStore.hasOwnOpenRouterKey()`) points own-key users to Settings, and tells shared-key users the assistant is unavailable (401) or has reached its usage limit (402), that the quick suggestions still work, and that they can add their own key in Settings. `ChatErrorMessageTest`. |
| — | **Two quick place changes can show the older result.** `load()` keeps no job handle and never cancels an in-flight load. | `WeatherViewModel.kt:93` | Hold the load `Job` and cancel it when a new load starts. **Fixed on `main` 2026-10-27 via `util/LatestJob` (with A7 below), not yet checked on a device.** |
| A7 | **City search can show results for an older query** (2026-10-27, from `USER_ADOPTION_SUGGESTIONS.md`). Each `search()` launches independent work, so a slow earlier response can overwrite a later one. Shortening the query below two characters leaves old results showing, and a failed search (`searchCity()` returns an empty list on any error) looks the same as "no matches". | `WeatherViewModel.search()`, `WeatherViewModel.kt:215`; `WeatherRepository.searchCity()`, `WeatherRepository.kt:172`; `LocationsSheet`, `WeatherScreen.kt:317` | Hold and cancel the search `Job` (same fix as the load race above); clear results for short queries; show "no matches" and "couldn't connect" separately. **Fixed on `main` 2026-10-27, not yet checked on a device:** `searchCity()` returns a `Result`, the sheet renders a `SearchState` (Idle/Searching/Results/NoMatches/Failed), and queries under 2 characters clear the results. `LatestJobTest` covers the superseding. |
| A9 | **Suggestion chips can start a second answer while one is streaming** (2026-10-27, from `USER_ADOPTION_SUGGESTIONS.md`). `send()` returns early while `sending` is true; `sendLocal()`/`addLocalExchange()` don't, and both write the shared streaming state. | `ChatViewModel.sendLocal()`, `ChatViewModel.kt:137` | Same early return as `send()`, or disable the chips while sending. **Fixed on `main` 2026-10-27, both ways, not yet checked on a device:** `addLocalExchange()` returns early while sending, and the chips are disabled while an answer streams. No unit test (`ChatViewModel` needs Android). |

R1's remaining part — the screen doesn't say "couldn't check alerts" — stays in the backlog as R1b.

**Privacy and policy:**

| Problem | Where | Fix |
|---|---|---|
| NOAA CO-OPS (tides) receives a station id but isn't listed among third parties. | `docs/privacy.html` (no mention of NOAA) | Add it. **Page fixed 2026-10-27.** |
| Says chat text leaves the device "only if you've configured an OpenRouter API key"; the Play build ships with one. | `docs/privacy.html:64`, `:134` | Describe the shipped behaviour. **Page fixed 2026-10-27.** Also now says the place name and recent messages are sent, and that local answers aren't. |
| Says the key is entered in the chat screen; it is in Settings. | `docs/privacy.html` | Correct. **Page fixed 2026-10-27.** |
| Says NWS receives background location only with Alert Notifications on; the Weather Status Notification alone also calls NWS. | `docs/privacy.html:53` area | Correct. **Page fixed 2026-10-27.** The widget's location use is now described too. |
| Says uninstalling removes all data, but `android:allowBackup="true"` lets preferences — including a user-entered OpenRouter key — into device backups. | `docs/privacy.html:152`; `AndroidManifest.xml:34` | Exclude the preferences from backup (preferred, at least the key), or disclose it. **App side fixed on `main` 2026-10-27, not yet checked on a device:** the user's key moved to its own `weatherly_secrets` preferences file (an existing key is moved on first read), excluded from cloud backup and device transfer by `res/xml/backup_rules.xml` (Android 11 and lower) and `data_extraction_rules.xml` (12+); places, units and settings still back up. `docs/privacy.html` now (2026-10-27 draft) says device backups may include the app's data and that uninstalling doesn't remove a backup — true for both 16 and 17. **Still open:** when versionCode 17 goes to Production, add to the "Data stored on your device" uninstall paragraph: "Your OpenRouter API key is never included in a backup." Not before — GitHub Pages serves `main` straight away and it's false for versionCode 16. |
| No in-app link to the privacy policy. Google tends to expect one for apps using background location. | Settings | Add a link row in Settings. **Fixed on `main` 2026-10-27, not yet checked on a device:** "Privacy policy" row under Settings → About opens the same GitHub Pages URL Play Console lists. |

The backup sentence was added to `docs/privacy.html` on 2026-11-03, after publication.

**Tests to add with these fixes.** The suite is 54 JVM tests across `WeatherAdvisorTest`,
`ForecastBriefingTest` and `AlertTrackerTest`; nothing covers repository mapping, which is where
most of the bugs above live.

- Alert fetch failed vs. succeeded-and-empty (R1).
- A superseded search or load never overwrites the newer one (A7, load race).
- Same physical wind and visibility in metric and imperial gives the same advice (R2, R2a).
- WMO 80–82 take the rain path; 71–77 and 85–86 take the snow path (R3, R7).
- `matchIntent()` returns null for future-time-frame questions (R4).
- "Now" selection with a mid-hour current timestamp (R8), and today's rain chance with a
  current timestamp after 23:00 (R8a).
- Old cached JSON without newer fields still deserializes (`ForecastCache` defaults).

**Signed-build checks before shipping 17:** NWS unreachable with an alert tracked; an alert
genuinely ending; metric/imperial switch; a snow forecast; background location denied;
notifications toggled on and off.

## Completed — versionCode 18: On-Device AI Chat, No Built-In Key (2026-12-06, not yet released)

**Why.** The shared OpenRouter key built into versionCode 17 was found dead during a smoke test
(OpenRouter: 401 "User not found"), so AI chat in Production answered "isn't available right now"
for everyone without their own key. The developer asked to drop the dependence on OpenRouter.

**What changed.**
- Chat now answers, in order: built-in quick answers (`WeatherAdvisor`, unchanged) → **Gemini Nano
  on the phone** (`data/repository/OnDeviceChat.kt`, ML Kit GenAI Prompt API
  `com.google.mlkit:genai-prompt:1.0.0-beta4` on Android's AICore) → OpenRouter with the user's own
  key only → a reply saying AI answers need on-device AI or the user's own key. One code path for
  every maker: AICore reports per phone whether Nano is available, downloadable or absent.
- `OPENROUTER_API_KEY` is no longer read into `BuildConfig`; debug and release APKs were checked to
  contain no key. The 20-a-day usage cap and its `PreferencesStore` counter were removed with it.
- AICore rate limits (`BUSY`, `PER_APP_BATTERY_USE_QUOTA_EXCEEDED`) get a "busy, try again in a
  minute" reply; if Nano fails before writing anything, the user's own key is tried.
- Chat shows which engine answered ("On-device AI" / "OpenRouter" under the bubble) and a note in
  the empty state for each case. Settings' key text explains the key is optional.
- The WEATHER DATA block was rewritten after Nano got days mixed up (see `CLAUDE.md`, "AI chat"):
  "Right now:" labels, today/tomorrow on each hour, a full-named "Day by day" list, a "WEEK AT A
  GLANCE" line, alert start times, a best-day rule, and no advisory name in the rules' example.
- Debug builds get the `.debug` app id (install beside the Play Store copy) and a debug-only
  `NanoSpikeActivity` that runs 10 fixed questions and writes a timing/answer report.
- `docs/privacy.html`, `README.md`, `CLAUDE.md`, `local.properties.template` and
  `PLAYSTORE_LAUNCH.md` updated; the privacy page says which version each statement applies to.

**How it was verified.** Pixel 9 Pro (API 37, `nano-v3`), debug build, 2026-12-06: three 10-question
spike runs against live weather — the first gave a wrong warmest day, wrong-day rain and humidity
figures, a made-up "Winter Weather Advisory" and a rainy day for a run; after the prompt changes the
third run had none of these. First text ~3.5 s, full answer 4–10 s. In the real chat screen the
empty state showed the on-device note, and a typed "Which day this week will be the warmest?"
answered correctly, labelled "On-device AI"; no crashes. Unit tests 100/100, including 19 new ones
(`OnDeviceChatTest`: engine choice, rate-limit codes, stream merging, conversation folding;
`ChatPromptTest`: the WEATHER DATA labels above). Debug and release (R8) builds succeed.

**Not verified:** the no-Nano, downloading and own-key paths on a screen; any non-Pixel phone. Open
follow-ups are C1 and "Kotlin 2.4 upgrade" in `IMPROVEMENT_BACKLOG.md`.

## Completed — Toolchain and Library Upgrade (2026-12-06, not yet released)

**What changed.** Kotlin 2.2.10 → **2.5.0**, moved to AGP 9's built-in Kotlin (separate Kotlin
Android plugin no longer applied; `android.builtInKotlin=false` and `android.newDsl=false` removed;
`kotlinOptions` → top-level `kotlin { compilerOptions }`). Compose BOM 2026.06.01 → **2026.12.00**
(Material 3 1.4.0 → 1.5.0, Compose 1.13). compileSdk 36 → **37.1** (required by those libraries);
targetSdk unchanged at 36. core-ktx 1.19.1, lifecycle 2.11.1, fragment pin 1.9.1, Glance 1.2.0,
WorkManager 2.12.0, coroutines 1.11.0, Moshi 1.15.2, ML Kit `genai-prompt` 1.0.0-beta5 (feature
checks moved to `getAvailableFeatures()`). New lint error fixed: the debug-only
`WidgetQaActivity` wrote its PNG on the main thread; now on `Dispatchers.IO`.

**How it was verified.** Clean `test assembleDebug assembleRelease lint`: 100/100 tests, R8
release build and lint pass. Debug build on the Pixel 9 Pro: weather screen, Wind Advisory sheet,
a day's detail view, Settings, Back from each, and a typed chat question answered by on-device AI
("On-device AI" label, correct Wind Advisory and gust figure); no crashes.

**Left as warnings (Compose 1.13 deprecations, behaviour unchanged):** `PasswordVisualTransformation`
in the Settings key field (Compose now prefers `SecureTextField`) and
`rememberModalBottomSheetState` in `WeatherScreen.kt` (now `rememberBottomSheetState`). Both
touch UI that was tuned on a device — the detail sheet's `skipPartiallyExpanded` fix in particular
— so they should be changed with an on-device check, not as part of this upgrade.

## Completed — targetSdk 37 / Android 17 (2026-12-06, not yet released)

**What changed.** `targetSdk` 36 → 37 in `app/build.gradle.kts`. No code changes were needed.

**Android 17 changes reviewed** (developer.android.com "Behavior changes: apps targeting Android
17"). Relevant here: Certificate Transparency on by default; the widget `RemoteViews`
bitmap-memory limit becoming an `IllegalArgumentException`; large-screen orientation/resizability
opt-out removed; background-activity-launch rules extended to `IntentSender`. Not relevant (the app
doesn't use them): local network access, SMS OTP, background audio, native libraries, contacts,
Bluetooth, reflection on static finals. No changes to location, notifications or WorkManager are
listed.

**How it was verified** (debug build, Pixel 9 Pro on Android 17):
- `test assembleDebug assembleRelease lint`: 100/100 tests; lint reports nothing new.
- All six API hosts' certificates carry 2–3 embedded SCTs (checked with `openssl` from the Mac);
  on the phone the forecast, air quality, NWS alerts, geocoding and NOAA tides (Ocean City, NJ)
  all returned 200 with no TLS errors.
- `WidgetQaActivity` rendered all 17 size tiers with live data; no bitmap-limit exception, no
  crash. The widget's bitmaps are a 4×200 gradient and icons of at most 22dp, far under the
  ~22 MB budget on that screen.
- Background location and notification permissions granted by `adb`; switching "Weather Status
  Notification" on ran `WeatherAlertWorker` and posted the ongoing notification ("53° · Drizzle",
  correct place and H/L). That run started with the app in the foreground; forcing a run from the
  shell failed (`cmd jobscheduler` can't find WorkManager's namespaced job), so a fully
  background run is checked by the next periodic run.

## Completed — versionCode 18 Backlog Fixes, Settings and Alert-Sheet Layout (2026-12-07, not yet released)

**Privacy: no background reverse geocoding.** `WeatherAlertWorker` fetches with `placeName =
BACKGROUND_PLACE_NAME` ("Current location"), so a background check never sends coordinates to
Android's geocoder (Google-backed on most phones). The in-app disclosure and the Play Console
declaration — location goes "only to Open-Meteo and the U.S. National Weather Service" — are now
accurate without rewording. Trade-off: the status notification reads "Current location · H:… L:…"
instead of the town. `docs/privacy.html` describes both versions. The app and the widget still
look up the name in the foreground, as the page says.

**Fixes from the backlog:**
- **R1b** — `AlertsUncheckedNote` ("Couldn't check weather alerts right now") shows where the alert
  strip would be when `alertsChecked` is false. Not shown outside NWS coverage, which counts as
  checked.
- **R5** — `WeatherBackground`'s frame clock counts from its first frame, not device uptime, so
  the `Float` conversions don't lose millisecond precision after days awake.
- **R6** — the dawn/dusk sky tint (`skyColor`, app and widget), the golden-hour motes and
  `SunTile`'s now-dot use the viewed place's time (`placeHourOfDay(WeatherData.timezone)`), not the
  phone's.
- **A2** — `ForecastCache` has a second slot (`Slot.DEVICE`) for the device's own location, read and
  written by the widget, so it can't show a browsed city as "where you are". The saved time is the
  forecast's new `fetchedAt`, so a memory-cache hit isn't stored as new. The app's "Showing data from
  Xm ago" ticks every minute and switches to hours.
- **A10** — Settings choice pills have radio-button semantics; on/off settings are now switches
  with switch semantics (see the layout change below).
- **C1(b)** — an alert's start is NWS `onset` (the hazard's start), falling back to `effective`
  (`WeatherRepository.alertStartIso()`). The chat brief and the strip no longer give the issue
  time; the sheet's label is "Starts".
- **C1(d)** — the chat header's rain chance is the next 6 hours only, labelled "in 6h".
- **Test added** — old cached JSON missing newer fields still loads (`ForecastCacheTest`).

**Settings layout.** Ten separate cards became four groups — General (theme, units, haptic
feedback, see-through widget), Notifications, AI assistant, About — each one card of rows with
dividers and one-line explanations. The two background permissions the notifications need now
appear under them, only while one is on, as rows with a green check or an amber warning that opens
the fix (the background-location disclosure dialog still comes first, as before). The model field
appears only once a key is saved.

**Alert sheet layout.** Start and end times first, in a tinted box; NWS's raw "* WHAT... * WHERE..."
text split into What / Where / When / Impacts sections (`util/NwsText.kt`'s `nwsSections()`), each
under the same heading style as "What to do" and at one text size; the area list (commas, not
semicolons) and "Issued by" last, as small print.

**How it was verified:**
- `test assembleDebug assembleRelease lint`: 114/114 tests (14 new: `PlaceHourOfDayTest`,
  `AlertStartTest`, `ForecastCacheTest`, `NwsTextTest`); lint reports nothing new.
- Pixel 9 Pro, debug build beside the Play Store copy:
  - the status notification from the background worker read "Current location · H:64° L:36°";
  - Paris at 6:03 AM local (12:03 AM in New Jersey) put the sun-arc dot near the end of the night
    arc, between its 4:54 PM sunset and 8:30 AM sunrise;
  - the Wind Advisory sheet showed "Starts 9:00 AM", not the 6:35 PM issue time;
  - the chat header read "100% rain in 6h";
  - after browsing Paris the app's cache slot held Paris and the device slot Franklin Township,
    with the saved time equal to the fetch time;
  - Settings pills exposed checked/unchecked state to accessibility;
  - Settings and the alert sheet in dark mode. The "on" switch knob was made white there, since a
    dark knob on the blue track was hard to tell from "off".
- Emulator (no Gemini Nano, no key): the chat's empty state and a question needing AI both gave the
  "AI answers aren't available on this phone" text (C1a). Settings (including the status rows after
  switching a notification on) and the alert sheet checked in light mode.
- Not seen on a screen: the R1b note (needs NWS to fail while the forecast loads) and the R5 fix
  (only shows after days of uptime).

## Completed — C1(c): Rain Questions About a Part of the Day (2026-12-07, not yet released)

**Problem.** Asked about a part of the day ("will it rain this evening?"), Gemini Nano quoted the
current hour's chance, or today's overall 100%, as the evening's. Typed "umbrella … this evening"
was worse: `matchIntent()` routed it to the built-in umbrella answer, which describes right now
(100% rain at 1 AM) for an evening forecast at 0%.

**What changed.**
- `data/advice/PrecipPeriods.kt` splits the next 24 hours into parts of the day (night 12–5 AM,
  morning 6–11, afternoon 12–4 PM, evening 5–11 PM), each with its highest hourly chance.
- `PrecipPeriods.answer()` gives a built-in answer to short rain/umbrella/snow questions about one
  part of the day, checked first in `ChatViewModel.send()`: e.g. "This evening (5 PM–11 PM) looks
  dry — no rain expected." "Tonight" means the rest of the night after midnight, otherwise the
  evening plus overnight. It returns null — leaving the question to the AI — for longer or mixed
  questions, other days, a part of the day already past, and "tomorrow morning" asked after
  midnight (which morning is meant is unclear).
- The chat data gains a "PRECIP BY PART OF DAY" line with a word (dry/unlikely/possible/likely)
  and the peak for each part, before the hour list, with a rule to answer period questions from it
  and to say which day an answer is for when that's unclear. After midnight the day ahead is
  marked "(later today)".
- `WeatherAdvisor.matchIntent()` no longer routes a question naming a part of the day (morning,
  afternoon, evening, overnight, noon, midnight) to a right-now answer.

**Why built-in rather than prompt-only.** With the summary line alone, Nano still answered "Yes,
it will likely rain this evening… 100% between 5 PM and 11 PM" in four of five tries at 12:30 AM,
for an evening at 0% (checked against the cached forecast: 0% every hour from 12 PM to 11 PM).

**How it was verified.** `test assembleDebug assembleRelease lint`: 124/124 tests (6 new in
`PrecipPeriodsTest`, 4 in `ChatPromptTest`, 2 more `matchIntent` cases); lint reports nothing new.
On the Pixel 9 Pro at 12:30 AM: "Will it rain this evening?" and "Do I need an umbrella for
dinner out this evening?" → "This evening (5 PM–11 PM) looks dry — no rain expected."; "Will it
rain tonight?" → "The rest of the night (now–5 AM), rain is likely — up to 100% around 2 AM. Take
an umbrella."; "Will it rain tomorrow morning?" went to on-device AI, which named the day it meant
(Tuesday, Dec 8, dry).

## Completed — Chat Answers for a Named Date Used the Wrong Day (2026-12-07, for versionCode 19)

**Problem (user report).** Asked "will the weather be good on Dec 10", on-device AI answered with
tomorrow's forecast. Reproduced on the Pixel 9 Pro (Franklin Township, NJ, Monday Dec 7): one of
five answers described Tuesday, Dec 8 (46°F, overcast, no rain); the other four used Thursday,
Dec 10. The prompt's "Thursday, Dec 10" line was correct — Gemini Nano picked the wrong line, it
didn't invent numbers.

**What changed.**
- `data/advice/AskedDays.kt` finds the days a question names: "Dec 10", "December 10th", "10th of
  December", "12/10" (US month/day), "the 10th", a weekday name, "tomorrow", "day after tomorrow".
  A January date asked in December resolves to next year.
- `ChatRepository.systemPrompt()` takes the question and, when it names days, ends with "THE
  QUESTION IS ABOUT THIS DAY — answer from this line, not from any other day:" plus that day's line
  (`dayLine()`, the same text as the day-by-day list). A named date the forecast doesn't cover gets
  a note to say there's no forecast for it rather than use another day's numbers. Both Nano and the
  user's own OpenRouter key get it.
- `DayEntry.date` (ISO local date, defaulted for old caches) carries the real date; for a cache
  without it, dates are counted from today at the viewed place.
- `NanoSpikeActivity` takes `--es q "…" --ei repeat N` to ask one question several times.

**How it was verified.** `test`: 134/134 (7 new in `AskedDaysTest`, 3 in `ChatPromptTest`). On the
Pixel 9 Pro (debug build): "will the weather be good on Dec 10" → Thursday, Dec 10 in 3 of 3
answers before AICore's per-app quota stopped the run (error 9); "… Dec 20" → "no forecast for
December 20th; it goes up to Sunday, December 13th" in 2 of 2. The spike's 10 standard questions
were unchanged in kind. More repeats once the quota resets would firm up the 3/3.

## Completed — Chat: Parts of the Day and the Best Day Out (2026-12-07, for versionCode 19)

**Problem.** The same on-device check on the Pixel 9 Pro (Monday Dec 7, 11 AM) found three more
wrong answers: "Is tonight a good night to grill outside?" → Friday's wind and Saturday's low (the
AI saw only the next 12 hours' temperature and rain chance, nothing after 10 PM and no hourly wind);
then, once given the numbers, "comfortable… low of 30°F"; "driving tomorrow afternoon" → this
evening's 30 mph gusts (the hourly data stopped at 10 AM tomorrow); "Best day this week for a long
run?" → today, under a Wind Advisory with 43 mph gusts, because four days tied at 0% rain.

**What changed.**
- `HourEntry` carries `windSpeed`, `windGust` and `snowfall` (defaulted for old caches).
- `PrecipPeriods.chatHours()` is the 24-hour window plus the rest of tomorrow from tomorrow's
  `dayHourly`; the PRECIP BY PART OF DAY line and `PrecipPeriods.answer()` use it, so "will it rain
  tomorrow afternoon?" is answered at any hour.
- New prompt line "TEMPERATURE AND WIND BY PART OF DAY" (`tempWindByPartOfDay()`): a word
  (freezing/cold/chilly/mild/warm/hot, from feels-like), the temperature range, the lowest
  feels-like, wind and gusts, for each part of the day through tomorrow evening, with a rule never
  to take these from another day's line.
- WEEK AT A GLANCE names the "best for outdoor plans" day — lowest precip, then lightest gusts — and
  the rule tells the model to use it; "driest" breaks ties the same way.

- When the question names a part of the day ("overnight", "tonight", "tomorrow afternoon";
  `PrecipPeriods.askedParts()`), the prompt ends with that part's temperature, wind and precip
  (`askedPartsNote()`): with the lines alone, "How cold will it get overnight?" got this evening's
  30°F and 30 mph gusts.
- Wording fixes found in the same runs: the best-day rule now applies only to "best day this
  week" — "Thursday or Friday for a picnic?" had been answered "Tuesday"; and the named-day note
  is headed with the day's name and "(3 days from today, not today)", since under a "THIS DAY"
  heading Nano called Dec 10 "today".

**How it was verified.** `test`: 141/141 (7 new in `ChatPromptTest`, 1 in `PrecipPeriodsTest`).
Final on-device run (Pixel 9 Pro, debug build, 2026-12-07 afternoon): all 12 of the spike's
questions that ran before the AICore quota were right — Dec 10 named "Thursday, Dec 10" (3/3),
Thursday-or-Friday → Thursday with its reasons (3/3), "Is Saturday good for a hike?" → Saturday's
line (2/2), best day → Tuesday, overnight → "34 to 37°F, feeling as low as 27°F" (2/2 in the
previous build). Earlier detail from the first runs on the Pixel (debug build):
best day → "Tomorrow, Tuesday… driest… lightest wind at 10 mph"; tonight → "freezing with a low of
30°F, so it might be chilly for grilling… gusts up to 30 mph"; tomorrow afternoon → "gusts could
reach up to 18 mph" (tomorrow's); Dec 20 → "no forecast for December 20th" (3/3); tonight's wind
→ "up to 15 mph with gusts up to 30 mph" (1/1).

## Completed — App Font and Settings Pages (2026-12-07, for versionCode 19)

**Request.** Font options like the Onyx launcher's, and the Settings screen rearranged. The user
chose the Onyx-style layout (main list of groups, each row opening its own page with a summary)
over keeping one long page.

**What changed.**
- **Fonts:** Onyx's eight open Linux fonts (Ubuntu, Cantarell, DejaVu Sans, Fira Sans, Ubuntu
  Mono, DejaVu Sans Mono, Fira Mono, JetBrains Mono — about 2.4 MB) copied into `res/font/` with
  their licences in `assets/font_licenses/`. `AppFont` enum; `PreferencesStore.getAppFont()` /
  `getFontOnBigTemperature()`; `WeatherlyTheme(font, fontOnBigTemperature)` applies the family to
  every typography style. The hero's two shadowed lines built a bare `TextStyle`, which would have
  dropped the font; they now start from `LocalTextStyle.current`. The font list shows each font's
  name and a sample in that font. "Big temperature" (default on) can keep the phone's thin numerals
  for the 96sp hero, since each bundled font has one weight. The widget keeps the system font
  (Glance can't load app fonts); the Appearance page says so.
- **Settings:** main list Look (Appearance, Units, Widget) / Alerts & AI (Notifications, AI
  assistant) / About (rate, privacy, font licences, version); each row's summary shows its state —
  the Notifications row turns amber when a notification is on without background location (the
  backlog's "notification setup status" item), the AI row says which engine answers on this phone.
  Haptic feedback moved to the Notifications page ("In the app"). New Font licenses page. The
Notifications summary closes the backlog's "Notification setup status in Settings" item (the
Notifications page already had per-permission status rows since versionCode 18).

**How it was verified.** `test lint assembleDebug`: 146/146 tests (5 new in
`SettingsSummaryTest`); lint shows nothing new. On the emulator (debug build): main list and
summaries, Appearance with each font previewed in itself, choosing Ubuntu restyled the whole
weather screen (wordmark, hero, cards, day names), Back went Appearance → list → weather, the
Notifications page, Font licenses with the Ubuntu licence expanded. Not yet seen: dark theme with
a bundled font, the "Big temperature" switch on screen, chat and the alert sheet in a bundled font.

## Completed — Cleaner Top of the Weather Screen (2026-12-07, for versionCode 19)

**Request.** The top row (pin, gear, wordmark, chat) looked cluttered. The user suggested a
sidebar but asked for no extra taps; a sidebar adds one (open it, then choose) and its edge swipe
clashes with Android's back gesture, so the user chose instead: the place name as the place picker,
chat at the bottom.

**What changed.** The top row is now the wordmark, centred, and a quiet Settings gear in the
hero's secondary colour. `CurrentHeader` takes `onLocationClick`: the place name, with a ▾, opens
the locations sheet in one tap, as the pin did. Chat is a 56dp floating button at the bottom right;
it hides while scrolling down so it never sits on a number being read, and comes back on any scroll
up or at the top. A spacer after the footer keeps the button off it.

**Verified** on the emulator (debug build, Ubuntu font, light theme): the top row, tapping the
place name opened saved places, the button hid on scrolling down and returned on scrolling up.
Not yet seen: dark theme, TalkBack reading the place name as a button ("Change place").

## Completed — Daylight Dial and Week of Sunrise/Sunset (2026-12-07, for versionCode 19)

**Request.** Make the sunrise card round, so you can see what part of the day it is, move it up,
and show the next 7 days' sunrise and sunset in its detail sheet.

**What changed.** `SunTile` is now a full-width card with a 24-hour ring (midnight at the bottom,
noon at the top, morning on the left): a gold daylight band from sunrise to sunset, an hour of
glow around each, and a dot at the current time at the viewed place, moving once a minute. The
centre counts down "4h 33m to sunset" (or to sunrise after dark — tomorrow's sunrise after sunset);
the right lists sunrise, sunset and day length. It is the first card after the 7-day forecast.
Visibility now pairs with a compact Moon Phase card. Its tile label is "Daylight". Tapping it opens a
sheet with each forecast day's sunrise, sunset and day length, a 24-hour bar per day, and
whether days are getting longer or shorter. `util/Daylight.kt` holds the countdown logic
(`DaylightTest`, 4 tests).

**Verified** on the emulator (light theme, late morning): the dial, the countdown, the new layout
and the 7-day sheet. Not yet seen: dark theme, night-time countdown on screen, polar day/night
(no sunrise — the ring is all night and the countdown is hidden).

**Follow-up the same day — chat contradicted the dial.** Asked "are the days getting longer or
shorter?", the chat said longer while the Daylight sheet said shorter: the prompt carried only
today's sunrise and sunset, so Gemini Nano guessed. The trend sentence now lives in
`util/Daylight.kt` (`daylightTrend()`: first vs. last forecast day, with a solstice case when the
week's shortest or longest day falls in the middle), used word for word by both the sheet and a new
DAYLIGHT line in the chat prompt; each day line also carries its sunrise, sunset and day length,
and a rule says to use them rather than working the trend out. 6 tests (`DaylightTest`,
`ChatPromptTest`). On the Pixel 9 Pro, Nano answered "shorter" 3 out of 3 times.

## Completed — versionCode 19 Smoke Test Fixes (2026-12-07)

A full pass before building versionCode 19: a review of every change since versionCode 18, then the
debug build on the emulator in light and dark theme, the default font and three bundled fonts
(Ubuntu, JetBrains Mono, with "Big temperature" off), °F and °C, Franklin Park by day and Tokyo
at 2 AM, text size 1.3, landscape, every Settings page, chat, the places sheet, a day's detail
and the Daylight, Wind, Feels like and Air Quality sheets. Found and fixed:

- **7-day highs wrapped** ("15" over "°") at text size 1.3 in a wide font — fixed 34dp slots; now
  at least 34dp and never wrapping. "Today" was cut to "Tod…" — it now shrinks to fit.
- **Text ran into rings:** the daylight countdown touched the 6 AM/6 PM ticks and "Moderate" ran
  into the Air Quality arc — both shrink to fit inside now.
- **Hero text hard to read in the light theme under a dark sky** (rainy night): the time, H/L and
  feels-like measured about 2:1. The secondary colour for that case is now `0xFFDCE3EA` (about
  4.6:1). Older than this release.
- **"ATMOSPHERE"/"SKY" all but invisible** in the same conditions — headings between cards now sit
  on a small card-coloured pill.
- **Chat strip cut "Tokyo" to "T…"** at large text — the place name is dropped there; the header
  already says "Grounded in Tokyo".
- **Font licences** were hard-wrapped at 80 characters and broke mid-line on a phone — reflowed
  into paragraphs (`reflowLicence()`), headings and list items kept on their own lines.
- **AI key Save** said "Saved" with nothing entered — enabled only when there is something to save.
- **Font samples** said "72°" for Celsius users — now 22° or 72° to match the units.
- **Chat dates:** "1/2 inch of rain" would have been read as January 2 — fractions before a unit
  or after a whole number are not dates.
- **Chat button** is announced as a button to TalkBack.

158 tests pass (2 new); lint shows no errors and nothing new.

**Decided, kept as is:** at rest, the floating chat button sits over the right edge of the
7-day list, covering one day's high (Thursday or Saturday, depending on screen height) until the
list is scrolled. Offered a bottom "Ask about the weather…" bar or moving it back to the top row;
the user chose to keep the round button (2026-12-07).

## Completed — Status Notification Comes Back After an Update (2026-12-07, for versionCode 20)

**Found:** right after the Play Store update to versionCode 19, the ongoing "current conditions"
notification was gone from the Pixel. Android removes an app's notifications when it is updated
(and on a force stop); SkySpeak only re-posted it at the next periodic check, up to 30 minutes
later. The toggle, both permissions and the scheduled job were all fine.

**Fix:** `WeatherNotificationScheduler.restoreStatusIfMissing()` runs one check now when the
status toggle is on and the notification isn't showing. It is called by a new
`PackageReplacedReceiver` (`MY_PACKAGE_REPLACED`, delivered to the updated app without it being
opened) and when the app opens. The periodic schedule is untouched.

**Verified** on the emulator with the release build: status notification on, then `adb install -r`
over it — the one-time check ran 2 s after the install and the notification was back at 3 s,
without opening the app. Tests and lint pass. Ships with the next build (versionCode 20); the
receiver is in the new version, so the update *to* 20 already benefits.

## Completed — versionCode 19 (1.0.18) Release (2026-12-07)

Built from `bce3138` and verified (`PLAYSTORE_LAUNCH.md`, "versionCode 19"). The same day it went
through all three tracks:

- **Internal Testing:** uploaded with short release notes (the first draft was over Play's
  500-character limit). The Pixel only received it once its account was on the Internal testers
  list and opted in; installed from the Play Store at 12:46, signed with Play's key. The debug
  build was removed from the phone. All Stage 2 checks passed on that install.
- **Found on the Pixel after the update:** the status notification had disappeared (Android clears
  an app's notifications on update) — fixed for versionCode 20, see "Status Notification Comes
  Back After an Update".
- **Closed Testing:** promoted from Internal (Console asked for the notes again); passed review the
  same day.
- **Production:** submitted at 100% (the user's choice over a staged rollout), with:
  - **Data safety form** — added App info and performance → Diagnostics and Device or other IDs
    (collected, not shared, required, Analytics). Found while preparing: the on-device AI's
    `com.google.mlkit:genai-prompt` brings Google's `datatransport` logger, which sends Google
    device/app details, per-installation IDs and performance figures (Google's ML Kit data
    disclosure). The privacy policy and store text had said "no analytics".
  - **`docs/privacy.html`** (dated 2026-12-07) — describes the ML Kit diagnostics; renamed to
    "SkySpeak: Weather Chat".
  - **New full store description** — chat on the phone's built-in AI or the user's own key, the
    daylight dial, fonts, tides, the diagnostics note.
  - The store title "SkySpeak: Weather Chat" and developer name "Scorp Labs Apps" (sent
    2026-11-03) were found approved; `README.md` renamed.

**Live in Production, 2026-12-07:** approved the same day and seen on the Play Store that
evening, replacing versionCode 17. Still open (in `IMPROVEMENT_BACKLOG.md`): delete the old
shared OpenRouter key, check the live store page and Data safety section, watch Android Vitals.

## Completed — Chat Rain Chances Say Which Window They Cover (C3) (2026-12-11, for versionCode 20)

Seen 2026-12-07 in Miami: the chat strip said "5% rain in 6h" while the Umbrella chip answered
"only a 22% chance of rain". Both were right — the strip is the peak over the next 6 hours, the
local answers used the larger of that and today's remaining-hours `precipProbMax` — but side by side
they read as a contradiction.

- `WeatherAdvisor` keeps deciding on the larger figure (an umbrella is for the whole outing), but
  every answer now says which window a number covers: "a 22% chance of rain later today (5% in the
  next 6 hours)", or just "a 4% chance of rain in the next 6 hours" when the next 6 hours hold the
  peak. Same for the jacket, walking, hiking and clothing answers (`Ctx.rainPhrase`/`rainFigure`).
- The strip and the answers now read the 6-hour figure from one function,
  `WeatherAdvisor.rainNext6Hours()`, so they can't drift apart.
- When it is raining now but the forecast figure is low, the umbrella answer says "it's raining
  now" instead of "a high chance of rain (10%)".
- Tests (`WeatherAdvisorTest`): the Miami case; the next-6-hours-only case; every intent's quoted
  percentages are either the strip's figure or labelled "later today"; raining now. 162/162 pass.
- Seen on the Pixel 9 Pro (debug build, Franklin Township): strip "4% rain in 6h", Umbrella answer
  "only a 4% chance of rain in the next 6 hours". The "later today" wording wasn't reachable on that
  day's weather; it's covered by the tests only.

## Completed — Blank Band at the Bottom of the Weather Screen (S1) (2026-12-11, for versionCode 20)

Since versionCode 19 a fixed 72dp spacer after `AttributionFooter` kept the floating chat button off
the footer, leaving about 90dp of empty page after "Support the developer" — mostly while the button
was hidden anyway, since it hides on scrolling down. The spacer is gone; instead the footer has 76dp
of side padding (the button's 56dp plus its 20dp margin), so the footer text never sits under the
button at any font size and the page ends just above the navigation bar. On the Pixel 9 Pro the
first footer line now wraps "(CC BY 4.0)" onto a second line. When the button shows at the very bottom
of the page it may overlap the bottom-right corner of the last card slightly, as a floating button
normally does. Seen on the Pixel 9 Pro (debug build) at the default font size; not yet checked at font
scale 1.3 or with 3-button navigation.

## Completed — Removed the "Packing for 4 days" Chat Example (2026-12-11, for versionCode 20)

The chat's empty state offered three example questions. "Packing for 4 days — what should I bring?"
didn't get a correct answer from the AI chat (user-reported), so it was removed. The two left are
"Best day this week for a long run?" and "What should I wear today?".

## Completed — °C with mph Units (U1, first part) (2026-12-11, for versionCode 20)

Settings → Units now offers three choices: °C · km/h, °C · mph and °F · mph. The new one is
`UnitSystem.HYBRID`, checked against the two reference apps before writing any code:

- **The Weather Company** (developer.weather.com, "Units of Measure", "Hybrid UK" column):
  temperature °C, wind mph, rain mm, snow cm, pressure mb, visibility km, distance mi.
- **AccuWeather** (support FAQ, "What are Hybrid Units"): temperature °C, precipitation mm, wind
  mph, visibility miles, cloud ceiling ft, everything else metric. (Read through a summarised
  fetch of the FAQ page, not verbatim.)

They agree on °C, mph, mm, cm snow and mb/hPa; they differ on visibility. The app uses **miles**
(AccuWeather, and The Weather Company's general distance unit). Tide heights stay in metres.
Open-Meteo is simply asked for celsius + mph + mm.

The real work was that about a dozen places decided "is this °C?" from `windUnit == "km/h"`,
which °C-with-mph breaks (the 7-day range bar colours, the dew-point advisory, every widget
temperature colour, `ForecastBriefing`'s thresholds) and that `WeatherAdvisor`, `WeatherRepository`'s
tip and insight thresholds and the chat prompt's °F conversion keyed both temperature and wind off
one METRIC/IMPERIAL flag. Now:

- `WeatherData.tempUnit` records the temperature unit; read it through `WeatherData.isCelsius`,
  which falls back to the wind unit only for a cache written before the field existed (old caches
  were METRIC or IMPERIAL, where that held).
- `UnitSystem.isCelsius`/`isMph`/`isMiles` replace `units == IMPERIAL` checks; temperature and
  wind thresholds use their own flag.
- Tests: hybrid temperature read as °C (5°C → "warm jacket", labelled "5°C"); hybrid wind read as
  mph (30 mph gusts are gusty, 30 km/h aren't); `isCelsius` for new and old caches; the HYBRID
  unit values; an old cache without `tempUnit` still loads as °C. 166/166 pass; lint clean.
- Seen on the Pixel 9 Pro (debug build, Franklin Township): the Units page shows the three pills;
  after choosing °C · mph the weather screen shows 9°, H:10° L:3°, feels like 4°, wind "gusts 17"
  mph, precipitation 0 mm, visibility 17 mi (Open-Meteo's 27,200 m), with the summary row reading
  "°C · mph". Also checked on the Pixel the same day, still in °C · mph:
  - **Chat:** strip "9°C · 4% rain in 6h"; Jacket chip "It feels like 4°C — a warm jacket";
    on-device AI asked "How cold and windy is it this afternoon?" answered "8–10°C and feeling
    like 4°C… winds up to 12 mph with gusts up to 20 mph".
  - **Status notification:** "9° · Overcast" / "Current location · H:10° L:3°" (read with
    `dumpsys notification`, and seen in the shade beside the Play Store copy's own).
  - **Widget** (`WidgetQaActivity`, all 14 renders): every size shows °C (9°, H:10° L:3°, feels
    like 4–5°), coloured by the °C bands — 9–10° green, 7–8° pale blue. Before this change the
    widget would have read 9 as °F (about −13°C) and drawn it in the coldest blue.

Setting each quantity separately (m/s, knots, km visibility with mph) stays in the backlog.

## Completed — Dead Code Removal, Part 1 (2026-12-11, for versionCode 20)

Removed code nothing called: the `MetricTile` composable (replaced long ago by the arc, sparkline
and strip tiles), the `OpenRouterApi` Retrofit interface with `NetworkModule.openRouterApi` and its
base URL, and `ChatCompletionResponse`/`ChatChoice` (chat only ever used the raw streaming call,
`NetworkModule.makeStreamingCall`). `WeatherData.tips`/`buildTips()` are left for a separate change,
since removing them changes the cached forecast's shape. Build, tests and lint pass.

## Completed — Absolute Humidity and CDC Respiratory Illness Level (H1, phases 1–2) (2026-12-11, for versionCode 20)

A research note proposed 0–10 "flu", "allergy" and "migraine" scores from weighted formulas. After
reviewing it the plan was: keep the facts, drop the scores. The weights were invented, a "replica"
of AccuWeather's index isn't possible (its formula isn't public), temperature was counted twice
(absolute humidity already depends on it), pollen data exists only for Europe, and the proposed
CDC source turned out to be retired. What shipped, in the Humidity detail sheet:

- **Absolute humidity** (`util/AbsoluteHumidity.kt`): grams of water per m³ from the current
  temperature (true °C) and relative humidity, Magnus form with Bolton's constants. Checked against
  reference tables: 20 °C/50% → 8.64 (8.65), 0 °C/100% → 4.85, 30 °C/80% → 24.3, −10 °C/50% → 1.18
  (relative to liquid water, as weather RH is reported — the first test wrongly used the over-ice
  figure). Below 6 g/m³ the sheet adds: "That's very dry air. Research links air this dry to cold
  and flu viruses surviving longer and spreading more easily. The weather doesn't make anyone ill by
  itself…" (Shaman & Kohn, PNAS 2009, for the link; the 6 g/m³ figure is from the research note and
  still to be checked — backlog H1).
- **CDC respiratory illness level** (`data/advice/RespiratoryLevels.kt`, `data/remote/CdcApi.kt`,
  `data/prefs/RespiratoryCache.kt`): CDC's weekly "Level of Acute Respiratory Illness (ARI) Activity
  by State" (data.cdc.gov `f3zz-zga5`, emergency-department visits for colds, flu, RSV and COVID-19,
  updated Fridays, CDC's own labels Very Low…Very High). Checked live: newest week 2026-12-05, 57
  geographies, New Jersey "Moderate", Florida "Data Unavailable"; the certificate carries SCTs.
  Sentence: "Respiratory illness activity in New Jersey is moderate, according to the CDC (week
  ending Dec 5) — based on emergency-department visits for colds, flu, RSV and COVID-19."
  - The state comes from NWS `points/{lat},{lon}` — NWS already gets the coordinates for alerts;
    404 outside the US means no line. Cached per rounded point.
  - CDC is asked for every state at once and cached 12 hours (stale rows used up to 7 days after a
    failed fetch), so the request carries no location. A state without a reading, or one missing
    from the newest week, shows nothing rather than an old week.
  - Rejected: Delphi `fluview` (V3 returns nothing after 2026-09-22, "retired"); CDC's ILI
    activity-level dataset `6svj-q4zv` (archived October 2024).
- **Made visual the same day** (user: "the humidity detail is text heavy"): the Humidity sheet got
  its own layout, `HumidityDetailContent`. The dew-point text is cut to two sentences, then a
  "COLD & FLU CONDITIONS" section with two tinted panels: absolute humidity (value and band in a
  pill, a 0–20 g/m³ dry/moderate/humid bar with a marker, one-line caption) and respiratory illness
  (CDC level in a pill, the state as a subtitle, a five-step Very Low…Very High meter, source
  caption). The hourly chart stays at the bottom. Seen on the Pixel: 5.9 g/m³ "Very dry" with the
  marker just inside the dry band; New Jersey "Moderate" with three of five steps filled. Not yet
  checked at font scale 1.3 or in light theme.

## Completed — Humidity Sheet and Illness Activity Split Apart (H1 follow-up) (2026-12-12, for versionCode 20)

**Problem (user-reported):** the Humidity sheet showed absolute humidity and CDC's respiratory-illness level side by side, in matching tinted panels under one "COLD & FLU CONDITIONS" heading. They measure different things — a reading of the air now versus a weekly count of emergency-department visits across the state — but together they read as one combined health score, the kind of invented score H1 set out not to show. They also pushed the hourly humidity chart to the bottom.

**Change (`ui/components/WeatherComponents.kt`):**
- **Humidity sheet is only about the air:** big relative-humidity value; a short sentence (cloud cover, how the air feels — no repeated numbers); a readings row with dew point and absolute humidity; the "WATER IN THE AIR" dry-to-humid bar without a tinted box; a one-line caption (the cold-and-flu sentence only below 6 g/m³; otherwise it explains the measure — `absoluteHumidityNote()`); then the hourly chart.
- **"Illness activity" card and sheet:** a full-width card under Atmosphere, after Air quality + Pressure, shown only when CDC has a current week for the place's US state (like Tides): level in its step colour, "Colds, flu, RSV & COVID-19 · <state>", and a small five-step meter. Its sheet: the level, the meter, what it means ("how busy emergency departments in <state> have been … the whole state, not your street, and isn't a forecast"), a pointer to Humidity only when the air is also very dry, and "Source: CDC · week ending …" (`RespiratoryLevels.caption()`, shortened since the sheet's text already says what's counted).
- **Name:** the user asked for something like an "allergy and illness indicator". Not used: CDC's data covers colds, flu, RSV and COVID-19 and nothing on pollen, so an "allergy" label could read "Low" on a heavy pollen day. "Illness activity" with the list of what it counts is the honest name; an allergy indicator waits for a real US pollen source (backlog H1).

No data or cache change: `WeatherData.respiratory` already carried everything.

**Verified:** `assembleDebug` and `test` (176 tests, 0 failures). On the Pixel 9 Pro, debug build (`.debug` app id, the Play Store copy untouched), Franklin Township, NJ, 2026-12-12 night, 3 °C, 46%: the card shows "Moderate · Colds, flu, RSV & COVID-19 · New Jersey" with the third step filled; its sheet shows the dry-air pointer (2.7 g/m³); the Humidity sheet shows dew point −7°, 2.7 g/m³ "Very dry", the caption and the chart. Not yet checked: light theme, font scale 1.3 with JetBrains Mono, and a place outside the US (card should be absent).

## Completed — More Detail in the Status Notification (N1) (2026-12-12, for versionCode 20)

The ongoing weather-status notification showed only "temp° · condition" and "Current location · H:… L:…" — the place name was always the literal "Current location", since background checks no longer reverse-geocode.

**Reference check (2026-12-12):** AccuWeather's Android persistent notification has shown little more than the temperature since a 2022 change ([9to5Google](https://9to5google.com/2022/04/13/accuweather-weather-notifications-subscription/), [AccuWeather FAQ](https://www.accuweather.com/en/weather-news/accuweather-app-faq/765568)); The Weather Channel's "ongoing temperature" option appears to have been removed (user forum reports, e.g. [Samsung Community](https://us.community.samsung.com/t5/Galaxy-S25/Weatherbug-does-not-display-data-in-status-bar/m-p/3338591/highlight/true)). No richer layout to match, so the design follows Android's own collapsed/expanded split.

**Change:** new `notifications/StatusNotificationText.kt` builds the text; `WeatherNotifier.notifyWeatherStatus()` posts it.
- Title unchanged: "3° · Clear sky".
- Collapsed line: the single most useful thing — an active alert ("Wind Advisory until Tomorrow, 6:00 PM", "+N more" when several), else rain or snow on the way (`PrecipOutlook`'s sentence, the same words as the app's card), else "Feels like −2° · H:10° L:2°".
- Expanded (`BigTextStyle`): feels-like and high/low first, then only the lines that apply — the alert, rain or snow, today's gusts when ≥ 40 km/h ("Windy: gusts up to 30 mph today", via `windAdvisory`, in the user's unit), UV ≥ 6 in the next 12 hours ("UV high (7) around 2 PM"), AQI > 100 ("Air quality 151 · Unhealthy").
- The header time is the forecast's `fetchedAt`, so it reads as "updated at".
No new data, permission or network call: it uses the background worker's existing fetch.

**Verified:** `assembleDebug`, `test` — 197 tests, 0 failures (new: `StatusNotificationTextTest` — quiet day, rain coming, alert over rain, wind/UV/AQI thresholds in mph). On the Pixel 9 Pro (debug app, reinstalled so `PackageReplacedReceiver` re-posted it): "3° · Clear sky · now" / "Feels like -2° · H:10° L:2°" for a clear night in Franklin Township. The rain, alert, wind, UV and AQI lines weren't seen on a device — the notification follows the phone's real location, where none applied.

## Completed — Air Quality and UV by Band, Visibility Only When Poor, Chart Scale (V4–V7) (2026-12-12, for versionCode 20)

The rest of the 2026-12-11 chart and card review (backlog V4–V7).

**V4 — Air quality sheet coloured by EPA band.** All bars were one yellow and a paragraph explained the index. New `AqiDetailContent`: the reading, one line of advice (the tile's `aqiAdvice`), an EPA band scale 0–50–100–150–200–300–500 with a marker and the band named in its colour (`BandScale`, equal-width bands like AirNow's), the next 24 hours' bars each coloured by its band from a zero baseline, and one line saying what the index measures.

**V5 — UV sheet coloured by WHO band, leading with the peak.** New `UvDetailContent`: the reading in its band colour ("now · Moderate"), "Peak 6 around 1 PM" (`uvPeakText()`; "… tomorrow" when the peak is past midnight, "At its peak now", or "UV stays at 0" in polar night), one line of advice for the peak's band (`uvPeakAdvice()`), a WHO band scale (0–2 low, 3–5 moderate, 6–7 high, 8–10 very high, 11+ extreme) and the bars coloured by band.

**V6 — Visibility only when it's poor.** New `util/PoorVisibility.kt`: the card shows under 5 km, with a cause — Fog or Mist for the fog codes (split at 1 km), Snow, Rain, Haze when AQI > 100, otherwise Fog under 1 km or "Mist or haze". It reads "400 m" / "0.3 mi" from a new `WeatherData.visibilityMeters` (defaulted, for old caches), since the whole-unit `visibility` showed fog as "0 km". Its sheet says "Visibility is down to about 400 m in fog. Allow extra time and use dipped headlights if you're driving." (or, from 1 to 5 km, that distant objects can be hard to make out) over bars coloured by distance. Otherwise the Moon card takes the Sky row at full width.

**V7 — Shared chart and Moon text.** `MetricBarChart` (Humidity, Visibility, and now AQI and UV) labels the top and bottom of its scale with dashed guides, marks midnight, places each time label under its own bar (`HourAxisLabels`, now shared with the precipitation bars) and takes a per-value colour and a zero baseline. The Moon sheet's paragraph is cut to about two lines per phase, keeping spring and neap tides; the first-quarter text no longer assumes the northern hemisphere.

**Verified:** `assembleDebug`, `test` — 193 tests, 0 failures (new: `PoorVisibilityTest`, `UvPeakTest`). On the Pixel 9 Pro (debug build, dark theme, 2026-12-12 ~10:47 PM): Franklin Township NJ — no Visibility card (24 mi), Moon full width, Moon sheet "A thin crescent in the west after sunset, growing each night."; UV sheet "0 now · Low", "Peak 3 around 12 PM tomorrow.", the 3 bar yellow (moderate), others green; Air quality sheet 40 Good with the marker in the green band and the bars turning yellow as AQI rises to 62. Delhi (AQI 151) — Visibility card "3 mi · Haze"; sheet "Visibility is down to about 3 mi in haze." over bars amber under 5 km and green above. Fixed while checking: the UV band scale's heading repeated "UV INDEX" (now "WHO UV SCALE"); the haze sentence said "hazy" twice; the shared chart's title is "Next 24 hours" (it covers the next 24 hours, not the day). Not checked: light theme, font scale 1.3, fog on a device.

## Completed — Feels Like From the Hero, Precipitation Only When It's Coming, Pressure Trend (V1–V3) (2026-12-12, for versionCode 20)

From the 2026-12-11 chart and card review (backlog V1–V3).

**V1 — Feels Like card removed; its sheet opens from the hero.** The top of the screen already said "Feels like −1°", and the full-width card lower down repeated it over an unlabelled curve, with the jargon sub-line "Apparent temp". The hero line is now a button with a › (`CurrentHeader(onFeelsLikeClick)`, `feelsLikeSheet()`), opening the unchanged `FeelsLikeDetailContent` (feels vs actual chart and the "Feels 4° cooler than actual" pill). Its text no longer says "apparent temperature".

**V2 — Precipitation card only when rain or snow is coming, after the 7-day forecast.** On a dry day the old card read "0 mm · In last hour" over a flat line; its headline (past hour, mm) and graph (chance ahead, %) were different measures. New `data/advice/PrecipOutlook.kt` decides: the card shows when something is falling now (real rain/snow amounts or a precipitation code) or some hour in the next 24 has a chance ≥ 40% (the 7-day badge's threshold). It says when it starts and when it's heaviest ("Rain from about 3 PM, heaviest around 6 PM." / "Raining now, easing around 4 PM."; hours past midnight say "tomorrow"), the total from the real per-hour amounts (rain in the precipitation unit, snow in the snow unit, never added; "Light" when nothing measurable), and draws a bar per hour of the expected amount (each kind scaled to its own heaviest hour; the chance when no amount is forecast). Rain vs snow comes from the amounts, never from the probability. `PrecipOutlookCard` sits in `WeatherScreen` right after the 7-day forecast; its sheet adds "EXPECTED AMOUNT BY HOUR" above the existing chance chart. Reuses `ForecastBriefing`'s amount formatting and precip-code checks so the two can't word them differently. `SparklineTile` was left with no users and removed.

**V3 — Pressure shows the trend, not the number.** "998 hPa" in a gauge meant little, and the sheet said "rising pressure means clearing" without saying whether it was rising. New `util/PressureTrend.kt`: the change from now to 3 hours ahead, in the UK Met Office marine-glossary tendency bands (checked 2026-12-12 via yachtmaster and shipping-forecast guides quoting the glossary: slowly 0.1–1.5 hPa, rising/falling 1.6–3.5, quickly 3.6–6.0, very rapidly > 6.0 over 3 hours). Hourly readings are whole hPa, so "slowly" reads as Steady and "very rapidly" is folded into "quickly". Card (`PressureTrendTile`): arrow, word, reading small, hedged advisory ("Often settling", "Often unsettled", "Little change"). Sheet (`PressureDetailContent`): the trend word, a sentence with the 3-hour change and what it usually means, a 24-hour line chart with its high/low as the scale, and a note that the readings are at ground level. The old text's "Around 1013 hPa is average" was wrong for any place above sea level (surface pressure, not sea-level pressure) and is gone. The day insights' "Pressure is falling" sentence now uses the same rule (`pressureDropAlert = PressureTrend…isFalling`), replacing a ≥ 3 hPa drop within 6 hours, so the pill and the card can't disagree.

**Verified:** `assembleDebug`, `test` — 186 tests, 0 failures (new: `PressureTrendTest`, `PrecipOutlookTest`). On the Pixel 9 Pro (debug build, dark theme, 2026-12-12): Franklin Township NJ at 10:36 PM — "Feels like −2° ›" opens the Feels like sheet; no precipitation card (next 24 hours dry, Monday's 100% is outside the window); Pressure "Steady · 1021 hPa · Little change", sheet "Pressure is steady, changing little over the next 3 hours…". Tokyo at 12:40 PM — card "Rain · 20.4 mm · Rain from about 4 PM, heaviest around 7 AM tomorrow." with hourly bars; its sheet adds the 24-hour amount and "The chance peaks at 100% around 4 AM tomorrow"; Pressure "Falling · Often unsettled", sheet "down 2 hPa over the next 3 hours", line 1024 → 1010; no Illness card (outside the US). Fixed while checking: the pressure chart's scale labels now mark the chart's top and bottom (they showed the readings' high and low on a padded scale); the summary line drops a high or low equal to now ("low 1021 now"); the amount bars' time labels sit under their own hour, so "tmrw" is on the midnight line (evenly spaced labels put it over 4 AM); the Feels like chart heading reads "Feels like vs actual". Not checked: light theme, font scale 1.3, a snow case on a device.

## Review — Charts and Cards Smoke Test (2026-12-11)

Every main-screen card and detail sheet opened on the Pixel 9 Pro (debug build, Franklin Township,
overcast and dry, 9 °C) and judged as a user would, after the user questioned the Feels Like card.
No code changed. Findings, as backlog items V1–V7 (`IMPROVEMENT_BACKLOG.md` §4b):

- **Doesn't earn its place:** Feels Like card (repeats the hero; the useful feels-vs-actual chart
  is hidden behind it) → V1. Precipitation card on a dry day (flat line, past-hour mm over a
  future-chance graph, empty sheet) → V2. Visibility on a clear day → V6.
- **Too plain or text-led:** Pressure (a number with no direction) → V3; Air quality and UV sheets
  (single-colour bars, paragraph does the work) → V4, V5; the shared bar chart and the Moon text → V7.
- **Good as is:** Next 24 hours, 7-day forecast, Daylight card and sheet, Wind sheet (the model for
  the others), the UV | Humidity | Wind strip, the Humidity sheet's new panels.
- `docs/privacy.html` (2026-12-11) lists CDC open data and the NWS state lookup.
- Tests: `AbsoluteHumidityTest`, `RespiratoryLevelsTest`, and `ForecastCacheTest` (old caches
  without `respiratory` still load). 176/176 pass; lint clean.
- Seen on the Pixel 9 Pro (debug build, Franklin Township, °C · mph): "Absolute humidity is
  5.9 g/m³" (9 °C at 67%: correct) with the dry-air paragraph, and the New Jersey "moderate" CDC
  line for the week ending Dec 5. Not yet seen: a non-US place (no CDC line expected) or a
  state marked "Data Unavailable".

## Completed — Dry-Air Threshold Checked, and the Chat Gets the New Data (H1(a)) (2026-12-12, for versionCode 20)

**The threshold.** The Humidity sheet called air "very dry" below 6 g/m³, a figure from a research note that had never been checked. The literature check found it is Barreca & Shimshack 2012 (Am J Epidemiol, doi 10.1093/aje/kws259; monthly data, 359 US counties, 1973–2002): US influenza mortality rose below about **6 g of water per kg of air** — specific humidity, not g/m³. 6 g/kg is about 7.5 g/m³ near sea level, so the app's line was too low. Supporting work: Shaman & Kohn 2009 (PNAS, lab data: absolute humidity explains flu survival and transmission far better than relative humidity), Shaman et al. 2010 (PLoS Biol: US winter flu onsets followed weeks of unusually low absolute humidity), Tamerius et al. 2013 (PLoS Pathog: places whose monthly specific humidity drops below 11–12 g/kg have cold-dry-season flu).

- `util/AbsoluteHumidity.kt` replaced by `util/AirMoisture.kt`: `specificHumidity(tempC, rh, pressureHpa)` (Magnus/Bolton vapour pressure, q = 622e/(p − 0.378e), using the forecast's surface pressure), `airMoistureNow(d)`, `DRY_AIR_G_PER_KG = 6`, `HUMID_AIR_G_PER_KG = 12` (top of Tamerius's 11–12), citations with DOIs in the header.
- Humidity sheet: "Water in air 2.0 g/kg"; bar 0–20 g/kg. The very-dry caption is now worded as the studies found it — flu only (not "cold and flu"), weeks of dry air, past seasons, populations: "Studies of past US flu seasons found more flu when the air stayed this dry for weeks (under 6 g of water per kg of air). Weather doesn't make anyone ill by itself."
- Illness activity sheet's pointer: "Long dry spells have been linked to more flu — see Humidity."

**The chat.** `ChatRepository.healthAndAirLines()` adds the facts behind the versionCode 20 cards, each from the same code as its card: AIR MOISTURE (flu sentence only when very dry), PRESSURE TREND (`PressureTrend.sentence`), UV PEAK (`util/UvPeak.kt`, now shared with the UV sheet), RAIN/SNOW OUTLOOK (`PrecipOutlook`), ILLNESS ACTIVITY (CDC level, state, week; "not a forecast, and not anyone's personal risk", or "no CDC data for this place"), "this app has no pollen or allergy data", and poor visibility with its cause ("visibility down to 0.2 mi (fog)"). New rules: health questions only from those lines, no personal-risk estimates, no medical advice (suggest a doctor or official guidance), flu only in the moisture line's words and never extended to colds/RSV/COVID-19, no pollen guesses, no claims that pressure causes headaches. Six new `ChatPromptTest` cases, three `AirMoistureTest` cases; 202 tests, 0 failures.

**Checked with Gemini Nano on the Pixel 9 Pro** (debug build, Franklin Township NJ, 3 °C, 50%): "Is the air dry today?" → "very dry… 2.3 g of water per kg of air"; "Is the flu going around here?" → CDC Moderate in New Jersey, week ending Dec 5, ER visits statewide, "not a forecast for you"; "Is pollen bad today?" → "The app has no pollen data"; "Is pressure dropping, will it give me a headache?" → steady over the next 3 hours, "the app can't tell if it will cause any symptoms"; "When is UV strongest tomorrow?" → "around 12 PM tomorrow (Sunday, Dec 13)". One try each — Nano has varied between runs before, so this shows the data arrives and the rules hold, not that every phrasing will.

## Completed — Status Notification Looks Only 3 Hours Ahead (N1 follow-up) (2026-12-13, for versionCode 20)

**Problem.** The expanded status notification looked crowded. Two of its lines reached well past the
next few hours: rain/snow used `PrecipOutlook`'s full 24-hour window (at 7 PM it could say "Rain from
about 9 AM tomorrow", and that could become the collapsed line), and wind used today's peak gust from
the daily forecast, so at 9 PM it could still report gusts that ended at noon. UV looked 12 hours ahead.

**Decision (user, 2026-12-13).** An ongoing notification is about what's happening soon, as in Pixel
Weather and Apple Weather; nothing beyond a 2–3 hour window. The app's own cards keep the 24-hour view.

**Change.**
- `StatusNotificationText.HOURS_AHEAD = 3`: rain/snow, gusts and UV consider now plus the next 3 hours.
- `PrecipOutlook.of(w, hoursAhead)` takes an optional window; with one, "falling now" with no let-up
  in sight reads "Raining now, for at least the next 3 hours." The card and chat call it without one
  and are unchanged.
- Wind is the highest of the current gust and the next 3 hours' hourly gusts, worded "Windy: gusts up
  to 30 mph" (no "today").
- Alerts, air quality (current) and feels-like/high/low are unchanged.

**Checked.** Unit tests: 204 pass, including two new `StatusNotificationTextTest` cases (rain, a
strong gust and high UV 4–5 hours out leave only the basic line; rain within 3 hours is shown).

**On the Pixel 9 Pro (debug build, `476a47a`, 2026-12-13 7:46 PM, °C · mph).** The forecast had rain
from about 1 PM the next day (54% rising to 100%, 13.7 mm in the 3 PM hour) — 18 hours out. The
notification read "8° · Overcast" / "Feels like 5° · H:14° L:-1°" with nothing more when expanded;
the old version would have led with "Rain from about 1 PM tomorrow, heaviest around 3 PM tomorrow."
The app's Rain card still showed that sentence and 30.0 mm over its 24-hour view, as intended (the
card appears whenever an hour in the next 24 reaches 40%; that is V2, not this change). Gusts in
the next 3 hours were 15–16 mph, under the 40 km/h line, so no wind line. After `adb install -r`
the notification was not back at the first check, seconds after the install; it was there after
the app was opened, and the user also saw it return — the restore after an update works, just not
instantly. Still to see: the rain line appearing once rain is within 3 hours.

## Completed — Precipitation Sheet: One Chart on a Real Scale (2026-12-14, for versionCode 20)

**Problem (user report).** The Precipitation sheet had two charts. The first, "Expected amount by
hour", had no scale, and couldn't have one: `PrecipOutlook` divided every hour by the wettest hour,
so the tallest bar always filled the chart and 0.1 mm of drizzle looked like a 10 mm downpour (the
card's bars too). The second, the hourly chance, had its own colour legend and time labels that
didn't sit under their bars, and guide lines at 30%/70% when the rest of the app calls 40% "likely".

**Change.**
- `PrecipOutlook.Outlook` carries a real scale: `scaleUnit` (mm/in for rain, cm/in for snow alone,
  % when nothing measurable is forecast), `scaleTop` (a round number at or above the wettest hour,
  never below light rain's limit), `bandLines`, `chances`, `labels`, `peakRate`/`peakAmount`.
  `bars` are now fractions of `scaleTop`, so the card and sheet draw the same honest heights.
- Rain bands from the AMS Glossary of Meteorology, "Rain" (https://glossary.ametsoc.org/wiki/Rain):
  light up to 0.25 cm (0.10 in) an hour, moderate up to 0.76 cm (0.30 in), heavy above. Checked
  2026-12-14 before coding. Snow gets no bands: there is no standard snowfall-amount scale (NWS
  grades snow intensity by visibility). A mix of rain and snow is drawn on the rain scale with snow
  as melted water, using Open-Meteo's own ratio (7 cm snow = 10 mm water), so there is one scale.
- The sheet's two charts became one (`PrecipScaleChart`): amount bars, values on the left, dashed
  band lines, a row of chances under the bars (every third hour plus the peak-chance and wettest
  hours — first version showed only every third hour, and the "peaks at 70%" in the text wasn't on
  the chart), `HourAxisLabels`, and a caption (`chartCaption()`): "Wettest hour: 3.2 mm/h, moderate
  rain. The dashed line is where moderate rain starts (2.5 mm an hour). Percentages are the chance
  of rain or snow in that hour." With nothing measurable it shows the chance with a 40% line.
- The card adds "Heaviest hour 3.2 mm/h" under its bars.
- Removed: the second chart, its legend, `precipIntensityColor()`, the "Precipitation" entry in
  `buildMetricTiles` (it existed only to feed that chart) and `DetailSheet.Metric.hourlySnowfall`.

**Checked.** Unit tests: 213 pass, 9 new in `PrecipOutlookTest` (drizzle stays short, the scale
rounds up and shows the AMS lines, inches, intensity limits, snow scale, rain and snow as water,
chance-only, the caption, the chance row's hours). On the Pixel 9 Pro (debug build, 2026-12-14,
10 PM, Franklin Township, dense drizzle, 11.1 mm over 24 hours, wettest hour 3.2 mm): the card's
bars on a 0–5 mm scale with "Heaviest hour 3.2 mm/h"; the sheet's chart labelled 0 / 2.5 / 5 mm
with the moderate line at 2.5, the two wettest hours above it, 45% under the wettest hour and 70%
under 6 PM matching the text. **Not yet seen:** heavy rain (both lines), snow, a rain-snow mix, the
chance-only chart, inches, dark theme, font scale 1.3.


## Completed — 7-Day Forecast Opens a Detail Sheet Like Every Other Card (2026-12-14, for versionCode 20)

**Problem (user report).** Tapping a day in the 7-day forecast behaved unlike any other card: the row
grew into a full-screen page (a shared-element transition, 2026-09-04) with its own back arrow and a
different layout, while every other card opens a bottom sheet.

**Change.**
- `DetailSheet.Day` (back, as a sheet again) and `daySheet(data, day)`; `DailyCard`'s rows call
  `onSheetChange(daySheet(...))`, so a day opens and closes (swipe, tap outside, Back) like the rest.
- `DayDetailContent` uses the other sheets' layout: `SectionLabel` with the date, the large value
  (glyph, high in the accent, "/ low"), a sentence ("Heavy rain. About 21.7 mm of rain, 70% chance."),
  the day's tips, "HOUR BY HOUR" (`DayHourlyStrip`, now fading into the sheet's surface) and
  "DETAILS". Section titles use a new `SheetSectionTitle()`.
- Amounts are rounded to one decimal (two for inches): the Precipitation row used to show the raw
  "21.65 mm". The sentence says "of rain" when there's no snow, and names the snow on a snow day
  (the daily precipitation total includes snow's water).
- Removed: `ExpandedDayDetail`, the `SharedTransitionLayout`/`AnimatedContent` wrapper in
  `WeatherContent`, `DailyCard`'s `sharedBounds` and the `SharedTransitionScope` receiver,
  `DayDetailBody`.

Also reverted the same day, unshipped: a trial of fully rounded (capsule) bars in the precipitation
chart — the user didn't like it.

**Checked.** Unit tests: 213 pass. On the Pixel 9 Pro (debug build, 2026-12-14, dark theme): tapping
Tuesday opened the sheet ("TUESDAY, DEC 15", 19° / 11°, the sentence, the umbrella tip, the hourly
strip, details with 21.7 mm); Back closed it with the 7-day card still in place. **Not yet seen:**
light theme, a snow day's sentence, font scale 1.3.

## Completed — Rounder Cards and Sheets (2026-12-14, for versionCode 20)

**Request.** Make the cards more rounded and consistent. A first try at rounding the chart bars
(capsules) was not what was meant and was reverted; the user meant the cards themselves.

**Trial.** 30dp corners (from 22dp) on the 7-day card only, beside the 22dp Next 24 hours card; the
user approved it on the Pixel.

**Change.** `CardCorner = 30.dp` is `GlassCard`'s default, so every card on the main screen and in
Settings uses it; the three cards that passed `corner = 22.dp` (pressure trend, arc gauges, illness
activity) no longer pass a corner. The detail sheets and the locations sheet take
`shape = SheetShape` (30dp top corners; Material's sheet default is 28dp). Small containers inside
cards and sheets (tips, alert strips, the alert's Starts/Ends box, Settings option pills) keep their
own smaller radii.

**Checked.** Unit tests: 213 pass; the debug build was installed on the Pixel 9 Pro but not looked
at after the change (the phone was in use) — the 30dp trial card itself was seen and approved.

## Completed — Condition Icon in the Status Notification (2026-12-15, for versionCode 20)

The status notification now shows the current condition's glyph (rain, snow, moon…) as its large icon, drawn by the same `renderGlyphBitmap` as the widget, at the system's large-icon size. Asked for as a "rain background" in the notification: Android only colours notifications for media and foreground services, and a custom layout keeps the system frame, loses automatic light/dark text contrast and can't animate, so the icon was chosen instead. The app font can't reach notification text either (the system font is always used; untested custom-layout route would need one layout per font), and the header's app name is drawn by the system from `app_name`, so it can't take the two-tone wordmark. Checked on the Pixel 9 Pro (debug build): after `adb install -r` the notification came back with `largeIcon` set (144×144 bitmap), "18° · Slight rain".

Then checked for every condition with a debug-only `NotificationQaActivity` (`app/src/debug/`), which draws the real `WeatherNotifier.conditionIcon()` for 27 day codes and 12 night codes on a light and a dark notification-coloured card (saved to `<external files>/notification_qa/icons.png`; `--ez post true` posts them as test notifications, `--ez clear true` removes them). Dark shade: all fine. Light shade: the widget palette's near-white cloud (`#ECEFF1`) and fog nearly vanished — Overcast was invisible, rain and snow showed only drops. Added `VividOnLightGlyphColors` (cloud `#8A9BA8`, fog `#90A4AE`, snow `#29B6F6`; sun, rain, bolt and moon unchanged), picked by the phone's dark/light setting when the notification is posted (a theme switch shows from the next update). Re-run on the Pixel: all 39 clear on both. Not yet seen: the posted notifications in the real shade, and the 30-minute worker posting one.

Follow-up the same day: `lint` failed on `NotificationQaActivity` writing the sheet PNG on the main thread (`ThreadConstraint`, error severity, debug source set only); the write now runs on a background thread (`d02fc54`). `lint` 0 errors, `bundleRelease` builds.

---

## Completed — Home-Screen Widget Redesigned: Three Sizes in the App's Own Colours (2026-12-21, for versionCode 20)

**Asked for:** the widget looked basic and unstructured, and at night it showed tomorrow's high and
low. The user asked for content and layout modelled on the best weather widgets, Apple Weather's in
particular (screenshots of the Mac's small, medium and large Weather widgets), with only three
sizes, without leaving the app's light and dark theme.

**Done (`widget/WeatherWidget.kt`, rewritten; `WidgetRendering.kt`):**
- Three sizes replace six (2×1, 2×2, 2×4, 4×1, 4×2, 5×5), and the morning/daytime/night switching
  is gone: the widget always shows now.
  - **Small (2×2):** ➤ city, the current temperature, the insight line.
  - **Medium (4×2):** the same on the left; five days on the right (weekday, glyph, low, range
    bar, high; today's bar has a now-dot).
  - **Large (4×4):** city, temperature, glyph, condition, H/L; then, between dividers, the
    insight, the next six hours and four days from tomorrow.
- The insight line is the app's forecast-insight pill (top day insight, else the comparison with
  yesterday), or an active NWS alert in its severity colour.
- Colours come from the app, not the wallpaper's Material You accent: the hero's sky
  (`skyColor()`) fading into the theme background, hero text colours, and the in-app 7-day range
  bar's `tempColor()` gradient. It follows the app's Light/Dark/System setting, and a theme change
  updates the widget at once. On a dark light-theme sky the gradient stops 25% of the way to cream,
  so the light text holds its contrast to the bottom.
- `weather_widget_info.xml`: at least 2×2 (`minHeight`/`minResizeHeight` 110dp).
- `WidgetQaActivity`'s sizes are now the three nominal sizes, Pixel-sized frames and odd
  placements.

**Checked:** `assembleDebug`, `test` (218/218), `lint` (no errors; one new `UseKtx` style warning
in `renderRangeBarBitmap`). Rendered in `WidgetQaActivity` on the Pixel 9 Pro (font scale 1.3) in
dark theme and, by switching the debug app's theme setting, light theme, at night at Franklin
Township. Two layout bugs found that way and fixed: the medium widget's five-day column got no
width (a `fillMaxSize` in a weighted column overrides the weight), and "Today" didn't fit, so the
list uses weekday names as Apple's does. At the 110dp minimum with large text the small widget
has no room for the insight line; at a Pixel's real 2×2 size it does. Not yet placed on a real
home screen — see the backlog.

### Follow-up the same day: cropping on the phone fixed

**Reported:** on the phone the small and medium widgets were badly cropped. The home screen
showed why: the user's launcher (Onyx) draws widget text in a monospace font, much wider than the
system font the preview screen uses, and the phone's text size is 1.3×. The fixed font sizes and
column widths didn't fit: highs read "1…", lows "-…", and the city and insight were cut off.

**Fix:** `SizeMode.Exact`, so the widget knows its real size (379×168dp for Onyx's full-width
medium), and `widget/WidgetFit.kt`, which picks the layout and scales every font and icon by one
factor to fit, using monospace-safe text widths and line heights measured on the Pixel. Below 80%
it shows fewer days, hours or insight lines instead. The medium widget's day list now gets the
width its rows need instead of half; at 250dp wide an even split had shrunk the text to 60%.

**Checked:** `test` (226/226, including 8 new `WidgetFitTest` cases), and on the Pixel: the
medium widget on the real home screen in the monospace font now shows the city, temperature,
three insight lines and all five days with both temperatures in full. `WidgetQaActivity`
renders of every size (2×2 at 110 and 170dp, 4×2 at 250 and 350dp wide, 5×2, 4×3, 4×4 at 250
and 350dp) show no cropped text; the tightest sizes show fewer rows (4×4 at 250dp with text
1.3×: five hours, two days). Three rounds of measuring were needed — the first height estimates
were 20–45% low. Known limit: a long word can still break mid-word in a narrow column (4×3:
"temper / atures"). The small size hasn't been re-checked on the real home screen.

### Follow-up: bigger numbers and icons, "Today", three picker entries

**Reported:** the small widget wasn't legible — the temperature, the high/low and the condition
icons should be bigger; the medium list labelled today "Mon", which reads as another day; and the
widget picker offered only one entry, so every widget arrived as 2×2 and had to be resized.

**Done:**
- The small widget is now city, a 48sp temperature with the condition icon (40dp) beside it,
  and today's H/L at 15sp; the insight sentence shows only when there's room. The medium widget
  has the icon beside its 44sp temperature; day rows are 14sp with 21dp icons; the large
  widget's hours have 24dp icons and 15sp temperatures. `WidgetFit` drops the insight first,
  then the small widget's H/L, then its icon, before shrinking text past 80%.
- The medium list's first row says "Today" (room is reserved for five characters).
- Three receivers, each with its own provider XML (2×2, 4×2, 4×4) and picker label ("Weather ·
  small/medium/large"); all host the same `WeatherWidget`. `dumpsys appwidget` lists all three.
- In a medium left column too narrow for about ten characters the insight is left out — it was
  breaking mid-word.

**Checked:** `test` (226/226), and `WidgetQaActivity` renders on the Pixel of every size. Not
yet seen: the three entries in the Onyx launcher's picker, and the new sizes on the real home
screen.

