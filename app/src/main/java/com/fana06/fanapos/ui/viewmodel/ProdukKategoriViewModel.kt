package com.fana06.fanapos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.data.model.KategoriDto
import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.data.model.ProdukRequest
import com.fana06.fanapos.data.repository.ApiResult
import com.fana06.fanapos.data.repository.KategoriRepository
import com.fana06.fanapos.data.repository.ProdukRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProdukKategoriUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val kategoriList: List<KategoriDto> = emptyList(),
    val produkList: List<ProdukDto> = emptyList(),
    val searchQuery: String = "",
    val selectedKategoriFilter: Int? = null,
    val lowStockOnly: Boolean = false,
    val errorMessage: String? = null,
    val dialogError: String? = null,
    val successMessage: String? = null,
    val saveCompletedEvent: Int = 0
)

class ProdukKategoriViewModel(
    private val produkRepository: ProdukRepository,
    private val kategoriRepository: KategoriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProdukKategoriUiState())
    val uiState: StateFlow<ProdukKategoriUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var produkJob: Job? = null
    private var kategoriJob: Job? = null

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, dialogError = null, successMessage = null) }
    }

    fun clearDialogError() {
        _uiState.update { it.copy(dialogError = null) }
    }

    fun refreshAll() {
        loadKategori()
        loadProduk()
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadProduk()
            loadKategori(query)
        }
    }

    fun onSelectKategoriFilter(idKategori: Int?) {
        _uiState.update { it.copy(selectedKategoriFilter = idKategori) }
        loadProduk()
    }

    fun onToggleLowStock(enabled: Boolean) {
        _uiState.update { it.copy(lowStockOnly = enabled) }
        loadProduk()
    }

    fun loadKategori(search: String? = _uiState.value.searchQuery) {
        kategoriJob?.cancel()
        kategoriJob = viewModelScope.launch {
            when (val res = kategoriRepository.list(search)) {
                is ApiResult.Success -> _uiState.update { it.copy(kategoriList = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun loadProduk() {
        val state = _uiState.value
        produkJob?.cancel()
        produkJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val res = produkRepository.list(
                    search = state.searchQuery,
                    idKategori = state.selectedKategoriFilter,
                    stokRendah = state.lowStockOnly
                )
            ) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, produkList = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveKategori(editingId: Int?, nama: String, deskripsi: String?) {
        if (nama.trim().isEmpty()) {
            _uiState.update { it.copy(dialogError = "Nama kelompok barang wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, dialogError = null, errorMessage = null) }
            val res = if (editingId == null) {
                kategoriRepository.create(nama, deskripsi)
            } else {
                kategoriRepository.update(editingId, nama, deskripsi)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            dialogError = null,
                            saveCompletedEvent = it.saveCompletedEvent + 1,
                            successMessage = if (editingId == null) "Kelompok barang ditambahkan" else "Kelompok barang diperbarui"
                        )
                    }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, dialogError = res.message) }
                }
            }
        }
    }

    fun deleteKategori(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = kategoriRepository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Kelompok barang berhasil dihapus") }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveProduk(
        editingId: Int?,
        idKategori: Int?,
        kodeProduk: String,
        namaProduk: String,
        hargaText: String,
        stokText: String,
        satuan: String,
        gambarPath: String?
    ) {
        val harga = hargaText.toDoubleOrNull()
        val stok = stokText.toIntOrNull()
        val validationError = when {
            idKategori == null -> "Pilih kelompok barang terlebih dahulu"
            kodeProduk.trim().isEmpty() -> "Kode barang wajib diisi"
            namaProduk.trim().isEmpty() -> "Nama barang wajib diisi"
            harga == null || harga < 0 -> "Harga jual harus berupa angka >= 0"
            stok == null || stok < 0 -> "Jumlah stok harus berupa angka bulat >= 0"
            satuan.trim().isEmpty() -> "Satuan barang wajib diisi (mis. pcs, cup, kg)"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(dialogError = validationError) }
            return
        }

        val request = ProdukRequest(
            idKategori = idKategori!!,
            kodeProduk = kodeProduk.trim(),
            namaProduk = namaProduk.trim(),
            harga = harga!!,
            stok = stok!!,
            satuan = satuan.trim(),
            gambarPath = gambarPath?.takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, dialogError = null, errorMessage = null) }
            val res = if (editingId == null) {
                produkRepository.create(request)
            } else {
                produkRepository.update(editingId, request)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            dialogError = null,
                            saveCompletedEvent = it.saveCompletedEvent + 1,
                            successMessage = if (editingId == null) "Barang ditambahkan" else "Data barang diperbarui"
                        )
                    }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, dialogError = res.message) }
                }
            }
        }
    }

    fun adjustStok(idProduk: Int, stokText: String) {
        val newStok = stokText.toIntOrNull()
        if (newStok == null || newStok < 0) {
            _uiState.update { it.copy(dialogError = "Masukkan jumlah stok berupa angka >= 0") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, dialogError = null, errorMessage = null) }
            when (val res = produkRepository.updateStok(idProduk, stok = newStok)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            dialogError = null,
                            saveCompletedEvent = it.saveCompletedEvent + 1,
                            successMessage = "Stok barang diperbarui"
                        )
                    }
                    loadProduk()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, dialogError = res.message) }
                }
            }
        }
    }

    fun deleteProduk(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = produkRepository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Barang berhasil dihapus") }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }
}
