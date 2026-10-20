package com.example.jojoaplicacion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.ui.components.*
import com.example.jojoaplicacion.utils.comoFechaHora
import com.example.jojoaplicacion.utils.comoPesos
import com.example.jojoaplicacion.utils.etiqueta
import com.example.jojoaplicacion.viewmodel.TicketViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(
    viewModel: TicketViewModel,
    onAbrirTicket: (Long) -> Unit,
    onIrAMenu: () -> Unit
) {
    val pedidos by viewModel.historial.collectAsState()

    Scaffold(
        containerColor = JojoPaleta.Fondo,
        topBar = {
            TopAppBar(
                title = { },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = JojoPaleta.Fondo)
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                BotonPrincipal(
                    texto = "Ver el menú",
                    onClick = onIrAMenu,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                NavegacionCliente(seleccionado = 1, onMenu = onIrAMenu, onPedidos = {})
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "LA CASA JOJO",
                color = JojoPaleta.Naranja,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Mis pedidos",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = JojoPaleta.TextoPrincipal
            )
            Text(
                text = "Guardados en este dispositivo",
                fontSize = 14.sp,
                color = JojoPaleta.TextoSecundario
            )
            Spacer(Modifier.height(16.dp))

            if (pedidos.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    EstadoVacio(
                        emoji = "🧾",
                        titulo = "Aún no tienes pedidos",
                        subtitulo = "Cuando hagas uno, lo verás aquí con su estado en vivo."
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(pedidos, key = { it.idComanda }) { c ->
                        val (colorTexto, colorFondo) = coloresDeEstado(c.estadoPedido)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = JojoPaleta.Tarjeta,
                            border = BorderStroke(1.dp, JojoPaleta.Borde),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onAbrirTicket(c.idComanda) }
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Pedido #${c.idComanda}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = JojoPaleta.TextoPrincipal
                                    )
                                    ChipEstado(
                                        texto = c.estadoPedido.etiqueta(),
                                        colorTexto = colorTexto,
                                        colorFondo = colorFondo
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${c.creadaEn.comoFechaHora()} · Retiro ${c.horaRetiro}",
                                    fontSize = 12.sp,
                                    color = JojoPaleta.TextoSecundario
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = c.items.joinToString { it.titulo },
                                    fontSize = 14.sp,
                                    color = JojoPaleta.TextoPrincipal
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = c.total.comoPesos(),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = JojoPaleta.Naranja
                                )
                                Spacer(Modifier.height(12.dp))
                                BotonSecundario(
                                    texto = "Ver ticket",
                                    onClick = { onAbrirTicket(c.idComanda) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}