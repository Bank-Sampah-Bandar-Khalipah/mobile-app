package com.example.nasabahcompose.data

import androidx.compose.ui.graphics.vector.ImageVector
import com.google.gson.annotations.SerializedName

// ✅ Data untuk pass antara AdminAddScreen → AdminGatheringScreen
data class WasteItemData(
    @SerializedName("id")
    val id: String, // ✅ PENTING: Ini adalah detailId dari transaction.details[].id
    @SerializedName("name")
    val name: String,
    @SerializedName("pricePerKg")
    val pricePerKg: Double,
    @SerializedName("quantity")
    val quantity: Double
)

// ✅ Data untuk UI di AdminGatheringScreen
data class WasteItem(
    val id: String, // detailId
    val name: String,
    val pricePerKg: Double,
    val icon: ImageVector,
    val quantity: Double
)

// ✅ Context untuk tahu apakah dari pickup atau transaksi baru
data class TransactionContext(
    val transaction: Transaction?,
    val fromPickup: Boolean
)