package com.fana06.fanapos.repositori

import com.fana06.fanapos.modeldata.ApiErrorResponse
import com.fana06.fanapos.modeldata.ApiResponse
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface HasilApi<out T> {
    data class Sukses<T>(val data: T, val pesan: String = "") : HasilApi<T>
    data class Gagal(val pesan: String, val kode: Int? = null) : HasilApi<Nothing>
}

object ApiHelper {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun <T> extractErrorMessage(response: Response<T>): String {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull()
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching {
                json.decodeFromString(ApiErrorResponse.serializer(), raw)
            }.getOrNull()
            if (parsed != null) {
                val detail = parsed.errors?.firstOrNull()?.message
                return if (!detail.isNullOrBlank() && detail != parsed.message) {
                    "${parsed.message}: $detail"
                } else {
                    parsed.message.ifBlank { "Permintaan gagal (kode ${response.code()})" }
                }
            }
        }
        return "Permintaan gagal (kode ${response.code()})"
    }

    fun mapException(throwable: Throwable): String = when (throwable) {
        is SocketTimeoutException -> "Koneksi ke server habis waktu. Pastikan server aktif dan coba lagi."
        is UnknownHostException,
        is ConnectException -> "Tidak dapat terhubung ke server. Periksa koneksi internet atau alamat server."
        is IOException -> "Koneksi jaringan terputus. Perubahan belum tersimpan."
        else -> throwable.localizedMessage ?: "Terjadi kesalahan yang tidak diketahui"
    }

    suspend fun <T> panggilApi(call: suspend () -> Response<ApiResponse<T>>): HasilApi<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success && body.data != null) {
                    HasilApi.Sukses(data = body.data, pesan = body.message)
                } else {
                    HasilApi.Gagal(body?.message?.ifBlank { "Respons server tidak lengkap" } ?: "Respons kosong")
                }
            } else {
                HasilApi.Gagal(extractErrorMessage(response), response.code())
            }
        } catch (t: Throwable) {
            HasilApi.Gagal(mapException(t))
        }
    }

    suspend fun <T> panggilApiPenuh(call: suspend () -> Response<ApiResponse<T>>): HasilApi<ApiResponse<T>> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success) {
                    HasilApi.Sukses(data = body, pesan = body.message)
                } else {
                    HasilApi.Gagal(body?.message?.ifBlank { "Permintaan gagal" } ?: "Respons kosong")
                }
            } else {
                HasilApi.Gagal(extractErrorMessage(response), response.code())
            }
        } catch (t: Throwable) {
            HasilApi.Gagal(mapException(t))
        }
    }
}
