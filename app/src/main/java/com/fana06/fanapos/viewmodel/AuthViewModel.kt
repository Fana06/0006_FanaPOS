package com.fana06.fanapos.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataUser
import com.fana06.fanapos.modeldata.DetailLogin
import com.fana06.fanapos.modeldata.DetailRegister
import com.fana06.fanapos.modeldata.UiStateLogin
import com.fana06.fanapos.modeldata.UiStateRegister
import com.fana06.fanapos.modeldata.toRegisterRequest
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryAuth
import com.fana06.fanapos.repositori.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StatusSesiAuth(
    val isLoggedIn: Boolean = false,
    val currentUser: DataUser? = null,
    val serverUrl: String = "",
    val sessionExpiredMessage: String? = null
)

class AuthViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _statusSesi = MutableStateFlow(
        StatusSesiAuth(
            isLoggedIn = sessionManager.isLoggedIn(),
            currentUser = sessionManager.currentUser.value,
            serverUrl = sessionManager.getBaseUrl()
        )
    )
    val statusSesi: StateFlow<StatusSesiAuth> = _statusSesi.asStateFlow()

    var uiStateLogin by mutableStateOf(UiStateLogin())
        private set

    var uiStateRegister by mutableStateOf(UiStateRegister())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    var pesanSukses by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            sessionManager.currentUser.collect { user ->
                _statusSesi.update {
                    it.copy(
                        currentUser = user,
                        isLoggedIn = sessionManager.isLoggedIn()
                    )
                }
            }
        }
        viewModelScope.launch {
            sessionManager.sessionExpiredEvent.collect {
                _statusSesi.update {
                    it.copy(
                        isLoggedIn = false,
                        currentUser = null,
                        sessionExpiredMessage = "Sesi login berakhir. Silakan masuk kembali."
                    )
                }
                pesanError = "Sesi login berakhir. Silakan masuk kembali."
            }
        }
    }

    fun updateLoginState(detail: DetailLogin) {
        uiStateLogin = UiStateLogin(
            detailLogin = detail,
            isEntryValid = detail.email.isNotBlank() && detail.password.isNotBlank()
        )
    }

    fun updateRegisterState(detail: DetailRegister) {
        val validUmum = detail.namaLengkap.trim().length >= 2 &&
            detail.namaUsaha.trim().length >= 2 &&
            detail.email.trim().isNotBlank() &&
            detail.password.length >= 6 &&
            detail.password == detail.konfirmasiPassword
        val validKasir = detail.role != "Kasir" || detail.ownerEmail.trim().isNotBlank()
        uiStateRegister = UiStateRegister(
            detailRegister = detail,
            isEntryValid = validUmum && validKasir
        )
    }

    fun clearPesan() {
        pesanError = null
        pesanSukses = null
    }

    fun updateServerUrl(url: String) {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            pesanError = "Alamat server harus diawali http:// atau https://"
            return
        }
        sessionManager.saveBaseUrl(trimmed)
        _statusSesi.update { it.copy(serverUrl = sessionManager.getBaseUrl()) }
        pesanSukses = "Alamat server diperbarui"
    }

    suspend fun login(): Boolean {
        val detail = uiStateLogin.detailLogin
        val email = detail.email.trim()
        if (email.isBlank() || detail.password.isBlank()) {
            pesanError = "Alamat email dan kata sandi wajib diisi"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            pesanError = "Format email tidak valid"
            return false
        }

        isLoading = true
        pesanError = null
        pesanSukses = null
        return when (val hasil = repositoryAuth.login(email, detail.password)) {
            is HasilApi.Sukses -> {
                isLoading = false
                _statusSesi.update {
                    it.copy(
                        isLoggedIn = true,
                        currentUser = hasil.data.user,
                        sessionExpiredMessage = null
                    )
                }
                uiStateLogin = UiStateLogin()
                true
            }
            is HasilApi.Gagal -> {
                isLoading = false
                pesanError = hasil.pesan
                false
            }
        }
    }

    suspend fun register(): Boolean {
        val d = uiStateRegister.detailRegister
        val err = when {
            d.namaLengkap.trim().length < 2 -> "Nama pemilik minimal 2 karakter"
            d.namaUsaha.trim().length < 2 -> "Nama toko/usaha minimal 2 karakter"
            !Patterns.EMAIL_ADDRESS.matcher(d.email.trim()).matches() -> "Format email tidak valid"
            d.password.length < 6 -> "Kata sandi minimal 6 karakter"
            d.password != d.konfirmasiPassword -> "Ulangi kata sandi tidak cocok"
            d.role == "Kasir" && !Patterns.EMAIL_ADDRESS.matcher(d.ownerEmail.trim()).matches() ->
                "Email Pemilik UMKM wajib valid untuk akun Kasir"
            else -> null
        }
        if (err != null) {
            pesanError = err
            return false
        }

        isLoading = true
        pesanError = null
        return when (val hasil = repositoryAuth.register(d.toRegisterRequest())) {
            is HasilApi.Sukses -> {
                isLoading = false
                uiStateRegister = UiStateRegister()
                pesanSukses = "Pendaftaran berhasil! Silakan masuk menggunakan akun baru Anda."
                true
            }
            is HasilApi.Gagal -> {
                isLoading = false
                pesanError = hasil.pesan
                false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            isLoading = true
            repositoryAuth.logout()
            isLoading = false
            _statusSesi.update { it.copy(isLoggedIn = false, currentUser = null) }
            pesanSukses = "Anda telah keluar dari aplikasi"
        }
    }
}
