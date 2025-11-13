package com.example.nasabahcompose.ui.admin.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

val darkBlue = Color(0xFF0B1D51)
val lightBlue = Color(0xFFD6E3FF)
val lightGrayBg = Color(0xFFF5F5F5)

private const val ITEMS_PER_PAGE = 20
private const val AUTO_REFRESH_INTERVAL = 30000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPickUpScreen(
    username: String,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var selectedTab by remember { mutableStateOf("Antar Sendiri") }
    var selectedStatus by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var activeSearchQuery by remember { mutableStateOf("") }

    var allTransactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    var displayedItemsCount by remember { mutableIntStateOf(ITEMS_PER_PAGE) }

    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var searchJob by remember { mutableStateOf<Job?>(null) }

    var showLoadingDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    // Load function
    suspend fun loadTransactions() {
        isLoading = true
        errorMessage = ""
        displayedItemsCount = ITEMS_PER_PAGE
        loadAllTransactionsOptimized(
            context = context,
            onLoading = { isLoading = it },
            onSuccess = { allTransactions = it },
            onError = { errorMessage = it }
        )
    }

    // Base filtered transactions
    val baseFilteredTransactions = remember(allTransactions, selectedTab, selectedStatus, activeSearchQuery) {
        var filtered = when (selectedTab) {
            "Antar Sendiri" -> allTransactions.filter { it.method == "antar sendiri" }
            "Jemput Sampah" -> allTransactions.filter { it.method == "dijemput" }
            else -> allTransactions
        }

        filtered = when (selectedStatus) {
            "Menunggu" -> filtered.filter { it.status.lowercase() == "menunggu" }
            "Berhasil" -> filtered.filter { it.status.lowercase() == "berhasil" }
            else -> filtered
        }

        if (activeSearchQuery.isNotBlank()) {
            filtered = filtered.filter { transaction ->
                val displayUsername = UserCache.get(transaction.userId)
                displayUsername.contains(activeSearchQuery, ignoreCase = true) ||
                        transaction.id.contains(activeSearchQuery, ignoreCase = true) ||
                        transaction.address.contains(activeSearchQuery, ignoreCase = true)
            }
        }

        filtered
    }

    val totalFilteredCount = baseFilteredTransactions.size
    val filteredTransactions = remember(baseFilteredTransactions, displayedItemsCount) {
        baseFilteredTransactions.take(displayedItemsCount)
    }
    val hasMoreItems = filteredTransactions.size < totalFilteredCount

    // Initial load trash info
    LaunchedEffect(Unit) {
        try {
            val result = ApiService.getTrashInfo(context)
            result.onSuccess { response ->
                if (response.status == "SUCCESS" && response.data != null) {
                    TrashInfoCache.putAll(response.data)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("AdminPickUpScreen", "Failed to load trash info", e)
        }
    }

    // Initial load
    LaunchedEffect(Unit) {
        loadTransactions()
    }

    // Reload on tab/status change
    LaunchedEffect(selectedTab, selectedStatus) {
        displayedItemsCount = ITEMS_PER_PAGE
    }

    // Search debounce
    LaunchedEffect(searchQuery) {
        searchJob?.cancel()
        searchJob = launch {
            delay(500)
            activeSearchQuery = searchQuery
            displayedItemsCount = ITEMS_PER_PAGE
        }
    }

    // Auto refresh
    LaunchedEffect(Unit) {
        while (true) {
            delay(AUTO_REFRESH_INTERVAL)
            if (!isLoading && searchQuery.isBlank()) {
                loadAllTransactionsOptimized(
                    context = context,
                    onLoading = { },
                    onSuccess = { allTransactions = it },
                    onError = { }
                )
            }
        }
    }

    // Pagination scroll detection
    LaunchedEffect(listState, hasMoreItems) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
            val totalItems = layoutInfo.totalItemsCount
            lastVisibleItem?.index to totalItems
        }.collect { (lastIndex, totalItems) ->
            if (lastIndex != null &&
                totalItems > 0 &&
                lastIndex >= totalItems - 5 &&
                hasMoreItems) {
                delay(200)
                displayedItemsCount = minOf(displayedItemsCount + ITEMS_PER_PAGE, totalFilteredCount)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengangkutan Sampah", fontWeight = FontWeight.Medium) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = lightGrayBg,
                    titleContentColor = Color.Black
                ),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        containerColor = lightGrayBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        RefreshableScreen(
            onRefresh = { loadTransactions() },
            showErrorSnackbar = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = { searchQuery = "" }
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

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = darkBlue)
                        }
                    }

                    filteredTransactions.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_cart),
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = when {
                                        activeSearchQuery.isNotBlank() -> "Tidak ada hasil untuk \"$activeSearchQuery\""
                                        selectedStatus != "Semua" -> "Tidak ada transaksi dengan status ${selectedStatus.lowercase()}"
                                        else -> "Tidak ada transaksi ${selectedTab.lowercase()}"
                                    },
                                    fontSize = 16.sp,
                                    color = Color.Gray,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    else -> {
                        Box(modifier = Modifier.weight(1f)) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 70.dp)
                            ) {
                                items(
                                    items = filteredTransactions,
                                    key = { it.id }
                                ) { transaction ->
                                    HistoryItemClickable(
                                        transaction = transaction,
                                        navController = navController,
                                        onShowLoading = { showLoadingDialog = true },
                                        onHideLoading = { showLoadingDialog = false },
                                        onShowSuccess = { msg ->
                                            successMessage = msg
                                            showSuccessDialog = true
                                        },
                                        onRefresh = { scope.launch { loadTransactions() } }
                                    )
                                }

                                if (hasMoreItems) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = darkBlue
                                                )
                                                Text(
                                                    text = "Memuat...",
                                                    fontSize = 12.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Bottom bar
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(),
                                color = darkBlue.copy(alpha = 0.95f),
                                shadowElevation = 8.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Menampilkan ${filteredTransactions.size} / $totalFilteredCount",
                                        fontSize = 13.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (hasMoreItems) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = null,
                                                tint = lightBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Scroll untuk lebih banyak",
                                                fontSize = 11.sp,
                                                color = lightBlue
                                            )
                                        }
                                    } else if (filteredTransactions.isNotEmpty()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = Color(0xFF66BB6A),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Semua dimuat",
                                                fontSize = 11.sp,
                                                color = Color(0xFF66BB6A)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    LoadingDialog(
        message = "Memproses...",
        isVisible = showLoadingDialog
    )

    SuccessDialog(
        title = "Berhasil!",
        message = successMessage,
        buttonText = "OK",
        isVisible = showSuccessDialog,
        onDismiss = {
            showSuccessDialog = false
            successMessage = ""
        }
    )
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        placeholder = { Text("Cari username, ID, atau alamat...", fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.Gray
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = {
                    onClear()
                    keyboardController?.hide()
                }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = Color.Gray
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = darkBlue,
            unfocusedBorderColor = Color.LightGray
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = { keyboardController?.hide() }
        )
    )
}

@Composable
fun MethodToggleButtons(selectedTab: String, onTabSelected: (String) -> Unit) {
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
                containerColor = if (antarSelected) lightBlue else Color.White,
                contentColor = if (antarSelected) darkBlue else Color.Gray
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
                containerColor = if (jemputSelected) lightBlue else Color.White,
                contentColor = if (jemputSelected) darkBlue else Color.Gray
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
fun StatusFilterChips(selectedStatus: String, onStatusSelected: (String) -> Unit) {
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
            color = darkBlue,
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        FilterChip(
            selected = selectedStatus == "Semua",
            onClick = { onStatusSelected("Semua") },
            label = { Text("Semua", fontSize = 13.sp) },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = darkBlue,
                selectedLabelColor = Color.White,
                containerColor = Color.White,
                labelColor = Color.Gray
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selectedStatus == "Semua",
                borderColor = if (selectedStatus == "Semua") darkBlue else Color.Gray,
                selectedBorderColor = darkBlue,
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
fun HistoryItemClickable(
    transaction: Transaction,
    navController: NavController,
    onShowLoading: () -> Unit,
    onHideLoading: () -> Unit,
    onShowSuccess: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }

    val uiData = transaction.toUI()
    val displayAddress = if (transaction.address.startsWith("ANTAR SENDIRI", ignoreCase = true)) {
        "Nasabah datang langsung ke lokasi"
    } else {
        transaction.address
    }
    val displayUsername = UserCache.get(transaction.userId)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { navController.navigate("admin_pickup_detail/${transaction.id}") }
            .padding(16.dp)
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
                Text(
                    text = if (transaction.method == "dijemput") "Dijemput" else "Antar Sendiri",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Detail",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "User: $displayUsername",
                color = darkBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "ID: ${transaction.id.take(8)}...",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = displayAddress,
            fontSize = 14.sp,
            color = if (displayAddress.contains("datang langsung", ignoreCase = true)) {
                Color(0xFF66BB6A)
            } else {
                Color.Black
            },
            fontWeight = if (displayAddress.contains("datang langsung", ignoreCase = true)) {
                FontWeight.Medium
            } else {
                FontWeight.Normal
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = uiData.tanggalWaktu,
                color = Color.Gray,
                fontSize = 14.sp
            )

            if (!displayAddress.contains("datang langsung", ignoreCase = true)) {
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = transaction.phoneNumber,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        val itemsSummary = uiData.items.joinToString("; ") { item ->
            "${String.format("%.1f", item.berat)} kg ${item.jenisSampah}"
        }
        Text(
            text = itemsSummary,
            color = Color.Gray,
            fontSize = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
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
                    color = darkBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(text = "•", color = darkBlue, fontWeight = FontWeight.Bold)
                Text(
                    text = "${"%.1f".format(uiData.totalBerat)} kg",
                    color = darkBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Text(
                text = "Rp ${String.format("%,d", uiData.totalHarga)}",
                color = darkBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        when (transaction.status.lowercase()) {
            "menunggu" -> {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = darkBlue)
                    ) {
                        Text("Proses", fontSize = 14.sp)
                    }

                    OutlinedButton(
                        onClick = { showConfirmDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        border = BorderStroke(1.dp, Color.Red)
                    ) {
                        Text("Tolak", fontSize = 14.sp)
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        ConfirmationDialog(
            title = "Tolak Transaksi?",
            message = "Transaksi dari ${displayUsername} akan dihapus permanen. Lanjutkan?",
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
                        onRefresh()
                        delay(500)
                        onHideLoading()
                        onShowSuccess("Transaksi berhasil ditolak")
                    }
                    result.onFailure { e ->
                        onHideLoading()
                        android.util.Log.e("HistoryItem", "Delete failed: ${e.message}")
                    }
                }
            },
            onDismiss = { showConfirmDialog = false }
        )
    }
}

private suspend fun loadAllTransactionsOptimized(
    context: Context,
    onLoading: (Boolean) -> Unit,
    onSuccess: (List<Transaction>) -> Unit,
    onError: (String) -> Unit
) {
    onLoading(true)
    try {
        val result = ApiService.getAllTransactions(context)
        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                val transactions = response.data.sortedByDescending { it.createdAt }
                val uniqueUserIds = transactions.map { it.userId }.distinct()

                uniqueUserIds.forEach { userId ->
                    val cachedUsername = UserCache.get(userId)
                    if (cachedUsername == userId.take(8)) {
                        fetchAndCacheUsername(context, userId)
                    }
                }

                onSuccess(transactions)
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

private suspend fun fetchAndCacheUsername(context: Context, userId: String) {
    try {
        val result = ApiService.getUserDetail(context, userId)

        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                val username = response.data.username
                UserCache.put(userId, username)
            }
        }
    } catch (e: Exception) {
        android.util.Log.e("AdminPickUpScreen", "Exception fetching username for $userId", e)
    }
}