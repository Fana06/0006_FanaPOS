package com.fana06.fanapos

import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.data.remote.ApiClient
import com.fana06.fanapos.ui.viewmodel.CartItem
import com.fana06.fanapos.ui.viewmodel.KasirUiState
import com.fana06.fanapos.utils.Formatters
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class FanaPosUnitTest {

    @Test
    fun formatRupiah_formatsIndonesianCurrency() {
        val result = Formatters.formatRupiah(15000.0)
        assertTrue(result.contains("15.000"))
        assertTrue(result.startsWith("Rp"))
    }

    @Test
    fun formatDateTime_handlesIsoDateAndTimestamp() {
        val formattedDate = Formatters.formatDateTime("2026-12-26")
        assertTrue(formattedDate.contains("26"))
        assertTrue(formattedDate.contains("2026"))
        assertEquals("-", Formatters.formatDateTime(""))
        assertTrue(Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(Formatters.todayIsoDate()))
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

    @Test
    fun kasirUiState_underpayClampsChangeToZero() {
        val p1 = ProdukDto(idProduk = 1, namaProduk = "Kopi", harga = 10000.0, stok = 3)
        val state = KasirUiState(
            cart = listOf(CartItem(p1, 2)),
            jumlahBayarText = "10000"
        )

        assertEquals(20000.0, state.totalBelanja, 0.01)
        assertEquals(0.0, state.kembalian, 0.01)
    }

    @Test
    fun apiClient_extractsValidationErrorAndMapsNetworkExceptions() {
        val json = """{"success":false,"message":"Data input tidak valid","errors":[{"field":"email","message":"Format email salah"}]}"""
        val errorResponse = Response.error<Any>(
            400,
            json.toResponseBody("application/json".toMediaType())
        )

        val message = ApiClient.extractErrorMessage(errorResponse)
        assertTrue(message.contains("Format email salah"))
        assertTrue(ApiClient.mapException(SocketTimeoutException()).contains("habis waktu"))
        assertTrue(ApiClient.mapException(IOException("reset")).contains("terputus"))
    }
}
