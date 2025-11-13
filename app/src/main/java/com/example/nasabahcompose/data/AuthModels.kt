package com.example.nasabahcompose.data

import com.google.gson.annotations.SerializedName

// Request Models
data class SignInRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String
)

data class SignUpRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("role")
    val role: String = "user"
)

// Response Models - UPDATED to match actual API response
data class SignInResponse(
    @SerializedName("status")
    val status: String,  // "SUCCESS" or "FAILED"

    @SerializedName("message")
    val message: String?,

    @SerializedName("data")
    val data: AuthTokenData?
) {
    // Helper untuk kompatibilitas dengan kode lama
    val success: Boolean
        get() = status == "SUCCESS"

    val token: String?
        get() = data?.accessToken
}

data class AuthTokenData(
    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("refreshToken")
    val refreshToken: String
)

// Untuk menyimpan user data lokal
data class UserData(
    val username: String = "",
    val role: String = "nasabah",
    val uid: String? = null,
    val userId: String = ""  // ID user dari JWT token
)

data class SignOutResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String
)