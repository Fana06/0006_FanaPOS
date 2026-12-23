package com.fana06.fanapos.data.remote

import com.fana06.fanapos.data.local.SessionManager
import com.fana06.fanapos.data.model.ApiResponse
import com.fana06.fanapos.data.model.AuthDataDto
import com.fana06.fanapos.data.model.RefreshTokenRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

/**
 * Automatically refreshes expired JWT Access Tokens using the stored Refresh Token (REQ-2).
 */
class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val rawClient: OkHttpClient
) : Authenticator {

    private val gson = Gson()
    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) {
            sessionManager.clearSession(notifyExpired = true)
            return null
        }

        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/refresh")) {
            return null
        }

        synchronized(lock) {
            val latestToken = sessionManager.getAccessToken()
            val failedHeader = response.request.header("Authorization")
            if (!latestToken.isNullOrBlank() && failedHeader != "Bearer $latestToken") {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $latestToken")
                    .build()
            }

            val refreshToken = sessionManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                sessionManager.clearSession(notifyExpired = true)
                return null
            }

            val refreshUrl = "${sessionManager.getBaseUrl()}auth/refresh"
            val payloadJson = gson.toJson(RefreshTokenRequest(refreshToken))
            val refreshRequest = Request.Builder()
                .url(refreshUrl)
                .post(payloadJson.toRequestBody("application/json".toMediaType()))
                .build()

            val refreshResult = runCatching {
                rawClient.newCall(refreshRequest).execute().use { res ->
                    if (!res.isSuccessful) return@use null
                    val bodyStr = res.body?.string() ?: return@use null
                    val type = object : TypeToken<ApiResponse<AuthDataDto>>() {}.type
                    val parsed: ApiResponse<AuthDataDto> = gson.fromJson(bodyStr, type)
                    if (parsed.success) parsed.data else null
                }
            }.getOrNull()

            if (refreshResult == null) {
                sessionManager.clearSession(notifyExpired = true)
                return null
            }

            sessionManager.updateTokens(
                accessToken = refreshResult.accessToken,
                refreshToken = refreshResult.refreshToken,
                user = refreshResult.user
            )

            return response.request.newBuilder()
                .header("Authorization", "Bearer ${refreshResult.accessToken}")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
