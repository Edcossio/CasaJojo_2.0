package com.example.jojoaplicacion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.domain.validation.ArmadoValidator
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.ui.components.*
import com.example.jojoaplicacion.utils.comoPesos
import com.example.jojoaplicacion.utils.etiqueta
import com.example.jojoaplicacion.viewmodel.TicketUiState
import com.example.jojoaplicacion.viewmodel.TicketViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketScreen(
    idComanda: Long,
    viewModel: TicketViewModel,
    onVerHistorial: () -> Unit,
    onVolverAHome: () -> Unit,
    onVolver: () -> Boolean
) {
    LaunchedEffect(idComanda) { viewModel.cargar(idComanda) }
    val estado by viewModel.estado.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.consumirMensaje()
        }
    }

    Scaffold(
        containerColor = JojoPaleta.Fondo,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = JojoPaleta.Fondo)
            )
        },
        bottomBar = {
            NavegacionCliente(seleccionado = 1, onMenu = onVolverAHome, onPedidos = onVerHistorial)
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val e = estado) {
                is TicketUiState.Cargando -> CircularProgressIndicator(
                    color = JojoPaleta.Naranja,
                    modifier = Modifier.align(Alignment.Center)
                )

                is TicketUiState.NoEncontrada -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Este pedido ya no existe",
                        color = JojoPaleta.TextoPrincipal,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    BotonPrincipal(texto = "Volver al menú", onClick = onVolverAHome)
                }

                is TicketUiState.Datos -> ContenidoTicket(
                    comanda = e.comanda,
                    onEditar = { texto -> viewModel.editarIndicaciones(e.comanda, texto) },
                    onCancelar = { viewModel.cancelar(e.comanda.idComanda) },
                    onVerHistorial = onVerHistorial,
                    onVolverAHome = onVolverAHome
                )
            }
        }
    }
}

@Composable
private fun ContenidoTicket(
    comanda: Comanda,
    onEditar: (String) -> Unit,
    onCancelar: () -> Unit,
    onVerHistorial: () -> Unit,
    onVolverAHome: () -> Unit
) {
    var mostrarCancelar by remember { mutableStateOf(false) }
    var mostrarEditar by remember { mutableStateOf(false) }
    var textoEdicion by remember(comanda.idComanda, mostrarEditar) { mutableStateOf(comanda.observaciones ?: "") }
    val (colorTexto, colorFondo) = coloresDeEstado(comanda.estadoPedido)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "LA CASA JOJO",
                color = JojoPaleta.Naranja,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Ticket digital",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = JojoPaleta.TextoPrincipal
            )
            Text(
                text = "Pedido #${comanda.idComanda} · estado actualizado",
                fontSize = 14.sp,
                color = JojoPaleta.TextoSecundario
            )
        }

        // Header Retiro
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = JojoPaleta.Tarjeta,
            border = BorderStroke(1.dp, JojoPaleta.Borde),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = "Retiro · ${comanda.horaRetiro}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.Naranja
                )
                Spacer(Modifier.height(8.dp))
                ChipEstado(
                    texto = "• ${comanda.estadoPedido.etiqueta()}",
                    colorTexto = colorTexto,
                    colorFondo = colorFondo
                )
            }
        }

        // Mensaje dinámico de estado
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = JojoPaleta.InfoFondo,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = when (comanda.estadoPedido) {
                    EstadoPedido.RECIBIDO -> "Recibimos tu pedido. Puedes revisar tus indicaciones."
                    EstadoPedido.EN_PREPARACION -> "Estamos preparando tu almuerzo."
                    EstadoPedido.RETIRADO -> "Pedido retirado. ¡Gracias por preferirnos!"
                    EstadoPedido.LISTO -> "¡Tu pedido está listo para retirar!"
                },
                color = JojoPaleta.Info,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(16.dp)
            )
        }

        Text(
            text = "Pago: ${comanda.estadoPago.etiqueta()} · ${comanda.metodoPago.etiqueta()}",
            fontSize = 13.sp,
            color = JojoPaleta.TextoSecundario
        )

        if (comanda.enCurso) {
            TarjetaAvisos() // pide POST_NOTIFICATIONS en contexto, mientras hay algo que avisar
        }

        // Resumen
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = JojoPaleta.Tarjeta,
            border = BorderStroke(1.dp, JojoPaleta.Borde),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = "Tu pedido",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.TextoPrincipal
                )
                Spacer(Modifier.height(12.dp))
                comanda.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "1× ${item.titulo}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = JojoPaleta.TextoPrincipal
                            )
                            if (item.detalle != null) {
                                Text(
                                    text = item.detalle,
                                    fontSize = 13.sp,
                                    color = JojoPaleta.TextoSecundario
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TOTAL",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = JojoPaleta.Naranja
                    )
                    Text(
                        text = comanda.total.comoPesos(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = JojoPaleta.Naranja
                    )
                }
            }
        }

        // Indicaciones especiales
        if (!comanda.observaciones.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = JojoPaleta.ErrorFondo,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "! ${comanda.observaciones}",
                    color = JojoPaleta.Error,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Botones de acción
        if (comanda.modificable) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonSecundario(
                    texto = "Editar indicaciones",
                    onClick = { mostrarEditar = true },
                    modifier = Modifier.weight(1f)
                )
                BotonSecundario(
                    texto = "Cancelar pedido",
                    onClick = { mostrarCancelar = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        BotonSecundario(texto = "Pedidos recientes", onClick = onVerHistorial)
        BotonPrincipal(texto = "Volver al menú", onClick = onVolverAHome)
        Spacer(Modifier.height(16.dp))
    }

    // Modal Cancelar
    if (mostrarCancelar) {
        AlertDialog(
            onDismissRequest = { mostrarCancelar = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "¿Cancelar pedido #${comanda.idComanda}?",
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.TextoPrincipal
                )
            },
            text = {
                Text(
                    text = "Esta acción no se puede deshacer.",
                    color = JojoPaleta.TextoSecundario
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarCancelar = false
                        onCancelar()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = JojoPaleta.Rojo),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sí, cancelar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                BotonSecundario(
                    texto = "Volver",
                    onClick = { mostrarCancelar = false }
                )
            }
        )
    }

    // Modal Editar
    if (mostrarEditar) {
        AlertDialog(
            onDismissRequest = { mostrarEditar = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "Editar indicaciones",
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.TextoPrincipal
                )
            },
            text = {
                OutlinedTextField(
                    value = textoEdicion,
                    onValueChange = { textoEdicion = it.take(ArmadoValidator.MAX_OBSERVACIONES) },
                    label = { Text("Alergias / indicaciones") },
                    colors = coloresCampoJojo(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                BotonPrincipal(
                    texto = "Guardar",
                    onClick = {
                        mostrarEditar = false
                        onEditar(textoEdicion)
                    }
                )
            },
            dismissButton = {
                BotonSecundario(
                    texto = "Cancelar",
                    onClick = { mostrarEditar = false }
                )
            }
        )
    }
}