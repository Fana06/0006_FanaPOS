package com.fana06.fanapos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.data.model.CatatanKeuanganDto
import com.fana06.fanapos.data.model.CatatanKeuanganRequest
import com.fana06.fanapos.data.model.KeuanganMetaDto
import com.fana06.fanapos.data.repository.ApiResult
import com.fana06.fanapos.data.repository.KeuanganRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KeuanganUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val records: List<CatatanKeuanganDto> = emptyList(),
    val meta: KeuanganMetaDto = KeuanganMetaDto(),
    val searchQuery: String = "",
    val selectedJenis: String? = null,
    val errorMessage: String? = null,
    val dialogError: String? = null,
    val successMessage: String? = null,
    val saveCompletedEvent: Int = 0
)

class KeuanganViewModel(
    private val keuanganRepository: KeuanganRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KeuanganUiState())
    val uiState: StateFlow<KeuanganUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, dialogError = null, successMessage = null) }
    }

    fun clearDialogError() {
        _uiState.update { it.copy(dialogError = null) }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadKeuangan()
        }
    }

    fun onSelectJenis(jenis: String?) {
        _uiState.update { it.copy(selectedJenis = jenis) }
        loadKeuangan()
    }

    fun loadKeuangan() {
        val state = _uiState.value
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = keuanganRepository.list(
                    search = state.searchQuery,
                    jenis = state.selectedJenis
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            records = res.data.records,
                            meta = res.data.meta
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveCatatan(
        editingId: Int?,
        jenis: String,
        jumlahText: String,
        keterangan: String,
        tanggal: String?
    ) {
        val jumlah = jumlahText.toDoubleOrNull()
        val trimmedDate = tanggal?.trim()?.takeIf { it.isNotBlank() }
        val dateValid = trimmedDate == null || Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmedDate)
        val validationError = when {
            jenis !in listOf("pemasukan", "pengeluaran") -> "Pilih Uang Masuk atau Uang Keluar"
            jumlah == null || jumlah <= 0 -> "Jumlah uang harus lebih dari 0"
            keterangan.trim().isEmpty() -> "Keterangan keperluan wajib diisi"
            !dateValid -> "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-26)"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(dialogError = validationError) }
            return
        }

        val request = CatatanKeuanganRequest(
            jenis = jenis,
            jumlah = jumlah!!,
            keterangan = keterangan.trim(),
            tanggal = trimmedDate
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, dialogError = null, errorMessage = null) }
            val res = if (editingId == null) {
                keuanganRepository.create(request)
            } else {
                keuanganRepository.update(editingId, request)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            dialogError = null,
                            saveCompletedEvent = it.saveCompletedEvent + 1,
                            successMessage = if (editingId == null) "Catatan uang disimpan" else "Catatan uang diperbarui"
                        )
                    }
                    loadKeuangan()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, dialogError = res.message) }
                }
            }
        }
    }

    fun deleteCatatan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = keuanganRepository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Catatan uang dihapus") }
                    loadKeuangan()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }
}
