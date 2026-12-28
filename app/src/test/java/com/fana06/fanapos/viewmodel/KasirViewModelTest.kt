package com.fana06.fanapos.viewmodel

import com.fana06.fanapos.fake.FakeRepositoryKategori
import com.fana06.fanapos.fake.FakeRepositoryProduk
import com.fana06.fanapos.fake.FakeRepositoryTransaksi
import com.fana06.fanapos.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class KasirViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun tambahKeKeranjang_andUbahJumlah_respectsStockLimit() = runTest {
        val produkRepo = FakeRepositoryProduk()
        val viewModel = KasirViewModel(
            produkRepo,
            FakeRepositoryKategori(),
            FakeRepositoryTransaksi(produkRepo)
        )
        val esTeh = produkRepo.items[1] // stok = 2, harga = 5000

        viewModel.tambahKeKeranjang(esTeh)
        viewModel.tambahKeKeranjang(esTeh)
        viewModel.tambahKeKeranjang(esTeh) // melebihi stok

        assertEquals(2, viewModel.totalItem)
        assertEquals(10000.0, viewModel.totalBelanja, 0.001)
        assertTrue(viewModel.pesanError?.contains("hanya tersisa 2") == true)
    }

    @Test
    fun simpanTransaksi_tunaiCukup_membuatNotaDanKosongkanKeranjang() = runTest {
        val produkRepo = FakeRepositoryProduk()
        val trxRepo = FakeRepositoryTransaksi(produkRepo)
        val viewModel = KasirViewModel(produkRepo, FakeRepositoryKategori(), trxRepo)
        val nasiGoreng = produkRepo.items[0] // harga 15000, stok 10

        viewModel.tambahKeKeranjang(nasiGoreng)
        viewModel.onMetodeBayarChange("Tunai")
        viewModel.onJumlahBayarChange("20000")
        viewModel.simpanTransaksi()

        assertNotNull(viewModel.transaksiSelesai)
        assertEquals(5000.0, viewModel.transaksiSelesai?.kembalian ?: 0.0, 0.001)
        assertTrue(viewModel.keranjang.isEmpty())
        assertEquals(9, produkRepo.items[0].stok)
    }

    @Test
    fun simpanTransaksi_tunaiKurang_menampilkanPesanError() = runTest {
        val produkRepo = FakeRepositoryProduk()
        val trxRepo = FakeRepositoryTransaksi(produkRepo)
        val viewModel = KasirViewModel(produkRepo, FakeRepositoryKategori(), trxRepo)

        viewModel.tambahKeKeranjang(produkRepo.items[0])
        viewModel.onMetodeBayarChange("Tunai")
        viewModel.onJumlahBayarChange("10000")
        viewModel.simpanTransaksi()

        assertTrue(viewModel.pesanError?.contains("kurang") == true)
        assertEquals(1, viewModel.keranjang.size)
    }
}
