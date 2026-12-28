package com.fana06.fanapos.repositori

import com.fana06.fanapos.apiservice.ServiceApiFanaPos
import com.fana06.fanapos.modeldata.DataKategori
import com.fana06.fanapos.modeldata.KategoriRequest

interface RepositoryKategori {
    suspend fun getKategori(search: String? = null): HasilApi<List<DataKategori>>
    suspend fun getSatuKategori(id: Int): HasilApi<DataKategori>
    suspend fun postKategori(request: KategoriRequest): HasilApi<DataKategori>
    suspend fun editKategori(id: Int, request: KategoriRequest): HasilApi<DataKategori>
    suspend fun hapusKategori(id: Int): HasilApi<Unit>
}

class JaringanRepositoryKategori(
    private val serviceApi: ServiceApiFanaPos
) : RepositoryKategori {

    override suspend fun getKategori(search: String?): HasilApi<List<DataKategori>> {
        return ApiHelper.panggilApi { serviceApi.getKategori(search?.takeIf { it.isNotBlank() }) }
    }

    override suspend fun getSatuKategori(id: Int): HasilApi<DataKategori> {
        return ApiHelper.panggilApi { serviceApi.getSatuKategori(id) }
    }

    override suspend fun postKategori(request: KategoriRequest): HasilApi<DataKategori> {
        return ApiHelper.panggilApi { serviceApi.postKategori(request) }
    }

    override suspend fun editKategori(id: Int, request: KategoriRequest): HasilApi<DataKategori> {
        return ApiHelper.panggilApi { serviceApi.editKategori(id, request) }
    }

    override suspend fun hapusKategori(id: Int): HasilApi<Unit> {
        return when (val res = ApiHelper.panggilApiPenuh { serviceApi.hapusKategori(id) }) {
            is HasilApi.Sukses -> HasilApi.Sukses(Unit, res.pesan)
            is HasilApi.Gagal -> res
        }
    }
}
