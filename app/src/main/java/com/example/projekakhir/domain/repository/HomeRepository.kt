package com.example.projekakhir.data.repository

import com.example.projekakhir.domain.model.Merchant
import com.example.projekakhir.domain.model.ProfileResponse
import com.example.projekakhir.domain.model.TransactionModel
import com.example.projekakhir.domain.model.TransactionRequest
import com.example.projekakhir.domain.model.Wallet
import com.example.projekakhir.network.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage

class HomeRepository {

    private fun getCurrentUserId(): String {
        return SupabaseClient.client.auth.currentUserOrNull()?.id
            ?: throw Exception("User belum login")
    }

    fun getCurrentUserIdPublic(): String {
        return getCurrentUserId()
    }

    suspend fun uploadAvatar(imageBytes: ByteArray, userId: String): Result<String>{
        return try {
            val fileName = "avatar_$userId.jpg"

            SupabaseClient.client.storage["Mobile"]
                .upload(fileName, imageBytes, upsert = true)

            val publicUrl = SupabaseClient.client.storage["Mobile"].publicUrl(fileName)

            Result.success(publicUrl)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(): Result<ProfileResponse> {
        return try {
            val userId = getCurrentUserId()
            val profile = SupabaseClient.client.postgrest["profiles"]
                .select(columns = Columns.ALL) {
                    filter { eq("id", userId) }
                }.decodeSingle<ProfileResponse>()
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(newName: String, avatarUrl: String? = null): Result<Unit> {
        return try {
            val userId = getCurrentUserId()
            SupabaseClient.client.postgrest["profiles"]
                .update({
                    set("full_name", newName)
                    if (avatarUrl != null) set("avatar_url", avatarUrl)
                }) {
                    filter { eq("id", userId) }
                }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserWallet(): Result<Wallet> {
        return try {
            val userId = getCurrentUserId()

            val wallets = SupabaseClient.client.postgrest["wallets"]
                .select { filter { eq("user_id", userId) } }
                .decodeList<Wallet>()

            if (wallets.isNotEmpty()) {
                Result.success(wallets.first())
            } else {
                Result.failure(Exception("Dompet tidak ditemukan"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(Exception("Error Wallet: ${e.message}"))
        }
    }

    suspend fun getRecentTransactions(): Result<List<TransactionModel>> {
        return try {
            val userId = getCurrentUserId()

            val wallet = SupabaseClient.client.postgrest["wallets"]
                .select { filter { eq("user_id", userId) } }
                .decodeSingle<Wallet>()

            val walletId = wallet.id ?: throw Exception("Wallet ID tidak ditemukan")

            val transactions = SupabaseClient.client.postgrest["transactions"]
                .select(columns = Columns.raw("*, merchants(name, logo_url)")) {
                    filter { eq("wallet_id", walletId) }
                    order("transaction_date", order = Order.DESCENDING)
                    limit(10)
                }.decodeList<TransactionModel>()

            Result.success(transactions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllTransactions(): Result<List<TransactionModel>> {
        return try{
            val userId = getCurrentUserId()
            val wallet = SupabaseClient.client.postgrest["wallets"]
                .select {filter{eq("user_id", userId)}}
                .decodeSingle<Wallet>()
            val walletId = wallet.id ?: throw Exception("Wallet ID tidak ditemukan")

            val transactions = SupabaseClient.client.postgrest["transactions"]
                .select(columns = Columns.raw("*, merchants(name, logo_url)")) {
                    filter { eq("wallet_id", walletId) }
                    order("transaction_date", order = Order.DESCENDING)
                }.decodeList<TransactionModel>()

            Result.success(transactions)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun getDetailTransactions(transactionId: String): Result<TransactionModel>{
        return try{
            val transaction = SupabaseClient.client.postgrest["transactions"]
                .select(columns = Columns.raw("*, merchants(name, logo_url)")) {
                    filter { eq("id", transactionId) }
                }
                .decodeSingle<TransactionModel>()
            Result.success(transaction)
        }catch (e: Exception){
            Result.failure(e)
        }
    }


    suspend fun addTransaction(nameInput: String, amountInput: Double, statusInput: String, transactionDateInput: String, timeInput: String = "00:00:00", invoiceUrlInput: String? = null, merchantIdInput: String? = null): Result<Unit>{
        return try {
            val userId = getCurrentUserId()

            // Ambil wallet milik user
            val wallet = SupabaseClient.client.postgrest["wallets"]
                .select { filter { eq("user_id", userId) } }
                .decodeSingle<Wallet>()
            val walletId = wallet.id ?: throw Exception("Wallet ID tidak ditemukan")

            // INSERT transaksi baru
            val transaction = TransactionRequest(
                walletId = walletId,
                name = nameInput,
                amount = amountInput,
                status = statusInput,
                transactionDate = transactionDateInput,
                transactionTime = timeInput,
                invoiceUrl = invoiceUrlInput,
                merchantId = merchantIdInput
            )
            SupabaseClient.client.postgrest["transactions"].insert(transaction)

            val currentWallet = SupabaseClient.client.postgrest["wallets"]
                .select {filter { eq("id", walletId) } }
                .decodeSingle<Wallet>()

            // UPDATE saldo wallet
            val newBalance = if ( statusInput == "income") {
                currentWallet.balance + amountInput
            } else {
                currentWallet.balance - amountInput
            }

            SupabaseClient.client.postgrest["wallets"]
                .update({ set("balance", newBalance) }) {
                    filter { eq("id", walletId) }
                }

            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun getMerchants(): Result<List<Merchant>> {
        return try {
            val merchants = SupabaseClient.client.postgrest["merchants"]
                .select()
                .decodeList<Merchant>()
            Result.success(merchants)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}