package com.example.projekakhir.core.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun formatTransactionDate(dateStr: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val transactionDate = sdf.parse(dateStr) ?: return dateStr

        val today = Calendar.getInstance()
        val trxCal = Calendar.getInstance().apply { time = transactionDate }

        val isSameYear = today.get(Calendar.YEAR) == trxCal.get(Calendar.YEAR)
        val dayDiff = today.get(Calendar.DAY_OF_YEAR) - trxCal.get(Calendar.DAY_OF_YEAR)

        when {
            isSameYear && dayDiff == 0 -> "Today"
            isSameYear && dayDiff == 1 -> "Yesterday"
            else -> {
                val displayFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                displayFormat.format(transactionDate)
            }
        }
    } catch (e: Exception) {
        dateStr
    }
}