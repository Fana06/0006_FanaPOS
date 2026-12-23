package com.fana06.fanapos.data.repository

import com.fana06.fanapos.data.local.SessionManager
import com.fana06.fanapos.data.model.AuthDataDto
import com.fana06.fanapos.data.model.LoginRequest
import com.fana06.fanapos.data.model.RefreshTokenRequest
import com.fana06.fanapos.data.model.RegisterRequest
import com.fana06.fanapos.data.model.UserDto
import com.fana06.fanapos.data.remote.FanaPosApiService

class AuthRepository(
    private val api: FanaPosApiService,
    private val sessionManager: SessionManager
) {
    suspend fun register(
        namaLengkap: String,
        namaUsaha: String,
        email: String,
        password: String
    ): ApiResult<UserDto> {
        return safeApiCall {
            api.register(RegisterRequest(namaLengkap.trim(), namaUsaha.trim(), email.trim(), password))
        }
    }

    suspend fun login(email: String, password: String): ApiResult<AuthDataDto> {
        val result = safeApiCall {
            api.login(LoginRequest(email.trim(), password))
        }
        if (result is ApiResult.Success) {
            sessionManager.saveSession(
                accessToken = result.data.accessToken,
                refreshToken = result.data.refreshToken,
                user = result.data.user
            )
        }
        return result
    }

    suspend fun fetchProfile(): ApiResult<UserDto> {
        val result = safeApiCall { api.getProfile() }
        if (result is ApiResult.Success) {
            val access = sessionManager.getAccessToken().orEmpty()
            val refresh = sessionManager.getRefreshToken().orEmpty()
            if (access.isNotBlank() && refresh.isNotBlank()) {
                sessionManager.updateTokens(access, refresh, result.data)
            }
        }
        return result
    }

    suspend fun logout() {
        val refreshToken = sessionManager.getRefreshToken()
        if (!refreshToken.isNullOrBlank()) {
            runCatching { api.logout(RefreshTokenRequest(refreshToken)) }
        }
        sessionManager.clearSession(notifyExpired = false)
    }
}
