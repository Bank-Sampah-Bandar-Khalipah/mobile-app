package com.example.nasabahcompose.data

import com.google.gson.annotations.SerializedName

// ========== REQUEST MODELS ==========

// Request model untuk menambah sampah baru
data class AddTrashRequest(
    @SerializedName("Trash")
    val trash: String,
    @SerializedName("Price")
    val price: String
)

// Request model untuk edit sampah
data class EditTrashRequest(
    @SerializedName("Trash")
    val trash: String,
    @SerializedName("Price")
    val price: String
)

// ========== RESPONSE MODELS ==========

// Generic response untuk operasi add/edit/delete
data class GenericResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String
)

// Response model untuk API Trash
data class TrashResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: List<TrashItem>?
)

// Model untuk item sampah dari API
data class TrashItem(
    @SerializedName("id")
    val id: String,
    @SerializedName("trash")
    val trash: String,  // nama jenis sampah
    @SerializedName("price")
    val price: String,  // harga dalam string
    @SerializedName("createdAt")
    val createdAt: Long,
    @SerializedName("updatedAt")
    val updatedAt: Long?
)

// Model untuk UI (backward compatible dengan struktur lama)
data class Trash(
    val name: String,           // nama sampah
    val price: Int,             // harga per kg
    val imageRes: Int? = null,  // resource drawable (optional)
    val category: String,       // kategori sampah
    val id: String = ""         // ID dari API (optional, default empty)
)

// Extension function untuk convert TrashItem ke Trash
fun TrashItem.toTrash(): Trash {
    return Trash(
        name = this.trash,
        price = this.price.toIntOrNull() ?: 0,
        imageRes = null,        // akan di-handle di UI dengan placeholder
        category = this.trash,  // gunakan nama trash sebagai category
        id = this.id
    )
}