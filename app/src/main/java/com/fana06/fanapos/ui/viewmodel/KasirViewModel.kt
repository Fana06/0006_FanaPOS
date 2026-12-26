package com.fana06.fanapos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.data.model.CreateTransaksiItemRequest
import com.fana06.fanapos.data.model.CreateTransaksiRequest
import com.fana06.fanapos.data.model.KategoriDto
import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.data.model.TransaksiDetailDto
import com.fana06.fanapos.data.repository.ApiResult
import com.fana06.fanapos.data.repository.KategoriRepository
import com.fana06.fanapos.data.repository.ProdukRepository
import com.fana06.fanapos.data.repository.TransaksiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CartItem(
    val produk: ProdukDto,
    val jumlah: Int
) {
    val subtotal: Double get() = produk.harga * jumlah
}

data class KasirUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val produkList: List<ProdukDto> = emptyList(),
    val kategoriList: List<KategoriDto> = emptyList(),
    val searchQuery: String = "",
    val selectedKategoriId: Int? = null,
    val cart: List<CartItem> = emptyList(),
    val metodeBayar: String = "Tunai",
    val jumlahBayarText: String = "",
    val completedTransaction: TransaksiDetailDto? = null,
    val errorMessage: String? = null
) {
    val totalBelanja: Double get() = cart.sumOf { it.subtotal }
    val totalItemCount: Int get() = cart.sumOf { it.jumlah }
    val jumlahBayarValue: Double? get() = jumlahBayarText.toDoubleOrNull()
    val kembalian: Double get() = ((jumlahBayarValue ?: 0.0) - totalBelanja).coerceAtLeast(0.0)
}

class KasirViewModel(
    private val produkRepository: ProdukRepository,
    private val kategoriRepository: KategoriRepository,
    private val transaksiRepository: TransaksiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KasirUiState())
    val uiState: StateFlow<KasirUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var catalogJob: Job? = null

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissReceiptDialog() {
        _uiState.update { it.copy(completedTransaction = null) }
    }

    fun loadCatalog() {
        catalogJob?.cancel()
        catalogJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val katRes = kategoriRepository.list()) {
                is ApiResult.Success -> _uiState.update { it.copy(kategoriList = katRes.data) }
                is ApiResult.Error -> Unit
            }
            val state = _uiState.value
            when (
                val prodRes = produkRepository.list(
                    search = state.searchQuery,
                    idKategori = state.selectedKategoriId
                )
            ) {
                is ApiResult.Success -> {
                    val freshProducts = prodRes.data
                    val isUnfiltered = state.searchQuery.isBlank() && state.selectedKategoriId == null
                    val freshMap = freshProducts.associateBy { it.idProduk }
                    val syncedCart = state.cart.mapNotNull { item ->
                        val latest = freshMap[item.produk.idProduk]
                        when {
                            latest != null && latest.stok > 0 -> {
                                item.copy(
                                    produk = latest,
                                    jumlah = item.jumlah.coerceAtMost(latest.stok)
                                )
                            }
                            latest != null && latest.stok <= 0 -> null
                            isUnfiltered -> null
                            else -> item
                        }
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            produkList = freshProducts,
                            cart = syncedCart
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = prodRes.message) }
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadCatalog()
        }
    }

    fun onSelectKategori(idKategori: Int?) {
        _uiState.update { it.copy(selectedKategoriId = idKategori) }
        loadCatalog()
    }

    fun addToCart(produk: ProdukDto) {
        if (produk.stok <= 0) {
            _uiState.update { it.copy(errorMessage = "Stok \"${produk.namaProduk}\" habis") }
            return
        }

        val currentCart = _uiState.value.cart.toMutableList()
        val existingIndex = currentCart.indexOfFirst { it.produk.idProduk == produk.idProduk }
        if (existingIndex >= 0) {
            val currentItem = currentCart[existingIndex]
            if (currentItem.jumlah + 1 > produk.stok) {
                _uiState.update {
                    it.copy(errorMessage = "Stok \"${produk.namaProduk}\" hanya tersisa ${produk.stok}")
                }
                return
            }
            currentCart[existingIndex] = currentItem.copy(jumlah = currentItem.jumlah + 1)
        } else {
            currentCart.add(CartItem(produk = produk, jumlah = 1))
        }

        _uiState.update { it.copy(cart = currentCart, errorMessage = null) }
    }

    fun updateCartQuantity(idProduk: Int, delta: Int) {
        val currentCart = _uiState.value.cart.toMutableList()
        val idx = currentCart.indexOfFirst { it.produk.idProduk == idProduk }
        if (idx < 0) return

        val item = currentCart[idx]
        val nextQty = item.jumlah + delta
        if (nextQty <= 0) {
            currentCart.removeAt(idx)
        } else if (nextQty > item.produk.stok) {
            _uiState.update {
                it.copy(errorMessage = "Stok \"${item.produk.namaProduk}\" hanya tersisa ${item.produk.stok}")
            }
            return
        } else {
            currentCart[idx] = item.copy(jumlah = nextQty)
        }

        _uiState.update { it.copy(cart = currentCart, errorMessage = null) }
    }

    fun clearCart() {
        _uiState.update { it.copy(cart = emptyList(), jumlahBayarText = "", errorMessage = null) }
    }

    fun onMetodeBayarChange(metode: String) {
        _uiState.update { it.copy(metodeBayar = metode) }
    }

    fun onJumlahBayarChange(text: String) {
        _uiState.update { it.copy(jumlahBayarText = text.filter { ch -> ch.isDigit() || ch == '.' }) }
    }

    fun submitTransaction() {
        val state = _uiState.value
        if (state.cart.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Keranjang masih kosong") }
            return
        }

        val bayar = if (state.metodeBayar == "Tunai") {
            state.jumlahBayarValue ?: run {
                _uiState.update { it.copy(errorMessage = "Masukkan uang yang diterima dari pembeli") }
                return
            }
        } else {
            state.jumlahBayarValue ?: state.totalBelanja
        }

        if (bayar < state.totalBelanja) {
            _uiState.update { it.copy(errorMessage = "Uang diterima kurang dari total belanja") }
            return
        }

        val request = CreateTransaksiRequest(
            metodeBayar = state.metodeBayar,
            jumlahBayar = bayar,
            items = state.cart.map { CreateTransaksiItemRequest(it.produk.idProduk, it.jumlah) }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = transaksiRepository.create(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            cart = emptyList(),
                            jumlahBayarText = "",
                            completedTransaction = res.data
                        )
                    }
                    loadCatalog()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }
}
