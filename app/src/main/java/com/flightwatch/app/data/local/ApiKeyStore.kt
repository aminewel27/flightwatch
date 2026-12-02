package com.flightwatch.app.data.local

import android.content.Context
import com.flightwatch.app.BuildConfig

/**
 * Where the AviationStack API key lives. Primarily a runtime setting (entered once by the
 * user in the Settings screen and stored in SharedPreferences) so installing a pre-built APK
 * never requires editing local.properties or rebuilding. Falls back to the build-time
 * BuildConfig value, kept for developers who prefer to set it via local.properties.
 */
object ApiKeyStore {
    private const val PREFS = "flightwatch_prefs"
    private const val KEY_API_KEY = "aviationstack_api_key"

    fun get(context: Context): String {
        val fromPrefs = prefs(context).getString(KEY_API_KEY, null)
        return if (!fromPrefs.isNullOrBlank()) fromPrefs else BuildConfig.AVIATIONSTACK_API_KEY
    }

    fun save(context: Context, key: String) {
        prefs(context).edit().putString(KEY_API_KEY, key.trim()).apply()
    }

    fun isSet(context: Context): Boolean = get(context).isNotBlank()

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
