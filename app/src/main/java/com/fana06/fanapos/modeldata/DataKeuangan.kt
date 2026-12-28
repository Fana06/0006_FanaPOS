package com.fana06.fanapos.modeldata

import com.fana06.fanapos.utils.Formatters
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataCatatanKeuangan(
    @SerialName("id_catatan") val idCatatan: Int = 0,
    @SerialName("id_user") val idUser: Int = 0,
    @SerialName("id_transaksi") val idTransaksi: Int? = null,
    @SerialName("kode_transaksi") val kodeTransaksi: String? = null,
    val jenis: String = "pemasukan",
    val jumlah: Double = 0.0,
    val keterangan: String = "",
    val tanggal: String = ""
)

@Serializable
data class DataMetaKeuangan(
    @SerialName("total_pemasukan") val totalPemasukan: Double = 0.0,
    @SerialName("total_pengeluaran") val totalPengeluaran: Double = 0.0,
    @SerialName("saldo_bersih") val saldoBersih: Double = 0.0
)

@Serializable
data class CatatanKeuanganRequest(
    @SerialName("id_transaksi") val idTransaksi: Int? = null,
    val jenis: String,
    val jumlah: Double,
    val keterangan: String,
    val tanggal: String? = null
)

data class DetailKeuangan(
    val idCatatan: Int = 0,
    val jenis: String = "pengeluaran",
    val jumlah: String = "",
    val keterangan: String = "",
    val tanggal: String = Formatters.todayIsoDate()
)

data class UiStateKeuangan(
    val detailKeuangan: DetailKeuangan = DetailKeuangan(),
    val isEntryValid: Boolean = false
)

fun DetailKeuangan.toCatatanRequest(): CatatanKeuanganRequest = CatatanKeuanganRequest(
    jenis = jenis,
    jumlah = jumlah.toDoubleOrNull() ?: 0.0,
    keterangan = keterangan.trim(),
    tanggal = tanggal.trim().takeIf { it.isNotBlank() }
)

fun DataCatatanKeuangan.toDetailKeuangan(): DetailKeuangan = DetailKeuangan(
    idCatatan = idCatatan,
    jenis = jenis,
    jumlah = if (jumlah % 1.0 == 0.0) jumlah.toLong().toString() else jumlah.toString(),
    keterangan = keterangan,
    tanggal = tanggal
)

fun DataCatatanKeuangan.toUiStateKeuangan(isEntryValid: Boolean = false): UiStateKeuangan = UiStateKeuangan(
    detailKeuangan = this.toDetailKeuangan(),
    isEntryValid = isEntryValid
)
