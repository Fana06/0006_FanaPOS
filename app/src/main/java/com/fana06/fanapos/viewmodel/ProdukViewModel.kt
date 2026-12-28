package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryKategori
import com.fana06.fanapos.repositori.RepositoryProduk
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiProduk {
    data class Success(val daftarProduk: List<DataProduk>) : StatusUiProduk
    data class Error(val pesan: String) : StatusUiProduk
    object Loading : StatusUiProduk
}

class ProdukViewModel(
    private val repositoryProduk: RepositoryProduk,
    private val repositoryKategori: RepositoryKategori
) : ViewModel() {

    var statusUiProduk: StatusUiProduk by mutableStateOf(StatusUiProduk.Loading)
        private set

    var daftarKategori by mutableStateOf<List<DataKategori>>(emptyList())
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedKategoriId by mutableStateOf<Int?>(null)
        private set

    var stokMenipisSaja by mutableStateOf(false)
        private set

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadProduk()
    }

    fun loadProduk() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            statusUiProduk = StatusUiProduk.Loading
            when (val katRes = repositoryKategori.getKategori()) {
                is HasilApi.Sukses -> daftarKategori = katRes.data
                is HasilApi.Gagal -> Unit
            }
            statusUiProduk = when (
                val res = repositoryProduk.getProduk(
                    search = searchQuery,
                    idKategori = selectedKategoriId,
                    stokRendah = stokMenipisSaja
                )
            ) {
                is HasilApi.Sukses -> StatusUiProduk.Success(res.data)
                is HasilApi.Gagal -> StatusUiProduk.Error(res.pesan)
            }
        }
    }

    fun onSearchChange(query: String) {
        searchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadProduk()
        }
    }

    fun onSelectKategori(idKategori: Int?) {
        selectedKategoriId = idKategori
        loadProduk()
    }

    fun onToggleStokMenipis(enabled: Boolean) {
        stokMenipisSaja = enabled
        loadProduk()
    }
}
