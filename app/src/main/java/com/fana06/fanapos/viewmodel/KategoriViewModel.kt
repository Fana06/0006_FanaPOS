package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DetailKategori
import com.fana06.fanapos.modeldata.UiStateKategori
import com.fana06.fanapos.modeldata.toKategoriRequest
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryKategori
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiKategori {
    data class Success(val daftarKategori: List<DataKategori>) : StatusUiKategori
    data class Error(val pesan: String) : StatusUiKategori
    object Loading : StatusUiKategori
}

class KategoriViewModel(
    private val repositoryKategori: RepositoryKategori
) : ViewModel() {

    var statusUiKategori: StatusUiKategori by mutableStateOf(StatusUiKategori.Loading)
        private set

    var uiStateKategori by mutableStateOf(UiStateKategori())
        private set

    var searchQuery by mutableStateOf("")
        private set

    var isSaving by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    var pesanSukses by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadKategori()
    }

    fun clearPesan() {
        pesanError = null
        pesanSukses = null
    }

    fun updateUiState(detail: DetailKategori) {
        uiStateKategori = UiStateKategori(
            detailKategori = detail,
            isEntryValid = detail.namaKategori.trim().isNotEmpty()
        )
    }

    fun loadKategori() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            statusUiKategori = StatusUiKategori.Loading
            statusUiKategori = when (val res = repositoryKategori.getKategori(searchQuery)) {
                is HasilApi.Sukses -> StatusUiKategori.Success(res.data)
                is HasilApi.Gagal -> StatusUiKategori.Error(res.pesan)
            }
        }
    }

    fun onSearchChange(query: String) {
        searchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadKategori()
        }
    }

    suspend fun simpanKategori(editingId: Int?): Boolean {
        val detail = uiStateKategori.detailKategori
        if (detail.namaKategori.trim().isEmpty()) {
            pesanError = "Nama kelompok barang wajib diisi"
            return false
        }
        isSaving = true
        pesanError = null
        val res = if (editingId == null) {
            repositoryKategori.postKategori(detail.toKategoriRequest())
        } else {
            repositoryKategori.editKategori(editingId, detail.toKategoriRequest())
        }
        return when (res) {
            is HasilApi.Sukses -> {
                isSaving = false
                uiStateKategori = UiStateKategori()
                pesanSukses = if (editingId == null) "Kelompok barang ditambahkan" else "Kelompok barang diperbarui"
                loadKategori()
                true
            }
            is HasilApi.Gagal -> {
                isSaving = false
                pesanError = res.pesan
                false
            }
        }
    }

    fun hapusKategori(id: Int) {
        viewModelScope.launch {
            pesanError = null
            when (val res = repositoryKategori.hapusKategori(id)) {
                is HasilApi.Sukses -> {
                    pesanSukses = "Kelompok barang dihapus"
                    loadKategori()
                }
                is HasilApi.Gagal -> pesanError = res.pesan
            }
        }
    }
}
