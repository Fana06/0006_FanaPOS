package com.fana06.fanapos.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.data.local.SessionManager
import com.fana06.fanapos.data.model.UserDto
import com.fana06.fanapos.data.repository.ApiResult
import com.fana06.fanapos.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: UserDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val registerSuccess: Boolean = false,
    val serverUrl: String = ""
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            isLoggedIn = sessionManager.isLoggedIn(),
            currentUser = sessionManager.currentUser.value,
            serverUrl = sessionManager.getBaseUrl()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.collect { user ->
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        isLoggedIn = sessionManager.isLoggedIn()
                    )
                }
            }
        }
        viewModelScope.launch {
            sessionManager.sessionExpiredEvent.collect {
                _uiState.update {
                    it.copy(
                        isLoggedIn = false,
                        currentUser = null,
                        errorMessage = "Sesi login telah berakhir. Silakan login kembali."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, registerSuccess = false) }
    }

    fun updateServerUrl(url: String) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            _uiState.update { it.copy(errorMessage = "Alamat server harus diawali http:// atau https://") }
            return
        }
        sessionManager.saveBaseUrl(trimmed)
        _uiState.update {
            it.copy(
                serverUrl = sessionManager.getBaseUrl(),
                successMessage = "Alamat server diperbarui"
            )
        }
    }

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val res = authRepository.login(trimmedEmail, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            currentUser = res.data.user,
                            successMessage = "Selamat datang, ${res.data.user.namaLengkap}"
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun register(namaLengkap: String, namaUsaha: String, email: String, password: String, confirmPassword: String) {
        val cleanName = namaLengkap.trim()
        val cleanUsaha = namaUsaha.trim()
        val cleanEmail = email.trim()

        val validationError = when {
            cleanName.length < 2 -> "Nama lengkap minimal 2 karakter"
            cleanUsaha.length < 2 -> "Nama usaha minimal 2 karakter"
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> "Format email tidak valid"
            password.length < 6 -> "Password minimal 6 karakter"
            password != confirmPassword -> "Konfirmasi password tidak cocok"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, registerSuccess = false) }
            when (val res = authRepository.register(cleanName, cleanUsaha, cleanEmail, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = true,
                            successMessage = "Registrasi berhasil. Silakan login menggunakan akun Anda."
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isLoggedIn = false,
                    currentUser = null,
                    successMessage = "Anda telah keluar dari akun"
                )
            }
        }
    }
}
