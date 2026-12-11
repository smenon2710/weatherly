package com.example.weatherly.data.model

import com.squareup.moshi.Json

/**
 * CDC's weekly level of acute respiratory illness (ARI) for one US state (H1 phase 2, versionCode
 * 20). ARI counts emergency-department visits for everything from the common cold to flu, RSV and
 * COVID-19. [level] is CDC's own label — "Very Low", "Low", "Moderate", "High" or "Very High" —
 * so the app invents no thresholds. Null in WeatherData outside the US, when the state isn't
 * reported ("Data Unavailable"), or when CDC couldn't be reached.
 */
data class RespiratoryActivity(
    val state: String,
    val level: String,
    /** The last day of the week the level describes, ISO date ("2026-12-05"). */
    val weekEnding: String
)

/**
 * One row of data.cdc.gov dataset f3zz-zga5, "Level of Acute Respiratory Illness (ARI) Activity
 * by State" (updated Fridays). All fields are text in the feed.
 */
data class CdcAriRow(
    @Json(name = "week_end") val weekEnd: String?,
    @Json(name = "geography") val geography: String?,
    @Json(name = "label") val label: String?,
    @Json(name = "percent_visits_ari") val percentVisitsAri: String? = null
)

/** api.weather.gov/points/{lat},{lon} — only the part that names the US state. */
data class NwsPointResponse(
    @Json(name = "properties") val properties: NwsPointProperties?
)

data class NwsPointProperties(
    @Json(name = "relativeLocation") val relativeLocation: NwsRelativeLocation?
)

data class NwsRelativeLocation(
    @Json(name = "properties") val properties: NwsRelativeLocationProperties?
)

data class NwsRelativeLocationProperties(
    /** Two-letter postal code, e.g. "NJ". */
    @Json(name = "state") val state: String?
)
