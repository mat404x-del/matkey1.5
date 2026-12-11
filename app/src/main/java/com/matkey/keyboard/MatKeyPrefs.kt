package com.matkey.keyboard

import android.content.Context

object MatKeyPrefs {
    private const val FILE = "matkey_local_settings"
    private const val THEME = "theme"
    private const val BG_URI = "background_uri"
    private const val LANGUAGE = "language"
    private const val KEY_HEIGHT = "key_height"
    private const val SOUND = "sound"
    private const val HAPTIC = "haptic"
    private const val NUMBER_ROW = "number_row"
    private const val SUGGESTIONS = "suggestions"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun theme(c: Context) = prefs(c).getString(THEME, "Neon") ?: "Neon"
    fun setTheme(c: Context, value: String) { prefs(c).edit().putString(THEME, value).apply() }

    fun backgroundUri(c: Context) = prefs(c).getString(BG_URI, null)
    fun setBackgroundUri(c: Context, value: String?) {
        prefs(c).edit().putString(BG_URI, value).apply()
    }

    fun language(c: Context) = prefs(c).getString(LANGUAGE, "fa") ?: "fa"
    fun setLanguage(c: Context, value: String) { prefs(c).edit().putString(LANGUAGE, value).apply() }

    fun keyHeight(c: Context) = prefs(c).getInt(KEY_HEIGHT, 50).coerceIn(42, 68)
    fun setKeyHeight(c: Context, value: Int) { prefs(c).edit().putInt(KEY_HEIGHT, value.coerceIn(42, 68)).apply() }

    fun sound(c: Context) = prefs(c).getBoolean(SOUND, false)
    fun setSound(c: Context, value: Boolean) { prefs(c).edit().putBoolean(SOUND, value).apply() }

    fun haptic(c: Context) = prefs(c).getBoolean(HAPTIC, false)
    fun setHaptic(c: Context, value: Boolean) { prefs(c).edit().putBoolean(HAPTIC, value).apply() }

    fun numberRow(c: Context) = prefs(c).getBoolean(NUMBER_ROW, true)
    fun setNumberRow(c: Context, value: Boolean) { prefs(c).edit().putBoolean(NUMBER_ROW, value).apply() }

    fun suggestions(c: Context) = prefs(c).getBoolean(SUGGESTIONS, true)
    fun setSuggestions(c: Context, value: Boolean) { prefs(c).edit().putBoolean(SUGGESTIONS, value).apply() }
}
