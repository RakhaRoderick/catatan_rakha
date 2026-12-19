package com.rakha.catatanku.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Konfigurasi klien Supabase.
 * Isi [SUPABASE_URL] dan [SUPABASE_ANON_KEY] dengan kredensial proyek Supabase Anda.
 */
object SupabaseClient {
    const val SUPABASE_URL = "https://egvhqxrhgwfilgubfipx.supabase.co"
    const val SUPABASE_ANON_KEY = "sb_publishable_BIyPK6EGKUJHEYgl3-d-Xg_Q-QMG5J2"

    val client by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_ANON_KEY
        ) {
            install(Postgrest)
        }
    }
                    }