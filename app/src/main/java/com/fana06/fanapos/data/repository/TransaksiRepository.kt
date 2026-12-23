package com.fana06.fanapos.data.repository

import com.fana06.fanapos.data.model.CreateTransaksiRequest
import com.fana06.fanapos.data.model.TransaksiDetailDto
import com.fana06.fanapos.data.model.TransaksiSummaryDto
import com.fana06.fanapos.data.model.UpdateTransaksiRequest
import com.fana06.fanapos.data.remote.FanaPosApiService

class TransaksiRepository(private val api: FanaPosApiService) {

    suspend fun list(
        search: String? = null,
        status: String? = null,
        metodeBayar: String? = null,
        startDate: String? = null,
        endDate: String? = null
    ): ApiResult<List<TransaksiSummaryDto>> {
        return safeApiCall {
            api.getTransaksi(
                search = search?.takeIf { it.isNotBlank() },
                status = status?.takeIf { it.isNotBlank() },
                metodeBayar = metodeBayar?.takeIf { it.isNotBlank() },
                startDate = startDate?.takeIf { it.isNotBlank() },
                endDate = endDate?.takeIf { it.isNotBlank() }
            )
        }
    }

    suspend fun getDetail(id: Int): ApiResult<TransaksiDetailDto> {
        return safeApiCall { api.getTransaksiDetail(id) }
    }

    suspend fun create(request: CreateTransaksiRequest): ApiResult<TransaksiDetailDto> {
        return safeApiCall { api.createTransaksi(request) }
    }

    suspend fun update(id: Int, metodeBayar: String? = null, status: String? = null): ApiResult<TransaksiDetailDto> {
        return safeApiCall { api.updateTransaksi(id, UpdateTransaksiRequest(metodeBayar, status)) }
    }

    suspend fun delete(id: Int): ApiResult<Unit> {
        return safeUnitCall { api.deleteTransaksi(id) }
    }
}
