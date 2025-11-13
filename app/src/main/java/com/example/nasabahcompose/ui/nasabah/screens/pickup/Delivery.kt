package com.example.nasabahcompose.ui.nasabah.screens.pickup

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.PickupDetail
import com.example.nasabahcompose.data.TrashItem
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.components.LoadingDialog
import com.example.nasabahcompose.ui.components.RefreshableScreen
import com.example.nasabahcompose.ui.nasabah.components.commons.CommonHeader
import com.example.nasabahcompose.ui.nasabah.components.commons.WarningAlertDialog
import com.example.nasabahcompose.ui.nasabah.components.deliver.DatePickerField
import com.example.nasabahcompose.ui.nasabah.components.deliver.JenisSampahCard
import com.example.nasabahcompose.ui.nasabah.components.deliver.LocationCard
import com.example.nasabahcompose.ui.nasabah.components.deliver.TimePickerField
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun DeliveryScreen(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }

    var trashItems by remember { mutableStateOf<List<TrashItem>>(emptyList()) }
    var isLoadingTrash by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val trashWeights = remember { mutableStateMapOf<String, Float>() }

    var showWarningDialog by remember { mutableStateOf(false) }
    var warningMessage by remember { mutableStateOf("") }

    // ✅ Loading dialog state untuk proses navigasi
    var isNavigating by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Function untuk load trash items
    suspend fun loadTrashItems() {
        try {
            isLoadingTrash = true
            errorMessage = null

            val result = ApiService.getAllTrash(context)
            result.onSuccess { response ->
                trashItems = response.data ?: emptyList()
                isLoadingTrash = false
                Log.d("DeliveryScreen", "Loaded ${trashItems.size} trash items")
            }
            result.onFailure { error ->
                errorMessage = error.message
                isLoadingTrash = false
            }
        } catch (e: Exception) {
            errorMessage = e.message
            isLoadingTrash = false
        }
    }

    LaunchedEffect(Unit) {
        loadTrashItems()
    }

    // ✅ Warning dialog
    WarningAlertDialog(
        showDialog = showWarningDialog,
        onDismiss = { showWarningDialog = false },
        message = warningMessage
    )

    // ✅ Loading dialog untuk proses navigasi
    LoadingDialog(
        message = "Memproses data...",
        isVisible = isNavigating
    )

    // ✅ Wrap dengan RefreshableScreen
    RefreshableScreen(
        onRefresh = {
            loadTrashItems()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F2F2))
                .statusBarsPadding()
        ) {
            // Header - Selalu di top
            CommonHeader(
                title = "Antar Sendiri",
                navController = navController
            )

            // Content Area dengan weight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    isLoadingTrash -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF0A2B6E))
                        }
                    }
                    errorMessage != null -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Gagal memuat data sampah", color = Color.Red, fontSize = 16.sp)
                                Text(errorMessage ?: "", color = Color.Gray, fontSize = 14.sp)
                            }
                        }
                    }
                    else -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(horizontal = 24.dp)
                                .padding(top = 16.dp, bottom = 90.dp)
                        ) {
                            LocationCard()
                            Spacer(modifier = Modifier.height(24.dp))

                            Text("Detail Penjemputan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            DatePickerField(
                                selectedDate = selectedDate,
                                onDateSelected = { selectedDate = it }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            TimePickerField(
                                selectedTime = selectedTime,
                                onTimeSelected = { selectedTime = it }
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                            Text("Jenis Sampah", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            trashItems.forEach { trashItem ->
                                val iconRes = when {
                                    trashItem.trash.contains("plastik", ignoreCase = true) -> R.drawable.botol
                                    trashItem.trash.contains("kardus", ignoreCase = true) -> R.drawable.kardus2
                                    trashItem.trash.contains("kertas", ignoreCase = true) -> R.drawable.kertas
                                    else -> R.drawable.kardus2
                                }

                                JenisSampahCard(
                                    trashItem = trashItem,
                                    iconRes = iconRes,
                                    onWeightChanged = { weight, _ ->
                                        if (weight > 0) {
                                            trashWeights[trashItem.trash] = weight
                                        } else {
                                            trashWeights.remove(trashItem.trash)
                                        }
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Button fixed di bottom
                        if (!isLoadingTrash && errorMessage == null) {
                            Button(
                                onClick = {
                                    val totalWeight = trashWeights.values.sum()
                                    when {
                                        totalWeight == 0f -> {
                                            warningMessage = "Mohon pilih minimal satu jenis sampah dan masukkan beratnya."
                                            showWarningDialog = true
                                        }
                                        totalWeight < 1f -> {
                                            warningMessage = "Total berat sampah minimal 1 kg."
                                            showWarningDialog = true
                                        }
                                        selectedDate.isEmpty() -> {
                                            warningMessage = "Mohon pilih tanggal pengantaran."
                                            showWarningDialog = true
                                        }
                                        selectedTime.isEmpty() -> {
                                            warningMessage = "Mohon pilih waktu pengantaran."
                                            showWarningDialog = true
                                        }
                                        else -> {
                                            scope.launch {
                                                try {
                                                    // ✅ Tampilkan loading dialog
                                                    isNavigating = true

                                                    // Delay kecil agar loading dialog sempat muncul
                                                    kotlinx.coroutines.delay(100)

                                                    val listSampah = trashWeights.map { (jenis, berat) ->
                                                        val trashItem = trashItems.find { it.trash == jenis }
                                                        val hargaPerKg = trashItem?.price?.toIntOrNull() ?: 0
                                                        val totalHarga = (berat * hargaPerKg).toInt()
                                                        Triple(jenis, berat, totalHarga)
                                                    }

                                                    val pickupDetail = PickupDetail(
                                                        tanggalWaktu = "$selectedDate, $selectedTime",
                                                        listSampah = listSampah
                                                    )

                                                    val gson = Gson()
                                                    val dataJson = gson.toJson(pickupDetail)
                                                    val encodedData = URLEncoder.encode(
                                                        dataJson,
                                                        StandardCharsets.UTF_8.toString()
                                                    )

                                                    Log.d("DeliveryScreen", "Navigating to pengantaran with data: $dataJson")

                                                    // Delay kecil lagi untuk UX yang lebih baik
                                                    kotlinx.coroutines.delay(300)

                                                    // ✅ Sembunyikan loading sebelum navigasi
                                                    isNavigating = false
                                                    navController.navigate("pengantaran/$encodedData")
                                                } catch (e: Exception) {
                                                    isNavigating = false
                                                    Log.e("DeliveryScreen", "Error preparing data: ${e.message}", e)
                                                    warningMessage = "Terjadi kesalahan: ${e.message}"
                                                    showWarningDialog = true
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 24.dp, vertical = 20.dp)
                                    .navigationBarsPadding()
                                    .imePadding()
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF0A2B6E)),
                                shape = RoundedCornerShape(25.dp),
                                enabled = !isNavigating
                            ) {
                                Text("Selanjutnya", color = Color.White, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}