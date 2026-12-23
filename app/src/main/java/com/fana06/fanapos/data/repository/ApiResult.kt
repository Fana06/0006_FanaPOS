package com.fana06.fanapos.data.repository

import com.fana06.fanapos.data.model.ApiResponse
import com.fana06.fanapos.data.remote.ApiClient
import retrofit2.Response

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : ApiResult<T>
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(
    call: suspend () -> Response<ApiResponse<T>>
): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.success && body.data != null) {
                ApiResult.Success(data = body.data, message = body.message)
            } else {
                ApiResult.Error(body?.message?.ifBlank { "Respons server tidak lengkap" } ?: "Respons kosong")
            }
        } else {
            ApiResult.Error(ApiClient.extractErrorMessage(response), response.code())
        }
    } catch (t: Throwable) {
        ApiResult.Error(ApiClient.mapException(t))
    }
}

suspend fun <T> safeRawResponseCall(
    call: suspend () -> Response<ApiResponse<T>>
): ApiResult<ApiResponse<T>> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.success) {
                ApiResult.Success(data = body, message = body.message)
            } else {
                ApiResult.Error(body?.message?.ifBlank { "Permintaan gagal" } ?: "Respons kosong")
            }
        } else {
            ApiResult.Error(ApiClient.extractErrorMessage(response), response.code())
        }
    } catch (t: Throwable) {
        ApiResult.Error(ApiClient.mapException(t))
    }
}

suspend fun safeUnitCall(
    call: suspend () -> Response<ApiResponse<Unit>>
): ApiResult<Unit> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            ApiResult.Success(Unit, message = body?.message ?: "Berhasil")
        } else {
            ApiResult.Error(ApiClient.extractErrorMessage(response), response.code())
        }
    } catch (t: Throwable) {
        ApiResult.Error(ApiClient.mapException(t))
    }
}
