package com.fana06.fanapos.repositori

import com.fana06.fanapos.apiservice.ServiceApiFanaPos
import com.fana06.fanapos.modeldata.DataProduk
import com.fana06.fanapos.modeldata.ProdukRequest
import com.fana06.fanapos.modeldata.UpdateStokRequest

interface RepositoryProduk {
    suspend fun getProduk(
        search: String? = null,
        idKategori: Int? = null,
        stokRendah: Boolean? = null
    ): HasilApi<List<DataProduk>>

    suspend fun getSatuProduk(id: Int): HasilApi<DataProduk>
    suspend fun postProduk(request: ProdukRequest): HasilApi<DataProduk>
    suspend fun editProduk(id: Int, request: ProdukRequest): HasilApi<DataProduk>
    suspend fun ubahStokProduk(id: Int, stok: Int): HasilApi<DataProduk>
    suspend fun hapusProduk(id: Int): HasilApi<Unit>
}

class JaringanRepositoryProduk(
    private val serviceApi: ServiceApiFanaPos
) : RepositoryProduk {

    override suspend fun getProduk(
        search: String?,
        idKategori: Int?,
        stokRendah: Boolean?
    ): HasilApi<List<DataProduk>> {
        return ApiHelper.panggilApi {
            serviceApi.getProduk(
                search = search?.takeIf { it.isNotBlank() },
                idKategori = idKategori,
                stokRendah = if (stokRendah == true) true else null
            )
        }
    }

    override suspend fun getSatuProduk(id: Int): HasilApi<DataProduk> {
        return ApiHelper.panggilApi { serviceApi.getSatuProduk(id) }
    }

    override suspend fun postProduk(request: ProdukRequest): HasilApi<DataProduk> {
        return ApiHelper.panggilApi { serviceApi.postProduk(request) }
    }

    override suspend fun editProduk(id: Int, request: ProdukRequest): HasilApi<DataProduk> {
        return ApiHelper.panggilApi { serviceApi.editProduk(id, request) }
    }

    override suspend fun ubahStokProduk(id: Int, stok: Int): HasilApi<DataProduk> {
        return ApiHelper.panggilApi { serviceApi.ubahStokProduk(id, UpdateStokRequest(stok = stok)) }
    }

    override suspend fun hapusProduk(id: Int): HasilApi<Unit> {
        return when (val res = ApiHelper.panggilApiPenuh { serviceApi.hapusProduk(id) }) {
            is HasilApi.Sukses -> HasilApi.Sukses(Unit, res.pesan)
            is HasilApi.Gagal -> res
        }
    }
}
