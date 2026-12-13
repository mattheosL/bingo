package br.edu.ifce.ads.poc_bingo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BingoColors = lightColorScheme(
    primary = XpSelection,
    onPrimary = Color.White,
    secondary = XpTitleShadow,
    onSecondary = Color.White,
    background = XpFace,
    onBackground = Color.Black,
    surface = XpFace,
    onSurface = Color.Black,
    surfaceVariant = XpFace,
    onSurfaceVariant = Color.Black,
    outline = XpEtched,
    error = XpError,
    onError = Color.White,
)

@Composable
fun PocbingoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BingoColors,
        typography = Typography,
        content = content,
    )
}
