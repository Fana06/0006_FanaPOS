package com.fana06.fanapos.apiservice

import com.fana06.fanapos.modeldata.ApiResponse
import com.fana06.fanapos.modeldata.DataAuth
import com.fana06.fanapos.modeldata.RefreshTokenRequest
import com.fana06.fanapos.repositori.SessionManager
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val rawClient: OkHttpClient,
    private val json: Json
) : Authenticator {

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
            val payloadJson = json.encodeToString(
                RefreshTokenRequest.serializer(),
                RefreshTokenRequest(refreshToken)
            )
            val refreshRequest = Request.Builder()
                .url(refreshUrl)
                .post(payloadJson.toRequestBody("application/json".toMediaType()))
                .build()

            val refreshResult = runCatching {
                rawClient.newCall(refreshRequest).execute().use { res ->
                    if (!res.isSuccessful) return@use null
                    val bodyStr = res.body?.string() ?: return@use null
                    val parsed = json.decodeFromString(
                        ApiResponse.serializer(DataAuth.serializer()),
                        bodyStr
                    )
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
