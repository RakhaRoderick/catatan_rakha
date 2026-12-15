package com.rakha.catatanku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.rakha.catatanku.ui.CatatanScreen
import com.rakha.catatanku.ui.theme.CatatanKuliahTheme

/**
 * Activity hanya memasang tema dan layar.
 * Activity tidak membuka database dan tidak menyimpan daftar catatan.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CatatanKuliahTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CatatanScreen()
                }
            }
        }
    }
}
