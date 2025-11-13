package com.example.nasabahcompose.data

object UserCache {
    private val cache = mutableMapOf<String, String>()

    fun put(userId: String, username: String) {
        cache[userId] = username
    }

    fun get(userId: String): String {
        return cache[userId] ?: userId.take(8) // Fallback ke 8 karakter pertama UUID
    }

    fun clear() {
        cache.clear()
    }
}