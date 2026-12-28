package com.fana06.fanapos.repositori

import com.fana06.fanapos.apiservice.ServiceApiFanaPos
import com.fana06.fanapos.modeldata.CatatanKeuanganRequest
import com.fana06.fanapos.modeldata.DataCatatanKeuangan
import com.fana06.fanapos.modeldata.DataMetaKeuangan

data class DataDaftarKeuangan(
    val records: List<DataCatatanKeuangan>,
    val meta: DataMetaKeuangan
)

interface RepositoryKeuangan {
    suspend fun getKeuangan(search: String? = null, jenis: String? = null): HasilApi<DataDaftarKeuangan>
    suspend fun getSatuKeuangan(id: Int): HasilApi<DataCatatanKeuangan>
    suspend fun postKeuangan(request: CatatanKeuanganRequest): HasilApi<DataCatatanKeuangan>
    suspend fun editKeuangan(id: Int, request: CatatanKeuanganRequest): HasilApi<DataCatatanKeuangan>
    suspend fun hapusKeuangan(id: Int): HasilApi<Unit>
}

class JaringanRepositoryKeuangan(
    private val serviceApi: ServiceApiFanaPos
) : RepositoryKeuangan {

    override suspend fun getKeuangan(search: String?, jenis: String?): HasilApi<DataDaftarKeuangan> {
        val hasil = ApiHelper.panggilApiPenuh {
            serviceApi.getKeuangan(
                search = search?.takeIf { it.isNotBlank() },
                jenis = jenis?.takeIf { it.isNotBlank() }
            )
        }
        return when (hasil) {
            is HasilApi.Sukses -> HasilApi.Sukses(
                data = DataDaftarKeuangan(
                    records = hasil.data.data ?: emptyList(),
                    meta = hasil.data.meta ?: DataMetaKeuangan()
                ),
                pesan = hasil.pesan
            )
            is HasilApi.Gagal -> hasil
        }
    }

    override suspend fun getSatuKeuangan(id: Int): HasilApi<DataCatatanKeuangan> {
        return ApiHelper.panggilApi { serviceApi.getSatuKeuangan(id) }
    }

    override suspend fun postKeuangan(request: CatatanKeuanganRequest): HasilApi<DataCatatanKeuangan> {
        return ApiHelper.panggilApi { serviceApi.postKeuangan(request) }
    }

    override suspend fun editKeuangan(id: Int, request: CatatanKeuanganRequest): HasilApi<DataCatatanKeuangan> {
        return ApiHelper.panggilApi { serviceApi.editKeuangan(id, request) }
    }

    override suspend fun hapusKeuangan(id: Int): HasilApi<Unit> {
        return when (val res = ApiHelper.panggilApiPenuh { serviceApi.hapusKeuangan(id) }) {
            is HasilApi.Sukses -> HasilApi.Sukses(Unit, res.pesan)
            is HasilApi.Gagal -> res
        }
    }
}
