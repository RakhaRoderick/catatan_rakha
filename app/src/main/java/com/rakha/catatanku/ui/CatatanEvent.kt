package com.rakha.catatanku.ui

import com.rakha.catatanku.data.Catatan

/**
 * Semua tindakan pengguna dari UI menuju ViewModel.
 */
sealed interface CatatanEvent {
    data class JudulBerubah(val nilai: String) : CatatanEvent
    data class IsiBerubah(val nilai: String) : CatatanEvent
    data class KategoriBerubah(val nilai: String) : CatatanEvent
    data object BukaFormBaru : CatatanEvent
    data object TutupForm : CatatanEvent
    data object Simpan : CatatanEvent
    data class Hapus(val id: Long) : CatatanEvent
    data class MulaiUbah(val catatan: Catatan) : CatatanEvent
    data object BatalUbah : CatatanEvent
    data object Refresh : CatatanEvent
    data class NamaBerubah(val nilai: String) : CatatanEvent
    data object SimpanNama : CatatanEvent
    data class TampilkanIsiBerubah(val nilai: Boolean) : CatatanEvent
    data object BersihkanPesan : CatatanEvent
}
