package com.example.nasabahcompose.network

object ApiConfig {
    // Konfigurasi Backend
    private const val HOST = "103.176.78.56"
    private const val PORT = "3939"
    private const val PREFIX = "/api/v1"

    // Base URL
    const val BASE_URL = "http://$HOST:$PORT$PREFIX"

    // Auth Endpoints
    const val SIGNIN = "/auth/signin"
    const val SIGNOUT = "/auth/signout"
    const val SIGNUP = "/auth/signup"

    // Trash Endpoints
    const val TRASH = "/trash"
    const val TRASH_SORTED_BY_TYPE = "/trash/sorted-type"

    // Transaction Endpoints
    const val TRANSACTIONS = "/transactions"
    const val TRANSACTIONS_ANTAR = "/transactions/antar"
    const val TRANSACTIONS_JEMPUT = "/transactions/jemput"
    const val TRANSACTIONS_USER = "/transactions/user"

    // User Endpoints
    const val USER = "/user"
    const val USER_BY_USERNAME = "/user/username"
    const val USER_INFO = "/user/info"

    // Withdrawal/Balance Endpoints
    const val WITHDRAWALS = "/withdrawals"
    const val WITHDRAWALS_USER = "/withdrawals/user"
    const val WITHDRAWALS_BALANCE = "/withdrawals/balance"
    const val WITHDRAWALS_TOPUP = "/withdrawals/topup"

    // Helper functions for Trash
    fun getTrashByTypeUrl(typeId: String) = "$BASE_URL$TRASH_SORTED_BY_TYPE/$typeId"

    // Helper functions for Transactions
    fun getTransactionByIdUrl(transactionId: String) = "$BASE_URL$TRANSACTIONS/$transactionId"
    fun getTransactionStatusUrl(transactionId: String) = "$BASE_URL$TRANSACTIONS/$transactionId/status"

    // Helper functions for Users
    fun getUserByIdUrl(userId: String) = "$BASE_URL$USER/$userId"
    fun getUserByUsernameUrl(username: String) = "$BASE_URL$USER_BY_USERNAME/$username"
    fun getUserInfoUrl() = "$BASE_URL$USER_INFO"
    fun deleteUserUrl(userId: String) = "$BASE_URL$USER/$userId"
    fun editUserUrl(userId: String) = "$BASE_URL$USER/$userId"

    // Helper functions for Withdrawals
    fun getWithdrawalsUrl() = "$BASE_URL$WITHDRAWALS"
    fun getUserWithdrawalsUrl() = "$BASE_URL$WITHDRAWALS_USER"
    fun getWithdrawalStatusUrl(withdrawalId: String) = "$BASE_URL$WITHDRAWALS/$withdrawalId/status"
    fun getWithdrawalsBalanceUrl() = "$BASE_URL$WITHDRAWALS_BALANCE"
    fun getWithdrawalsTopupUrl() = "$BASE_URL$WITHDRAWALS_TOPUP"

    // Generic helper
    fun getFullUrl(endpoint: String) = "$BASE_URL$endpoint"
}