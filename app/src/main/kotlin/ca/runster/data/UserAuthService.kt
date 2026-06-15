package ca.runster.data

import android.content.Context
import android.content.SharedPreferences
import ca.runster.domain.Runner
import ca.runster.domain.Avatar
import ca.runster.domain.AvatarModel
import java.util.UUID

object UserAuthService {
    // stores user session in shared preferences, handles both strava and local users
    private const val PREFS_NAME = "runster_user_prefs"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_IS_STRAVA_USER = "is_strava_user"
    private const val KEY_STRAVA_ACCESS_TOKEN = "strava_access_token"
    private const val KEY_STRAVA_REFRESH_TOKEN = "strava_refresh_token"
    private const val KEY_STRAVA_TOKEN_EXPIRY = "strava_token_expiry"

//gets or creates a local user id for non-strava users
    fun getLocalUserId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var userId = prefs.getString(KEY_USER_ID, null)
        
        if (userId == null) {
            userId = UUID.randomUUID().toString()
            prefs.edit()
                .putString(KEY_USER_ID, userId)
                .putBoolean(KEY_IS_STRAVA_USER, false)
                .apply()
        }
        
        return userId
    }

    fun setUserId(context: Context, userId: String, isStravaUser: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putBoolean(KEY_IS_STRAVA_USER, isStravaUser)
            .apply()
        if (!isStravaUser) {
            clearStravaTokens(prefs)
        }
    }

    fun getUserId(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_USER_ID, null)
    }

    fun getUserName(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_USER_NAME, null)
    }

    fun setUserName(context: Context, userName: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_USER_NAME, userName).apply()
    }

    fun isStravaUser(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_STRAVA_USER, false)
    }

    fun isLoggedIn(context: Context): Boolean {
        return getUserId(context) != null
    }

    fun clearSession(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    fun setStravaTokens(context: Context, accessToken: String, refreshToken: String, expiresAt: Long) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_STRAVA_ACCESS_TOKEN, accessToken)
            .putString(KEY_STRAVA_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_STRAVA_TOKEN_EXPIRY, expiresAt)
            .apply()
    }

    fun getStravaAccessToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_STRAVA_ACCESS_TOKEN, null)
    }

    fun getStravaRefreshToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_STRAVA_REFRESH_TOKEN, null)
    }

    fun getStravaTokenExpiresAt(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_STRAVA_TOKEN_EXPIRY, 0L)
    }

    private fun clearStravaTokens(prefs: SharedPreferences) {
        prefs.edit()
            .remove(KEY_STRAVA_ACCESS_TOKEN)
            .remove(KEY_STRAVA_REFRESH_TOKEN)
            .remove(KEY_STRAVA_TOKEN_EXPIRY)
            .apply()
    }

    fun createLocalRunner(context: Context, displayName: String): Runner {
        val userId = getLocalUserId(context)
        return Runner(
            id = userId,
            displayName = displayName,
            stravaAthleteId = null,
            weeklyGoalKm = 10.0
        )
    }

    fun createDefaultAvatar(userId: String): Avatar {
        val avatarModel = AvatarModel()
        return avatarModel.createDefaultAvatar(userId)
    }
}

