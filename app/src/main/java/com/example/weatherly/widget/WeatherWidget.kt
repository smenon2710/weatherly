package com.example.weatherly.widget

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.weatherly.MainActivity
import com.example.weatherly.R
import com.example.weatherly.data.model.AlertSeverity
import com.example.weatherly.data.model.DayEntry
import com.example.weatherly.data.model.HourEntry
import com.example.weatherly.data.model.ThemePreference
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.data.model.isCelsius
import com.example.weatherly.data.prefs.ForecastCache
import com.example.weatherly.data.prefs.PreferencesStore
import com.example.weatherly.data.repository.WeatherRepository
import com.example.weatherly.location.LocationProvider
import com.example.weatherly.ui.components.GlyphColors
import com.example.weatherly.ui.components.VividGlyphColors
import com.example.weatherly.ui.components.VividOnLightGlyphColors
import com.example.weatherly.ui.components.heroBackdropIsDark
import com.example.weatherly.util.skyColor
import com.example.weatherly.util.wmoText

// ── Sizes ─────────────────────────────────────────────────────────────────────
// Three layouts, like Apple Weather's widgets (2026-12-21, user-requested): small (2×2),
// medium (4×2) and large (4×4). SizeMode.Exact, so LocalSize is the real size the launcher gives
// the widget; WidgetFit.kt picks the layout and scales text to fit it (Responsive mode only
// reported the nominal breakpoint, and fixed sizes were cropped on a real launcher).

// ── Colours ───────────────────────────────────────────────────────────────────
// The app's own theme, not the wallpaper's Material You accent: the background is the in-app
// hero's sky (skyColor(), the same source of truth) fading into the theme background, and text
// takes the hero's colours (heroTextColors() in WeatherComponents.kt) so it reads on that sky.
// Light/dark follows the app's own Light/Dark/System setting.

private val LightBackground = Color(0xFFF4F1EB)
private val DarkBackground = Color(0xFF0F1923)

private data class WPalette(
    val bgTop: Color,
    val bgBottom: Color,
    /** True when the text sits on a dark backdrop (dark theme, or a dark sky in light theme). */
    val onDark: Boolean,
    val text: Color,
    val textSecondary: Color,
    val divider: Color,
    val track: Color,
    val glyphs: GlyphColors,
)

private fun isDarkTheme(context: Context): Boolean = when (PreferencesStore(context).getThemePreference()) {
    ThemePreference.DARK -> true
    ThemePreference.LIGHT -> false
    ThemePreference.SYSTEM -> (context.resources.configuration.uiMode and
        Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

private fun palette(data: WeatherData?, isDarkTheme: Boolean): WPalette {
    val themeBg = if (isDarkTheme) DarkBackground else LightBackground
    val sky = data?.let { skyColor(it.currentIcon, it.isDay, isDarkTheme, it.timezone) } ?: themeBg
    val darkSky = data != null && heroBackdropIsDark(data.currentIcon, data.isDay, data.alerts)
    val onDark = isDarkTheme || darkSky
    // In the app a dark light-theme sky fades into cream further down the screen, past the hero.
    // A widget is all hero, so it stays mostly sky: the light text keeps its contrast at the
    // bottom (about 5:1 on a rainy night).
    val bottom = when {
        isDarkTheme -> DarkBackground
        darkSky -> lerp(sky, LightBackground, 0.25f)
        else -> LightBackground
    }
    return when {
        isDarkTheme -> WPalette(
            sky, bottom, true, Color(0xFFE0E6ED), Color(0xFF8A9BAD),
            Color(0x26E0E6ED), Color(0x26E0E6ED), VividGlyphColors,
        )
        darkSky -> WPalette(
            sky, bottom, true, Color(0xFFE0E6ED), Color(0xFFDCE3EA).copy(alpha = 0.85f),
            Color(0x33E0E6ED), Color(0x33E0E6ED), VividGlyphColors,
        )
        else -> WPalette(
            sky, bottom, false, Color(0xFF2B2F36), Color(0xFF233A4F),
            Color(0x2612263A), Color(0x1A12263A), VividOnLightGlyphColors,
        )
    }
}

// Mirrors WeatherComponents.kt's alertColors() accents — light or dark by the backdrop.
private fun alertColor(severity: AlertSeverity, onDark: Boolean): Color = when (severity) {
    AlertSeverity.EXTREME, AlertSeverity.SEVERE -> if (onDark) Color(0xFFE8927A) else Color(0xFF9C3B26)
    AlertSeverity.MODERATE -> if (onDark) Color(0xFFE0B15C) else Color(0xFF8A5A1E)
    AlertSeverity.MINOR, AlertSeverity.UNKNOWN -> if (onDark) Color(0xFF7FA8C9) else Color(0xFF3F5670)
}

// ── Widget ────────────────────────────────────────────────────────────────────

/** [data] is null only when there's truly nothing to show yet (never opened the app). */
private data class LoadedWeather(val data: WeatherData?, val cachedAt: Long?)

/** A forecast older than this gets the "Xm ago" label even when just re-served. */
private const val STALE_AFTER_MS = 5 * 60_000L

class WeatherWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dark = isDarkTheme(context)
        val transparent = PreferencesStore(context).getWidgetTransparent()
        // The device-location slot only — never the app's, which may hold a city the user was
        // browsing (A2). Read up front so the first composition already shows something real.
        val deviceCache = ForecastCache(context, ForecastCache.Slot.DEVICE)
        val cached = deviceCache.load()

        provideContent {
            // Stale-while-revalidate: show the cached forecast at once, then recompose when the
            // fetch finishes. A failed fetch leaves the cached render as the final one.
            val loaded by produceState(initialValue = LoadedWeather(cached?.first, cached?.second)) {
                val fresh = fetchFreshWeather(context)
                if (fresh != null) {
                    deviceCache.save(fresh)
                    // A forecast re-served from the repository's memory cache can be up to 30
                    // minutes old; label it like any other older forecast.
                    value = LoadedWeather(fresh, cachedAt = fresh.fetchedAt.takeIf { it > 0 && System.currentTimeMillis() - it >= STALE_AFTER_MS })
                }
            }
            WidgetContent(loaded, dark, transparent)
        }
    }

    private suspend fun fetchFreshWeather(context: Context): WeatherData? = try {
        val units = PreferencesStore(context).getUnitSystem()
        // Always the device's real location, never the app's browsing selection — the widget
        // mirroring the last city searched in-app was a user-reported confusion.
        val latLon = LocationProvider(context).currentLatLon()
        if (latLon != null) sharedRepository(context).getWeather(latLon.first, latLon.second, units).getOrNull() else null
    } catch (e: Exception) {
        null
    }
}

// GlanceAppWidget instances are created fresh per update, so WeatherRepository's 30-minute
// memory cache only helps if one repository instance outlives them: scheduled updates, resizes
// and RefreshAction share this one (without it, every update was a fresh 25–50 s fetch).
private val sharedRepoLock = Any()
@Volatile
private var sharedRepo: WeatherRepository? = null

private fun sharedRepository(context: Context): WeatherRepository =
    sharedRepo ?: synchronized(sharedRepoLock) {
        sharedRepo ?: WeatherRepository(context.applicationContext).also { sharedRepo = it }
    }

/** The OS won't update a widget more than every 30 minutes; tapping ↻ re-fetches now. */
class RefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val units = PreferencesStore(context).getUnitSystem()
        val latLon = LocationProvider(context).currentLatLon()
        if (latLon != null) {
            sharedRepository(context).getWeather(latLon.first, latLon.second, units, forceRefresh = true)
        }
        WeatherWidget().update(context, glanceId)
    }
}

// ── Root ──────────────────────────────────────────────────────────────────────

// Settings → Widget → See-through. Text contrast was set against an opaque background, so this
// stays an opt-in.
private const val TRANSPARENT_ALPHA = 0.55f

@Composable
private fun WidgetContent(loaded: LoadedWeather, isDarkTheme: Boolean, transparent: Boolean) {
    val data = loaded.data
    val p = palette(data, isDarkTheme)
    val alpha = if (transparent) TRANSPARENT_ALPHA else 1f
    val open = actionStartActivity(Intent(LocalContext.current, MainActivity::class.java))

    // A small bitmap is enough: a vertical gradient scales losslessly with FillBounds.
    val bitmap = remember(p.bgTop, p.bgBottom, alpha) {
        renderGradientBitmap(p.bgTop.copy(alpha = alpha), p.bgBottom.copy(alpha = alpha), 4, 200)
    }
    val base = GlanceModifier
        .fillMaxSize()
        .cornerRadius(22.dp)
        .background(ImageProvider(bitmap), ContentScale.FillBounds)
        .clickable(open)

    Box(modifier = base, contentAlignment = Alignment.Center) {
        if (data == null) {
            Text(
                "Open SkySpeak to set up",
                style = TextStyle(color = ColorProvider(p.textSecondary), fontSize = 12.sp),
                modifier = GlanceModifier.padding(12.dp),
            )
        } else {
            val size = LocalSize.current
            val fit = fitWidget(
                size.width.value, size.height.value,
                LocalContext.current.resources.configuration.fontScale,
                tempChars = "${data.currentTempC}°".length,
            )
            when (fit.layout) {
                WidgetLayout.LARGE -> LargeWidget(data, loaded.cachedAt, p, fit)
                WidgetLayout.MEDIUM -> MediumWidget(data, loaded.cachedAt, p, fit)
                WidgetLayout.SMALL -> SmallWidget(data, p, fit)
            }
        }
    }
}


/** A design size in sp, scaled to fit. */
private fun WidgetFit.sp(base: Float): TextUnit = (base * k).sp

/** A design size in dp, scaled to fit. */
private fun WidgetFit.dp(base: Float): Dp = (base * k).dp

// ── Small (2×2): place, temperature + icon, high/low ─────────────────────────

@Composable
private fun SmallWidget(data: WeatherData, p: WPalette, fit: WidgetFit) {
    Column(modifier = GlanceModifier.fillMaxSize().padding(horizontal = SMALL_PAD_H.dp, vertical = SMALL_PAD_V.dp)) {
        PlaceRow(data, cachedAt = null, p, fit, refresh = false)
        HeroRow(data, p, fit, SMALL_TEMP_SP, SMALL_GLYPH_DP)
        if (fit.showHighLow) HighLow(data, p, fit)
        Spacer(GlanceModifier.defaultWeight())
        if (fit.insightLines > 0) InsightLine(data, p, fit, fit.insightLines)
    }
}

// ── Medium (4×2): place, temperature + icon, insight | days ──────────────────

@Composable
private fun MediumWidget(data: WeatherData, cachedAt: Long?, p: WPalette, fit: WidgetFit) {
    Row(modifier = GlanceModifier.fillMaxSize().padding(horizontal = SMALL_PAD_H.dp, vertical = SMALL_PAD_V.dp)) {
        // fillMaxHeight, not fillMaxSize: a fill width overrides the weight and the right
        // column got no room at all.
        Column(modifier = GlanceModifier.defaultWeight().fillMaxHeight()) {
            PlaceRow(data, cachedAt, p, fit, refresh = false)
            HeroRow(data, p, fit, MEDIUM_TEMP_SP, MEDIUM_GLYPH_DP)
            Spacer(GlanceModifier.defaultWeight())
            if (fit.insightLines > 0) InsightLine(data, p, fit, fit.insightLines)
        }
        Spacer(GlanceModifier.width(MEDIUM_GAP.dp))
        Column(
            modifier = GlanceModifier.width(fit.rightColumnDp.dp).fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Today first, labelled "Today" (a weekday name read as the wrong day); its row
            // carries the now-dot.
            data.daily.take(fit.days).forEachIndexed { i, day ->
                DayRow(day, data, p, fit, MEDIUM_DAY_CHARS, label = if (i == 0) "Today" else shortDayName(day),
                    current = if (i == 0) data.currentTempC else null)
            }
        }
    }
}

// ── Large (4×4): header, insight, hours, days ────────────────────────────────

@Composable
private fun LargeWidget(data: WeatherData, cachedAt: Long?, p: WPalette, fit: WidgetFit) {
    // Sections are grouped in their own Columns: Glance silently drops children past ten in
    // one container (B29).
    Column(modifier = GlanceModifier.fillMaxSize().padding(horizontal = LARGE_PAD_H.dp, vertical = LARGE_PAD_V.dp)) {
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                PlaceRow(data, cachedAt, p, fit, refresh = true)
                HeroTemp(data, p, fit.sp(LARGE_TEMP_SP))
            }
            Column(horizontalAlignment = Alignment.End) {
                WidgetGlyph(data.currentIcon, data.isDay, fit.dp(LARGE_GLYPH_DP), p.glyphs)
                Text(
                    data.condition,
                    style = TextStyle(color = ColorProvider(p.text), fontSize = fit.sp(CONDITION_SP), fontWeight = FontWeight.Medium, textAlign = TextAlign.End),
                    maxLines = 1,
                )
                HighLow(data, p, fit)
            }
        }
        Spacer(GlanceModifier.defaultWeight())
        Column {
            Divider(p)
            Spacer(GlanceModifier.height(5.dp))
            InsightLine(data, p, fit, maxLines = 1)
        }
        Spacer(GlanceModifier.defaultWeight())
        Column {
            Divider(p)
            Spacer(GlanceModifier.height(5.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                data.hourly.take(fit.hours).forEachIndexed { i, h -> HourCell(h, if (i == 0) "Now" else h.hourLabel, p, fit) }
            }
        }
        Spacer(GlanceModifier.defaultWeight())
        Column {
            Divider(p)
            Spacer(GlanceModifier.height(4.dp))
            // The header already shows today, so the list starts tomorrow (as Apple's does).
            data.daily.drop(1).take(fit.days).forEach { day ->
                DayRow(day, data, p, fit, LARGE_DAY_CHARS, label = shortDayName(day), current = null)
            }
        }
    }
}

// ── Shared pieces ─────────────────────────────────────────────────────────────

/**
 * City only, so the name fits more often ("City, State" rarely did). The arrow says this is the
 * device's own location (the widget never shows a browsed city); it goes first because after a
 * long name it was squeezed to a dot. When the forecast is old the age follows, e.g. "· 2h ago".
 */
@Composable
private fun PlaceRow(data: WeatherData, cachedAt: Long?, p: WPalette, fit: WidgetFit, refresh: Boolean) {
    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(
            provider = ImageProvider(R.drawable.ic_widget_location),
            contentDescription = "Current location",
            modifier = GlanceModifier.size(fit.dp(10f)),
            colorFilter = ColorFilter.tint(ColorProvider(p.text)),
        )
        Spacer(GlanceModifier.width(4.dp))
        Text(
            data.locationName.substringBefore(",").trim().ifBlank { data.locationName },
            style = TextStyle(color = ColorProvider(p.text), fontSize = fit.sp(PLACE_SP), fontWeight = FontWeight.Medium),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight(),
        )
        ageText(cachedAt)?.let {
            Text(
                " · $it",
                style = TextStyle(color = ColorProvider(p.textSecondary), fontSize = fit.sp(10f)),
                maxLines = 1,
            )
        }
        if (refresh) {
            Text(
                "↻",
                style = TextStyle(color = ColorProvider(p.textSecondary), fontSize = fit.sp(PLACE_SP)),
                modifier = GlanceModifier.padding(start = 6.dp).clickable(actionRunCallback<RefreshAction>()),
            )
        }
    }
}

private fun ageText(cachedAt: Long?): String? {
    if (cachedAt == null) return null
    val minutes = ((System.currentTimeMillis() - cachedAt) / 60_000L).coerceAtLeast(0)
    return when {
        minutes < 1 -> null
        minutes < 60 -> "${minutes}m ago"
        else -> "${minutes / 60}h ago"
    }
}

@Composable
private fun HeroTemp(data: WeatherData, p: WPalette, size: TextUnit) {
    Text(
        "${data.currentTempC}°",
        style = TextStyle(color = ColorProvider(p.text), fontSize = size, fontWeight = FontWeight.Normal),
        maxLines = 1,
    )
}

/** The current temperature with the condition's icon beside it, both large (small and medium). */
@Composable
private fun HeroRow(data: WeatherData, p: WPalette, fit: WidgetFit, tempSp: Float, glyphDp: Float) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HeroTemp(data, p, fit.sp(tempSp))
        if (fit.showHeroGlyph) {
            Spacer(GlanceModifier.width(HERO_GAP.dp))
            WidgetGlyph(data.currentIcon, data.isDay, fit.dp(glyphDp), p.glyphs)
        }
    }
}

/** Today's high and low, "H:12°  L:2°". */
@Composable
private fun HighLow(data: WeatherData, p: WPalette, fit: WidgetFit) {
    Text(
        "H:${data.highTodayC}°  L:${data.lowTodayC}°",
        style = TextStyle(color = ColorProvider(p.text), fontSize = fit.sp(HIGH_LOW_SP), fontWeight = FontWeight.Medium),
        maxLines = 1,
    )
}

/**
 * The line under the temperature: an active alert first (in its severity colour), otherwise the
 * app's own forecast-insight pill text — the top day insight, else the comparison with
 * yesterday, else the condition — with the pill's sparkle icon.
 */
@Composable
private fun InsightLine(data: WeatherData, p: WPalette, fit: WidgetFit, maxLines: Int) {
    val alert = data.alerts.firstOrNull()
    val color = alert?.let { alertColor(it.severity, p.onDark) } ?: p.text
    val text = when {
        alert != null -> if (data.alerts.size > 1) "${alert.event} +${data.alerts.size - 1}" else alert.event
        else -> data.headline ?: data.comparedToYesterday ?: data.condition
    }
    Row(verticalAlignment = Alignment.Top) {
        if (alert != null) {
            Box(
                modifier = GlanceModifier.padding(top = 4.dp).size(fit.dp(7f)).cornerRadius(4.dp).background(color),
                content = {},
            )
        } else {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_insight),
                contentDescription = null,
                modifier = GlanceModifier.padding(top = 2.dp).size(fit.dp(11f)),
                colorFilter = ColorFilter.tint(ColorProvider(p.textSecondary)),
            )
        }
        Spacer(GlanceModifier.width(5.dp))
        Text(
            text,
            style = TextStyle(color = ColorProvider(color), fontSize = fit.sp(INSIGHT_SP), fontWeight = FontWeight.Medium),
            maxLines = maxLines,
        )
    }
}

@Composable
private fun Divider(p: WPalette) {
    Box(modifier = GlanceModifier.fillMaxWidth().height(1.dp).background(p.divider), content = {})
}

@Composable
private fun androidx.glance.layout.RowScope.HourCell(h: HourEntry, label: String, p: WPalette, fit: WidgetFit) {
    Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = TextStyle(color = ColorProvider(p.textSecondary), fontSize = fit.sp(HOUR_LABEL_SP), fontWeight = FontWeight.Medium), maxLines = 1)
        Spacer(GlanceModifier.height(3.dp))
        WidgetGlyph(h.icon, h.isDay, fit.dp(HOUR_GLYPH_DP), p.glyphs)
        Spacer(GlanceModifier.height(3.dp))
        Text("${h.tempC}°", style = TextStyle(color = ColorProvider(p.text), fontSize = fit.sp(HOUR_TEMP_SP), fontWeight = FontWeight.Medium), maxLines = 1)
    }
}

/**
 * One day: name, glyph, low, range bar, high — the in-app 7-day card's layout and colours. The
 * bar spans the week's lowest low to highest high, so days compare at a glance. Column widths
 * come from WidgetFit's monospace-safe estimate, so "-12°" fits in any launcher font.
 */
@Composable
private fun DayRow(day: DayEntry, data: WeatherData, p: WPalette, fit: WidgetFit, dayChars: Float, label: String, current: Int?) {
    val fs = fit.sp(DAY_SP)
    val tempW = fit.textWidthDp(TEMP_CHARS, DAY_SP).dp
    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = TextStyle(color = ColorProvider(p.text), fontSize = fs, fontWeight = FontWeight.Medium),
            modifier = GlanceModifier.width(fit.textWidthDp(dayChars, DAY_SP).dp),
            maxLines = 1,
        )
        WidgetGlyph(day.icon, true, fit.dp(DAY_SP * DAY_GLYPH), p.glyphs)
        Text(
            "${day.lowC}°",
            style = TextStyle(color = ColorProvider(p.textSecondary), fontSize = fs, textAlign = TextAlign.End),
            modifier = GlanceModifier.width(tempW),
            maxLines = 1,
        )
        Spacer(GlanceModifier.width(6.dp))
        RangeBar(day, data, p, current, GlanceModifier.defaultWeight())
        Spacer(GlanceModifier.width(4.dp))
        Text(
            "${day.highC}°",
            style = TextStyle(color = ColorProvider(p.text), fontSize = fs, fontWeight = FontWeight.Medium, textAlign = TextAlign.End),
            modifier = GlanceModifier.width(tempW),
            maxLines = 1,
        )
    }
}

/** "Mon", "Tue"… for the rows after today. */
private fun shortDayName(day: DayEntry): String =
    day.date?.let { runCatching { java.time.LocalDate.parse(it).dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.US) }.getOrNull() }
        ?: day.dayLabel

@Composable
private fun RangeBar(day: DayEntry, data: WeatherData, p: WPalette, current: Int?, modifier: GlanceModifier) {
    val density = LocalContext.current.resources.displayMetrics.density
    val w = (72 * density).toInt()
    val h = (6 * density).toInt()
    val bitmap = remember(day.lowC, day.highC, data.weekMinC, data.weekMaxC, current, p.track, p.text, density) {
        renderRangeBarBitmap(
            day.lowC, day.highC, data.weekMinC, data.weekMaxC, current, data.isCelsius,
            track = p.track, dot = p.text, widthPx = w, heightPx = h,
        )
    }
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = modifier.height(6.dp),
    )
}

/** The app's own WeatherGlyph, drawn to a bitmap (system emoji vary across launchers). */
@Composable
private fun WidgetGlyph(code: Int, isDay: Boolean, size: Dp, colors: GlyphColors) {
    val density = LocalContext.current.resources.displayMetrics.density
    val sizePx = (size.value * density).toInt().coerceAtLeast(1)
    val bitmap = remember(code, isDay, sizePx, colors) { renderGlyphBitmap(code, isDay, sizePx, colors) }
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = wmoText(code),
        modifier = GlanceModifier.size(size),
    )
}
