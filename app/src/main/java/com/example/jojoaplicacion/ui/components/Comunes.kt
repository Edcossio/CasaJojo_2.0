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

<<<<<<< HEAD
/** Tokens de color unicos  */
=======
// Importamos el borde claro desde Color.kt ya que no está en el ColorScheme estándar
import com.example.jojoaplicacion.ui.theme.JojoBorde

>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
object JojoPaleta {
    val Fondo = com.example.jojoaplicacion.ui.theme.JojoFondo
    val Tarjeta = com.example.jojoaplicacion.ui.theme.JojoTarjeta
    val Borde = com.example.jojoaplicacion.ui.theme.JojoBorde
    val BordeFuerte = com.example.jojoaplicacion.ui.theme.JojoBordeFuerte
    val Gris = com.example.jojoaplicacion.ui.theme.JojoGris

    val Naranja = com.example.jojoaplicacion.ui.theme.JojoNaranja
    val Verde = com.example.jojoaplicacion.ui.theme.JojoVerde
    val VerdeTexto = Color(0xFF1E7A3E)
    val Rojo = com.example.jojoaplicacion.ui.theme.JojoRojo

    val TextoPrincipal = com.example.jojoaplicacion.ui.theme.JojoTextoPrincipal
    val TextoSecundario = com.example.jojoaplicacion.ui.theme.JojoTextoSecundario

    val InfoFondo = com.example.jojoaplicacion.ui.theme.JojoInfoFondo
    val Info = com.example.jojoaplicacion.ui.theme.JojoInfo
    val AvisoFondo = com.example.jojoaplicacion.ui.theme.JojoAvisoFondo
    val Aviso = com.example.jojoaplicacion.ui.theme.JojoAviso
    val OkFondo = com.example.jojoaplicacion.ui.theme.JojoOkFondo
    val Ok = com.example.jojoaplicacion.ui.theme.JojoOk
    val ErrorFondo = com.example.jojoaplicacion.ui.theme.JojoErrorFondo
    val Error = com.example.jojoaplicacion.ui.theme.JojoError
    val TealFondo = com.example.jojoaplicacion.ui.theme.JojoTealFondo
    val Teal = com.example.jojoaplicacion.ui.theme.JojoTeal
}
<<<<<<< HEAD

=======
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
/** Colores comunes de OutlinedTextField  */
@Composable
fun coloresCampoJojo(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MaterialTheme.colorScheme.onBackground,
    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary
)

/** Botón principal con animación de presión */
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
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(26.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .scale(escala)
    ) {
        if (cargando) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Text(texto, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Botón secundario "Volver al menú", "Cancelar", "Marcar pagado". */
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
        border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.outline else JojoBorde),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, fontWeight = FontWeight.SemiBold)
    }
}

/** Mensaje de error con ícono, aparece y desaparece con animación. */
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
            leadingIcon = { Icon(iconoInicial, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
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