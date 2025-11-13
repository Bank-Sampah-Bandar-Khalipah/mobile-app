package com.example.nasabahcompose.data

import java.text.SimpleDateFormat
import java.util.*

data class PickupDetail(
    val idLaporan: String = generateReportId(),
    val petugas: String = "Menunggu Petugas",
    val tanggalWaktu: String = getCurrentDateTime(),
    val listSampah: List<Triple<String, Float, Int>> = emptyList()
) {
    companion object {
        fun generateReportId(): String {
            val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
            val dateStr = dateFormat.format(Date())
            val random = (1000..9999).random()
            return "RPT-$dateStr-$random"
        }

        fun getCurrentDateTime(): String {
            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            return dateFormat.format(Date())
        }
    }
}