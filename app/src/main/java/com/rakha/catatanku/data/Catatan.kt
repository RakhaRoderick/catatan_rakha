package com.rakha.catatanku.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Model data catatan yang dipetakan ke tabel `catatan` di Supabase.
 */
@Serializable
data class Catatan(
    val id: Long? = null,
    val judul: String,
    val isi: String,
    val kategori: String = "Umum",
    @SerialName("created_at")
    val createdAt: String? = null
)
