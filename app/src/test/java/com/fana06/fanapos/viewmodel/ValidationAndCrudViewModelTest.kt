package com.fana06.fanapos.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.fana06.fanapos.fake.FakeRepositoryKategori
import com.fana06.fanapos.fake.FakeRepositoryKeuangan
import com.fana06.fanapos.fake.FakeRepositoryProduk
import com.fana06.fanapos.fake.FakeRepositoryTransaksi
import com.fana06.fanapos.modeldata.CreateTransaksiItemRequest
import com.fana06.fanapos.modeldata.CreateTransaksiRequest
import com.fana06.fanapos.modeldata.DetailKategori
import com.fana06.fanapos.modeldata.DetailKeuangan
import com.fana06.fanapos.modeldata.DetailProduk
import com.fana06.fanapos.rules.MainDispatcherRule
import com.fana06.fanapos.view.route.DestinasiDetailTransaksi
import com.fana06.fanapos.view.route.DestinasiEditKeuangan
import com.fana06.fanapos.view.route.DestinasiEditProduk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ValidationAndCrudViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun kategoriViewModel_validatesBlankAndExecutesCrud() = runTest {
        val repo = FakeRepositoryKategori()
        val vm = KategoriViewModel(repo)

        vm.updateUiState(DetailKategori(namaKategori = "   "))
        assertFalse(vm.simpanKategori(null))
        assertEquals("Nama kelompok barang wajib diisi", vm.pesanError)

        vm.updateUiState(DetailKategori(namaKategori = "Snack", deskripsi = "Makanan ringan"))
        assertTrue(vm.simpanKategori(null))
        assertEquals(3, repo.items.size)

        val createdId = repo.items.last().idKategori
        vm.updateUiState(DetailKategori(idKategori = createdId, namaKategori = "Camilan"))
        assertTrue(vm.simpanKategori(createdId))
        assertEquals("Camilan", repo.items.last().namaKategori)

        vm.hapusKategori(createdId)
        assertTrue(repo.items.none { it.idKategori == createdId })
    }

    @Test
    fun editProdukViewModel_validatesAndUpdatesProduk() = runTest {
        val prodRepo = FakeRepositoryProduk()
        val katRepo = FakeRepositoryKategori()
        val vm = EditProdukViewModel(
            SavedStateHandle(mapOf(DestinasiEditProduk.itemIdArg to 1)),
            prodRepo,
            katRepo
        )

        vm.updateUiState(vm.uiStateProduk.detailProduk.copy(namaProduk = ""))
        assertFalse(vm.uiStateProduk.isEntryValid)
        assertFalse(vm.editSatuProduk())

        vm.updateUiState(
            DetailProduk(
                idProduk = 1,
                idKategori = 1,
                kodeProduk = "MKN-01",
                namaProduk = "Nasi Goreng Spesial",
                harga = "20000",
                stok = "12",
                satuan = "porsi"
            )
        )
        assertTrue(vm.editSatuProduk())
        assertEquals("Nasi Goreng Spesial", prodRepo.items[0].namaProduk)
        assertEquals(20000.0, prodRepo.items[0].harga, 0.001)
    }

    @Test
    fun keuanganViewModels_validateNominalDateAndCrud() = runTest {
        val repo = FakeRepositoryKeuangan()
        val entryVm = EntryKeuanganViewModel(repo)

        entryVm.updateUiState(
            DetailKeuangan(
                jenis = "pengeluaran",
                jumlah = "0",
                keterangan = "Beli plastik",
                tanggal = "2026-12-29"
            )
        )
        assertFalse(entryVm.uiStateKeuangan.isEntryValid)
        assertFalse(entryVm.simpanCatatan())

        entryVm.updateUiState(
            DetailKeuangan(
                jenis = "pengeluaran",
                jumlah = "25000",
                keterangan = "Beli plastik",
                tanggal = "29-12-2026"
            )
        )
        assertFalse(entryVm.uiStateKeuangan.isEntryValid)

        entryVm.updateUiState(
            DetailKeuangan(
                jenis = "pengeluaran",
                jumlah = "25000",
                keterangan = "Beli plastik",
                tanggal = "2026-12-29"
            )
        )
        assertTrue(entryVm.simpanCatatan())
        assertEquals(1, repo.items.size)

        val editVm = EditKeuanganViewModel(
            SavedStateHandle(mapOf(DestinasiEditKeuangan.itemIdArg to 1)),
            repo
        )
        editVm.updateUiState(
            editVm.uiStateKeuangan.detailKeuangan.copy(
                jumlah = "30000",
                keterangan = "Beli plastik & kantong"
            )
        )
        assertTrue(editVm.editSatuCatatan())
        assertEquals(30000.0, repo.items[0].jumlah, 0.001)

        val listVm = KeuanganViewModel(repo)
        listVm.hapusCatatan(1)
        assertTrue(repo.items.isEmpty())
    }

    @Test
    fun detailTransaksiViewModel_cancelsAndDeletesTransaksi() = runTest {
        val prodRepo = FakeRepositoryProduk()
        val trxRepo = FakeRepositoryTransaksi(prodRepo)
        trxRepo.postTransaksi(
            CreateTransaksiRequest(
                metodeBayar = "Tunai",
                jumlahBayar = 20000.0,
                items = listOf(CreateTransaksiItemRequest(idProduk = 1, jumlah = 1))
            )
        )

        val vm = DetailTransaksiViewModel(
            SavedStateHandle(mapOf(DestinasiDetailTransaksi.itemIdArg to 1)),
            trxRepo
        )
        assertTrue(vm.batalkanTransaksi())
        assertEquals("dibatalkan", (vm.statusUiDetail as StatusUiDetailTransaksi.Success).transaksi.status)

        assertTrue(vm.hapusTransaksi())
        assertTrue(trxRepo.detailList.isEmpty())
    }
}
