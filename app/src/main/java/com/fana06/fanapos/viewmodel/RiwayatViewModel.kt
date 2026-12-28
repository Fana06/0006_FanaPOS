package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataTransaksi
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryTransaksi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiRiwayat {
    data class Success(val transaksi: List<DataTransaksi>) : StatusUiRiwayat
    data class Error(val pesan: String) : StatusUiRiwayat
    object Loading : StatusUiRiwayat
}

class RiwayatViewModel(
    private val repositoryTransaksi: RepositoryTransaksi
) : ViewModel() {

    var statusUiRiwayat: StatusUiRiwayat by mutableStateOf(StatusUiRiwayat.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedStatus by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadRiwayat()
    }

    fun loadRiwayat() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            statusUiRiwayat = StatusUiRiwayat.Loading
            statusUiRiwayat = when (val res = repositoryTransaksi.getTransaksi(searchQuery, selectedStatus)) {
                is HasilApi.Sukses -> StatusUiRiwayat.Success(res.data)
                is HasilApi.Gagal -> StatusUiRiwayat.Error(res.pesan)
            }
        }
    }

    fun onSearchChange(query: String) {
        searchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadRiwayat()
        }
    }

    fun onSelectStatus(status: String?) {
        selectedStatus = status
        loadRiwayat()
    }
}
