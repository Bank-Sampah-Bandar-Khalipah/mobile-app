package com.example.nasabahcompose.ui.nasabah.components.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nasabahcompose.data.WithdrawalData
import com.example.nasabahcompose.data.toBalanceString
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryTable(withdrawals: List<WithdrawalData>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(0.5f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Box(modifier = Modifier.weight(1.5f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Tanggal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Box(modifier = Modifier.weight(1.2f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Nominal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Box(modifier = Modifier.weight(1.5f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Status",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
            Divider()
        }

        // Data rows
        itemsIndexed(withdrawals) { index, withdrawal ->
            HistoryRow(
                number = index + 1,
                withdrawal = withdrawal
            )
        }
    }
}

@Composable
private fun HistoryRow(
    number: Int,
    withdrawal: WithdrawalData
) {
    // Format date
    val date = try {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        sdf.format(Date(withdrawal.createdAt * 1000))
    } catch (e: Exception) {
        "-"
    }

    // Format amount
    val amount = "Rp ${withdrawal.amount.toBalanceString()}"

    // Map status
    val statusText = when (withdrawal.status.lowercase()) {
        "berhasil" -> "Berhasil"
        "gagal" -> "Gagal"
        "menunggu", "proses" -> "Proses"
        else -> withdrawal.status
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(0.5f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString().padStart(2, '0'),
                fontSize = 13.sp
            )
        }

        Box(
            modifier = Modifier.weight(1.5f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = date,
                fontSize = 13.sp
            )
        }

        Box(
            modifier = Modifier.weight(1.2f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = amount,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier.weight(1.5f),
            contentAlignment = Alignment.Center
        ) {
            StatusBadge(statusText)
        }
    }
}