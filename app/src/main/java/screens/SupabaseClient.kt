package com.example.blink.screens

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage

object SupabaseClient {

    // Your credentials
    private const val SUPABASE_URL = "https://sumowbcypgxwjopkbkrh.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_jGFqyIbXGnmR6BfgfE1mOg_DPkQtlk3"

    // Correct initialization using createSupabaseClient
    val client: SupabaseClient by lazy {
        createSupabaseClient(SUPABASE_URL, SUPABASE_KEY) {
            install(Storage)
        }
    }

    // Shortcut accessor
    val storage get() = client.storage
}