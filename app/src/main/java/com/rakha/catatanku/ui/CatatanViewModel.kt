package com.rakha.catatanku.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rakha.catatanku.data.CatatanRepository
import com.rakha.catatanku.data.PengaturanDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik state layar. Mengoordinasikan operasi jaringan asinkron ke Supabase
 * dan preferensi lokal dari PengaturanDataStore.
 */
class CatatanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CatatanRepository(
        pengaturan = PengaturanDataStore(application)
    )

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    private var namaInputSudahDisiapkan = false

    init {
        amatiPengaturanLokal()
        refreshCatatan()
    }

    private fun amatiPengaturanLokal() {
        viewModelScope.launch {
            combine(
                repository.namaPengguna,
                repository.tampilkanIsi
            ) { nama, tampilkan ->
                nama to tampilkan
            }.collect { (nama, tampilkan) ->
                _uiState.update { state ->
                    val namaInput = if (namaInputSudahDisiapkan) state.namaInput else nama
                    namaInputSudahDisiapkan = true
                    state.copy(
                        namaTersimpan = nama,
                        namaInput = namaInput,
                        tampilkanIsi = tampilkan
                    )
                }
            }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.JudulBerubah ->
                _uiState.update { it.copy(judulInput = event.nilai, errorMessage = null) }
            is CatatanEvent.IsiBerubah ->
                _uiState.update { it.copy(isiInput = event.nilai, errorMessage = null) }
            is CatatanEvent.KategoriBerubah ->
                _uiState.update { it.copy(kategoriInput = event.nilai, errorMessage = null) }
            CatatanEvent.BukaFormBaru ->
                _uiState.update {
                    it.copy(
                        isFormVisible = true,
                        catatanYangDiedit = null,
                        judulInput = "",
                        isiInput = "",
                        kategoriInput = "Kuliah",
                        errorMessage = null
                    )
                }
            CatatanEvent.TutupForm, CatatanEvent.BatalUbah -> bersihkanForm()
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.Hapus -> hapus(event.id)
            is CatatanEvent.MulaiUbah -> _uiState.update {
                it.copy(
                    isFormVisible = true,
                    catatanYangDiedit = event.catatan,
                    judulInput = event.catatan.judul,
                    isiInput = event.catatan.isi,
                    kategoriInput = event.catatan.kategori.ifBlank { "Kuliah" },
                    errorMessage = null
                )
            }
            CatatanEvent.Refresh -> refreshCatatan()
            is CatatanEvent.NamaBerubah ->
                _uiState.update { it.copy(namaInput = event.nilai) }
            CatatanEvent.SimpanNama -> simpanNama()
            is CatatanEvent.TampilkanIsiBerubah -> ubahTampilanIsi(event.nilai)
            CatatanEvent.BersihkanPesan ->
                _uiState.update { it.copy(pesan = null, errorMessage = null) }
        }
    }

    fun refreshCatatan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val daftarBaru = repository.getAllCatatan()
                _uiState.update {
                    it.copy(
                        daftar = daftarBaru,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = formatPesanError("Gagal memuat catatan", e)
                    )
                }
            }
        }
    }

    private fun simpan() {
        val sekarang = _uiState.value
        if (sekarang.judulInput.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul catatan tidak boleh kosong.") }
            return
        }

        val judul = sekarang.judulInput.trim()
        val isi = sekarang.isiInput.trim()
        val kategori = sekarang.kategoriInput.trim().ifBlank { "Umum" }
        val yangDiedit = sekarang.catatanYangDiedit

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, pesan = null) }
            try {
                if (yangDiedit == null) {
                    val catatanBaru = repository.insertCatatan(judul, isi, kategori)
                    _uiState.update { state ->
                        state.copy(
                            daftar = listOf(catatanBaru) + state.daftar,
                            judulInput = "",
                            isiInput = "",
                            kategoriInput = "Kuliah",
                            isFormVisible = false,
                            isLoading = false,
                            pesan = "Catatan tersimpan ke Supabase"
                        )
                    }
                } else {
                    val targetId = yangDiedit.id
                        ?: throw IllegalStateException("ID catatan tidak ditemukan untuk diperbarui.")
                    val catatanTerbarui = repository.updateCatatan(targetId, judul, isi, kategori)
                    _uiState.update { state ->
                        state.copy(
                            daftar = state.daftar.map { item ->
                                if (item.id == targetId) catatanTerbarui else item
                            },
                            judulInput = "",
                            isiInput = "",
                            kategoriInput = "Kuliah",
                            catatanYangDiedit = null,
                            isFormVisible = false,
                            isLoading = false,
                            pesan = "Catatan diperbarui"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = formatPesanError("Gagal menyimpan catatan", e)
                    )
                }
            }
        }
    }

    private fun hapus(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, pesan = null) }
            try {
                repository.deleteCatatan(id)
                _uiState.update { state ->
                    val sedangMengeditIni = state.catatanYangDiedit?.id == id
                    state.copy(
                        daftar = state.daftar.filterNot { it.id == id },
                        catatanYangDiedit = if (sedangMengeditIni) null else state.catatanYangDiedit,
                        judulInput = if (sedangMengeditIni) "" else state.judulInput,
                        isiInput = if (sedangMengeditIni) "" else state.isiInput,
                        isFormVisible = if (sedangMengeditIni) false else state.isFormVisible,
                        isLoading = false,
                        pesan = "Catatan dihapus"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = formatPesanError("Gagal menghapus catatan", e)
                    )
                }
            }
        }
    }

    private fun simpanNama() {
        val nama = _uiState.value.namaInput
        viewModelScope.launch {
            repository.simpanNama(nama)
            _uiState.update { it.copy(pesan = "Nama tersimpan") }
        }
    }

    private fun ubahTampilanIsi(tampilkan: Boolean) {
        viewModelScope.launch {
            repository.simpanTampilkanIsi(tampilkan)
        }
    }

    private fun bersihkanForm() {
        _uiState.update {
            it.copy(
                judulInput = "",
                isiInput = "",
                kategoriInput = "Kuliah",
                catatanYangDiedit = null,
                isFormVisible = false,
                errorMessage = null
            )
        }
    }

    private fun formatPesanError(aksi: String, e: Exception): String {
        val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
        return if (detail != null) {
            "$aksi. Periksa koneksi internet atau konfigurasi Supabase ($detail)"
        } else {
            "$aksi. Periksa koneksi internet Anda."
        }
    }
}
