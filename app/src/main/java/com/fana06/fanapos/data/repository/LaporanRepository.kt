package com.fana06.fanapos.data.repository

import com.fana06.fanapos.data.model.DashboardDto
import com.fana06.fanapos.data.model.SalesReportDto
import com.fana06.fanapos.data.remote.FanaPosApiService

class LaporanRepository(private val api: FanaPosApiService) {

    suspend fun getDashboard(): ApiResult<DashboardDto> {
        return safeApiCall { api.getDashboard() }
    }

    suspend fun getSalesReport(startDate: String? = null, endDate: String? = null): ApiResult<SalesReportDto> {
        return safeApiCall {
            api.getSalesReport(
                startDate = startDate?.takeIf { it.isNotBlank() },
                endDate = endDate?.takeIf { it.isNotBlank() }
            )
        }
    }
}
