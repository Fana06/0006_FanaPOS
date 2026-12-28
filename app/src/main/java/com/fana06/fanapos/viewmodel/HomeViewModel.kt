package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataDashboard
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryLaporan
import kotlinx.coroutines.launch

sealed interface StatusUiHome {
    data class Success(val dashboard: DataDashboard) : StatusUiHome
    data class Error(val pesan: String) : StatusUiHome
    object Loading : StatusUiHome
}

class HomeViewModel(
    private val repositoryLaporan: RepositoryLaporan
) : ViewModel() {

    var statusUiHome: StatusUiHome by mutableStateOf(StatusUiHome.Loading)
        private set

    fun loadDashboard() {
        viewModelScope.launch {
            statusUiHome = StatusUiHome.Loading
            statusUiHome = when (val hasil = repositoryLaporan.getDashboard()) {
                is HasilApi.Sukses -> StatusUiHome.Success(hasil.data)
                is HasilApi.Gagal -> StatusUiHome.Error(hasil.pesan)
            }
        }
    }
}
