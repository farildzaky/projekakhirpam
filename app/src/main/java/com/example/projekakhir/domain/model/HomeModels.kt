package com.example.projekakhir.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("avatar_url") val avatarUrl: String? = null
) {

}

@Serializable
data class Wallet(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    val balance: Double = 0.0,
    val currency: String = "USD"
)

@Serializable
data class TransactionModel(
    val id: String? = null,
    @SerialName("wallet_id") val walletId: String,
    @SerialName("merchant_id") val merchantId: String? = null,
    val name: String = "",
    val amount: Double,
    val status: String = "",
    @SerialName("transaction_date") val transactionDate: String = "",
    @SerialName("transaction_time") val transactionTime: String = "00:00:00",
    val notes: String? = null,
    @SerialName("invoice_url") val invoiceUrl: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    val merchants: MerchantEmbed? = null
)
@Serializable
data class MerchantEmbed(
    val name: String? = null,
    @SerialName("logo_url") val logoUrl: String? = null
)