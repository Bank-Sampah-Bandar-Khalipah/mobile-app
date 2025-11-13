package com.example.nasabahcompose.data

import com.google.gson.annotations.SerializedName

// ========== WITHDRAWAL / BALANCE MODELS ==========

/**
 * Response model untuk GET /withdrawals/balance
 * Mengembalikan balance user dalam bentuk points/balance
 */
data class BalanceResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String?,
    @SerializedName("data")
    val data: BalanceData?
)

data class BalanceData(
    @SerializedName("balance")
    val balance: Int  // Balance dalam format integer (sama dengan total harga)
)

data class CreateWithdrawalRequest(
    @SerializedName("amount")
    val amount: Int
)

data class WithdrawalsResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String?,
    @SerializedName("data")
    val data: List<WithdrawalData>?
)

data class WithdrawalResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String?,
    @SerializedName("data")
    val data: WithdrawalData?
)

data class WithdrawalData(
    @SerializedName("id")
    val id: String,
    @SerializedName("nasabah_id")
    val nasabahId: String,
    @SerializedName("amount")
    val amount: Int,
    @SerializedName("status")
    val status: String,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long
)

data class UpdateWithdrawalStatusRequest(
    @SerializedName("status")
    val status: String
)

fun WithdrawalData.getFormattedAmount(): String {
    return "Rp ${amount.toBalanceString()}"
}

fun WithdrawalData.getFormattedDate(): String {
    val date = java.util.Date(createdAt * 1000)
    val formatter = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
    return formatter.format(date)
}

fun WithdrawalData.getStatusDisplayText(): String {
    return when (status.lowercase()) {
        "berhasil" -> "Berhasil"
        "gagal" -> "Gagal"
        else -> "Menunggu"
    }
}

/**
 * ✅ Helper function untuk format balance ke string dengan separator
 * Contoh: 30000 -> "30.000"
 */
fun Int.toBalanceString(): String {
    return String.format("%,d", this).replace(',', '.')
}

/**
 * ✅ Extension function untuk BalanceResponse
 */
fun BalanceResponse.getBalanceOrZero(): Int {
    return this.data?.balance ?: 0
}