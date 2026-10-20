package com.example.jojoaplicacion.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/** Tokens de color unicos de la app (tema claro, wireframe de alta fidelidad). */
object JojoPaleta {
    // Superficies
    val Fondo = Color(0xFFFFF7F0)
    val Tarjeta = Color(0xFFFFFFFF)
    val Borde = Color(0xFFE8D8CA)
    val BordeFuerte = Color(0xFF8C7365)

    // Marca y semánticos
    val Naranja = Color(0xFFB04408)
    val Verde = Color(0xFF2E7D32)
    val VerdeTexto = Color(0xFF1E7A3E)
    val Rojo = Color(0xFFB3261E)
    val Gris = Color(0xFFE6D8CB)

    // Texto
    val TextoPrincipal = Color(0xFF2A1B14)
    val TextoSecundario = Color(0xFF7A6A60)

    // Pares fondo/texto para pildoras y banners
    val InfoFondo = Color(0xFFE3EEF8)
    val Info = Color(0xFF1F5B8F)
    val AvisoFondo = Color(0xFFFFF0CC)
    val Aviso = Color(0xFF8A5A00)
    val OkFondo = Color(0xFFE4F3E7)
    val Ok = Color(0xFF1E7A3E)
    val ErrorFondo = Color(0xFFFDE8E6)
    val Error = Color(0xFFB3261E)
    val TealFondo = Color(0xFFE3F1EE)
    val Teal = Color(0xFF0F6B5A)
}

/** Colores comunes de OutlinedTextField (evita repetir el bloque en cada pantalla). */
@Composable
fun coloresCampoJojo(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = JojoPaleta.TextoPrincipal,
    unfocusedTextColor = JojoPaleta.TextoPrincipal,
    focusedBorderColor = JojoPaleta.Naranja,
    unfocusedBorderColor = JojoPaleta.BordeFuerte,
    focusedLabelColor = JojoPaleta.Naranja,
    unfocusedLabelColor = JojoPaleta.TextoSecundario,
    cursorColor = JojoPaleta.Naranja
)

/** Botón principal con animación de presión (feedback, IE 2.2.2). */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(if (presionado) 0.96f else 1f, label = "escalaBoton")

    Button(
        onClick = onClick,
        enabled = enabled && !cargando,
        interactionSource = interaccion,
        colors = ButtonDefaults.buttonColors(
            containerColor = JojoPaleta.Naranja,
            contentColor = Color.White,
            disabledContainerColor = JojoPaleta.Gris,
            disabledContentColor = JojoPaleta.TextoSecundario
        ),
        shape = RoundedCornerShape(26.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .scale(escala)
    ) {
        if (cargando) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Text(texto, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Botón secundario (outlined) del wireframe: "Volver al menú", "Cancelar", "Marcar pagado". */
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, if (enabled) JojoPaleta.BordeFuerte else JojoPaleta.Borde),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = JojoPaleta.Naranja,
            disabledContentColor = JojoPaleta.TextoSecundario
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

/** Mensaje de error con ícono; aparece y desaparece con animación. */
@Composable
fun ErrorTexto(mensaje: String?) {
    AnimatedVisibility(visible = mensaje != null) {
        Row(Modifier.padding(top = 4.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(mensaje ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Campo con ícono inicial, ícono de error y mensaje por campo (IE 2.1.2). */
@Composable
fun CampoFormulario(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    iconoInicial: ImageVector,
    error: String?,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text
) {
    val iconoError: @Composable (() -> Unit)? = if (error != null) {
        { Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error) }
    } else null

    Column(modifier) {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            label = { Text(etiqueta) },
            leadingIcon = { Icon(iconoInicial, contentDescription = null, tint = JojoPaleta.TextoSecundario) },
            trailingIcon = iconoError,
            isError = error != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = teclado),
            supportingText = {
                AnimatedVisibility(visible = error != null) {
                    Text(error ?: "", color = MaterialTheme.colorScheme.error)
                }
            },
            colors = coloresCampoJojo(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}