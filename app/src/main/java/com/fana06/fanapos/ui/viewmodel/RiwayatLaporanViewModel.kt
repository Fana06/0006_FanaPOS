package com.fana06.fanapos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.data.model.SalesReportDto
import com.fana06.fanapos.data.model.TransaksiDetailDto
import com.fana06.fanapos.data.model.TransaksiSummaryDto
import com.fana06.fanapos.data.repository.ApiResult
import com.fana06.fanapos.data.repository.LaporanRepository
import com.fana06.fanapos.data.repository.TransaksiRepository
import com.fana06.fanapos.utils.Formatters
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class ReportPeriodPreset(val label: String) {
    TODAY("Hari Ini"),
    SEVEN_DAYS("7 Hari"),
    THIS_MONTH("Bulan Ini"),
    ALL("Semua")
}

data class RiwayatLaporanUiState(
    val isLoadingHistory: Boolean = false,
    val isLoadingReport: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val transactions: List<TransaksiSummaryDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = null,
    val selectedDetail: TransaksiDetailDto? = null,
    val report: SalesReportDto? = null,
    val selectedPreset: ReportPeriodPreset = ReportPeriodPreset.THIS_MONTH,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RiwayatLaporanViewModel(
    private val transaksiRepository: TransaksiRepository,
    private val laporanRepository: LaporanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiwayatLaporanUiState())
    val uiState: StateFlow<RiwayatLaporanUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var historyJob: Job? = null

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun refreshAll(includeReport: Boolean = true) {
        loadHistory()
        if (includeReport) {
            loadReport(_uiState.value.selectedPreset)
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadHistory()
        }
    }

    fun onStatusFilterChange(status: String?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadHistory()
    }

    fun loadHistory() {
        val state = _uiState.value
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true, errorMessage = null) }
            when (
                val res = transaksiRepository.list(
                    search = state.searchQuery,
                    status = state.selectedStatus
                )
            ) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoadingHistory = false, transactions = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoadingHistory = false, errorMessage = res.message) }
            }
        }
    }

    fun openDetail(idTransaksi: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, errorMessage = null) }
            when (val res = transaksiRepository.getDetail(idTransaksi)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoadingDetail = false, selectedDetail = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoadingDetail = false, errorMessage = res.message) }
            }
        }
    }

    fun closeDetail() {
        _uiState.update { it.copy(selectedDetail = null) }
    }

    fun cancelTransaction(idTransaksi: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, errorMessage = null) }
            when (val res = transaksiRepository.update(idTransaksi, status = "dibatalkan")) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingDetail = false,
                            selectedDetail = res.data,
                            successMessage = "Transaksi dibatalkan dan stok dikembalikan"
                        )
                    }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingDetail = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteTransaction(idTransaksi: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, errorMessage = null) }
            when (val res = transaksiRepository.delete(idTransaksi)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingDetail = false,
                            selectedDetail = null,
                            successMessage = "Transaksi berhasil dihapus"
                        )
                    }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoadingDetail = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun loadReport(preset: ReportPeriodPreset = _uiState.value.selectedPreset) {
        _uiState.update { it.copy(selectedPreset = preset) }
        val (start, end) = resolveDateRange(preset)

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReport = true, errorMessage = null) }
            when (val res = laporanRepository.getSalesReport(start, end)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoadingReport = false, report = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoadingReport = false, errorMessage = res.message) }
            }
        }
    }

    private fun resolveDateRange(preset: ReportPeriodPreset): Pair<String?, String?> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = Formatters.todayIsoDate()
        return when (preset) {
            ReportPeriodPreset.TODAY -> today to today
            ReportPeriodPreset.SEVEN_DAYS -> {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_MONTH, -6)
                fmt.format(cal.time) to today
            }
            ReportPeriodPreset.THIS_MONTH -> {
                val cal = Calendar.getInstance()
                cal.set(Calendar.DAY_OF_MONTH, 1)
                fmt.format(cal.time) to today
            }
            ReportPeriodPreset.ALL -> null to null
        }
    }
}
