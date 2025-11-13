package com.example.nasabahcompose.ui.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nasabahcompose.data.UserData
import com.example.nasabahcompose.network.ApiService
import com.example.nasabahcompose.ui.components.AnimatedSnackbar
import com.example.nasabahcompose.ui.components.SnackbarMessage
import com.example.nasabahcompose.ui.components.SnackbarType
import kotlinx.coroutines.launch
import android.util.Log

private const val TAG = "LoginScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (UserData) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<SnackbarMessage?>(null) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val passwordFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val screenHeight = maxHeight
            val isSmallScreen = screenHeight < 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isSmallScreen) 24.dp else 32.dp)
                    .padding(vertical = if (isSmallScreen) 16.dp else 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Selamat Datang !",
                    fontWeight = FontWeight.Bold,
                    style = if (isSmallScreen)
                        MaterialTheme.typography.headlineMedium
                    else
                        MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF0B1D51),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(if (isSmallScreen) 24.dp else 40.dp))

                Text(
                    text = "Masuk ke Akun Anda",
                    style = if (isSmallScreen)
                        MaterialTheme.typography.bodyLarge
                    else
                        MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF0B1D51),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(if (isSmallScreen) 16.dp else 24.dp))

                if (errorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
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
                                text = "⚠️",
                                fontSize = 20.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = errorMessage!!,
                                color = Color(0xFFC62828),
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        errorMessage = null
                    },
                    label = { Text("Username", fontSize = if (isSmallScreen) 14.sp else 16.sp) },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocusRequester.requestFocus() }
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = if (isSmallScreen) 14.sp else 16.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (isSmallScreen) 52.dp else 56.dp),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF0B1D51),
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color(0xFF0B1D51),
                        focusedLabelColor = Color(0xFF0B1D51),
                        disabledBorderColor = Color.LightGray,
                        disabledTextColor = Color.Gray,
                        disabledLabelColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(if (isSmallScreen) 12.dp else 16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text("Password", fontSize = if (isSmallScreen) 14.sp else 16.sp) },
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (isPasswordVisible)
                            Icons.Default.Visibility
                        else Icons.Default.VisibilityOff

                        IconButton(
                            onClick = { isPasswordVisible = !isPasswordVisible },
                            enabled = !isLoading,
                            modifier = Modifier.size(if (isSmallScreen) 20.dp else 24.dp)
                        ) {
                            Icon(
                                imageVector = image,
                                contentDescription = null,
                                modifier = Modifier.size(if (isSmallScreen) 20.dp else 24.dp)
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (username.isNotBlank() && password.isNotBlank() && !isLoading) {
                                scope.launch {
                                    performLogin(
                                        username,
                                        password,
                                        context,
                                        onLoginSuccess,
                                        setLoading = { isLoading = it },
                                        setError = { errorMessage = it },
                                        setSnackbar = { snackbarMessage = it }
                                    )
                                }
                            }
                        }
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = if (isSmallScreen) 14.sp else 16.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (isSmallScreen) 52.dp else 56.dp)
                        .focusRequester(passwordFocusRequester),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = Color(0xFF0B1D51),
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color(0xFF0B1D51),
                        focusedLabelColor = Color(0xFF0B1D51),
                        disabledBorderColor = Color.LightGray,
                        disabledTextColor = Color.Gray,
                        disabledLabelColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(if (isSmallScreen) 24.dp else 32.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        when {
                            username.isBlank() && password.isBlank() -> {
                                errorMessage = "Username dan Password tidak boleh kosong"
                            }
                            username.isBlank() -> {
                                errorMessage = "Username tidak boleh kosong"
                            }
                            password.isBlank() -> {
                                errorMessage = "Password tidak boleh kosong"
                            }
                            else -> {
                                scope.launch {
                                    performLogin(
                                        username,
                                        password,
                                        context,
                                        onLoginSuccess,
                                        setLoading = { isLoading = it },
                                        setError = { errorMessage = it },
                                        setSnackbar = { snackbarMessage = it }
                                    )
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0B1D51),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF0B1D51).copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = if (isSmallScreen) 48.dp else 56.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(if (isSmallScreen) 20.dp else 24.dp)
                        )
                    } else {
                        Text(
                            text = "Login",
                            fontSize = if (isSmallScreen) 14.sp else 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Snackbar di atas semua content
        AnimatedSnackbar(
            message = snackbarMessage,
            onDismiss = { snackbarMessage = null },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

private suspend fun performLogin(
    username: String,
    password: String,
    context: android.content.Context,
    onLoginSuccess: (UserData) -> Unit,
    setLoading: (Boolean) -> Unit,
    setError: (String?) -> Unit,
    setSnackbar: (SnackbarMessage?) -> Unit
) {
    setLoading(true)
    setError(null)

    try {
        val result = ApiService.signIn(username, password)

        result.onSuccess { response ->
            setLoading(false)

            Log.d(TAG, "Login response - status: ${response.status}, success: ${response.success}")

            if (response.success && response.data != null) {
                val sharedPref = context.getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE)
                with(sharedPref.edit()) {
                    putString("token", response.data.accessToken)
                    putString("refresh_token", response.data.refreshToken)
                    apply()
                }

                val userRole = decodeRoleFromToken(response.data.accessToken)
                val userId = decodeUserIdFromToken(response.data.accessToken)

                val userData = UserData(
                    username = username,
                    role = userRole,
                    uid = null,
                    userId = userId
                )

                setSnackbar(
                    SnackbarMessage(
                        message = response.message ?: "Login berhasil! Selamat datang $username",
                        type = SnackbarType.SUCCESS,
                        duration = 2000L
                    )
                )

                kotlinx.coroutines.delay(500)
                onLoginSuccess(userData)
            } else {
                setError(response.message ?: "Login gagal, silakan coba lagi")
            }
        }

        result.onFailure { exception ->
            setLoading(false)

            val errorMsg = when {
                exception.message?.contains("Unable to resolve host") == true ||
                        exception.message?.contains("Failed to connect") == true ->
                    "Tidak dapat terhubung ke server. Periksa koneksi internet Anda"

                exception.message?.contains("timeout") == true ->
                    "Koneksi timeout. Coba lagi dalam beberapa saat"

                exception.message?.contains("401") == true ||
                        exception.message?.contains("wrong password") == true ||
                        exception.message?.contains("Invalid credentials") == true ->
                    "Username atau password salah. Periksa kembali"

                exception.message?.contains("404") == true ->
                    "User tidak ditemukan. Periksa username Anda"

                exception.message?.contains("500") == true ->
                    "Server sedang bermasalah. Coba lagi nanti"

                else -> "Login gagal: ${exception.message}"
            }

            setError(errorMsg)
            Log.e(TAG, "Login error: $errorMsg", exception)
        }
    } catch (e: Exception) {
        setLoading(false)
        setError("Terjadi kesalahan tidak terduga. Silakan coba lagi")
        Log.e(TAG, "Login exception", e)
    }
}

private fun decodeRoleFromToken(token: String): String {
    try {
        val parts = token.split(".")
        if (parts.size != 3) return "nasabah"

        val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
        Log.d(TAG, "JWT Payload: $payload")

        val roleRegex = """"role"\s*:\s*"([^"]+)"""".toRegex()
        val matchResult = roleRegex.find(payload)
        val role = matchResult?.groupValues?.get(1) ?: "nasabah"

        Log.d(TAG, "Extracted role: $role")
        return role

    } catch (e: Exception) {
        Log.e(TAG, "Error decoding token", e)
        return "nasabah"
    }
}

private fun decodeUserIdFromToken(token: String): String {
    try {
        val parts = token.split(".")
        if (parts.size != 3) return ""

        val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))

        val userIdRegex = """"userId"\s*:\s*"([^"]+)"""".toRegex()
        val subRegex = """"sub"\s*:\s*"([^"]+)"""".toRegex()

        val userId = userIdRegex.find(payload)?.groupValues?.get(1)
            ?: subRegex.find(payload)?.groupValues?.get(1)
            ?: ""

        Log.d(TAG, "Extracted userId: $userId")
        return userId

    } catch (e: Exception) {
        Log.e(TAG, "Error decoding userId from token", e)
        return ""
    }
}