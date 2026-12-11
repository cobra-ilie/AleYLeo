package com.example.aleyleo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Esquema de colores de Material Design 3 con la paleta de la marca.
// Se usa siempre el modo claro para que el diseño sea igual en todos los teléfonos.
private val EsquemaAleYLeo = lightColorScheme(
    primary = Terracota,
    onPrimary = Crema,
    primaryContainer = Arena,
    onPrimaryContainer = Cafe,
    secondary = Oliva,
    onSecondary = Color.White,
    tertiary = Mostaza,
    background = Crema,
    onBackground = Cafe,
    surface = Crema,
    onSurface = Cafe,
    surfaceVariant = Arena,
    onSurfaceVariant = CafeClaro,
    error = RojoError
)

@Composable
fun AleYLeoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaAleYLeo,
        typography = Typography,
        content = content
    )
}
