package com.example.nasabahcompose.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.nasabahcompose.utils.TokenManager
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.SwipeRefreshIndicator
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.launch

/**
 * ✅ REUSABLE COMPONENT: Refreshable Screen dengan Pull-to-Refresh
 *
 * Fitur:
 * 1. Auto refresh token sebelum load data
 * 2. Custom refresh action per screen
 * 3. Error handling
 * 4. Loading state management
 *
 * Cara pakai:
 * ```
 * RefreshableScreen(
 *     onRefresh = { loadMyData() }
 * ) {
 *     // Your screen content here
 *     LazyColumn { ... }
 * }
 * ```
 */
@Composable
fun RefreshableScreen(
    modifier: Modifier = Modifier,
    onRefresh: suspend () -> Unit,
    showErrorSnackbar: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Function untuk handle refresh
    val handleRefresh: () -> Unit = {
        scope.launch {
            isRefreshing = true
            errorMessage = null

            try {
                // 1. Refresh token dulu
                val tokenRefreshed = TokenManager.refreshTokenManually(context)

                if (!tokenRefreshed) {
                    errorMessage = "Gagal refresh token. Silakan login ulang."
                    if (showErrorSnackbar) {
                        snackbarHostState.showSnackbar(
                            message = "Gagal refresh token",
                            duration = SnackbarDuration.Short
                        )
                    }
                    isRefreshing = false
                    return@launch
                }

                // 2. Load data dari screen
                onRefresh()

                // 3. Show success (optional)
                if (showErrorSnackbar) {
                    snackbarHostState.showSnackbar(
                        message = "Data berhasil diperbarui",
                        duration = SnackbarDuration.Short
                    )
                }

            } catch (e: Exception) {
                errorMessage = e.message ?: "Terjadi kesalahan"
                if (showErrorSnackbar) {
                    snackbarHostState.showSnackbar(
                        message = errorMessage ?: "Error",
                        duration = SnackbarDuration.Short
                    )
                }
            } finally {
                isRefreshing = false
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing),
            onRefresh = handleRefresh,
            indicator = { state, trigger ->
                SwipeRefreshIndicator(
                    state = state,
                    refreshTriggerDistance = trigger,
                    backgroundColor = Color.White,
                    contentColor = Color(0xFF0B1D51)
                )
            }
        ) {
            content()
        }

        // Snackbar untuk error/success message
        if (showErrorSnackbar) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

/**
 * ✅ VARIANT: Refreshable Screen dengan Error Card (untuk screen dengan Scaffold)
 */
@Composable
fun RefreshableScreenWithErrorCard(
    modifier: Modifier = Modifier,
    onRefresh: suspend () -> Unit,
    errorMessage: String? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isRefreshing by remember { mutableStateOf(false) }
    var currentError by remember { mutableStateOf<String?>(errorMessage) }

    // Update error saat prop berubah
    LaunchedEffect(errorMessage) {
        currentError = errorMessage
    }

    val handleRefresh: () -> Unit = {
        scope.launch {
            isRefreshing = true
            currentError = null

            try {
                // Refresh token + data
                val tokenRefreshed = TokenManager.refreshTokenManually(context)

                if (!tokenRefreshed) {
                    currentError = "Gagal refresh token. Silakan login ulang."
                    isRefreshing = false
                    return@launch
                }

                onRefresh()

            } catch (e: Exception) {
                currentError = e.message ?: "Terjadi kesalahan"
            } finally {
                isRefreshing = false
            }
        }
    }

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing),
        onRefresh = handleRefresh,
        indicator = { state, trigger ->
            SwipeRefreshIndicator(
                state = state,
                refreshTriggerDistance = trigger,
                backgroundColor = Color.White,
                contentColor = Color(0xFF0B1D51)
            )
        }
    ) {
        Column(modifier = modifier.fillMaxSize()) {
            // Error card jika ada error
            currentError?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚠️ $error",
                            color = Color(0xFFD32F2F),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(onClick = handleRefresh) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            // Content
            content(PaddingValues(0.dp))
        }
    }
}