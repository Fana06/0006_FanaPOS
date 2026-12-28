package com.fana06.fanapos.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataProduk(
    @SerialName("id_produk") val idProduk: Int = 0,
    @SerialName("id_user") val idUser: Int = 0,
    @SerialName("id_kategori") val idKategori: Int = 0,
    @SerialName("nama_kategori") val namaKategori: String = "",
    @SerialName("kode_produk") val kodeProduk: String = "",
    @SerialName("nama_produk") val namaProduk: String = "",
    val harga: Double = 0.0,
    val stok: Int = 0,
    val satuan: String = "pcs",
    @SerialName("gambar_path") val gambarPath: String? = null
)

@Serializable
data class ProdukRequest(
    @SerialName("id_kategori") val idKategori: Int,
    @SerialName("kode_produk") val kodeProduk: String,
    @SerialName("nama_produk") val namaProduk: String,
    val harga: Double,
    val stok: Int,
    val satuan: String,
    @SerialName("gambar_path") val gambarPath: String? = null
)

@Serializable
data class UpdateStokRequest(
    val stok: Int? = null,
    val perubahan: Int? = null
)

data class DetailProduk(
    val idProduk: Int = 0,
    val idKategori: Int? = null,
    val kodeProduk: String = "",
    val namaProduk: String = "",
    val harga: String = "",
    val stok: String = "0",
    val satuan: String = "pcs",
    val gambarPath: String = ""
)

data class UiStateProduk(
    val detailProduk: DetailProduk = DetailProduk(),
    val isEntryValid: Boolean = false
)

fun DetailProduk.toProdukRequest(): ProdukRequest = ProdukRequest(
    idKategori = idKategori ?: 0,
    kodeProduk = kodeProduk.trim(),
    namaProduk = namaProduk.trim(),
    harga = harga.toDoubleOrNull() ?: 0.0,
    stok = stok.toIntOrNull() ?: 0,
    satuan = satuan.trim(),
    gambarPath = gambarPath.trim().takeIf { it.isNotBlank() }
)

fun DataProduk.toDetailProduk(): DetailProduk = DetailProduk(
    idProduk = idProduk,
    idKategori = idKategori,
    kodeProduk = kodeProduk,
    namaProduk = namaProduk,
    harga = if (harga % 1.0 == 0.0) harga.toLong().toString() else harga.toString(),
    stok = stok.toString(),
    satuan = satuan,
    gambarPath = gambarPath ?: ""
)

fun DataProduk.toUiStateProduk(isEntryValid: Boolean = false): UiStateProduk = UiStateProduk(
    detailProduk = this.toDetailProduk(),
    isEntryValid = isEntryValid
)
