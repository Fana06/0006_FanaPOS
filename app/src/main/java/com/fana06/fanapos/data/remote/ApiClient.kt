package com.fana06.fanapos.data.remote

import com.fana06.fanapos.BuildConfig
import com.fana06.fanapos.data.local.SessionManager
import com.fana06.fanapos.data.model.ApiErrorResponse
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object ApiClient {

    private val gson = Gson()

    fun createService(sessionManager: SessionManager): FanaPosApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val rawClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(loggingInterceptor)
            .authenticator(TokenAuthenticator(sessionManager, rawClient))
            .build()

        return Retrofit.Builder()
            .baseUrl(sessionManager.getBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FanaPosApiService::class.java)
    }

    /**
     * Converts Retrofit HTTP error bodies and network exceptions into user-friendly Indonesian messages (REQ-13, SRS 4.4).
     */
    fun <T> extractErrorMessage(response: Response<T>): String {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull()
        if (!raw.isNullOrBlank()) {
            val parsed = runCatching { gson.fromJson(raw, ApiErrorResponse::class.java) }.getOrNull()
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
}
