package com.example.weatherly.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.weatherly.data.model.AppFont

/** The family for [AppFont]; null for [AppFont.DEFAULT], meaning the phone's own font. */
fun AppFont.fontFamily(): FontFamily? = fontRes?.let { FontFamily(Font(it)) }

/**
 * [base] with every text style in [family]. Nearly all text in the app sets only a size and
 * weight and so inherits its family from these styles (MaterialTheme provides bodyLarge as the
 * default text style); text that builds its own TextStyle must start from LocalTextStyle.
 */
fun Typography.withFont(family: FontFamily?): Typography = if (family == null) this else Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family)
)

/**
 * The family for the big temperature on the weather screen: null to inherit the app font,
 * [FontFamily.Default] when Settings → Appearance → "Big temperature in this font" is off.
 */
val LocalBigTemperatureFont = staticCompositionLocalOf<FontFamily?> { null }
