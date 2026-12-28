package com.fana06.fanapos.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataProdukStokMenipis(
    @SerialName("id_produk") val idProduk: Int = 0,
    @SerialName("kode_produk") val kodeProduk: String = "",
    @SerialName("nama_produk") val namaProduk: String = "",
    val stok: Int = 0,
    val satuan: String = "pcs"
)

@Serializable
data class DataDashboard(
    @SerialName("transaksi_hari_ini") val transaksiHariIni: Int = 0,
    @SerialName("penjualan_hari_ini") val penjualanHariIni: Double = 0.0,
    @SerialName("total_produk") val totalProduk: Int = 0,
    @SerialName("jumlah_stok_menipis") val jumlahStokMenipis: Int = 0,
    @SerialName("produk_stok_menipis") val produkStokMenipis: List<DataProdukStokMenipis> = emptyList(),
    @SerialName("pemasukan_bulan_ini") val pemasukanBulanIni: Double = 0.0,
    @SerialName("pengeluaran_bulan_ini") val pengeluaranBulanIni: Double = 0.0,
    @SerialName("laba_bulan_ini") val labaBulanIni: Double = 0.0,
    @SerialName("transaksi_terbaru") val transaksiTerbaru: List<DataTransaksi> = emptyList()
)

@Serializable
data class DataPeriodeLaporan(
    @SerialName("start_date") val startDate: String? = null,
    @SerialName("end_date") val endDate: String? = null
)

@Serializable
data class DataRingkasanLaporan(
    @SerialName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerialName("total_penjualan") val totalPenjualan: Double = 0.0,
    @SerialName("rata_rata_transaksi") val rataRataTransaksi: Double = 0.0,
    @SerialName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerialName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    @SerialName("laba_bersih") val labaBersih: Double = 0.0
)

@Serializable
data class DataMetodeBayarLaporan(
    @SerialName("metode_bayar") val metodeBayar: String = "",
    @SerialName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerialName("total_penjualan") val totalPenjualan: Double = 0.0
)

@Serializable
data class DataPenjualanHarian(
    val tanggal: String = "",
    @SerialName("jumlah_transaksi") val jumlahTransaksi: Int = 0,
    @SerialName("total_penjualan") val totalPenjualan: Double = 0.0
)

@Serializable
data class DataProdukTerlaris(
    @SerialName("id_produk") val idProduk: Int = 0,
    @SerialName("kode_produk") val kodeProduk: String = "",
    @SerialName("nama_produk") val namaProduk: String = "",
    val satuan: String = "pcs",
    @SerialName("total_terjual") val totalTerjual: Int = 0,
    @SerialName("total_pendapatan") val totalPendapatan: Double = 0.0
)

@Serializable
data class DataLaporanPenjualan(
    val periode: DataPeriodeLaporan = DataPeriodeLaporan(),
    val ringkasan: DataRingkasanLaporan = DataRingkasanLaporan(),
    @SerialName("metode_bayar") val metodeBayar: List<DataMetodeBayarLaporan> = emptyList(),
    @SerialName("penjualan_harian") val penjualanHarian: List<DataPenjualanHarian> = emptyList(),
    @SerialName("produk_terlaris") val produkTerlaris: List<DataProdukTerlaris> = emptyList()
)
