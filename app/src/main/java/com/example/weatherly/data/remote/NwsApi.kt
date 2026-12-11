package com.example.weatherly.data.remote

import com.example.weatherly.data.model.NwsAlertsResponse
import com.example.weatherly.data.model.NwsPointResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** NWS active alerts. Base: https://api.weather.gov/ — no API key, US coverage only. */
interface NwsApi {
    @GET("alerts/active")
    suspend fun getActiveAlerts(@Query("point") point: String): NwsAlertsResponse

    /** Which US state a point is in (H1 phase 2). Answers 404 outside NWS coverage. */
    @GET("points/{point}")
    suspend fun getPoint(@Path("point") point: String): NwsPointResponse
}
