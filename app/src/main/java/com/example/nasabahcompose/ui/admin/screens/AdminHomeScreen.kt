package com.example.nasabahcompose.ui.admin.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nasabahcompose.data.Transaction
import com.example.nasabahcompose.data.UserCache
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.components.RefreshableScreen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class GridItem(
    val title: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    username: String,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var pendingTransactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    var isLoadingTransactions by remember { mutableStateOf(true) }

    suspend fun loadTransactions() {
        isLoadingTransactions = true
        val result = ApiService.getAllTransactions(context)
        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                val now = System.currentTimeMillis() / 1000
                pendingTransactions = response.data
                    .filter { it.status.lowercase() == "menunggu" }
                    .sortedBy { kotlin.math.abs(it.createdAt - now) }
                    .take(5)

                pendingTransactions.forEach { transaction ->
                    val cachedUsername = UserCache.get(transaction.userId)
                    if (cachedUsername == transaction.userId.take(8)) {
                        val userResult = ApiService.getUserDetail(context, transaction.userId)
                        userResult.onSuccess { userResponse ->
                            if (userResponse.status == "SUCCESS" && userResponse.data != null) {
                                UserCache.put(transaction.userId, userResponse.data.username)
                            }
                        }
                    }
                }
            }
        }
        isLoadingTransactions = false
    }

    LaunchedEffect(Unit) {
        scope.launch {
            loadTransactions()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("admin_pickup") {
                        launchSingleTop = true
                    }
                },
                containerColor = Color(0xFF0B1D51),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        RefreshableScreen(
            onRefresh = { loadTransactions() },
            showErrorSnackbar = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF5F5F5))
                    .verticalScroll(scrollState)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hi $username,",
                            fontSize = 14.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Selamat Datang!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    }

                    IconButton(onClick = {/* TODO */ }) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                AdminFeatureGrid(navController = navController)

                Spacer(modifier = Modifier.height(8.dp))

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    thickness = 1.dp,
                    color = Color.LightGray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transaksi Menunggu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B1D51)
                    )

                    TextButton(
                        onClick = {
                            navController.navigate("admin_pickup") {
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Text(
                            text = "Lihat Semua",
                            color = Color(0xFF0B1D51),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                PendingTransactionsTable(
                    transactions = pendingTransactions,
                    isLoading = isLoadingTransactions,
                    navController = navController
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun PendingTransactionsTable(
    transactions: List<Transaction>,
    isLoading: Boolean,
    navController: NavController
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B1D51).copy(alpha = 0.05f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "No",
                    modifier = Modifier.weight(0.5f),
                    style = tableHeaderStyle(),
                    fontSize = 13.sp
                )
                Text(
                    "ID Transaksi",
                    modifier = Modifier.weight(1.2f),
                    style = tableHeaderStyle(),
                    fontSize = 13.sp
                )
                Text(
                    "Nama Nasabah",
                    modifier = Modifier.weight(1.3f),
                    style = tableHeaderStyle(),
                    fontSize = 13.sp
                )
                Text(
                    "Tanggal",
                    modifier = Modifier.weight(1.0f),
                    style = tableHeaderStyle(),
                    fontSize = 13.sp
                )
            }
            HorizontalDivider(color = Color(0xFFE0E0E0))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF0B1D51),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                transactions.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "✓",
                                fontSize = 48.sp,
                                color = Color(0xFF66BB6A)
                            )
                            Text(
                                text = "Tidak ada transaksi menunggu",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                else -> {
                    transactions.forEachIndexed { index, transaction ->
                        TransactionRow(
                            index = index + 1,
                            transaction = transaction,
                            navController = navController
                        )
                        if (index < transactions.lastIndex) {
                            HorizontalDivider(color = Color(0xFFF0F0F0))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRow(
    index: Int,
    transaction: Transaction,
    navController: NavController
) {
    val username = UserCache.get(transaction.userId)
    val formattedDate = formatTransactionDate(transaction.createdAt)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate("admin_pickup_detail/${transaction.id}")
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            String.format("%02d", index),
            modifier = Modifier.weight(0.5f),
            style = tableDataStyle(),
            fontSize = 13.sp
        )
        Text(
            transaction.id.take(8) + "...",
            modifier = Modifier.weight(1.2f),
            style = tableDataStyle(),
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = Color(0xFF0B1D51),
            fontWeight = FontWeight.Medium
        )
        Text(
            username,
            modifier = Modifier.weight(1.3f),
            style = tableDataStyle(),
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            formattedDate,
            modifier = Modifier.weight(1.0f),
            style = tableDataStyle(),
            fontSize = 13.sp,
            color = Color.Gray
        )
    }
}

private fun formatTransactionDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM", Locale("id", "ID"))
    val date = Date(timestamp * 1000)
    val now = Calendar.getInstance()
    val transactionCal = Calendar.getInstance().apply { time = date }

    return when {
        now.get(Calendar.YEAR) == transactionCal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == transactionCal.get(Calendar.DAY_OF_YEAR) -> {
            val timeFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))
            "Hari ini ${timeFormat.format(date)}"
        }
        now.get(Calendar.YEAR) == transactionCal.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) - transactionCal.get(Calendar.DAY_OF_YEAR) == 1 -> {
            "Kemarin"
        }
        else -> sdf.format(date)
    }
}

@Composable
fun AdminFeatureGrid(navController: NavController) {
    val features = listOf(
        GridItem("Permintaan Pencairan Dana", Icons.Default.AccountBalanceWallet),
        GridItem("Pengangkutan Sampah", Icons.Default.Delete),
        GridItem("Buat Akun Nasabah", Icons.Default.People),
        GridItem("Edit Informasi Sampah", Icons.Default.Edit)
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GridItemCard(
                item = features[0],
                onClick = {
                    navController.navigate("admin_withdrawal") {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.weight(1f)
            )
            GridItemCard(
                item = features[1],
                onClick = {
                    navController.navigate("admin_pickup") {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GridItemCard(
                item = features[2],
                onClick = {
                    navController.navigate("admin_create_user") {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.weight(1f)
            )
            GridItemCard(
                item = features[3],
                onClick = {
                    navController.navigate("admin_edit_information") {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridItemCard(
    item: GridItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.aspectRatio(1f),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(48.dp),
                tint = Color(0xFF0B1D51)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun tableHeaderStyle() = androidx.compose.ui.text.TextStyle(
    fontWeight = FontWeight.SemiBold,
    color = Color(0xFF0B1D51),
    fontSize = 14.sp
)

@Composable
private fun tableDataStyle() = androidx.compose.ui.text.TextStyle(
    fontWeight = FontWeight.Normal,
    color = Color.Black,
    fontSize = 14.sp
)