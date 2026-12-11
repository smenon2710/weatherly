package com.example.weatherly.data.advice

import com.example.weatherly.data.model.UnitSystem
import com.example.weatherly.data.model.WeatherData
import kotlin.math.roundToInt

/** The everyday questions Weatherly can answer locally, with no network call. */
enum class AdviceIntent { UMBRELLA, JACKET, WALKING, DRIVING, HIKING, CLOTHING }

/**
 * Turns the current forecast into short, practical advice using simple rules.
 * All thresholds reason in Celsius / km-h internally, but answers are phrased
 * in whatever units the user is viewing.
 */
object WeatherAdvisor {

    fun advise(intent: AdviceIntent, w: WeatherData, units: UnitSystem): String {
        // Temperature and wind units are separate since °C-with-mph (UnitSystem.HYBRID).
        val metric = units.isCelsius
        val kmh = !units.isMph
        val feelsC = toC(w.realFeelC ?: w.currentTempC, metric)
        val windK = toKmh(w.windKmh ?: 0, kmh)
        val gustK = toKmh(w.windGustKmh ?: w.windKmh ?: 0, kmh)
        val rainNext6 = rainNext6Hours(w)
        val rainLater = rainLaterToday(w)
        val rain = maxOf(rainNext6, rainLater)
        val code = w.currentIcon
        // Real signal, not just a WMO-code guess: `rain` above is a type-agnostic precipitation
        // probability (Open-Meteo doesn't distinguish rain from snow in it), so a high reading
        // used to tell people to grab an umbrella even when it was actually snowing. Checked first
        // in umbrella() so that case gets the right advice instead.
        val isSnowy = (w.currentSnowfall ?: 0.0) > 0.0 ||
            w.hourlySnowfall.take(3).sum() > 0.0 ||
            isSnowOrIce(code)
        val ctx = Ctx(w, units, metric, feelsC, windK, gustK, rain, rainNext6, rainLater, code, isSnowy)

        return when (intent) {
            AdviceIntent.UMBRELLA -> umbrella(ctx)
            AdviceIntent.JACKET -> jacket(ctx)
            AdviceIntent.WALKING -> walking(ctx)
            AdviceIntent.DRIVING -> driving(ctx)
            AdviceIntent.HIKING -> hiking(ctx)
            AdviceIntent.CLOTHING -> clothing(ctx)
        }
    }

    private val UMBRELLA_RE = Regex("\\bumbrella\\b")
    private val JACKET_RE = Regex("\\b(jacket|coat)\\b")
    private val WALKING_RE = Regex("\\b(walk|walking|jog|jogging|run|running)\\b")
    private val DRIVING_RE = Regex("\\b(driv(e|ing)|road|commute|commuting)\\b")
    private val HIKING_RE = Regex("\\b(hik(e|ing)|trail)\\b")
    private val CLOTHING_RE = Regex("\\b(wear|outfit|clothes|clothing)\\b")

    // Local answers describe right now; a question about another time is left to the LLM.
    // Parts of the day too: "umbrella for dinner out this evening?" got a right-now answer (100%
    // rain at 1 AM) for an evening that was dry (2026-12-07).
    private val OTHER_TIME_FRAME_RE = Regex(
        "\\b(tomorrow|tonight|later|week|weekend|(mon|tues|wednes|thurs|fri|satur|sun)day|" +
            "best day|which day|what day|morning|afternoon|evening|overnight|noon|midnight)\\b"
    )

    /**
     * Matches free-form chat text to the same six local intents the quick-suggestion chips
     * already answer for free — lets a *typed* "should I bring an umbrella today?" get the
     * identical zero-latency, zero-cost local answer the chip gives, instead of always paying
     * for an LLM call. Reserves the LLM for genuinely open-ended questions (multi-day planning,
     * comparisons, anything combining more than one topic) per the direction logged in
     * IMPROVEMENTS.md's "AI Chat — Keep, but Tighten LLM Usage" section.
     *
     * Deliberately conservative on two axes, both aimed at not misrouting a question that
     * actually needs LLM synthesis: (1) only a short message (≤12 words) is considered at all —
     * a longer message is far more likely to be a compound or nuanced question ("should I bring
     * an umbrella or just reschedule the hike, and what about Thursday?") that a single-intent
     * rule-based answer would only half-address; (2) intents are checked in a fixed priority
     * order and the first match wins, so a message mentioning two keywords still gets exactly one
     * (predictable, if not necessarily the "best") local answer rather than an ambiguous one.
     * A message naming another time frame ("tomorrow", "this week", a weekday, "best day") is
     * never routed locally, since every local answer is about current conditions — "Best day this
     * week for a long run?" used to match "run" and get a right-now walking answer.
     * Not tuned against a large real corpus of user phrasing — a reasonable first cut, expected
     * to need revisiting once real usage shows what gets misrouted either direction.
     */
    fun matchIntent(text: String): AdviceIntent? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.split(Regex("\\s+")).size > 12) return null
        val t = trimmed.lowercase()
        if (OTHER_TIME_FRAME_RE.containsMatchIn(t)) return null
        return when {
            UMBRELLA_RE.containsMatchIn(t) -> AdviceIntent.UMBRELLA
            JACKET_RE.containsMatchIn(t) -> AdviceIntent.JACKET
            WALKING_RE.containsMatchIn(t) -> AdviceIntent.WALKING
            DRIVING_RE.containsMatchIn(t) -> AdviceIntent.DRIVING
            HIKING_RE.containsMatchIn(t) -> AdviceIntent.HIKING
            CLOTHING_RE.containsMatchIn(t) -> AdviceIntent.CLOTHING
            else -> null
        }
    }

    private val WEATHER_WORDS = listOf(
        "weather", "rain", "rainy", "drizzle", "snow", "snowy", "sun", "sunny", "cloud", "cloudy",
        "storm", "thunderstorm", "lightning", "wind", "windy", "gust", "temperature", "temp",
        "hot", "cold", "warm", "cool", "humid", "humidity", "forecast", "degree", "umbrella",
        "jacket", "coat", "hike", "hiking", "walk", "walking", "jog", "jogging", "run", "running",
        "drive", "driving", "outside", "outdoor", "outdoors", "pack", "packing", "trip", "travel",
        "vacation", "weekend", "tomorrow", "tonight", "today", "this week", "uv", "aqi",
        "air quality", "pollen", "flood", "hurricane", "tornado", "fog", "mist", "ice", "icy",
        "frost", "sunrise", "sunset", "moon", "tide", "pressure", "visibility", "dew point",
        "clothes", "clothing", "wear", "gear", "climate"
    )

    private val OFF_TOPIC_SIGNALS = listOf(
        "capital of", "president of", "prime minister", "translate", "write a poem",
        "write a story", "write code", "write a function", "python code", "javascript",
        "html code", "css code", "sql query", "recipe for", "who is the ceo", "who won",
        "define ", "meaning of life", "tell me a joke", "song lyrics", "movie review",
        "stock price", "sports score", "solve this equation", "math problem", "homework help",
        "essay about", "summarize this", "current time in"
    )

    /**
     * A conservative denylist for messages that are almost certainly unrelated to weather at all
     * — general trivia, coding help, translation, etc. — so they never reach the LLM in the first
     * place. Distinct in approach from [matchIntent]'s allowlist: allowlisting risks rejecting a
     * legitimate weather question phrased unusually, but this only blocks a message that matches
     * a strong "definitely not weather" signal AND contains no weather-adjacent word at all — a
     * borderline/ambiguous message still falls through to the LLM (today's existing behavior)
     * rather than risk mishandling a real question. Exists because `ChatRepository.systemPrompt()`'s
     * existing topic-scope rule already declines these politely, but only after spending a real,
     * billed OpenRouter call to do it — this stops that call from ever going out.
     */
    fun isObviouslyOffTopic(text: String): Boolean {
        val t = text.trim().lowercase()
        if (t.isEmpty()) return false
        if (WEATHER_WORDS.any { t.contains(it) }) return false
        return OFF_TOPIC_SIGNALS.any { t.contains(it) }
    }

    private data class Ctx(
        val w: WeatherData,
        val units: UnitSystem,
        val metric: Boolean,
        val feelsC: Int,
        val windK: Int,
        val gustK: Int,
        // The larger of the two windows below: what the advice is decided on.
        val rain: Int,
        val rainNext6: Int,
        val rainLater: Int,
        val code: Int,
        val isSnowy: Boolean
    ) {
        val feelsLabel = "${w.realFeelC ?: w.currentTempC}${units.tempLabel}"
        val tempLabel = "${w.currentTempC}${units.tempLabel}"
        val windLabel = w.windKmh?.let { "$it ${w.windUnit}" } ?: "calm"
        // The user's own gust value and unit — gustK is converted for the thresholds only.
        val gustLabel = "${w.windGustKmh ?: w.windKmh ?: 0} ${w.windUnit}"
        // Every rain figure says which window it covers (C3). The chat strip shows the next 6
        // hours only ("5% rain in 6h"); an answer quoting today's later peak as a bare "22% chance
        // of rain" read as a contradiction right under it.
        private val laterIsHigher = rainLater > rainNext6
        /** e.g. "22% later today, 5% in the next 6 hours" or "5% in the next 6 hours". */
        val rainFigure: String =
            if (laterIsHigher) "$rainLater% later today, $rainNext6% in the next 6 hours"
            else "$rainNext6% in the next 6 hours"
        /** e.g. "a 22% chance of rain later today (5% in the next 6 hours)". */
        val rainPhrase: String =
            if (laterIsHigher) "a $rainLater% chance of rain later today ($rainNext6% in the next 6 hours)"
            else "a $rainNext6% chance of rain in the next 6 hours"
        // Visibility comes in the user's distance unit; the threshold is in km.
        val visibilityKm: Double? = w.visibility?.let {
            if (w.visibilityUnit == UnitSystem.IMPERIAL.distanceLabel) it * 1.609344 else it.toDouble()
        }
    }

    private fun umbrella(c: Ctx): String {
        if (isThunder(c.code)) return "Thunderstorms around, so rain is likely — take a waterproof layer, " +
            "and note an umbrella won't help much if it's gusty (winds ${c.windLabel})."
        // Checked before the rain-percentage logic below: that percentage is a type-agnostic
        // "chance of precipitation" and would otherwise tell someone to grab an umbrella for snow.
        if (c.isSnowy) return "It's snow, not rain, so an umbrella won't do much good — wear waterproof " +
            "boots and watch your footing instead."
        val windNote = if (c.windK >= 35) ", though with winds around ${c.windLabel} a rain jacket may hold up better." else "."
        return when {
            // Raining now: a low forecast figure next to "high chance" read as nonsense.
            isRainCode(c.code) && c.rain < 60 -> "Yes — it's raining now. Take an umbrella$windNote"
            c.rain >= 60 || isRainCode(c.code) ->
                "Yes — there's a high chance of rain (${c.rainFigure}). Take an umbrella$windNote"
            c.rain in 30..59 ->
                "Maybe — ${c.rainPhrase}, so a compact umbrella is worth keeping with you."
            else ->
                "Probably not needed — only ${c.rainPhrase}. You can likely leave the umbrella at home."
        }
    }

    private fun jacket(c: Ctx): String {
        val base = when {
            c.feelsC < 0 -> "It feels like ${c.feelsLabel} — a heavy coat, plus a hat and gloves."
            c.feelsC < 8 -> "It feels like ${c.feelsLabel} — a warm jacket is a good idea."
            c.feelsC < 15 -> "It feels like ${c.feelsLabel} — a light jacket or a couple of layers should be comfortable."
            c.feelsC < 22 -> "It feels like ${c.feelsLabel} — pleasant; maybe a light layer for the evening."
            else -> "It feels like ${c.feelsLabel} — no jacket needed, light clothing is fine."
        }
        val extra = when {
            c.isSnowy -> " It's snow, not rain — go for something waterproof and insulated."
            c.rain >= 50 -> " Go for something water-resistant given the precipitation chance (${c.rainFigure})."
            c.windK >= 35 -> " A windproof layer would help with the breeze (${c.windLabel})."
            else -> ""
        }
        return base + extra
    }

    private fun walking(c: Ctx): String {
        if (isThunder(c.code)) return "Best to hold off — there are thunderstorms about. Wait until they pass before heading out."
        val cautions = buildList {
            if (c.isSnowy) add("snow underfoot, so watch your footing")
            else if (c.rain >= 50) add(c.rainPhrase)
            if (c.feelsC >= 30) add("it's hot at ${c.feelsLabel}, so hydrate and take it easy")
            if (c.feelsC <= 2) add("it's cold at ${c.feelsLabel}, so wrap up well")
            if (c.gustK >= 45) add("gusty winds")
            if ((c.w.aqi ?: 0) > 150) add("poor air quality (AQI ${c.w.aqi})")
            if ((c.w.uvIndex ?: 0) >= 8 && c.w.isDay) add("very high UV — wear sunscreen")
        }
        return if (cautions.isEmpty()) {
            "Good conditions for a walk or jog — feels like ${c.feelsLabel}, low precipitation chance (${c.rainFigure}), and winds are ${c.windLabel}."
        } else {
            "Doable, but keep in mind " + cautions.joinToString(", and ") +
                ". Otherwise it feels like ${c.feelsLabel} with winds ${c.windLabel}."
        }
    }

    private fun driving(c: Ctx): String {
        val hazards = buildList {
            if (isFog(c.code) || (c.visibilityKm ?: 99.0) <= 2.0) add("reduced visibility — use low-beam headlights and slow down")
            // c.isSnowy also catches snow arriving in the next few hours, not just the current
            // icon, unlike a bare isSnowOrIce(c.code) check.
            if (c.isSnowy) add("snow or ice is possible, so roads may be slippery — leave extra braking distance")
            if (c.rain >= 60 || c.code in 63..65 || c.code == 82) add("wet roads from heavy rain — ease off the speed")
            if (isThunder(c.code)) add("thunderstorms can bring sudden downpours and poor visibility")
            if (c.gustK >= 55) add("strong gusts (${c.gustLabel}) — watch for crosswinds on open stretches")
        }
        return if (hazards.isEmpty()) {
            "Conditions look fine for driving — visibility is good and roads should be clear. Usual care is enough."
        } else {
            "Drive with care: " + hazards.joinToString("; ") + "."
        }
    }

    private fun hiking(c: Ctx): String {
        if (isThunder(c.code)) return "Not a good day for a hike — thunderstorms make exposed trails risky. Save it for clearer weather."
        val notes = buildList {
            if (c.isSnowy) add("snow could make trails icy or hard to follow — waterproof boots and poles help")
            else if (c.rain >= 50) add("rain (${c.rainFigure}) could mean muddy, slippery trails")
            if (c.feelsC >= 30) add("it's hot (${c.feelsLabel}) — start early, carry plenty of water")
            if (c.feelsC <= 2) add("it's cold (${c.feelsLabel}) — layer up and watch for ice")
            if ((c.w.uvIndex ?: 0) >= 8) add("UV is very high — hat, sunglasses and sunscreen")
            if (c.gustK >= 45) add("gusty winds on exposed ridges")
        }
        val daylight = c.w.sunset?.let { " Daylight lasts until about $it." } ?: ""
        return if (notes.isEmpty()) {
            "Great day for a hike — feels like ${c.feelsLabel}, low precipitation chance (${c.rainFigure}), and manageable winds.$daylight"
        } else {
            "You can hike, just plan for " + notes.joinToString(", and ") + ".$daylight"
        }
    }

    private fun clothing(c: Ctx): String {
        val core = when {
            c.feelsC < 0 -> "Bundle up: heavy coat, hat, gloves and a scarf."
            c.feelsC < 8 -> "Dress warm: a proper jacket over a sweater."
            c.feelsC < 15 -> "Go for layers — a light jacket you can take off as it warms."
            c.feelsC < 22 -> "Comfortable in a t-shirt with a light layer for later."
            c.feelsC < 28 -> "Light, breathable clothing is ideal."
            else -> "Keep it light and airy, and stay hydrated — it's warm out."
        }
        val adds = buildList {
            if (c.isSnowy) add("it's snow rather than rain — waterproof, insulated boots are worth it")
            else if (c.rain >= 50) add("bring a waterproof layer (precipitation chance ${c.rainFigure})")
            if ((c.w.uvIndex ?: 0) >= 8 && c.w.isDay) add("add sunglasses and sunscreen for the strong sun")
            if (c.windK >= 35) add("a windproof layer for the breeze")
        }
        val tail = if (adds.isEmpty()) "" else " Also " + adds.joinToString(", and ") + "."
        return "It feels like ${c.feelsLabel} right now. $core$tail"
    }

    // --- helpers ----------------------------------------------------------
    /** Peak chance over the next 6 hours: the same figure the chat strip shows ("in 6h"). */
    internal fun rainNext6Hours(w: WeatherData): Int =
        w.hourly.take(6).mapNotNull { it.precipChance }.maxOrNull() ?: 0

    /** Today's peak over the hours still left today (WeatherRepository already trims elapsed
     * hours from today's precipProbMax). */
    private fun rainLaterToday(w: WeatherData): Int = w.daily.firstOrNull()?.precipProbMax ?: 0

    private fun toC(v: Int, metric: Boolean): Int =
        if (metric) v else ((v - 32) * 5.0 / 9.0).roundToInt()

    private fun toKmh(v: Int, metric: Boolean): Int =
        if (metric) v else (v * 1.609).roundToInt()

    private fun isRainCode(code: Int) =
        code in 51..67 || code in 80..82
    private fun isSnowOrIce(code: Int) =
        code in 71..77 || code in 85..86 || code in 66..67
    private fun isThunder(code: Int) = code in 95..99
    private fun isFog(code: Int) = code == 45 || code == 48
}
