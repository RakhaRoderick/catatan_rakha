package com.rakha.catatanku.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Satu-satunya pintu data bagi ViewModel.
 * Menggabungkan operasi CRUD melalui Backend API Vercel (Express + Supabase)
 * dan PengaturanDataStore untuk preferensi lokal.
 */
class CatatanRepository(
    private val pengaturan: PengaturanDataStore,
    private val client: HttpClient = defaultHttpClient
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
        return client.get(BASE_URL).body()
    }

    suspend fun insertCatatan(judul: String, isi: String, kategori: String): Catatan {
        val payload = CatatanPayload(
            judul = judul,
            isi = isi,
            kategori = kategori.ifBlank { "Umum" }
        )
        return client.post(BASE_URL) {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
    }

    suspend fun updateCatatan(id: Long, judul: String, isi: String, kategori: String): Catatan {
        val payload = CatatanPayload(
            judul = judul,
            isi = isi,
            kategori = kategori.ifBlank { "Umum" }
        )
        return client.put("$BASE_URL/$id") {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
    }

    suspend fun deleteCatatan(id: Long) {
        client.delete("$BASE_URL/$id")
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }

    private companion object {
        const val BASE_URL = "https://catatanku-backend.vercel.app/catatan"

        val defaultHttpClient = HttpClient(Android) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }
    }
}