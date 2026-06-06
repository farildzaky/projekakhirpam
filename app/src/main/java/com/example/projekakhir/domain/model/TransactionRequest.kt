package com.example.projekakhir.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TransactionRequest(
        @SerialName("wallet_id") val walletId: String,
        @SerialName("merchant_id") val merchantId: String? = null,
        val name: String,
        val amount : Double,
        val status: String,
        @SerialName("transaction_date") val transactionDate: String,
        @SerialName("transaction_time") val transactionTime: String = "00:00:00",

        @SerialName("invoice_url") val invoiceUrl: String? = null
)

@Serializable
data class Merchant(
    val id: String,
    val name: String,
    @SerialName("logo_url") val logoUrl: String
)
