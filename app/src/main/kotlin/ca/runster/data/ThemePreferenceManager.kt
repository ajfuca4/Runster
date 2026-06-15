package ca.runster.data

import android.content.Context
import android.content.SharedPreferences
import ca.runster.ui.theme.ThemeMode

//persists user's light/dark theme preference to shared prefs
object ThemePreferenceManager {
    private const val PREFS_NAME = "runster_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val DEFAULT_THEME_MODE = "AUTOMATIC"

    fun getThemeMode(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val modeName = prefs.getString(KEY_THEME_MODE, DEFAULT_THEME_MODE) ?: DEFAULT_THEME_MODE
        return try {
            ThemeMode.valueOf(modeName)
        } catch (e: IllegalArgumentException) {
            ThemeMode.AUTOMATIC
        }
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }
}

