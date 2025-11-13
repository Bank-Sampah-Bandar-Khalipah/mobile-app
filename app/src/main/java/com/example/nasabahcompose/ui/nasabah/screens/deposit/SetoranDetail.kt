package com.example.nasabahcompose.ui.nasabah.screens.deposit

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.Transaction
import com.example.nasabahcompose.data.TransactionItemUI
import com.example.nasabahcompose.data.toUI
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.nasabah.components.commons.CommonHeader
import kotlinx.coroutines.launch

@Composable
fun RincianLaporanScreen(
    navController: NavController,
    idLaporan: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var transaction by remember { mutableStateOf<Transaction?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(idLaporan) {
        scope.launch {
            try {
                // 1. Load trash info untuk populate cache
                val trashResult = ApiService.getTrashInfo(context)
                trashResult.onSuccess { trashResponse ->
                    if (trashResponse.status == "SUCCESS" && trashResponse.data != null) {
                        com.example.nasabahcompose.data.TrashInfoCache.putAll(trashResponse.data)
                        Log.d("RincianLaporan", "Trash cache populated with ${trashResponse.data.size} items")
                    }
                }

                // 2. Load transaction detail
                val result = ApiService.getTransactionById(context, idLaporan)
                result.onSuccess { response ->
                    if (response.status == "SUCCESS" && response.data != null) {
                        transaction = response.data
                        isLoading = false
                    } else {
                        errorMessage = "Data tidak ditemukan"
                        isLoading = false
                    }
                }
                result.onFailure { error ->
                    errorMessage = error.message
                    isLoading = false
                }
            } catch (e: Exception) {
                errorMessage = e.message
                isLoading = false
            }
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
                title = "Laporan Setoran Sampah",
                navController = navController,
                backgroundColor = Color(0xFFF4F2F2)
            )

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF0A2B6E),
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Memuat data...",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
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
                                    painter = painterResource(id = R.drawable.ic_report),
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
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                transaction != null -> {
                    TransactionDetailContent(transaction = transaction!!)
                }
            }
        }
    }
}

@Composable
private fun TransactionDetailContent(transaction: Transaction) {
    val uiData = transaction.toUI()

    // Process alamat untuk display
    val displayAddress = if (transaction.address.startsWith("ANTAR SENDIRI", ignoreCase = true)) {
        "Nasabah datang langsung ke Bank Sampah"
    } else {
        transaction.address
    }
    val isAntarSendiri = displayAddress.contains("datang langsung", ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Status & Method Card
        StatusMethodCard(
            status = uiData.status,
            statusColor = uiData.statusColor,
            method = if (transaction.method == "dijemput") "Dijemput" else "Antar Sendiri"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Transaction Info Card
        TransactionInfoCard(
            transactionId = transaction.id,
            tanggalWaktu = uiData.tanggalWaktu
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Delivery Info Card (Alamat & No HP)
        DeliveryInfoCard(
            address = displayAddress,
            phoneNumber = transaction.phoneNumber,
            isAntarSendiri = isAntarSendiri
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Trash Items Card
        TrashItemsCard(items = uiData.items)

        Spacer(modifier = Modifier.height(16.dp))

        // Summary Card
        SummaryCard(
            totalItems = uiData.itemCount,
            totalBerat = uiData.totalBerat,
            totalHarga = uiData.totalHarga
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun StatusMethodCard(status: String, statusColor: Color, method: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = statusColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = status.uppercase(),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = statusColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = Color(0xFF0A2B6E),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = method,
                    fontSize = 14.sp,
                    color = Color(0xFF0A2B6E),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun TransactionInfoCard(transactionId: String, tanggalWaktu: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Informasi Transaksi",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A2B6E)
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(
                icon = Icons.Default.Person,
                label = "Nama Petugas",
                value = "Admin Bank Sampah"
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(
                icon = Icons.Default.CalendarToday,
                label = "Tanggal & Waktu",
                value = tanggalWaktu
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_cart),
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ID Laporan",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = transactionId,
                            fontSize = 13.sp,
                            color = Color(0xFF212121),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryInfoCard(
    address: String,
    phoneNumber: String,
    isAntarSendiri: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Informasi Pengiriman",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A2B6E)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (isAntarSendiri) Color(0xFF66BB6A) else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Alamat",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = address,
                        fontSize = 14.sp,
                        color = if (isAntarSendiri) Color(0xFF66BB6A) else Color(0xFF212121),
                        fontWeight = if (isAntarSendiri) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }

            if (!isAntarSendiri) {
                Spacer(modifier = Modifier.height(12.dp))

                InfoRow(
                    icon = Icons.Default.Phone,
                    label = "No. Telepon",
                    value = phoneNumber
                )
            }
        }
    }
}

@Composable
private fun TrashItemsCard(items: List<TransactionItemUI>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Daftar Sampah",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A2B6E)
            )

            Spacer(modifier = Modifier.height(16.dp))

            items.forEachIndexed { index, item ->
                TrashItemRow(
                    jenisSampah = item.jenisSampah,
                    berat = item.berat,
                    harga = item.harga,
                    icon = item.icon
                )

                if (index < items.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun TrashItemRow(jenisSampah: String, berat: Float, harga: Int, icon: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFD6E3FF)
            ) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = null,
                    tint = Color(0xFF0A2B6E),
                    modifier = Modifier
                        .size(40.dp)
                        .padding(8.dp)
                )
            }

            Column {
                Text(
                    text = jenisSampah,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF212121)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "%.1f kg".format(berat),
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Text(
            text = "Rp ${String.format("%,d", harga)}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0A2B6E)
        )
    }
}

@Composable
private fun SummaryCard(totalItems: Int, totalBerat: Float, totalHarga: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2B6E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Ringkasan",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Item",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = "$totalItems Item",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Berat",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    text = "%.1f kg".format(totalBerat),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.3f))

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Harga",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Rp ${String.format("%,d", totalHarga)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF66BB6A)
                )
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color(0xFF212121),
                fontWeight = FontWeight.Medium
            )
        }
    }
}