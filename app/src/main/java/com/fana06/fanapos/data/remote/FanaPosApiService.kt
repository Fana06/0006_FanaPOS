package com.fana06.fanapos.data.remote

import com.fana06.fanapos.data.model.ApiResponse
import com.fana06.fanapos.data.model.AuthDataDto
import com.fana06.fanapos.data.model.CatatanKeuanganDto
import com.fana06.fanapos.data.model.CatatanKeuanganRequest
import com.fana06.fanapos.data.model.CreateTransaksiRequest
import com.fana06.fanapos.data.model.DashboardDto
import com.fana06.fanapos.data.model.KategoriDto
import com.fana06.fanapos.data.model.KategoriRequest
import com.fana06.fanapos.data.model.LoginRequest
import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.data.model.ProdukRequest
import com.fana06.fanapos.data.model.RefreshTokenRequest
import com.fana06.fanapos.data.model.RegisterRequest
import com.fana06.fanapos.data.model.SalesReportDto
import com.fana06.fanapos.data.model.TransaksiDetailDto
import com.fana06.fanapos.data.model.TransaksiSummaryDto
import com.fana06.fanapos.data.model.UpdateStokRequest
import com.fana06.fanapos.data.model.UpdateTransaksiRequest
import com.fana06.fanapos.data.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface FanaPosApiService {

    // --- Auth ---
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthDataDto>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): Response<ApiResponse<AuthDataDto>>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<Unit>>

    @GET("auth/me")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    // --- Kategori ---
    @GET("kategori")
    suspend fun getKategori(@Query("search") search: String? = null): Response<ApiResponse<List<KategoriDto>>>

    @POST("kategori")
    suspend fun createKategori(@Body request: KategoriRequest): Response<ApiResponse<KategoriDto>>

    @PUT("kategori/{id}")
    suspend fun updateKategori(
        @Path("id") id: Int,
        @Body request: KategoriRequest
    ): Response<ApiResponse<KategoriDto>>

    @DELETE("kategori/{id}")
    suspend fun deleteKategori(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- Produk & Stok ---
    @GET("produk")
    suspend fun getProduk(
        @Query("search") search: String? = null,
        @Query("id_kategori") idKategori: Int? = null,
        @Query("stok_rendah") stokRendah: Boolean? = null
    ): Response<ApiResponse<List<ProdukDto>>>

    @POST("produk")
    suspend fun createProduk(@Body request: ProdukRequest): Response<ApiResponse<ProdukDto>>

    @PUT("produk/{id}")
    suspend fun updateProduk(
        @Path("id") id: Int,
        @Body request: ProdukRequest
    ): Response<ApiResponse<ProdukDto>>

    @PATCH("produk/{id}/stok")
    suspend fun updateStok(
        @Path("id") id: Int,
        @Body request: UpdateStokRequest
    ): Response<ApiResponse<ProdukDto>>

    @DELETE("produk/{id}")
    suspend fun deleteProduk(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- Transaksi ---
    @GET("transaksi")
    suspend fun getTransaksi(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("metode_bayar") metodeBayar: String? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<List<TransaksiSummaryDto>>>

    @GET("transaksi/{id}")
    suspend fun getTransaksiDetail(@Path("id") id: Int): Response<ApiResponse<TransaksiDetailDto>>

    @POST("transaksi")
    suspend fun createTransaksi(
        @Body request: CreateTransaksiRequest
    ): Response<ApiResponse<TransaksiDetailDto>>

    @PUT("transaksi/{id}")
    suspend fun updateTransaksi(
        @Path("id") id: Int,
        @Body request: UpdateTransaksiRequest
    ): Response<ApiResponse<TransaksiDetailDto>>

    @DELETE("transaksi/{id}")
    suspend fun deleteTransaksi(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- Catatan Keuangan ---
    @GET("keuangan")
    suspend fun getKeuangan(
        @Query("search") search: String? = null,
        @Query("jenis") jenis: String? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<List<CatatanKeuanganDto>>>

    @POST("keuangan")
    suspend fun createKeuangan(
        @Body request: CatatanKeuanganRequest
    ): Response<ApiResponse<CatatanKeuanganDto>>

    @PUT("keuangan/{id}")
    suspend fun updateKeuangan(
        @Path("id") id: Int,
        @Body request: CatatanKeuanganRequest
    ): Response<ApiResponse<CatatanKeuanganDto>>

    @DELETE("keuangan/{id}")
    suspend fun deleteKeuangan(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // --- Laporan & Dashboard ---
    @GET("laporan/dashboard")
    suspend fun getDashboard(): Response<ApiResponse<DashboardDto>>

    @GET("laporan/penjualan")
    suspend fun getSalesReport(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<ApiResponse<SalesReportDto>>
}
