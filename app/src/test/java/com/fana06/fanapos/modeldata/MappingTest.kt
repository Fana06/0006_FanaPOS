package com.fana06.fanapos.modeldata

import com.fana06.fanapos.utils.Formatters
import org.junit.Assert.assertEquals
import org.junit.Test

class MappingTest {

    @Test
    fun detailProduk_toProdukRequest_mapsFieldsCorrectly() {
        val detail = DetailProduk(
            idProduk = 10,
            idKategori = 2,
            kodeProduk = " BRG-10 ",
            namaProduk = " Kopi Susu ",
            harga = "12000",
            stok = "15",
            satuan = " cup ",
            gambarPath = " "
        )

        val request = detail.toProdukRequest()

        assertEquals(2, request.idKategori)
        assertEquals("BRG-10", request.kodeProduk)
        assertEquals("Kopi Susu", request.namaProduk)
        assertEquals(12000.0, request.harga, 0.001)
        assertEquals(15, request.stok)
        assertEquals("cup", request.satuan)
        assertEquals(null, request.gambarPath)
    }

    @Test
    fun dataProduk_toDetailProduk_formatsWholePriceWithoutDecimal() {
        val produk = DataProduk(
            idProduk = 3,
            idKategori = 1,
            kodeProduk = "MKN-03",
            namaProduk = "Bakso",
            harga = 18000.0,
            stok = 8,
            satuan = "mangkok"
        )

        val detail = produk.toDetailProduk()

        assertEquals("18000", detail.harga)
        assertEquals("8", detail.stok)
        assertEquals("Bakso", detail.namaProduk)
    }

    @Test
    fun detailKeuangan_toCatatanRequest_mapsCorrectly() {
        val detail = DetailKeuangan(
            jenis = "pengeluaran",
            jumlah = "45000",
            keterangan = " Beli gas elpiji ",
            tanggal = "2026-12-28"
        )

        val req = detail.toCatatanRequest()

        assertEquals("pengeluaran", req.jenis)
        assertEquals(45000.0, req.jumlah, 0.001)
        assertEquals("Beli gas elpiji", req.keterangan)
        assertEquals("2026-12-28", req.tanggal)
    }

    @Test
    fun itemKeranjang_calculatesSubtotal() {
        val produk = DataProduk(idProduk = 1, namaProduk = "Teh", harga = 5000.0, stok = 10)
        val item = ItemKeranjang(produk = produk, jumlah = 4)
        assertEquals(20000.0, item.subtotal, 0.001)
    }

    @Test
    fun formatters_formatRupiah_formatsIndonesianCurrency() {
        val formatted = Formatters.formatRupiah(15000.0)
        assertEquals("Rp 15.000", formatted)
    }
}
