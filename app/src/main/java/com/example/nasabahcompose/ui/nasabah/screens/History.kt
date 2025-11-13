package com.example.nasabahcompose.ui.nasabah.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nasabahcompose.data.WithdrawalData
import com.example.nasabahcompose.data.toBalanceString
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.nasabah.components.commons.CommonScreenHeader
import com.example.nasabahcompose.ui.nasabah.components.commons.MyNavbarBar
import com.example.nasabahcompose.ui.nasabah.components.history.HistoryTable
import com.example.nasabahcompose.ui.components.RefreshableScreen
import com.example.nasabahcompose.utils.TokenManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(username: String, navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var withdrawals by remember { mutableStateOf<List<WithdrawalData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Function to load withdrawals
    suspend fun loadWithdrawals() {
        isLoading = true
        val result = ApiService.getUserWithdrawals(context)
        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                withdrawals = response.data.sortedByDescending { it.createdAt }
            } else {
                withdrawals = emptyList()
            }
        }
        result.onFailure { e ->
            Toast.makeText(
                context,
                "Gagal memuat riwayat: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
            withdrawals = emptyList()
        }
        isLoading = false
    }

    // Initial load
    LaunchedEffect(Unit) {
        scope.launch {
            loadWithdrawals()
        }
    }

    val berhasilCount = withdrawals.count { it.status.lowercase() == "berhasil" }
    val prosesCount = withdrawals.count { it.status.lowercase() in listOf("menunggu", "proses") }
    val gagalCount = withdrawals.count { it.status.lowercase() == "gagal" }

    Scaffold(
        bottomBar = { MyNavbarBar(navController = navController, username = username) },
        containerColor = Color(0xFFF4F2F2)
    ) { paddingValues ->
        RefreshableScreen(
            onRefresh = { loadWithdrawals() },
            showErrorSnackbar = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                CommonScreenHeader(title = "Riwayat Pencairan Dana")

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(Color(0xFF0A2B6E), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusSummaryItem("Berhasil", berhasilCount)
                            StatusSummaryItem("Proses", prosesCount)
                            StatusSummaryItem("Gagal", gagalCount)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFF0A2B6E))
                            }
                        } else if (withdrawals.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Belum ada riwayat pencairan",
                                        fontSize = 16.sp,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Anda belum pernah mengajukan pencairan dana",
                                        fontSize = 14.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        } else {
                            HistoryTable(withdrawals = withdrawals)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatusSummaryItem(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = count.toString().padStart(2, '0'),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}