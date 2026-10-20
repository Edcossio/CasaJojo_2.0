package com.example.jojoaplicacion.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.jojoaplicacion.model.ComandaCocina
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.utils.etiquetaRetiro
import com.example.jojoaplicacion.utils.minutosParaRetiro
import com.example.jojoaplicacion.viewmodel.OperadorViewModel
import kotlinx.coroutines.delay
import java.util.Calendar

/** Paleta oscura de alto contraste propia del Modo Cocina (wireframe V4). */
private object CocinaPaleta {
    val Fondo = Color(0xFF151B19)
    val Tarjeta = Color(0xFF202B27)
    val Borde = Color(0xFF34423D)
    val Accion = Color(0xFFFFB783)
    val SobreAccion = Color(0xFF2A1400)
    val Texto = Color(0xFFF7FAF8)
    val Secundario = Color(0xFFBECBC2)

    val NuevoFondo = Color(0xFF1B3A57)
    val Nuevo = Color(0xFFA8D1FF)
    val PrepFondo = Color(0xFF4A3A00)
    val Prep = Color(0xFFFFD970)

    val AlertaFondo = Color(0xFF5C1F1A)
    val Alerta = Color(0xFFFFDAD6)
    val Atrasado = Color(0xFFFFB4AB)
}

@Composable
fun CocinaScreen(
    viewModel: OperadorViewModel,
    onSalir: () -> Unit
) {
    val comandas by viewModel.cocina.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    PantallaCompletaCocina()

    LaunchedEffect(Unit) { viewModel.mensajes.collect { snackbar.showSnackbar(it) } }

    // Refresca "en X min / atrasado" sin depender de que llegue un pedido nuevo.
    val ahora by produceState(initialValue = Calendar.getInstance()) {
        while (true) {
            delay(30_000)
            value = Calendar.getInstance()
        }
    }

    val nuevas = comandas.count { it.estadoPedido == EstadoPedido.RECIBIDO }
    val preparando = comandas.size - nuevas
    val resumen = if (comandas.isEmpty()) {
        "Sin comandas en cola"
    } else {
        "$nuevas ${if (nuevas == 1) "nueva" else "nuevas"} · $preparando preparando · por hora de retiro"
    }

    Scaffold(
        containerColor = CocinaPaleta.Fondo,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "COCINA",
                        color = CocinaPaleta.Accion,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                    Text(resumen, color = CocinaPaleta.Secundario, fontSize = 17.sp)
                }
                OutlinedButton(
                    onClick = onSalir,
                    border = BorderStroke(2.dp, CocinaPaleta.Secundario),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CocinaPaleta.Texto),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Salir", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (comandas.isEmpty()) {
                VacioCocina()
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 340.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(comandas, key = { _, c -> c.idComanda }) { indice, comanda ->
                        TarjetaCocina(
                            comanda = comanda,
                            ahora = ahora,
                            siguiente = indice == 0 && comandas.size > 1,
                            onAvanzar = { viewModel.avanzar(comanda.idComanda, comanda.estadoPedido) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaCocina(
    comanda: ComandaCocina,
    ahora: Calendar,
    siguiente: Boolean,
    onAvanzar: () -> Unit
) {
    val minutos = minutosParaRetiro(comanda.horaRetiro, ahora)
    val atrasado = (minutos ?: 0) < 0
    val enPreparacion = comanda.estadoPedido == EstadoPedido.EN_PREPARACION

    Card(
        colors = CardDefaults.cardColors(containerColor = CocinaPaleta.Tarjeta),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            if (siguiente) 3.dp else 1.dp,
            if (siguiente) CocinaPaleta.Accion else CocinaPaleta.Borde
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hora de retiro: lo que ordena el trabajo en cocina
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        "RETIRO",
                        color = CocinaPaleta.Secundario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        comanda.horaRetiro,
                        color = CocinaPaleta.Texto,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 60.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (siguiente) {
                        Text(
                            "▶ SIGUIENTE",
                            color = CocinaPaleta.Accion,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (minutos != null) {
                        Text(
                            text = etiquetaRetiro(minutos).uppercase(),
                            color = if (atrasado) CocinaPaleta.Atrasado else CocinaPaleta.Secundario,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Text(
                "#${comanda.idComanda} · ${comanda.nombreCliente}",
                color = CocinaPaleta.Texto,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            if (enPreparacion) {
                PildoCocina("◷ EN PREPARACIÓN", CocinaPaleta.PrepFondo, CocinaPaleta.Prep)
            } else {
                PildoCocina("● NUEVO", CocinaPaleta.NuevoFondo, CocinaPaleta.Nuevo)
            }

            HorizontalDivider(color = CocinaPaleta.Borde, thickness = 1.dp)

            // Qué hay que cocinar: un renglón por componente para leerlo a distancia
            comanda.items.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "${item.cantidad}× ${item.titulo}",
                        color = CocinaPaleta.Texto,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp
                    )
                    if (!item.detalle.isNullOrBlank()) {
                        item.detalle.split(" + ").forEach { componente ->
                            Text(
                                "• $componente",
                                color = CocinaPaleta.Secundario,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            // Alergias / indicaciones: nunca escondidas, y no dependen solo del color
            if (!comanda.indicaciones.isNullOrBlank()) {
                Surface(
                    color = CocinaPaleta.AlertaFondo,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, CocinaPaleta.Atrasado),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "⚠ ALERGIAS / INDICACIONES",
                            color = CocinaPaleta.Alerta,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            comanda.indicaciones,
                            color = CocinaPaleta.Alerta,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 30.sp
                        )
                    }
                }
            }

            Button(
                onClick = onAvanzar,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CocinaPaleta.Accion,
                    contentColor = CocinaPaleta.SobreAccion
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            ) {
                Text(
                    if (enPreparacion) "MARCAR LISTO" else "EMPEZAR PREPARACIÓN",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun PildoCocina(texto: String, fondo: Color, color: Color) {
    Surface(color = fondo, shape = RoundedCornerShape(50)) {
        Text(
            texto,
            color = color,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun VacioCocina() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("✓", color = CocinaPaleta.Accion, fontSize = 72.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Sin comandas pendientes",
            color = CocinaPaleta.Texto,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Cuando llegue un pedido aparecerá aquí.",
            color = CocinaPaleta.Secundario,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

/** Oculta las barras del sistema (reaparecen con swipe) y mantiene la pantalla encendida mientras dura el Modo Cocina. */
@Composable
private fun PantallaCompletaCocina() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.context.buscarActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        view.keepScreenOn = true
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            view.keepScreenOn = false
        }
    }
}

private tailrec fun Context.buscarActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.buscarActivity()
    else -> null
}