package com.example.nasabahcompose.data

import com.google.gson.annotations.SerializedName

// ============ Request Models ============

data class CreateUserRequest(
    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("confirmPassword")
    val confirmPassword: String,

    @SerializedName("fullname")
    val fullname: String,

    @SerializedName("role")
    val role: String
)

data class EditUserRequest(
    @SerializedName("role")
    val role: String
)

// ============ Response Models ============

data class UserResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String?,

    @SerializedName("data")
    val data: UserModel?
)

data class UsersResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String?,

    @SerializedName("data")
    val data: List<UserModel>?
)

data class UserInfoResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String?,

    @SerializedName("data")
    val data: UserInfo?
)

// ============ Data Models ============

data class UserModel(
    @SerializedName("id")
    val id: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("fullname")
    val fullname: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class UserInfo(
    @SerializedName("id")
    val id: String,

    @SerializedName("username")
    val username: String,

    @SerializedName("fullname")
    val fullname: String,

    @SerializedName("role")
    val role: String,

    @SerializedName("balance")
    val balance: Int? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    @SerializedName("total_transactions")
    val totalTransactions: Int? = null,

    @SerializedName("total_weight")
    val totalWeight: Float? = null
)