package com.example.nasabahcompose.ui.admin.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.Trash
import com.example.nasabahcompose.data.toTrash
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.components.RefreshableScreen
import com.example.nasabahcompose.ui.components.SuccessDialog
import com.example.nasabahcompose.ui.theme.LightGrayBg
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEditInformationScreen(
    username: String,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var trashList by remember { mutableStateOf<List<Trash>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    // State untuk Success Dialog
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    // State untuk Add Dialog
    var showAddDialog by remember { mutableStateOf(false) }

    suspend fun loadTrashData() {
        isLoading = true
        errorMessage = ""

        val result = ApiService.getAllTrash(context)

        result.onSuccess { response ->
            if (response.status == "SUCCESS" && response.data != null) {
                trashList = response.data.map { it.toTrash() }
            } else {
                errorMessage = response.message ?: "Gagal memuat data"
            }
        }

        result.onFailure { exception ->
            errorMessage = when {
                exception.message?.contains("Unable to resolve host") == true ||
                        exception.message?.contains("timeout") == true ->
                    "Koneksi internet bermasalah"
                else -> "Gagal memuat data: ${exception.message}"
            }
        }

        isLoading = false
    }

    LaunchedEffect(Unit) {
        loadTrashData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edit Informasi Sampah",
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
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF0B1D51),
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Sampah"
                )
            }
        }
    ) { paddingValues ->
        RefreshableScreen(
            onRefresh = { loadTrashData() },
            showErrorSnackbar = true
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFF0B1D51))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Memuat data sampah...", color = Color.Gray)
                        }
                    }
                }

                errorMessage.isNotEmpty() && trashList.isEmpty() -> {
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
                                modifier = Modifier.padding(32.dp)
                            ) {
                                Text(text = "⚠️", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Terjadi kesalahan",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { scope.launch { loadTrashData() } },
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

                else -> {
                    Column(
                        modifier = Modifier
                            .padding(paddingValues)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        // Error message card (if exists but has data)
                        if (errorMessage.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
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

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Cari Sampah") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                disabledContainerColor = Color.White,
                                focusedBorderColor = Color(0xFF0B1D51),
                                unfocusedBorderColor = Color.Gray
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val filteredList = trashList.filter {
                            it.name.contains(searchQuery, ignoreCase = true) ||
                                    it.category.contains(searchQuery, ignoreCase = true)
                        }

                        if (filteredList.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tidak ada data sampah ditemukan",
                                    color = Color.Gray
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredList) { item ->
                                    EditableWasteCard(
                                        item = item,
                                        onSave = { trashId, newName, newPrice ->
                                            scope.launch {
                                                val result = ApiService.editTrash(
                                                    context,
                                                    trashId,
                                                    newName,
                                                    newPrice
                                                )

                                                result.onSuccess { response ->
                                                    successMessage = "Data sampah \"${item.name}\" berhasil diperbarui"
                                                    showSuccessDialog = true
                                                    loadTrashData()
                                                }

                                                result.onFailure { exception ->
                                                    val errorMsg = when {
                                                        exception.message?.contains("405") == true ->
                                                            "❌ Metode tidak diizinkan oleh server"
                                                        exception.message?.contains("401") == true ->
                                                            "❌ Sesi Anda telah habis, silakan login ulang"
                                                        exception.message?.contains("timeout") == true ->
                                                            "❌ Koneksi timeout, coba lagi"
                                                        else -> "❌ Gagal update: ${exception.message}"
                                                    }
                                                    Toast.makeText(
                                                        context,
                                                        errorMsg,
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            }
                                        },
                                        onDelete = { trashId ->
                                            scope.launch {
                                                val result = ApiService.deleteTrash(context, trashId)

                                                result.onSuccess { response ->
                                                    successMessage = "Data sampah \"${item.name}\" berhasil dihapus"
                                                    showSuccessDialog = true
                                                    loadTrashData()
                                                }

                                                result.onFailure { exception ->
                                                    val errorMsg = when {
                                                        exception.message?.contains("401") == true ->
                                                            "❌ Sesi Anda telah habis, silakan login ulang"
                                                        exception.message?.contains("404") == true ->
                                                            "❌ Data tidak ditemukan"
                                                        else -> "❌ Gagal hapus: ${exception.message}"
                                                    }
                                                    Toast.makeText(
                                                        context,
                                                        errorMsg,
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Success Dialog
    SuccessDialog(
        title = "Berhasil!",
        message = successMessage,
        buttonText = "OK",
        isVisible = showSuccessDialog,
        onDismiss = {
            showSuccessDialog = false
        }
    )

    // Add Trash Dialog
    if (showAddDialog) {
        AddTrashDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { trashName, price ->
                scope.launch {
                    val result = ApiService.addTrash(context, trashName, price)

                    result.onSuccess { response ->
                        successMessage = "Sampah \"$trashName\" berhasil ditambahkan"
                        showSuccessDialog = true
                        showAddDialog = false
                        loadTrashData()
                    }

                    result.onFailure { exception ->
                        val errorMsg = when {
                            exception.message?.contains("401") == true ->
                                "❌ Sesi Anda telah habis, silakan login ulang"
                            exception.message?.contains("timeout") == true ->
                                "❌ Koneksi timeout, coba lagi"
                            else -> "❌ Gagal menambahkan: ${exception.message}"
                        }
                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                        showAddDialog = false
                    }
                }
            }
        )
    }
}

@Composable
fun EditableWasteCard(
    item: Trash,
    onSave: (String, String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var price by remember { mutableStateOf(item.price.toString()) }
    var category by remember { mutableStateOf(item.category) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Gambar
            AsyncImage(
                model = item.imageRes ?: R.drawable.kardus2,
                contentDescription = item.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Nama Sampah
            Text(
                text = item.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.Black,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Input Harga
            OutlinedTextField(
                value = price,
                onValueChange = {
                    if (it.isEmpty() || it.matches(Regex("^\\d+$"))) {
                        price = it
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Harga /kg", fontSize = 11.sp) },
                prefix = { Text("Rp ", fontSize = 13.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0B1D51),
                    focusedLabelColor = Color(0xFF0B1D51)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Input Kategori
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kategori", fontSize = 11.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0B1D51),
                    focusedLabelColor = Color(0xFF0B1D51)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Tombol Simpan (Full Width)
            Button(
                onClick = {
                    if (price.isNotBlank() && category.isNotBlank()) {
                        isSaving = true
                        onSave(item.id, category, price)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0B1D51)
                ),
                shape = RoundedCornerShape(8.dp),
                enabled = price.isNotBlank() && category.isNotBlank() && !isSaving,
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        Icons.Default.Save,
                        contentDescription = "Save",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tombol Hapus (Full Width)
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Red
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hapus", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    "Konfirmasi Hapus",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Apakah Anda yakin ingin menghapus \"${item.name}\"?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(item.id)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
fun AddTrashDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var trashName by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var isAdding by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isAdding) onDismiss() },
        title = {
            Text(
                "Tambah Sampah Baru",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Input Nama Sampah
                OutlinedTextField(
                    value = trashName,
                    onValueChange = { trashName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama Sampah") },
                    placeholder = { Text("Contoh: Plastik PET") },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    enabled = !isAdding,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0B1D51),
                        focusedLabelColor = Color(0xFF0B1D51)
                    )
                )

                // Input Harga
                OutlinedTextField(
                    value = price,
                    onValueChange = {
                        if (it.isEmpty() || it.matches(Regex("^\\d+$"))) {
                            price = it
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Harga per Kg") },
                    placeholder = { Text("Contoh: 1300") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    enabled = !isAdding,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0B1D51),
                        focusedLabelColor = Color(0xFF0B1D51)
                    )
                )

                // Informasi
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ℹ️",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Pastikan data yang dimasukkan sudah benar",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 16.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (trashName.isNotBlank() && price.isNotBlank()) {
                        isAdding = true
                        onConfirm(trashName.trim(), price.trim())
                    }
                },
                enabled = trashName.isNotBlank() && price.isNotBlank() && !isAdding,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0B1D51),
                    disabledContainerColor = Color.Gray
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isAdding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (isAdding) "Menambahkan..." else "Tambah")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isAdding
            ) {
                Text("Batal", color = if (isAdding) Color.Gray else Color(0xFF0B1D51))
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}