package com.example.nasabahcompose.activities.dashboard

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.*
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.nasabahcompose.R
import com.example.nasabahcompose.data.PickupDetail
import com.example.nasabahcompose.data.Trash
import com.example.nasabahcompose.ui.admin.components.AdminBottomNavigation
import com.example.nasabahcompose.ui.admin.screens.*
import com.example.nasabahcompose.ui.auth.LoginScreen
import com.example.nasabahcompose.ui.nasabah.screens.*
import com.example.nasabahcompose.ui.nasabah.screens.deposit.RincianLaporanScreen
import com.example.nasabahcompose.ui.nasabah.screens.deposit.SetoranListScreen
import com.example.nasabahcompose.ui.nasabah.screens.loc.LocationScreen
import com.example.nasabahcompose.ui.nasabah.screens.pickup.DeliveryScreen
import com.example.nasabahcompose.ui.nasabah.screens.pickup.PenjemputanScreen
import com.example.nasabahcompose.ui.nasabah.screens.pickup.PengantaranScreen
import com.example.nasabahcompose.ui.nasabah.screens.pickup.PickUpScreen
import com.example.nasabahcompose.ui.nasabah.screens.point.PencairanDanaScreen
import com.example.nasabahcompose.ui.nasabah.screens.policy.PrivacyPolicyScreen
import com.example.nasabahcompose.ui.nasabah.screens.trash.TrashPriceScreen
import com.example.nasabahcompose.utils.AuthManager

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val dummyTrashList = listOf(
            Trash("Botol Plastik", 2000, R.drawable.sampah, "Plastik"),
            Trash("Kertas", 1000, R.drawable.buku, "Kertas"),
            Trash("Kardus", 1500, R.drawable.kardus2, "Kardus")
        )

        setContent {
            val systemUiController = com.google.accompanist.systemuicontroller.rememberSystemUiController()
            val darkIcons = true

            SideEffect {
                systemUiController.setStatusBarColor(
                    color = Color.White,
                    darkIcons = darkIcons
                )
                systemUiController.setNavigationBarColor(
                    color = Color.White,
                    darkIcons = darkIcons
                )
            }

            val navController = rememberNavController()

            // State untuk auth check
            var isCheckingAuth by remember { mutableStateOf(true) }
            var isLoggedIn by remember { mutableStateOf(false) }
            var username by remember { mutableStateOf("") }
            var userRole by remember { mutableStateOf("") }

            // Check auth saat pertama kali
            LaunchedEffect(Unit) {
                AuthManager.checkUserAuth(
                    context = this@MainActivity,
                    onResult = { loggedIn, savedUsername, savedRole ->
                        isLoggedIn = loggedIn
                        username = savedUsername
                        userRole = savedRole
                        isCheckingAuth = false

                        Log.d(TAG, "Auth check completed - logged in: $loggedIn, user: $savedUsername, role: $savedRole")
                    }
                )
            }

            if (isCheckingAuth) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF0B1D51))
                }
            } else {
                // Selalu start dari login jika belum login, atau dari home/admin_home jika sudah login
                val startDest = when {
                    !isLoggedIn -> "login"
                    userRole == "admin" -> "admin_home"
                    else -> "home"
                }

                Log.d(TAG, "Starting navigation with destination: $startDest")

                NavHost(
                    navController = navController,
                    startDestination = startDest
                ) {
                    // ============ LOGIN SCREEN ============
                    composable("login") {
                        LoginScreen(onLoginSuccess = { userData ->
                            Log.d(TAG, "Login success callback - username: ${userData.username}, role: ${userData.role}")

                            // Update state PERTAMA
                            username = userData.username
                            userRole = userData.role
                            isLoggedIn = true

                            // Save login state
                            AuthManager.saveLoginState(
                                this@MainActivity,
                                userData.username,
                                userData.role
                            )

                            // Navigate LANGSUNG dengan informasi role yang sudah pasti
                            val destination = if (userData.role == "admin") "admin_home" else "home"
                            Log.d(TAG, "Navigating to: $destination")

                            // Navigate dengan strategy yang benar
                            navController.navigate(destination) {
                                // Hapus semua back stack sampai login (tidak inclusive)
                                // Lalu replace login dengan destination baru
                                popUpTo("login") {
                                    inclusive = true  // Hapus login dari back stack
                                }
                                launchSingleTop = true
                            }
                        })
                    }

                    // ============ ADMIN ROUTES ============
                    composable("admin_home") {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route

                        Scaffold(
                            bottomBar = {
                                AdminBottomNavigation(
                                    navController = navController,
                                    currentRoute = currentRoute
                                )
                            }
                        ) { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminHomeScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_withdrawal") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminWithdrawalScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_edit_information") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminEditInformationScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_pickup") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminPickUpScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_gathering") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminGatheringScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_add") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminAddScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_user") {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route

                        Scaffold(
                            bottomBar = {
                                AdminBottomNavigation(
                                    navController = navController,
                                    currentRoute = currentRoute
                                )
                            }
                        ) { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminUserScreen(
                                    username = username,
                                    navController = navController,
                                    onLogout = {
                                        AuthManager.logout(this@MainActivity)
                                        isLoggedIn = false
                                        username = ""
                                        userRole = ""

                                        navController.navigate("login") {
                                            popUpTo(0) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }
                    }

                    composable("admin_edit_profile") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminEditProfileScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_edit_password") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminEditPasswordScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    composable("admin_privacy_policy") {
                        Scaffold { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AdminPrivacyPolicyScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    // ============ NASABAH ROUTES ============
                    composable("home") {
                        HomeScreen(username = username, navController = navController)
                    }

                    composable("history") {
                        HistoryScreen(username = username, navController = navController)
                    }

                    composable("ask") {
                        HelpScreen(username = username, navController = navController)
                    }

                    composable("user") {
                        UserScreen(
                            username = username,
                            navController = navController
                        )
                    }

                    composable("trash_price") {
                        TrashPriceScreen(
                            navController = navController,
                            trashList = dummyTrashList
                        )
                    }

                    composable("delivery") {
                        DeliveryScreen(navController = navController)
                    }

                    composable("pickup") {
                        PickUpScreen(navController = navController)
                    }

                    composable("slip_setoran") {
                        SetoranListScreen(navController = navController)
                    }

                    composable("pencairan") {
                        PencairanDanaScreen(navController = navController)
                    }

                    composable("location") {
                        LocationScreen(username = username, navController = navController)
                    }

                    composable("policy") {
                        PrivacyPolicyScreen(username = username, navController = navController)
                    }

                    composable(
                        route = "detailSetoran/{setoranId}",
                        arguments = listOf(navArgument("setoranId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val setoranId = backStackEntry.arguments?.getString("setoranId") ?: ""
                        RincianLaporanScreen(
                            navController = navController,
                            idLaporan = setoranId
                        )
                    }

                    composable(
                        route = "penjemputan/{dataJson}/{userAddress}",
                        arguments = listOf(
                            navArgument("dataJson") { type = NavType.StringType },
                            navArgument("userAddress") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val encoded = backStackEntry.arguments?.getString("dataJson") ?: ""
                        val addressEncoded = backStackEntry.arguments?.getString("userAddress") ?: ""

                        val decoded = java.net.URLDecoder.decode(
                            encoded,
                            java.nio.charset.StandardCharsets.UTF_8.toString()
                        )
                        val userAddress = java.net.URLDecoder.decode(
                            addressEncoded,
                            java.nio.charset.StandardCharsets.UTF_8.toString()
                        )

                        val pickupDetail = com.google.gson.Gson().fromJson(decoded, PickupDetail::class.java)

                        PenjemputanScreen(
                            navController = navController,
                            pickupDetail = pickupDetail,
                            userAddress = userAddress
                        )
                    }

                    composable(
                        route = "pengantaran/{dataJson}",
                        arguments = listOf(navArgument("dataJson") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val encoded = backStackEntry.arguments?.getString("dataJson") ?: ""
                        val decoded = java.net.URLDecoder.decode(
                            encoded,
                            java.nio.charset.StandardCharsets.UTF_8.toString()
                        )
                        val pickupDetail = com.google.gson.Gson().fromJson(
                            decoded,
                            PickupDetail::class.java
                        )

                        PengantaranScreen(
                            navController = navController,
                            pickupDetail = pickupDetail
                        )
                    }
                }
            }
        }
    }
}