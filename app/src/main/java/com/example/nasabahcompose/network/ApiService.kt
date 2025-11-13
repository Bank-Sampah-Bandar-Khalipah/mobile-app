package com.example.nasabahcompose.network

import android.content.ContentValues.TAG
import android.content.Context
import android.util.Log
import com.example.nasabahcompose.data.*
import com.example.nasabahcompose.network.ApiConfig.BASE_URL
import com.example.nasabahcompose.utils.AuthManager.getToken
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL


object ApiService {
    private val gson = Gson()

    // ============ AUTH APIs ============

    suspend fun refreshToken(context: Context): Result<SignInResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val accessToken = sharedPref.getString("token", "") ?: ""
                val refreshToken = sharedPref.getString("refresh_token", "") ?: ""

                if (refreshToken.isEmpty()) {
                    return@withContext Result.failure(Exception("No refresh token available"))
                }

                val fullUrl = "${ApiConfig.BASE_URL}/auth/refresh"
                Log.d("ApiService", "Refreshing token at: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.doOutput = true
                connection.doInput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val requestBody = mapOf(
                    "accessToken" to accessToken,
                    "refreshToken" to refreshToken
                )
                val jsonRequest = gson.toJson(requestBody)

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(jsonRequest)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val refreshResponse = gson.fromJson(response, SignInResponse::class.java)

                    with(sharedPref.edit()) {
                        putString("token", refreshResponse.data?.accessToken ?: "")
                        putString("refresh_token", refreshResponse.data?.refreshToken ?: "")
                        apply()
                    }

                    Result.success(refreshResponse)
                } else {
                    Result.failure(Exception("Token refresh failed: $response"))
                }
            } catch (e: Exception) {
                Log.e("ApiService", "Error refreshing token: ${e.message}", e)
                Result.failure(e)
            }
        }

    suspend fun signIn(username: String, password: String): Result<SignInResponse> =
        withContext(Dispatchers.IO) {
            try {
                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.SIGNIN}"
                android.util.Log.d("ApiService", "Connecting to: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.doOutput = true
                connection.doInput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val requestBody = SignInRequest(username, password)
                val jsonRequest = gson.toJson(requestBody)
                android.util.Log.d("ApiService", "Request: $jsonRequest")

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(jsonRequest)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val signInResponse = gson.fromJson(response, SignInResponse::class.java)
                    Result.success(signInResponse)
                } else {
                    Result.failure(Exception("Login gagal: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error: ${e.message}", e)
                Result.failure(e)
            }
        }

    suspend fun signOut(context: Context): Result<SignOutResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val url = URL("${ApiConfig.BASE_URL}${ApiConfig.SIGNOUT}")
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "DELETE"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val responseCode = connection.responseCode
            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val signOutResponse = gson.fromJson(response, SignOutResponse::class.java)
                Result.success(signOutResponse)
            } else {
                Result.failure(Exception("Logout gagal: $response"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ============ TRASH APIs ============

    /**
     * ✅ ADDED: Get trash info (untuk populate cache)
     * Fungsi ini digunakan untuk mengambil daftar sampah dan populate cache
     */
    suspend fun getTrashInfo(context: Context): Result<TrashResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRASH}"
                android.util.Log.d("ApiService", "Fetching trash info from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val trashResponse = gson.fromJson(response, TrashResponse::class.java)
                    Result.success(trashResponse)
                } else {
                    Result.failure(Exception("Failed to fetch trash info: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching trash info: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Get all trash items
     */
    suspend fun getAllTrash(context: Context): Result<TrashResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRASH}"
            android.util.Log.d("ApiService", "Fetching trash from: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val trashResponse = gson.fromJson(response, TrashResponse::class.java)
                Result.success(trashResponse)
            } else {
                Result.failure(Exception("Failed to fetch trash: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error fetching trash: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get trash items sorted by type
     * @param typeId ID of the trash type
     */
    suspend fun getTrashByType(context: Context, typeId: String): Result<TrashResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = ApiConfig.getTrashByTypeUrl(typeId)
                android.util.Log.d("ApiService", "Fetching trash by type from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val trashResponse = gson.fromJson(response, TrashResponse::class.java)
                    Result.success(trashResponse)
                } else {
                    Result.failure(Exception("Failed to fetch trash by type: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching trash by type: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Add new trash item
     */
    suspend fun addTrash(
        context: Context,
        trashName: String,
        price: String
    ): Result<GenericResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRASH}"
            android.util.Log.d("ApiService", "Adding trash to: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = AddTrashRequest(trashName, price)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream =
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                Result.success(genericResponse)
            } else {
                Result.failure(Exception("Failed to add trash: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error adding trash: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Edit trash item by ID
     */
    suspend fun editTrash(
        context: Context,
        trashId: String,
        trashName: String,
        price: String
    ): Result<GenericResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRASH}/$trashId"
            android.util.Log.d("ApiService", "Editing trash at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "PATCH"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = EditTrashRequest(trashName, price)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                Result.success(genericResponse)
            } else {
                Result.failure(Exception("Failed to edit trash: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error editing trash: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Delete trash item by ID
     */
    suspend fun deleteTrash(context: Context, trashId: String): Result<GenericResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRASH}/$trashId"
                android.util.Log.d("ApiService", "Deleting trash at: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "DELETE"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.doInput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                    Result.success(genericResponse)
                } else {
                    Result.failure(Exception("Failed to delete trash: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error deleting trash: ${e.message}", e)
                Result.failure(e)
            }
        }

    // ============ TRANSACTION APIs ============

    /**
     * Create transaction - Antar Sendiri
     */
    suspend fun createTransactionAntar(
        context: Context,
        alamat: String,
        noHp: String,
        details: List<TransactionDetailRequest>
    ): Result<CreateTransactionResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRANSACTIONS_ANTAR}"
            android.util.Log.d("ApiService", "Creating transaction antar at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = CreateTransactionRequest(alamat, noHp, details)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream =
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val createResponse = gson.fromJson(response, CreateTransactionResponse::class.java)
                Result.success(createResponse)
            } else {
                Result.failure(Exception("Failed to create transaction: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error creating transaction: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Create transaction - Jemput
     */
    suspend fun createTransactionJemput(
        context: Context,
        alamat: String,
        noHp: String,
        details: List<TransactionDetailRequest>
    ): Result<CreateTransactionResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRANSACTIONS_JEMPUT}"
            android.util.Log.d("ApiService", "Creating transaction jemput at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = CreateTransactionRequest(alamat, noHp, details)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream =
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val createResponse = gson.fromJson(response, CreateTransactionResponse::class.java)
                Result.success(createResponse)
            } else {
                Result.failure(Exception("Failed to create transaction: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error creating transaction: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get all transactions (for admin)
     */
    suspend fun getAllTransactions(context: Context): Result<TransactionsResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRANSACTIONS}"
                android.util.Log.d("ApiService", "Fetching all transactions from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val transactionsResponse =
                        gson.fromJson(response, TransactionsResponse::class.java)
                    if (transactionsResponse.status == "SUCCESS") {
                        Result.success(transactionsResponse)
                    } else {
                        Result.failure(Exception("Failed to fetch transactions: ${transactionsResponse.message}"))
                    }
                } else {
                    Result.failure(Exception("Failed to fetch transactions: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching transactions: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Get user transactions (for nasabah)
     */
    suspend fun getUserTransactions(context: Context): Result<TransactionsResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.TRANSACTIONS_USER}"
                android.util.Log.d("ApiService", "Fetching user transactions from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val transactionsResponse =
                        gson.fromJson(response, TransactionsResponse::class.java)
                    Result.success(transactionsResponse)
                } else {
                    Result.failure(Exception("Failed to fetch user transactions: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e(
                    "ApiService",
                    "Error fetching user transactions: ${e.message}",
                    e
                )
                Result.failure(e)
            }
        }

    /**
     * Update transaction status
     * ✅ SOLUSI: Gunakan PATCH /transactions/:ID dengan hanya field status
     */
    suspend fun updateTransactionStatus(
        context: Context,
        transactionId: String,
        newStatus: String
    ): Result<GenericResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            // ✅ PERBAIKAN: Gunakan endpoint yang benar
            val fullUrl = "${BASE_URL}/transactions/$transactionId/status"
            android.util.Log.d("ApiService", "✅ Updating transaction status at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "PUT"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            // ✅ PERBAIKAN: Backend expect lowercase "berhasil", bukan "Berhasil"
            val requestBody = mapOf("status" to newStatus.lowercase())
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "✅ Request Body: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "✅ Response Code: $responseCode")

            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "✅ Response Body: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                Result.success(genericResponse)
            } else {
                try {
                    val errorResponse = gson.fromJson(response, GenericResponse::class.java)
                    Result.failure(Exception("Backend error: ${errorResponse.message}"))
                } catch (e: Exception) {
                    Result.failure(Exception("Failed to update status (HTTP $responseCode): $response"))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "❌ Error updating transaction status: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun updateDetailWeight(
        context: Context,
        detailId: String,
        weightKg: Float
    ): Result<GenericResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${BASE_URL}/transactions/$detailId"
            android.util.Log.d("ApiService", "PUT to: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "PUT"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = mapOf("weight_kg" to weightKg)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response ($responseCode): $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                Result.success(genericResponse)
            } else {
                Result.failure(Exception(response))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteTransaction(
        context: Context,
        transactionId: String
    ): Result<GenericResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${BASE_URL}/transactions/$transactionId"
            android.util.Log.d("ApiService", "DELETE: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "DELETE"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val responseCode = connection.responseCode
            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response ($responseCode): $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                Result.success(genericResponse)
            } else {
                Result.failure(Exception(response))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get single transaction by ID
     */
    suspend fun getTransactionById(
        context: Context,
        transactionId: String
    ): Result<TransactionResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = ApiConfig.getTransactionByIdUrl(transactionId)
            android.util.Log.d("ApiService", "Fetching transaction from: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val transactionResponse = gson.fromJson(response, TransactionResponse::class.java)
                Result.success(transactionResponse)
            } else {
                Result.failure(Exception("Failed to fetch transaction: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error fetching transaction: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getUserDetail(context: Context, userId: String): Result<UserDetailResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Token tidak ditemukan"))
                }

                // ✅ PERBAIKAN: Gunakan endpoint yang benar /user/id/:userId
                val fullUrl = ApiConfig.getUserByIdUrl(userId)
                android.util.Log.d("ApiService", "✅ Fetching user detail from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val userDetailResponse = gson.fromJson(response, UserDetailResponse::class.java)
                    android.util.Log.d(
                        "ApiService",
                        "✅ Username fetched: ${userDetailResponse.data?.username}"
                    )
                    Result.success(userDetailResponse)
                } else {
                    Result.failure(Exception("Failed to fetch user detail: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching user detail: ${e.message}", e)
                Result.failure(e)
            }
        }

    suspend fun getUserBalance(context: Context): Result<BalanceResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                if (token.isEmpty()) {
                    return@withContext Result.failure(Exception("Token tidak ditemukan"))
                }

                // ✅ GUNAKAN ApiConfig
                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.WITHDRAWALS_BALANCE}"
                // ATAU bisa juga:
                // val fullUrl = ApiConfig.getWithdrawalsBalanceUrl()

                android.util.Log.d("ApiService", "✅ Fetching balance from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val balanceResponse = gson.fromJson(response, BalanceResponse::class.java)
                    android.util.Log.d(
                        "ApiService",
                        "✅ Balance fetched: ${balanceResponse.data?.balance}"
                    )
                    Result.success(balanceResponse)
                } else {
                    Result.failure(Exception("Failed to fetch balance: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching balance: ${e.message}", e)
                Result.failure(e)
            }
        }

    suspend fun updateUserBalance(
        context: Context,
        userId: String,
        amount: Int
    ): Result<GenericResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            if (token.isEmpty()) {
                return@withContext Result.failure(Exception("Token tidak ditemukan"))
            }

            // ✅ GUNAKAN ApiConfig
            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.WITHDRAWALS_TOPUP}"
            // ATAU:
            // val fullUrl = ApiConfig.getWithdrawalsTopupUrl()

            android.util.Log.d("ApiService", "✅ Updating balance at: $fullUrl")
            android.util.Log.d("ApiService", "✅ User: $userId, Amount: $amount")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = mapOf(
                "user_id" to userId,
                "amount" to amount
            )
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "✅ Request Body: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "✅ Response Code: $responseCode")

            val inputStream =
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "✅ Response Body: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                Result.success(genericResponse)
            } else {
                Result.failure(Exception("Failed to update balance: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "❌ Error updating balance: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get all users (untuk admin)
     */
    suspend fun getAllUsers(context: Context): Result<UsersResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.USER}"
            android.util.Log.d("ApiService", "Fetching all users from: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "GET"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val usersResponse = gson.fromJson(response, UsersResponse::class.java)
                Result.success(usersResponse)
            } else {
                Result.failure(Exception("Failed to fetch users: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error fetching users: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get user by username
     */
    suspend fun getUserByUsername(context: Context, username: String): Result<UserResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = ApiConfig.getUserByUsernameUrl(username)
                android.util.Log.d("ApiService", "Fetching user by username from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val userResponse = gson.fromJson(response, UserResponse::class.java)
                    Result.success(userResponse)
                } else {
                    Result.failure(Exception("Failed to fetch user: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching user: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Get user by ID
     */
    suspend fun getUserById(context: Context, userId: String): Result<UserResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = ApiConfig.getUserByIdUrl(userId)
                android.util.Log.d("ApiService", "Fetching user by ID from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val userResponse = gson.fromJson(response, UserResponse::class.java)
                    Result.success(userResponse)
                } else {
                    Result.failure(Exception("Failed to fetch user: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching user: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Create new user
     */
    suspend fun createUser(
        context: Context,
        username: String,
        password: String,
        confirmPassword: String,
        fullname: String,
        role: String
    ): Result<UserResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.USER}"
            android.util.Log.d("ApiService", "Creating user at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = CreateUserRequest(
                username = username,
                password = password,
                confirmPassword = confirmPassword,
                fullname = fullname,
                role = role
            )
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream =
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val userResponse = gson.fromJson(response, UserResponse::class.java)
                Result.success(userResponse)
            } else {
                // Parse error message from response
                try {
                    val errorResponse = gson.fromJson(response, GenericResponse::class.java)
                    Result.failure(Exception(errorResponse.message))
                } catch (e: Exception) {
                    Result.failure(Exception("Failed to create user: $response"))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error creating user: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Delete user by ID
     */
    suspend fun deleteUser(context: Context, userId: String): Result<GenericResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.USER}/$userId"
                android.util.Log.d("ApiService", "Deleting user at: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "DELETE"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.doInput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                    Result.success(genericResponse)
                } else {
                    Result.failure(Exception("Failed to delete user: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error deleting user: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Edit user role by ID
     */
    suspend fun editUserRole(
        context: Context,
        userId: String,
        newRole: String
    ): Result<UserResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.USER}/$userId"
            android.util.Log.d("ApiService", "Editing user role at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "PATCH"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = EditUserRequest(role = newRole)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val userResponse = gson.fromJson(response, UserResponse::class.java)
                Result.success(userResponse)
            } else {
                Result.failure(Exception("Failed to edit user role: $response"))
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error editing user role: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get current user info (full information)
     */
    suspend fun getUserInfo(context: Context): Result<UserInfoResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}${ApiConfig.USER}/info"
                android.util.Log.d("ApiService", "Fetching user info from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val userInfoResponse = gson.fromJson(response, UserInfoResponse::class.java)
                    Result.success(userInfoResponse)
                } else {
                    Result.failure(Exception("Failed to fetch user info: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching user info: ${e.message}", e)
                Result.failure(e)
            }
        }

    suspend fun createWithdrawalRequest(
        context: Context,
        amount: Int
    ): Result<WithdrawalResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}/withdrawals"
            android.util.Log.d("ApiService", "Creating withdrawal request at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            val requestBody = CreateWithdrawalRequest(amount = amount)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream =
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                val withdrawalResponse = gson.fromJson(response, WithdrawalResponse::class.java)
                Result.success(withdrawalResponse)
            } else {
                try {
                    val errorResponse = gson.fromJson(response, GenericResponse::class.java)
                    Result.failure(
                        Exception(
                            errorResponse.message ?: "Gagal membuat permintaan pencairan"
                        )
                    )
                } catch (e: Exception) {
                    Result.failure(Exception("Gagal membuat permintaan pencairan: $response"))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error creating withdrawal request: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Get all withdrawal requests (Admin)
     * Admin melihat semua permintaan pencairan dari semua nasabah
     */
    suspend fun getAllWithdrawals(context: Context): Result<WithdrawalsResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}/withdrawals"
                android.util.Log.d("ApiService", "Fetching all withdrawals from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val withdrawalsResponse =
                        gson.fromJson(response, WithdrawalsResponse::class.java)
                    Result.success(withdrawalsResponse)
                } else {
                    Result.failure(Exception("Failed to fetch withdrawals: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching withdrawals: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Get user's withdrawal history (Nasabah)
     * Nasabah melihat riwayat permintaan pencairan sendiri
     */
    suspend fun getUserWithdrawals(context: Context): Result<WithdrawalsResponse> =
        withContext(Dispatchers.IO) {
            try {
                val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                val token = sharedPref.getString("token", "") ?: ""

                val fullUrl = "${ApiConfig.BASE_URL}/withdrawals/user"
                android.util.Log.d("ApiService", "Fetching user withdrawals from: $fullUrl")

                val url = URL(fullUrl)
                val connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "GET"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $token")
                connection.connectTimeout = 15000
                connection.readTimeout = 15000

                val responseCode = connection.responseCode
                android.util.Log.d("ApiService", "Response Code: $responseCode")

                val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
                android.util.Log.d("ApiService", "Response: $response")

                connection.disconnect()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val withdrawalsResponse =
                        gson.fromJson(response, WithdrawalsResponse::class.java)
                    Result.success(withdrawalsResponse)
                } else {
                    Result.failure(Exception("Failed to fetch user withdrawals: $response"))
                }
            } catch (e: Exception) {
                android.util.Log.e("ApiService", "Error fetching user withdrawals: ${e.message}", e)
                Result.failure(e)
            }
        }

    /**
     * Update withdrawal status (Admin)
     * Admin mengubah status: menunggu -> berhasil/gagal
     */
    suspend fun updateWithdrawalStatus(
        context: Context,
        withdrawalId: String,
        newStatus: String
    ): Result<GenericResponse> = withContext(Dispatchers.IO) {
        try {
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            val token = sharedPref.getString("token", "") ?: ""

            val fullUrl = "${ApiConfig.BASE_URL}/withdrawals/$withdrawalId/status"
            android.util.Log.d("ApiService", "Updating withdrawal status at: $fullUrl")

            val url = URL(fullUrl)
            val connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "PATCH"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $token")
            connection.doOutput = true
            connection.doInput = true
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            // Backend expect lowercase: "berhasil", "gagal", "menunggu"
            val requestBody = UpdateWithdrawalStatusRequest(status = newStatus.lowercase())
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request Body: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            val responseCode = connection.responseCode
            android.util.Log.d("ApiService", "Response Code: $responseCode")

            val inputStream = if (responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
            android.util.Log.d("ApiService", "Response Body: $response")

            connection.disconnect()

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val genericResponse = gson.fromJson(response, GenericResponse::class.java)
                Result.success(genericResponse)
            } else {
                try {
                    val errorResponse = gson.fromJson(response, GenericResponse::class.java)
                    Result.failure(Exception(errorResponse.message ?: "Gagal mengubah status"))
                } catch (e: Exception) {
                    Result.failure(Exception("Failed to update status: $response"))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("ApiService", "Error updating withdrawal status: ${e.message}", e)
            Result.failure(e)
        }
    }
}