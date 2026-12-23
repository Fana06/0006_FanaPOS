package com.fana06.fanapos.data.repository

import com.fana06.fanapos.data.model.KategoriDto
import com.fana06.fanapos.data.model.KategoriRequest
import com.fana06.fanapos.data.remote.FanaPosApiService

class KategoriRepository(private val api: FanaPosApiService) {

    suspend fun list(search: String? = null): ApiResult<List<KategoriDto>> {
        return safeApiCall { api.getKategori(search?.takeIf { it.isNotBlank() }) }
    }

    suspend fun create(namaKategori: String, deskripsi: String?): ApiResult<KategoriDto> {
        return safeApiCall {
            api.createKategori(KategoriRequest(namaKategori.trim(), deskripsi?.trim()?.takeIf { it.isNotBlank() }))
        }
    }

    suspend fun update(id: Int, namaKategori: String, deskripsi: String?): ApiResult<KategoriDto> {
        return safeApiCall {
            api.updateKategori(id, KategoriRequest(namaKategori.trim(), deskripsi?.trim()?.takeIf { it.isNotBlank() }))
        }
    }

    suspend fun delete(id: Int): ApiResult<Unit> {
        return safeUnitCall { api.deleteKategori(id) }
    }
}
