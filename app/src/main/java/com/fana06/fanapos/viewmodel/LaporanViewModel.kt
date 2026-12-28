package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.DataLaporanPenjualan
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryLaporan
import com.fana06.fanapos.utils.Formatters
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class PeriodeLaporan(val label: String) {
    HARI_INI("Hari Ini"),
    TUJUH_HARI("7 Hari"),
    BULAN_INI("Bulan Ini"),
    SEMUA("Semua")
}

sealed interface StatusUiLaporan {
    data class Success(val laporan: DataLaporanPenjualan) : StatusUiLaporan
    data class Error(val pesan: String) : StatusUiLaporan
    object Loading : StatusUiLaporan
}

class LaporanViewModel(
    private val repositoryLaporan: RepositoryLaporan
) : ViewModel() {

    var statusUiLaporan: StatusUiLaporan by mutableStateOf(StatusUiLaporan.Loading)
        private set

    var periodeDipilih by mutableStateOf(PeriodeLaporan.BULAN_INI)
        private set

    init {
        loadLaporan(PeriodeLaporan.BULAN_INI)
    }

    fun loadLaporan(periode: PeriodeLaporan = periodeDipilih) {
        periodeDipilih = periode
        val (start, end) = rentangTanggal(periode)
        viewModelScope.launch {
            statusUiLaporan = StatusUiLaporan.Loading
            statusUiLaporan = when (val res = repositoryLaporan.getLaporanPenjualan(start, end)) {
                is HasilApi.Sukses -> StatusUiLaporan.Success(res.data)
                is HasilApi.Gagal -> StatusUiLaporan.Error(res.pesan)
            }
        }
    }

    private fun rentangTanggal(periode: PeriodeLaporan): Pair<String?, String?> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val hariIni = Formatters.todayIsoDate()
        return when (periode) {
            PeriodeLaporan.HARI_INI -> hariIni to hariIni
            PeriodeLaporan.TUJUH_HARI -> {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_MONTH, -6)
                fmt.format(cal.time) to hariIni
            }
            PeriodeLaporan.BULAN_INI -> {
                val cal = Calendar.getInstance()
                cal.set(Calendar.DAY_OF_MONTH, 1)
                fmt.format(cal.time) to hariIni
            }
            PeriodeLaporan.SEMUA -> null to null
        }
    }
}
