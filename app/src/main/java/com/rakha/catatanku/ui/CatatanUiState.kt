package com.rakha.catatanku.ui

import com.rakha.catatanku.data.Catatan

/**
 * Snapshot seluruh state layar.
 * Daftar catatan diambil secara asinkron dari Supabase, sedangkan nama dan saklar
 * tampilkan isi tetap berasal dari DataStore lokal.
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = "",
    val kategoriInput: String = "Kuliah",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val pesan: String? = null,
    val catatanYangDiedit: Catatan? = null,
    val isFormVisible: Boolean = false,
    val namaInput: String = "",
    val namaTersimpan: String = "",
    val tampilkanIsi: Boolean = true
) {
    val sedangMengedit: Boolean get() = catatanYangDiedit != null
}
