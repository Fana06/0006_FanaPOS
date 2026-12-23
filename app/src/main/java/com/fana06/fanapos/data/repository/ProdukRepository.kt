package com.fana06.fanapos.data.repository

import com.fana06.fanapos.data.model.ProdukDto
import com.fana06.fanapos.data.model.ProdukRequest
import com.fana06.fanapos.data.model.UpdateStokRequest
import com.fana06.fanapos.data.remote.FanaPosApiService

class ProdukRepository(private val api: FanaPosApiService) {

    suspend fun list(
        search: String? = null,
        idKategori: Int? = null,
        stokRendah: Boolean? = null
    ): ApiResult<List<ProdukDto>> {
        return safeApiCall {
            api.getProduk(
                search = search?.takeIf { it.isNotBlank() },
                idKategori = idKategori,
                stokRendah = if (stokRendah == true) true else null
            )
        }
    }

    suspend fun create(request: ProdukRequest): ApiResult<ProdukDto> {
        return safeApiCall { api.createProduk(request) }
    }

    suspend fun update(id: Int, request: ProdukRequest): ApiResult<ProdukDto> {
        return safeApiCall { api.updateProduk(id, request) }
    }

    suspend fun updateStok(id: Int, stok: Int? = null, perubahan: Int? = null): ApiResult<ProdukDto> {
        return safeApiCall { api.updateStok(id, UpdateStokRequest(stok = stok, perubahan = perubahan)) }
    }

    suspend fun delete(id: Int): ApiResult<Unit> {
        return safeUnitCall { api.deleteProduk(id) }
    }
}
