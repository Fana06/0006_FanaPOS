package com.fana06.fanapos.repositori

import com.fana06.fanapos.apiservice.ServiceApiFanaPos
import com.fana06.fanapos.modeldata.DataDashboard
import com.fana06.fanapos.modeldata.DataLaporanPenjualan

interface RepositoryLaporan {
    suspend fun getDashboard(): HasilApi<DataDashboard>
    suspend fun getLaporanPenjualan(startDate: String? = null, endDate: String? = null): HasilApi<DataLaporanPenjualan>
}

class JaringanRepositoryLaporan(
    private val serviceApi: ServiceApiFanaPos
) : RepositoryLaporan {

    override suspend fun getDashboard(): HasilApi<DataDashboard> {
        return ApiHelper.panggilApi { serviceApi.getDashboard() }
    }

    override suspend fun getLaporanPenjualan(
        startDate: String?,
        endDate: String?
    ): HasilApi<DataLaporanPenjualan> {
        return ApiHelper.panggilApi {
            serviceApi.getLaporanPenjualan(
                startDate = startDate?.takeIf { it.isNotBlank() },
                endDate = endDate?.takeIf { it.isNotBlank() }
            )
        }
    }
}
