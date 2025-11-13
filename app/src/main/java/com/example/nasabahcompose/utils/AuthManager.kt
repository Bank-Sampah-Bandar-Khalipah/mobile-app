package com.example.nasabahcompose.utils

import android.content.Context
import android.util.Log
import com.example.nasabahcompose.network.ApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AuthManager {

    fun saveLoginState(context: Context, username: String, role: String, token: String = "", refreshToken: String = "") {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putBoolean("isLoggedIn", true)
            putString("username", username)
            putString("role", role)
            putString("token", token)
            putString("refresh_token", refreshToken)
            apply()
        }
    }

    fun logout(context: Context, onComplete: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                ApiService.signOut(context)
            } catch (e: Exception) {
            }

            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                clear()
                apply()
            }

            onComplete?.invoke()
        }
    }

    fun isLoggedIn(context: Context): Boolean {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getBoolean("isLoggedIn", false)
    }

    fun getUsername(context: Context): String {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("username", "") ?: ""
    }

    fun getRole(context: Context): String {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("role", "user") ?: "user"
    }

    fun getToken(context: Context): String {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("token", "") ?: ""
    }

    fun getRefreshToken(context: Context): String {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("refresh_token", "") ?: ""
    }

    fun checkUserAuth(
        context: Context,
        onResult: (Boolean, String, String) -> Unit
    ) {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)
        val username = sharedPref.getString("username", "") ?: ""
        val role = sharedPref.getString("role", "user") ?: "user"

        if (isLoggedIn && username.isNotEmpty()) {
            onResult(true, username, role)
        } else {
            onResult(false, "", "")
        }
    }

    suspend fun refreshTokenIfNeeded(context: Context): Boolean {
        return try {
            val result = ApiService.refreshToken(context)
            result.isSuccess
        } catch (e: Exception) {
            Log.e("AuthManager", "Failed to refresh token: ${e.message}")
            false
        }
    }
}