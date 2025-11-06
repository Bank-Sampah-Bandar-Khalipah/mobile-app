package com.example.nasabahcompose.utils

import android.content.Context
import com.example.nasabahcompose.network.ApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AuthManager {

    /**
     * Save login state to SharedPreferences
     */
    fun saveLoginState(context: Context, username: String, role: String) {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putBoolean("isLoggedIn", true)
            putString("username", username)
            putString("role", role)
            apply()
        }
    }

    /**
     * Clear login state and sign out from API
     */
    fun logout(context: Context, onComplete: (() -> Unit)? = null) {
        // Call API signout in background
        CoroutineScope(Dispatchers.Main).launch {
            try {
                ApiService.signOut(context)
            } catch (e: Exception) {
                // Ignore error, still proceed with local logout
            }

            // Clear local data
            val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                clear()
                apply()
            }

            onComplete?.invoke()
        }
    }

    /**
     * Check if user is currently logged in
     */
    fun isLoggedIn(context: Context): Boolean {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getBoolean("isLoggedIn", false)
    }

    /**
     * Get saved username
     */
    fun getUsername(context: Context): String {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("username", "") ?: ""
    }

    /**
     * Get saved role
     */
    fun getRole(context: Context): String {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("role", "user") ?: "user"
    }

    /**
     * Get saved token
     */
    fun getToken(context: Context): String {
        val sharedPref = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("token", "") ?: ""
    }

    /**
     * Check user authentication status on app start
     */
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
}