package com.fana06.fanapos.repositori

import com.fana06.fanapos.apiservice.ServiceApiFanaPos
import com.fana06.fanapos.modeldata.CreateTransaksiRequest
import com.fana06.fanapos.modeldata.DataDetailTransaksi
import com.fana06.fanapos.modeldata.DataTransaksi
import com.fana06.fanapos.modeldata.UpdateTransaksiRequest

interface RepositoryTransaksi {
    suspend fun getTransaksi(search: String? = null, status: String? = null): HasilApi<List<DataTransaksi>>
    suspend fun getDetailTransaksi(id: Int): HasilApi<DataDetailTransaksi>
    suspend fun postTransaksi(request: CreateTransaksiRequest): HasilApi<DataDetailTransaksi>
    suspend fun editTransaksi(id: Int, metodeBayar: String? = null, status: String? = null): HasilApi<DataDetailTransaksi>
    suspend fun hapusTransaksi(id: Int): HasilApi<Unit>
}

class JaringanRepositoryTransaksi(
    private val serviceApi: ServiceApiFanaPos
) : RepositoryTransaksi {

    override suspend fun getTransaksi(search: String?, status: String?): HasilApi<List<DataTransaksi>> {
        return ApiHelper.panggilApi {
            serviceApi.getTransaksi(
                search = search?.takeIf { it.isNotBlank() },
                status = status?.takeIf { it.isNotBlank() }
            )
        }
    }

    override suspend fun getDetailTransaksi(id: Int): HasilApi<DataDetailTransaksi> {
        return ApiHelper.panggilApi { serviceApi.getDetailTransaksi(id) }
    }

    override suspend fun postTransaksi(request: CreateTransaksiRequest): HasilApi<DataDetailTransaksi> {
        return ApiHelper.panggilApi { serviceApi.postTransaksi(request) }
    }

    override suspend fun editTransaksi(id: Int, metodeBayar: String?, status: String?): HasilApi<DataDetailTransaksi> {
        return ApiHelper.panggilApi {
            serviceApi.editTransaksi(id, UpdateTransaksiRequest(metodeBayar, status))
        }
    }

    override suspend fun hapusTransaksi(id: Int): HasilApi<Unit> {
        return when (val res = ApiHelper.panggilApiPenuh { serviceApi.hapusTransaksi(id) }) {
            is HasilApi.Sukses -> HasilApi.Sukses(Unit, res.pesan)
            is HasilApi.Gagal -> res
        }
    }
}
