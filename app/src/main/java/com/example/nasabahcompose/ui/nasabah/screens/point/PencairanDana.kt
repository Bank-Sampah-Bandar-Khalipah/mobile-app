package com.example.nasabahcompose.ui.nasabah.screens.point

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.toBalanceString
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.nasabah.components.commons.CommonHeader
import com.example.nasabahcompose.ui.components.ConfirmationDialog
import com.example.nasabahcompose.ui.components.LoadingDialog
import com.example.nasabahcompose.ui.components.RefreshableScreen
import com.example.nasabahcompose.ui.components.SuccessDialog
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PencairanDanaScreen(navController: NavController) {
    val navy = Color(0xFF0B1D51)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nominal by rememberSaveable { mutableStateOf("") }
    var displayNominal by rememberSaveable { mutableStateOf("") }
    var balancePoints by remember { mutableStateOf("0") }
    var balanceRupiah by remember { mutableStateOf("Rp 0") }
    var balanceInt by remember { mutableStateOf(0) }
    var isLoadingBalance by remember { mutableStateOf(true) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    fun formatRupiah(value: String): String {
        if (value.isEmpty()) return ""

        val cleanValue = value.replace(".", "")
        return try {
            val number = cleanValue.toLongOrNull() ?: return ""
            val symbols = DecimalFormatSymbols(Locale("id", "ID"))
            symbols.groupingSeparator = '.'
            val formatter = DecimalFormat("#,###", symbols)
            formatter.format(number)
        } catch (e: Exception) {
            value
        }
    }

    suspend fun loadBalance() {
        isLoadingBalance = true
        errorMessage = null

        val balanceResult = ApiService.getUserBalance(context)
        balanceResult.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                val balance = response.data.balance
                balanceInt = balance
                balancePoints = balance.toBalanceString()
                balanceRupiah = "Rp ${balance.toBalanceString()}"
            } else {
                balancePoints = "0"
                balanceRupiah = "Rp 0"
                balanceInt = 0
            }
        }
        balanceResult.onFailure { e ->
            balancePoints = "0"
            balanceRupiah = "Rp 0"
            balanceInt = 0
            errorMessage = e.message
        }

        isLoadingBalance = false
    }

    LaunchedEffect(Unit) {
        loadBalance()
    }

    ConfirmationDialog(
        title = "Konfirmasi Pencairan",
        message = "Yakin ingin mencairkan Rp $displayNominal?",
        confirmText = "Ya, Cairkan",
        dismissText = "Batal",
        isVisible = showConfirmDialog,
        onConfirm = {
            showConfirmDialog = false
            isSubmitting = true

            scope.launch {
                val amount = nominal.replace(".", "").toIntOrNull() ?: 0
                val result = ApiService.createWithdrawalRequest(context, amount)

                result.onSuccess { response ->
                    if (response.status == "SUCCESS") {
                        successMessage = "Permintaan pencairan Rp $displayNominal berhasil dibuat. Menunggu persetujuan admin."
                        showSuccessDialog = true
                        nominal = ""
                        displayNominal = ""
                        loadBalance()
                    } else {
                        errorMessage = response.message ?: "Gagal membuat permintaan"
                    }
                }

                result.onFailure { e ->
                    errorMessage = e.message ?: "Terjadi kesalahan"
                }

                isSubmitting = false
            }
        },
        onDismiss = {
            showConfirmDialog = false
        }
    )

    SuccessDialog(
        title = "Berhasil!",
        message = successMessage,
        buttonText = "OK",
        isVisible = showSuccessDialog,
        onDismiss = {
            showSuccessDialog = false
            navController.popBackStack()
        }
    )

    LoadingDialog(
        message = "Memproses pencairan...",
        isVisible = isSubmitting
    )

    RefreshableScreen(
        onRefresh = { loadBalance() },
        showErrorSnackbar = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFBFAFA))
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            CommonHeader(
                title = "Pencairan Dana",
                navController = navController,
                backgroundColor = Color(0xFFFBFAFA)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(84.dp)
                    .shadow(6.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F9FF)),
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 18.dp)
                                .fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.noto_coin),
                                contentDescription = "Coin",
                                modifier = Modifier.size(18.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isLoadingBalance) "..." else "$balancePoints Poin",
                                fontWeight = FontWeight.SemiBold,
                                color = navy
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Icon(
                        painter = painterResource(id = R.drawable.ic_money),
                        contentDescription = "Wallet",
                        modifier = Modifier.size(28.dp),
                        tint = Color.Unspecified
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFE9E9E9))
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(84.dp)
                    .shadow(6.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Total Saldo", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.weight(1f))
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F9FF)),
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(40.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 18.dp)
                                .fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.noto_coin),
                                contentDescription = "Coin",
                                modifier = Modifier.size(18.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isLoadingBalance) "..." else balanceRupiah,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = navy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Permintaan Pencairan Dana",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                TextField(
                    value = displayNominal,
                    onValueChange = { newValue ->
                        val cleanValue = newValue.replace(".", "")

                        if (cleanValue.isEmpty() || cleanValue.all { it.isDigit() }) {
                            nominal = cleanValue
                            displayNominal = formatRupiah(cleanValue)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(3.dp, RoundedCornerShape(12.dp)),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp
                    ),
                    prefix = {
                        if (displayNominal.isNotEmpty()) {
                            Text("Rp ", fontSize = 16.sp, color = Color.Black)
                        }
                    },
                    placeholder = {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Masukkan nominal yang ingin dicairkan",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                color = Color(0xFF9A9A9A),
                                fontSize = 14.sp
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSubmitting && !isLoadingBalance
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 72.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        val amount = nominal.replace(".", "").toIntOrNull()
                        when {
                            amount == null || amount <= 0 -> {
                                errorMessage = "Masukkan nominal yang valid"
                            }
                            amount > balanceInt -> {
                                errorMessage = "Saldo tidak mencukupi. Saldo Anda: Rp ${balanceInt.toBalanceString()}"
                            }
                            else -> {
                                showConfirmDialog = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF565D6B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    enabled = !isSubmitting && !isLoadingBalance && displayNominal.isNotEmpty()
                ) {
                    Text(
                        text = "Cairkan Dana",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Permintaan pencairan akan diproses oleh admin dalam 1-3 hari kerja",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Normal
            )

            errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = error,
                        modifier = Modifier.padding(12.dp),
                        color = Color(0xFFD32F2F),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}