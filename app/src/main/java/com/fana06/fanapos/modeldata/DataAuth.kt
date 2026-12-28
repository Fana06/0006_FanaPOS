package com.fana06.fanapos.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    @SerialName("nama_lengkap") val namaLengkap: String,
    @SerialName("nama_usaha") val namaUsaha: String,
    val email: String,
    val password: String,
    val role: String = "Pemilik UMKM",
    @SerialName("owner_email") val ownerEmail: String? = null
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class DataUser(
    @SerialName("id_user") val idUser: Int = 0,
    @SerialName("nama_lengkap") val namaLengkap: String = "",
    @SerialName("nama_usaha") val namaUsaha: String = "",
    val email: String = "",
    val role: String = "Pemilik UMKM",
    @SerialName("owner_id") val ownerId: Int? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class DataAuth(
    val user: DataUser,
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_type") val tokenType: String = "Bearer",
    @SerialName("expires_in") val expiresIn: String? = null
)

data class DetailLogin(
    val email: String = "",
    val password: String = ""
)

data class UiStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false
)

data class DetailRegister(
    val namaLengkap: String = "",
    val namaUsaha: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val role: String = "Pemilik UMKM",
    val ownerEmail: String = ""
)

data class UiStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val isEntryValid: Boolean = false
)

fun DetailRegister.toRegisterRequest(): RegisterRequest = RegisterRequest(
    namaLengkap = namaLengkap.trim(),
    namaUsaha = namaUsaha.trim(),
    email = email.trim(),
    password = password,
    role = role,
    ownerEmail = if (role == "Kasir") ownerEmail.trim().takeIf { it.isNotEmpty() } else null
)
