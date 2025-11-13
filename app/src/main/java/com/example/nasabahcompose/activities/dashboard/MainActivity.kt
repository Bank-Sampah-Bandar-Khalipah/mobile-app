package com.example.nasabahcompose.activities.dashboard

import android.content.Context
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
import com.example.nasabahcompose.data.PickupDetail
import com.example.nasabahcompose.data.UserCache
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
import com.example.nasabahcompose.utils.TokenManager
import kotlinx.coroutines.launch

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val systemUiController =
                com.google.accompanist.systemuicontroller.rememberSystemUiController()

            SideEffect {
                systemUiController.setStatusBarColor(
                    color = Color(0xFF0B1D51),
                    darkIcons = false
                )
                systemUiController.setNavigationBarColor(
                    color = Color.White,
                    darkIcons = true
                )
            }

            val navController = rememberNavController()
            val scope = rememberCoroutineScope()

            var isCheckingAuth by remember { mutableStateOf(true) }
            var isLoggedIn by remember { mutableStateOf(false) }
            var username by remember { mutableStateOf("") }
            var userRole by remember { mutableStateOf("") }

            // ✅ Monitor token state
            val tokenState by TokenManager.tokenState.collectAsState()

            LaunchedEffect(Unit) {
                AuthManager.checkUserAuth(
                    context = this@MainActivity,
                    onResult = { loggedIn, savedUsername, savedRole ->
                        isLoggedIn = loggedIn
                        username = savedUsername
                        userRole = savedRole
                        isCheckingAuth = false

                        // ✅ Start auto refresh jika logged in
                        if (loggedIn) {
                            TokenManager.startAutoRefresh(this@MainActivity, scope)
                            Log.d(TAG, "✅ Token auto-refresh started")
                        }

                        Log.d(
                            TAG,
                            "Auth check completed - logged in: $loggedIn, user: $savedUsername, role: $savedRole"
                        )
                    }
                )
            }

            // ✅ Stop auto refresh saat activity destroyed
            DisposableEffect(Unit) {
                onDispose {
                    if (isLoggedIn) {
                        TokenManager.stopAutoRefresh()
                        Log.d(TAG, "✅ Token auto-refresh stopped")
                    }
                }
            }

            if (isCheckingAuth) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF0B1D51))
                }
            } else {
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
                    composable("login") {
                        LoginScreen(onLoginSuccess = { userData ->
                            Log.d(
                                TAG,
                                "Login success callback - username: ${userData.username}, role: ${userData.role}"
                            )

                            username = userData.username
                            userRole = userData.role
                            isLoggedIn = true

                            UserCache.put(userData.userId, userData.username)

                            val sharedPref = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
                            val accessToken = sharedPref.getString("token", "") ?: ""
                            val refreshToken = sharedPref.getString("refresh_token", "") ?: ""

                            AuthManager.saveLoginState(
                                this@MainActivity,
                                userData.username,
                                userData.role,
                                accessToken,
                                refreshToken
                            )

                            // ✅ Start auto refresh setelah login
                            TokenManager.startAutoRefresh(this@MainActivity, scope)
                            Log.d(TAG, "✅ Token auto-refresh started after login")

                            val destination = if (userData.role == "admin") "admin_home" else "home"
                            Log.d(TAG, "Navigating to: $destination")

                            navController.navigate(destination) {
                                popUpTo("login") {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        })
                    }

                    // Admin Home Screen
                    composable("admin_home") {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            bottomBar = {
                                AdminBottomNavigation(
                                    navController = navController,
                                    currentRoute = currentRoute
                                )
                            }
                        ) { paddingValues ->
                            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                                AdminHomeScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    // Admin Create User Screen
                    composable("admin_create_user") {
                        AdminCreateUserScreen(
                            username = username,
                            navController = navController
                        )
                    }

                    // Admin User Management Screen
                    composable("admin_user_management") {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            bottomBar = {
                                AdminBottomNavigation(
                                    navController = navController,
                                    currentRoute = currentRoute
                                )
                            }
                        ) { paddingValues ->
                            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                                AdminUserManagementScreen(
                                    username = username,
                                    navController = navController
                                )
                            }
                        }
                    }

                    // Admin User Screen (Profile)
                    composable("admin_user") {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            bottomBar = {
                                AdminBottomNavigation(
                                    navController = navController,
                                    currentRoute = currentRoute
                                )
                            }
                        ) { paddingValues ->
                            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                                AdminUserScreen(
                                    username = username,
                                    navController = navController,
                                    onLogout = {
                                        UserCache.clear()
                                        TokenManager.stopAutoRefresh() // ✅ Stop auto refresh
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

                    composable("admin_withdrawal") {
                        AdminWithdrawalScreen(
                            username = username,
                            navController = navController
                        )
                    }

                    composable("admin_edit_information") {
                        AdminEditInformationScreen(
                            username = username,
                            navController = navController
                        )
                    }

                    composable("admin_pickup") {
                        AdminPickUpScreen(
                            username = username,
                            navController = navController
                        )
                    }

                    composable(
                        route = "admin_pickup_detail/{transactionId}",
                        arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
                        AdminPickUpDetailScreen(
                            transactionId = transactionId,
                            navController = navController
                        )
                    }

                    composable(
                        route = "admin_gathering/{wasteDataJson}/{transactionContextJson}",
                        arguments = listOf(
                            navArgument("wasteDataJson") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            },
                            navArgument("transactionContextJson") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val wasteDataJson = backStackEntry.arguments?.getString("wasteDataJson")
                        val transactionContextJson = backStackEntry.arguments?.getString("transactionContextJson")
                        AdminGatheringScreen(
                            username = username,
                            navController = navController,
                            wasteDataJson = wasteDataJson,
                            transactionContextJson = transactionContextJson
                        )
                    }

                    composable("admin_gathering") {
                        AdminGatheringScreen(
                            username = username,
                            navController = navController,
                            wasteDataJson = null,
                            transactionContextJson = null
                        )
                    }

                    composable(
                        route = "admin_add/{transactionJson}",
                        arguments = listOf(
                            navArgument("transactionJson") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val transactionJson = backStackEntry.arguments?.getString("transactionJson")
                        AdminAddScreen(
                            username = username,
                            navController = navController,
                            transactionJson = transactionJson
                        )
                    }

                    composable("admin_add") {
                        AdminAddScreen(
                            username = username,
                            navController = navController,
                            transactionJson = null
                        )
                    }

                    composable("admin_edit_profile") {
                        AdminEditProfileScreen(
                            username = username,
                            navController = navController
                        )
                    }

                    composable("admin_edit_password") {
                        AdminEditPasswordScreen(
                            username = username,
                            navController = navController
                        )
                    }

                    composable("admin_privacy_policy") {
                        AdminPrivacyPolicyScreen(
                            username = username,
                            navController = navController
                        )
                    }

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
                        TrashPriceScreen(navController = navController)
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
                        val addressEncoded =
                            backStackEntry.arguments?.getString("userAddress") ?: ""

                        val decoded = java.net.URLDecoder.decode(
                            encoded,
                            java.nio.charset.StandardCharsets.UTF_8.toString()
                        )
                        val userAddress = java.net.URLDecoder.decode(
                            addressEncoded,
                            java.nio.charset.StandardCharsets.UTF_8.toString()
                        )

                        val pickupDetail =
                            com.google.gson.Gson().fromJson(decoded, PickupDetail::class.java)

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