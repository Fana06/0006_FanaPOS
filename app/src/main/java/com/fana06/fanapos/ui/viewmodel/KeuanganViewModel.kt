package com.fana06.fanapos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.data.model.CatatanKeuanganDto
import com.fana06.fanapos.data.model.CatatanKeuanganRequest
import com.fana06.fanapos.data.model.KeuanganMetaDto
import com.fana06.fanapos.data.repository.ApiResult
import com.fana06.fanapos.data.repository.KeuanganRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KeuanganUiState(
    val isLoading: Boolean = false,
    val records: List<CatatanKeuanganDto> = emptyList(),
    val meta: KeuanganMetaDto = KeuanganMetaDto(),
    val searchQuery: String = "",
    val selectedJenis: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class KeuanganViewModel(
    private val keuanganRepository: KeuanganRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KeuanganUiState())
    val uiState: StateFlow<KeuanganUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadKeuangan()
    }

    fun onSelectJenis(jenis: String?) {
        _uiState.update { it.copy(selectedJenis = jenis) }
        loadKeuangan()
    }

    fun loadKeuangan() {
        val state = _uiState.value
        viewModelScope.launch {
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
        val validationError = when {
            jenis !in listOf("pemasukan", "pengeluaran") -> "Pilih jenis pemasukan atau pengeluaran"
            jumlah == null || jumlah <= 0 -> "Nominal uang harus lebih dari 0"
            keterangan.trim().isEmpty() -> "Keterangan wajib diisi"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = CatatanKeuanganRequest(
            jenis = jenis,
            jumlah = jumlah!!,
            keterangan = keterangan.trim(),
            tanggal = tanggal?.takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = if (editingId == null) {
                keuanganRepository.create(request)
            } else {
                keuanganRepository.update(editingId, request)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (editingId == null) "Catatan keuangan disimpan" else "Catatan diperbarui"
                        )
                    }
                    loadKeuangan()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteCatatan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = keuanganRepository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Catatan dihapus") }
                    loadKeuangan()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }
}
