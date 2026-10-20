package com.example.jojoaplicacion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.domain.validation.ArmadoValidator
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.ui.components.BotonPrincipal
import com.example.jojoaplicacion.ui.components.ErrorTexto
import com.example.jojoaplicacion.ui.components.JojoPaleta
import com.example.jojoaplicacion.ui.components.coloresCampoJojo
import com.example.jojoaplicacion.ui.components.resumen
import com.example.jojoaplicacion.utils.comoPesos
import com.example.jojoaplicacion.viewmodel.ArmaMenuViewModel
import com.example.jojoaplicacion.viewmodel.LineaCarrito

private fun textoRegla(menu: Menu?, cantidad: Int): String {
    if (menu == null) return ""
    val regla = when {
        menu.minAgregados == menu.maxAgregados -> "Elige ${menu.maxAgregados}"
        menu.minAgregados == 0 -> "Hasta ${menu.maxAgregados} (opcional)"
        else -> "Elige de ${menu.minAgregados} a ${menu.maxAgregados}"
    }
    return "$regla · $cantidad de ${menu.maxAgregados}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArmaTuMenuScreen(
    viewModel: ArmaMenuViewModel,
    idProteina: Long,
    onAgregado: (LineaCarrito) -> Unit,
    onVolver: () -> Unit
) {
    LaunchedEffect(idProteina) { viewModel.iniciar(idProteina) }
    val s by viewModel.estado.collectAsState()
    val proteina = s.proteina
    val menu = s.menu
    val vendible = proteina?.disponible == true && menu?.disponible == true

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
            Surface(color = JojoPaleta.Fondo, shadowElevation = 0.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    BotonPrincipal(
                        texto = "Agregar al pedido · ${(menu?.precio ?: 0).comoPesos()}",
                        enabled = vendible,
                        onClick = { viewModel.construirLinea()?.let(onAgregado) }
                    )
                }
            }
        }
    ) { padding ->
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
                    text = "Arma tu menú",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.TextoPrincipal
                )
                if (proteina != null && menu != null) {
                    Text(
                        text = "${proteina.nombre} · ${menu.precio.comoPesos()}",
                        fontSize = 14.sp,
                        color = JojoPaleta.TextoSecundario
                    )
                    Text(
                        text = "${menu.nombre}: ${menu.resumen()}",
                        fontSize = 12.sp,
                        color = JojoPaleta.TextoSecundario
                    )
                }
                if (proteina != null && !vendible) {
                    Text(
                        text = if (!proteina.disponible) "Este plato se agotó por hoy" else "Este menú se agotó por hoy",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = JojoPaleta.Error
                    )
                }
            }

            // Sección Agregados
            Card(
                colors = CardDefaults.cardColors(containerColor = JojoPaleta.Tarjeta),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, if (s.errorAgregados != null) JojoPaleta.Error else JojoPaleta.Borde),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        text = "Agregados",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = JojoPaleta.TextoPrincipal
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = textoRegla(menu, s.agregadosSeleccionados.size),
                        fontSize = 13.sp,
                        color = JojoPaleta.TextoSecundario
                    )
                    Spacer(Modifier.height(14.dp))

                    s.agregados.forEach { agregado ->
                        val marcado = agregado.idProducto in s.agregadosSeleccionados
                        val habilitado = agregado.disponible && (marcado || s.puedeAgregarMas)
                        val mensajeBloqueo = when {
                            !agregado.disponible -> "Agotado por hoy"
                            !habilitado -> "Límite de ${s.maxAgregados} alcanzado"
                            else -> null
                        }

                        TarjetaOpcionCheckbox(
                            titulo = agregado.nombre,
                            marcado = marcado,
                            habilitado = habilitado,
                            subtitulo = mensajeBloqueo,
                            onClick = { viewModel.alternarAgregado(agregado.idProducto) }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    ErrorTexto(s.errorAgregados)
                }
            }

            if (menu?.incluyeEnsalada == true) {
                SeccionRadio(
                    titulo = "Ensalada",
                    subtitulo = "Elige una opción",
                    opciones = s.ensaladas,
                    seleccionado = s.ensaladaSeleccionada,
                    textoAgotado = "Agotada por hoy",
                    error = s.errorEnsalada,
                    onSeleccion = viewModel::seleccionarEnsalada
                )
            }

            if (menu?.incluyePostre == true) {
                SeccionRadio(
                    titulo = "Postre",
                    subtitulo = "Elige una opción",
                    opciones = s.postres,
                    seleccionado = s.postreSeleccionado,
                    textoAgotado = "Agotado por hoy",
                    error = s.errorPostre,
                    onSeleccion = viewModel::seleccionarPostre
                )
            }

            if (menu?.incluyeBebida == true) {
                SeccionRadio(
                    titulo = "Bebida",
                    subtitulo = "Elige una opción",
                    opciones = s.bebidas,
                    seleccionado = s.bebidaSeleccionada,
                    textoAgotado = "Agotada por hoy",
                    error = s.errorBebida,
                    onSeleccion = viewModel::seleccionarBebida
                )
            }

            // Campo de Observaciones
            OutlinedTextField(
                value = s.observaciones,
                onValueChange = viewModel::cambiarObservaciones,
                label = { Text("Alergias / indicaciones") },
                supportingText = {
                    Text(
                        text = "${s.observaciones.length}/${ArmadoValidator.MAX_OBSERVACIONES}",
                        color = JojoPaleta.TextoSecundario
                    )
                },
                colors = coloresCampoJojo(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SeccionRadio(
    titulo: String,
    subtitulo: String,
    opciones: List<Producto>,
    seleccionado: Long?,
    textoAgotado: String,
    error: String?,
    onSeleccion: (Long) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = JojoPaleta.Tarjeta),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (error != null) JojoPaleta.Error else JojoPaleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = titulo,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = JojoPaleta.TextoPrincipal
            )
            Spacer(Modifier.height(2.dp))
            Text(text = subtitulo, fontSize = 13.sp, color = JojoPaleta.TextoSecundario)
            Spacer(Modifier.height(14.dp))

            opciones.forEach { opcion ->
                TarjetaOpcionRadio(
                    titulo = opcion.nombre,
                    seleccionado = seleccionado == opcion.idProducto,
                    habilitado = opcion.disponible,
                    subtitulo = if (!opcion.disponible) textoAgotado else null,
                    onClick = { onSeleccion(opcion.idProducto) }
                )
                Spacer(Modifier.height(8.dp))
            }
            ErrorTexto(error)
        }
    }
}

@Composable
private fun TarjetaOpcionCheckbox(
    titulo: String,
    marcado: Boolean,
    habilitado: Boolean,
    subtitulo: String?,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (marcado) JojoPaleta.AvisoFondo else JojoPaleta.Tarjeta,
        border = BorderStroke(1.dp, if (marcado) JojoPaleta.AvisoFondo else JojoPaleta.Borde),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = habilitado || marcado, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = marcado,
                onCheckedChange = null,
                enabled = habilitado || marcado,
                colors = CheckboxDefaults.colors(
                    checkedColor = JojoPaleta.Naranja,
                    uncheckedColor = if (habilitado) JojoPaleta.BordeFuerte else JojoPaleta.Borde
                )
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (habilitado || marcado) JojoPaleta.TextoPrincipal else JojoPaleta.TextoSecundario
                )
                if (subtitulo != null && (!habilitado || !marcado)) {
                    Text(text = subtitulo, fontSize = 12.sp, color = JojoPaleta.TextoSecundario)
                }
            }
        }
    }
}

@Composable
private fun TarjetaOpcionRadio(
    titulo: String,
    seleccionado: Boolean,
    habilitado: Boolean,
    subtitulo: String?,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (seleccionado) JojoPaleta.AvisoFondo else JojoPaleta.Tarjeta,
        border = BorderStroke(1.dp, if (seleccionado) JojoPaleta.AvisoFondo else JojoPaleta.Borde),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = habilitado, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = seleccionado,
                onClick = null,
                enabled = habilitado,
                colors = RadioButtonDefaults.colors(selectedColor = JojoPaleta.Naranja)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (habilitado) JojoPaleta.TextoPrincipal else JojoPaleta.TextoSecundario
                )
                if (subtitulo != null) {
                    Text(text = subtitulo, fontSize = 12.sp, color = JojoPaleta.TextoSecundario)
                }
            }
        }
    }
}