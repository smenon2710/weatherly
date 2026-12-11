package com.example.weatherly.data.remote

import com.example.weatherly.data.model.CdcAriRow
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * CDC open data, dataset f3zz-zga5: "Level of Acute Respiratory Illness (ARI) Activity by State",
 * updated once a week on Fridays (H1 phase 2). No key. Asks for every state's newest rows at
 * once — about 57 per week — so the request carries nothing about where the user is.
 */
interface CdcApi {
    @GET("resource/f3zz-zga5.json")
    suspend fun ariByState(
        @Query("\$order") order: String = "week_end DESC",
        @Query("\$limit") limit: Int = 120
    ): List<CdcAriRow>
}
