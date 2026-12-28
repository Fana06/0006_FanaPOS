package com.fana06.fanapos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fana06.fanapos.modeldata.CreateTransaksiItemRequest
import com.fana06.fanapos.modeldata.CreateTransaksiRequest
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.modeldata.ItemKeranjang
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryKategori
import com.fana06.fanapos.repositori.RepositoryProduk
import com.fana06.fanapos.repositori.RepositoryTransaksi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface StatusUiKasir {
    data class Success(val produk: List<DataProduk>) : StatusUiKasir
    data class Error(val pesan: String) : StatusUiKasir
    object Loading : StatusUiKasir
}

class KasirViewModel(
    private val repositoryProduk: RepositoryProduk,
    private val repositoryKategori: RepositoryKategori,
    private val repositoryTransaksi: RepositoryTransaksi
) : ViewModel() {

    var statusUiKasir: StatusUiKasir by mutableStateOf(StatusUiKasir.Loading)
        private set

    var daftarKategori by mutableStateOf<List<DataKategori>>(emptyList())
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedKategoriId by mutableStateOf<Int?>(null)
        private set

    var keranjang by mutableStateOf<List<ItemKeranjang>>(emptyList())
        private set

    var metodeBayar by mutableStateOf("Tunai")
        private set

    var jumlahBayarText by mutableStateOf("")
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    var transaksiSelesai by mutableStateOf<DataDetailTransaksi?>(null)
        private set

    val totalBelanja: Double get() = keranjang.sumOf { it.subtotal }
    val totalItem: Int get() = keranjang.sumOf { it.jumlah }
    val jumlahBayarAngka: Double? get() = jumlahBayarText.toDoubleOrNull()
    val kembalian: Double get() = ((jumlahBayarAngka ?: 0.0) - totalBelanja).coerceAtLeast(0.0)

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadCatalog()
    }

    fun clearError() {
        pesanError = null
    }

    fun tutupDialogNota() {
        transaksiSelesai = null
    }

    fun loadCatalog() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            statusUiKasir = StatusUiKasir.Loading
            when (val katRes = repositoryKategori.getKategori()) {
                is HasilApi.Sukses -> daftarKategori = katRes.data
                is HasilApi.Gagal -> Unit
            }

            when (val prodRes = repositoryProduk.getProduk(search = searchQuery, idKategori = selectedKategoriId)) {
                is HasilApi.Sukses -> {
                    val fresh = prodRes.data
                    val isUnfiltered = searchQuery.isBlank() && selectedKategoriId == null
                    val freshMap = fresh.associateBy { it.idProduk }
                    keranjang = keranjang.mapNotNull { item ->
                        val latest = freshMap[item.produk.idProduk]
                        when {
                            latest != null && latest.stok > 0 -> item.copy(
                                produk = latest,
                                jumlah = item.jumlah.coerceAtMost(latest.stok)
                            )
                            latest != null && latest.stok <= 0 -> null
                            isUnfiltered -> null
                            else -> item
                        }
                    }
                    statusUiKasir = StatusUiKasir.Success(fresh)
                }
                is HasilApi.Gagal -> {
                    statusUiKasir = StatusUiKasir.Error(prodRes.pesan)
                }
            }
        }
    }

    fun onSearchChange(query: String) {
        searchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadCatalog()
        }
    }

    fun onSelectKategori(idKategori: Int?) {
        selectedKategoriId = idKategori
        loadCatalog()
    }

    fun tambahKeKeranjang(produk: DataProduk) {
        if (produk.stok <= 0) {
            pesanError = "Stok \"${produk.namaProduk}\" sedang habis"
            return
        }
        val list = keranjang.toMutableList()
        val idx = list.indexOfFirst { it.produk.idProduk == produk.idProduk }
        if (idx >= 0) {
            val current = list[idx]
            if (current.jumlah + 1 > produk.stok) {
                pesanError = "Stok \"${produk.namaProduk}\" hanya tersisa ${produk.stok}"
                return
            }
            list[idx] = current.copy(jumlah = current.jumlah + 1)
        } else {
            list.add(ItemKeranjang(produk = produk, jumlah = 1))
        }
        keranjang = list
        pesanError = null
    }

    fun ubahJumlahKeranjang(idProduk: Int, delta: Int) {
        val list = keranjang.toMutableList()
        val idx = list.indexOfFirst { it.produk.idProduk == idProduk }
        if (idx < 0) return

        val item = list[idx]
        val nextQty = item.jumlah + delta
        if (nextQty <= 0) {
            list.removeAt(idx)
        } else if (nextQty > item.produk.stok) {
            pesanError = "Stok \"${item.produk.namaProduk}\" hanya tersisa ${item.produk.stok}"
            return
        } else {
            list[idx] = item.copy(jumlah = nextQty)
        }
        keranjang = list
        pesanError = null
    }

    fun kosongkanKeranjang() {
        keranjang = emptyList()
        jumlahBayarText = ""
        pesanError = null
    }

    fun onMetodeBayarChange(metode: String) {
        metodeBayar = metode
    }

    fun onJumlahBayarChange(text: String) {
        jumlahBayarText = text.filter { it.isDigit() || it == '.' }
    }

    fun simpanTransaksi() {
        if (keranjang.isEmpty()) {
            pesanError = "Keranjang belanja masih kosong"
            return
        }
        val bayar = if (metodeBayar == "Tunai") {
            jumlahBayarAngka ?: run {
                pesanError = "Masukkan jumlah uang yang diterima dari pembeli"
                return
            }
        } else {
            jumlahBayarAngka ?: totalBelanja
        }

        if (bayar < totalBelanja) {
            pesanError = "Uang diterima kurang dari total belanja"
            return
        }

        val request = CreateTransaksiRequest(
            metodeBayar = metodeBayar,
            jumlahBayar = bayar,
            items = keranjang.map { CreateTransaksiItemRequest(it.produk.idProduk, it.jumlah) }
        )

        viewModelScope.launch {
            isSubmitting = true
            pesanError = null
            when (val hasil = repositoryTransaksi.postTransaksi(request)) {
                is HasilApi.Sukses -> {
                    isSubmitting = false
                    keranjang = emptyList()
                    jumlahBayarText = ""
                    transaksiSelesai = hasil.data
                    loadCatalog()
                }
                is HasilApi.Gagal -> {
                    isSubmitting = false
                    pesanError = hasil.pesan
                }
            }
        }
    }
}
