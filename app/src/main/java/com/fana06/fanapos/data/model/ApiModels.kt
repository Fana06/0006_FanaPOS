package com.fana06.fanapos.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
    val meta: KeuanganMetaDto? = null,
    val errors: List<ValidationErrorItem>? = null
)

data class ApiErrorResponse(
    val success: Boolean = false,
    val message: String = "",
    val errors: List<ValidationErrorItem>? = null
)

data class ValidationErrorItem(
    val location: String? = null,
    val field: String? = null,
    val message: String = ""
)

// --- Auth (REQ-1, REQ-2, REQ-3) ---

data class RegisterRequest(
    @SerializedName("nama_lengkap") val namaLengkap: String,
    @SerializedName("nama_usaha") val namaUsaha: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UserDto(
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("nama_lengkap") val namaLengkap: String = "",
    @SerializedName("nama_usaha") val namaUsaha: String = "",
    val email: String = "",
    val role: String = "Pemilik UMKM",
    @SerializedName("created_at") val createdAt: String? = null
)

data class AuthDataDto(
    val user: UserDto,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("token_type") val tokenType: String = "Bearer",
    @SerializedName("expires_in") val expiresIn: String? = null
)

// --- Kategori (REQ-5) ---

data class KategoriDto(
    @SerializedName("id_kategori") val idKategori: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("nama_kategori") val namaKategori: String = "",
    val deskripsi: String? = null,
    @SerializedName("jumlah_produk") val jumlahProduk: Int = 0
)

data class KategoriRequest(
    @SerializedName("nama_kategori") val namaKategori: String,
    val deskripsi: String? = null
)

// --- Produk (REQ-4) ---

data class ProdukDto(
    @SerializedName("id_produk") val idProduk: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("id_kategori") val idKategori: Int = 0,
    @SerializedName("nama_kategori") val namaKategori: String = "",
    @SerializedName("kode_produk") val kodeProduk: String = "",
    @SerializedName("nama_produk") val namaProduk: String = "",
    val harga: Double = 0.0,
    val stok: Int = 0,
    val satuan: String = "pcs",
    @SerializedName("gambar_path") val gambarPath: String? = null
)

data class ProdukRequest(
    @SerializedName("id_kategori") val idKategori: Int,
    @SerializedName("kode_produk") val kodeProduk: String,
    @SerializedName("nama_produk") val namaProduk: String,
    val harga: Double,
    val stok: Int,
    val satuan: String,
    @SerializedName("gambar_path") val gambarPath: String? = null
)

data class UpdateStokRequest(
    val stok: Int? = null,
    val perubahan: Int? = null
)

// --- Transaksi & Detail (REQ-6, REQ-7, REQ-10) ---

data class TransaksiSummaryDto(
    @SerializedName("id_transaksi") val idTransaksi: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("kode_transaksi") val kodeTransaksi: String = "",
    val tanggal: String = "",
    @SerializedName("total_harga") val totalHarga: Double = 0.0,
    @SerializedName("metode_bayar") val metodeBayar: String = "",
    val status: String = "selesai",
    @SerializedName("jumlah_item") val jumlahItem: Int = 0,
    @SerializedName("total_qty") val totalQty: Int = 0
)

data class TransaksiItemDto(
    @SerializedName("id_detail") val idDetail: Int = 0,
    @SerializedName("id_transaksi") val idTransaksi: Int = 0,
    @SerializedName("id_produk") val idProduk: Int = 0,
    @SerializedName("kode_produk") val kodeProduk: String = "",
    @SerializedName("nama_produk") val namaProduk: String = "",
    val satuan: String = "pcs",
    val jumlah: Int = 0,
    @SerializedName("harga_satuan") val hargaSatuan: Double = 0.0,
    val subtotal: Double = 0.0
)

data class TransaksiDetailDto(
    @SerializedName("id_transaksi") val idTransaksi: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("kode_transaksi") val kodeTransaksi: String = "",
    val tanggal: String = "",
    @SerializedName("total_harga") val totalHarga: Double = 0.0,
    @SerializedName("metode_bayar") val metodeBayar: String = "",
    val status: String = "selesai",
    @SerializedName("nama_usaha") val namaUsaha: String = "",
    @SerializedName("nama_lengkap") val namaLengkap: String = "",
    @SerializedName("jumlah_bayar") val jumlahBayar: Double? = null,
    val kembalian: Double? = null,
    val items: List<TransaksiItemDto> = emptyList()
)

data class CreateTransaksiItemRequest(
    @SerializedName("id_produk") val idProduk: Int,
    val jumlah: Int
)

data class CreateTransaksiRequest(
    @SerializedName("metode_bayar") val metodeBayar: String,
    @SerializedName("jumlah_bayar") val jumlahBayar: Double? = null,
    val items: List<CreateTransaksiItemRequest>
)

data class UpdateTransaksiRequest(
    @SerializedName("metode_bayar") val metodeBayar: String? = null,
    val status: String? = null
)

// --- Catatan Keuangan (REQ-8) ---

data class CatatanKeuanganDto(
    @SerializedName("id_catatan") val idCatatan: Int = 0,
    @SerializedName("id_user") val idUser: Int = 0,
    @SerializedName("id_transaksi") val idTransaksi: Int? = null,
    @SerializedName("kode_transaksi") val kodeTransaksi: String? = null,
    val jenis: String = "pemasukan",
    val jumlah: Double = 0.0,
    val keterangan: String = "",
    val tanggal: String = ""
)

data class KeuanganMetaDto(
    @SerializedName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    @SerializedName("saldo_bersih") val saldoBersih: Double = 0.0
)

data class CatatanKeuanganRequest(
    @SerializedName("id_transaksi") val idTransaksi: Int? = null,
    val jenis: String,
    val jumlah: Double,
    val keterangan: String,
    val tanggal: String? = null
)

// --- Laporan & Dashboard (REQ-9) ---

data class LowStockProductDto(
    @SerializedName("id_produk") val idProduk: Int = 0,
    @SerializedName("kode_produk") val kodeProduk: String = "",
    @SerializedName("nama_produk") val namaProduk: String = "",
    val stok: Int = 0,
    val satuan: String = "pcs"
)

data class DashboardDto(
    @SerializedName("transaksi_hari_ini") val transaksiHariIni: Int = 0,
    @SerializedName("penjualan_hari_ini") val penjualanHariIni: Double = 0.0,
    @SerializedName("total_produk") val totalProduk: Int = 0,
    @SerializedName("jumlah_stok_menipis") val jumlahStokMenipis: Int = 0,
    @SerializedName("produk_stok_menipis") val produkStokMenipis: List<LowStockProductDto> = emptyList(),
    @SerializedName("pemasukan_bulan_ini") val pemasukanBulanIni: Double = 0.0,
    @SerializedName("pengeluaran_bulan_ini") val pengeluaranBulanIni: Double = 0.0,
    @SerializedName("laba_bulan_ini") val labaBulanIni: Double = 0.0,
    @SerializedName("transaksi_terbaru") val transaksiTerbaru: List<TransaksiSummaryDto> = emptyList()
)

data class ReportPeriodDto(
    @SerializedName("start_date") val startDate: String? = null,
    @SerializedName("end_date") val endDate: String? = null
)

data class ReportSummaryDto(
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("total_penjualan") val totalPenjualan: Double = 0.0,
    @SerializedName("rata_rata_transaksi") val rataRataTransaksi: Double = 0.0,
    @SerializedName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    @SerializedName("laba_bersih") val labaBersih: Double = 0.0
)

data class MetodeBayarReportDto(
    @SerializedName("metode_bayar") val metodeBayar: String = "",
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("total_penjualan") val totalPenjualan: Double = 0.0
)

data class PenjualanHarianDto(
    val tanggal: String = "",
    @SerializedName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerializedName("total_penjualan") val totalPenjualan: Double = 0.0
)

data class ProdukTerlarisDto(
    @SerializedName("id_produk") val idProduk: Int = 0,
    @SerializedName("kode_produk") val kodeProduk: String = "",
    @SerializedName("nama_produk") val namaProduk: String = "",
    val satuan: String = "pcs",
    @SerializedName("total_terjual") val totalTerjual: Int = 0,
    @SerializedName("total_pendapatan") val totalPendapatan: Double = 0.0
)

data class SalesReportDto(
    val periode: ReportPeriodDto = ReportPeriodDto(),
    val ringkasan: ReportSummaryDto = ReportSummaryDto(),
    @SerializedName("metode_bayar") val metodeBayar: List<MetodeBayarReportDto> = emptyList(),
    @SerializedName("penjualan_harian") val penjualanHarian: List<PenjualanHarianDto> = emptyList(),
    @SerializedName("produk_terlaris") val produkTerlaris: List<ProdukTerlarisDto> = emptyList()
)
