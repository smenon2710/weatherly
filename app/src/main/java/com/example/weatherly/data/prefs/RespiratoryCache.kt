package com.example.weatherly.data.prefs

import android.content.Context
import com.example.weatherly.data.model.CdcAriRow
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

/**
 * Keeps the last CDC respiratory-illness feed (every state, newest weeks) so the app asks CDC at
 * most every [MAX_AGE_MS] (H1 phase 2). CDC updates on Fridays, so twice a day is plenty, and it
 * keeps every phone far below any rate limit. Public data only — nothing about the user.
 */
class RespiratoryCache(context: Context) {

    private val prefs = context.getSharedPreferences("respiratory_cache", Context.MODE_PRIVATE)

    /** The cached rows if they are younger than [maxAgeMs], else null. */
    fun fresh(now: Long, maxAgeMs: Long = MAX_AGE_MS): List<CdcAriRow>? {
        val ts = prefs.getLong(KEY_TS, 0L)
        if (now - ts > maxAgeMs) return null
        return prefs.getString(KEY_ROWS, null)?.let { runCatching { adapter.fromJson(it) }.getOrNull() }
    }

    fun save(rows: List<CdcAriRow>, now: Long) {
        prefs.edit().putString(KEY_ROWS, adapter.toJson(rows)).putLong(KEY_TS, now).apply()
    }

    companion object {
        const val MAX_AGE_MS = 12 * 60 * 60 * 1000L
        /** After a failed fetch, older rows are still used for up to this long. */
        const val STALE_OK_MS = 7 * 24 * 60 * 60 * 1000L
        private const val KEY_ROWS = "rows"
        private const val KEY_TS = "fetched_at"
        private val adapter = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
            .adapter<List<CdcAriRow>>(Types.newParameterizedType(List::class.java, CdcAriRow::class.java))
    }
}
