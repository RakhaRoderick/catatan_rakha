package com.rakha.catatanku.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rakha.catatanku.data.Catatan
import com.rakha.catatanku.ui.theme.CatatanKuliahTheme
import com.rakha.catatanku.ui.theme.InkBrown
import com.rakha.catatanku.ui.theme.MutedBrown
import com.rakha.catatanku.ui.theme.PaperBorder
import com.rakha.catatanku.ui.theme.PaperCream
import com.rakha.catatanku.ui.theme.SoftSand
import com.rakha.catatanku.ui.theme.Terracotta
import com.rakha.catatanku.ui.theme.TerracottaSoft
import com.rakha.catatanku.ui.theme.WarmError
import com.rakha.catatanku.ui.theme.WarmErrorBg

private val daftarKategori = listOf("Kuliah", "Tugas", "Ide", "Pribadi", "Umum")

@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    var tampilkanPengaturan by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperCream)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 24.dp,
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header_editorial") {
                EditorialHeader(
                    namaTersimpan = state.namaTersimpan,
                    jumlahCatatan = state.daftar.size,
                    isLoading = state.isLoading,
                    pengaturanTerbuka = tampilkanPengaturan,
                    onTogglePengaturan = { tampilkanPengaturan = !tampilkanPengaturan },
                    onRefresh = { onEvent(CatatanEvent.Refresh) }
                )
            }

            item(key = "panel_pengaturan") {
                AnimatedVisibility(
                    visible = tampilkanPengaturan,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    KartuPengaturanLokal(state = state, onEvent = onEvent)
                }
            }

            item(key = "banner_status") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AnimatedVisibility(
                        visible = state.errorMessage != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        state.errorMessage?.let { error ->
                            BannerError(
                                pesan = error,
                                onCobaLagi = { onEvent(CatatanEvent.Refresh) },
                                onTutup = { onEvent(CatatanEvent.BersihkanPesan) }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = state.pesan != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        state.pesan?.let { info ->
                            BannerInfo(
                                pesan = info,
                                onTutup = { onEvent(CatatanEvent.BersihkanPesan) }
                            )
                        }
                    }
                }
            }

            if (state.isLoading && state.daftar.isEmpty()) {
                item(key = "loading_awal") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Terracotta,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "Menghubungkan ke Supabase...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedBrown
                            )
                        }
                    }
                }
            } else if (state.daftar.isEmpty()) {
                item(key = "kosong") {
                    KartuKosong()
                }
            } else {
                items(
                    items = state.daftar,
                    key = { catatan -> catatan.id ?: catatan.hashCode().toLong() }
                ) { catatan ->
                    KartuCatatanEditorial(
                        catatan = catatan,
                        tampilkanIsi = state.tampilkanIsi,
                        onUbah = { onEvent(CatatanEvent.MulaiUbah(catatan)) },
                        onHapus = {
                            catatan.id?.let { id -> onEvent(CatatanEvent.Hapus(id)) }
                        },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }

        // Tombol pil memanjang di bagian bawah layar (menggantikan FAB bulat standar)
        Button(
            onClick = { onEvent(CatatanEvent.BukaFormBaru) },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Terracotta,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 1.dp
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .fillMaxWidth(0.75f)
                .height(54.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Tulis Catatan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (state.isFormVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { onEvent(CatatanEvent.TutupForm) },
            sheetState = sheetState,
            containerColor = PaperCream,
            contentColor = InkBrown
        ) {
            FormCatatanSheet(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun EditorialHeader(
    namaTersimpan: String,
    jumlahCatatan: Int,
    isLoading: Boolean,
    pengaturanTerbuka: Boolean,
    onTogglePengaturan: () -> Unit,
    onRefresh: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "CATATAN KULIAH",
            style = MaterialTheme.typography.labelMedium,
            color = Terracotta,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Catatanku.",
            style = MaterialTheme.typography.displaySmall,
            color = InkBrown
        )
        val sapaan = if (namaTersimpan.isNotBlank()) {
            "Halo, $namaTersimpan · $jumlahCatatan catatan tersimpan"
        } else {
            "$jumlahCatatan catatan tersimpan di cloud"
        }
        Text(
            text = sapaan,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedBrown
        )

        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (pengaturanTerbuka) TerracottaSoft else SoftSand,
                border = BorderStroke(1.dp, if (pengaturanTerbuka) Terracotta else PaperBorder),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePengaturan)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Pengaturan",
                        tint = if (pengaturanTerbuka) Terracotta else InkBrown,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Preferensi",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (pengaturanTerbuka) Terracotta else InkBrown
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = SoftSand,
                border = BorderStroke(1.dp, PaperBorder),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = !isLoading, onClick = onRefresh)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Terracotta
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Segarkan",
                            tint = InkBrown,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (isLoading) "Memuat..." else "Segarkan",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkBrown
                    )
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(top = 6.dp),
            thickness = 1.dp,
            color = PaperBorder
        )
    }
}

@Composable
private fun KartuPengaturanLokal(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftSand,
        border = BorderStroke(1.dp, PaperBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Preferensi Lokal (DataStore)",
                style = MaterialTheme.typography.titleMedium,
                color = InkBrown
            )
            OutlinedTextField(
                value = state.namaInput,
                onValueChange = { onEvent(CatatanEvent.NamaBerubah(it)) },
                label = { Text("Nama mahasiswa") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Terracotta,
                    unfocusedBorderColor = PaperBorder,
                    focusedLabelColor = Terracotta,
                    cursorColor = Terracotta
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onEvent(CatatanEvent.SimpanNama) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = InkBrown,
                    contentColor = PaperCream
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Nama")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tampilkan isi catatan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkBrown,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Sembunyikan isi untuk tampilan ringkas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedBrown
                    )
                }
                Switch(
                    checked = state.tampilkanIsi,
                    onCheckedChange = { onEvent(CatatanEvent.TampilkanIsiBerubah(it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Terracotta,
                        uncheckedThumbColor = MutedBrown,
                        uncheckedTrackColor = PaperCream,
                        uncheckedBorderColor = PaperBorder
                    )
                )
            }
        }
    }
}

@Composable
private fun KartuCatatanEditorial(
    catatan: Catatan,
    tampilkanIsi: Boolean,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftSand,
        border = BorderStroke(1.dp, PaperBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = TerracottaSoft
                ) {
                    Text(
                        text = catatan.kategori.ifBlank { "Umum" }.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Terracotta,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = formatTanggalRingkas(catatan.createdAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedBrown
                )
            }

            Text(
                text = catatan.judul,
                style = MaterialTheme.typography.titleLarge,
                color = InkBrown,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (tampilkanIsi && catatan.isi.isNotBlank()) {
                Text(
                    text = catatan.isi,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedBrown
                )
            }

            HorizontalDivider(thickness = 1.dp, color = PaperBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onUbah) {
                    Text(
                        text = "Ubah",
                        color = InkBrown,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                TextButton(onClick = onHapus) {
                    Text(
                        text = "Hapus",
                        color = Terracotta,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuKosong() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SoftSand,
        border = BorderStroke(1.dp, PaperBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Lembaran masih kosong",
                style = MaterialTheme.typography.titleLarge,
                color = InkBrown
            )
            Text(
                text = "Tekan tombol \"Tulis Catatan\" di bawah untuk menyimpan catatan pertamamu ke Supabase.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedBrown
            )
        }
    }
}

@Composable
private fun BannerError(
    pesan: String,
    onCobaLagi: () -> Unit,
    onTutup: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = WarmErrorBg,
        border = BorderStroke(1.dp, WarmError.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmError,
                fontWeight = FontWeight.Medium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onCobaLagi) {
                    Text("Coba Lagi", color = WarmError, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onTutup) {
                    Text("Tutup", color = MutedBrown)
                }
            }
        }
    }
}

@Composable
private fun BannerInfo(
    pesan: String,
    onTutup: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = TerracottaSoft,
        border = BorderStroke(1.dp, Terracotta.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = InkBrown,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onTutup) {
                Text("Oke", color = Terracotta, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FormCatatanSheet(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (state.sedangMengedit) "Sunting Catatan" else "Catatan Baru",
            style = MaterialTheme.typography.titleLarge,
            color = InkBrown
        )

        OutlinedTextField(
            value = state.judulInput,
            onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
            label = { Text("Judul catatan") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                unfocusedBorderColor = PaperBorder,
                focusedLabelColor = Terracotta,
                cursorColor = Terracotta
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Kategori",
                style = MaterialTheme.typography.labelMedium,
                color = MutedBrown
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                daftarKategori.forEach { kategori ->
                    val terpilih = state.kategoriInput.equals(kategori, ignoreCase = true)
                    Surface(
                        shape = CircleShape,
                        color = if (terpilih) Terracotta else SoftSand,
                        border = BorderStroke(1.dp, if (terpilih) Terracotta else PaperBorder),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onEvent(CatatanEvent.KategoriBerubah(kategori)) }
                    ) {
                        Text(
                            text = kategori,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (terpilih) Color.White else InkBrown,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = state.isiInput,
            onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
            label = { Text("Isi catatan") },
            minLines = 4,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                unfocusedBorderColor = PaperBorder,
                focusedLabelColor = Terracotta,
                cursorColor = Terracotta
            ),
            modifier = Modifier.fillMaxWidth()
        )

        state.errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmError
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = { onEvent(CatatanEvent.TutupForm) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Batal", color = MutedBrown)
            }
            Button(
                onClick = { onEvent(CatatanEvent.Simpan) },
                enabled = !state.isLoading,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Terracotta,
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(2f)
            ) {
                Text(
                    text = when {
                        state.isLoading -> "Menyimpan..."
                        state.sedangMengedit -> "Perbarui"
                        else -> "Simpan"
                    }
                )
            }
        }
    }
}

private fun formatTanggalRingkas(createdAt: String?): String {
    if (createdAt.isNullOrBlank()) return "Baru saja"
    return createdAt.substringBefore("T")
}

@Preview(showBackground = true, name = "Warm Editorial Preview")
@Composable
private fun CatatanContentPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                namaTersimpan = "Rakha",
                namaInput = "Rakha",
                daftar = listOf(
                    Catatan(
                        id = 1,
                        judul = "Arsitektur Supabase & Postgrest",
                        isi = "Memisahkan layer data dengan repository dan serialization JSON.",
                        kategori = "Kuliah",
                        createdAt = "2026-12-19T10:15:00Z"
                    ),
                    Catatan(
                        id = 2,
                        judul = "Desain Editorial Minimalis",
                        isi = "Menggunakan palet kertas hangat dan tipografi kontras agar nyaman dibaca.",
                        kategori = "Ide",
                        createdAt = "2026-12-18T14:30:00Z"
                    )
                )
            ),
            onEvent = {}
        )
    }
}
