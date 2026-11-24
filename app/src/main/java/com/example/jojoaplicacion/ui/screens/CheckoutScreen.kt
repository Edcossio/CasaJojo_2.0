package com.example.jojoaplicacion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.model.MetodoPago
import com.example.jojoaplicacion.ui.components.BotonPrincipal
import com.example.jojoaplicacion.ui.components.CampoFormulario
import com.example.jojoaplicacion.ui.components.ErrorTexto
import com.example.jojoaplicacion.ui.components.JojoPaleta
import com.example.jojoaplicacion.ui.components.mostrarSelectorHora
import com.example.jojoaplicacion.utils.comoPesos
import com.example.jojoaplicacion.utils.etiqueta
import com.example.jojoaplicacion.viewmodel.CampoCheckout
import com.example.jojoaplicacion.viewmodel.CartViewModel
import com.example.jojoaplicacion.viewmodel.CheckoutViewModel
import com.example.jojoaplicacion.viewmodel.LineaCarrito

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: CheckoutViewModel,
    cartViewModel: CartViewModel,
    onPedidoCreado: (Long) -> Unit,
    onVolver: () -> Unit
) {
    val s by viewModel.estado.collectAsState()
    val lineas by cartViewModel.lineas.collectAsState()
    val total by cartViewModel.total.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(s.comandaCreadaId) {
        val id = s.comandaCreadaId
        if (id != null) {
            cartViewModel.vaciar()
            viewModel.pedidoNavegado()
            onPedidoCreado(id)
        }
    }

    Scaffold(
        containerColor = JojoPaleta.Fondo,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = JojoPaleta.TextoPrincipal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = JojoPaleta.Fondo)
            )
        },
        bottomBar = {
            if (lineas.isNotEmpty()) {
                Surface(color = JojoPaleta.Fondo, shadowElevation = 0.dp) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        BotonPrincipal(
                            texto = "Confirmar pedido · ${total.comoPesos()}",
                            onClick = {
                                viewModel.confirmar(
                                    cartViewModel.items(),
                                    cartViewModel.observacionesCombinadas()
                                )
                            },
                            cargando = s.enviando
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (lineas.isEmpty()) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tu pedido está vacío",
                    color = JojoPaleta.TextoPrincipal,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                BotonPrincipal(texto = "Volver al menú", onClick = onVolver)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Cabecera superior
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
                        text = "Finalizar pedido",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = JojoPaleta.TextoPrincipal
                    )
                    Text(
                        text = "Revisa productos, retiro y contacto",
                        fontSize = 14.sp,
                        color = JojoPaleta.TextoSecundario
                    )
                }

                // Resumen de pedido
                ResumenPedido(
                    lineas = lineas,
                    total = total,
                    tasaUsd = s.tasaUsd,
                    onQuitar = cartViewModel::quitar
                )
                // Retiro y Pago
                Text(
                    text = "Retiro y pago",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.TextoPrincipal
                )

                SelectorHora(
                    hora = s.horaRetiro,
                    error = s.errores[CampoCheckout.HORA],
                    onClick = { mostrarSelectorHora(context, s.horaRetiro, viewModel::seleccionarHora) }
                )

                SelectorPago(seleccionado = s.metodoPago, onSeleccion = viewModel::cambiarMetodoPago)

                // Contacto
                Text(
                    text = "Tus datos de contacto",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.TextoPrincipal
                )

                if (s.datosPrecargados) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Datos cargados desde este dispositivo",
                            color = JojoPaleta.TextoSecundario,
                            fontSize = 12.sp
                        )
                        TextButton(onClick = viewModel::usarOtrosDatos) {
                            Text("Usar otros", color = JojoPaleta.Naranja, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                CampoFormulario(
                    valor = s.nombre,
                    onCambio = viewModel::cambiarNombre,
                    etiqueta = "Nombre",
                    iconoInicial = Icons.Default.Person,
                    error = s.errores[CampoCheckout.NOMBRE]
                )

                CampoFormulario(
                    valor = s.telefono,
                    onCambio = { viewModel.cambiarTelefono(it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(16)) },
                    etiqueta = "Teléfono (+56 9 1234 5678)",
                    iconoInicial = Icons.Default.Phone,
                    error = s.errores[CampoCheckout.TELEFONO],
                    teclado = KeyboardType.Phone
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = JojoPaleta.AvisoFondo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.cambiarRecordar(!s.recordarDatos) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = s.recordarDatos,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(checkedColor = JojoPaleta.Naranja)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Recordar mis datos",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = JojoPaleta.TextoPrincipal
                            )
                            Text(
                                text = "Solo en este dispositivo y con tu permiso.",
                                fontSize = 12.sp,
                                color = JojoPaleta.TextoSecundario
                            )
                        }
                    }
                }

                ErrorTexto(s.errorGeneral)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ResumenPedido(
    lineas: List<LineaCarrito>,
    total: Int,
    tasaUsd: Double?,
    onQuitar: (Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = JojoPaleta.Tarjeta),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = "Tu pedido",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = JojoPaleta.TextoPrincipal
            )
            Spacer(Modifier.height(12.dp))

            lineas.forEachIndexed { indice, linea ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "1× ${linea.item.titulo}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = JojoPaleta.TextoPrincipal
                        )
                        if (linea.item.detalle != null) {
                            Text(
                                text = linea.item.detalle,
                                fontSize = 13.sp,
                                color = JojoPaleta.TextoSecundario
                            )
                        }
                        if (linea.observaciones.isNotBlank()) {
                            Text(
                                text = "Obs: ${linea.observaciones}",
                                fontSize = 12.sp,
                                color = JojoPaleta.Naranja
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = linea.item.subtotal.comoPesos(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = JojoPaleta.TextoPrincipal
                        )
                        TextButton(onClick = { onQuitar(indice) }) {
                            Text("Quitar", color = JojoPaleta.Rojo, fontSize = 12.sp)
                        }
                    }
                }
                if (indice < lineas.size - 1) {
                    HorizontalDivider(color = JojoPaleta.Borde, modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOTAL",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.Naranja
                )
                Text(
                    text = total.comoPesos(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.Naranja
                )
            }

            if (tasaUsd != null && total > 0) {
                val totalUsd = String.format(java.util.Locale.US, "%.2f", total * tasaUsd)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Referencia internacional: USD $$totalUsd",
                        fontSize = 12.sp,
                        color = JojoPaleta.TextoSecundario
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectorHora(hora: String, error: String?, onClick: () -> Unit) {
    Column {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = JojoPaleta.AvisoFondo,
            border = BorderStroke(1.dp, if (error != null) JojoPaleta.Error else JojoPaleta.BordeFuerte),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
        ) {
            Box(
                modifier = Modifier.padding(vertical = 16.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Hora de retiro · ${if (hora.isBlank()) "13:30" else hora}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.Naranja
                )
            }
        }
        ErrorTexto(error)
    }
}

@Composable
private fun SelectorPago(seleccionado: MetodoPago, onSeleccion: (MetodoPago) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MetodoPago.entries.forEach { metodo ->
            val esSeleccionado = seleccionado == metodo
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (esSeleccionado) JojoPaleta.AvisoFondo else JojoPaleta.Tarjeta,
                border = BorderStroke(1.dp, if (esSeleccionado) JojoPaleta.AvisoFondo else JojoPaleta.Borde),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSeleccion(metodo) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = esSeleccionado,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = JojoPaleta.Naranja)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = metodo.etiqueta(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = JojoPaleta.TextoPrincipal
                    )
                }
            }
        }
        Text(
            text = "El pago permanece pendiente hasta que caja lo verifique.",
            fontSize = 12.sp,
            color = JojoPaleta.TextoSecundario,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}