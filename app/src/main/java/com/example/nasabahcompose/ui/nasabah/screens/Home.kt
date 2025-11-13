package com.example.nasabahcompose.ui.nasabah.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nasabahcompose.data.Trash
import com.example.nasabahcompose.data.toBalanceString
import com.example.nasabahcompose.data.toTrash
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.nasabah.components.home.FeatureSection
import com.example.nasabahcompose.ui.nasabah.components.home.HomeHeader
import com.example.nasabahcompose.ui.nasabah.components.home.PickupDeliverySection
import com.example.nasabahcompose.ui.nasabah.components.home.TrashPriceSection
import com.example.nasabahcompose.ui.nasabah.components.commons.MyNavbarBar
import com.example.nasabahcompose.utils.TokenManager
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(username: String, navController: NavHostController) {
    var trashList by remember { mutableStateOf<List<Trash>>(emptyList()) }
    var balancePoints by remember { mutableStateOf("0") }
    var isLoadingBalance by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Function untuk load semua data
    suspend fun loadAllData() {
        // Fetch trash data
        val trashResult = ApiService.getAllTrash(context)
        trashResult.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                trashList = response.data.take(6).map { it.toTrash() }
            }
        }

        // Fetch user balance
        val balanceResult = ApiService.getUserBalance(context)
        balanceResult.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                val balance = response.data.balance
                balancePoints = balance.toBalanceString()
                android.util.Log.d("HomeScreen", "Balance loaded: $balancePoints")
            } else {
                balancePoints = "0"
            }
        }
        balanceResult.onFailure { e ->
            android.util.Log.e("HomeScreen", "Failed to load balance: ${e.message}")
            balancePoints = "0"
        }

        isLoadingBalance = false
    }

    // Load data pertama kali
    LaunchedEffect(Unit) {
        scope.launch {
            loadAllData()
        }
    }

    // Function untuk refresh dengan token refresh
    fun refresh() {
        scope.launch {
            isRefreshing = true

            // Refresh token dulu
            val tokenRefreshSuccess = TokenManager.refreshTokenManually(context)

            if (tokenRefreshSuccess) {
                android.util.Log.d("HomeScreen", "Token refreshed, loading data...")
                loadAllData()
            } else {
                android.util.Log.e("HomeScreen", "Token refresh failed")
            }

            isRefreshing = false
        }
    }

    Scaffold(
        bottomBar = { MyNavbarBar(navController = navController, username = username) }
    ) { padding ->
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing),
            onRefresh = { refresh() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF4F2F2))
                    .padding(padding)
                    .verticalScroll(scrollState)
            ) {
                // Home Header dengan balance dari API
                HomeHeader(
                    name = username,
                    points = balancePoints,
                    onRedeemClick = { navController.navigate("pencairan") }
                )

                // PickupDeliverySection
                PickupDeliverySection(navController = navController)

                Spacer(modifier = Modifier.height(16.dp))

                // FeatureSection (loading dialog ada di dalamnya)
                FeatureSection(navController = navController)

                Spacer(modifier = Modifier.height(16.dp))

                // TrashPriceSection - Tampilkan data dari API
                TrashPriceSection(
                    navController = navController,
                    trashList = trashList
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}