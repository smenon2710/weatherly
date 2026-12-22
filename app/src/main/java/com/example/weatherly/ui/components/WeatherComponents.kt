package com.example.weatherly.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import kotlinx.coroutines.delay
import androidx.compose.runtime.produceState
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherly.util.placeHourOfDay
import com.example.weatherly.util.daylight
import com.example.weatherly.util.durationText
import com.example.weatherly.util.clockHour
import com.example.weatherly.util.dayLengthMinutes
import com.example.weatherly.util.daylightTrend
import com.example.weatherly.util.nwsAreaList
import com.example.weatherly.util.nwsSections
import com.example.weatherly.util.precipWord
import com.example.weatherly.data.advice.BriefingSection
import com.example.weatherly.data.model.AlertSeverity
import com.example.weatherly.data.model.DayEntry
import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.MetricChart
import com.example.weatherly.data.model.TideEvent
import com.example.weatherly.data.model.TideType
import com.example.weatherly.data.model.TipTone
import com.example.weatherly.data.model.TrackedAlert
import com.example.weatherly.data.model.WeatherAlert
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.data.advice.RespiratoryLevels
import com.example.weatherly.util.PressureTrend
import com.example.weatherly.util.DRY_AIR_G_PER_KG
import com.example.weatherly.util.HUMID_AIR_G_PER_KG
import com.example.weatherly.util.MOISTURE_SCALE_MAX
import com.example.weatherly.util.airMoistureNow
import com.example.weatherly.util.moistureBand
import com.example.weatherly.util.moistureNote
import com.example.weatherly.util.moistureValue
import com.example.weatherly.util.PoorVisibility
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import com.example.weatherly.data.advice.PrecipOutlook
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import com.example.weatherly.data.model.RespiratoryActivity
import com.example.weatherly.data.model.isCelsius
import com.example.weatherly.data.model.WeatherTip
import com.example.weatherly.ui.theme.LocalBigTemperatureFont
import com.example.weatherly.ui.theme.LocalIsDarkTheme
import com.example.weatherly.util.windAdvisory
import com.example.weatherly.util.windToKmh
import com.example.weatherly.util.MoonCalculator
import com.example.weatherly.util.rememberLocalTimeText
import com.example.weatherly.util.skyColor

// --- Colours resolved from the active Material 3 colour scheme ---
val AppBackground: Color @Composable get() = MaterialTheme.colorScheme.background
val TextPrimary: Color @Composable get() = MaterialTheme.colorScheme.onBackground
val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

// --- Muted pastel accent family (names kept; values softened) ---
val Cyan = Color(0xFF6B86A3)    // dusty blue — the primary accent
val Amber = Color(0xFFC8A86A)   // muted sand
val Coral = Color(0xFFC18A92)   // muted rose
val Green = Color(0xFF8AA68C)   // muted sage
// Was previously an exact duplicate of Cyan (#6B86A3) — every other named token here is a
// distinct hue, but precipitation callouts (hourly/daily % badges, Visibility tile) shared the
// app's single primary accent color, so "this is rain-related data" and "this is the app's
// generic brand/action color" were visually the same signal. A dusty periwinkle keeps the same
// muted family and still reads as "blue = precipitation" without doubling as the primary accent.
val Indigo = Color(0xFF7B88BC)  // dusty periwinkle — distinct from the primary accent
val Purple = Color(0xFF9C8AA8)  // muted mauve
val Orange = Color(0xFFC0876B)  // muted clay
val Teal = Color(0xFF6FA39B)    // muted teal

// Thresholds are calibrated in Celsius. WeatherData's "C"-suffixed fields (see the field-naming
// caveat in CLAUDE.md) actually hold values in the user's *current* unit system, not always
// Celsius — callers must convert to true Celsius first (see WeatherAdvisor.toC for the same
// pattern) or a Fahrenheit reading skews uniformly into the "hot" bucket, making the whole 7-day
// range bar read reddish-orange in °F and yellowish in °C for the exact same real temperatures.
internal fun tempColor(celsius: Int): Color = when {
    celsius <= 0 -> Color(0xFF7FA8C9)
    celsius <= 8 -> Color(0xFF8FB6C2)
    celsius <= 15 -> Color(0xFF93B58C)
    celsius <= 22 -> Color(0xFFCBB36B)
    celsius <= 28 -> Color(0xFFCD9A6B)
    else -> Color(0xFFC58587)
}



internal fun toCelsius(v: Int, metric: Boolean): Int =
    if (metric) v else ((v - 32) * 5.0 / 9.0).roundToInt()

/**
 * Returns a two-stop vertical gradient: a sky tone for the weather condition
 * at top, fading to the app background at the bottom so the hero section
 * blends seamlessly into the card area below.
 *
 * Dark-mode stops are deliberately lighter/more saturated than a naive "darken the light color"
 * pass would produce. The background itself is already a deep navy (#0F1923), so the original
 * dark stops here (mostly within a few RGB steps of the background) rendered the hero as a flat,
 * nearly gradient-less navy rectangle for every condition except thunder and clear-night —
 * losing the "shifts with the sky" identity that reads clearly in light mode. Each stop keeps
 * light mode's hue family but is recalibrated for a visible lift off the background, same as
 * light mode's stops are clearly lifted off the cream background.
 *
 * The sky-color selection itself lives in [com.example.weatherly.util.skyColor] — a plain,
 * non-@Composable function — so the home-screen widget (Glance, no MaterialTheme) can share the
 * exact same WMO-code thresholds and calibration instead of maintaining a second copy.
 */
@Composable
fun conditionGradient(code: Int, isDay: Boolean, timezone: String? = null): List<Color> {
    val isDark = LocalIsDarkTheme.current
    val base = MaterialTheme.colorScheme.background
    return listOf(skyColor(code, isDay, isDark, timezone), base)
}

/**
 * Hero text colors, calibrated against the actual [WeatherBackground] scene behind them rather
 * than the fixed [TextPrimary]/[TextSecondary] app-wide tokens `CurrentHeader` used to take
 * directly. Found via an on-device light-mode screenshot at a real location (Franklin Park, NJ,
 * Overcast) and confirmed by sampling actual rendered pixels, not guessing: two distinct failure
 * modes, both light-theme-only (dark theme's own sky stops are already recalibrated dark enough —
 * see `conditionGradient`'s doc comment — that the fixed dark-theme text holds up fine as-is):
 *
 * 1. Night/thunder/tornado/hurricane/volcanic-ash skies are deliberately DARK even in light theme
 *    (weather doesn't get lighter because the user's app theme is light) — measured contrast of
 *    fixed dark [TextPrimary] against light-mode Thunder's sky (`0xFF3A2F50`) was ~1.1:1,
 *    effectively invisible.
 * 2. Overcast/fog/mist/haze skies render as a flat, desaturated near-gray (`OVERCAST`'s gray rect
 *    blended over the sky gradient measured at RGB ~(193,195,195) in a real screenshot) —
 *    [TextPrimary] still contrasts fine there (near-black holds up against almost anything light),
 *    but [TextSecondary] (`onSurfaceVariant`, a mid-gray) measured only ~2.2:1 against it, well
 *    under WCAG's 4.5:1 floor for body text — a gray-on-gray problem, not a "too dark" one.
 *
 * On a light backdrop (the common case), [TextPrimary] is unchanged; the secondary tone is a
 * dedicated, purpose-tuned `0xFF233A4F` — a darker slate-navy than the `0xFF3F5670` "ink" this
 * used to borrow from [tipColors]'s RAIN tone/`drawRain`'s light-mode ink (still used there
 * unchanged; this got its own value instead of a shared one once the reused tone turned out
 * under-threshold here). The old value measured only ~4.3:1 against Overcast's near-gray sky —
 * *below* WCAG's 4.5:1 floor for body text despite the doc above calling it fixed, because it was
 * never actually re-measured against Overcast specifically, just carried over from a different
 * context (a solid tinted pill background) where 4.3:1 happened to be the reported worst case
 * without anyone confirming it cleared the floor. `0xFF233A4F` computes to ~6.5:1 against that
 * same Overcast gray (RGB ~193,195,195) — real margin, not another borderline value — and higher
 * still against every lighter/more-saturated backdrop in the light-scene range. On a dark
 * backdrop, both colors borrow the dark theme's own `onBackground`/`onSurfaceVariant` pair
 * verbatim — already calibrated for exactly this contrast requirement, confirmed at ~4.3–12:1
 * against Thunder's and Night's dark skies.
 */
@Composable
fun heroTextColors(heroBackdropIsDark: Boolean): Pair<Color, Color> {
    val isDark = LocalIsDarkTheme.current
    return when {
        isDark -> TextPrimary to TextSecondary
        // The secondary tone was 0xFF8A9BAD (dark theme's onSurfaceVariant), but the dark sky fades
        // toward the cream background by the H/L and feels-like lines: on a rainy night in Tokyo it
        // measured about 2:1 there (versionCode 19 smoke test). 0xFFDCE3EA is about 4.6:1 at that
        // point and still a step below the primary tone.
        heroBackdropIsDark -> Color(0xFFE0E6ED) to Color(0xFFDCE3EA)
        else -> TextPrimary to Color(0xFF233A4F)
    }
}

/**
 * One step heavier than [base], for hero text in light theme only. Dark text on a light
 * background reads visually thinner at the same nominal weight than light text on a dark
 * background does — a real optical effect (irradiation: a bright surround makes a dark shape look
 * smaller/thinner than the identical shape reversed), not a rendering bug — so the hero's already-
 * light weights (Thin display numeral, Light wordmark, Normal body) read as noticeably "weak" in
 * light theme even once color contrast is fixed (see `heroTextColors`), while the same weights
 * look fine in dark theme's light-on-dark rendering. User-reported, confirmed by direct comparison
 * with dark theme rather than assumed. Dark theme returns [base] unchanged.
 */
@Composable
fun heroWeight(base: FontWeight): FontWeight {
    if (LocalIsDarkTheme.current) return base
    return when (base) {
        FontWeight.Thin -> FontWeight.ExtraLight
        FontWeight.ExtraLight -> FontWeight.Light
        FontWeight.Light -> FontWeight.Normal
        FontWeight.Normal -> FontWeight.Medium
        FontWeight.Medium -> FontWeight.SemiBold
        else -> base
    }
}

// Soft tinted pill — light pastels in light mode, dark tints with contrasting text in dark mode.
@Composable
private fun tipColors(tone: TipTone): Pair<Color, Color> {
    val isDark = LocalIsDarkTheme.current
    return when (tone) {
        TipTone.HOT ->
            if (isDark) Color(0xFF2C1A06) to Color(0xFFE8BE7A)
            else Color(0xFFEFE4D0) to Color(0xFF6E5C3C)
        TipTone.RAIN ->
            if (isDark) Color(0xFF0D1E2E) to Color(0xFF7FA8C9)
            else Color(0xFFDCE6EF) to Color(0xFF3F5670)
        TipTone.SNOW ->
            if (isDark) Color(0xFF0F1F2C) to Color(0xFF8AB8CF)
            else Color(0xFFE2ECF1) to Color(0xFF3F5670)
        TipTone.COLD ->
            if (isDark) Color(0xFF1A1828) to Color(0xFF9C96BE)
            else Color(0xFFE4E2EF) to Color(0xFF4C4A66)
        TipTone.WIND ->
            if (isDark) Color(0xFF0E1F1C) to Color(0xFF7AB8A8)
            else Color(0xFFDDEAE6) to Color(0xFF3E5A52)
        TipTone.NICE ->
            if (isDark) Color(0xFF0F1E10) to Color(0xFF8AB88E)
            else Color(0xFFE3EBDD) to Color(0xFF4C5A40)
        TipTone.NEUTRAL ->
            if (isDark) Color(0xFF1A1810) to TextPrimary
            else Color(0xFFEAE6DE) to TextPrimary
    }
}

/**
 * Three visual tiers (the 5-value [AlertSeverity] enum still drives sort order and the detail
 * sheet). Deliberately NOT a stock red/orange/amber/blue safety palette — every hue here is
 * either reused from an existing design-system token or, where genuinely new, rooted in the
 * app's own warm-cream/deep-navy register so it reads as "this app's danger color" rather than
 * an imported web-safety swatch.
 */
@Composable
private fun alertColors(severity: AlertSeverity): Pair<Color, Color> {
    val isDark = LocalIsDarkTheme.current
    return when (severity) {
        // The one genuinely new hue in the app: a warm rust/oxblood rather than a clinical
        // fire-engine red, so it still sits in the same "dusty, warm" family as everything else.
        AlertSeverity.EXTREME, AlertSeverity.SEVERE ->
            if (isDark) Color(0xFF2E1610) to Color(0xFFE8927A)
            else Color(0xFFF5E3DE) to Color(0xFF9C3B26)
        // Reuses the launcher icon's warm-gold (#E0B15C) — the app's own "advisory" register.
        AlertSeverity.MODERATE ->
            if (isDark) Color(0xFF2E2210) to Color(0xFFE0B15C)
            else Color(0xFFF3E6CC) to Color(0xFF8A5A1E)
        // Least urgent — borrows the existing RAIN tip tone verbatim rather than inventing a
        // separate "info gray."
        AlertSeverity.MINOR, AlertSeverity.UNKNOWN ->
            if (isDark) Color(0xFF0D1E2E) to Color(0xFF7FA8C9)
            else Color(0xFFDCE6EF) to Color(0xFF3F5670)
    }
}

/** Corner radius of every card (2026-12-14: 30dp, up from 22dp — user-chosen after a trial on the
 * 7-day card). Use [GlassCard]'s default rather than passing a corner. */
val CardCorner = 30.dp

/** Top corners of the bottom sheets (detail sheets, locations), matching the cards. */
val SheetShape = RoundedCornerShape(topStart = CardCorner, topEnd = CardCorner)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    fill: Color = Color.Unspecified,
    corner: Dp = CardCorner,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val surface = MaterialTheme.colorScheme.surface
    // Light mode: soft 1dp shadow keeps cards airy; dark mode: 6dp lifts them off the background.
    val elevation = if (isDark) 6.dp else 1.dp
    val stroke = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.10f else 0.07f)
    // Cards are always fully opaque. A translucent "frosted glass" fill over WeatherBackground's
    // animated scene was tried and reverted — real glassmorphism needs actual blur (RenderEffect,
    // API 31+), not just alpha; alpha-blending a near-white light-mode fill over a busy animated
    // background instead produced a visibly patchy card with seams at the rounded corners (worse
    // in light mode — dark-on-dark blends forgivingly, light-on-colored doesn't), confirmed via a
    // real device screenshot. The animated background still shows in the hero and in the gaps
    // between/around cards; cards themselves are solid.
    val actualFill = if (fill == Color.Unspecified) surface else fill
    val shape = RoundedCornerShape(corner)
    var m = modifier
        .shadow(elevation = elevation, shape = shape, clip = false)
        .clip(shape)
        .background(actualFill)
        .border(1.dp, stroke, shape)
    if (onClick != null) m = m.clickable { onClick() }
    m = m.padding(16.dp)
    Box(m) { content() }
}

@Composable
private fun SectionLabel(icon: ImageVector, text: String, tint: Color, onBackdrop: Boolean = false) {
    // [onBackdrop]: a heading between cards sits on the animated sky, which runs from dark to
    // light down the screen, so no one text colour reads everywhere (light theme, rainy night:
    // "ATMOSPHERE" all but vanished, versionCode 19 smoke test). A small pill in the card colour
    // gives it the same background as the cards.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = if (onBackdrop) Modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp) else Modifier
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text.uppercase(),
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
fun CurrentHeader(
    data: WeatherData,
    textColor: Color,
    subColor: Color,
    modifier: Modifier = Modifier,
    onLocationClick: (() -> Unit)? = null,
    onForecastClick: () -> Unit = {},
    // Opens the Feels like sheet (V1, versionCode 20: the full-width Feels Like card repeated
    // this line further down, so it was removed and its sheet is reached from here instead).
    onFeelsLikeClick: (() -> Unit)? = null
) {
    // WeatherBackground is an *animated* scene (moving rain/cloud/snow particles), not a flat
    // color, so a locally lighter patch behind a specific letter can still wash out text even
    // when heroTextColors' flat-color contrast math looks solid — user-reported still-hard-to-
    // read H/L and feels-like across multiple real locations/conditions even after that contrast
    // was raised well past WCAG's floor. A subtle drop shadow gives a guarantee flat-color
    // contrast can't: legible against literally any pixel behind it, the same technique other
    // weather apps use for hero text over photographic/animated skies. Scoped to H/L and feels-
    // like specifically, the two lines actually reported as hard to read, rather than applied
    // hero-wide.
    val heroTextShadow = Shadow(color = Color.Black.copy(alpha = 0.35f), offset = Offset(0f, 1f), blurRadius = 6f)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Location — small caps, light weight, recedes so temperature can lead. Explicit
        // textAlign is required, not cosmetic: without it, a long name that wraps to two lines
        // (e.g. "Franklin Park, New Jersey") left-justifies its second line inside the
        // auto-sized text box, which reads as the whole block being left-aligned even though the
        // box itself is centered in the column.
        // The place name is also the place picker (versionCode 19, replacing the pin icon in the
        // top bar): one tap opens saved places, as before, on a bigger target. The ▾ says it's
        // tappable; the name may wrap, so the arrow sits after it rather than taking a fixed slot.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .then(
                    if (onLocationClick != null) Modifier.clickable(
                        onClickLabel = "Change place",
                        role = Role.Button,
                        onClick = onLocationClick
                    ) else Modifier
                )
                .padding(vertical = 6.dp)
        ) {
            Text(
                data.locationName.uppercase(),
                color = subColor,
                fontSize = 12.sp,
                fontWeight = heroWeight(FontWeight.Medium),
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (onLocationClick != null) {
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = subColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        // Local time for the viewed place, not the device's own clock — most useful for a
        // searched/distant city, but shown for every place with timezone data for consistency.
        rememberLocalTimeText(data.timezone)?.let {
            Text(
                it,
                color = subColor.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = heroWeight(FontWeight.Normal),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(4.dp))
        // Condition + glyph on the same line — supporting context, not the hero
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(code = data.currentIcon, isDay = data.isDay, size = 20.dp)
            Spacer(Modifier.width(6.dp))
            Text(data.condition, color = subColor, fontSize = 15.sp, fontWeight = heroWeight(FontWeight.Normal))
        }
        // Temperature — the undisputed hero. Used to grow a pulsing ring when pressureDropAlert
        // was set, but that made the same "pressure falling" signal appear twice — once as this
        // ring, once as a plain sentence in the insight list below — and the ring itself was
        // user-reported as unreadable visual noise rather than useful. Removed; the text insight
        // alone now carries this signal.
        Text(
            "${data.currentTempC}°", color = textColor, fontSize = 96.sp, fontWeight = heroWeight(FontWeight.Thin),
            fontFamily = LocalBigTemperatureFont.current
        )
        // H/L and feels-like as compact secondary info
        Text(
            "H:${data.highTodayC}°  ·  L:${data.lowTodayC}°",
            color = subColor,
            fontSize = 15.sp,
            fontWeight = heroWeight(FontWeight.Normal),
            style = LocalTextStyle.current.copy(shadow = heroTextShadow)
        )
        data.realFeelC?.let {
            // A chevron says it opens something, like the place name's ▾ above.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (onFeelsLikeClick != null) Modifier.clickable(
                            onClickLabel = "Feels like details",
                            role = Role.Button,
                            onClick = onFeelsLikeClick
                        ) else Modifier
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    "Feels like $it°",
                    color = subColor,
                    fontSize = 13.sp,
                    fontWeight = heroWeight(FontWeight.Normal),
                    style = LocalTextStyle.current.copy(shadow = heroTextShadow)
                )
                if (onFeelsLikeClick != null) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = subColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        (data.headline ?: data.comparedToYesterday)?.let {
            Spacer(Modifier.height(10.dp))
            // Tappable — the tap-to-expand half of the glanceable-AI treatment (see the
            // temperature ring above for the ambient half). Opens the same summary in a larger,
            // dedicated sheet via DetailSheet.Forecast rather than only this compact pill.
            // The leading sparkle is a deliberate tap affordance (user-reported: the pill read as
            // static text, not something to tap) — same AutoAwesome icon used for "this is an
            // AI-synthesized insight" elsewhere (chat FAB, this same sheet's own header icon), so
            // it signals both "there's more" and "this was generated for you" at once.
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onForecastClick() }
                    .background(textColor.copy(alpha = 0.10f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(it, color = textColor, fontSize = 12.sp, fontWeight = heroWeight(FontWeight.Normal))
            }
        }
    }
}

@Composable
fun TipBanner(tip: WeatherTip, modifier: Modifier = Modifier) {
    val (_, fg) = tipColors(tip.tone)
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            .background(fg.copy(alpha = if (isDark) 0.08f else 0.10f))
            .drawBehind { drawRect(color = fg, size = Size(4.dp.toPx(), size.height)) }
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(tipIcon(tip.tone), contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(tip.text, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

/**
 * A concise, single-line, never-truncated stand-in for NWS's own (often long) headline prose —
 * e.g. "3:45 PM – Tomorrow, 12:00 AM". NWS legitimately issues multiple same-named advisories for
 * one point (day-by-day reissuance, or overlapping zone coverage for border locations), and the
 * raw headline text is the only thing that visually distinguished them before this — but at 1-2
 * lines before ellipsizing, the "until X" time that actually differs between them was often the
 * exact part that got cut off, making genuinely different advisories look like duplicates.
 */
private fun alertTimeWindow(alert: WeatherAlert): String? {
    val eff = alert.effectiveLabel
    val exp = alert.expiresLabel
    return when {
        eff != null && exp != null -> "$eff – $exp"
        exp != null -> "Until $exp"
        eff != null -> "Since $eff"
        else -> null
    }
}

/**
 * A single-line severity strip — the app's original full-card treatment (icon + bold title +
 * subtitle + chevron, same [GlassCard] language as every other surface) went through two earlier
 * revisions trying to make it stand out as *unlike* the rest of the app (full-bleed/square,
 * placed above the hero) and both were reverted after user feedback that it looked foreign or
 * mistakable for an OS notification. This isn't a third attempt at that — it's a different axis
 * of change (smaller, not different-looking): the same [TipBanner] left-accent-bar language
 * already established and accepted elsewhere in this app, sized to one line instead of the old
 * four-line block. Renders nothing when [alerts] is empty.
 *
 * Tapping goes straight to that alert's [DetailSheet.Alert] when there's exactly one; with
 * multiple active alerts it opens [DetailSheet.AlertList] (a chooser) instead of guessing which
 * one the user meant — the [SeverityDotCluster] one dot per alert, each colored by that alert's
 * own severity, is what lets someone gauge overall risk before tapping in, e.g. "one rust dot,
 * one gold dot" reads as "one severe hazard, one advisory" without opening anything. The leading
 * `AccountBalance` icon (a government building, not a warning triangle) is deliberate: it's the
 * same icon this card's old "NATIONAL WEATHER SERVICE" eyebrow used, so it still signals "this is
 * an official source, not app-generated content" without needing a spelled-out label line.
 */
@Composable
fun AlertBannerList(
    alerts: List<WeatherAlert>,
    modifier: Modifier = Modifier,
    onAlertClick: (WeatherAlert) -> Unit,
    onMoreClick: (List<WeatherAlert>) -> Unit
) {
    if (alerts.isEmpty()) return
    val primary = alerts.first()
    val (_, fg) = alertColors(primary.severity)
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            .background(fg.copy(alpha = if (isDark) 0.08f else 0.10f))
            .drawBehind { drawRect(color = fg, size = Size(4.dp.toPx(), size.height)) }
            .clickable { if (alerts.size > 1) onMoreClick(alerts) else onAlertClick(primary) }
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            primary.event, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        if (alerts.size > 1) {
            Spacer(Modifier.width(10.dp))
            SeverityDotCluster(alerts)
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            Icons.Filled.ChevronRight, contentDescription = "View advisory details",
            tint = fg.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)
        )
    }
}

/** One small dot per alert, colored by that alert's own severity — lets someone gauge overall
 * risk at a glance ("one rust dot, one gold dot") without tapping in. Caps the dot count so a
 * pathological number of simultaneous alerts can't crowd the single-line strip; the "+N" text
 * fallback mirrors the old "+N more" row's role for that edge case. */
@Composable
private fun SeverityDotCluster(alerts: List<WeatherAlert>, maxDots: Int = 4) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        alerts.take(maxDots).forEach { a ->
            val (_, dotColor) = alertColors(a.severity)
            Box(Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        }
        val remaining = alerts.size - maxDots
        if (remaining > 0) {
            Text("+$remaining", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/**
 * Shown when the National Weather Service couldn't be reached on the last fetch
 * (`WeatherData.alertsChecked` false), so "no alert strip" isn't mistaken for "no alerts" (R1b).
 * Deliberately quiet — secondary text, no severity colour — since nothing is known to be wrong.
 * Not shown outside NWS coverage: that answer counts as checked.
 */
@Composable
fun AlertsUncheckedNote(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.CloudOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(8.dp))
        Text("Couldn't check weather alerts right now", color = TextSecondary, fontSize = 13.sp)
    }
}

/**
 * A calm, dismissible acknowledgment that a previously-active alert has cleared — closing the
 * loop for a user who saw the warning earlier rather than leaving them to notice its silent
 * disappearance on their own (or not notice at all). Same single-line strip language as
 * [AlertBannerList] for visual consistency between them (an odd pairing otherwise — a shrunk
 * "urgent" indicator sitting above a full-size "all clear" card), but sage green rather than a
 * severity color and a checkmark rather than a warning triangle: this is reassurance, not an
 * ongoing hazard, and shouldn't compete visually with an actual active alert if both are shown at
 * once (a resolved notice always renders below any currently-active alert; see WeatherScreen).
 */
@Composable
fun ResolvedAlertCard(resolved: TrackedAlert, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
            .background(Green.copy(alpha = if (isDark) 0.08f else 0.10f))
            .drawBehind { drawRect(color = Green, size = Size(4.dp.toPx(), size.height)) }
            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Green, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            "${resolved.event} has ended",
            color = Green, fontSize = 14.sp, fontWeight = FontWeight.Medium,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(
                Icons.Filled.Close, contentDescription = "Dismiss",
                tint = Green.copy(alpha = 0.7f), modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun tipIcon(tone: TipTone): ImageVector = when (tone) {
    TipTone.HOT -> Icons.Filled.WbSunny
    TipTone.RAIN -> Icons.Filled.WaterDrop
    TipTone.SNOW -> Icons.Filled.AcUnit
    TipTone.COLD -> Icons.Filled.AcUnit
    TipTone.WIND -> Icons.Filled.Air
    TipTone.NICE -> Icons.Filled.WbSunny
    TipTone.NEUTRAL -> Icons.Filled.Info
}

/** One hour's glyph/temp/precip column — shared by `HourlyCard` (the main screen's "next 24
 * hours" strip) and `DayHourlyStrip` (a specific day's own full-day breakdown, in
 * the day sheet), so both render identical `HourEntry` values identically, not just compute
 * them identically. */
@Composable
private fun HourColumn(h: HourEntry) {
    val isNow = h.hourLabel == "Now"
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            h.hourLabel,
            color = if (isNow) TextPrimary else TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isNow) FontWeight.SemiBold else FontWeight.Normal
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier.height(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WeatherGlyph(code = h.icon, isDay = h.isDay, size = 26.dp)
            h.precipChance?.takeIf { it > 0 }?.let {
                Text("$it%", color = Indigo, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${h.tempC}°",
            color = if (isNow) TextPrimary else TextSecondary,
            fontSize = 16.sp,
            fontWeight = if (isNow) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/**
 * A specific day's own full 00:00-23:00 hourly breakdown — shown in the day sheet. Distinct
 * from `HourlyCard` (the main screen's "next 24 hours from now" strip) but built from `HourEntry`
 * values computed by the exact same `WeatherRepository.hourEntryAt()` function, so any hour that
 * appears in both (e.g. this evening's hours, for Today's own entry) always reads identically in
 * both places — no independent recomputation that could quietly drift.
 */
@Composable
fun DayHourlyStrip(hours: List<HourEntry>, modifier: Modifier = Modifier) {
    if (hours.size < 2) return
    Column(modifier) {
        val listState = rememberLazyListState()
        // Wrapped in its own Box (mirroring HourlyCard's) for the same right/left scroll-fade
        // affordance — this strip can run to 24 items. Fades into the sheet's surface colour.
        val fade = MaterialTheme.colorScheme.surface
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                items(hours) { h -> HourColumn(h) }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(28.dp)
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, fade)))
            )
            if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(20.dp)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(fade, Color.Transparent)))
                )
            }
        }
    }
}

@Composable
fun HourlyCard(data: WeatherData, modifier: Modifier = Modifier) {
    val hourlyTemps = data.hourly.map { it.tempC }
    val high = hourlyTemps.maxOrNull() ?: data.highTodayC
    val low = hourlyTemps.minOrNull() ?: data.lowTodayC
    GlassCard(modifier.fillMaxWidth()) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(Icons.Filled.Schedule, "Next ${data.hourly.size} hours", Amber)
                Text("H:$high°  L:$low°", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(12.dp))
            val listState = rememberLazyListState()
            val cardSurface = MaterialTheme.colorScheme.surface
            Box(modifier = Modifier.fillMaxWidth()) {
                LazyRow(state = listState, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    items(data.hourly) { h -> HourColumn(h) }
                }
                // Right fade — always shown as scroll affordance
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(28.dp)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, cardSurface)))
                )
                // Left fade — only when scrolled past the first item
                if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(20.dp)
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(listOf(cardSurface, Color.Transparent)))
                    )
                }
            }
        }
    }
}

/**
 * Hourly bar chart in a metric's sheet (V7, versionCode 20): the top and bottom of the scale are
 * labelled on the left, a dashed line marks midnight, and the bars can take a colour per value
 * ([colorFor] — the EPA band for air quality, the WHO band for UV) instead of one accent.
 * [fromZero] starts the scale at 0, for measures where 0 means "none" (UV, AQI).
 */
@Composable
private fun MetricBarChart(
    chart: MetricChart,
    accent: Color,
    title: String? = null,
    colorFor: ((Float) -> Color)? = null,
    fromZero: Boolean = false,
    summary: Boolean = true,
) {
    val values = chart.values
    if (values.size < 2) return
    val mn = values.min()
    val mx = values.max()
    val unitSuffix = when {
        chart.unit.isBlank() -> ""
        chart.unit == "%" -> "%"   // "85%", like the big value above, not "85 %"
        else -> " ${chart.unit}"
    }
    val textSec = TextSecondary
    val guide = textSec.copy(alpha = 0.25f)
    val top = if (fromZero) maxOf(mx, 1f) else mx
    val bottom = if (fromZero) 0f else mn
    // Without a zero baseline the lowest bar keeps a stub, so it doesn't vanish.
    val floor = if (fromZero) 0f else 0.14f
    val measurer = rememberTextMeasurer()
    val labelStyle = LocalTextStyle.current.copy(color = textSec, fontSize = 10.sp)
    val topText = measurer.measure(top.roundToInt().toString(), labelStyle)
    val bottomText = measurer.measure(bottom.roundToInt().toString(), labelStyle)
    val density = LocalDensity.current
    val axisPx = maxOf(topText.size.width, bottomText.size.width) + with(density) { 6.dp.toPx() }
    val dayChangeI = chart.dayChangeIndex

    Text(title ?: "Next ${values.size} hours", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(12.dp))
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val n = values.size
        val plotTop = topText.size.height / 2f
        val plotH = size.height - plotTop
        val rng = (top - bottom).coerceAtLeast(0.1f)
        val gap = 3.dp.toPx()
        val plotW = size.width - axisPx
        val barW = ((plotW - gap * (n - 1)) / n).coerceAtLeast(1f)
        val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        val yTop = plotTop
        val yBottom = size.height - plotH * floor
        listOf(yTop, yBottom).forEach { gy ->
            drawLine(guide, Offset(axisPx, gy), Offset(size.width, gy), strokeWidth = 0.75.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
        }
        drawText(topText, topLeft = Offset(0f, (yTop - topText.size.height / 2f).coerceAtLeast(0f)))
        drawText(bottomText, topLeft = Offset(0f,
            (yBottom - bottomText.size.height / 2f).coerceAtMost(size.height - bottomText.size.height)))
        values.forEachIndexed { i, v ->
            val norm = ((v - bottom) / rng).coerceIn(0f, 1f)
            val barH = (plotH * (floor + (1f - floor) * norm)).coerceAtLeast(if (v > 0f) 2.dp.toPx() else 0f)
            val x = axisPx + i * (barW + gap)
            val c = colorFor?.invoke(v)?.let { if (i == 0) it else it.copy(alpha = 0.75f) }
                ?: if (i == 0) accent else accent.copy(alpha = 0.40f)
            if (barH > 0f) drawRoundRect(c, Offset(x, size.height - barH), Size(barW, barH), radius)
        }
        if (dayChangeI != null && dayChangeI in 1 until n) {
            val x = axisPx + dayChangeI * (barW + gap) - gap / 2f
            drawLine(guide, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f)))
        }
    }
    Spacer(Modifier.height(6.dp))
    HourAxisLabels(chart.labels, dayChangeI, values.size, Modifier.padding(start = with(density) { axisPx.toDp() }))
    if (summary) {
        Spacer(Modifier.height(10.dp))
        Text(
            "Now ${values.first().toInt()}$unitSuffix   ·   High ${mx.toInt()}$unitSuffix   ·   Low ${mn.toInt()}$unitSuffix",
            color = textSec, fontSize = 12.sp, fontWeight = FontWeight.Medium
        )
    }
}

/** Time labels under [n] equal bars, each under its own bar; the first hour after midnight reads
 * "tmrw", on the midnight line. Shared by [MetricBarChart] and [PrecipHourBars]. */
@Composable
private fun HourAxisLabels(labels: List<String>, dayChangeI: Int?, bars: Int, modifier: Modifier = Modifier) {
    val textSec = TextSecondary
    val n = minOf(labels.size, bars)
    if (n == 0) return
    val idxs = buildList {
        add(0)
        if (dayChangeI != null && dayChangeI in 3 until n - 3) add(dayChangeI)
        listOf(n / 3, 2 * n / 3).forEach { c -> if (none { kotlin.math.abs(it - c) < 4 }) add(c) }
        if (none { n - 1 - it < 4 }) add(n - 1)
    }.sorted()
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            idxs.forEach { i ->
                val isTmrw = i == dayChangeI
                Text(if (isTmrw) "tmrw" else labels[i], color = textSec, fontSize = 10.sp, maxLines = 1,
                    fontWeight = if (isTmrw) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    ) { measurables, constraints ->
        val w = constraints.maxWidth
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val h = placeables.maxOfOrNull { it.height } ?: 0
        layout(w, h) {
            placeables.forEachIndexed { k, pl ->
                val center = (idxs[k] + 0.5f) / n * w
                val x = (center - pl.width / 2f).roundToInt().coerceIn(0, (w - pl.width).coerceAtLeast(0))
                pl.place(x, 0)
            }
        }
    }
}

/**
 * A scale of equal-width bands with a marker at the reading — the air-quality and UV sheets (V4,
 * V5), like the Humidity sheet's dry-to-humid bar. [edges] are the band boundaries (one more than
 * [colors]); the reading's band is drawn strongest. Decorative: the band is named in words above.
 */
@Composable
private fun BandScale(title: String, value: Float, edges: List<Float>, edgeLabels: List<String>,
                      colors: List<Color>, bandName: String) {
    val count = colors.size
    val seg = (0 until count).firstOrNull { value < edges[it + 1] } ?: (count - 1)
    val within = ((value - edges[seg]) / (edges[seg + 1] - edges[seg])).coerceIn(0f, 1f)
    val at = (seg + within) / count
    val track = TextSecondary.copy(alpha = 0.14f)
    val marker = TextPrimary
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = TextSecondary, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, modifier = Modifier.weight(1f))
        Text(bandName, color = colors[seg], fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
    Spacer(Modifier.height(10.dp))
    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
        val h = 8.dp.toPx()
        val y = (size.height - h) / 2f
        val r = CornerRadius(h / 2f)
        drawRoundRect(track, Offset(0f, y), Size(size.width, h), r)
        val segW = size.width / count
        colors.forEachIndexed { i, c ->
            drawRoundRect(c.copy(alpha = if (i == seg) 0.9f else 0.30f),
                Offset(segW * i + 1.dp.toPx(), y), Size(segW - 2.dp.toPx(), h), r)
        }
        val cx = (size.width * at).coerceIn(size.height / 2f, size.width - size.height / 2f)
        drawCircle(marker, radius = size.height / 2f - 1.dp.toPx(), center = Offset(cx, size.height / 2f))
    }
    Spacer(Modifier.height(4.dp))
    val textSec = TextSecondary
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = { edgeLabels.forEach { Text(it, color = textSec, fontSize = 10.sp, maxLines = 1) } }
    ) { measurables, constraints ->
        val w = constraints.maxWidth
        val pls = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        layout(w, pls.maxOfOrNull { it.height } ?: 0) {
            pls.forEachIndexed { k, pl ->
                val x = (k.toFloat() / count * w - pl.width / 2f).roundToInt().coerceIn(0, (w - pl.width).coerceAtLeast(0))
                pl.place(x, 0)
            }
        }
    }
}

/** The 7-day forecast. Tapping a day opens its detail sheet ([daySheet]), like every other card. */
@Composable
fun DailyCard(
    data: WeatherData,
    onDayClick: (DayEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    // From the temperature unit, not windUnit: °C with mph (UnitSystem.HYBRID) is metric here.
    val metric = data.isCelsius
    GlassCard(modifier.fillMaxWidth()) {
        Column {
            SectionLabel(Icons.Filled.CalendarMonth, "${data.daily.size}-day forecast", Green)
            Spacer(Modifier.height(8.dp))
            data.daily.forEachIndexed { index, day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onDayClick(day) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Shrinks rather than cutting "Today" to "Tod…" at large text sizes; the fixed
                    // width keeps every row's icon and bar lined up.
                    Text(
                        day.dayLabel,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 16.sp),
                        modifier = Modifier.width(56.dp)
                    )
                    Column(
                        modifier = Modifier.width(36.dp).height(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        WeatherGlyph(code = day.icon, size = 24.dp)
                        // Gated on the probability itself (the "balanced" 40% threshold where
                        // meteorologists treat rain as a real "chance of," not just a slight one
                        // — see IMPROVEMENTS.md), not on `day.icon` — a day's dominant WMO code
                        // is a poor proxy for "is this day's rain chance worth a glance," since a
                        // real 6-10% chance on an Overcast day and a real 40%+ chance on the same
                        // day are otherwise indistinguishable by code alone (confirmed as a real,
                        // user-reported inconsistency: the unconditional detail-sheet "Chance of
                        // rain" row showed real percentages the icon-gated badge here hid).
                        day.precipProbMax?.takeIf { it >= 40 }?.let {
                            Text(
                                "$it%",
                                color = Indigo,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        "${day.lowC}°", color = TextSecondary, fontSize = 15.sp,
                        // At least 34dp so the bars line up, but free to grow: a fixed width
                        // wrapped "15°" onto two lines at large text in a wide bundled font, and
                        // would wrap "104°" at any font.
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.widthIn(min = 34.dp), textAlign = TextAlign.End
                    )
                    Box(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        TempRangeBar(
                            low = day.lowC, high = day.highC,
                            weekMin = data.weekMinC, weekMax = data.weekMaxC,
                            currentC = if (index == 0) data.currentTempC else null,
                            metric = metric
                        )
                    }
                    Text(
                        "${day.highC}°", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.widthIn(min = 34.dp), textAlign = TextAlign.Start
                    )
                }
            }
        }
    }
}

@Composable
private fun TempRangeBar(low: Int, high: Int, weekMin: Int, weekMax: Int, currentC: Int?, metric: Boolean) {
    val dotColor = TextPrimary
    Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
        val w = size.width
        val h = size.height
        val r = CornerRadius(h / 2f, h / 2f)
        val range = (weekMax - weekMin).coerceAtLeast(1).toFloat()
        drawRoundRect(color = Color(0x1A12263A), size = Size(w, h), cornerRadius = r)
        val x1 = ((low - weekMin) / range) * w
        val x2 = ((high - weekMin) / range) * w
        val segW = (x2 - x1).coerceAtLeast(h)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(tempColor(toCelsius(low, metric)), tempColor(toCelsius(high, metric))),
                startX = x1, endX = x1 + segW
            ),
            topLeft = Offset(x1, 0f),
            size = Size(segW, h),
            cornerRadius = r
        )
        if (currentC != null) {
            val cx = (((currentC - weekMin) / range) * w).coerceIn(h, w - h)
            drawCircle(color = dotColor, radius = h * 0.95f, center = Offset(cx, h / 2f))
        }
    }
}

data class MetricTileData(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val sub: String?,
    val accent: Color,
    val description: String,
    val chart: MetricChart? = null,
    val gaugeFraction: Float? = null,
    // Short, tile-length "so what does this mean for me today" callout (see PrimaryStatCell's
    // matching doc comment) — populated for UV Index, Air Quality, Wind and Humidity, the tiles
    // with a natural "what should I do" phrase; null for the rest.
    val advisory: String? = null,
)

/** Arc-gauge tile: UV, AQI, Humidity, Pressure, Visibility. */
@Composable
fun ArcGaugeTile(data: MetricTileData, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val trackColor = TextSecondary.copy(alpha = 0.15f)
    val textColor = TextPrimary
    val textSecColor = TextSecondary
    GlassCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SectionLabel(data.icon, data.label, data.accent)
            Spacer(Modifier.height(8.dp))
            val fraction = (data.gaugeFraction ?: 0f).coerceIn(0f, 1f)
            val accent = data.accent
            Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sw = 10.dp.toPx()
                    val diameter = size.minDimension - sw
                    val tl = Offset(sw / 2f, sw / 2f)
                    val arcSz = Size(diameter, diameter)
                    // background track
                    drawArc(color = trackColor, startAngle = 150f, sweepAngle = 240f,
                        useCenter = false, topLeft = tl, size = arcSz,
                        style = Stroke(width = sw, cap = StrokeCap.Round))
                    // filled arc
                    if (fraction > 0.01f) {
                        drawArc(color = accent, startAngle = 150f, sweepAngle = 240f * fraction,
                            useCenter = false, topLeft = tl, size = arcSz,
                            style = Stroke(width = sw, cap = StrokeCap.Round))
                    }
                }
                // Kept inside the arc's opening (about 60dp): at large text sizes, or in a wide
                // bundled font, "Moderate" ran into the arc, so both lines shrink to fit instead.
                Column(modifier = Modifier.width(60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(data.value, color = textColor, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center, maxLines = 1, softWrap = false,
                        autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 18.sp))
                    data.sub?.let {
                        Text(it, color = textSecColor, textAlign = TextAlign.Center, maxLines = 1, softWrap = false,
                            autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = 10.sp))
                    }
                }
            }
            // Outside the arc, not crammed inside it — the 88dp circle is already tight with
            // value+sub, and this callout is meant to be scannable on its own, not squeezed in.
            data.advisory?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    it, color = data.accent, fontSize = 10.sp, fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Pressure card (V3, versionCode 20): which way pressure is heading over the next three hours,
 * as an arrow and a word, with the reading small underneath. Replaced an arc gauge around
 * "1021 hPa", a number that means little to most people; the direction is what tells you
 * something. See [PressureTrend] for the bands.
 */
@Composable
fun PressureTrendTile(data: MetricTileData, trend: PressureTrend, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val arrow = when {
        trend.direction > 0 -> Icons.AutoMirrored.Filled.TrendingUp
        trend.direction < 0 -> Icons.AutoMirrored.Filled.TrendingDown
        else -> Icons.AutoMirrored.Filled.TrendingFlat
    }
    GlassCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SectionLabel(data.icon, data.label, data.accent)
            Spacer(Modifier.height(10.dp))
            // Decorative: the word under it says the same.
            Icon(arrow, contentDescription = null, tint = data.accent, modifier = Modifier.size(44.dp))
            Text(trend.word, color = TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                maxLines = 1, softWrap = false,
                autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 18.sp))
            Text(data.value + " hPa", color = TextSecondary, fontSize = 11.sp, maxLines = 1)
            Spacer(Modifier.height(4.dp))
            Text(trend.advisory, color = data.accent, fontSize = 10.sp, fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Hourly bars (0..1 of the outlook's real scale, so a drizzle draws short bars), snow hours in
 * the snow colour, with a time axis — the precipitation card. */
@Composable
private fun PrecipHourBars(outlook: PrecipOutlook.Outlook, labels: List<String>, accent: Color, height: Dp) {
    val track = TextSecondary.copy(alpha = 0.10f)
    val textSec = TextSecondary
    val dayChangeI = labels.indexOfFirst { it == "12 AM" }.takeIf { it > 0 }
    val divider = TextSecondary.copy(alpha = 0.35f)
    Canvas(Modifier.fillMaxWidth().height(height)) {
        val n = outlook.bars.size
        if (n == 0) return@Canvas
        val gap = 2.dp.toPx()
        val barW = ((size.width - gap * (n - 1)) / n).coerceAtLeast(1f)
        val r = CornerRadius(2.dp.toPx())
        outlook.bars.forEachIndexed { i, v ->
            val x = i * (barW + gap)
            drawRoundRect(track, Offset(x, 0f), Size(barW, size.height), r)
            val h = (v.coerceIn(0f, 1f) * size.height).coerceAtLeast(if (v > 0f) 2.dp.toPx() else 0f)
            if (h > 0f) {
                drawRoundRect(if (outlook.snowHours.getOrElse(i) { false }) snowBarColor else accent,
                    Offset(x, size.height - h), Size(barW, h), r)
            }
        }
        if (dayChangeI != null && dayChangeI < n) {
            val x = dayChangeI * (barW + gap) - gap / 2f
            drawLine(divider, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f)))
        }
    }
    HourAxisLabels(labels, dayChangeI, outlook.bars.size)
}

private fun precipIcon(o: PrecipOutlook.Outlook) = if (o.isSnow) Icons.Filled.AcUnit else Icons.Filled.Grain
private fun precipAccent(o: PrecipOutlook.Outlook) = if (o.isSnow) Indigo else Cyan
private fun precipLabel(o: PrecipOutlook.Outlook) = when (o.kind) {
    "snow" -> "Snow"; "rain" -> "Rain"; else -> "Rain & snow"
}

/**
 * Precipitation card (V2, versionCode 20), placed right after the 7-day forecast and shown only
 * when [PrecipOutlook.of] finds rain or snow falling or likely in the next 24 hours: when it
 * starts, when it's heaviest, how much, a bar per hour of the expected amount on the same real
 * scale as the sheet, and the heaviest hour's amount. Replaced an
 * always-on card that read "0 mm · In last hour" over a flat line on dry days.
 */
@Composable
fun PrecipOutlookCard(data: WeatherData, outlook: PrecipOutlook.Outlook, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = precipAccent(outlook)
    GlassCard(modifier = modifier, onClick = onClick) {
        Column(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(precipIcon(outlook), precipLabel(outlook), accent)
                Text(outlook.value, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Spacer(Modifier.height(6.dp))
            Text(outlook.headline, color = TextPrimary, fontSize = 15.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(12.dp))
            PrecipHourBars(outlook, data.hourLabels, accent, 40.dp)
            outlook.peakRate?.let {
                Spacer(Modifier.height(4.dp))
                Text("Heaviest hour $it", color = TextSecondary, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

/** The precipitation sheet for [outlook] — opened from [PrecipOutlookCard]. */
fun precipSheet(d: WeatherData, outlook: PrecipOutlook.Outlook): DetailSheet.Metric {
    return DetailSheet.Metric(
        precipIcon(outlook), precipAccent(outlook), "Precipitation", outlook.value, outlook.description, null,
        precipOutlook = outlook,
    )
}

/** The Feels like sheet, opened from the hero's "Feels like" line (V1); null without a reading. */
fun feelsLikeSheet(d: WeatherData): DetailSheet.Metric? {
    if (d.realFeelC == null) return null
    val t = buildMetricTiles(d).firstOrNull { it.label == "Feels like" } ?: return null
    return DetailSheet.Metric(t.icon, t.accent, t.label, t.value, t.description, t.chart,
        hourlyActualTemps = d.hourly.map { it.tempC })
}

/**
 * Daylight dial (versionCode 19, replaced the half-arc sun tile): a 24-hour ring — midnight at the
 * bottom, noon at the top, morning on the left — with the daylight hours as a gold band, a soft
 * glow at sunrise and sunset, and a dot at the current time at the viewed place. The centre counts
 * down to the next sunset or sunrise; the right side lists today's sunrise, sunset and day length.
 * `data.value` is today's sunrise; `data.sub` encodes "Sunset HH:MM|TomorrowRise HH:MM".
 * Tapping opens the week's sunrise/sunset list ([DaylightDetailContent]).
 */
@Composable
fun SunTile(data: MetricTileData, timezone: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val parts = data.sub?.split("|")?.associate {
        val kv = it.trim().split(" ", limit = 2)
        kv.getOrElse(0) { "" } to kv.getOrElse(1) { "" }
    } ?: emptyMap()
    val sunsetTime = parts["Sunset"]
    val riseH = parseTimeHour(data.value)
    val setH = parseTimeHour(sunsetTime)
    val tomorrowRiseH = parseTimeHour(parts["TomorrowRise"])

    // The canvas reads the clock only when drawn, so tick once a minute to keep the dot moving.
    val nowH by produceState(placeHourOfDay(timezone), timezone) {
        while (true) {
            delay(60_000)
            value = placeHourOfDay(timezone)
        }
    }
    val state = if (riseH != null && setH != null && setH > riseH) daylight(nowH, riseH, setH, tomorrowRiseH) else null

    val sunCol = Color(0xFFE8A840)
    val glowCol = Color(0xFFE8936A)
    val moonCol = Color(0xFF93A1B8)
    val nightCol = TextSecondary.copy(alpha = 0.16f)
    val tickCol = TextSecondary.copy(alpha = 0.45f)
    val textPrimary = TextPrimary
    val textSec = TextSecondary

    GlassCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(124.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val sw = 10.dp.toPx()
                    val r = size.minDimension / 2f - sw / 2f - 5.dp.toPx()
                    val tl = Offset(center.x - r, center.y - r)
                    val sz = Size(r * 2f, r * 2f)
                    fun angle(h: Float) = 90f + h * 15f
                    fun point(h: Float, radius: Float): Offset {
                        val a = angle(h) * (PI / 180.0)
                        return Offset((center.x + radius * cos(a)).toFloat(), (center.y + radius * sin(a)).toFloat())
                    }
                    // Night: the whole ring.
                    drawArc(nightCol, 0f, 360f, false, tl, sz, style = Stroke(sw))
                    if (riseH != null && setH != null && setH > riseH) {
                        // Daylight band, then a glow of about an hour centred on sunrise and sunset.
                        drawArc(sunCol.copy(alpha = 0.85f), angle(riseH), (setH - riseH) * 15f, false, tl, sz,
                            style = Stroke(sw, cap = StrokeCap.Butt))
                        listOf(riseH, setH).forEach { h ->
                            drawArc(glowCol.copy(alpha = 0.75f), angle(h - 0.5f), 15f, false, tl, sz,
                                style = Stroke(sw, cap = StrokeCap.Butt))
                        }
                    }
                    // Ticks at midnight, 6 AM, noon and 6 PM, just inside the ring.
                    listOf(0f, 6f, 12f, 18f).forEach { h ->
                        drawLine(tickCol, point(h, r - sw / 2f - 2.dp.toPx()), point(h, r - sw / 2f - 7.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                    }
                    // Now.
                    val dot = point(nowH, r)
                    val dotCol = if (state?.isDay != false) sunCol else moonCol
                    drawCircle(Color.White, radius = 8.dp.toPx(), center = dot)
                    drawCircle(dotCol, radius = 6.dp.toPx(), center = dot)
                }
                if (state != null) {
                    // Inside the ring, clear of the 6 AM/6 PM ticks (about 80dp apart); shrinks to fit at large text sizes and in
                    // wide fonts rather than running into the ring.
                    Column(modifier = Modifier.width(70.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(durationText(state.minutesToNext), color = textPrimary,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false,
                            autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = 17.sp))
                        Text(if (state.isDay) "to sunset" else "to sunrise", color = textSec, maxLines = 1, softWrap = false,
                            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 11.sp))
                    }
                }
            }

            Spacer(Modifier.width(18.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel(data.icon, data.label, data.accent)
                SunFact("Sunrise", data.value, textSec, textPrimary)
                SunFact("Sunset", sunsetTime ?: "--", textSec, textPrimary)
                state?.let { SunFact("Day length", durationText(it.dayLengthMinutes), textSec, textPrimary) }
            }
        }
    }
}

@Composable
private fun SunFact(label: String, value: String, labelColor: Color, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = labelColor, fontSize = 13.sp, maxLines = 1)
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** The Daylight sheet: each forecast day's sunrise, sunset and day length, with a 24-hour bar
 * showing the daylight window, and a line saying whether days are getting longer or shorter. */
@Composable
private fun DaylightDetailContent(sheet: DetailSheet.Metric) {
    val days = sheet.sunDays.orEmpty()
    val textSec = TextSecondary
    val textPrimary = TextPrimary
    val sunCol = Color(0xFFE8A840)
    val trackCol = TextSecondary.copy(alpha = 0.14f)
    fun length(d: DayEntry): Int? = dayLengthMinutes(d)

    SectionLabel(sheet.icon, sheet.title, sheet.accent)
    Spacer(Modifier.height(14.dp))
    // Same sentence the chat is given (util/Daylight.kt), so the two never disagree.
    val trend = daylightTrend(days)
    Text(listOfNotNull(sheet.description.substringBefore(" Tomorrow"), trend).joinToString(" "),
        color = textSec, fontSize = 14.sp, lineHeight = 21.sp)
    Spacer(Modifier.height(18.dp))

    days.forEachIndexed { i, d ->
        val rise = parseTimeHour(d.sunrise)
        val set = parseTimeHour(d.sunset)
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(d.dayLabel, color = textPrimary, fontSize = 15.sp,
                    fontWeight = if (i == 0) FontWeight.SemiBold else FontWeight.Normal)
                Text(length(d)?.let(::durationText) ?: "--", color = textPrimary, fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("↑ ${d.sunrise ?: "--"}", color = textSec, fontSize = 13.sp, maxLines = 1,
                    modifier = Modifier.width(84.dp))
                Canvas(modifier = Modifier.weight(1f).height(8.dp)) {
                    val h = size.height
                    drawRoundRect(trackCol, cornerRadius = CornerRadius(h / 2f))
                    if (rise != null && set != null && set > rise) {
                        val x0 = size.width * rise / 24f
                        val x1 = size.width * set / 24f
                        drawRoundRect(sunCol, topLeft = Offset(x0, 0f), size = Size(x1 - x0, h),
                            cornerRadius = CornerRadius(h / 2f))
                    }
                }
                Text("↓ ${d.sunset ?: "--"}", color = textSec, fontSize = 13.sp, maxLines = 1,
                    textAlign = TextAlign.End, modifier = Modifier.width(84.dp))
            }
        }
    }
}

/**
 * Moon tile — full-width, self-contained.
 * Draws the current lunar phase as an illuminated-disk Canvas illustration.
 * Phase, illumination %, and days to next Full/New Moon are computed from the current date.
 * `data.gaugeFraction` carries the phase fraction (0=new, 0.5=full) set by buildMetricTiles.
 */
@Composable
fun MoonTile(data: MetricTileData, onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    val phase = (data.gaugeFraction ?: 0f).toDouble()
    val litCol  = Color(0xFFE0D8BC)
    val darkCol = Color(0xFF1A2230)
    val accent  = data.accent
    val textPrimary = TextPrimary
    val textSec = TextSecondary

    if (compact) {
        // Half-width version, beside Visibility: the moon above its name, illumination and next event.
        GlassCard(modifier = modifier, onClick = onClick) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                SectionLabel(data.icon, data.label, data.accent)
                Spacer(Modifier.height(10.dp))
                Canvas(modifier = Modifier.size(64.dp)) {
                    val r = size.minDimension / 2f - 2.dp.toPx()
                    drawMoonPhase(center, r, phase.toFloat(), litCol, darkCol)
                    drawCircle(color = accent.copy(alpha = 0.18f), radius = r, style = Stroke(width = 1.dp.toPx()))
                }
                Spacer(Modifier.height(10.dp))
                Text(data.value, color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center)
                Text(data.sub ?: "", color = textSec, fontSize = 12.sp, textAlign = TextAlign.Center)
                val nextEvt = data.description.split(". ").getOrNull(1)?.trimEnd('.')
                if (!nextEvt.isNullOrBlank()) {
                    Text(nextEvt, color = accent, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            }
        }
        return
    }
    GlassCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Moon phase illustration
            Canvas(modifier = Modifier.size(72.dp)) {
                val r = size.minDimension / 2f - 2.dp.toPx()
                drawMoonPhase(center, r, phase.toFloat(), litCol, darkCol)
                // Thin rim for definition
                drawCircle(color = accent.copy(alpha = 0.18f), radius = r,
                    style = Stroke(width = 1.dp.toPx()))
            }

            Spacer(Modifier.width(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(data.value, color = textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(data.sub ?: "", color = textSec, fontSize = 13.sp)
                // Next event — second sentence of description
                val nextEvt = data.description.split(". ").getOrNull(1)?.trimEnd('.')
                if (!nextEvt.isNullOrBlank()) {
                    Text(nextEvt, color = accent, fontSize = 12.sp)
                }
            }
        }
    }
}

/** Full-width card for the "Tides" tile, same general shape as [MoonTile] (icon left, values
 * right) but a plain [Icon] instead of a bespoke Canvas illustration — a wave glyph doesn't need
 * one the way the moon's actual phase does. Only ever composed for coastal/tidally-influenced
 * locations; see [buildMetricTiles]'s `d.tides?.let { }` gate. */
@Composable
fun TideTile(data: MetricTileData, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = data.accent
    GlassCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(data.icon, contentDescription = null, tint = accent, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(data.label.uppercase(), color = TextSecondary, fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                Text(data.value, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                data.sub?.let { Text(it, color = TextPrimary, fontSize = 14.sp) }
            }
        }
    }
}

/**
 * Draws the illuminated portion of the moon disk for the given phase (0=new, 0.5=full, 1=new).
 * Uses an arc-based path: a semicircle on the lit side closed by an ellipse (the terminator).
 * The terminator semi-width = r * |cos(phase * 2π)|, giving a crescent for phases near 0/1
 * and a gibbous shape for phases near 0.5.
 */
private fun DrawScope.drawMoonPhase(center: Offset, r: Float, phase: Float, litCol: Color, darkCol: Color) {
    val cx = center.x; val cy = center.y
    val circR = Rect(cx - r, cy - r, cx + r, cy + r)

    if (phase < 0.02f || phase > 0.98f) { drawCircle(darkCol, r, center); return }
    if (phase in 0.48f..0.52f)          { drawCircle(litCol,  r, center); return }

    drawCircle(litCol, r, center)

    val termX = r * cos(phase * 2 * PI).toFloat()   // positive = right of centre
    val eW    = kotlin.math.abs(termX)
    val ellR  = Rect(cx - eW, cy - r, cx + eW, cy + r)

    val shadowPath = Path()
    if (phase < 0.5f) {
        // Waxing: lit right → shadow on left
        shadowPath.moveTo(cx, cy - r)
        shadowPath.arcTo(circR, -90f, -180f, false)   // CCW: top → left → bottom
        if (eW > 0.5f) {
            val sweep = if (termX >= 0f) -180f else 180f
            shadowPath.arcTo(ellR, 90f, sweep, false)  // bottom → top via terminator
        } else shadowPath.lineTo(cx, cy - r)
    } else {
        // Waning: lit left → shadow on right
        shadowPath.moveTo(cx, cy - r)
        shadowPath.arcTo(circR, -90f, 180f, false)    // CW: top → right → bottom
        if (eW > 0.5f) {
            val sweep = if (termX >= 0f) 180f else -180f
            shadowPath.arcTo(ellR, 90f, sweep, false)
        } else shadowPath.lineTo(cx, cy - r)
    }
    shadowPath.close()
    drawPath(shadowPath, darkCol)
}

private fun parseTimeHour(time: String?): Float? = clockHour(time)

sealed interface DetailSheet {
    data class Metric(
        val icon: ImageVector,
        val accent: Color,
        val title: String,
        val value: String,
        val description: String,
        val chart: MetricChart? = null,
        // The tile's sub line (e.g. the AQI band name), for sheets that show it.
        val sub: String? = null,
        // Extra context for specialized detail views
        val windDir: String? = null,
        val windGust: String? = null,
        // Today's forecast peak gust, distinct from `windGust` (current gust only) — lets
        // WindDetailContent show "gusts up to X later today" instead of just the current reading.
        val windGustMax: String? = null,
        val hourlyActualTemps: List<Int>? = null,
        // Today's full high/low tide predictions — only ever non-null for the "Tides" tile.
        val tideEvents: List<TideEvent>? = null,
        // The week's days, for the "Daylight" sheet's sunrise/sunset list.
        val sunDays: List<DayEntry>? = null,
        // The air's moisture in g/kg (H1, versionCode 20; util/AirMoisture.kt): the Humidity
        // sheet's reading and bar, and the Illness activity sheet's dry-air line.
        val airMoisture: Double? = null,
        // "Humidity" sheet: the dew point as shown ("41°"), for its row of three readings.
        val dewPoint: String? = null,
        // "Illness activity" sheet only: CDC's level for the place's US state. Kept out of the
        // Humidity sheet on purpose — a weekly count of ER visits isn't a reading of the air, and
        // side by side the two read as one combined health score.
        val respiratory: RespiratoryActivity? = null,
        // "Precipitation" sheet only (V2): when it starts and how much; the chart's bars, scale,
        // dashed lines and hourly chances.
        val precipOutlook: PrecipOutlook.Outlook? = null,
    ) : DetailSheet

    /** One day of the 7-day forecast, opened from [DailyCard] ([daySheet]). */
    data class Day(
        val day: DayEntry,
        val windUnit: String,
        val precipUnit: String,
        val snowUnit: String,
    ) : DetailSheet

    data class Alert(val alert: WeatherAlert) : DetailSheet

    data class AlertList(val alerts: List<WeatherAlert>) : DetailSheet

    // The hero's tap-to-expand forecast summary. The pill shows only `headline` (the single
    // most notable thing); the sheet adds `sections` — a plain-language read of temperature,
    // sky, precipitation, alerts and the days ahead (see ForecastBriefing) — and `otherInsights`,
    // everything ELSE currently true from WeatherRepository.buildDayInsights. Two earlier
    // versions both missed: a raw metrics readout (duplicated the metrics grid), then headline +
    // otherInsights alone (user-reported as showing nothing the pill didn't already say).
    data class Forecast(
        val headline: String,
        val otherInsights: List<String>,
        val sections: List<BriefingSection> = emptyList()
    ) : DetailSheet
}

@Composable
private fun PrimaryStatCell(data: MetricTileData, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            data.label.uppercase(),
            color = TextSecondary, fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(data.value, color = data.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        data.sub?.let {
            Text(
                it, color = TextSecondary, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        // Short, tile-length "so what does this mean for me today" callout — teaches the number's
        // meaning in the moment, no tap required. Populated only for tiles with a natural
        // "what should I do" phrase (UV, Wind, Humidity); null elsewhere, so cells without one
        // (e.g. Humidity with no dew point data yet) simply render one line shorter.
        data.advisory?.let {
            Text(
                it, color = data.accent, fontSize = 10.sp, fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MetricsGrid(
    data: WeatherData,
    onMetricClick: (DetailSheet.Metric) -> Unit,
    modifier: Modifier = Modifier
) {
    val tiles = buildMetricTiles(data)
    val m = tiles.associateBy { it.label }

    fun click(t: MetricTileData) =
        onMetricClick(DetailSheet.Metric(t.icon, t.accent, t.label, t.value, t.description, t.chart, sub = t.sub))

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {

        // ── Daylight dial: where now sits in the day (versionCode 19, moved up from the
        // Sky section and made full width — the user found it the most useful at-a-glance card).
        m["Daylight"]?.let { t ->
            SunTile(t, data.timezone, onClick = {
                onMetricClick(DetailSheet.Metric(
                    t.icon, t.accent, t.label, t.value, t.description, null,
                    sunDays = data.daily,
                ))
            }, modifier = Modifier.fillMaxWidth())
        }

        // ── Primary compact strip: UV | Humidity | Wind ───────────────────────
        GlassCard(Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth()) {
                m["UV Index"]?.let { t -> PrimaryStatCell(t, Modifier.weight(1f)) { click(t) } }
                m["Humidity"]?.let { t ->
                    PrimaryStatCell(t, Modifier.weight(1f)) {
                        onMetricClick(DetailSheet.Metric(t.icon, t.accent, t.label, t.value, t.description, t.chart,
                            airMoisture = airMoistureNow(data),
                            dewPoint = data.dewPointC?.let { "$it°" }))
                    }
                }
                m["Wind"]?.let { t ->
                    PrimaryStatCell(t, Modifier.weight(1f)) {
                        onMetricClick(DetailSheet.Metric(
                            t.icon, t.accent, t.label, t.value, t.description, t.chart,
                            windDir = data.windDir,
                            windGust = data.windGustKmh?.let { "$it ${data.windUnit}" },
                            windGustMax = data.daily.firstOrNull()?.windGustMaxKmh?.let { "$it ${data.windUnit}" },
                        ))
                    }
                }
            }
        }

        // Feels Like and Precipitation used to follow here as full-width sparkline cards (V1,
        // V2, versionCode 20): Feels like is now reached from the hero's "Feels like" line, and
        // Precipitation is a card after the 7-day forecast shown only when rain or snow is coming.

        // ── Atmosphere: AQI + Pressure ────────────────────────────────────────
        // Air Quality carries an `advisory` line (see MetricTileData.advisory) that Pressure
        // never does, so without matching them to the row's tallest child, Pressure's card wraps
        // shorter than AQI's — same fix as the Sunrise+Visibility row below.
        SectionLabel(Icons.Filled.Air, "Atmosphere", Teal, onBackdrop = true)
        Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            m["Air Quality"]?.let { t -> ArcGaugeTile(t, { click(t) }, Modifier.weight(1f).fillMaxHeight()) }
            m["Pressure"]?.let { t ->
                // The trend when there are enough hourly readings (always, for a fresh forecast);
                // the plain gauge otherwise.
                val trend = PressureTrend.of(data.hourlyPressure)
                if (trend != null) PressureTrendTile(t, trend, { click(t) }, Modifier.weight(1f).fillMaxHeight())
                else ArcGaugeTile(t, { click(t) }, Modifier.weight(1f).fillMaxHeight())
            }
        }
        // CDC's weekly illness level for the US state — its own card, not part of Humidity.
        // Absent outside the US or when CDC has no current week for the state, like Tides.
        data.respiratory?.let { a ->
            IllnessTile(a, onClick = {
                onMetricClick(DetailSheet.Metric(
                    Icons.Filled.HealthAndSafety, illnessColor(a.level), ILLNESS_TITLE, a.level, "",
                    respiratory = a, airMoisture = airMoistureNow(data),
                ))
            }, modifier = Modifier.fillMaxWidth())
        }

        // ── Sky: Visibility + Moon Phase (compact, side by side since the sun moved up) ──
        SectionLabel(Icons.Filled.WbTwilight, "Sky", Orange, onBackdrop = true)
        val vis = m["Visibility"]
        if (vis != null) {
            Row(modifier = Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ArcGaugeTile(vis, { click(vis) }, Modifier.weight(1f).fillMaxHeight())
                m["Moon Phase"]?.let { t -> MoonTile(t, { click(t) }, Modifier.weight(1f).fillMaxHeight(), compact = true) }
            }
        } else {
            // Visibility is fine (V6): the moon has the row to itself.
            m["Moon Phase"]?.let { t -> MoonTile(t, { click(t) }, Modifier.fillMaxWidth()) }
        }
        // Only present for coastal/tidally-influenced locations (TideStations.nearest()'s gate)
        // — absent entirely for every inland location, not shown empty/disabled.
        m["Tides"]?.let { t ->
            TideTile(t, onClick = {
                onMetricClick(DetailSheet.Metric(
                    t.icon, t.accent, t.label, t.value, t.description, t.chart,
                    tideEvents = data.tides?.events,
                ))
            }, modifier = Modifier.fillMaxWidth())
        }
    }
}

private fun buildMetricTiles(d: WeatherData): List<MetricTileData> = buildList {
    val dayChangeIdx = d.hourLabels.indexOfFirst { it == "12 AM" }.takeIf { it >= 0 }
    fun chart(
        values: List<Int>,
        unit: String,
        fixedRange: ClosedFloatingPointRange<Float>? = null
    ): MetricChart? =
        if (values.size >= 2) MetricChart(d.hourLabels, values.map { it.toFloat() }, unit, dayChangeIdx, fixedRange) else null

    val uvAdvice = when (d.uvLabel) {
        "Low" -> "Minimal risk — no protection needed."
        "Moderate" -> "Wear sunscreen and a hat on bright days."
        "High" -> "Protection essential. Use SPF 30+ and seek shade midday."
        "Very High" -> "Take extra care. Avoid the sun between 10am and 4pm."
        "Extreme" -> "Avoid sun exposure midday; take all precautions."
        else -> "Sun strength for today."
    }
    // Short, tile-length counterpart to uvAdvice above — same tiers, a few words instead of a
    // sentence, for the on-tile advisory line (see PrimaryStatCell's doc comment).
    val uvShortAdvisory = when (d.uvLabel) {
        "Low" -> "Low risk"
        "Moderate" -> "Wear SPF"
        "High" -> "Use SPF 30+"
        "Very High" -> "Avoid midday sun"
        "Extreme" -> "Stay in shade"
        else -> null
    }
    add(MetricTileData(Icons.Filled.WbSunny, "UV Index", d.uvIndex?.toString() ?: "--", d.uvLabel, Amber,
        "The UV index measures the strength of the sun's ultraviolet radiation. " +
            "Current level: ${d.uvLabel ?: "unknown"}. $uvAdvice",
        chart(d.hourlyUv, ""),
        gaugeFraction = d.uvIndex?.let { (it / 11f).coerceIn(0f, 1f) },
        advisory = uvShortAdvisory))

    val aqiAdvice = when {
        d.aqi == null -> "Air quality data isn't available right now."
        d.aqi <= 50 -> "Air quality is good — a great time to be outdoors."
        d.aqi <= 100 -> "Acceptable air quality. Unusually sensitive people may want to limit long, intense outdoor activity."
        d.aqi <= 150 -> "Sensitive groups (children, older adults, and people with heart or lung conditions) should limit prolonged outdoor exertion."
        d.aqi <= 200 -> "Everyone may start to notice effects; sensitive groups should avoid prolonged outdoor exertion."
        d.aqi <= 300 -> "Health alert — everyone may experience more serious effects. Limit time outdoors."
        else -> "Hazardous air. Avoid outdoor activity and keep windows closed."
    }
    // Short, tile-length counterpart to aqiAdvice above — same tiers as the description text.
    val aqiShortAdvisory = when {
        d.aqi == null -> null
        d.aqi <= 50 -> "Great for outdoors"
        d.aqi <= 100 -> "OK for most people"
        d.aqi <= 150 -> "Sensitive: limit time out"
        d.aqi <= 200 -> "Limit outdoor exertion"
        d.aqi <= 300 -> "Avoid time outdoors"
        else -> "Stay indoors"
    }
    add(MetricTileData(Icons.Filled.Eco, "Air Quality", d.aqi?.toString() ?: "--", d.aqiLabel, aqiColor(d.aqi),
        // One line: the sheet's band scale explains the index (V4).
        aqiAdvice,
        if (d.aqi != null) chart(d.hourlyAqi, "") else null,
        gaugeFraction = d.aqi?.let { (it / 200f).coerceIn(0f, 1f) },
        advisory = aqiShortAdvisory))

    val tomorrowSunrise = d.daily.getOrNull(1)?.sunrise
    // sub encodes: "Sunset HH:MM|TomorrowRise HH:MM" so SunTile can parse both
    val sunSub = listOfNotNull(
        d.sunset?.let { "Sunset $it" },
        tomorrowSunrise?.let { "TomorrowRise $it" }
    ).joinToString("|")
    add(MetricTileData(Icons.Filled.WbTwilight, "Daylight", d.sunrise ?: "--", sunSub.ifBlank { null }, Orange,
        "The sun rises at ${d.sunrise ?: "--"} and sets at ${d.sunset ?: "--"} today. Tomorrow's sunrise: ${tomorrowSunrise ?: "--"}."))

    val cal = java.util.Calendar.getInstance()
    val moonPhase = MoonCalculator.phase(cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.DAY_OF_MONTH))
    val moonName = MoonCalculator.phaseName(moonPhase)
    val moonIllum = MoonCalculator.illuminationPct(moonPhase)
    val (nextEventName, nextEventDays) = MoonCalculator.nextEvent(moonPhase)
    val nextEventStr = if (nextEventDays == 0) "$nextEventName tonight" else "$nextEventName in $nextEventDays day${if (nextEventDays == 1) "" else "s"}"
    add(MetricTileData(Icons.Filled.Brightness3, "Moon Phase", moonName, "$moonIllum% illuminated", Purple,
        "$moonName · $moonIllum% illuminated. $nextEventStr.",
        gaugeFraction = moonPhase.toFloat()))

    // Only present for coastal/tidally-influenced locations — see TideStations.nearest()'s
    // doc comment for the "how close counts as coastal" gate. d.tides is null everywhere else,
    // so this tile simply doesn't exist for an inland location rather than showing empty.
    d.tides?.let { tide ->
        val next = tide.events.firstOrNull()
        val nextLabel = next?.let { "${if (it.type == TideType.HIGH) "High" else "Low"} tide at ${it.timeLabel}" }
        add(MetricTileData(Icons.Filled.Water, "Tides", next?.heightLabel ?: "--", nextLabel, Indigo,
            "Today's tide predictions for ${tide.stationName}, the nearest NOAA tide-prediction station. " +
                tide.events.joinToString("; ") { e ->
                    "${if (e.type == TideType.HIGH) "High" else "Low"} tide at ${e.timeLabel} (${e.heightLabel})"
                } + "."))
    }

    // Today's forecast peak gust (Open-Meteo's wind_gusts_10m_max) — real signal, not current
    // conditions guessed forward: an upcoming windy day couldn't be flagged at all before this.
    val windShortAdvisory = d.daily.firstOrNull()?.windGustMaxKmh
        ?.let { windAdvisory(windToKmh(it.toFloat(), d.windUnit)) }
    add(MetricTileData(Icons.Filled.Air, "Wind", d.windKmh?.let { "$it ${d.windUnit}" } ?: "--",
        listOfNotNull(d.windDir, d.windGustKmh?.let { "gusts $it" }).joinToString(" · ").ifBlank { null }, Teal,
        "Wind is blowing" + (d.windDir?.let { " from the $it" } ?: "") +
            " at ${d.windKmh ?: 0} ${d.windUnit}" + (d.windGustKmh?.let { ", with gusts up to $it ${d.windUnit}." } ?: "."),
        chart(d.hourlyWind, d.windUnit),
        advisory = windShortAdvisory))
    add(MetricTileData(Icons.Filled.Thermostat, "Feels like", d.realFeelC?.let { "$it°" } ?: "--", null, Coral,
        "How warm or cold it feels on your skin, from the air temperature together with humidity and wind. " +
            "Right now it feels like ${d.realFeelC ?: d.currentTempC}°, while the actual air temperature is ${d.currentTempC}°.",
        chart(d.hourlyFeels, "°")))
    // Dew point is a more accurate "how muggy it'll actually feel" signal than relative humidity
    // alone — the same % means something very different at 50°F vs. 90°F. dewPointC is unit-
    // ambiguous like every other "C"-suffixed WeatherData field (see CLAUDE.md's Key invariants),
    // so it's converted to true Celsius before threshold comparison, same pattern as tempColor().
    val metric = d.isCelsius
    val dewC = d.dewPointC?.let { toCelsius(it, metric) }
    val humidityShortAdvisory = when {
        dewC == null -> null
        // A low dew point beside 94% on a cold day read "94% · Dry air" (Chicago, 2026-12-14):
        // true of the moisture, but it looks like a contradiction. Only "Dry air" under 60%.
        dewC < 10 -> if ((d.humidity ?: 0) < 60) "Dry air" else "Not muggy"
        dewC < 15 -> "Comfortable"
        dewC < 18 -> "Slightly humid"
        dewC < 21 -> "Muggy"
        dewC < 24 -> "Very muggy"
        else -> "Oppressive"
    }
    // The description names the dew point *and* what it means (the comfort label, e.g.
    // "Comfortable"/"Muggy"), plus a plain-language explanation of what dew point actually
    // measures and which direction is worse — "the higher, the muggier" alone doesn't tell a
    // reader whether the number they're looking at is high or low. Reuses humidityShortAdvisory
    // (computed above) rather than a second threshold table, so the tile's short advisory and the
    // sheet's full description can never disagree about which band the current reading is in.
    add(MetricTileData(Icons.Filled.WaterDrop, "Humidity", d.humidity?.let { "$it%" } ?: "--",
        d.cloudCoverPct?.let { "Cloud $it%" }, Cyan,
        // Kept short since versionCode 20: the sheet shows relative humidity, dew point and
        // absolute humidity as a row of readings under this text (HumidityDetailContent), so the
        // text only says what the dew point means, not its number again.
        // No numbers that the sheet already shows big (humidity) or in its readings row (dew point).
        listOfNotNull(
            d.cloudCoverPct?.let { "Cloud cover is $it%." },
            humidityShortAdvisory?.let {
                val feels = when (it) {
                    "Dry air" -> "feels dry"
                    "Not muggy" -> "isn't muggy"
                    else -> "feels ${it.lowercase()}"
                }
                "Right now the air $feels — the lower the dew point, the drier it feels."
            }
        ).joinToString(" ").ifEmpty { "Relative humidity is ${d.humidity ?: 0}%." },
        // "Now" is the current reading, like the hourly strip's Now cell (R8): the hour slot can
        // differ from Open-Meteo's 15-minute current value (94% vs. "Now 85%", 2026-12-14).
        chart(d.hourlyHumidity.mapIndexed { i, v -> if (i == 0) d.humidity ?: v else v }, "%"),
        gaugeFraction = d.humidity?.let { it / 100f },
        advisory = humidityShortAdvisory))
    // Only when visibility is poor (V6, versionCode 20): "15 mi" is a non-event almost every day.
    // MetricsGrid gives Moon the whole row otherwise.
    val miles = d.visibilityUnit.contains("mi")
    val visMeters = d.visibilityMeters ?: d.visibility?.let { if (miles) it * 1609.34 else it * 1000.0 }
    PoorVisibility.of(visMeters, d.currentIcon, d.aqi)?.let { poor ->
        add(MetricTileData(Icons.Filled.Visibility, "Visibility", PoorVisibility.distanceText(visMeters!!, miles), null,
            if (poor.km < PoorVisibility.FOG_KM) Coral else Amber,
            PoorVisibility.sentence(poor, visMeters, miles),
            chart(d.hourlyVisibility, d.visibilityUnit),
            gaugeFraction = (poor.km / PoorVisibility.POOR_KM).toFloat().coerceIn(0f, 1f),
            advisory = poor.cause))
    }
    add(MetricTileData(Icons.Filled.Speed, "Pressure", d.pressureHpa?.toString() ?: "--", "hPa", Purple,
        // The trend sentence (PressureTrend.sentence), not a comparison with the 1013 hPa
        // sea-level average: these are ground-level readings, which depend on altitude.
        PressureTrend.sentence(d.hourlyPressure)
            ?: "Air pressure is ${d.pressureHpa ?: 0} hPa. Falling pressure often comes before cloud, rain or wind; rising pressure, before settled weather.",
        chart(d.hourlyPressure, "hPa"),
        gaugeFraction = d.pressureHpa?.let { ((it - 960) / 90f).coerceIn(0f, 1f) }))
}

/** US AQI band → colour (green → maroon). */
private fun aqiColor(aqi: Int?): Color = when {
    aqi == null -> Indigo
    aqi <= 50 -> Color(0xFF2ECC71)
    aqi <= 100 -> Color(0xFFE3B505)
    aqi <= 150 -> Color(0xFFFF8A3D)
    aqi <= 200 -> Color(0xFFFF5A5F)
    aqi <= 300 -> Color(0xFF8B5CF6)
    else -> Color(0xFF8E3B46)
}

// ── Helper functions ──────────────────────────────────────────────────────────

private fun windDirToAngle(dir: String?): Float = when (dir?.uppercase()?.trim()) {
    "N"   -> 0f;   "NNE" -> 22.5f; "NE"  -> 45f;   "ENE" -> 67.5f
    "E"   -> 90f;  "ESE" -> 112.5f;"SE"  -> 135f;  "SSE" -> 157.5f
    "S"   -> 180f; "SSW" -> 202.5f;"SW"  -> 225f;  "WSW" -> 247.5f
    "W"   -> 270f; "WNW" -> 292.5f;"NW"  -> 315f;  "NNW" -> 337.5f
    else  -> 0f
}

/** Takes km/h — convert with windToKmh() first; the legend's sample values are km/h too. */
private fun windIntensityColor(speedKmh: Float): Color = when {
    speedKmh < 10 -> Color(0xFF5B9B78)
    speedKmh < 20 -> Color(0xFF6B9BB0)
    speedKmh < 40 -> Color(0xFFC8A86A)
    speedKmh < 60 -> Color(0xFFCC7B40)
    else       -> Color(0xFFC05050)
}

// Snow hours in the precipitation card and sheet, so a snow hour reads differently from rain.
private val snowBarColor = Color(0xFF5AA0C4)

// ── Air quality (V4) and UV (V5): coloured by band, with the band scale ─────────

/** EPA US AQI band edges and tones (green, yellow, orange, red, purple, maroon). */
private val aqiEdges = listOf(0f, 50f, 100f, 150f, 200f, 300f, 500f)
private val aqiBandColors = listOf(
    Color(0xFF2ECC71), Color(0xFFE3B505), Color(0xFFFF8A3D),
    Color(0xFFFF5A5F), Color(0xFF8B5CF6), Color(0xFF8E3B46),
)

/** WHO UV index bands: low 0–2, moderate 3–5, high 6–7, very high 8–10, extreme 11+. */
private val uvEdges = listOf(0f, 3f, 6f, 8f, 11f, 14f)
private val uvBandColors = listOf(
    Color(0xFF2ECC71), Color(0xFFE3B505), Color(0xFFFF8A3D), Color(0xFFFF5A5F), Color(0xFF8B5CF6),
)
private val uvBandNames = listOf("Low", "Moderate", "High", "Very high", "Extreme")

private fun bandIndex(v: Float, edges: List<Float>): Int =
    (0 until edges.size - 1).firstOrNull { v < edges[it + 1] } ?: (edges.size - 2)

private fun uvColor(uv: Float): Color = uvBandColors[bandIndex(uv, uvEdges)]

/** What to do around the day's UV peak, by WHO band. */
private fun uvPeakAdvice(peak: Int): String = when {
    peak < 3 -> "Little risk from the sun — no protection needed."
    peak < 6 -> "Around the peak, wear sunscreen and sunglasses if you're out for long."
    peak < 8 -> "Around the peak, use SPF 30+, a hat and shade."
    peak < 11 -> "Around the peak, limit time in direct sun; SPF 30+, a hat and sunglasses."
    else -> "Around the peak, avoid direct sun — unprotected skin can burn in minutes."
}

/** "Peak 6 around 1 PM" (or "… tomorrow"), from the sheet's 24-hour UV chart. */
internal fun uvPeakText(chart: MetricChart): Pair<Int, String> =
    com.example.weatherly.util.uvPeakText(chart.values, chart.labels, chart.dayChangeIndex)

@Composable
private fun UvDetailContent(sheet: DetailSheet.Metric) {
    val now = sheet.value.toFloatOrNull()
    val nowColor = now?.let { uvColor(it) } ?: sheet.accent
    SectionLabel(sheet.icon, sheet.title, sheet.accent)
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.Bottom) {
        Text(sheet.value, color = nowColor, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        now?.let {
            Spacer(Modifier.width(10.dp))
            Text("now · ${uvBandNames[bandIndex(it, uvEdges)]}", color = TextSecondary, fontSize = 15.sp,
                modifier = Modifier.padding(bottom = 8.dp))
        }
    }
    val chart = sheet.chart
    if (chart != null) {
        val (peak, peakText) = uvPeakText(chart)
        Spacer(Modifier.height(8.dp))
        Text(peakText, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(uvPeakAdvice(peak), color = TextSecondary, fontSize = 15.sp, lineHeight = 22.sp)
    }
    now?.let {
        Spacer(Modifier.height(18.dp))
        BandScale("WHO UV SCALE", it, uvEdges, listOf("0", "3", "6", "8", "11", ""), uvBandColors,
            uvBandNames[bandIndex(it, uvEdges)])
    }
    chart?.let {
        Spacer(Modifier.height(22.dp))
        MetricBarChart(it, sheet.accent, colorFor = ::uvColor,
            fromZero = true, summary = false)
    }
}

@Composable
private fun AqiDetailContent(sheet: DetailSheet.Metric) {
    val now = sheet.value.toFloatOrNull()
    SectionLabel(sheet.icon, sheet.title, sheet.accent)
    Spacer(Modifier.height(14.dp))
    Text(sheet.value, color = sheet.accent, fontSize = 40.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    // One line of what to do; the scale below does the explaining the old paragraph did.
    Text(sheet.description, color = TextSecondary, fontSize = 15.sp, lineHeight = 22.sp)
    now?.let {
        Spacer(Modifier.height(18.dp))
        BandScale("US AIR QUALITY INDEX", it, aqiEdges, listOf("0", "50", "100", "150", "200", "300", "500"),
            aqiBandColors, sheet.sub ?: "")
    }
    sheet.chart?.let {
        Spacer(Modifier.height(22.dp))
        MetricBarChart(it, sheet.accent,
            colorFor = { v -> aqiBandColors[bandIndex(v, aqiEdges)] }, fromZero = true)
    }
    Spacer(Modifier.height(10.dp))
    Text("Fine particles, ozone and other pollutants, on the US EPA's 0–500 scale. Lower is better.",
        color = TextSecondary.copy(alpha = 0.7f), fontSize = 12.sp, lineHeight = 17.sp)
}

/** Visibility bar colour by distance: under 1 km (fog) coral, under 5 km amber, else green. */
private fun visibilityColor(unit: String): (Float) -> Color = { v ->
    val km = if (unit.contains("mi")) v * 1.609f else v
    when {
        km < PoorVisibility.FOG_KM -> Coral
        km < PoorVisibility.POOR_KM -> Amber
        else -> Green
    }
}

// ── Default detail (bar chart) ────────────────────────────────────────────────

@Composable
private fun DefaultMetricContent(sheet: DetailSheet.Metric, colorFor: ((Float) -> Color)? = null) {
    SectionLabel(sheet.icon, sheet.title, sheet.accent)
    Spacer(Modifier.height(14.dp))
    Text(sheet.value, color = sheet.accent, fontSize = 40.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Text(sheet.description, color = TextSecondary, fontSize = 15.sp, lineHeight = 22.sp)
    sheet.chart?.let { chart ->
        Spacer(Modifier.height(22.dp))
        MetricBarChart(chart, sheet.accent, colorFor = colorFor)
    }
}

// ── Humidity: dew point and absolute humidity, the dry-to-humid bar, then the hourly chart (H1) ──
// The CDC illness level used to sit here too, under a "Cold & flu conditions" heading; side by
// side with absolute humidity it read as one combined score, so it has its own card and sheet now
// (IllnessTile / IllnessDetailContent). This sheet is only about the air.

@Composable
private fun HumidityDetailContent(sheet: DetailSheet.Metric) {
    DefaultMetricContent(sheet.copy(chart = null))
    val ah = sheet.airMoisture
    if (sheet.dewPoint != null || ah != null) {
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth()) {
            // Relative humidity is the big number above, so the row has the other two measures.
            sheet.dewPoint?.let { ReadingCell("Dew point", it, Modifier.weight(1f)) }
            ah?.let { ReadingCell("Water in air", moistureValue(it), Modifier.weight(1f)) }
        }
    }
    ah?.let {
        Spacer(Modifier.height(18.dp))
        MoistureBar(it)
    }
    sheet.chart?.let { chart ->
        Spacer(Modifier.height(22.dp))
        MetricBarChart(chart, sheet.accent)
    }
}

/** One labelled reading in the Humidity sheet's readings row. */
@Composable
private fun ReadingCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label.uppercase(), color = TextSecondary, fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(value, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = 17.sp))
    }
}

/** Dry-to-humid bar, 0–20 g/kg, with a marker at the reading and a one-line caption. */
@Composable
private fun MoistureBar(ah: Double) {
    val band = moistureBand(ah)
    val bandColor = when (band) { "Very dry" -> Amber; "Moderate" -> Green; else -> Cyan }
    val track = TextSecondary.copy(alpha = 0.14f)
    val marker = TextPrimary
    val dryEnd = (DRY_AIR_G_PER_KG / MOISTURE_SCALE_MAX).toFloat()
    val humidStart = (HUMID_AIR_G_PER_KG / MOISTURE_SCALE_MAX).toFloat()
    val at = (ah / MOISTURE_SCALE_MAX).toFloat().coerceIn(0f, 1f)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("WATER IN THE AIR", color = TextSecondary, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, modifier = Modifier.weight(1f))
        Text(band, color = bandColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
    Spacer(Modifier.height(10.dp))
    // Decorative: the band is named in words just above.
    Canvas(Modifier.fillMaxWidth().height(16.dp)) {
        val h = 8.dp.toPx()
        val y = (size.height - h) / 2f
        val r = CornerRadius(h / 2f)
        drawRoundRect(track, Offset(0f, y), Size(size.width, h), r)
        // The three bands, faintly; the band the reading is in, stronger.
        val bands = listOf(Triple(0f, dryEnd, Amber), Triple(dryEnd, humidStart, Green), Triple(humidStart, 1f, Cyan))
        bands.forEach { (from, to, c) ->
            val active = at >= from && (at < to || (to == 1f && at <= 1f))
            drawRoundRect(c.copy(alpha = if (active) 0.85f else 0.30f),
                Offset(size.width * from + 1.dp.toPx(), y), Size(size.width * (to - from) - 2.dp.toPx(), h), r)
        }
        val cx = (size.width * at).coerceIn(size.height / 2f, size.width - size.height / 2f)
        drawCircle(marker, radius = size.height / 2f - 1.dp.toPx(), center = Offset(cx, size.height / 2f))
    }
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth()) {
        Text("Very dry", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text("Moderate", color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Text("Humid", color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Text(moistureNote(ah), color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
}

// ── Illness activity: CDC's weekly level for the state (H1 phase 2) ─────────────

/** Sheet title, and the key [DetailSheetContent] dispatches on. Not "allergy": CDC's data counts
 * ER visits for colds, flu, RSV and COVID-19 and says nothing about pollen. */
internal const val ILLNESS_TITLE = "Illness activity"

/** What CDC's figure counts, in the card's and the sheet's subtitle. */
private const val ILLNESS_COVERS = "Colds, flu, RSV & COVID-19"

/** One colour per step of CDC's five-step scale, calmest first. */
private val illnessStepColors = listOf(Green, Teal, Amber, Orange, Coral)

private fun illnessColor(level: String): Color =
    illnessStepColors.getOrElse(RespiratoryLevels.step(level)) { Teal }

/** CDC's five steps as segments, this week's filled strongest. Decorative: the level is in words. */
@Composable
private fun IllnessMeter(level: String, height: Dp) {
    val step = RespiratoryLevels.step(level)
    val empty = TextSecondary.copy(alpha = 0.14f)
    Row(Modifier.fillMaxWidth().height(height), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        illnessStepColors.forEachIndexed { i, c ->
            Box(
                Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(height / 2))
                    .background(if (i <= step) c.copy(alpha = if (i == step) 1f else 0.45f) else empty)
            )
        }
    }
}

/** Full-width card under Atmosphere: the level, what it counts and where, and a small meter. */
@Composable
fun IllnessTile(a: RespiratoryActivity, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = illnessColor(a.level)
    GlassCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = color, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ILLNESS_TITLE.uppercase(), color = TextSecondary, fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                Text(a.level, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("$ILLNESS_COVERS · ${a.state}", color = TextPrimary, fontSize = 13.sp)
                Spacer(Modifier.height(2.dp))
                IllnessMeter(a.level, 6.dp)
            }
        }
    }
}

@Composable
private fun IllnessDetailContent(sheet: DetailSheet.Metric) {
    val a = sheet.respiratory ?: return
    val color = illnessColor(a.level)
    SectionLabel(Icons.Filled.HealthAndSafety, ILLNESS_TITLE, color)
    Spacer(Modifier.height(14.dp))
    Text(a.level, color = color, fontSize = 40.sp, fontWeight = FontWeight.Bold)
    Text("$ILLNESS_COVERS · ${a.state}", color = TextPrimary, fontSize = 15.sp)
    Spacer(Modifier.height(16.dp))
    IllnessMeter(a.level, 10.dp)
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth()) {
        Text("Very low", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Text("Very high", color = TextSecondary, fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(16.dp))
    Text(
        "How busy emergency departments in ${a.state} have been with colds, flu, RSV and " +
            "COVID-19, compared with other weeks. It describes the whole state, not your street, " +
            "and isn't a forecast.",
        color = TextSecondary, fontSize = 15.sp, lineHeight = 22.sp
    )
    // The one place the two H1 measures meet: a pointer to the Humidity sheet, not a combined score.
    sheet.airMoisture?.takeIf { it < DRY_AIR_G_PER_KG }?.let {
        Spacer(Modifier.height(10.dp))
        Text(
            // Flu only: the research is about flu, not colds, RSV or COVID-19 in general.
            "The air is very dry today (${moistureValue(it)}). Long dry spells have been linked " +
                "to more flu — see Humidity.",
            color = TextSecondary, fontSize = 15.sp, lineHeight = 22.sp
        )
    }
    Spacer(Modifier.height(14.dp))
    Text(RespiratoryLevels.caption(a), color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
}

// ── Wind: compass rose + intensity strip ──────────────────────────────────────

@Composable
private fun WindDetailContent(sheet: DetailSheet.Metric) {
    val accent = sheet.accent
    val textPrimary = TextPrimary
    val textSec = TextSecondary
    val ringColor = TextSecondary.copy(alpha = 0.18f)
    val tickColor = TextSecondary.copy(alpha = 0.55f)

    SectionLabel(sheet.icon, sheet.title, accent)
    Spacer(Modifier.height(12.dp))
    Text(sheet.description, color = textSec, fontSize = 15.sp, lineHeight = 22.sp)
    Spacer(Modifier.height(24.dp))

    // Speed + gust row. Deliberately just these two, at their original spacious size — a third
    // column (PEAK TODAY) was tried here and found to crowd/compete for space at larger system
    // font sizes (user-reported, real device, larger Display size setting): three Bold values in
    // one SpaceEvenly Row don't leave enough slack to absorb Android's font-scale multiplier the
    // way two did. Peak gust is shown as its own line below instead — a single short line has no
    // sibling to compete with, so it scales safely regardless of system text size.
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SPEED", color = textSec, fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
            Spacer(Modifier.height(4.dp))
            Text(sheet.value, color = accent, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        if (!sheet.windGust.isNullOrBlank()) {
            Box(Modifier.width(1.dp).height(52.dp).background(textSec.copy(alpha = 0.18f)))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("GUSTS", color = textSec, fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                Spacer(Modifier.height(4.dp))
                Text(sheet.windGust, color = textPrimary, fontSize = 34.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    // Today's forecast peak gust (Open-Meteo's wind_gusts_10m_max) — a real forecast signal,
    // distinct from GUSTS above (current reading only). Its own line, not a third competing
    // column, and not capped at maxLines = 1 — at a large system font size this may still wrap,
    // but wrapping a single supplementary line is harmless (unlike the widget's Glance Text,
    // Compose's Text here can grow the layout to fit rather than getting clipped by a fixed
    // container).
    if (!sheet.windGustMax.isNullOrBlank()) {
        Spacer(Modifier.height(12.dp))
        Text(
            "Peak gust today: ${sheet.windGustMax}",
            color = textSec,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    Spacer(Modifier.height(28.dp))

    // Compass rose
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Box(modifier = Modifier.size(164.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension / 2f - 2.dp.toPx()
                val innerR = outerR * 0.72f

                drawCircle(color = ringColor, radius = outerR, center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx()))
                drawCircle(color = ringColor.copy(alpha = 0.5f), radius = innerR, center = Offset(cx, cy),
                    style = Stroke(width = 0.75.dp.toPx()))

                for (i in 0 until 8) {
                    val rad = i * 45.0 * PI / 180.0
                    val s = sin(rad).toFloat(); val c = cos(rad).toFloat()
                    val isCardinal = i % 2 == 0
                    val tickIn = if (isCardinal) outerR * 0.82f else outerR * 0.89f
                    drawLine(
                        color = if (isCardinal) tickColor else tickColor.copy(alpha = 0.45f),
                        start = Offset(cx + tickIn * s, cy - tickIn * c),
                        end = Offset(cx + outerR * 0.96f * s, cy - outerR * 0.96f * c),
                        strokeWidth = if (isCardinal) 1.5.dp.toPx() else 0.75.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Needle — points toward the direction wind is coming FROM
                val angleDeg = windDirToAngle(sheet.windDir)
                val rad = angleDeg * PI / 180.0
                val nSin = sin(rad).toFloat(); val nCos = cos(rad).toFloat()
                val needleLen = innerR * 0.82f

                // Tail (opposite direction, faded)
                drawLine(
                    color = accent.copy(alpha = 0.30f),
                    start = Offset(cx, cy),
                    end = Offset(cx - nSin * needleLen * 0.32f, cy + nCos * needleLen * 0.32f),
                    strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round
                )
                // Main shaft
                drawLine(
                    color = accent,
                    start = Offset(cx, cy),
                    end = Offset(cx + nSin * needleLen, cy - nCos * needleLen),
                    strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round
                )
                // Center dot
                drawCircle(color = accent, radius = 5.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = ringColor, radius = 3.dp.toPx(), center = Offset(cx, cy))
            }
            // Cardinal labels
            Text("N", color = textSec, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp))
            Text("S", color = textSec, fontSize = 11.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp))
            Text("E", color = textSec, fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp))
            Text("W", color = textSec, fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 2.dp))
        }
    }

    // Hourly intensity strip
    sheet.chart?.let { chart ->
        Spacer(Modifier.height(24.dp))
        Text("THROUGHOUT THE DAY", color = textSec, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
        Spacer(Modifier.height(10.dp))
        val values = chart.values
        val mn = values.minOrNull() ?: 0f
        val mx = values.maxOrNull() ?: 1f
        val rng = (mx - mn).coerceAtLeast(1f)
        val dayChangeI = chart.dayChangeIndex
        val divColor = textSec.copy(alpha = 0.30f)
        Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
            val n = values.size
            val gap = 2.5.dp.toPx()
            val barW = ((size.width - gap * (n - 1)) / n).coerceAtLeast(1f)
            val r = CornerRadius(3.dp.toPx())
            values.forEachIndexed { i, v ->
                val barH = size.height * (0.18f + 0.80f * ((v - mn) / rng))
                drawRoundRect(
                    color = windIntensityColor(windToKmh(v, chart.unit)),
                    topLeft = Offset(i * (barW + gap), size.height - barH),
                    size = Size(barW, barH), cornerRadius = r
                )
            }
            if (dayChangeI != null && dayChangeI in 1 until n) {
                val x = (dayChangeI * (barW + gap)) - gap / 2f
                drawLine(divColor, Offset(x, 0f), Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f)))
            }
        }
        val n = chart.labels.size
        val idxs = listOf(0, n / 4, n / 2, 3 * n / 4, n - 1).distinct().filter { it in chart.labels.indices }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            idxs.forEach { i ->
                val isTmrw = dayChangeI != null && i == idxs.firstOrNull { it >= dayChangeI }
                Text(if (isTmrw) "tmrw" else chart.labels[i], color = textSec, fontSize = 11.sp,
                    fontWeight = if (isTmrw) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
        Spacer(Modifier.height(10.dp))
        // Speed legend
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Calm" to windIntensityColor(5f), "Breezy" to windIntensityColor(25f),
                   "Windy" to windIntensityColor(45f), "Strong" to windIntensityColor(65f))
                .forEach { (label, color) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(2.dp)))
                        Spacer(Modifier.width(4.dp))
                        Text(label, color = textSec, fontSize = 10.sp)
                    }
                }
        }
    }
}

// ── Feels Like: dual-line apparent vs actual ──────────────────────────────────

@Composable
private fun FeelsLikeDetailContent(sheet: DetailSheet.Metric) {
    val accent = sheet.accent
    val textSec = TextSecondary
    val dashColor = TextSecondary.copy(alpha = 0.55f)
    val fillColor = accent.copy(alpha = 0.13f)

    SectionLabel(sheet.icon, sheet.title, accent)
    Spacer(Modifier.height(14.dp))
    Text(sheet.value, color = accent, fontSize = 40.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Text(sheet.description, color = textSec, fontSize = 15.sp, lineHeight = 22.sp)

    val feelsVals = sheet.chart?.values
    val actualInts = sheet.hourlyActualTemps
    if (feelsVals != null && actualInts != null && feelsVals.size >= 2 && actualInts.size >= 2) {
        val n = minOf(feelsVals.size, actualInts.size)
        val actualVals = actualInts.map { it.toFloat() }

        // Comparison pill
        val diff = (feelsVals.firstOrNull()?.toInt() ?: 0) - (actualInts.firstOrNull() ?: 0)
        if (diff != 0) {
            Spacer(Modifier.height(12.dp))
            val msg = if (diff > 0) "Feels $diff° warmer than actual" else "Feels ${-diff}° cooler than actual"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) { Text(msg, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
        }

        Spacer(Modifier.height(22.dp))
        Text("FEELS LIKE VS ACTUAL", color = textSec, fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
        Spacer(Modifier.height(10.dp))

        // Legend
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(16.dp, 2.dp).background(accent))
                Spacer(Modifier.width(6.dp))
                Text("Feels like", color = textSec, fontSize = 12.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(16.dp, 2.dp)) {
                    drawLine(
                        color = dashColor,
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f))
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text("Actual temp", color = textSec, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(10.dp))

        val accentCapture = accent
        val dashCapture = dashColor
        val fillCapture = fillColor
        Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            val allVals = feelsVals.take(n) + actualVals.take(n)
            val mn = allVals.min()
            val mx = allVals.max()
            val rng = (mx - mn).coerceAtLeast(1f)
            val pad = 10.dp.toPx()

            fun xAt(i: Int) = (i.toFloat() / (n - 1)) * size.width
            fun yAt(v: Float) = size.height - pad - ((v - mn) / rng) * (size.height - 2 * pad)

            // Gap fill between the two curves
            val gapPath = Path()
            feelsVals.take(n).forEachIndexed { i, v ->
                val x = xAt(i); val y = yAt(v)
                if (i == 0) gapPath.moveTo(x, y) else gapPath.lineTo(x, y)
            }
            for (i in (n - 1) downTo 0) {
                gapPath.lineTo(xAt(i), yAt(actualVals[i]))
            }
            gapPath.close()
            drawPath(gapPath, color = fillCapture)

            // Actual temp line (dashed)
            val actualPath = Path()
            actualVals.take(n).forEachIndexed { i, v ->
                val x = xAt(i); val y = yAt(v)
                if (i == 0) actualPath.moveTo(x, y) else actualPath.lineTo(x, y)
            }
            drawPath(actualPath, color = dashCapture,
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))))

            // Feels-like line (solid)
            val feelsPath = Path()
            feelsVals.take(n).forEachIndexed { i, v ->
                val x = xAt(i); val y = yAt(v)
                if (i == 0) feelsPath.moveTo(x, y) else feelsPath.lineTo(x, y)
            }
            drawPath(feelsPath, color = accentCapture,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Now dot
            drawCircle(color = accentCapture, radius = 4.dp.toPx(),
                center = Offset(xAt(0), yAt(feelsVals.first())))

            // Day-change marker
            val dayChangeI = sheet.chart?.dayChangeIndex
            if (dayChangeI != null && dayChangeI in 1 until n) {
                val x = xAt(dayChangeI)
                drawLine(dashCapture.copy(alpha = 0.40f), Offset(x, 0f), Offset(x, size.height),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f)))
            }
        }

        // Time axis
        sheet.chart?.let { chart ->
            val labels = chart.labels
            val dayChangeI = chart.dayChangeIndex
            val ln = labels.size
            val idxs = listOf(0, ln / 4, ln / 2, 3 * ln / 4, ln - 1).distinct().filter { it in labels.indices }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                idxs.forEach { i ->
                    val isTmrw = dayChangeI != null && i == idxs.firstOrNull { it >= dayChangeI }
                    Text(if (isTmrw) "tmrw" else labels[i], color = textSec, fontSize = 11.sp,
                        fontWeight = if (isTmrw) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

// ── Pressure: the trend first, then a line over the next 24 hours (V3) ──────────

@Composable
private fun PressureDetailContent(sheet: DetailSheet.Metric) {
    val accent = sheet.accent
    val textSec = TextSecondary
    val values = sheet.chart?.values?.map { it.roundToInt() }.orEmpty()
    val trend = PressureTrend.of(values)
    SectionLabel(sheet.icon, sheet.title, accent)
    Spacer(Modifier.height(14.dp))
    Text(trend?.word ?: "${sheet.value} hPa", color = accent, fontSize = 34.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    Text(sheet.description, color = textSec, fontSize = 15.sp, lineHeight = 22.sp)
    val chart = sheet.chart ?: return
    if (values.size < 2) return

    Spacer(Modifier.height(22.dp))
    Text("NEXT ${values.size} HOURS", color = textSec, fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
    Spacer(Modifier.height(10.dp))
    val hi = values.indices.maxBy { values[it] }
    val lo = values.indices.minBy { values[it] }
    val lineColor = accent
    val guide = textSec.copy(alpha = 0.25f)
    val dayChangeI = chart.dayChangeIndex
    // At least 4 hPa of range, so a steady day draws flat rather than as jagged noise. The
    // scale labels are the chart's top and bottom, so they line up with the line.
    val mid = (values[lo] + values[hi]) / 2f
    val half = maxOf((values[hi] - values[lo]) / 2f, 2f)
    val top = (mid + half).roundToInt()
    val bottom = (mid - half).roundToInt()
    Row(Modifier.fillMaxWidth().height(120.dp)) {
        Column(Modifier.fillMaxHeight().padding(end = 6.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text("$top", color = textSec, fontSize = 10.sp)
            Text("$bottom", color = textSec, fontSize = 10.sp)
        }
        Canvas(Modifier.weight(1f).fillMaxHeight()) {
            val n = values.size
            val pad = 0f
            fun x(i: Int) = i.toFloat() / (n - 1) * size.width
            fun y(v: Int) = pad + (1f - (v - (mid - half)) / (2 * half)) * (size.height - 2 * pad)
            listOf(0f, size.height).forEach { gy ->
                drawLine(guide, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 0.75.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
            }
            if (dayChangeI != null && dayChangeI in 1 until n) {
                drawLine(guide, Offset(x(dayChangeI), 0f), Offset(x(dayChangeI), size.height),
                    strokeWidth = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f)))
            }
            val path = Path()
            values.forEachIndexed { i, v -> if (i == 0) path.moveTo(x(i), y(v)) else path.lineTo(x(i), y(v)) }
            drawPath(path, lineColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(x(0), y(values[0])))
        }
    }
    val labels = chart.labels
    val ln = labels.size
    val idxs = listOf(0, ln / 4, ln / 2, 3 * ln / 4, ln - 1).distinct().filter { it in labels.indices }
    Row(Modifier.fillMaxWidth().padding(start = 30.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        idxs.forEach { i ->
            val isTmrw = dayChangeI != null && i == idxs.firstOrNull { it >= dayChangeI }
            Text(if (isTmrw) "tmrw" else labels[i], color = textSec, fontSize = 11.sp,
                fontWeight = if (isTmrw) FontWeight.SemiBold else FontWeight.Normal)
        }
    }
    Spacer(Modifier.height(10.dp))
    fun at(i: Int) = labels.getOrNull(i)?.let { "at $it" } ?: ""
    val parts = listOfNotNull(
        "Now ${values[0]} hPa",
        if (values[hi] > values[0]) "high ${values[hi]} ${at(hi)}" else null,
        if (values[lo] < values[0]) "low ${values[lo]} ${at(lo)}" else null,
    )
    Text(parts.joinToString(" · "),
        color = textSec, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    Text("Measured at ground level, so the number depends on altitude — the direction is what tells you something.",
        color = textSec.copy(alpha = 0.7f), fontSize = 12.sp, lineHeight = 17.sp)
}

// ── Precipitation: one chart, amount on a real scale ─────────────────────────

@Composable
private fun PrecipDetailContent(sheet: DetailSheet.Metric) {
    val accent = sheet.accent
    val textSec = TextSecondary

    SectionLabel(sheet.icon, sheet.title, accent)
    Spacer(Modifier.height(14.dp))
    Text(sheet.value, color = accent, fontSize = 40.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    Text(sheet.description, color = textSec, fontSize = 15.sp, lineHeight = 22.sp)

    val o = sheet.precipOutlook ?: return
    Spacer(Modifier.height(22.dp))
    Text(if (o.barsAreChance) "CHANCE BY HOUR" else "EXPECTED AMOUNT BY HOUR", color = textSec, fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
    Spacer(Modifier.height(10.dp))
    PrecipScaleChart(o, accent)
    Spacer(Modifier.height(12.dp))
    Text(PrecipOutlook.chartCaption(o), color = textSec.copy(alpha = 0.8f), fontSize = 12.sp, lineHeight = 17.sp)
}

/**
 * The precipitation sheet's chart: one bar per hour on a real scale — the expected amount in mm,
 * in or cm, labelled on the left, with dashed lines where moderate and heavy rain start (AMS) —
 * and under it the chance every third hour and at the peak and wettest hours. When nothing measurable is forecast the bars are the
 * chance (0–100%) with a dashed line at 40%, "likely", and the row of percentages is left out.
 */
@Composable
private fun PrecipScaleChart(o: PrecipOutlook.Outlook, accent: Color) {
    val n = o.bars.size
    if (n == 0) return
    val textSec = TextSecondary
    val guide = textSec.copy(alpha = 0.30f)
    val track = textSec.copy(alpha = 0.08f)
    val measurer = rememberTextMeasurer()
    val labelStyle = LocalTextStyle.current.copy(color = textSec, fontSize = 10.sp)
    val chance = o.barsAreChance
    val top = o.scaleTop
    // Value labels on the left: the top (with its unit), 0, and each dashed line.
    val lines = if (chance) listOf(PrecipOutlook.LIKELY.toDouble()) else o.bandLines
    val topText = measurer.measure(if (chance) "100%" else "${PrecipOutlook.scaleNumber(top)} ${o.scaleUnit}", labelStyle)
    val zeroText = measurer.measure(if (chance) "0%" else "0", labelStyle)
    val lineTexts = lines.map { measurer.measure(if (chance) "${PrecipOutlook.scaleNumber(it)}%" else PrecipOutlook.scaleNumber(it), labelStyle) }
    val density = LocalDensity.current
    val axisPx = (listOf(topText, zeroText) + lineTexts).maxOf { it.size.width } + with(density) { 6.dp.toPx() }
    val dayChangeI = o.labels.indexOfFirst { it == "12 AM" }.takeIf { it > 0 }

    Canvas(Modifier.fillMaxWidth().height(128.dp)) {
        val plotTop = topText.size.height / 2f
        val plotBottom = size.height - zeroText.size.height / 2f
        val plotH = plotBottom - plotTop
        val gap = 2.dp.toPx()
        val plotW = size.width - axisPx
        val barW = ((plotW - gap * (n - 1)) / n).coerceAtLeast(1f)
        val r = CornerRadius(2.dp.toPx())
        fun yOf(v: Double) = plotBottom - plotH * (v / top).toFloat().coerceIn(0f, 1f)
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))

        o.bars.forEachIndexed { i, v ->
            val x = axisPx + i * (barW + gap)
            drawRoundRect(track, Offset(x, plotTop), Size(barW, plotH), r)
            val h = (v.coerceIn(0f, 1f) * plotH).coerceAtLeast(if (v > 0f) 2.dp.toPx() else 0f)
            if (h > 0f) {
                drawRoundRect(if (o.snowHours.getOrElse(i) { false }) snowBarColor else accent,
                    Offset(x, plotBottom - h), Size(barW, h), r)
            }
        }
        // Guides over the bars, so a tall bar doesn't hide them.
        listOf(plotTop, plotBottom).forEach { gy ->
            drawLine(guide, Offset(axisPx, gy), Offset(size.width, gy), strokeWidth = 0.75.dp.toPx())
        }
        lines.forEach { v ->
            val gy = yOf(v)
            drawLine(textSec.copy(alpha = 0.55f), Offset(axisPx, gy), Offset(size.width, gy),
                strokeWidth = 1.dp.toPx(), pathEffect = dash)
        }
        // Labels, top and 0 first; a line label too close to one already drawn is left out.
        val drawn = mutableListOf<Float>()
        fun label(t: androidx.compose.ui.text.TextLayoutResult, y: Float) {
            if (drawn.any { kotlin.math.abs(it - y) < t.size.height }) return
            drawn += y
            drawText(t, topLeft = Offset(axisPx - 6.dp.toPx() - t.size.width,
                (y - t.size.height / 2f).coerceIn(0f, size.height - t.size.height)))
        }
        // Line labels before "0": the baseline reads as zero anyway, a dashed line without its
        // number doesn't (the 0.1 in line, 2026-12-14).
        label(topText, plotTop)
        lines.forEachIndexed { k, v -> label(lineTexts[k], yOf(v)) }
        label(zeroText, plotBottom)

        if (dayChangeI != null && dayChangeI < n) {
            val x = axisPx + dayChangeI * (barW + gap) - gap / 2f
            drawLine(guide, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f)))
        }
    }
    val axisDp = with(density) { axisPx.toDp() }
    if (!chance && o.chances.size >= n) {
        Spacer(Modifier.height(4.dp))
        ChanceRow(o.chances.take(n), PrecipOutlook.chanceLabelHours(o), accent, Modifier.padding(start = axisDp))
    }
    Spacer(Modifier.height(4.dp))
    HourAxisLabels(o.labels, dayChangeI, n, Modifier.padding(start = axisDp))
}

/** The chances at [idxs] ([PrecipOutlook.chanceLabelHours]), each under its own bar; "likely"
 * chances (40%+) in bold accent. */
@Composable
private fun ChanceRow(chances: List<Int>, idxs: List<Int>, accent: Color, modifier: Modifier = Modifier) {
    val textSec = TextSecondary
    val n = chances.size
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            idxs.forEach { i ->
                val likely = chances[i] >= PrecipOutlook.LIKELY
                Text("${chances[i]}%", color = if (likely) accent else textSec, fontSize = 10.sp, maxLines = 1,
                    fontWeight = if (likely) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    ) { measurables, constraints ->
        val w = constraints.maxWidth
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val h = placeables.maxOfOrNull { it.height } ?: 0
        val xs = placeables.mapIndexed { k, pl ->
            val center = (idxs[k] + 0.5f) / n * w
            (center - pl.width / 2f).roundToInt().coerceIn(0, (w - pl.width).coerceAtLeast(0))
        }
        // At large text sizes neighbouring labels can touch ("100% 88%", Juneau at font scale
        // 1.3): place the highest chances first and leave out any label that would touch one.
        val minGap = 4.dp.roundToPx()
        val kept = mutableListOf<Int>()
        placeables.indices.sortedByDescending { chances[idxs[it]] }.forEach { k ->
            val l = xs[k] - minGap; val r = xs[k] + placeables[k].width + minGap
            if (kept.none { j -> xs[j] < r && xs[j] + placeables[j].width > l }) kept += k
        }
        layout(w, h) {
            kept.forEach { k -> placeables[k].place(xs[k], 0) }
        }
    }
}

@Composable
private fun MoonDetailContent(sheet: DetailSheet.Metric) {
    val cal = java.util.Calendar.getInstance()
    val moonPhase = MoonCalculator.phase(cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1, cal.get(java.util.Calendar.DAY_OF_MONTH))
    val litCol  = Color(0xFFE0D8BC)
    val darkCol = Color(0xFF1A2230)
    val textPrimary = TextPrimary
    val textSec = TextSecondary
    val accent = sheet.accent

    SectionLabel(sheet.icon, sheet.title, accent)
    Spacer(Modifier.height(20.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(110.dp)) {
            val r = size.minDimension / 2f - 3.dp.toPx()
            drawCircle(color = darkCol.copy(alpha = 0.35f), radius = r + 3.dp.toPx())
            drawMoonPhase(center, r, moonPhase.toFloat(), litCol, darkCol)
            drawCircle(color = accent.copy(alpha = 0.22f), radius = r, style = Stroke(width = 1.5.dp.toPx()))
        }
        Spacer(Modifier.width(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(sheet.value, color = textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            // description = "PhaseName · XX% illuminated. Next event."
            val illumPart = sheet.description.substringAfter("·").trim().substringBefore(".").trim()
            if (illumPart.isNotBlank()) Text(illumPart, color = textSec, fontSize = 14.sp)
            val nextEvent = sheet.description.split(". ").getOrNull(1)?.trimEnd('.')
            if (!nextEvent.isNullOrBlank()) {
                Text(nextEvent, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }

    Spacer(Modifier.height(22.dp))

    // Phase cycle, in about two lines (V7). Spring and neap tides stay: the Tides card refers here.
    val phaseDesc = when {
        moonPhase < 0.0625 || moonPhase >= 0.9375 -> "Not visible tonight, so skies are at their darkest. Sun and moon line up: the month's biggest tides (spring tides)."
        moonPhase < 0.1875 -> "A thin crescent in the west after sunset, growing each night."
        moonPhase < 0.3125 -> "Half lit and high in the evening sky. The month's smallest tides (neap tides)."
        moonPhase < 0.4375 -> "More than half lit and still growing; nights are getting brighter."
        moonPhase < 0.5625 -> "Rises at sunset and sets at sunrise — the brightest nights. The month's biggest tides (spring tides)."
        moonPhase < 0.6875 -> "Shrinking now; rises after sunset and sets after sunrise."
        moonPhase < 0.8125 -> "Half lit, rising around midnight and high in the morning. The month's smallest tides (neap tides)."
        else               -> "A thin crescent in the east before sunrise; the cycle is nearly done."
    }
    Text(phaseDesc, color = textSec, fontSize = 14.sp, lineHeight = 21.sp)
}

// ── Tides: today's high/low predictions ───────────────────────────────────────

@Composable
private fun TideDetailContent(sheet: DetailSheet.Metric) {
    val accent = sheet.accent
    val textSec = TextSecondary
    val events = sheet.tideEvents.orEmpty()

    SectionLabel(sheet.icon, sheet.title, accent)
    Spacer(Modifier.height(14.dp))
    // description = "Today's tide predictions for <station>, the nearest NOAA tide-prediction
    // station. <events...>." — the station-name sentence reads better on its own up top than
    // repeated ahead of every row below.
    val stationSentence = sheet.description.substringBefore(". ") + "."
    Text(stationSentence, color = textSec, fontSize = 14.sp, lineHeight = 21.sp)
    Spacer(Modifier.height(20.dp))

    if (events.isEmpty()) {
        Text("No tide predictions available for today.", color = textSec, fontSize = 14.sp)
    } else {
        events.forEach { e ->
            DetailRow(
                "${if (e.type == TideType.HIGH) "High tide" else "Low tide"} · ${e.timeLabel}",
                e.heightLabel
            )
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(
        "Tide predictions from NOAA's Center for Operational Oceanographic Products and Services (CO-OPS), public domain, US coastal and tidally-influenced waters only.",
        color = textSec, fontSize = 11.sp, lineHeight = 16.sp
    )
}

/** The detail sheet for [day] — opened from [DailyCard]. */
fun daySheet(d: WeatherData, day: DayEntry): DetailSheet.Day =
    DetailSheet.Day(day, d.windUnit, d.precipUnit, d.snowUnit)

/**
 * One day of the 7-day forecast, laid out like every other detail sheet (2026-12-14): the section
 * label (the date), the large value (high and low, with the day's glyph), a sentence, then the
 * day's tips, its hour-by-hour strip and its readings. Until then a day grew into a full-screen
 * page with its own back arrow, unlike any other card.
 */
@Composable
private fun DayDetailContent(sheet: DetailSheet.Day) {
    val day = sheet.day
    val textSec = TextSecondary
    SectionLabel(Icons.Filled.CalendarMonth, day.fullDateLabel, Green)
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        WeatherGlyph(code = day.icon, isDay = true, size = 44.dp)
        Spacer(Modifier.width(14.dp))
        Text("${day.highC}°", color = Green, fontSize = 40.sp, fontWeight = FontWeight.Bold)
        Text("  /  ${day.lowC}°", color = textSec, fontSize = 24.sp, fontWeight = FontWeight.Medium)
    }
    Spacer(Modifier.height(14.dp))
    Text(daySentence(day, sheet.precipUnit, sheet.snowUnit), color = textSec, fontSize = 15.sp, lineHeight = 22.sp)
    // Practical "how to plan around this day" advice — conclusion first, before the numbers.
    if (day.tips.isNotEmpty()) {
        Spacer(Modifier.height(16.dp))
        Column {
            day.tips.forEachIndexed { i, tip ->
                if (i > 0) Spacer(Modifier.height(8.dp))
                TipBanner(tip)
            }
        }
    }
    // This day's own hours, from the same HourEntry values as the main screen's strip.
    if (day.dayHourly.size >= 2) {
        Spacer(Modifier.height(22.dp))
        SheetSectionTitle("Hour by hour")
        Spacer(Modifier.height(10.dp))
        DayHourlyStrip(day.dayHourly)
    }
    Spacer(Modifier.height(22.dp))
    SheetSectionTitle("Details")
    Spacer(Modifier.height(4.dp))
    DetailRow("Sunrise", day.sunrise ?: "--")
    DetailRow("Sunset", day.sunset ?: "--")
    DetailRow("Max UV index", day.uvMax?.toString() ?: "--")
    DetailRow("Chance of ${precipWord(day.snowfallSum)}", day.precipProbMax?.let { "$it%" } ?: "--")
    DetailRow("Precipitation", dayAmount(day.precipSumMm ?: 0.0, sheet.precipUnit))
    // snowUnit, not precipUnit: metric snowfall is in cm while precipitation is in mm.
    day.snowfallSum?.takeIf { it > 0.0 }?.let { DetailRow("Snowfall", dayAmount(it, sheet.snowUnit)) }
    DetailRow("Max wind", day.windMaxKmh?.let { "$it ${sheet.windUnit}" } ?: "--")
}

/** A heading inside a detail sheet ("EXPECTED AMOUNT BY HOUR"): 11sp uppercase, secondary. */
@Composable
private fun SheetSectionTitle(text: String) {
    Text(text.uppercase(), color = TextSecondary, fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
}

/** "21.7 mm", "0.85 in" — one decimal, two for inches, like the precipitation card. */
private fun dayAmount(v: Double, unit: String): String =
    String.format(java.util.Locale.US, if (unit == "in") "%.2f %s" else "%.1f %s", v, unit)

/** The day sheet's sentence: the condition, then the chance and amount of rain or snow. */
private fun daySentence(day: DayEntry, precipUnit: String, snowUnit: String): String = buildString {
    append(day.phrase?.trimEnd('.')?.let { "$it." } ?: "")
    val chance = day.precipProbMax
    val snow = day.snowfallSum?.takeIf { it > 0.0 }
    val rain = day.precipSumMm?.takeIf { it > 0.0 }
    when {
        // precipSumMm includes snow's water, so a snow day names the snow and not the total.
        snow != null -> append(" About ${dayAmount(snow, snowUnit)} of snow" + (chance?.let { ", $it% chance." } ?: "."))
        rain != null -> append(" About ${dayAmount(rain, precipUnit)} of rain" + (chance?.let { ", $it% chance." } ?: "."))
        chance != null && chance >= 40 -> append(" $chance% chance of rain or snow.")
        chance != null -> append(" Mostly dry, $chance% chance of rain or snow.")
    }
}.trim()

@Composable
fun DetailSheetContent(sheet: DetailSheet, onAlertSelected: (WeatherAlert) -> Unit = {}) {
    // verticalScroll is a general safety net, not just for AlertList: ModalBottomSheet does not
    // make its content scrollable on its own, and every sheet type here relied on its content
    // happening to fit within the sheet's max height. That held by chance for a single metric/day/
    // alert, but silently cropped content with no way to reach it once DetailSheet.AlertList could
    // stack more than fit on one screen (found via multiple simultaneous NWS alerts) — this fixes
    // that class of bug everywhere, not just the case that happened to surface it first.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 28.dp)
    ) {
        when (sheet) {
            is DetailSheet.Metric -> when (sheet.title) {
                "Wind"          -> WindDetailContent(sheet)
                "Feels like"    -> FeelsLikeDetailContent(sheet)
                "Precipitation" -> PrecipDetailContent(sheet)
                "Moon Phase"    -> MoonDetailContent(sheet)
                "Tides"         -> TideDetailContent(sheet)
                "Daylight"      -> DaylightDetailContent(sheet)
                "Humidity"      -> HumidityDetailContent(sheet)
                "Pressure"      -> PressureDetailContent(sheet)
                "UV Index"      -> UvDetailContent(sheet)
                "Air Quality"   -> AqiDetailContent(sheet)
                "Visibility"    -> DefaultMetricContent(sheet, colorFor = visibilityColor(sheet.chart?.unit.orEmpty()))
                ILLNESS_TITLE   -> IllnessDetailContent(sheet)
                else            -> DefaultMetricContent(sheet)
            }
            is DetailSheet.Day -> DayDetailContent(sheet)
            is DetailSheet.Alert -> AlertDetailContent(sheet.alert)
            // A tappable summary list, not every alert's full write-up stacked at full height —
            // that older approach buried whichever alert was 2nd or 3rd under the others' full
            // description/instruction text (exactly the content someone most needs to actually
            // read for a safety-relevant message), and relied on this sheet's content always
            // fitting within one screen, which stopped holding once there were enough alerts.
            // Tapping a row hands off to the same DetailSheet.Alert single-alert view every other
            // entry point already uses.
            is DetailSheet.AlertList -> Column {
                Text("Active Advisories", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${sheet.alerts.size} advisories for this location", color = TextSecondary, fontSize = 14.sp
                )
                Spacer(Modifier.height(10.dp))
                sheet.alerts.forEachIndexed { i, a ->
                    if (i > 0) HorizontalDivider(color = TextSecondary.copy(alpha = 0.12f))
                    AlertSummaryRow(a, onClick = { onAlertSelected(a) })
                }
            }
            is DetailSheet.Forecast -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Cyan, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Forecast Insight", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(16.dp))
                Text(sheet.headline, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                sheet.sections.forEach { section ->
                    Spacer(Modifier.height(18.dp))
                    Text(
                        section.title.uppercase(),
                        color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(section.text, color = TextPrimary, fontSize = 15.sp, lineHeight = 22.sp)
                }
                // Everything ELSE currently worth knowing about today — plain sentences, not a
                // metrics readout (see DetailSheet.Forecast's doc comment).
                if (sheet.otherInsights.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = TextSecondary.copy(alpha = 0.12f))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "ALSO WORTH KNOWING",
                        color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    sheet.otherInsights.forEachIndexed { index, insight ->
                        if (index > 0) Spacer(Modifier.height(10.dp))
                        Row {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(Cyan)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(insight, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/** Small tinted pill for urgency/certainty (e.g. "IMMEDIATE", "LIKELY") — reuses the same fg
 * color as the rest of the sheet rather than introducing a separate badge palette. */
@Composable
private fun AlertBadge(text: String, color: Color) {
    Text(
        text.uppercase(),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** One row per alert in the [DetailSheet.AlertList] chooser — a severity dot (not the full badge
 * treatment [AlertDetailContent] uses, this is a summary, not the detail view), event name, and
 * the same [alertTimeWindow] used by [AlertBannerList] so the two stay consistent. */
@Composable
private fun AlertSummaryRow(alert: WeatherAlert, onClick: () -> Unit) {
    val (_, fg) = alertColors(alert.severity)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(fg))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(alert.event, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            (alertTimeWindow(alert) ?: alert.headline).let {
                Text(it, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun AlertDetailContent(alert: WeatherAlert) {
    val (_, fg) = alertColors(alert.severity)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = fg, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                alert.severity.name.lowercase().replaceFirstChar { it.uppercase() },
                color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp
            )
            Text(alert.event, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
    }
    if (alert.urgency != null || alert.certainty != null) {
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            alert.urgency?.let { AlertBadge(it, fg) }
            alert.certainty?.let { AlertBadge(it, fg) }
        }
    }
    // When first, in a tinted box; then NWS's own sections, each under the same small heading
    // as "What to do", all at one text size; the long area list and issuer last, as small print.
    if (alert.effectiveLabel != null || alert.expiresLabel != null) {
        Spacer(Modifier.height(14.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(fg.copy(alpha = 0.08f))
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            alert.effectiveLabel?.let { DetailRow("Starts", it) }
            alert.expiresLabel?.let { DetailRow("Ends", it) }
        }
    }
    nwsSections(alert.description).forEach { section ->
        Spacer(Modifier.height(16.dp))
        section.heading?.let { AlertSectionLabel(it) }
        Text(section.body, color = TextPrimary, fontSize = 15.sp, lineHeight = 22.sp)
    }
    alert.instruction?.takeIf { it.isNotBlank() }?.let {
        Spacer(Modifier.height(16.dp))
        AlertSectionLabel("What to do")
        Text(it, color = TextPrimary, fontSize = 15.sp, lineHeight = 22.sp)
    }
    alert.areaDesc?.takeIf { it.isNotBlank() }?.let {
        Spacer(Modifier.height(20.dp))
        AlertSectionLabel("Areas")
        Text(nwsAreaList(it), color = TextSecondary, fontSize = 13.sp, lineHeight = 19.sp)
    }
    alert.senderName?.let {
        Spacer(Modifier.height(12.dp))
        Text("Issued by $it", color = TextSecondary, fontSize = 13.sp)
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun AlertSectionLabel(text: String) {
    Text(
        text.uppercase(), color = TextSecondary, fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 15.sp)
        Text(value, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AttributionFooter(textColor: Color, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val accent = MaterialTheme.colorScheme.primary
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Weather data by Open-Meteo.com (CC BY 4.0)",
            color = textColor.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center
        )
        Text(
            "☕ Support the developer",
            color = accent, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 6.dp)
                .clickable { uriHandler.openUri("https://rzp.io/rzp/fxxMYsm") }
        )
    }
}
