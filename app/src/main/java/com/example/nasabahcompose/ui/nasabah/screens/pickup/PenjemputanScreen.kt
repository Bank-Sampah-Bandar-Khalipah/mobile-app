package com.example.nasabahcompose.ui.nasabah.screens.pickup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.nasabahcompose.data.PickupDetail
import com.example.nasabahcompose.data.TransactionDetailRequest
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.components.LoadingDialog
import com.example.nasabahcompose.ui.components.RefreshableScreen
import com.example.nasabahcompose.ui.components.SuccessDialog
import com.example.nasabahcompose.ui.nasabah.components.commons.CommonHeader
import com.example.nasabahcompose.ui.nasabah.components.commons.WarningAlertDialog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenjemputanScreen(
    navController: NavController,
    pickupDetail: PickupDetail,
    userAddress: String = ""
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    var isSubmitting by remember { mutableStateOf(false) }
    var showWarningDialog by remember { mutableStateOf(false) }
    var warningMessage by remember { mutableStateOf("") }

    // ✅ Success dialog state
    var showSuccessDialog by remember { mutableStateOf(false) }
    var transactionIdResult by remember { mutableStateOf<String?>(null) }

    // ✅ Extract phone number dari navigation arguments (akan diimplementasi di MainActivity)
    // Untuk sementara gunakan dummy atau pass via navigation
    val phoneNumber = remember { "081234567890" } // TODO: Pass dari PickUpScreen

    // ✅ Warning dialog
    WarningAlertDialog(
        showDialog = showWarningDialog,
        onDismiss = { showWarningDialog = false },
        message = warningMessage
    )

    // ✅ Loading dialog untuk proses submit
    LoadingDialog(
        message = "Memproses permintaan...",
        isVisible = isSubmitting
    )

    // ✅ Success dialog
    SuccessDialog(
        title = "Permintaan Berhasil!",
        message = "Permintaan penjemputan sampah Anda telah berhasil dikirim.",
        buttonText = "Lihat Detail",
        isVisible = showSuccessDialog,
        onDismiss = {
            showSuccessDialog = false
            if (transactionIdResult != null) {
                navController.navigate("detailSetoran/$transactionIdResult") {
                    popUpTo("home") { inclusive = false }
                }
            } else {
                navController.navigate("slip_setoran") {
                    popUpTo("home") { inclusive = false }
                }
            }
        }
    )

    // ✅ Wrap dengan RefreshableScreen
    RefreshableScreen(
        onRefresh = {
            // Refresh tidak perlu load data tambahan di screen ini
            // Karena data sudah diterima dari screen sebelumnya
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F2F2))
                .statusBarsPadding()
        ) {
            CommonHeader(
                title = "Penjemputan",
                navController = navController
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 90.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF0FF)),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.dijemput_ic),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dijemput",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = Color.Black
                                )
                                Text(
                                    text = "Petugas datang ke lokasi",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            Button(
                                onClick = { showBottomSheet = true },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp),
                                modifier = Modifier.border(1.5.dp, Color(0xFF0A2B6E), RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = "Ubah",
                                    color = Color(0xFF0A2B6E),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Dijemput dari",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(Color(0xFFE8EAF6), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_home2),
                                            contentDescription = null,
                                            tint = Color.Unspecified,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = "Bandar Khalipah",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF0A2B6E)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Desa Bandar Khalipah, Kecamatan Percut Sei Tuan, Kabupaten Deli Serdang",
                                            fontSize = 14.sp,
                                            color = Color.Gray,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    thickness = 1.dp,
                                    color = Color(0xFFE0E0E0)
                                )

                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(Color(0xFFE3F2FD), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_location),
                                            contentDescription = null,
                                            tint = Color(0xFF1976D2),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = "Lokasi Anda",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF0A2B6E)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = userAddress.ifEmpty { "Lokasi penjemputan" },
                                            fontSize = 14.sp,
                                            color = Color.Gray,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Detail Setoran Sampah",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "Tanggal & Waktu",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = pickupDetail.tanggalWaktu,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = Color.Black,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                pickupDetail.listSampah.forEach { (nama, berat, harga) ->
                                    val hargaPerKg = (harga / berat).toInt()
                                    val showHargaPerKg = hargaPerKg != harga

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = nama,
                                                fontSize = 14.sp,
                                                color = Color.Gray
                                            )

                                            Text(
                                                text = " | ",
                                                fontSize = 14.sp,
                                                color = Color.LightGray,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )

                                            Text(
                                                text = String.format("%.1f", berat),
                                                fontSize = 14.sp,
                                                color = Color.Black,
                                                fontWeight = FontWeight.Normal
                                            )

                                            Text(
                                                text = " Kg",
                                                fontSize = 14.sp,
                                                color = Color.Black,
                                                fontWeight = FontWeight.Normal
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.End,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (showHargaPerKg) {
                                                Text(
                                                    text = "Rp${String.format("%,d", hargaPerKg)}",
                                                    fontSize = 12.sp,
                                                    color = Color.Gray
                                                )

                                                Text(
                                                    text = " s.d ",
                                                    fontSize = 12.sp,
                                                    color = Color.Gray
                                                )
                                            }

                                            Text(
                                                text = "Rp${String.format("%,d", harga)}",
                                                fontSize = 14.sp,
                                                color = Color.Black,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    thickness = 1.dp,
                                    color = Color(0xFFE0E0E0)
                                )

                                val totalBerat = pickupDetail.listSampah.sumOf { it.second.toDouble() }
                                val totalHarga = pickupDetail.listSampah.sumOf { it.third }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Total",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp,
                                            color = Color.Black
                                        )

                                        Text(
                                            text = " | ",
                                            fontSize = 16.sp,
                                            color = Color.LightGray,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )

                                        Text(
                                            text = String.format("%.1f", totalBerat),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp,
                                            color = Color.Black
                                        )

                                        Text(
                                            text = " Kg",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp,
                                            color = Color.Black
                                        )
                                    }

                                    Text(
                                        text = "Rp${String.format("%,d", totalHarga)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF0A2B6E)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // ✅ Button Submit Request
                Button(
                    onClick = {
                        isSubmitting = true
                        scope.launch {
                            try {
                                val details = pickupDetail.listSampah.map { (jenis, weight, _) ->
                                    TransactionDetailRequest(
                                        jenisSampah = jenis,
                                        weightKg = weight
                                    )
                                }

                                val result = ApiService.createTransactionJemput(
                                    context = context,
                                    alamat = userAddress,
                                    noHp = phoneNumber,
                                    details = details
                                )

                                result.onSuccess { response ->
                                    isSubmitting = false
                                    transactionIdResult = response.data?.transactionId

                                    // ✅ Tampilkan success dialog
                                    showSuccessDialog = true
                                }

                                result.onFailure { error ->
                                    isSubmitting = false
                                    warningMessage = "Gagal mengirim permintaan: ${error.message}"
                                    showWarningDialog = true
                                }
                            } catch (e: Exception) {
                                isSubmitting = false
                                warningMessage = "Error: ${e.message}"
                                showWarningDialog = true
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                        .navigationBarsPadding()
                        .imePadding()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A2B6E)),
                    enabled = !isSubmitting
                ) {
                    Text(
                        text = "Minta Dijemput",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(Color(0xFFE0E0E0), RoundedCornerShape(2.dp))
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showBottomSheet = false
                            navController.navigate("delivery") {
                                popUpTo("home") { inclusive = false }
                            }
                        }
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.antar_ic),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Antar Sendiri",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "Antar ke lokasi",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                    RadioButton(
                        selected = false,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF0A2B6E),
                            unselectedColor = Color(0xFF0A2B6E)
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFFE0E0E0))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showBottomSheet = false
                            navController.popBackStack()
                        }
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.dijemput_ic),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Jemput Sampah",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "Segera dijemput dari lokasimu",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                    RadioButton(
                        selected = true,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF0A2B6E),
                            unselectedColor = Color(0xFF0A2B6E)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}