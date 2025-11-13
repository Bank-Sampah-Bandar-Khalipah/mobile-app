package com.example.nasabahcompose.ui.nasabah.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.nasabahcompose.R
import com.example.nasabahcompose.ui.components.ConfirmationDialog
import com.example.nasabahcompose.ui.components.LoadingDialog
import com.example.nasabahcompose.ui.nasabah.components.commons.CommonScreenHeader
import com.example.nasabahcompose.ui.nasabah.components.commons.MyNavbarBar
import com.example.nasabahcompose.utils.AuthManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UserScreen(username: String, navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Ambil username dari AuthManager (SharedPreferences)
    val displayUsername = remember { AuthManager.getUsername(context) }
    val userRole = remember { AuthManager.getRole(context) }

    // ✅ State untuk loading dialog
    var isNavigating by remember { mutableStateOf(false) }

    // ✅ State untuk confirmation dialog logout
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    // ✅ Loading dialog untuk navigasi ke Kebijakan Privasi
    LoadingDialog(
        message = "Memuat Kebijakan Privasi...",
        isVisible = isNavigating
    )

    // ✅ Confirmation dialog untuk logout
    ConfirmationDialog(
        title = "Keluar Akun",
        message = "Apakah Anda yakin ingin keluar dari akun ini?",
        confirmText = "Ya, Keluar",
        dismissText = "Batal",
        icon = Icons.Default.ExitToApp,
        iconTint = Color(0xFFF44336),
        confirmButtonColor = Color(0xFFF44336),
        isVisible = showLogoutConfirmation,
        onConfirm = {
            showLogoutConfirmation = false
            // Logout menggunakan AuthManager
            AuthManager.logout(context) {
                Toast.makeText(context, "Berhasil keluar", Toast.LENGTH_SHORT).show()
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            }
        },
        onDismiss = {
            showLogoutConfirmation = false
        }
    )

    Scaffold(
        bottomBar = { MyNavbarBar(navController = navController, username = displayUsername) },
        containerColor = Color(0xFFF4F2F2)
    ) { paddingValues ->
        com.example.nasabahcompose.ui.components.RefreshableScreen(
            onRefresh = {
                // Refresh data jika diperlukan (untuk saat ini tidak ada data yang perlu di-refresh)
                // Tapi token tetap akan di-refresh otomatis oleh RefreshableScreen
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header konsisten
                CommonScreenHeader(
                    title = "Profil",
                    modifier = Modifier.fillMaxWidth()
                )

                // Card Profil
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE0E0E0)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_user),
                                    contentDescription = "User",
                                    tint = Color(0xFF666666),
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = displayUsername,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F0FE),
                            shadowElevation = 0.dp
                        ) {
                            Text(
                                text = if (userRole == "admin") "Admin" else "Nasabah",
                                color = Color(0xFF1A4AC3),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Pengaturan Tambahan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    modifier = Modifier
                        .align(Alignment.Start)
                        .padding(bottom = 12.dp)
                )

                SettingItem(
                    icon = R.drawable.ic_policy,
                    title = "Kebijakan Privasi",
                    onClick = {
                        // ✅ Tampilkan loading saat navigasi ke Kebijakan Privasi
                        scope.launch {
                            isNavigating = true
                            delay(100) // Delay agar loading sempat muncul
                            delay(300) // Delay untuk UX
                            isNavigating = false
                            navController.navigate("policy")
                        }
                    }
                )

                SettingItem(
                    icon = R.drawable.ic_out,
                    title = "Keluar",
                    onClick = {
                        // ✅ Tampilkan confirmation dialog
                        showLogoutConfirmation = true
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun SettingItem(icon: Int, title: String, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A2B5C)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = title,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = Color.Black
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Arrow",
                tint = Color(0xFF999999),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun PreviewUserScreen() {
    val navController = rememberNavController()
    UserScreen(username = "Alexander Michael", navController = navController)
}