package com.fana06.fanapos

import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.ui.viewmodel.CartItem
import com.fana06.fanapos.ui.viewmodel.KasirUiState
import com.fana06.fanapos.utils.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FanaPosUnitTest {

    @Test
    fun formatRupiah_formatsIndonesianCurrency() {
        val result = Formatters.formatRupiah(15000.0)
        assertTrue(result.contains("15.000"))
        assertTrue(result.startsWith("Rp"))
    }

    @Test
    fun kasirUiState_calculatesTotalAndChangeCorrectly() {
        val p1 = ProdukDto(idProduk = 1, namaProduk = "Es Teh", harga = 5000.0, stok = 10)
        val p2 = ProdukDto(idProduk = 2, namaProduk = "Nasi Goreng", harga = 15000.0, stok = 5)
        val state = KasirUiState(
            cart = listOf(
                CartItem(p1, 2),
                CartItem(p2, 1)
            ),
            jumlahBayarText = "30000"
        )

        assertEquals(3, state.totalItemCount)
        assertEquals(25000.0, state.totalBelanja, 0.01)
        assertEquals(5000.0, state.kembalian, 0.01)
    }
}
