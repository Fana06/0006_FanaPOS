package com.fana06.fanapos.data.remote

import com.fana06.fanapos.BuildConfig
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

    private val initialBasePath = BuildConfig.BASE_URL.toHttpUrlOrNull()?.encodedPath ?: "/api/"

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val configuredBase = sessionManager.getBaseUrl().toHttpUrlOrNull()

        val updatedUrl = if (configuredBase != null) {
            val encodedPath = original.url.encodedPath
            val relativePath = when {
                encodedPath.startsWith(initialBasePath) -> encodedPath.removePrefix(initialBasePath)
                encodedPath.contains("/api/") -> encodedPath.substringAfter("/api/")
                else -> encodedPath.trimStart('/')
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
