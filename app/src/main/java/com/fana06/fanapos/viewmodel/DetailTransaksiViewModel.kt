package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryTransaksi
import com.fana06.fanapos.view.route.DestinasiDetailTransaksi
import kotlinx.coroutines.launch

sealed interface StatusUiDetailTransaksi {
    data class Success(val transaksi: DataDetailTransaksi) : StatusUiDetailTransaksi
    data class Error(val pesan: String) : StatusUiDetailTransaksi
    object Loading : StatusUiDetailTransaksi
}

class DetailTransaksiViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTransaksi: RepositoryTransaksi
) : ViewModel() {

    private val idTransaksi: Int = checkNotNull(savedStateHandle[DestinasiDetailTransaksi.itemIdArg])

    var statusUiDetail by mutableStateOf<StatusUiDetailTransaksi>(StatusUiDetailTransaksi.Loading)
        private set

    var pesanErrorAksi by mutableStateOf<String?>(null)
        private set

    init {
        getDetail()
    }

    fun getDetail() {
        viewModelScope.launch {
            statusUiDetail = StatusUiDetailTransaksi.Loading
            statusUiDetail = when (val res = repositoryTransaksi.getDetailTransaksi(idTransaksi)) {
                is HasilApi.Sukses -> StatusUiDetailTransaksi.Success(res.data)
                is HasilApi.Gagal -> StatusUiDetailTransaksi.Error(res.pesan)
            }
        }
    }

    suspend fun batalkanTransaksi(): Boolean {
        pesanErrorAksi = null
        return when (val res = repositoryTransaksi.editTransaksi(idTransaksi, status = "dibatalkan")) {
            is HasilApi.Sukses -> {
                statusUiDetail = StatusUiDetailTransaksi.Success(res.data)
                true
            }
            is HasilApi.Gagal -> {
                pesanErrorAksi = res.pesan
                false
            }
        }
    }

    suspend fun hapusTransaksi(): Boolean {
        pesanErrorAksi = null
        return when (val res = repositoryTransaksi.hapusTransaksi(idTransaksi)) {
            is HasilApi.Sukses -> true
            is HasilApi.Gagal -> {
                pesanErrorAksi = res.pesan
                false
            }
        }
    }
}
