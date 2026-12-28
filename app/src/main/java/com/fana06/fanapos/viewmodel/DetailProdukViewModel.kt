package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryProduk
import com.fana06.fanapos.view.route.DestinasiDetailProduk
import kotlinx.coroutines.launch

sealed interface StatusUiDetailProduk {
    data class Success(val produk: DataProduk) : StatusUiDetailProduk
    data class Error(val pesan: String) : StatusUiDetailProduk
    object Loading : StatusUiDetailProduk
}

class DetailProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryProduk: RepositoryProduk
) : ViewModel() {

    private val idProduk: Int = checkNotNull(savedStateHandle[DestinasiDetailProduk.itemIdArg])

    var statusUiDetail by mutableStateOf<StatusUiDetailProduk>(StatusUiDetailProduk.Loading)
        private set

    var pesanErrorAksi by mutableStateOf<String?>(null)
        private set

    init {
        getSatuProduk()
    }

    fun getSatuProduk() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetailProduk.Loading
            statusUiDetail = when (val res = repositoryProduk.getSatuProduk(idProduk)) {
                is HasilApi.Sukses -> StatusUiDetailProduk.Success(res.data)
                is HasilApi.Gagal -> StatusUiDetailProduk.Error(res.pesan)
            }
        }
    }

    suspend fun ubahStok(stokText: String): Boolean {
        val stok = stokText.toIntOrNull()
        if (stok == null || stok < 0) {
            pesanErrorAksi = "Masukkan jumlah stok berupa angka >= 0"
            return false
        }
        pesanErrorAksi = null
        return when (val res = repositoryProduk.ubahStokProduk(idProduk, stok)) {
            is HasilApi.Sukses -> {
                statusUiDetail = StatusUiDetailProduk.Success(res.data)
                true
            }
            is HasilApi.Gagal -> {
                pesanErrorAksi = res.pesan
                false
            }
        }
    }

    suspend fun hapusSatuProduk(): Boolean {
        pesanErrorAksi = null
        return when (val res = repositoryProduk.hapusProduk(idProduk)) {
            is HasilApi.Sukses -> true
            is HasilApi.Gagal -> {
                pesanErrorAksi = res.pesan
                false
            }
        }
    }
}
