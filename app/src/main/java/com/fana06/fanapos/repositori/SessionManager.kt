package com.fana06.fanapos.repositori

import android.content.Context
import android.content.SharedPreferences
import com.fana06.fanapos.BuildConfig
import com.fana06.fanapos.modeldata.DataUser
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val _currentUser = MutableStateFlow(loadUser())
    val currentUser: StateFlow<DataUser?> = _currentUser.asStateFlow()

    private val _sessionExpiredEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvent: SharedFlow<Unit> = _sessionExpiredEvent.asSharedFlow()

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank() && !getRefreshToken().isNullOrBlank()

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getBaseUrl(): String {
        val saved = prefs.getString(KEY_BASE_URL, null)?.trim()
        val raw = if (saved.isNullOrBlank()) BuildConfig.BASE_URL else saved
        return if (raw.endsWith("/")) raw else "$raw/"
    }

    fun saveBaseUrl(url: String) {
        val normalized = url.trim().let { if (it.endsWith("/")) it else "$it/" }
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
    }

    fun saveSession(accessToken: String, refreshToken: String, user: DataUser) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_JSON, json.encodeToString(DataUser.serializer(), user))
            .apply()
        _currentUser.value = user
    }

    fun updateTokens(accessToken: String, refreshToken: String, user: DataUser? = null) {
        val editor = prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
        if (user != null) {
            editor.putString(KEY_USER_JSON, json.encodeToString(DataUser.serializer(), user))
            _currentUser.value = user
        }
        editor.apply()
    }

    fun clearSession(notifyExpired: Boolean = false) {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_JSON)
            .apply()
        _currentUser.value = null
        if (notifyExpired) {
            _sessionExpiredEvent.tryEmit(Unit)
        }
    }

    private fun loadUser(): DataUser? {
        val raw = prefs.getString(KEY_USER_JSON, null) ?: return null
        return runCatching { json.decodeFromString(DataUser.serializer(), raw) }.getOrNull()
    }

    companion object {
        private const val PREFS_NAME = "fanapos_session_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_JSON = "user_json"
        private const val KEY_BASE_URL = "api_base_url"
    }
}
