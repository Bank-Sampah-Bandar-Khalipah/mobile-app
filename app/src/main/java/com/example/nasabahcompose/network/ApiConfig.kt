package com.example.nasabahcompose.network

object ApiConfig {
    // Konfigurasi Backend
    private const val HOST = "103.176.78.56" // Ganti dengan IP/domain server Anda
    private const val PORT = "3939"         // Ganti dengan port server Anda
    private const val PREFIX = "/api/v1"       // Prefix API

    // Base URL
    const val BASE_URL = "http://$HOST:$PORT$PREFIX"

    // Endpoints
    const val SIGNIN = "/auth/signin"
    const val SIGNOUT = "/auth/signout"
    const val SIGNUP = "/auth/signup"

    // Full URLs (untuk debugging)
    fun getFullUrl(endpoint: String) = "$BASE_URL$endpoint"
}