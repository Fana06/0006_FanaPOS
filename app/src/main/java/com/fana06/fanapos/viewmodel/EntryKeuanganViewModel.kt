package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.fana06.fanapos.modeldata.DetailKeuangan
import com.fana06.fanapos.modeldata.UiStateKeuangan
import com.fana06.fanapos.modeldata.toCatatanRequest
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryKeuangan

class EntryKeuanganViewModel(
    private val repositoryKeuangan: RepositoryKeuangan
) : ViewModel() {

    var uiStateKeuangan by mutableStateOf(UiStateKeuangan())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    private fun validasiInput(detail: DetailKeuangan = uiStateKeuangan.detailKeuangan): Boolean {
        val jumlah = detail.jumlah.toDoubleOrNull()
        val tgl = detail.tanggal.trim()
        val tglValid = tgl.isEmpty() || Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tgl)
        return detail.jenis in listOf("pemasukan", "pengeluaran") &&
            jumlah != null && jumlah > 0 &&
            detail.keterangan.isNotBlank() &&
            tglValid
    }

    fun updateUiState(detail: DetailKeuangan) {
        uiStateKeuangan = UiStateKeuangan(
            detailKeuangan = detail,
            isEntryValid = validasiInput(detail)
        )
    }

    suspend fun simpanCatatan(): Boolean {
        if (!validasiInput()) {
            pesanError = "Isi jenis, nominal > 0, keterangan, dan tanggal (YYYY-MM-DD)"
            return false
        }
        isLoading = true
        pesanError = null
        return when (val res = repositoryKeuangan.postKeuangan(uiStateKeuangan.detailKeuangan.toCatatanRequest())) {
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
