package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.repositori.DataDaftarKeuangan
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryKeuangan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiKeuangan {
    data class Success(val daftar: DataDaftarKeuangan) : StatusUiKeuangan
    data class Error(val pesan: String) : StatusUiKeuangan
    object Loading : StatusUiKeuangan
}

class KeuanganViewModel(
    private val repositoryKeuangan: RepositoryKeuangan
) : ViewModel() {

    var statusUiKeuangan: StatusUiKeuangan by mutableStateOf(StatusUiKeuangan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedJenis by mutableStateOf<String?>(null)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    var pesanSukses by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadKeuangan()
    }

    fun clearPesan() {
        pesanError = null
        pesanSukses = null
    }

    fun loadKeuangan() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            statusUiKeuangan = StatusUiKeuangan.Loading
            statusUiKeuangan = when (val res = repositoryKeuangan.getKeuangan(searchQuery, selectedJenis)) {
                is HasilApi.Sukses -> StatusUiKeuangan.Success(res.data)
                is HasilApi.Gagal -> StatusUiKeuangan.Error(res.pesan)
            }
        }
    }

    fun onSearchChange(query: String) {
        searchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadKeuangan()
        }
    }

    fun onSelectJenis(jenis: String?) {
        selectedJenis = jenis
        loadKeuangan()
    }

    fun hapusCatatan(id: Int) {
        viewModelScope.launch {
            pesanError = null
            when (val res = repositoryKeuangan.hapusKeuangan(id)) {
                is HasilApi.Sukses -> {
                    pesanSukses = "Catatan uang dihapus"
                    loadKeuangan()
                }
                is HasilApi.Gagal -> pesanError = res.pesan
            }
        }
    }
}
