package com.rakha.catatanku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WarmEditorialColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = TerracottaSoft,
    onPrimaryContainer = InkBrown,
    secondary = MutedBrown,
    onSecondary = Color.White,
    background = PaperCream,
    onBackground = InkBrown,
    surface = SoftSand,
    onSurface = InkBrown,
    surfaceVariant = SoftSand,
    onSurfaceVariant = MutedBrown,
    outline = PaperBorder,
    error = WarmError,
    onError = Color.White,
    errorContainer = WarmErrorBg,
    onErrorContainer = WarmError
)

@Composable
fun CatatanKuliahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WarmEditorialColorScheme,
        typography = Typography,
        content = content
    )
}
