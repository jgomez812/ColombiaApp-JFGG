package me.juangomez.colombiaapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ParcheLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    secondary = ColombiaYellow,
    onSecondary = TextPrimary,
    tertiary = ColombiaRed,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = PeachContainer,
    onSurfaceVariant = TextSecondary,
    outline = InputBorder,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun ColombiaAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ParcheLightColorScheme,
        typography = Typography,
        content = content
    )
}
