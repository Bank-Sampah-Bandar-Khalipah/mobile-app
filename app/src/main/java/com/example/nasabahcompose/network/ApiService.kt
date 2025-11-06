package com.example.nasabahcompose.network

import android.content.Context
import com.example.nasabahcompose.data.SignInRequest
import com.example.nasabahcompose.data.SignInResponse
import com.example.nasabahcompose.data.SignOutResponse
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

    suspend fun signIn(username: String, password: String): Result<SignInResponse> = withContext(Dispatchers.IO) {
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

            // Send request body
            val requestBody = SignInRequest(username, password)
            val jsonRequest = gson.toJson(requestBody)
            android.util.Log.d("ApiService", "Request: $jsonRequest")

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(jsonRequest)
                writer.flush()
            }

            // Read response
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

            // Read response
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
}