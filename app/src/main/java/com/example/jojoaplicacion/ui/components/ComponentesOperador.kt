package com.example.jojoaplicacion.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.utils.comoPesos
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Menu

/**
 * Navegación inferior del operador, solo texto como en el wireframe: Pedidos · Stock · Cocina.
 * `pendientes` se mantiene por compatibilidad con los call sites actuales (el conteo ahora vive en las tabs).
 */
@Composable
fun NavegacionOperador(
    seleccionado: Int,
    @Suppress("UNUSED_PARAMETER") pendientes: Int = 0,
    onPedidos: () -> Unit,
    onStock: () -> Unit,
    onCocina: () -> Unit
) {
    Surface(
        color = JojoPaleta.Tarjeta,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ItemNavOperador("Pedidos", seleccionado == 0, onPedidos, Modifier.weight(1f))
            ItemNavOperador("Stock", seleccionado == 1, onStock, Modifier.weight(1f))
            ItemNavOperador("Cocina", seleccionado == 2, onCocina, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ItemNavOperador(
    texto: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .selectable(selected = activo, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = if (activo) JojoPaleta.Naranja else JojoPaleta.TextoPrincipal,
            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/** Header de marca del wireframe: overline "LA CASA JOJO" + título grande + subtítulo opcional. */
@Composable
fun EncabezadoPantalla(
    titulo: String,
    subtitulo: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp)) {
        Text(
            "LA CASA JOJO",
            color = JojoPaleta.Naranja,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            titulo,
            color = JojoPaleta.TextoPrincipal,
            style = MaterialTheme.typography.headlineMedium
        )
        if (subtitulo != null) {
            Text(
                subtitulo,
                color = JojoPaleta.TextoSecundario,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** Píldora de estado/aviso (azul = recibido, ámbar = preparación, verde = listo, rojo = alerta). */
@Composable
fun Pildo(texto: String, fondo: Color, color: Color, modifier: Modifier = Modifier) {
    Surface(color = fondo, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            texto,
            color = color,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

/** Tabs tipo píldora del wireframe ("2 Recibidas | 1 Preparando | 1 Lista") con transición de color. */
@Composable
fun TabsSegmentadas(
    opciones: List<String>,
    seleccionado: Int,
    onSeleccion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(color = Color(0xFFF3E8DE), shape = RoundedCornerShape(18.dp), modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            opciones.forEachIndexed { i, texto ->
                val activo = i == seleccionado
                val fondo by animateColorAsState(
                    if (activo) JojoPaleta.Naranja else Color.Transparent, label = "tabFondo$i"
                )
                val colorTexto by animateColorAsState(
                    if (activo) Color.White else JojoPaleta.TextoSecundario, label = "tabTexto$i"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(fondo)
                        .selectable(selected = activo, role = Role.Tab, onClick = { onSeleccion(i) }),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        texto,
                        color = colorTexto,
                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** Tarjeta de producto para el panel de Stock con edición de disponibilidad y precio. */
@Composable
fun TarjetaStockOperador(
    producto: Producto,
    onCambiarDisponible: (Boolean) -> Unit,
    onEditarPrecio: (Int) -> Unit,
    menus: List<Menu> = emptyList(),
    onAsignarMenu: ((Long?) -> Unit)? = null
) {
    var mostrarDialogoPrecio by remember { mutableStateOf(false) }
    var mostrarDialogoMenu by remember { mutableStateOf(false) }
    val menuActual = menus.firstOrNull { it.idMenu == producto.menuId }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = JojoPaleta.Tarjeta,
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = producto.nombre,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = JojoPaleta.TextoPrincipal
                    )
                    Text(
                        text = "Individual: ${producto.precio.comoPesos()}",
                        color = JojoPaleta.Naranja,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                TextButton(onClick = { mostrarDialogoPrecio = true }) {
                    Text("Editar $", color = JojoPaleta.Naranja, fontWeight = FontWeight.Bold)
                }
            }

            if (producto.categoria == CategoriaProducto.PROTEINA && onAsignarMenu != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (menuActual != null) "Menú: ${menuActual.nombre} · ${menuActual.precio.comoPesos()}"
                        else "⚠ Sin menú asignado",
                        color = if (menuActual != null) JojoPaleta.TextoSecundario else JojoPaleta.Error,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { mostrarDialogoMenu = true }) {
                        Text("Cambiar menú", color = JojoPaleta.Naranja, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (producto.disponible) "Disponible para venta" else "Agotado",
                    color = if (producto.disponible) JojoPaleta.VerdeTexto else JojoPaleta.TextoSecundario,
                    fontSize = 13.sp
                )
                Switch(
                    checked = producto.disponible,
                    onCheckedChange = onCambiarDisponible,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = JojoPaleta.Naranja
                    )
                )
            }
        }
    }

    if (mostrarDialogoPrecio) {
        DialogoEditarPrecio(
            producto = producto,
            onGuardar = { nuevoPrecio ->
                onEditarPrecio(nuevoPrecio)
                mostrarDialogoPrecio = false
            },
            onDismiss = { mostrarDialogoPrecio = false }
        )
    }

    if (mostrarDialogoMenu && onAsignarMenu != null) {
        DialogoAsignarMenu(
            plato = producto,
            menus = menus,
            onSeleccionar = { id ->
                onAsignarMenu(id)
                mostrarDialogoMenu = false
            },
            onDismiss = { mostrarDialogoMenu = false }
        )
    }
}

/** Diálogo emergente para modificar el precio de un producto. */
@Composable
fun DialogoEditarPrecio(
    producto: Producto,
    onGuardar: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var textoPrecio by remember { mutableStateOf(producto.precio.toString()) }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Editar precio · ${producto.nombre}",
                color = JojoPaleta.TextoPrincipal,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = textoPrecio,
                    onValueChange = { input ->
                        textoPrecio = input.filter { it.isDigit() }
                        error = false
                    },
                    label = { Text("Nuevo precio ($)") },
                    isError = error,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = coloresCampoJojo(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (error) {
                    Text(
                        text = "Ingresa un precio válido",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            BotonPrincipal(
                texto = "Guardar precio",
                onClick = {
                    val nuevoPrecio = textoPrecio.toIntOrNull()
                    if (nuevoPrecio != null && nuevoPrecio > 0) {
                        onGuardar(nuevoPrecio)
                    } else {
                        error = true
                    }
                }
            )
        },
        dismissButton = {
            BotonSecundario(
                texto = "Cancelar",
                onClick = onDismiss
            )
        }
    )
}

/** Tabs de estado con contador grande arriba y etiqueta abajo: caben 4 en pantallas angostas. */
@Composable
fun TabsEstado(
    opciones: List<Pair<Int, String>>,
    seleccionado: Int,
    onSeleccion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(color = Color(0xFFF3E8DE), shape = RoundedCornerShape(18.dp), modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            opciones.forEachIndexed { i, (cantidad, etiqueta) ->
                val activo = i == seleccionado
                val fondo by animateColorAsState(
                    if (activo) JojoPaleta.Naranja else Color.Transparent, label = "tabFondo$i"
                )
                val colorTexto by animateColorAsState(
                    if (activo) Color.White else JojoPaleta.TextoSecundario, label = "tabTexto$i"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(fondo)
                        .selectable(selected = activo, role = Role.Tab, onClick = { onSeleccion(i) })
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("$cantidad", color = colorTexto, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1)
                    Text(
                        etiqueta,
                        color = colorTexto,
                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** Chip de filtro (alcance de fecha): deja siempre visible qué período se está mirando. */
@Composable
fun ChipFiltro(
    texto: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fondo by animateColorAsState(if (activo) JojoPaleta.Naranja else JojoPaleta.Tarjeta, label = "chipFondo")
    val colorTexto by animateColorAsState(if (activo) Color.White else JojoPaleta.TextoPrincipal, label = "chipTexto")
    Surface(
        color = fondo,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (activo) JojoPaleta.Naranja else JojoPaleta.BordeFuerte),
        modifier = modifier.selectable(selected = activo, role = Role.RadioButton, onClick = onClick)
    ) {
        Text(
            texto,
            color = colorTexto,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}