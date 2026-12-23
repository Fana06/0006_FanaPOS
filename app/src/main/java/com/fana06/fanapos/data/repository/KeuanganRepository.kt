package com.fana06.fanapos.data.repository

import com.fana06.fanapos.data.model.CatatanKeuanganDto
import com.fana06.fanapos.data.model.CatatanKeuanganRequest
import com.fana06.fanapos.data.model.KeuanganMetaDto
import com.fana06.fanapos.data.remote.FanaPosApiService

data class KeuanganListData(
    val records: List<CatatanKeuanganDto>,
    val meta: KeuanganMetaDto
)

class KeuanganRepository(private val api: FanaPosApiService) {

    suspend fun list(
        search: String? = null,
        jenis: String? = null,
        startDate: String? = null,
        endDate: String? = null
    ): ApiResult<KeuanganListData> {
        val result = safeRawResponseCall {
            api.getKeuangan(
                search = search?.takeIf { it.isNotBlank() },
                jenis = jenis?.takeIf { it.isNotBlank() },
                startDate = startDate?.takeIf { it.isNotBlank() },
                endDate = endDate?.takeIf { it.isNotBlank() }
            )
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(
                data = KeuanganListData(
                    records = result.data.data ?: emptyList(),
                    meta = result.data.meta ?: KeuanganMetaDto()
                ),
                message = result.message
            )
            is ApiResult.Error -> result
        }
    }

    suspend fun create(request: CatatanKeuanganRequest): ApiResult<CatatanKeuanganDto> {
        return safeApiCall { api.createKeuangan(request) }
    }

    suspend fun update(id: Int, request: CatatanKeuanganRequest): ApiResult<CatatanKeuanganDto> {
        return safeApiCall { api.updateKeuangan(id, request) }
    }

    suspend fun delete(id: Int): ApiResult<Unit> {
        return safeUnitCall { api.deleteKeuangan(id) }
    }
}
