package com.fana06.fanapos.repositori

import com.fana06.fanapos.apiservice.ServiceApiFanaPos
import com.fana06.fanapos.modeldata.DataAuth
import com.fana06.fanapos.modeldata.DataUser
import com.fana06.fanapos.modeldata.LoginRequest
import com.fana06.fanapos.modeldata.RefreshTokenRequest
import com.fana06.fanapos.modeldata.RegisterRequest

interface RepositoryAuth {
    suspend fun register(request: RegisterRequest): HasilApi<DataUser>
    suspend fun login(email: String, password: String): HasilApi<DataAuth>
    suspend fun getProfil(): HasilApi<DataUser>
    suspend fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiFanaPos,
    private val sessionManager: SessionManager
) : RepositoryAuth {

    override suspend fun register(request: RegisterRequest): HasilApi<DataUser> {
        return ApiHelper.panggilApi { serviceApi.register(request) }
    }

    override suspend fun login(email: String, password: String): HasilApi<DataAuth> {
        val hasil = ApiHelper.panggilApi {
            serviceApi.login(LoginRequest(email.trim(), password))
        }
        if (hasil is HasilApi.Sukses) {
            sessionManager.saveSession(
                accessToken = hasil.data.accessToken,
                refreshToken = hasil.data.refreshToken,
                user = hasil.data.user
            )
        }
        return hasil
    }

    override suspend fun getProfil(): HasilApi<DataUser> {
        val hasil = ApiHelper.panggilApi { serviceApi.getProfil() }
        if (hasil is HasilApi.Sukses) {
            val access = sessionManager.getAccessToken().orEmpty()
            val refresh = sessionManager.getRefreshToken().orEmpty()
            if (access.isNotBlank() && refresh.isNotBlank()) {
                sessionManager.updateTokens(access, refresh, hasil.data)
            }
        }
        return hasil
    }

    override suspend fun logout() {
        val refreshToken = sessionManager.getRefreshToken()
        if (!refreshToken.isNullOrBlank()) {
            runCatching { serviceApi.logout(RefreshTokenRequest(refreshToken)) }
        }
        sessionManager.clearSession(notifyExpired = false)
    }
}
