package com.example.jojoaplicacion.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CasaJojoColorScheme = lightColorScheme(
    primary = JojoNaranja,
    secondary = JojoVerde,
    background = JojoFondo,
    surface = JojoTarjeta,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = JojoTextoPrincipal,
    onSurface = JojoTextoPrincipal,
    error = JojoRojo,
    onError = Color.White,
    outline = JojoBordeFuerte,
    surfaceVariant = JojoGris,
    onSurfaceVariant = JojoTextoSecundario
)

<<<<<<< HEAD
/** La identidad de la app */
=======
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
@Composable
fun CasaJojoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CasaJojoColorScheme,
        content = content
    )
}