package com.rakha.catatanku.data

import io.github.jan.supabase.SupabaseClient as SupabaseSdkClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/**
 * Satu-satunya pintu data bagi ViewModel.
 * Menggabungkan operasi CRUD Supabase untuk catatan dan PengaturanDataStore untuk preferensi lokal.
 */
class CatatanRepository(
    private val pengaturan: PengaturanDataStore,
    private val supabase: SupabaseSdkClient = SupabaseClient.client
) {
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val tampilkanIsi: Flow<Boolean> = pengaturan.tampilkanIsi

    @Serializable
    private data class CatatanPayload(
        val judul: String,
        val isi: String,
        val kategori: String
    )

    suspend fun getAllCatatan(): List<Catatan> {
        return supabase.from(NAMA_TABEL)
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<Catatan>()
    }

    suspend fun insertCatatan(judul: String, isi: String, kategori: String): Catatan {
        val payload = CatatanPayload(
            judul = judul,
            isi = isi,
            kategori = kategori.ifBlank { "Umum" }
        )
        return supabase.from(NAMA_TABEL)
            .insert(payload) {
                select()
            }
            .decodeSingle<Catatan>()
    }

    suspend fun updateCatatan(id: Long, judul: String, isi: String, kategori: String): Catatan {
        val payload = CatatanPayload(
            judul = judul,
            isi = isi,
            kategori = kategori.ifBlank { "Umum" }
        )
        return supabase.from(NAMA_TABEL)
            .update(payload) {
                filter {
                    eq("id", id)
                }
                select()
            }
            .decodeSingle<Catatan>()
    }

    suspend fun deleteCatatan(id: Long) {
        supabase.from(NAMA_TABEL)
            .delete {
                filter {
                    eq("id", id)
                }
            }
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }

    private companion object {
        const val NAMA_TABEL = "catatan"
    }
}
