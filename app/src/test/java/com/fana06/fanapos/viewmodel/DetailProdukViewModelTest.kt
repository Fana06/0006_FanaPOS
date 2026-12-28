package com.fana06.fanapos.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.fana06.fanapos.fake.FakeRepositoryProduk
import com.fana06.fanapos.rules.MainDispatcherRule
import com.fana06.fanapos.view.route.DestinasiDetailProduk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailProdukViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun init_loadsProdukBySavedStateHandleId() = runTest {
        val repo = FakeRepositoryProduk()
        val savedState = SavedStateHandle(mapOf(DestinasiDetailProduk.itemIdArg to 1))
        val viewModel = DetailProdukViewModel(savedState, repo)

        val status = viewModel.statusUiDetail
        assertTrue(status is StatusUiDetailProduk.Success)
        assertEquals("Nasi Goreng", (status as StatusUiDetailProduk.Success).produk.namaProduk)
    }

    @Test
    fun ubahStok_validNumber_updatesProdukStock() = runTest {
        val repo = FakeRepositoryProduk()
        val savedState = SavedStateHandle(mapOf(DestinasiDetailProduk.itemIdArg to 1))
        val viewModel = DetailProdukViewModel(savedState, repo)

        val ok = viewModel.ubahStok("25")

        assertTrue(ok)
        val status = viewModel.statusUiDetail as StatusUiDetailProduk.Success
        assertEquals(25, status.produk.stok)
    }

    @Test
    fun ubahStok_invalidInput_returnsFalse() = runTest {
        val repo = FakeRepositoryProduk()
        val savedState = SavedStateHandle(mapOf(DestinasiDetailProduk.itemIdArg to 1))
        val viewModel = DetailProdukViewModel(savedState, repo)

        val ok = viewModel.ubahStok("abc")

        assertFalse(ok)
        assertEquals("Masukkan jumlah stok berupa angka >= 0", viewModel.pesanErrorAksi)
    }

    @Test
    fun hapusSatuProduk_removesProdukFromRepository() = runTest {
        val repo = FakeRepositoryProduk()
        val savedState = SavedStateHandle(mapOf(DestinasiDetailProduk.itemIdArg to 1))
        val viewModel = DetailProdukViewModel(savedState, repo)

        val ok = viewModel.hapusSatuProduk()

        assertTrue(ok)
        assertTrue(repo.items.none { it.idProduk == 1 })
    }
}
