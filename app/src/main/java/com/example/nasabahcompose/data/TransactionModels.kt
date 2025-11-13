package com.example.nasabahcompose.data

import com.google.gson.annotations.SerializedName

// ========== REQUEST MODELS ==========

// Request untuk Create Transaction (Antar/Jemput)
data class CreateTransactionRequest(
    @SerializedName("alamat")
    val alamat: String,
    @SerializedName("no_hp")
    val noHp: String,
    @SerializedName("details")
    val details: List<TransactionDetailRequest>
)

// ✅ UPDATED: Tambahkan trashInfoId untuk update transaction
data class TransactionDetailRequest(
    @SerializedName("trash_info_id")
    val trashInfoId: String? = null, // Optional untuk backward compatibility
    @SerializedName("jenis_sampah")
    val jenisSampah: String,
    @SerializedName("weight_kg")
    val weightKg: Float
)

// Request untuk Update Status Transaction
data class UpdateTransactionStatusRequest(
    @SerializedName("status")
    val status: String
)

// ========== RESPONSE MODELS ==========

// Response untuk Create Transaction
data class CreateTransactionResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: TransactionData?
)

data class TransactionData(
    @SerializedName("transaction_id")
    val transactionId: String?
)

// Response untuk Get Transactions
data class TransactionsResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: List<Transaction>?
)

// Response untuk Single Transaction
data class TransactionResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: Transaction?
)

// Model Transaction lengkap
data class Transaction(
    @SerializedName("id")
    val id: String,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("status")
    val status: String, // menunggu, diproses, selesai, ditolak
    @SerializedName("deliver_method")
    val method: String, // "antar sendiri" atau "dijemput"
    @SerializedName("alamat")
    val address: String,
    @SerializedName("no_hp")
    val phoneNumber: String,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long?,
    @SerializedName("details")
    val details: List<TransactionDetail>
)

data class TransactionDetail(
    @SerializedName("id")
    val id: String,
    @SerializedName("transaction_id")
    val transactionId: String,
    @SerializedName("trash_info_id")
    val trashInfoId: String,
    @SerializedName("jenis_sampah")
    val jenisSampah: String?,
    @SerializedName("weight_kg")
    val weightKg: Float,
    @SerializedName("subtotal")
    val subtotal: Int,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("updated_at")
    val updatedAt: Long?
)

// ========== UI MODELS ==========

// Model untuk UI Display
data class TransactionUI(
    val id: String,
    val status: String,
    val statusColor: androidx.compose.ui.graphics.Color,
    val method: String,
    val methodIcon: Int, // drawable resource
    val address: String,
    val phoneNumber: String,
    val tanggalWaktu: String,
    val totalBerat: Float,
    val totalHarga: Int,
    val itemCount: Int,
    val items: List<TransactionItemUI>
)

data class TransactionItemUI(
    val jenisSampah: String,
    val berat: Float,
    val harga: Int,
    val icon: Int // drawable resource
)

data class UserDetailResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String?,
    @SerializedName("data")
    val data: UserDetailData?
)

data class UserDetailData(
    @SerializedName("id")
    val id: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("role")
    val role: String?,
    @SerializedName("email")
    val email: String?
)

// ========== TRASH INFO CACHE ==========

object TrashInfoCache {
    private val cache = mutableMapOf<String, String>() // id -> name
    private val reverseCache = mutableMapOf<String, String>() // name -> id

    fun put(id: String, name: String) {
        cache[id] = name
        reverseCache[name.lowercase()] = id
        android.util.Log.d("TrashInfoCache", "Cached: $id -> $name")
    }

    fun get(id: String): String? = cache[id]

    // ✅ NEW: Helper untuk mencari ID berdasarkan nama
    fun findIdByName(name: String): String? {
        val nameKey = name.lowercase()
        val directMatch = reverseCache[nameKey]
        if (directMatch != null) {
            android.util.Log.d("TrashInfoCache", "✅ Found direct match: $name -> $directMatch")
            return directMatch
        }

        // Fallback: cari partial match
        val partialMatch = reverseCache.entries.firstOrNull { (cachedName, _) ->
            cachedName.contains(nameKey) || nameKey.contains(cachedName)
        }

        if (partialMatch != null) {
            android.util.Log.d("TrashInfoCache", "✅ Found partial match: $name -> ${partialMatch.value}")
            return partialMatch.value
        }

        android.util.Log.w("TrashInfoCache", "❌ No match found for: $name")
        return null
    }

    fun putAll(items: List<TrashItem>) {
        items.forEach {
            cache[it.id] = it.trash
            reverseCache[it.trash.lowercase()] = it.id
        }
        android.util.Log.d("TrashInfoCache", "Cached ${items.size} items")
    }

    fun clear() {
        cache.clear()
        reverseCache.clear()
    }

    // ✅ NEW: Debug method
    fun printCache() {
        android.util.Log.d("TrashInfoCache", "=== Cache Contents ===")
        cache.forEach { (id, name) ->
            android.util.Log.d("TrashInfoCache", "$id -> $name")
        }
    }
}

// ========== EXTENSION FUNCTIONS ==========

// Helper function untuk resolve jenis sampah
private fun resolveJenisSampah(detail: TransactionDetail): String {
    // 1. Cek jika jenisSampah sudah ada dari API
    if (!detail.jenisSampah.isNullOrEmpty()) {
        return detail.jenisSampah
    }

    // 2. Cek dari cache
    val cachedName = TrashInfoCache.get(detail.trashInfoId)
    if (cachedName != null) {
        return cachedName
    }

    // 3. Fallback ke "Sampah" dengan hint ID
    return "Sampah"
}

// Extension function untuk convert Transaction ke TransactionUI
fun Transaction.toUI(): TransactionUI {
    val totalBerat = details.sumOf { it.weightKg.toDouble() }.toFloat()
    val totalHarga = details.sumOf { it.subtotal }

    // Status color mapping
    val statusColor = when (status.lowercase()) {
        "menunggu" -> androidx.compose.ui.graphics.Color(0xFFFFA726)
        "berhasil" -> androidx.compose.ui.graphics.Color(0xFF66BB6A)
        "ditolak" -> androidx.compose.ui.graphics.Color(0xFFEF5350)
        else -> androidx.compose.ui.graphics.Color.Gray
    }

    val statusText = when (status.lowercase()) {
        "menunggu" -> "Menunggu"
        "berhasil" -> "Berhasil"
        "ditolak" -> "Ditolak"
        else -> status
    }

    val methodIcon = if (method == "dijemput") {
        com.example.nasabahcompose.R.drawable.dijemput_ic
    } else {
        com.example.nasabahcompose.R.drawable.antar_ic
    }

    val tanggalWaktu = formatTimestamp(createdAt)

    // Convert details dengan resolver
    val items = details.map { detail ->
        val jenisSampahResolved = resolveJenisSampah(detail)
        TransactionItemUI(
            jenisSampah = jenisSampahResolved,
            berat = detail.weightKg,
            harga = detail.subtotal,
            icon = getTrashIconSafe(jenisSampahResolved)
        )
    }

    return TransactionUI(
        id = id,
        status = statusText,
        statusColor = statusColor,
        method = method,
        methodIcon = methodIcon,
        address = address,
        phoneNumber = phoneNumber,
        tanggalWaktu = tanggalWaktu,
        totalBerat = totalBerat,
        totalHarga = totalHarga,
        itemCount = details.size,
        items = items
    )
}

// Helper functions
private fun formatTimestamp(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale("id", "ID"))
    return sdf.format(java.util.Date(timestamp * 1000))
}

private fun getTrashIconSafe(jenisSampah: String?): Int {
    if (jenisSampah == null) {
        return com.example.nasabahcompose.R.drawable.botol
    }

    val sampahLower = jenisSampah.lowercase()

    return when {
        sampahLower.contains("plastik") ||
                sampahLower.contains("botol") ||
                sampahLower.contains("pet") -> com.example.nasabahcompose.R.drawable.botol

        sampahLower.contains("kardus") ||
                sampahLower.contains("karton") ||
                sampahLower.contains("box") -> com.example.nasabahcompose.R.drawable.kardus2

        sampahLower.contains("kertas") ||
                sampahLower.contains("hvs") ||
                sampahLower.contains("buku") ||
                sampahLower.contains("koran") -> com.example.nasabahcompose.R.drawable.kertas

        sampahLower.contains("kaca") ||
                sampahLower.contains("gelas") ||
                sampahLower.contains("botol kaca") -> com.example.nasabahcompose.R.drawable.botol

        sampahLower.contains("logam") ||
                sampahLower.contains("besi") ||
                sampahLower.contains("aluminium") ||
                sampahLower.contains("kaleng") -> com.example.nasabahcompose.R.drawable.botol

        else -> com.example.nasabahcompose.R.drawable.botol
    }
}