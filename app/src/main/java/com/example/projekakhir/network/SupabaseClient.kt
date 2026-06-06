package com.example.projekakhir.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    private const val SUPABASE_URL = "https://wffgdtlrrttuzmfpxbrd.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6IndmZmdkdGxycnR0dXptZnB4YnJkIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Nzg4Njk5MzQsImV4cCI6MjA5NDQ0NTkzNH0.XFUc7h1o-hIkJunrHNKWC520lWexsCg4ZqpV-0U-pU0"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Storage)
    }
}