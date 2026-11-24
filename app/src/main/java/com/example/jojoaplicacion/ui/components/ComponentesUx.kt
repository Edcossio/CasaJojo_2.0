package com.example.jojoaplicacion.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List as IconoLista
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.utils.etiqueta

/** Selector de pestañas ("Arma tu menú" / "A la carta") */
@Composable
fun ToggleSegmentedControl(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF3EBE1))
            .padding(4.dp)
    ) {
        val opciones = listOf("Arma tu menú", "A la carta")
        opciones.forEachIndexed { index, texto ->
            val seleccionado = selectedTab == index
            val colorFondo by animateColorAsState(
                targetValue = if (seleccionado) JojoPaleta.Naranja else Color.Transparent,
                label = "colorTab"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colorFondo)
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = texto,
                    color = if (seleccionado) Color.White else JojoPaleta.TextoSecundario,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

/** Navegación inferior del cliente */
@Composable
fun NavegacionCliente(
    seleccionado: Int,
    onMenu: () -> Unit,
    onPedidos: () -> Unit
) {
    val colores = NavigationBarItemDefaults.colors(
        selectedIconColor = JojoPaleta.Naranja,
        selectedTextColor = JojoPaleta.Naranja,
        indicatorColor = JojoPaleta.Naranja.copy(alpha = 0.12f),
        unselectedIconColor = JojoPaleta.TextoSecundario,
        unselectedTextColor = JojoPaleta.TextoSecundario
    )
    NavigationBar(containerColor = JojoPaleta.Fondo) {
        NavigationBarItem(
            selected = seleccionado == 0,
            onClick = onMenu,
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Menú", fontWeight = FontWeight.Bold) },
            colors = colores
        )
        NavigationBarItem(
            selected = seleccionado == 1,
            onClick = onPedidos,
            icon = { Icon(Icons.AutoMirrored.Filled.IconoLista, contentDescription = null) },
            label = { Text("Mis pedidos", fontWeight = FontWeight.Bold) },
            colors = colores
        )
    }
}

/** Chip para representar estados del pedido */
@Composable
fun ChipEstado(
    texto: String,
    colorTexto: Color,
    colorFondo: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = colorFondo,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = texto,
            color = colorTexto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/** Obtiene la pareja de colores (Texto, Fondo) según el EstadoPedido */
fun coloresDeEstado(estado: EstadoPedido): Pair<Color, Color> = when (estado) {
    EstadoPedido.RECIBIDO -> JojoPaleta.Info to JojoPaleta.InfoFondo
    EstadoPedido.EN_PREPARACION -> JojoPaleta.Aviso to JojoPaleta.AvisoFondo
    EstadoPedido.LISTO -> JojoPaleta.Ok to JojoPaleta.OkFondo
    EstadoPedido.RETIRADO -> JojoPaleta.TextoSecundario to JojoPaleta.Gris
}

@Composable
fun EncabezadoSeccion(titulo: String, subtitulo: String? = null) {
    Column(Modifier.padding(top = 8.dp, bottom = 4.dp)) {
        Text(
            text = titulo,
            color = JojoPaleta.TextoPrincipal,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (subtitulo != null) {
            Text(
                text = subtitulo,
                color = JojoPaleta.TextoSecundario,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun EstadoVacio(
    emoji: String,
    titulo: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    accion: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 48.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = titulo,
            color = JojoPaleta.TextoPrincipal,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitulo,
            color = JojoPaleta.TextoSecundario,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        if (accion != null) {
            Spacer(Modifier.height(16.dp))
            accion()
        }
    }
}

/** Banner de seguimiento para el pedido en curso desde el Home */
@Composable
fun BannerPedidoActivo(
    comanda: Comanda,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progreso by animateFloatAsState(
        targetValue = when (comanda.estadoPedido) {
            EstadoPedido.RECIBIDO -> 0.33f
            EstadoPedido.RETIRADO -> 1f
            EstadoPedido.EN_PREPARACION -> 0.66f
            EstadoPedido.LISTO -> 1f
        },
        label = "progresoPedido"
    )
    val (colorTexto, colorFondo) = coloresDeEstado(comanda.estadoPedido)
    val titulo = if (comanda.estadoPedido == EstadoPedido.LISTO) "¡Tu pedido está listo!" else comanda.estadoPedido.etiqueta()

    Card(
        colors = CardDefaults.cardColors(containerColor = JojoPaleta.Tarjeta),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = titulo,
                        color = colorTexto,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pedido #${comanda.idComanda} · Retiro ${comanda.horaRetiro}",
                        color = JojoPaleta.TextoSecundario,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                ChipEstado(texto = "Ver ›", colorTexto = colorTexto, colorFondo = colorFondo)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progreso },
                color = colorTexto,
                trackColor = JojoPaleta.Borde,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
    }
}

fun Producto.emoji(): String {
    val n = nombre.lowercase()
    return when {
        "pollo" in n -> "🍗"
        "cerdo" in n || "carne" in n -> "🥩"
        "fruta" in n -> "🍎"
        categoria == CategoriaProducto.POSTRE -> "🍮"
        categoria == CategoriaProducto.BEBIDA -> "🥤"
        else -> "🍽️"
    }
}