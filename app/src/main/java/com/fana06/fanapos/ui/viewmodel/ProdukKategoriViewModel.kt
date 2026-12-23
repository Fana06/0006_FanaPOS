package com.fana06.fanapos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.data.model.KategoriDto
import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.data.model.ProdukRequest
import com.fana06.fanapos.data.repository.ApiResult
import com.fana06.fanapos.data.repository.KategoriRepository
import com.fana06.fanapos.data.repository.ProdukRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProdukKategoriUiState(
    val isLoading: Boolean = false,
    val kategoriList: List<KategoriDto> = emptyList(),
    val produkList: List<ProdukDto> = emptyList(),
    val searchQuery: String = "",
    val selectedKategoriFilter: Int? = null,
    val lowStockOnly: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProdukKategoriViewModel(
    private val produkRepository: ProdukRepository,
    private val kategoriRepository: KategoriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProdukKategoriUiState())
    val uiState: StateFlow<ProdukKategoriUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun refreshAll() {
        loadKategori()
        loadProduk()
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadProduk()
        loadKategori(query)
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
        viewModelScope.launch {
            when (val res = kategoriRepository.list(search)) {
                is ApiResult.Success -> _uiState.update { it.copy(kategoriList = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun loadProduk() {
        val state = _uiState.value
        viewModelScope.launch {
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
            _uiState.update { it.copy(errorMessage = "Nama kategori wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = if (editingId == null) {
                kategoriRepository.create(nama, deskripsi)
            } else {
                kategoriRepository.update(editingId, nama, deskripsi)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (editingId == null) "Kategori ditambahkan" else "Kategori diperbarui"
                        )
                    }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteKategori(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = kategoriRepository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Kategori berhasil dihapus") }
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
            idKategori == null -> "Pilih kategori produk terlebih dahulu"
            kodeProduk.trim().isEmpty() -> "Kode produk wajib diisi"
            namaProduk.trim().isEmpty() -> "Nama produk wajib diisi"
            harga == null || harga < 0 -> "Harga harus berupa angka >= 0"
            stok == null || stok < 0 -> "Stok harus berupa angka bulat >= 0"
            satuan.trim().isEmpty() -> "Satuan produk wajib diisi (mis. pcs, cup, kg)"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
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
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = if (editingId == null) {
                produkRepository.create(request)
            } else {
                produkRepository.update(editingId, request)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = if (editingId == null) "Produk ditambahkan" else "Produk diperbarui"
                        )
                    }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun adjustStok(idProduk: Int, newStok: Int) {
        if (newStok < 0) {
            _uiState.update { it.copy(errorMessage = "Stok tidak boleh kurang dari 0") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = produkRepository.updateStok(idProduk, stok = newStok)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Stok diperbarui") }
                    loadProduk()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteProduk(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = produkRepository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Produk berhasil dihapus") }
                    refreshAll()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }
}
