package com.fana06.fanapos.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataKategori(
    @SerialName("id_kategori") val idKategori: Int = 0,
    @SerialName("id_user") val idUser: Int = 0,
    @SerialName("nama_kategori") val namaKategori: String = "",
    val deskripsi: String? = null,
    @SerialName("jumlah_produk") val jumlahProduk: Int = 0
)

@Serializable
data class KategoriRequest(
    @SerialName("nama_kategori") val namaKategori: String,
    val deskripsi: String? = null
)

data class DetailKategori(
    val idKategori: Int = 0,
    val namaKategori: String = "",
    val deskripsi: String = ""
)

data class UiStateKategori(
    val detailKategori: DetailKategori = DetailKategori(),
    val isEntryValid: Boolean = false
)

fun DetailKategori.toKategoriRequest(): KategoriRequest = KategoriRequest(
    namaKategori = namaKategori.trim(),
    deskripsi = deskripsi.trim().takeIf { it.isNotBlank() }
)

fun DataKategori.toDetailKategori(): DetailKategori = DetailKategori(
    idKategori = idKategori,
    namaKategori = namaKategori,
    deskripsi = deskripsi ?: ""
)

fun DataKategori.toUiStateKategori(isEntryValid: Boolean = false): UiStateKategori = UiStateKategori(
    detailKategori = this.toDetailKategori(),
    isEntryValid = isEntryValid
)
