package com.example.nasabahcompose.ui.admin.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.Transaction
import com.example.nasabahcompose.data.TrashInfoCache
import com.example.nasabahcompose.data.UserCache
import com.example.nasabahcompose.data.toUI
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.components.*
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPickUpDetailScreen(
    transactionId: String,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var transaction by remember { mutableStateOf<Transaction?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    // Dialog states
    var showLoadingDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    // Load function
    suspend fun loadTransactionDetail() {
        isLoading = true
        errorMessage = ""
        loadTransactionDetailData(
            context = context,
            transactionId = transactionId,
            onLoading = { isLoading = it },
            onSuccess = { transaction = it },
            onError = { errorMessage = it }
        )
    }

    LaunchedEffect(transactionId) {
        loadTransactionDetail()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Transaksi", fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF5F5F5),
                    titleContentColor = Color.Black
                ),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        containerColor = Color(0xFFF5F5F5),
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        RefreshableScreen(
            onRefresh = { loadTransactionDetail() },
            showErrorSnackbar = true
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF0B1D51))
                        }
                    }

                    errorMessage.isNotEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            // Error card
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFFEBEE)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        errorMessage,
                                        color = Color(0xFFC62828),
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { errorMessage = "" }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Dismiss",
                                            tint = Color(0xFFC62828)
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        "Gagal memuat detail transaksi",
                                        color = Color.Red,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                loadTransactionDetail()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF0B1D51)
                                        )
                                    ) {
                                        Text("Coba Lagi")
                                    }
                                }
                            }
                        }
                    }

                    transaction != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                                .verticalScroll(rememberScrollState())
                        ) {
                            TransactionDetailContent(
                                transaction = transaction!!,
                                navController = navController,
                                onShowLoading = { showLoadingDialog = true },
                                onHideLoading = { showLoadingDialog = false },
                                onShowSuccess = { msg ->
                                    successMessage = msg
                                    showSuccessDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Loading Dialog
    LoadingDialog(
        message = "Memproses...",
        isVisible = showLoadingDialog
    )

    // Success Dialog
    SuccessDialog(
        title = "Berhasil!",
        message = successMessage,
        buttonText = "OK",
        isVisible = showSuccessDialog,
        onDismiss = {
            showSuccessDialog = false
            successMessage = ""
            navController.popBackStack()
        }
    )
}

@Composable
fun TransactionDetailContent(
    transaction: Transaction,
    navController: NavController,
    onShowLoading: () -> Unit,
    onHideLoading: () -> Unit,
    onShowSuccess: (String) -> Unit
) {
    val uiData = transaction.toUI()
    val displayUsername = UserCache.get(transaction.userId)

    val displayAddress = if (transaction.address.startsWith("ANTAR SENDIRI", ignoreCase = true)) {
        "Nasabah datang langsung ke lokasi"
    } else {
        transaction.address
    }

    val isAntarSendiri = displayAddress.contains("datang langsung", ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        StatusCard(
            status = uiData.status,
            statusColor = uiData.statusColor,
            method = if (transaction.method == "dijemput") "Dijemput" else "Antar Sendiri"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TransactionInfoCard(
            transactionId = transaction.id,
            username = displayUsername,
            tanggalWaktu = uiData.tanggalWaktu
        )

        Spacer(modifier = Modifier.height(16.dp))

        DeliveryInfoCard(
            address = displayAddress,
            phoneNumber = transaction.phoneNumber,
            method = if (transaction.method == "dijemput") "Dijemput" else "Antar Sendiri",
            isAntarSendiri = isAntarSendiri
        )

        Spacer(modifier = Modifier.height(16.dp))

        TrashItemsCard(items = uiData.items)

        Spacer(modifier = Modifier.height(16.dp))

        SummaryCard(
            totalItems = uiData.itemCount,
            totalBerat = uiData.totalBerat,
            totalHarga = uiData.totalHarga
        )

        Spacer(modifier = Modifier.height(24.dp))

        ActionButton(
            transaction = transaction,
            navController = navController,
            onShowLoading = onShowLoading,
            onHideLoading = onHideLoading,
            onShowSuccess = onShowSuccess
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun StatusCard(status: String, statusColor: Color, method: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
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
                    tint = Color(0xFF0B1D51),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = method,
                    fontSize = 14.sp,
                    color = Color(0xFF0B1D51),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun TransactionInfoCard(transactionId: String, username: String, tanggalWaktu: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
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
                color = Color(0xFF0B1D51)
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(
                icon = Icons.Default.Person,
                label = "Nasabah",
                value = username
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
                            text = "ID Transaksi",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = transactionId,
                            fontSize = 14.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeliveryInfoCard(
    address: String,
    phoneNumber: String,
    method: String,
    isAntarSendiri: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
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
                color = Color(0xFF0B1D51)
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
                        color = if (isAntarSendiri) Color(0xFF66BB6A) else Color.Black,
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
fun TrashItemsCard(items: List<com.example.nasabahcompose.data.TransactionItemUI>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Detail Sampah",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0B1D51)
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
fun TrashItemRow(jenisSampah: String, berat: Float, harga: Int, icon: Int) {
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
                    tint = Color(0xFF0B1D51),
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
                    color = Color.Black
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
            color = Color(0xFF0B1D51)
        )
    }
}

@Composable
fun SummaryCard(totalItems: Int, totalBerat: Float, totalHarga: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1D51)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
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
fun ActionButton(
    transaction: Transaction,
    navController: NavController,
    onShowLoading: () -> Unit,
    onHideLoading: () -> Unit,
    onShowSuccess: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }

    when (transaction.status.lowercase()) {
        "menunggu" -> {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        onShowLoading()
                        scope.launch {
                            delay(500)
                            val transactionJson = Gson().toJson(transaction)
                            val encodedTransaction = URLEncoder.encode(
                                transactionJson,
                                StandardCharsets.UTF_8.toString()
                            )
                            navController.navigate("admin_add/$encodedTransaction")
                            onHideLoading()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1D51)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Proses Transaksi", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }

                OutlinedButton(
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(1.dp, Color.Red),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Tolak Transaksi", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }

    if (showConfirmDialog) {
        ConfirmationDialog(
            title = "Tolak Transaksi?",
            message = "Transaksi ini akan dihapus permanen. Lanjutkan?",
            confirmText = "Tolak",
            dismissText = "Batal",
            isVisible = showConfirmDialog,
            onConfirm = {
                showConfirmDialog = false
                onShowLoading()
                scope.launch {
                    val result = ApiService.deleteTransaction(context, transaction.id)
                    result.onSuccess {
                        delay(500)
                        onHideLoading()
                        onShowSuccess("Transaksi berhasil ditolak")
                    }
                    result.onFailure { e ->
                        onHideLoading()
                        android.util.Log.e("ActionButton", "Delete failed: ${e.message}")
                    }
                }
            },
            onDismiss = { showConfirmDialog = false }
        )
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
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
                color = Color.Black,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private suspend fun loadTransactionDetailData(
    context: Context,
    transactionId: String,
    onLoading: (Boolean) -> Unit,
    onSuccess: (Transaction) -> Unit,
    onError: (String) -> Unit
) {
    onLoading(true)
    try {
        val result = ApiService.getTransactionById(context, transactionId)
        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                val transaction = response.data

                val userId = transaction.userId
                val cachedUsername = UserCache.get(userId)
                if (cachedUsername == userId.take(8)) {
                    fetchAndCacheUsername(context, userId)
                }

                val uniqueTrashIds = transaction.details.map { it.trashInfoId }.distinct()
                uniqueTrashIds.forEach { trashId ->
                    if (TrashInfoCache.get(trashId) == null) {
                        android.util.Log.d("AdminPickUpDetail", "TrashInfoCache miss for: $trashId")
                    }
                }

                onSuccess(transaction)
            } else {
                onError("Data transaksi tidak ditemukan")
            }
        }
        result.onFailure { error ->
            onError(error.message ?: "Gagal memuat detail transaksi")
        }
    } catch (e: Exception) {
        onError(e.message ?: "Terjadi kesalahan")
    } finally {
        onLoading(false)
    }
}

private suspend fun fetchAndCacheUsername(context: Context, userId: String) {
    try {
        val result = ApiService.getUserDetail(context, userId)
        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                UserCache.put(userId, response.data.username)
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("AdminPickUpDetail", "Error fetching username", e)
    }
}