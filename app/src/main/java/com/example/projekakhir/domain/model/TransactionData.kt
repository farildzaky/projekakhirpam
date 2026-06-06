package com.example.projekakhir.domain.model

import com.example.projekakhir.R

data class TransactionData(
    val id: String = "",
    val iconId: Int = R.drawable.regis,
    val iconUrl: String? = null,
    val categoryName: String,
    val date: String,
    val amount: String,
    val isIncome: Boolean
)