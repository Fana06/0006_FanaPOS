package com.fana06.fanapos.data.remote

import com.fana06.fanapos.data.local.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches JWT Access Token to protected API calls and applies configurable base URL.
 */
class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val configuredBase = sessionManager.getBaseUrl().toHttpUrlOrNull()

        val updatedUrl = if (configuredBase != null) {
            val encodedPath = original.url.encodedPath
            val apiSegmentIndex = encodedPath.indexOf("/api/")
            val relativePath = if (apiSegmentIndex >= 0) {
                encodedPath.substring(apiSegmentIndex + 5)
            } else {
                encodedPath.trimStart('/')
            }
            configuredBase.newBuilder()
                .addPathSegments(relativePath)
                .encodedQuery(original.url.encodedQuery)
                .build()
        } else {
            original.url
        }

        val requestBuilder = original.newBuilder().url(updatedUrl)
        val path = updatedUrl.encodedPath
        val isPublicAuth = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh") ||
            path.endsWith("/auth/logout")

        if (!isPublicAuth) {
            val token = sessionManager.getAccessToken()
            if (!token.isNullOrBlank()) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        return chain.proceed(requestBuilder.build())
    }
}
