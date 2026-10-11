package com.example.jojoaplicacion.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.jojoaplicacion.domain.validation.MenuValidator
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.utils.comoPesos

/** "Plato principal + 1–2 agregados + ensalada + bebida" */
fun Menu.resumen(): String = buildList {
    add("Plato principal")
    add(
        if (minAgregados == maxAgregados) "$maxAgregados agregado${if (maxAgregados != 1) "s" else ""}"
        else "$minAgregados–$maxAgregados agregados"
    )
    if (incluyeEnsalada) add("ensalada")
    if (incluyePostre) add("postre")
    if (incluyeBebida) add("bebida")
}.joinToString(" + ")

/** Tarjeta de un tipo de menú en Stock: precio, composición, platos asociados, disponibilidad. */
@Composable
fun TarjetaMenuOperador(
    menu: Menu,
    platos: List<Producto>,
    onCambiarDisponible: (Boolean) -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    var confirmarEliminar by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = JojoPaleta.Tarjeta,
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(menu.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = JojoPaleta.TextoPrincipal)
            Text(
                "Precio del menú: ${menu.precio.comoPesos()}",
                color = JojoPaleta.Naranja,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(menu.resumen(), color = JojoPaleta.TextoSecundario, fontSize = 13.sp)
            Text(
                text = if (platos.isEmpty()) "⚠ Sin platos asociados" else "Platos: " + platos.joinToString { it.nombre },
                color = if (platos.isEmpty()) JojoPaleta.Error else JojoPaleta.TextoSecundario,
                fontSize = 13.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (menu.disponible) "Disponible para venta" else "Agotado",
                    color = if (menu.disponible) JojoPaleta.VerdeTexto else JojoPaleta.TextoSecundario,
                    fontSize = 13.sp
                )
                Switch(
                    checked = menu.disponible,
                    onCheckedChange = onCambiarDisponible,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = JojoPaleta.Naranja)
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonSecundario(texto = "Editar", onClick = onEditar, modifier = Modifier.weight(1f))
                BotonSecundario(texto = "Eliminar", onClick = { confirmarEliminar = true }, modifier = Modifier.weight(1f))
            }
        }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = {
                Text("¿Eliminar '${menu.nombre}'?", fontWeight = FontWeight.Bold, color = JojoPaleta.TextoPrincipal)
            },
            text = {
                Text(
                    "Los platos asociados (${platos.size}) quedarán sin menú.",
                    color = JojoPaleta.TextoSecundario
                )
            },
            confirmButton = {
                BotonPrincipal(texto = "Sí, eliminar", onClick = {
                    confirmarEliminar = false
                    onEliminar()
                })
            },
            dismissButton = { BotonSecundario(texto = "Volver", onClick = { confirmarEliminar = false }) }
        )
    }
}

/** Crear (inicial = null) o editar un tipo de menú: precio + qué lleva. */
@Composable
fun DialogoMenu(
    inicial: Menu?,
    onGuardar: (Menu) -> Unit,
    onDismiss: () -> Unit
) {
    var nombre by remember { mutableStateOf(inicial?.nombre ?: "") }
    var precioText by remember { mutableStateOf(inicial?.precio?.toString() ?: "") }
    var minAgregados by remember { mutableIntStateOf(inicial?.minAgregados ?: 1) }
    var maxAgregados by remember { mutableIntStateOf(inicial?.maxAgregados ?: 2) }
    var ensalada by remember { mutableStateOf(inicial?.incluyeEnsalada ?: true) }
    var postre by remember { mutableStateOf(inicial?.incluyePostre ?: false) }
    var bebida by remember { mutableStateOf(inicial?.incluyeBebida ?: false) }
    var intento by remember { mutableStateOf(false) }

    val eNombre = MenuValidator.validarNombre(nombre)
    val ePrecio = MenuValidator.validarPrecio(precioText)
    val eAgregados = MenuValidator.validarAgregados(minAgregados, maxAgregados)
    val valido = eNombre == null && ePrecio == null && eAgregados == null

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = JojoPaleta.Tarjeta) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (inicial == null) "Nuevo menú" else "Editar menú",
                    color = JojoPaleta.TextoPrincipal,
                    style = MaterialTheme.typography.titleLarge
                )

                CampoFormulario(
                    valor = nombre,
                    onCambio = { nombre = it.take(MenuValidator.MAX_NOMBRE) },
                    etiqueta = "Nombre del menú",
                    iconoInicial = Icons.Default.Edit,
                    error = if (intento) eNombre else null
                )
                CampoFormulario(
                    valor = precioText,
                    onCambio = { precioText = it.filter(Char::isDigit).take(7) },
                    etiqueta = "Precio del menú ($)",
                    iconoInicial = Icons.Default.ShoppingCart,
                    error = if (intento) ePrecio else null,
                    teclado = KeyboardType.Number
                )

                Text("¿Qué lleva?", color = JojoPaleta.TextoPrincipal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("El plato principal siempre va incluido.", color = JojoPaleta.TextoSecundario, fontSize = 12.sp)

                FilaContador(
                    etiqueta = "Agregados · mínimo",
                    valor = minAgregados,
                    onMenos = { minAgregados = (minAgregados - 1).coerceAtLeast(0) },
                    onMas = { minAgregados = (minAgregados + 1).coerceAtMost(maxAgregados) }
                )
                FilaContador(
                    etiqueta = "Agregados · máximo",
                    valor = maxAgregados,
                    onMenos = {
                        maxAgregados = (maxAgregados - 1).coerceAtLeast(1)
                        if (minAgregados > maxAgregados) minAgregados = maxAgregados
                    },
                    onMas = { maxAgregados = (maxAgregados + 1).coerceAtMost(MenuValidator.TOPE_AGREGADOS) }
                )
                ErrorTexto(if (intento) eAgregados else null)

                FilaSwitch("Incluye ensalada", ensalada) { ensalada = it }
                FilaSwitch("Incluye postre", postre) { postre = it }
                FilaSwitch("Incluye bebida", bebida) { bebida = it }

                BotonPrincipal(
                    texto = if (inicial == null) "Crear" else "Guardar",
                    onClick = {
                        intento = true
                        if (valido) {
                            onGuardar(
                                (inicial ?: Menu(nombre = "", precio = 0)).copy(
                                    nombre = nombre.trim(),
                                    precio = precioText.toInt(),
                                    minAgregados = minAgregados,
                                    maxAgregados = maxAgregados,
                                    incluyeEnsalada = ensalada,
                                    incluyePostre = postre,
                                    incluyeBebida = bebida
                                )
                            )
                        }
                    }
                )
                BotonSecundario(texto = "Cancelar", onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun FilaContador(etiqueta: String, valor: Int, onMenos: () -> Unit, onMas: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, color = JojoPaleta.TextoPrincipal, fontSize = 15.sp, modifier = Modifier.weight(1f))
        TextButton(onClick = onMenos) {
            Text("−", color = JojoPaleta.Naranja, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("$valor", color = JojoPaleta.TextoPrincipal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        TextButton(onClick = onMas) {
            Text("+", color = JojoPaleta.Naranja, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FilaSwitch(etiqueta: String, marcado: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etiqueta, color = JojoPaleta.TextoPrincipal, fontSize = 15.sp)
        Switch(
            checked = marcado,
            onCheckedChange = onCambio,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = JojoPaleta.Naranja)
        )
    }
}

/** Selector del menú al que pertenece un plato principal (o "sin menú"). */
@Composable
fun DialogoAsignarMenu(
    plato: Producto,
    menus: List<Menu>,
    onSeleccionar: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = JojoPaleta.Tarjeta) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Menú de ${plato.nombre}",
                    color = JojoPaleta.TextoPrincipal,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    "Define el precio y la composición al armar este plato como menú.",
                    color = JojoPaleta.TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium
                )
                menus.forEach { m ->
                    FilaOpcionMenu(
                        texto = "${m.nombre} · ${m.precio.comoPesos()}",
                        seleccionado = m.idMenu == plato.menuId,
                        onClick = { onSeleccionar(m.idMenu) }
                    )
                }
                FilaOpcionMenu(
                    texto = "Sin menú (solo a la carta)",
                    seleccionado = plato.menuId == null,
                    onClick = { onSeleccionar(null) }
                )
                BotonSecundario(texto = "Cancelar", onClick = onDismiss)
            }
        }
    }
}

@Composable
private fun FilaOpcionMenu(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (seleccionado) JojoPaleta.AvisoFondo else JojoPaleta.Tarjeta,
        border = BorderStroke(1.dp, if (seleccionado) JojoPaleta.AvisoFondo else JojoPaleta.Borde),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = seleccionado,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = JojoPaleta.Naranja)
            )
            Spacer(Modifier.width(12.dp))
            Text(texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = JojoPaleta.TextoPrincipal)
        }
    }
}