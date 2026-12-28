package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DetailProduk
import com.fana06.fanapos.modeldata.UiStateProduk
import com.fana06.fanapos.modeldata.toProdukRequest
import com.fana06.fanapos.modeldata.toUiStateProduk
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryKategori
import com.fana06.fanapos.repositori.RepositoryProduk
import com.fana06.fanapos.view.route.DestinasiEditProduk
import kotlinx.coroutines.launch

class EditProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryProduk: RepositoryProduk,
    private val repositoryKategori: RepositoryKategori
) : ViewModel() {

    private val idProduk: Int = checkNotNull(savedStateHandle[DestinasiEditProduk.itemIdArg])

    var uiStateProduk by mutableStateOf(UiStateProduk())
        private set

    var daftarKategori by mutableStateOf<List<DataKategori>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            isLoading = true
            when (val katRes = repositoryKategori.getKategori()) {
                is HasilApi.Sukses -> daftarKategori = katRes.data
                is HasilApi.Gagal -> Unit
            }
            when (val prodRes = repositoryProduk.getSatuProduk(idProduk)) {
                is HasilApi.Sukses -> {
                    uiStateProduk = prodRes.data.toUiStateProduk(isEntryValid = true)
                    isLoading = false
                }
                is HasilApi.Gagal -> {
                    pesanError = prodRes.pesan
                    isLoading = false
                }
            }
        }
    }

    private fun validasiInput(detail: DetailProduk = uiStateProduk.detailProduk): Boolean {
        val harga = detail.harga.toDoubleOrNull()
        val stok = detail.stok.toIntOrNull()
        return detail.idKategori != null &&
            detail.kodeProduk.isNotBlank() &&
            detail.namaProduk.isNotBlank() &&
            harga != null && harga >= 0 &&
            stok != null && stok >= 0 &&
            detail.satuan.isNotBlank()
    }

    fun updateUiState(detailProduk: DetailProduk) {
        uiStateProduk = UiStateProduk(
            detailProduk = detailProduk,
            isEntryValid = validasiInput(detailProduk)
        )
    }

    suspend fun editSatuProduk(): Boolean {
        if (!validasiInput()) {
            pesanError = "Lengkapi semua data wajib dengan benar"
            return false
        }
        isLoading = true
        pesanError = null
        return when (
            val res = repositoryProduk.editProduk(
                idProduk,
                uiStateProduk.detailProduk.toProdukRequest()
            )
        ) {
            is HasilApi.Sukses -> {
                isLoading = false
                true
            }
            is HasilApi.Gagal -> {
                isLoading = false
                pesanError = res.pesan
                false
            }
        }
    }
}
