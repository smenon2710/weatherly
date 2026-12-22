package com.example.weatherly.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/**
 * Connects the system AppWidget framework to the Glance widget. There is one receiver per size
 * so the launcher's widget picker offers small, medium and large directly (user-requested
 * 2026-12-21: with one entry every widget arrived as 2×2 and had to be resized by hand). All
 * three show the same [WeatherWidget], which lays itself out for whatever size it's given, so
 * `WeatherWidget().updateAll()` updates every one. [WeatherWidgetReceiver] keeps its name — it
 * is the small one — so widgets already on a home screen keep working.
 */
class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()
}

class WeatherWidgetMediumReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()
}

class WeatherWidgetLargeReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()
}
