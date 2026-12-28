package com.fana06.fanapos.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
    val meta: DataMetaKeuangan? = null,
    val errors: List<ValidationErrorItem>? = null
)

@Serializable
data class ApiErrorResponse(
    val success: Boolean = false,
    val message: String = "",
    val errors: List<ValidationErrorItem>? = null
)

@Serializable
data class ValidationErrorItem(
    val location: String? = null,
    val field: String? = null,
    val message: String = ""
)
