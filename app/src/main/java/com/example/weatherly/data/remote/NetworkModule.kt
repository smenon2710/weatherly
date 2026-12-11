package com.example.weatherly.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/** Manual wiring for the Open-Meteo clients. No authentication needed. */
object NetworkModule {

    private const val FORECAST_URL = "https://api.open-meteo.com/"
    private const val GEOCODING_URL = "https://geocoding-api.open-meteo.com/"
    private const val AIR_QUALITY_URL = "https://air-quality-api.open-meteo.com/"
    private const val NWS_URL = "https://api.weather.gov/"
    private const val TIDE_URL = "https://api.tidesandcurrents.noaa.gov/"
    // CDC open data (Socrata). Certificate Transparency checked 2026-12-11: the certificate
    // carries SCTs, as targetSdk 37 requires.
    private const val CDC_URL = "https://data.cdc.gov/"

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addDebugLogging()
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: OpenMeteoApi by lazy { retrofit(FORECAST_URL).create(OpenMeteoApi::class.java) }
    val geocodingApi: GeocodingApi by lazy { retrofit(GEOCODING_URL).create(GeocodingApi::class.java) }
    val airQualityApi: AirQualityApi by lazy { retrofit(AIR_QUALITY_URL).create(AirQualityApi::class.java) }

    // LLM responses can take a while, so this client gets a longer read timeout.
    private val openRouterHttp: OkHttpClient = okHttp.newBuilder()
        .readTimeout(60, TimeUnit.SECONDS)
        .callTimeout(70, TimeUnit.SECONDS)
        .build()

    // OpenRouter is called only through this raw streaming call (ChatRepository builds the
    // request); the unused Retrofit interface for it was removed 2026-12-11.
    fun makeStreamingCall(request: Request): Call = openRouterHttp.newCall(request)

    // NWS requires a real identifying User-Agent — generic/missing UAs get throttled per their policy.
    private val nwsHttp: OkHttpClient = okHttp.newBuilder()
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", "(SkySpeak weather app, https://github.com/smenon2710/weatherly)")
                .header("Accept", "application/geo+json")
                .build()
            chain.proceed(req)
        }
        .build()

    val nwsApi: NwsApi by lazy {
        Retrofit.Builder()
            .baseUrl(NWS_URL)
            .client(nwsHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NwsApi::class.java)
    }

    val tideApi: TideApi by lazy { retrofit(TIDE_URL).create(TideApi::class.java) }
    val cdcApi: CdcApi by lazy { retrofit(CDC_URL).create(CdcApi::class.java) }
}
