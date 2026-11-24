package com.example.jojoaplicacion.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.EstadoPago
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.RangoFecha
import com.example.jojoaplicacion.ui.components.BotonPrincipal
import com.example.jojoaplicacion.ui.components.BotonSecundario
import com.example.jojoaplicacion.ui.components.ChipFiltro
import com.example.jojoaplicacion.ui.components.EncabezadoPantalla
import com.example.jojoaplicacion.ui.components.JojoPaleta
import com.example.jojoaplicacion.ui.components.NavegacionOperador
import com.example.jojoaplicacion.ui.components.Pildo
import com.example.jojoaplicacion.ui.components.TabsEstado
import com.example.jojoaplicacion.ui.components.coloresCampoJojo
import com.example.jojoaplicacion.utils.comoFecha
import com.example.jojoaplicacion.utils.comoPesos
import com.example.jojoaplicacion.utils.etiqueta
import com.example.jojoaplicacion.utils.etiquetaRetiro
import com.example.jojoaplicacion.utils.minutosParaRetiro
import com.example.jojoaplicacion.viewmodel.FiltrosUi
import com.example.jojoaplicacion.viewmodel.OperadorViewModel
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun OperadorPedidosScreen(
    viewModel: OperadorViewModel,
    onIrAStock: () -> Unit,
    onIrACocina: () -> Unit,
    onSalir: () -> Unit
) {
    val tab by viewModel.tab.collectAsState()
    val pedidos by viewModel.monitor.collectAsState()
    val conteos by viewModel.conteos.collectAsState()
    val total by viewModel.totalComandas.collectAsState()
    val filtros by viewModel.filtros.collectAsState()
    val pagoPendiente by viewModel.pagoPendiente.collectAsState()
    val context = LocalContext.current
    var filtrosVisibles by rememberSaveable { mutableStateOf(false) }
    var expandido by rememberSaveable { mutableStateOf<Long?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.mensajes.collect { snackbar.showSnackbar(it) } }

    val ahora by produceState(initialValue = Calendar.getInstance()) {
        while (true) {
            delay(30_000)
            value = Calendar.getInstance()
        }
    }

    val opciones: List<EstadoPedido?> = listOf<EstadoPedido?>(null) + EstadoPedido.entries
    val filtrosActivos = listOf(filtros.id, filtros.montoMin, filtros.montoMax).count { it.isNotBlank() }
    val alcance = when (filtros.rangoFecha) {
        RangoFecha.HOY -> "de hoy"
        RangoFecha.PERSONALIZADO -> "del ${filtros.fechaMillisManual?.comoFecha() ?: "día elegido"}"
        else -> "de todas las fechas"
    }
    val subtitulo = if (filtrosVisibles) {
        "Busca una comanda específica"
    } else {
        when (tab) {
            null -> "Todas las comandas $alcance"
            EstadoPedido.RECIBIDO -> "Por preparar $alcance · por hora de retiro"
            EstadoPedido.EN_PREPARACION -> "En preparación $alcance"
            EstadoPedido.LISTO -> "Listas para entregar $alcance"
            EstadoPedido.RETIRADO -> "Ya entregadas $alcance"
        }
    }

    Scaffold(
        containerColor = JojoPaleta.Fondo,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavegacionOperador(
                seleccionado = 0,
                onPedidos = {},
                onStock = onIrAStock,
                onCocina = onIrACocina
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            EncabezadoPantalla(titulo = "Panel operador", subtitulo = subtitulo)

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { filtrosVisibles = !filtrosVisibles }, contentPadding = PaddingValues(0.dp)) {
                    Text(
                        when {
                            filtrosVisibles -> "Ocultar filtros ‹"
                            filtrosActivos > 0 -> "Filtros ($filtrosActivos) ›"
                            else -> "Filtros ›"
                        },
                        color = JojoPaleta.Naranja,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                TextButton(onClick = onSalir, contentPadding = PaddingValues(0.dp)) {
                    Text("Cerrar sesión", color = JojoPaleta.TextoSecundario, style = MaterialTheme.typography.bodySmall)
                }
            }

            TabsEstado(
                opciones = opciones.map { e ->
                    if (e == null) total to "Todas" else (conteos[e] ?: 0) to etiquetaTab(e)
                },
                seleccionado = opciones.indexOf(tab),
                onSeleccion = { viewModel.cambiarTab(opciones[it]) }
            )

            // Alcance de fecha siempre visible: se ve qué período se está mirando
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChipFiltro(
                    texto = "Hoy",
                    activo = filtros.rangoFecha == RangoFecha.HOY,
                    onClick = { viewModel.cambiarRangoFecha(RangoFecha.HOY) }
                )
                ChipFiltro(
                    texto = "Todas las fechas",
                    activo = filtros.rangoFecha == RangoFecha.TODOS,
                    onClick = { viewModel.cambiarRangoFecha(RangoFecha.TODOS) }
                )
                ChipFiltro(
                    texto = filtros.fechaMillisManual?.comoFecha() ?: "Elegir fecha",
                    activo = filtros.rangoFecha == RangoFecha.PERSONALIZADO,
                    onClick = { abrirSelectorFecha(context, viewModel::cambiarFechaManual) }
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp)
            ) {
                item(key = "filtros") {
                    AnimatedVisibility(visible = filtrosVisibles) { PanelFiltros(filtros, viewModel) }
                }
                if (pedidos.isEmpty()) {
                    item(key = "vacio") {
                        VacioPedidos(
                            enHoy = filtros.rangoFecha == RangoFecha.HOY,
                            onVerTodas = { viewModel.cambiarRangoFecha(RangoFecha.TODOS) }
                        )
                    }
                } else {
                    items(pedidos, key = { it.idComanda }) { c ->
                        TarjetaComandaOperador(
                            comanda = c,
                            ahora = ahora,
                            expandida = expandido == c.idComanda,
                            onAlternar = { expandido = if (expandido == c.idComanda) null else c.idComanda },
                            onAvanzar = { viewModel.avanzar(c.idComanda, c.estadoPedido) },
                            onPagar = { viewModel.solicitarPago(c.idComanda) }
                        )
                    }
                }
            }
        }
    }

    // doble verificación antes de consolidar el pago.
    pagoPendiente?.let { id ->
        Dialog(onDismissRequest = viewModel::cancelarPago) {
            Surface(shape = RoundedCornerShape(24.dp), color = JojoPaleta.Tarjeta) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "¿Marcar pedido #$id como PAGADO?",
                        color = JojoPaleta.TextoPrincipal,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "Confirma solo si verificaste la recepción del pago.",
                        color = JojoPaleta.TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    BotonPrincipal(texto = "Confirmar pago", onClick = viewModel::confirmarPago)
                    BotonSecundario(texto = "Cancelar", onClick = viewModel::cancelarPago)
                }
            }
        }
    }
}

private fun etiquetaTab(e: EstadoPedido): String = when (e) {
    EstadoPedido.RECIBIDO -> "Recibidas"
    EstadoPedido.EN_PREPARACION -> "Preparando"
    EstadoPedido.LISTO -> "Listas"
    EstadoPedido.RETIRADO -> "Retiradas"
}

@Composable
private fun VacioPedidos(enHoy: Boolean, onVerTodas: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Sin pedidos por aquí", color = JojoPaleta.TextoPrincipal, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "No hay comandas con este estado y estos filtros.",
            color = JojoPaleta.TextoSecundario,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        if (enHoy) {
            Spacer(Modifier.height(16.dp))
            BotonSecundario(texto = "Ver todas las fechas", onClick = onVerTodas)
        }
    }
}

@Composable
private fun TarjetaComandaOperador(
    comanda: Comanda,
    ahora: Calendar,
    expandida: Boolean,
    onAlternar: () -> Unit,
    onAvanzar: () -> Unit,
    onPagar: () -> Unit
) {
    val minutos = minutosParaRetiro(comanda.horaRetiro, ahora)
    val atrasado = comanda.enCurso && (minutos ?: 0) < 0
    val pagado = comanda.estadoPago == EstadoPago.PAGADO
    val forma = RoundedCornerShape(16.dp)


    Card(
        colors = CardDefaults.cardColors(containerColor = JojoPaleta.Tarjeta),
        shape = forma,
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .clickable(onClick = onAlternar)
            .animateContentSize()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "#${comanda.idComanda} · ${comanda.nombreCliente}",
                color = JojoPaleta.TextoPrincipal,
                style = MaterialTheme.typography.titleLarge
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                Text(
                    "Retiro ${comanda.horaRetiro}",
                    color = JojoPaleta.Naranja,
                    style = MaterialTheme.typography.headlineSmall
                )
                if (comanda.enCurso && minutos != null){
                    Text(
                        etiquetaRetiro(minutos),
                        color = if (atrasado) JojoPaleta.Rojo else JojoPaleta.TextoSecundario,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            PildoEstadoPedido(comanda.estadoPedido)

            comanda.items.forEach { item ->
                val prefijo = if (item.cantidad > 1) "${item.cantidad}x " else ""
                val detalle = item.detalle?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""
                Text(
                    prefijo + item.titulo + detalle,
                    color = JojoPaleta.TextoPrincipal,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = if (expandida) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Siempre visible: una alergia no puede quedar escondida tras un toque.
            if (!comanda.observaciones.isNullOrBlank()) {
                Surface(color = JojoPaleta.ErrorFondo, shape = RoundedCornerShape(16.dp)) {
                    Text(
                        "! Indicaciones: ${comanda.observaciones}",
                        color = JojoPaleta.Error,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expandida) {
                Text(
                    "Teléfono: ${comanda.telefonoCliente}",
                    color = JojoPaleta.TextoSecundario,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                "${comanda.total.comoPesos()} · ${if (pagado) "Pagado" else "Pago pendiente"}",
                color = if (pagado) JojoPaleta.Ok else JojoPaleta.Aviso,
                style = MaterialTheme.typography.titleMedium
            )

            AnimatedVisibility(visible = expandida) {
                Text(
                    comanda.metodoPago.etiqueta(),
                    color = JojoPaleta.TextoSecundario,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            when (comanda.estadoPedido) {
                EstadoPedido.RECIBIDO -> BotonPrincipal("Pasar a preparación", onClick = onAvanzar)
                EstadoPedido.EN_PREPARACION -> BotonPrincipal("Marcar listo para retiro", onClick = onAvanzar)
                EstadoPedido.LISTO -> BotonPrincipal("Marcar retirado", onClick = onAvanzar)
                EstadoPedido.RETIRADO -> Text(
                    "Pedido entregado.",
                    color = JojoPaleta.TextoSecundario,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (!pagado) BotonSecundario("Marcar pagado", onClick = onPagar)
        }
    }
}

@Composable
private fun PildoEstadoPedido(estado: EstadoPedido) {
    when (estado) {
        EstadoPedido.RECIBIDO -> Pildo(" Recibido", JojoPaleta.InfoFondo, JojoPaleta.Info)
        EstadoPedido.RETIRADO -> Pildo(" Retirado", JojoPaleta.Gris, JojoPaleta.TextoSecundario)
        EstadoPedido.EN_PREPARACION -> Pildo(" En preparación", JojoPaleta.AvisoFondo, JojoPaleta.Aviso)
        EstadoPedido.LISTO -> Pildo(" Listo para retiro", JojoPaleta.OkFondo, JojoPaleta.Ok)
    }
}

/** Búsqueda por ID y monto. La fecha vive en los chips; el estado, en las tabs. */
@Composable
private fun PanelFiltros(f: FiltrosUi, vm: OperadorViewModel) {
    val numerico = KeyboardOptions(keyboardType = KeyboardType.Number)

    Card(
        colors = CardDefaults.cardColors(containerColor = JojoPaleta.Tarjeta),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = f.id,
                onValueChange = vm::cambiarFiltroId,
                label = { Text("Buscar por ID comanda") },
                singleLine = true,
                keyboardOptions = numerico,
                colors = coloresCampoJojo(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = f.montoMin,
                onValueChange = vm::cambiarMontoMin,
                label = { Text("Monto desde") },
                singleLine = true,
                keyboardOptions = numerico,
                colors = coloresCampoJojo(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = f.montoMax,
                onValueChange = vm::cambiarMontoMax,
                label = { Text("Monto hasta") },
                singleLine = true,
                keyboardOptions = numerico,
                colors = coloresCampoJojo(),
                modifier = Modifier.fillMaxWidth()
            )
            BotonSecundario(texto = "Limpiar filtros", onClick = vm::limpiarFiltros)
        }
    }
}

private fun abrirSelectorFecha(context: Context, onFecha: (Long) -> Unit) {
    val hoy = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, y, m, d ->
            val inicioDelDia = Calendar.getInstance().apply { clear(); set(y, m, d) }
            onFecha(inicioDelDia.timeInMillis)
        },
        hoy.get(Calendar.YEAR),
        hoy.get(Calendar.MONTH),
        hoy.get(Calendar.DAY_OF_MONTH)
    ).show()
}