package com.example.projekakhir.data.repository

import com.example.projekakhir.domain.model.ProfileRequest
import com.example.projekakhir.network.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class InitialWallet(
    val user_id: String,
    val balance: Double = 0.0,
    val currency: String = "USD"
)

class AuthRepository {

    suspend fun register(emailInput: String, passwordInput: String, fullName: String): Result<Unit> {
        return try {
            // 1. Daftarkan Akun ke Auth
            SupabaseClient.client.auth.signUpWith(Email) {
                email = emailInput
                password = passwordInput
            }

            // 2. Ambil User ID yang baru dibuat
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
                ?: throw Exception("Gagal mendapatkan User ID setelah registrasi")

            // 3. Masukkan nama ke tabel profiles
            val profile = ProfileRequest(id = userId, fullName = fullName)
            SupabaseClient.client.postgrest["profiles"].insert(profile)

            // 4. wallet baru untuk setiap user
            val initialWallet = InitialWallet(user_id = userId)
            SupabaseClient.client.postgrest["wallets"].insert(initialWallet)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(emailInput: String, passwordInput: String): Result<Unit> {
        return try {
            SupabaseClient.client.auth.signInWith(Email) {
                email = emailInput
                password = passwordInput
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        try {
            SupabaseClient.client.auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}