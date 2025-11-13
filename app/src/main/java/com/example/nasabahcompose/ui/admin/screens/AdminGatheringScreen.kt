package com.example.nasabahcompose.ui.admin.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Liquor
import androidx.compose.material.icons.outlined.Shield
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
import com.example.nasabahcompose.data.UserCache
import com.example.nasabahcompose.data.TransactionDetailRequest
import com.example.nasabahcompose.data.TrashInfoCache
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.data.WasteItem
import com.example.nasabahcompose.data.WasteItemData
import com.example.nasabahcompose.data.TransactionContext
import com.example.nasabahcompose.ui.components.ConfirmationDialog
import com.example.nasabahcompose.ui.components.ErrorDialog
import com.example.nasabahcompose.ui.components.LoadingDialog
import com.example.nasabahcompose.ui.components.SuccessDialog
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminGatheringScreen(
    username: String,
    navController: NavController,
    wasteDataJson: String? = null,
    transactionContextJson: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val wasteItems = remember(wasteDataJson) {
        if (wasteDataJson != null && wasteDataJson != "null") {
            try {
                val decoded = URLDecoder.decode(wasteDataJson, StandardCharsets.UTF_8.toString())
                android.util.Log.d("AdminGatheringScreen", "✅ Decoded wasteData: $decoded")

                val dataItems = Gson().fromJson(decoded, Array<WasteItemData>::class.java).toList()

                dataItems.map { data ->
                    val icon = when {
                        data.name.contains("kertas", ignoreCase = true) ->
                            Icons.AutoMirrored.Outlined.Article
                        data.name.contains("plastik", ignoreCase = true) ||
                                data.name.contains("botol", ignoreCase = true) ->
                            Icons.Outlined.Liquor
                        data.name.contains("elektronik", ignoreCase = true) ->
                            Icons.Outlined.DesktopWindows
                        data.name.contains("besi", ignoreCase = true) ||
                                data.name.contains("logam", ignoreCase = true) ->
                            Icons.Outlined.Shield
                        else -> Icons.Outlined.Liquor
                    }

                    WasteItem(
                        id = data.id,
                        name = data.name,
                        pricePerKg = data.pricePerKg,
                        icon = icon,
                        quantity = data.quantity
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("AdminGatheringScreen", "Failed to parse waste data", e)
                emptyList()
            }
        } else emptyList()
    }

    val transactionContext = remember(transactionContextJson) {
        if (transactionContextJson != null && transactionContextJson != "null") {
            try {
                val decoded = URLDecoder.decode(transactionContextJson, StandardCharsets.UTF_8.toString())
                Gson().fromJson(decoded, TransactionContext::class.java)
            } catch (e: Exception) {
                android.util.Log.e("AdminGatheringScreen", "Failed to parse context", e)
                TransactionContext(null, false)
            }
        } else TransactionContext(null, false)
    }

    val displayUsername = remember(transactionContext) {
        if (transactionContext.fromPickup && transactionContext.transaction != null)
            UserCache.get(transactionContext.transaction.userId)
        else ""
    }

    val deliveryMethod = remember(transactionContext) {
        if (transactionContext.fromPickup && transactionContext.transaction != null)
            if (transactionContext.transaction.method == "dijemput") "Dijemput" else "Antar Sendiri"
        else ""
    }

    val currentDateTime = remember {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID"))
        sdf.format(Date())
    }

    var selectedDateText by remember {
        mutableStateOf(if (transactionContext.fromPickup) currentDateTime.split(" ")[0] else "")
    }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> selectedImageUri = uri }

    var judulInput by remember { mutableStateOf("") }

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showLoadingDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val totalBerat = remember(wasteItems) {
        wasteItems.sumOf { it.quantity }
    }

    val totalHarga = remember(wasteItems) {
        wasteItems.sumOf { it.quantity * it.pricePerKg }
    }

    val totalPoints = totalHarga.toInt()

    LaunchedEffect(wasteItems, totalHarga, totalPoints) {
        android.util.Log.d("AdminGatheringScreen", "✅ WasteItems count: ${wasteItems.size}")
        android.util.Log.d("AdminGatheringScreen", "✅ Total Berat: $totalBerat kg")
        android.util.Log.d("AdminGatheringScreen", "✅ Total Harga: Rp $totalHarga")
        android.util.Log.d("AdminGatheringScreen", "✅ Total Points: $totalPoints Poin")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Informasi Pengumpulan", fontWeight = FontWeight.Medium)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF5F5F5),
                    titleContentColor = Color.Black
                )
            )
        },
        containerColor = Color(0xFFF5F5F5)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                if (transactionContext.fromPickup) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Informasi Nasabah", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0B1D51))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Username", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(displayUsername, fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Metode Pengantaran", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (deliveryMethod == "Dijemput") Color(0xFFE3F2FD) else Color(0xFFE8F5E9)
                            ) {
                                Text(
                                    deliveryMethod,
                                    fontSize = 16.sp,
                                    color = if (deliveryMethod == "Dijemput") Color(0xFF1976D2) else Color(0xFF388E3C),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Detail Pengumpulan", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0B1D51))
                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Judul", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = judulInput,
                            onValueChange = { judulInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Masukkan judul pengumpulan", color = Color.Gray) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFF5F5F5),
                                unfocusedContainerColor = Color(0xFFF5F5F5),
                                focusedBorderColor = Color(0xFF0B1D51),
                                unfocusedBorderColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Tanggal", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = selectedDateText,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (!transactionContext.fromPickup) showDatePicker = true },
                            placeholder = { Text("Pilih tanggal", color = Color.Gray) },
                            trailingIcon = {
                                IconButton(onClick = { if (!transactionContext.fromPickup) showDatePicker = true }) {
                                    Icon(Icons.Outlined.DateRange, contentDescription = "Pilih Tanggal", tint = Color(0xFF0B1D51))
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            enabled = !transactionContext.fromPickup,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledContainerColor = Color(0xFFF5F5F5),
                                disabledBorderColor = Color.Transparent,
                                disabledTextColor = Color.Black,
                                focusedContainerColor = Color(0xFFF5F5F5),
                                unfocusedContainerColor = Color(0xFFF5F5F5),
                                focusedBorderColor = Color(0xFF0B1D51),
                                unfocusedBorderColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                        Text("Gambar (Opsional)", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = selectedImageUri?.lastPathSegment ?: "",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { imagePickerLauncher.launch("image/*") },
                            placeholder = { Text("Pilih gambar", color = Color.Gray) },
                            trailingIcon = {
                                IconButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                                    Icon(Icons.Outlined.Image, contentDescription = "Pilih Gambar", tint = Color(0xFF0B1D51))
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledContainerColor = Color(0xFFF5F5F5),
                                disabledBorderColor = Color.Transparent,
                                disabledTextColor = Color.Black,
                                focusedContainerColor = Color(0xFFF5F5F5),
                                unfocusedContainerColor = Color(0xFFF5F5F5),
                                focusedBorderColor = Color(0xFF0B1D51),
                                unfocusedBorderColor = Color.Transparent
                            )
                        )
                    }
                }

                if (wasteItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Rincian Sampah", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0B1D51))
                            Spacer(modifier = Modifier.height(16.dp))
                            wasteItems.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "%.1f kg × Rp ${String.format("%,d", item.pricePerKg.toInt())}".format(item.quantity),
                                            fontSize = 13.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Text(
                                        "Rp ${String.format("%,d", (item.quantity * item.pricePerKg).toInt())}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0B1D51)
                                    )
                                }
                                if (index < wasteItems.size - 1) Divider(color = Color.LightGray.copy(alpha = 0.3f))
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color(0xFF0B1D51).copy(alpha = 0.3f), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Total Berat", fontSize = 14.sp, color = Color.Gray)
                                    Text("%.1f kg".format(totalBerat), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0B1D51))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total Harga", fontSize = 14.sp, color = Color.Gray)
                                    Text("Rp ${String.format("%,d", totalHarga.toInt())}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF66BB6A))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        when {
                            judulInput.isBlank() -> {
                                errorMessage = "Judul pengumpulan harus diisi"
                                showErrorDialog = true
                            }
                            selectedDateText.isBlank() -> {
                                errorMessage = "Tanggal pengumpulan harus dipilih"
                                showErrorDialog = true
                            }
                            wasteItems.isEmpty() -> {
                                errorMessage = "Belum ada data sampah yang diinput"
                                showErrorDialog = true
                            }
                            else -> {
                                showConfirmDialog = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0B1D51),
                        contentColor = Color.White
                    )
                ) {
                    Text("Selesai", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val localDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                            selectedDateText = localDate.format(formatter)
                        }
                        showDatePicker = false
                    }) { Text("OK") }
                },
                dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
            ) { DatePicker(state = datePickerState) }
        }

        ConfirmationDialog(
            title = "Konfirmasi Transaksi",
            message = "Pastikan data transaksi sudah benar.\n\nTotal: Rp ${String.format("%,d", totalHarga.toInt())}\nBerat: %.1f kg\n\nLanjutkan?".format(totalBerat),
            confirmText = "Ya, Lanjutkan",
            dismissText = "Periksa Lagi",
            isVisible = showConfirmDialog,
            onConfirm = {
                showConfirmDialog = false
                showLoadingDialog = true

                scope.launch {
                    try {
                        if (transactionContext.fromPickup && transactionContext.transaction != null) {
                            val transactionId = transactionContext.transaction.id
                            val userId = transactionContext.transaction.userId

                            android.util.Log.d("AdminGatheringScreen", "✅ Processing transaction $transactionId")

                            var hasError = false
                            var errorDetail = ""

                            wasteItems.forEach { item ->
                                if (!hasError) {
                                    val result = ApiService.updateDetailWeight(
                                        context = context,
                                        detailId = item.id,
                                        weightKg = item.quantity.toFloat()
                                    )

                                    result.onFailure { e ->
                                        android.util.Log.e("AdminGatheringScreen", "❌ Failed ${item.name}: ${e.message}")
                                        hasError = true
                                        errorDetail = item.name
                                        errorMessage = "Gagal memperbarui berat ${item.name}. Silakan coba lagi."
                                    }
                                }
                            }

                            if (!hasError) {
                                val statusResult = ApiService.updateTransactionStatus(
                                    context = context,
                                    transactionId = transactionId,
                                    newStatus = "berhasil"
                                )

                                statusResult.onSuccess {
                                    android.util.Log.d("AdminGatheringScreen", "✅ Transaction completed!")
                                    showLoadingDialog = false
                                    showSuccessDialog = true
                                }

                                statusResult.onFailure { e ->
                                    android.util.Log.e("AdminGatheringScreen", "❌ Status update failed: ${e.message}")
                                    showLoadingDialog = false
                                    errorMessage = "Gagal menyelesaikan transaksi. Silakan coba lagi."
                                    showErrorDialog = true
                                }
                            } else {
                                showLoadingDialog = false
                                showErrorDialog = true
                            }
                        } else {
                            showLoadingDialog = false
                            showSuccessDialog = true
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("AdminGatheringScreen", "❌ Unexpected error: ${e.message}")
                        showLoadingDialog = false
                        errorMessage = "Terjadi kesalahan tidak terduga. Silakan coba lagi."
                        showErrorDialog = true
                    }
                }
            },
            onDismiss = {
                showConfirmDialog = false
            }
        )

        LoadingDialog(
            message = "Memproses transaksi...",
            isVisible = showLoadingDialog
        )

        SuccessDialog(
            title = "Transaksi Berhasil!",
            message = "Data pengumpulan sampah telah berhasil diproses dan poin telah ditambahkan ke nasabah.",
            buttonText = "Selesai",
            isVisible = showSuccessDialog,
            onDismiss = {
                showSuccessDialog = false
                navController.navigate("admin_pickup") {
                    popUpTo("admin_pickup") { inclusive = true }
                }
            }
        )

        ErrorDialog(
            title = "Transaksi Gagal",
            message = errorMessage,
            buttonText = "Tutup",
            isVisible = showErrorDialog,
            onDismiss = {
                showErrorDialog = false
            }
        )
    }
}