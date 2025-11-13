package com.example.nasabahcompose.ui.admin.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.Transaction
import com.example.nasabahcompose.data.TransactionContext
import com.example.nasabahcompose.data.TrashInfoCache
import com.example.nasabahcompose.data.WasteItemData
import com.example.nasabahcompose.network.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class EditableTransactionDetail(
    val detailId: String,
    val trashInfoId: String,
    val jenisSampah: String,
    val originalWeight: Float,
    val newWeight: Float,
    val pricePerKg: Int
)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddScreen(
    username: String,
    navController: NavController,
    transactionJson: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val result = ApiService.getTrashInfo(context)
            result.onSuccess { response ->
                if (response.status == "SUCCESS" && response.data != null) {
                    TrashInfoCache.putAll(response.data)
                    android.util.Log.d("AdminAddScreen", "✅ Trash cache loaded: ${response.data.size} items")
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("AdminAddScreen", "Failed to load trash cache", e)
        }
    }

    val transaction = remember(transactionJson) {
        if (transactionJson != null && transactionJson != "null") {
            try {
                val decoded = URLDecoder.decode(transactionJson, StandardCharsets.UTF_8.toString())
                Gson().fromJson(decoded, Transaction::class.java)
            } catch (e: Exception) {
                android.util.Log.e("AdminAddScreen", "Failed to parse transaction", e)
                null
            }
        } else null
    }

    var editedDetails by remember {
        mutableStateOf<List<EditableTransactionDetail>>(
            transaction?.details?.map { detail ->
                EditableTransactionDetail(
                    detailId = detail.id, // ✅ INI ID DETAIL TRANSACTION
                    trashInfoId = detail.trashInfoId,
                    jenisSampah = if (!detail.jenisSampah.isNullOrEmpty()) {
                        detail.jenisSampah
                    } else {
                        TrashInfoCache.get(detail.trashInfoId) ?: "Sampah"
                    },
                    originalWeight = detail.weightKg,
                    newWeight = detail.weightKg,
                    pricePerKg = (detail.subtotal / detail.weightKg).toInt()
                )
            } ?: emptyList()
        )
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val totalBerat = remember(editedDetails) {
        editedDetails.sumOf { it.newWeight.toDouble() }.toFloat()
    }

    val totalHarga = remember(editedDetails) {
        editedDetails.sumOf { (it.newWeight * it.pricePerKg).toDouble() }.toFloat()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Berat Sampah", fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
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
                .padding(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_info),
                        contentDescription = null,
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        "Edit berat sampah sesuai kondisi aktual. Tidak bisa menambah/menghapus item.",
                        fontSize = 13.sp,
                        color = Color(0xFF1976D2)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            editedDetails.forEachIndexed { index: Int, detail: EditableTransactionDetail ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    detail.jenisSampah,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0B1D51)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Rp ${String.format("%,d", detail.pricePerKg)}/kg",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF5F5F5)
                            ) {
                                Text(
                                    "Original: %.1f kg".format(detail.originalWeight),
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = if (detail.newWeight > 0f) detail.newWeight.toString() else "",
                                onValueChange = { input ->
                                    val newWeight = input.toFloatOrNull() ?: 0f
                                    if (newWeight >= 0) {
                                        editedDetails = editedDetails.toMutableList().apply {
                                            this[index] = detail.copy(newWeight = newWeight)
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                label = { Text("Berat Baru (kg)") },
                                placeholder = { Text("0.0") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF5F5F5),
                                    unfocusedContainerColor = Color(0xFFF5F5F5),
                                    focusedBorderColor = Color(0xFF0B1D51),
                                    unfocusedBorderColor = Color.Transparent
                                )
                            )

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF66BB6A).copy(alpha = 0.1f)
                            ) {
                                Text(
                                    "Rp ${String.format("%,d", (detail.newWeight * detail.pricePerKg).toInt())}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF66BB6A),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }

                if (index < editedDetails.size - 1) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1D51)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Ringkasan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Berat", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                        Text(
                            "%.1f kg".format(totalBerat),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Harga", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
                        Text(
                            "Rp ${String.format("%,d", totalHarga.toInt())}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF66BB6A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        errorMessage ?: "",
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = {
                    if (editedDetails.any { it.newWeight <= 0 }) {
                        errorMessage = "Semua berat harus lebih dari 0 kg"
                    } else {
                        val wasteData = editedDetails.map { detail ->
                            WasteItemData(
                                id = detail.detailId, // ✅ Kirim detail ID, bukan trash_info_id
                                name = detail.jenisSampah,
                                pricePerKg = detail.pricePerKg.toDouble(),
                                quantity = detail.newWeight.toDouble()
                            )
                        }

                        val emptyNames = wasteData.filter { it.name.isEmpty() }
                        if (emptyNames.isNotEmpty()) {
                            errorMessage = "Gagal memuat nama sampah. Silakan coba lagi."
                            return@Button
                        }

                        val transactionContext = TransactionContext(
                            transaction = transaction,
                            fromPickup = true
                        )

                        val wasteDataJson = URLEncoder.encode(
                            Gson().toJson(wasteData),
                            StandardCharsets.UTF_8.toString()
                        )

                        val contextJson = URLEncoder.encode(
                            Gson().toJson(transactionContext),
                            StandardCharsets.UTF_8.toString()
                        )

                        navController.navigate("admin_gathering/$wasteDataJson/$contextJson")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0B1D51),
                    contentColor = Color.White
                )
            ) {
                Text("Lanjutkan", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}