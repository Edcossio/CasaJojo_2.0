package com.example.jojoaplicacion.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.jojoaplicacion.ui.components.JojoPaleta

private val JojoLightColors = lightColorScheme(
    primary = JojoPaleta.Naranja,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBC7),
    onPrimaryContainer = Color(0xFF3A1500),
    secondary = JojoPaleta.Aviso,
    onSecondary = Color.White,
    background = JojoPaleta.Fondo,
    onBackground = JojoPaleta.TextoPrincipal,
    surface = JojoPaleta.Tarjeta,
    onSurface = JojoPaleta.TextoPrincipal,
    surfaceVariant = Color(0xFFF3E8DE),
    onSurfaceVariant = JojoPaleta.TextoSecundario,
    surfaceContainer = JojoPaleta.Tarjeta,
    surfaceContainerHigh = Color(0xFFFAF0E7),
    outline = JojoPaleta.BordeFuerte,
    outlineVariant = JojoPaleta.Borde,
    error = JojoPaleta.Rojo,
    onError = Color.White
)

/** La identidad de la app es clara (wireframe alta fidelidad): no depende del modo del teléfono. */
@Composable
fun JojoAplicacionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JojoLightColors,
        typography = Typography,
        content = content
    )
}