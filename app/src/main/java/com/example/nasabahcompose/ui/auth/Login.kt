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

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val passwordFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()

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

            // Username field
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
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
                onValueChange = { password = it },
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
                                performLogin(username, password, context, onLoginSuccess) { isLoading = it }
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
                    if (username.isNotBlank() && password.isNotBlank()) {
                        scope.launch {
                            performLogin(username, password, context, onLoginSuccess) { isLoading = it }
                        }
                    } else {
                        Toast.makeText(
                            context,
                            "Username dan Password tidak boleh kosong",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                enabled = !isLoading && username.isNotBlank() && password.isNotBlank(),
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
}

private suspend fun performLogin(
    username: String,
    password: String,
    context: android.content.Context,
    onLoginSuccess: (UserData) -> Unit,
    setLoading: (Boolean) -> Unit
) {
    setLoading(true)

    try {
        val result = ApiService.signIn(username, password)

        result.onSuccess { response ->
            setLoading(false)

            Log.d(TAG, "Login response - status: ${response.status}, success: ${response.success}")
            Log.d(TAG, "Token data: ${response.data}")

            if (response.success && response.data != null) {
                // Save access token
                val sharedPref = context.getSharedPreferences("AppPrefs", android.content.Context.MODE_PRIVATE)
                with(sharedPref.edit()) {
                    putString("token", response.data.accessToken)
                    putString("refreshToken", response.data.refreshToken)
                    apply()
                }

                Log.d(TAG, "Token saved successfully")

                // Decode JWT token untuk mendapatkan user info
                val userRole = decodeRoleFromToken(response.data.accessToken)

                Log.d(TAG, "Decoded role from token: $userRole")

                // Create UserData dengan informasi yang didapat
                val userData = UserData(
                    username = username,
                    role = userRole,
                    uid = null
                )

                onLoginSuccess(userData)

                Toast.makeText(
                    context,
                    response.message ?: "Login berhasil",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    response.message ?: "Login gagal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        result.onFailure { exception ->
            setLoading(false)
            val errorMessage = when {
                exception.message?.contains("Unable to resolve host") == true ||
                        exception.message?.contains("timeout") == true ->
                    "Koneksi internet bermasalah"
                exception.message?.contains("401") == true ||
                        exception.message?.contains("Invalid credentials") == true ->
                    "Username atau password salah"
                else -> "Login gagal: ${exception.message}"
            }
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            Log.e(TAG, "Login error: $errorMessage", exception)
        }
    } catch (e: Exception) {
        setLoading(false)
        Toast.makeText(
            context,
            "Terjadi kesalahan: ${e.message}",
            Toast.LENGTH_LONG
        ).show()
        Log.e(TAG, "Login exception", e)
    }
}

// Decode role dari JWT token
private fun decodeRoleFromToken(token: String): String {
    try {
        // JWT format: header.payload.signature
        val parts = token.split(".")
        if (parts.size != 3) return "nasabah"

        // Decode payload (base64)
        val payload = String(android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE))
        Log.d(TAG, "JWT Payload: $payload")

        // Parse JSON untuk mendapatkan role
        // Payload format: {"user_id":"...","role":"nasabah","exp":...,"iat":...}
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