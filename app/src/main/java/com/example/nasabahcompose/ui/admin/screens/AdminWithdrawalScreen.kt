package com.example.nasabahcompose.ui.admin.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.nasabahcompose.data.WithdrawalData
import com.example.nasabahcompose.data.getFormattedAmount
import com.example.nasabahcompose.data.getFormattedDate
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.components.RefreshableScreen
import com.example.nasabahcompose.ui.theme.LightGrayBg
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWithdrawalScreen(
    username: String,
    navController: NavController
) {
    var allWithdrawals by remember { mutableStateOf<List<WithdrawalData>>(emptyList()) }
    var filteredWithdrawals by remember { mutableStateOf<List<WithdrawalData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }
    var selectedWithdrawal by remember { mutableStateOf<WithdrawalData?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Statistics
    val berhasilCount = allWithdrawals.count { it.status.lowercase() == "berhasil" }
    val menungguCount = allWithdrawals.count { it.status.lowercase() in listOf("menunggu", "proses") }
    val gagalCount = allWithdrawals.count { it.status.lowercase() == "gagal" }

    suspend fun loadWithdrawals() {
        isLoading = true
        errorMessage = ""
        val result = ApiService.getAllWithdrawals(context)
        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                // Sort by newest first (created_at descending)
                allWithdrawals = response.data.sortedByDescending { it.createdAt }
                // Apply filter
                filteredWithdrawals = when (selectedFilter) {
                    "Menunggu" -> allWithdrawals.filter {
                        it.status.lowercase() in listOf("menunggu", "proses")
                    }
                    "Berhasil" -> allWithdrawals.filter { it.status.lowercase() == "berhasil" }
                    "Gagal" -> allWithdrawals.filter { it.status.lowercase() == "gagal" }
                    else -> allWithdrawals
                }
            } else {
                allWithdrawals = emptyList()
                filteredWithdrawals = emptyList()
                errorMessage = response.message ?: "Gagal memuat data"
            }
        }
        result.onFailure { e ->
            errorMessage = e.message ?: "Terjadi kesalahan"
            allWithdrawals = emptyList()
            filteredWithdrawals = emptyList()
        }
        isLoading = false
    }

    // Apply filter when selectedFilter changes
    LaunchedEffect(selectedFilter, allWithdrawals) {
        filteredWithdrawals = when (selectedFilter) {
            "Menunggu" -> allWithdrawals.filter {
                it.status.lowercase() in listOf("menunggu", "proses")
            }
            "Berhasil" -> allWithdrawals.filter { it.status.lowercase() == "berhasil" }
            "Gagal" -> allWithdrawals.filter { it.status.lowercase() == "gagal" }
            else -> allWithdrawals
        }
    }

    LaunchedEffect(Unit) {
        loadWithdrawals()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Permintaan Pencairan Dana",
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightGrayBg,
                    titleContentColor = Color.Black
                ),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        containerColor = LightGrayBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        RefreshableScreen(
            onRefresh = { loadWithdrawals() },
            showErrorSnackbar = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Error message card
                if (errorMessage.isNotEmpty()) {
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
                }

                // Statistics Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Berhasil",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Gray
                            )
                            Text(
                                text = if (isLoading) "..." else berhasilCount.toString().padStart(2, '0'),
                                fontSize = 36.sp,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Menunggu",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Gray
                            )
                            Text(
                                text = if (isLoading) "..." else menungguCount.toString().padStart(2, '0'),
                                fontSize = 36.sp,
                                color = Color(0xFFFF9800),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Gagal",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.Gray
                            )
                            Text(
                                text = if (isLoading) "..." else gagalCount.toString().padStart(2, '0'),
                                fontSize = 36.sp,
                                color = Color(0xFFF44336),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Filter Chips
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("Semua", "Menunggu", "Berhasil", "Gagal")) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = filter,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF0B1F5C),
                                selectedLabelColor = Color.White,
                                containerColor = Color.White,
                                labelColor = Color.Gray
                            )
                        )
                    }
                }

                // Content: Loading, Empty, or List
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF0B1F5C))
                    }
                } else if (filteredWithdrawals.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Tidak ada permintaan pencairan",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = when (selectedFilter) {
                                    "Menunggu" -> "Belum ada permintaan yang menunggu"
                                    "Berhasil" -> "Belum ada permintaan yang berhasil"
                                    "Gagal" -> "Belum ada permintaan yang ditolak"
                                    else -> "Belum ada nasabah yang mengajukan pencairan dana"
                                },
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(filteredWithdrawals) { withdrawal ->
                            WithdrawalItemCard(
                                withdrawal = withdrawal,
                                onClick = { selectedWithdrawal = it }
                            )
                        }
                    }
                }
            }
        }
    }

    // Detail Dialog
    selectedWithdrawal?.let { withdrawal ->
        WithdrawalDetailDialog(
            withdrawal = withdrawal,
            onDismiss = { selectedWithdrawal = null },
            onStatusChanged = {
                selectedWithdrawal = null
                scope.launch { loadWithdrawals() }
            }
        )
    }
}

@Composable
fun WithdrawalItemCard(
    withdrawal: WithdrawalData,
    onClick: (WithdrawalData) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("Loading...") }

    LaunchedEffect(withdrawal.nasabahId) {
        scope.launch {
            val result = ApiService.getUserById(context, withdrawal.nasabahId)
            result.onSuccess { response ->
                if (response.status == "SUCCESS" && response.data != null) {
                    username = response.data.username
                }
            }
            result.onFailure {
                username = "User ${withdrawal.nasabahId.take(8)}"
            }
        }
    }

    val statusColor = when (withdrawal.status.lowercase()) {
        "berhasil" -> Color(0xFF4CAF50)
        "gagal" -> Color(0xFFF44336)
        else -> Color(0xFFFF9800) // menunggu/proses
    }

    val statusText = when (withdrawal.status.lowercase()) {
        "berhasil" -> "Berhasil"
        "gagal" -> "Ditolak"
        "proses" -> "Menunggu"
        else -> "Menunggu"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(withdrawal) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = username,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = withdrawal.getFormattedAmount(),
                    fontSize = 18.sp,
                    color = Color(0xFF0B1F5C),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = withdrawal.getFormattedDate(),
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = statusColor.copy(alpha = 0.1f)
            ) {
                Text(
                    text = statusText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }
    }
}

@Composable
fun WithdrawalDetailDialog(
    withdrawal: WithdrawalData,
    onDismiss: () -> Unit,
    onStatusChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("Loading...") }
    var fullname by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    LaunchedEffect(withdrawal.nasabahId) {
        scope.launch {
            val result = ApiService.getUserById(context, withdrawal.nasabahId)
            result.onSuccess { response ->
                if (response.status == "SUCCESS" && response.data != null) {
                    username = response.data.username
                    fullname = response.data.fullname ?: ""
                }
            }
            result.onFailure {
                username = "User ${withdrawal.nasabahId.take(8)}"
            }
        }
    }

    val isProcessed = withdrawal.status.lowercase() in listOf("berhasil", "gagal")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Detail Pencairan Dana",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = Color(0xFFE9E9E9))
                Spacer(modifier = Modifier.height(16.dp))

                // Info rows
                DetailRow(label = "ID", value = withdrawal.id.take(8) + "...")
                DetailRow(label = "Username", value = username)
                if (fullname.isNotEmpty()) {
                    DetailRow(label = "Nama Lengkap", value = fullname)
                }
                DetailRow(label = "Jumlah", value = withdrawal.getFormattedAmount())
                DetailRow(label = "Tanggal", value = withdrawal.getFormattedDate())
                DetailRow(
                    label = "Status",
                    value = when (withdrawal.status.lowercase()) {
                        "berhasil" -> "Berhasil"
                        "gagal" -> "Ditolak"
                        else -> "Menunggu"
                    },
                    valueColor = when (withdrawal.status.lowercase()) {
                        "berhasil" -> Color(0xFF4CAF50)
                        "gagal" -> Color(0xFFF44336)
                        else -> Color(0xFFFF9800)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons (hanya untuk status menunggu/proses)
                if (!isProcessed) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isProcessing = true
                                scope.launch {
                                    val result = ApiService.updateWithdrawalStatus(
                                        context,
                                        withdrawal.id,
                                        "gagal"
                                    )
                                    result.onSuccess { response ->
                                        if (response.status == "SUCCESS") {
                                            Toast.makeText(
                                                context,
                                                "Permintaan ditolak",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onStatusChanged()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                response.message ?: "Gagal",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                    result.onFailure { e ->
                                        Toast.makeText(
                                            context,
                                            "Error: ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    isProcessing = false
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFF44336)
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                width = 1.5.dp,
                                brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFF44336))
                            ),
                            enabled = !isProcessing
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFFF44336)
                                )
                            } else {
                                Icon(Icons.Default.Close, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Tolak", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Button(
                            onClick = {
                                isProcessing = true
                                scope.launch {
                                    val result = ApiService.updateWithdrawalStatus(
                                        context,
                                        withdrawal.id,
                                        "berhasil"
                                    )
                                    result.onSuccess { response ->
                                        if (response.status == "SUCCESS") {
                                            Toast.makeText(
                                                context,
                                                "Permintaan disetujui",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            onStatusChanged()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                response.message ?: "Gagal",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                    result.onFailure { e ->
                                        Toast.makeText(
                                            context,
                                            "Error: ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    isProcessing = false
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            enabled = !isProcessing
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Terima", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Close button
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tutup",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color = Color.Black
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 14.sp,
            color = valueColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}