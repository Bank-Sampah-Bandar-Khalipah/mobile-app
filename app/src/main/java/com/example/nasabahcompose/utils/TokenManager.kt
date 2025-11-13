package com.example.nasabahcompose.utils

import android.content.Context
import android.util.Log
import com.example.nasabahcompose.network.ApiService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * ✅ SOLUSI TERBAIK: TokenManager untuk auto-refresh token
 *
 * Fitur:
 * 1. Auto refresh token setiap 10 menit di background
 * 2. Manual refresh saat user tarik layar
 * 3. Validasi token sebelum API call
 * 4. Handle token expired dengan auto re-login
 */
object TokenManager {
    private const val TAG = "TokenManager"

    // Token akan di-refresh setiap 10 menit
    private const val TOKEN_REFRESH_INTERVAL = 10 * 60 * 1000L // 10 menit

    // Jika token akan expired dalam 2 menit, refresh dulu
    private const val TOKEN_EXPIRY_THRESHOLD = 2 * 60 * 1000L // 2 menit

    private var refreshJob: Job? = null
    private var lastRefreshTime = 0L

    // State untuk track token status
    private val _tokenState = MutableStateFlow(TokenState.VALID)
    val tokenState: StateFlow<TokenState> = _tokenState

    enum class TokenState {
        VALID,      // Token masih valid
        REFRESHING, // Sedang refresh token
        EXPIRED,    // Token sudah expired
        ERROR       // Error saat refresh
    }

    /**
     * ✅ Mulai auto refresh token di background
     * Panggil ini di MainActivity setelah login berhasil
     */
    fun startAutoRefresh(context: Context, scope: CoroutineScope) {
        stopAutoRefresh()

        Log.d(TAG, "🚀 Starting auto token refresh (every 10 minutes)")

        refreshJob = scope.launch {
            while (isActive) {
                delay(TOKEN_REFRESH_INTERVAL)

                Log.d(TAG, "🔄 Auto refreshing token...")
                val result = refreshTokenSafely(context)

                if (result.isSuccess) {
                    Log.d(TAG, "✅ Auto refresh success")
                    _tokenState.value = TokenState.VALID
                    lastRefreshTime = System.currentTimeMillis()
                } else {
                    Log.e(TAG, "❌ Auto refresh failed: ${result.exceptionOrNull()?.message}")
                    _tokenState.value = TokenState.ERROR
                }
            }
        }
    }

    /**
     * ✅ Stop auto refresh (saat logout)
     */
    fun stopAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = null
        lastRefreshTime = 0L
        _tokenState.value = TokenState.VALID
        Log.d(TAG, "⏹️ Auto refresh stopped")
    }

    /**
     * ✅ Manual refresh token (saat user tarik layar)
     * Return true jika berhasil, false jika gagal
     */
    suspend fun refreshTokenManually(context: Context): Boolean {
        Log.d(TAG, "🔄 Manual token refresh requested")

        // Cek apakah baru saja refresh (dalam 30 detik terakhir)
        val timeSinceLastRefresh = System.currentTimeMillis() - lastRefreshTime
        if (timeSinceLastRefresh < 30_000) {
            Log.d(TAG, "⏭️ Skip refresh - just refreshed ${timeSinceLastRefresh/1000}s ago")
            return true
        }

        _tokenState.value = TokenState.REFRESHING

        val result = refreshTokenSafely(context)

        return if (result.isSuccess) {
            Log.d(TAG, "✅ Manual refresh success")
            _tokenState.value = TokenState.VALID
            lastRefreshTime = System.currentTimeMillis()
            true
        } else {
            Log.e(TAG, "❌ Manual refresh failed: ${result.exceptionOrNull()?.message}")
            _tokenState.value = TokenState.ERROR
            false
        }
    }

    /**
     * ✅ Validasi token sebelum API call
     * Jika token hampir expired, refresh dulu
     */
    suspend fun ensureValidToken(context: Context): Boolean {
        // Cek apakah perlu refresh
        val timeSinceLastRefresh = System.currentTimeMillis() - lastRefreshTime

        // Jika sudah lebih dari 8 menit sejak refresh terakhir, refresh lagi
        if (timeSinceLastRefresh > (TOKEN_REFRESH_INTERVAL - TOKEN_EXPIRY_THRESHOLD)) {
            Log.d(TAG, "⚠️ Token might expire soon, refreshing...")
            return refreshTokenManually(context)
        }

        return true
    }

    /**
     * Private: Refresh token dengan error handling
     */
    private suspend fun refreshTokenSafely(context: Context): Result<Unit> {
        return try {
            val result = ApiService.refreshToken(context)
            if (result.isSuccess) {
                Result.success(Unit)
            } else {
                Result.failure(result.exceptionOrNull() ?: Exception("Unknown error"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during refresh: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * ✅ Cek apakah sedang dalam proses refresh
     */
    fun isRefreshing(): Boolean {
        return _tokenState.value == TokenState.REFRESHING
    }

    /**
     * ✅ Reset state (untuk testing atau error recovery)
     */
    fun reset() {
        stopAutoRefresh()
        lastRefreshTime = 0L
        _tokenState.value = TokenState.VALID
    }
}