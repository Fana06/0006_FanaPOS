package com.fana06.fanapos.viewmodel

import com.fana06.fanapos.fake.FakeRepositoryKategori
import com.fana06.fanapos.fake.FakeRepositoryProduk
import com.fana06.fanapos.modeldata.DetailProduk
import com.fana06.fanapos.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EntryProdukViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun updateUiState_invalidWhenNamaBlank_validWhenComplete() {
        val viewModel = EntryProdukViewModel(FakeRepositoryProduk(), FakeRepositoryKategori())

        viewModel.updateUiState(
            DetailProduk(idKategori = 1, kodeProduk = "BRG-09", namaProduk = "", harga = "5000", stok = "10", satuan = "pcs")
        )
        assertFalse(viewModel.uiStateProduk.isEntryValid)

        viewModel.updateUiState(
            DetailProduk(idKategori = 1, kodeProduk = "BRG-09", namaProduk = "Roti Bakar", harga = "12000", stok = "5", satuan = "pcs")
        )
        assertTrue(viewModel.uiStateProduk.isEntryValid)
    }

    @Test
    fun simpanProduk_validInput_addsProdukToRepositoryAndReturnsTrue() = runTest {
        val produkRepo = FakeRepositoryProduk()
        val viewModel = EntryProdukViewModel(produkRepo, FakeRepositoryKategori())
        val initialSize = produkRepo.items.size

        viewModel.updateUiState(
            DetailProduk(
                idKategori = 1,
                kodeProduk = "BRG-99",
                namaProduk = "Mie Ayam",
                harga = "14000",
                stok = "20",
                satuan = "porsi"
            )
        )

        val result = viewModel.simpanProduk()

        assertTrue(result)
        assertEquals(initialSize + 1, produkRepo.items.size)
        assertEquals("Mie Ayam", produkRepo.items.last().namaProduk)
    }

    @Test
    fun simpanProduk_invalidInput_returnsFalseWithErrorMessage() = runTest {
        val viewModel = EntryProdukViewModel(FakeRepositoryProduk(), FakeRepositoryKategori())

        val result = viewModel.simpanProduk()

        assertFalse(result)
        assertEquals("Lengkapi semua data wajib dengan benar", viewModel.pesanError)
    }
}
