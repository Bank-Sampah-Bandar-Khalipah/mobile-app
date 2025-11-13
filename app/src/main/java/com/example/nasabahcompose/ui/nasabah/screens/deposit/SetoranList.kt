// SetoranListScreen.kt
package com.example.nasabahcompose.ui.nasabah.screens.deposit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.Transaction
import com.example.nasabahcompose.data.toUI
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.nasabah.components.commons.CommonHeader
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetoranListScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf("Antar Sendiri") }
    var selectedStatus by remember { mutableStateOf("Semua") }
    var transactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val filteredTransactions = remember(transactions, selectedTab, selectedStatus) {
        var filtered = when (selectedTab) {
            "Antar Sendiri" -> transactions.filter { it.method == "antar sendiri" }
            "Jemput Sampah" -> transactions.filter { it.method == "dijemput" }
            else -> transactions
        }

        filtered = when (selectedStatus) {
            "Menunggu" -> filtered.filter { it.status.lowercase() == "menunggu" }
            "Berhasil" -> filtered.filter { it.status.lowercase() == "berhasil" }
            else -> filtered
        }

        filtered
    }

    LaunchedEffect(Unit) {
        while (true) {
            loadTransactions(
                context = context,
                onLoading = { isLoading = it },
                onSuccess = { transactions = it },
                onError = { errorMessage = it }
            )
            delay(30000)
        }
    }

    fun refresh() {
        scope.launch {
            isRefreshing = true
            loadTransactions(
                context = context,
                onLoading = { },
                onSuccess = { transactions = it },
                onError = { errorMessage = it }
            )
            isRefreshing = false
        }
    }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF4F2F2))
        ) {
            CommonHeader(
                title = "Slip Setoran Sampah",
                navController = navController
            )

            MethodToggleButtons(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

            StatusFilterChips(
                selectedStatus = selectedStatus,
                onStatusSelected = { selectedStatus = it }
            )

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = Color(0xFF0A2B6E),
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Memuat data...", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_cart),
                                    contentDescription = null,
                                    tint = Color(0xFFE57373),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "Gagal Memuat Data",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF424242)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    errorMessage ?: "Terjadi kesalahan",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = { refresh() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF0A2B6E)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth(0.6f)
                                ) {
                                    Text("Coba Lagi", fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
                filteredTransactions.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(32.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_cart),
                                    contentDescription = null,
                                    tint = Color(0xFFBDBDBD),
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    text = when {
                                        selectedStatus != "Semua" -> "Tidak ada transaksi dengan status ${selectedStatus.lowercase()}"
                                        else -> "Tidak ada transaksi ${selectedTab.lowercase()}"
                                    },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF424242)
                                )
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 8.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${filteredTransactions.size} Transaksi",
                                    fontSize = 13.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium
                                )

                                OutlinedButton(
                                    onClick = { refresh() },
                                    enabled = !isRefreshing,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Color(0xFF0A2B6E)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    if (isRefreshing) {
                                        CircularProgressIndicator(
                                            color = Color(0xFF0A2B6E),
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Refresh",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isRefreshing) "Memuat..." else "Refresh",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        items(
                            items = filteredTransactions,
                            key = { it.id }
                        ) { transaction ->
                            SetoranCard(
                                transaction = transaction,
                                onClick = {
                                    navController.navigate("detailSetoran/${transaction.id}")
                                }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MethodToggleButtons(selectedTab: String, onTabSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val antarSelected = selectedTab == "Antar Sendiri"
        Button(
            onClick = { onTabSelected("Antar Sendiri") },
            modifier = Modifier.weight(1f),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (antarSelected) Color(0xFFD6E3FF) else Color.White,
                contentColor = if (antarSelected) Color(0xFF0A2B6E) else Color.Gray
            ),
            border = if (antarSelected) null else BorderStroke(1.dp, Color.Gray),
            elevation = ButtonDefaults.buttonElevation(0.dp)
        ) {
            Text("Antar Sendiri", fontSize = 13.sp)
        }

        val jemputSelected = selectedTab == "Jemput Sampah"
        Button(
            onClick = { onTabSelected("Jemput Sampah") },
            modifier = Modifier.weight(1f),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (jemputSelected) Color(0xFFD6E3FF) else Color.White,
                contentColor = if (jemputSelected) Color(0xFF0A2B6E) else Color.Gray
            ),
            border = if (jemputSelected) null else BorderStroke(1.dp, Color.Gray),
            elevation = ButtonDefaults.buttonElevation(0.dp)
        ) {
            Text("Jemput Sampah", fontSize = 13.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusFilterChips(selectedStatus: String, onStatusSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Status:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF0A2B6E),
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        FilterChip(
            selected = selectedStatus == "Semua",
            onClick = { onStatusSelected("Semua") },
            label = { Text("Semua", fontSize = 13.sp) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF0A2B6E),
                selectedLabelColor = Color.White,
                containerColor = Color.White,
                labelColor = Color.Gray
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selectedStatus == "Semua",
                borderColor = if (selectedStatus == "Semua") Color(0xFF0A2B6E) else Color.Gray,
                selectedBorderColor = Color(0xFF0A2B6E),
                borderWidth = 1.dp
            )
        )

        FilterChip(
            selected = selectedStatus == "Menunggu",
            onClick = { onStatusSelected("Menunggu") },
            label = { Text("Menunggu", fontSize = 13.sp) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFFFA726),
                selectedLabelColor = Color.White,
                containerColor = Color.White,
                labelColor = Color.Gray
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selectedStatus == "Menunggu",
                borderColor = if (selectedStatus == "Menunggu") Color(0xFFFFA726) else Color.Gray,
                selectedBorderColor = Color(0xFFFFA726),
                borderWidth = 1.dp
            )
        )

        FilterChip(
            selected = selectedStatus == "Berhasil",
            onClick = { onStatusSelected("Berhasil") },
            label = { Text("Berhasil", fontSize = 13.sp) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF66BB6A),
                selectedLabelColor = Color.White,
                containerColor = Color.White,
                labelColor = Color.Gray
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selectedStatus == "Berhasil",
                borderColor = if (selectedStatus == "Berhasil") Color(0xFF66BB6A) else Color.Gray,
                selectedBorderColor = Color(0xFF66BB6A),
                borderWidth = 1.dp
            )
        )
    }
}

@Composable
private fun SetoranCard(
    transaction: Transaction,
    onClick: () -> Unit
) {
    val uiData = transaction.toUI()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = uiData.statusColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = uiData.status.uppercase(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = uiData.statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = uiData.methodIcon),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (transaction.method == "dijemput") "Dijemput" else "Antar Sendiri",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "ID: ${transaction.id.take(12)}...",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = uiData.tanggalWaktu,
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${uiData.itemCount} Item",
                        color = Color(0xFF0A2B6E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(text = "•", color = Color(0xFF0A2B6E))
                    Text(
                        text = "${"%.1f".format(uiData.totalBerat)} kg",
                        color = Color(0xFF0A2B6E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Text(
                    text = "Rp${String.format("%,d", uiData.totalHarga)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0A2B6E)
                )
            }
        }
    }
}

private suspend fun loadTransactions(
    context: android.content.Context,
    onLoading: (Boolean) -> Unit,
    onSuccess: (List<Transaction>) -> Unit,
    onError: (String) -> Unit
) {
    onLoading(true)
    try {
        val result = ApiService.getUserTransactions(context)
        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                val allTransactions = response.data.sortedByDescending { it.createdAt }
                onSuccess(allTransactions)
            } else {
                onError("Data transaksi kosong")
            }
        }
        result.onFailure { error ->
            onError(error.message ?: "Gagal memuat transaksi")
        }
    } catch (e: Exception) {
        onError(e.message ?: "Terjadi kesalahan")
    } finally {
        onLoading(false)
    }
}