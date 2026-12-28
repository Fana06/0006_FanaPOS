package com.fana06.fanapos.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataTransaksi(
    @SerialName("id_transaksi") val idTransaksi: Int = 0,
    @SerialName("id_user") val idUser: Int = 0,
    @SerialName("kode_transaksi") val kodeTransaksi: String = "",
    val tanggal: String = "",
    @SerialName("total_harga") val totalHarga: Double = 0.0,
    @SerialName("metode_bayar") val metodeBayar: String = "",
    val status: String = "selesai",
    @SerialName("jumlah_item") val jumlahItem: Int = 0,
    @SerialName("total_qty") val totalQty: Int = 0
)

@Serializable
data class DataItemTransaksi(
    @SerialName("id_detail") val idDetail: Int = 0,
    @SerialName("id_transaksi") val idTransaksi: Int = 0,
    @SerialName("id_produk") val idProduk: Int = 0,
    @SerialName("kode_produk") val kodeProduk: String = "",
    @SerialName("nama_produk") val namaProduk: String = "",
    val satuan: String = "pcs",
    val jumlah: Int = 0,
    @SerialName("harga_satuan") val hargaSatuan: Double = 0.0,
    val subtotal: Double = 0.0
)

@Serializable
data class DataDetailTransaksi(
    @SerialName("id_transaksi") val idTransaksi: Int = 0,
    @SerialName("id_user") val idUser: Int = 0,
    @SerialName("kode_transaksi") val kodeTransaksi: String = "",
    val tanggal: String = "",
    @SerialName("total_harga") val totalHarga: Double = 0.0,
    @SerialName("metode_bayar") val metodeBayar: String = "",
    val status: String = "selesai",
    @SerialName("nama_usaha") val namaUsaha: String = "",
    @SerialName("nama_lengkap") val namaLengkap: String = "",
    @SerialName("jumlah_bayar") val jumlahBayar: Double? = null,
    val kembalian: Double? = null,
    val items: List<DataItemTransaksi> = emptyList()
)

@Serializable
data class CreateTransaksiItemRequest(
    @SerialName("id_produk") val idProduk: Int,
    val jumlah: Int
)

@Serializable
data class CreateTransaksiRequest(
    @SerialName("metode_bayar") val metodeBayar: String,
    @SerialName("jumlah_bayar") val jumlahBayar: Double? = null,
    val items: List<CreateTransaksiItemRequest>
)

@Serializable
data class UpdateTransaksiRequest(
    @SerialName("metode_bayar") val metodeBayar: String? = null,
    val status: String? = null
)

data class ItemKeranjang(
    val produk: DataProduk,
    val jumlah: Int
) {
    val subtotal: Double get() = produk.harga * jumlah
}
