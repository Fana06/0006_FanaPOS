package com.fana06.fanapos.apiservice

import com.fana06.fanapos.modeldata.ApiResponse
import com.fana06.fanapos.modeldata.CatatanKeuanganRequest
import com.fana06.fanapos.modeldata.CreateTransaksiRequest
import com.fana06.fanapos.modeldata.DataAuth
import com.fana06.fanapos.modeldata.DataCatatanKeuangan
import com.fana06.fanapos.modeldata.DataDashboard
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DataLaporanPenjualan
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.modeldata.DataTransaksi
import com.fana06.fanapos.modeldata.DataUser
import com.fana06.fanapos.modeldata.KategoriRequest
import com.fana06.fanapos.modeldata.LoginRequest
import com.fana06.fanapos.modeldata.ProdukRequest
import com.fana06.fanapos.modeldata.RefreshTokenRequest
import com.fana06.fanapos.modeldata.RegisterRequest
import com.fana06.fanapos.modeldata.UpdateStokRequest
import com.fana06.fanapos.modeldata.UpdateTransaksiRequest
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiFanaPos {

    // Autentikasi
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<DataUser>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<DataAuth>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): Response<ApiResponse<DataAuth>>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<JsonElement>>

    @GET("auth/me")
    suspend fun getProfil(): Response<ApiResponse<DataUser>>

    // Kategori
    @GET("kategori")
    suspend fun getKategori(@Query("search") search: String? = null): Response<ApiResponse<List<DataKategori>>>

    @GET("kategori/{id}")
    suspend fun getSatuKategori(@Path("id") id: Int): Response<ApiResponse<DataKategori>>

    @POST("kategori")
    suspend fun postKategori(@Body request: KategoriRequest): Response<ApiResponse<DataKategori>>

    @PUT("kategori/{id}")
    suspend fun editKategori(
        @Path("id") id: Int,
        @Body request: KategoriRequest
    ): Response<ApiResponse<DataKategori>>

    @DELETE("kategori/{id}")
    suspend fun hapusKategori(@Path("id") id: Int): Response<ApiResponse<JsonElement>>

    // Produk & Stok
    @GET("produk")
    suspend fun getProduk(
        @Query("search") search: String? = null,
        @Query("id_kategori") idKategori: Int? = null,
        @Query("stok_rendah") stokRendah: Boolean? = null
    ): Response<ApiResponse<List<DataProduk>>>

    @GET("produk/{id}")
    suspend fun getSatuProduk(@Path("id") id: Int): Response<ApiResponse<DataProduk>>

    @POST("produk")
    suspend fun postProduk(@Body request: ProdukRequest): Response<ApiResponse<DataProduk>>

    @PUT("produk/{id}")
    suspend fun editProduk(
        @Path("id") id: Int,
        @Body request: ProdukRequest
    ): Response<ApiResponse<DataProduk>>

    @PATCH("produk/{id}/stok")
    suspend fun ubahStokProduk(
        @Path("id") id: Int,
        @Body request: UpdateStokRequest
    ): Response<ApiResponse<DataProduk>>

    @DELETE("produk/{id}")
    suspend fun hapusProduk(@Path("id") id: Int): Response<ApiResponse<JsonElement>>

    // Transaksi
    @GET("transaksi")
    suspend fun getTransaksi(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<DataTransaksi>>>

    @GET("transaksi/{id}")
    suspend fun getDetailTransaksi(@Path("id") id: Int): Response<ApiResponse<DataDetailTransaksi>>

    @POST("transaksi")
    suspend fun postTransaksi(
        @Body request: CreateTransaksiRequest
    ): Response<ApiResponse<DataDetailTransaksi>>

    @PUT("transaksi/{id}")
    suspend fun editTransaksi(
        @Path("id") id: Int,
        @Body request: UpdateTransaksiRequest
    ): Response<ApiResponse<DataDetailTransaksi>>

    @DELETE("transaksi/{id}")
    suspend fun hapusTransaksi(@Path("id") id: Int): Response<ApiResponse<JsonElement>>

    // Catatan Keuangan
    @GET("keuangan")
    suspend fun getKeuangan(
        @Query("search") search: String? = null,
        @Query("jenis") jenis: String? = null
    ): Response<ApiResponse<List<DataCatatanKeuangan>>>

    @GET("keuangan/{id}")
    suspend fun getSatuKeuangan(@Path("id") id: Int): Response<ApiResponse<DataCatatanKeuangan>>

    @POST("keuangan")
    suspend fun postKeuangan(
        @Body request: CatatanKeuanganRequest
    ): Response<ApiResponse<DataCatatanKeuangan>>

    @PUT("keuangan/{id}")
    suspend fun editKeuangan(
        @Path("id") id: Int,
        @Body request: CatatanKeuanganRequest
    ): Response<ApiResponse<DataCatatanKeuangan>>

    @DELETE("keuangan/{id}")
    suspend fun hapusKeuangan(@Path("id") id: Int): Response<ApiResponse<JsonElement>>

    // Laporan & Dashboard
    @GET("laporan/dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DataDashboard>>

    @GET("laporan/penjualan")
    suspend fun getLaporanPenjualan(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<DataLaporanPenjualan>>
}
