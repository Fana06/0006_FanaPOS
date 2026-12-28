package com.fana06.fanapos.view.route

import com.fana06.fanapos.R

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.title_login
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.title_register
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = R.string.title_home
}

object DestinasiKasir : DestinasiNavigasi {
    override val route = "kasir"
    override val titleRes = R.string.title_kasir
}

object DestinasiProduk : DestinasiNavigasi {
    override val route = "produk"
    override val titleRes = R.string.title_produk
}

object DestinasiEntryProduk : DestinasiNavigasi {
    override val route = "entry_produk"
    override val titleRes = R.string.title_entry_produk
}

object DestinasiDetailProduk : DestinasiNavigasi {
    override val route = "detail_produk"
    override val titleRes = R.string.title_detail_produk
    const val itemIdArg = "idProduk"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object DestinasiEditProduk : DestinasiNavigasi {
    override val route = "edit_produk"
    override val titleRes = R.string.title_edit_produk
    const val itemIdArg = "idProduk"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object DestinasiKategori : DestinasiNavigasi {
    override val route = "kategori"
    override val titleRes = R.string.title_kategori
}

object DestinasiKeuangan : DestinasiNavigasi {
    override val route = "keuangan"
    override val titleRes = R.string.title_keuangan
}

object DestinasiEntryKeuangan : DestinasiNavigasi {
    override val route = "entry_keuangan"
    override val titleRes = R.string.title_entry_keuangan
}

object DestinasiEditKeuangan : DestinasiNavigasi {
    override val route = "edit_keuangan"
    override val titleRes = R.string.title_edit_keuangan
    const val itemIdArg = "idCatatan"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object DestinasiRiwayat : DestinasiNavigasi {
    override val route = "riwayat"
    override val titleRes = R.string.title_riwayat
}

object DestinasiDetailTransaksi : DestinasiNavigasi {
    override val route = "detail_transaksi"
    override val titleRes = R.string.title_detail_transaksi
    const val itemIdArg = "idTransaksi"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object DestinasiLaporan : DestinasiNavigasi {
    override val route = "laporan"
    override val titleRes = R.string.title_laporan
}
