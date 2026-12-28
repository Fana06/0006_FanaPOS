package com.fana06.fanapos.fake

import com.fana06.fanapos.modeldata.CatatanKeuanganRequest
import com.fana06.fanapos.modeldata.CreateTransaksiRequest
import com.fana06.fanapos.modeldata.DataCatatanKeuangan
import com.fana06.fanapos.modeldata.DataDashboard
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.modeldata.DataItemTransaksi
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.DataLaporanPenjualan
import com.fana06.fanapos.modeldata.DataMetaKeuangan
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.modeldata.DataTransaksi
import com.fana06.fanapos.modeldata.KategoriRequest
import com.fana06.fanapos.modeldata.ProdukRequest
import com.fana06.fanapos.repositori.DataDaftarKeuangan
import com.fana06.fanapos.repositori.HasilApi
import com.fana06.fanapos.repositori.RepositoryKategori
import com.fana06.fanapos.repositori.RepositoryKeuangan
import com.fana06.fanapos.repositori.RepositoryLaporan
import com.fana06.fanapos.repositori.RepositoryProduk
import com.fana06.fanapos.repositori.RepositoryTransaksi

class FakeRepositoryKategori(
    var items: MutableList<DataKategori> = mutableListOf(
        DataKategori(idKategori = 1, idUser = 1, namaKategori = "Makanan", jumlahProduk = 2),
        DataKategori(idKategori = 2, idUser = 1, namaKategori = "Minuman", jumlahProduk = 1)
    ),
    var shouldFail: Boolean = false
) : RepositoryKategori {

    override suspend fun getKategori(search: String?): HasilApi<List<DataKategori>> {
        if (shouldFail) return HasilApi.Gagal("Gagal memuat kategori")
        val filtered = if (search.isNullOrBlank()) items else items.filter {
            it.namaKategori.contains(search, ignoreCase = true)
        }
        return HasilApi.Sukses(filtered.toList())
    }

    override suspend fun getSatuKategori(id: Int): HasilApi<DataKategori> {
        val found = items.find { it.idKategori == id }
            ?: return HasilApi.Gagal("Kategori tidak ditemukan")
        return HasilApi.Sukses(found)
    }

    override suspend fun postKategori(request: KategoriRequest): HasilApi<DataKategori> {
        if (shouldFail) return HasilApi.Gagal("Gagal tambah kategori")
        val nextId = (items.maxOfOrNull { it.idKategori } ?: 0) + 1
        val created = DataKategori(idKategori = nextId, idUser = 1, namaKategori = request.namaKategori, deskripsi = request.deskripsi)
        items.add(created)
        return HasilApi.Sukses(created)
    }

    override suspend fun editKategori(id: Int, request: KategoriRequest): HasilApi<DataKategori> {
        val idx = items.indexOfFirst { it.idKategori == id }
        if (idx < 0) return HasilApi.Gagal("Kategori tidak ditemukan")
        val updated = items[idx].copy(namaKategori = request.namaKategori, deskripsi = request.deskripsi)
        items[idx] = updated
        return HasilApi.Sukses(updated)
    }

    override suspend fun hapusKategori(id: Int): HasilApi<Unit> {
        items.removeAll { it.idKategori == id }
        return HasilApi.Sukses(Unit)
    }
}

class FakeRepositoryProduk(
    var items: MutableList<DataProduk> = mutableListOf(
        DataProduk(
            idProduk = 1,
            idUser = 1,
            idKategori = 1,
            namaKategori = "Makanan",
            kodeProduk = "MKN-01",
            namaProduk = "Nasi Goreng",
            harga = 15000.0,
            stok = 10,
            satuan = "porsi"
        ),
        DataProduk(
            idProduk = 2,
            idUser = 1,
            idKategori = 2,
            namaKategori = "Minuman",
            kodeProduk = "MNM-01",
            namaProduk = "Es Teh Manis",
            harga = 5000.0,
            stok = 2,
            satuan = "gelas"
        )
    ),
    var shouldFail: Boolean = false
) : RepositoryProduk {

    override suspend fun getProduk(
        search: String?,
        idKategori: Int?,
        stokRendah: Boolean?
    ): HasilApi<List<DataProduk>> {
        if (shouldFail) return HasilApi.Gagal("Gagal memuat produk")
        val filtered = items.filter { p ->
            val matchSearch = search.isNullOrBlank() ||
                p.namaProduk.contains(search, ignoreCase = true) ||
                p.kodeProduk.contains(search, ignoreCase = true)
            val matchKat = idKategori == null || p.idKategori == idKategori
            val matchStok = stokRendah != true || p.stok <= 5
            matchSearch && matchKat && matchStok
        }
        return HasilApi.Sukses(filtered)
    }

    override suspend fun getSatuProduk(id: Int): HasilApi<DataProduk> {
        if (shouldFail) return HasilApi.Gagal("Gagal memuat detail")
        val found = items.find { it.idProduk == id }
            ?: return HasilApi.Gagal("Produk tidak ditemukan")
        return HasilApi.Sukses(found)
    }

    override suspend fun postProduk(request: ProdukRequest): HasilApi<DataProduk> {
        if (shouldFail) return HasilApi.Gagal("Gagal menyimpan produk")
        val nextId = (items.maxOfOrNull { it.idProduk } ?: 0) + 1
        val created = DataProduk(
            idProduk = nextId,
            idUser = 1,
            idKategori = request.idKategori,
            kodeProduk = request.kodeProduk,
            namaProduk = request.namaProduk,
            harga = request.harga,
            stok = request.stok,
            satuan = request.satuan,
            gambarPath = request.gambarPath
        )
        items.add(created)
        return HasilApi.Sukses(created)
    }

    override suspend fun editProduk(id: Int, request: ProdukRequest): HasilApi<DataProduk> {
        val idx = items.indexOfFirst { it.idProduk == id }
        if (idx < 0) return HasilApi.Gagal("Produk tidak ditemukan")
        val updated = items[idx].copy(
            idKategori = request.idKategori,
            kodeProduk = request.kodeProduk,
            namaProduk = request.namaProduk,
            harga = request.harga,
            stok = request.stok,
            satuan = request.satuan,
            gambarPath = request.gambarPath
        )
        items[idx] = updated
        return HasilApi.Sukses(updated)
    }

    override suspend fun ubahStokProduk(id: Int, stok: Int): HasilApi<DataProduk> {
        if (shouldFail) return HasilApi.Gagal("Gagal mengubah stok")
        val idx = items.indexOfFirst { it.idProduk == id }
        if (idx < 0) return HasilApi.Gagal("Produk tidak ditemukan")
        val updated = items[idx].copy(stok = stok)
        items[idx] = updated
        return HasilApi.Sukses(updated)
    }

    override suspend fun hapusProduk(id: Int): HasilApi<Unit> {
        if (shouldFail) return HasilApi.Gagal("Gagal menghapus produk")
        items.removeAll { it.idProduk == id }
        return HasilApi.Sukses(Unit)
    }
}

class FakeRepositoryTransaksi(
    private val produkRepo: FakeRepositoryProduk = FakeRepositoryProduk(),
    var shouldFail: Boolean = false
) : RepositoryTransaksi {

    val detailList = mutableListOf<DataDetailTransaksi>()

    override suspend fun getTransaksi(search: String?, status: String?): HasilApi<List<DataTransaksi>> {
        if (shouldFail) return HasilApi.Gagal("Gagal memuat riwayat")
        val list = detailList.filter { d ->
            val matchSearch = search.isNullOrBlank() || d.kodeTransaksi.contains(search, ignoreCase = true)
            val matchStatus = status.isNullOrBlank() || d.status == status
            matchSearch && matchStatus
        }.map { d ->
            DataTransaksi(
                idTransaksi = d.idTransaksi,
                idUser = d.idUser,
                kodeTransaksi = d.kodeTransaksi,
                tanggal = d.tanggal,
                totalHarga = d.totalHarga,
                metodeBayar = d.metodeBayar,
                status = d.status,
                jumlahItem = d.items.size,
                totalQty = d.items.sumOf { it.jumlah }
            )
        }
        return HasilApi.Sukses(list)
    }

    override suspend fun getDetailTransaksi(id: Int): HasilApi<DataDetailTransaksi> {
        val found = detailList.find { it.idTransaksi == id }
            ?: return HasilApi.Gagal("Transaksi tidak ditemukan")
        return HasilApi.Sukses(found)
    }

    override suspend fun postTransaksi(request: CreateTransaksiRequest): HasilApi<DataDetailTransaksi> {
        if (shouldFail) return HasilApi.Gagal("Gagal memproses transaksi")
        val items = request.items.mapIndexed { idx, reqItem ->
            val prod = produkRepo.items.find { it.idProduk == reqItem.idProduk }
                ?: return HasilApi.Gagal("Produk tidak ditemukan")
            val pIdx = produkRepo.items.indexOfFirst { it.idProduk == reqItem.idProduk }
            produkRepo.items[pIdx] = prod.copy(stok = (prod.stok - reqItem.jumlah).coerceAtLeast(0))
            DataItemTransaksi(
                idDetail = idx + 1,
                idTransaksi = detailList.size + 1,
                idProduk = prod.idProduk,
                kodeProduk = prod.kodeProduk,
                namaProduk = prod.namaProduk,
                satuan = prod.satuan,
                jumlah = reqItem.jumlah,
                hargaSatuan = prod.harga,
                subtotal = prod.harga * reqItem.jumlah
            )
        }
        val total = items.sumOf { it.subtotal }
        val bayar = request.jumlahBayar
        val kembalian = bayar?.let { (it - total).coerceAtLeast(0.0) }
        val trx = DataDetailTransaksi(
            idTransaksi = detailList.size + 1,
            idUser = 1,
            kodeTransaksi = "TRX-00${detailList.size + 1}",
            tanggal = "2026-12-28T10:00:00",
            totalHarga = total,
            metodeBayar = request.metodeBayar,
            status = "selesai",
            namaUsaha = "Warung Fana",
            namaLengkap = "Budi",
            jumlahBayar = bayar,
            kembalian = kembalian,
            items = items
        )
        detailList.add(trx)
        return HasilApi.Sukses(trx)
    }

    override suspend fun editTransaksi(id: Int, metodeBayar: String?, status: String?): HasilApi<DataDetailTransaksi> {
        val idx = detailList.indexOfFirst { it.idTransaksi == id }
        if (idx < 0) return HasilApi.Gagal("Transaksi tidak ditemukan")
        val updated = detailList[idx].copy(
            metodeBayar = metodeBayar ?: detailList[idx].metodeBayar,
            status = status ?: detailList[idx].status
        )
        detailList[idx] = updated
        return HasilApi.Sukses(updated)
    }

    override suspend fun hapusTransaksi(id: Int): HasilApi<Unit> {
        detailList.removeAll { it.idTransaksi == id }
        return HasilApi.Sukses(Unit)
    }
}

class FakeRepositoryKeuangan : RepositoryKeuangan {
    val items = mutableListOf<DataCatatanKeuangan>()

    override suspend fun getKeuangan(search: String?, jenis: String?): HasilApi<DataDaftarKeuangan> {
        val filtered = items.filter { c ->
            (search.isNullOrBlank() || c.keterangan.contains(search, ignoreCase = true)) &&
                (jenis.isNullOrBlank() || c.jenis == jenis)
        }
        val masuk = filtered.filter { it.jenis == "pemasukan" }.sumOf { it.jumlah }
        val keluar = filtered.filter { it.jenis == "pengeluaran" }.sumOf { it.jumlah }
        return HasilApi.Sukses(
            DataDaftarKeuangan(
                records = filtered,
                meta = DataMetaKeuangan(masuk, keluar, masuk - keluar)
            )
        )
    }

    override suspend fun getSatuKeuangan(id: Int): HasilApi<DataCatatanKeuangan> {
        val found = items.find { it.idCatatan == id } ?: return HasilApi.Gagal("Catatan tidak ditemukan")
        return HasilApi.Sukses(found)
    }

    override suspend fun postKeuangan(request: CatatanKeuanganRequest): HasilApi<DataCatatanKeuangan> {
        val created = DataCatatanKeuangan(
            idCatatan = items.size + 1,
            idUser = 1,
            idTransaksi = request.idTransaksi,
            jenis = request.jenis,
            jumlah = request.jumlah,
            keterangan = request.keterangan,
            tanggal = request.tanggal ?: "2026-12-28"
        )
        items.add(created)
        return HasilApi.Sukses(created)
    }

    override suspend fun editKeuangan(id: Int, request: CatatanKeuanganRequest): HasilApi<DataCatatanKeuangan> {
        val idx = items.indexOfFirst { it.idCatatan == id }
        if (idx < 0) return HasilApi.Gagal("Catatan tidak ditemukan")
        val updated = items[idx].copy(
            jenis = request.jenis,
            jumlah = request.jumlah,
            keterangan = request.keterangan,
            tanggal = request.tanggal ?: items[idx].tanggal
        )
        items[idx] = updated
        return HasilApi.Sukses(updated)
    }

    override suspend fun hapusKeuangan(id: Int): HasilApi<Unit> {
        items.removeAll { it.idCatatan == id }
        return HasilApi.Sukses(Unit)
    }
}

class FakeRepositoryLaporan(
    var dashboardData: DataDashboard = DataDashboard(
        transaksiHariIni = 5,
        penjualanHariIni = 125000.0,
        totalProduk = 12,
        jumlahStokMenipis = 1,
        pemasukanBulanIni = 1500000.0,
        pengeluaranBulanIni = 400000.0,
        labaBulanIni = 1100000.0
    ),
    var shouldFail: Boolean = false
) : RepositoryLaporan {

    override suspend fun getDashboard(): HasilApi<DataDashboard> {
        return if (shouldFail) HasilApi.Gagal("Gagal memuat ringkasan") else HasilApi.Sukses(dashboardData)
    }

    override suspend fun getLaporanPenjualan(startDate: String?, endDate: String?): HasilApi<DataLaporanPenjualan> {
        return if (shouldFail) HasilApi.Gagal("Gagal memuat laporan") else HasilApi.Sukses(DataLaporanPenjualan())
    }
}
