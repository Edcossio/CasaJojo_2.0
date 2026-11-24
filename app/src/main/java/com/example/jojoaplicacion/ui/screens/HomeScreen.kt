package com.example.jojoaplicacion.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.ui.components.*
import com.example.jojoaplicacion.utils.comoPesos
import com.example.jojoaplicacion.viewmodel.CartViewModel
import com.example.jojoaplicacion.viewmodel.MenuUiState
import com.example.jojoaplicacion.viewmodel.MenuViewModel
import com.example.jojoaplicacion.viewmodel.TicketViewModel
import kotlinx.coroutines.launch
import com.example.jojoaplicacion.model.Menu

@Composable
fun HomeScreen(
    viewModel: MenuViewModel,
    cartViewModel: CartViewModel,
    ticketViewModel: TicketViewModel,
    onIrAArmarMenu: (Long) -> Unit,
    onIrACheckout: () -> Unit,
    onIrAHistorial: () -> Unit,
    onIrAPedido: (Long) -> Unit,
    onIrAPersonal: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lineas by cartViewModel.lineas.collectAsState()
    val total by cartViewModel.total.collectAsState()
    val pedidoActivo by ticketViewModel.pedidoActivo.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) } // 0: Arma tu menú, 1: A la carta
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = JojoPaleta.Fondo,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                AnimatedVisibility(
                    visible = lineas.isNotEmpty(),
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut()
                ) {
                    Surface(
                        color = JojoPaleta.Fondo,
                        shadowElevation = 0.dp
                    ) {
                        BotonPrincipal(
                            texto = "Ver mi pedido (${lineas.size}) · ${total.comoPesos()}",
                            onClick = onIrACheckout,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                }
                NavegacionCliente(
                    seleccionado = 0,
                    onMenu = {},
                    onPedidos = onIrAHistorial
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val estado = uiState) {
                is MenuUiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = JojoPaleta.Naranja)
                }

                is MenuUiState.Error -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = estado.message,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }

                is MenuUiState.Success -> Crossfade(
                    targetState = tab,
                    label = "tabsMenu"
                ) { t ->
                    // FILTRO: Pestaña 0 = Solo Proteínas; Pestaña 1 = Todo lo demás
                    val visibles = estado.productos.filter { producto ->
                        if (t == 0) {
                            producto.categoria == CategoriaProducto.PROTEINA && producto.menuId != null
                        } else {
                            true
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 16.dp,
                            bottom = 24.dp
                        )
                    ) {
                        item {
                            // Cabecera
<<<<<<< HEAD
                            Text(
                                text = "LA CASA JOJO",
                                color = JojoPaleta.Naranja,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
=======
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LA CASA JOJO",
                                    color = JojoPaleta.Naranja,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                TextButton(onClick = onIrAPersonal, contentPadding = PaddingValues(0.dp)) {
                                    Text("Acceso de personal", color = JojoPaleta.TextoSecundario, fontSize = 12.sp)
                                }
                            }
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (t == 0) "Tu almuerzo, a tu gusto" else "A la carta",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = JojoPaleta.TextoPrincipal
                            )
                            Text(
                                text = if (t == 0) "Elige y retira · sin crear una cuenta" else "Postres, bebidas y acompañamientos individuales",
                                fontSize = 14.sp,
                                color = JojoPaleta.TextoSecundario
                            )

                            Spacer(Modifier.height(20.dp))

                            // Selector de pestañas
                            ToggleSegmentedControl(
                                selectedTab = t,
                                onTabSelected = { tab = it }
                            )

                            Spacer(Modifier.height(20.dp))

                            // Banner del pedido en curso (si existe)
                            if (pedidoActivo != null) {
                                pedidoActivo?.let { p ->
                                    BannerPedidoActivo(
                                        comanda = p,
                                        onClick = { onIrAPedido(p.idComanda) },
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                            }

                            // Subtitulo de sección
                            Text(
                                text = if (t == 0) "Menú del día" else "Catálogo individual",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = JojoPaleta.TextoPrincipal
                            )
                            Text(
                                text = if (t == 0) "Proteína + uno o dos agregados + ensalada" else "Todo el stock disponible para agregar por separado",
                                fontSize = 13.sp,
                                color = JojoPaleta.TextoSecundario
                            )
                            Spacer(Modifier.height(4.dp))
                        }

                        if (visibles.isEmpty()) {
                            item {
                                EstadoVacio(
                                    emoji = "🍽️",
                                    titulo = "No hay productos disponibles",
                                    subtitulo = "Revisa de nuevo en unos minutos."
                                )
                            }
                        } else {
                            val alTocar: (Producto) -> Unit = { producto ->
                                if (t == 0) {
                                    onIrAArmarMenu(producto.idProducto)
                                } else {
                                    cartViewModel.agregarIndividual(producto)
                                    scope.launch {
                                        snackbar.currentSnackbarData?.dismiss()
                                        snackbar.showSnackbar("${producto.nombre} agregado al pedido")
                                    }
                                }
                            }

                            if (t == 0) {
                                items(visibles, key = { it.idProducto }) { producto ->
                                    TarjetaPlato(
                                        producto = producto,
                                        menu = estado.menus.firstOrNull { it.idMenu == producto.menuId },
                                        esCarta = false,
                                        onClick = { alTocar(producto) }
                                    )
                                }
                            } else {
                                // A la carta
                                CategoriaProducto.entries.forEach { categoria ->
                                    val delGrupo = visibles.filter { it.categoria == categoria }
                                    if (delGrupo.isNotEmpty()) {
                                        item(key = "cat-${categoria.name}") {
                                            Text(
                                                text = tituloGrupoCarta(categoria),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = JojoPaleta.TextoPrincipal,
                                                modifier = Modifier.padding(top = 12.dp)
                                            )
                                        }
                                        items(delGrupo, key = { it.idProducto }) { producto ->
                                            TarjetaPlato(
                                                producto = producto,
                                                menu = null,
                                                esCarta = true,
                                                onClick = { alTocar(producto) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tituloGrupoCarta(c: CategoriaProducto): String = when (c) {
    CategoriaProducto.PROTEINA -> "Platos principales"
    CategoriaProducto.AGREGADO -> "Agregados"
    CategoriaProducto.ENSALADA -> "Ensaladas"
    CategoriaProducto.POSTRE -> "Postres"
    CategoriaProducto.BEBIDA -> "Bebidas"
}

@Composable
private fun TarjetaPlato(
    producto: Producto,
    menu: Menu?,
    esCarta: Boolean,
    onClick: () -> Unit
) {
    val forma = RoundedCornerShape(16.dp)
    val menuAplicado = if (esCarta) null else menu
    val disponible = producto.disponible && (menuAplicado?.disponible ?: true)
    val precio = menuAplicado?.precio ?: producto.precio
    val descripcion = if (menuAplicado != null) {
        "${menuAplicado.nombre} · ${menuAplicado.resumen()}"
    } else {
        "Precio individual"
    }
    val motivoAgotado = if (!producto.disponible) "Este producto se agotó por hoy" else "Este menú se agotó por hoy"

    Surface(
        shape = forma,
        color = JojoPaleta.Tarjeta,
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (disponible) 1f else 0.6f)
            .clip(forma)
            .clickable(enabled = disponible, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = producto.nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (disponible) JojoPaleta.TextoPrincipal else JojoPaleta.TextoSecundario
            )
            Spacer(Modifier.height(2.dp))
            Text(text = descripcion, fontSize = 13.sp, color = JojoPaleta.TextoSecundario)
            Spacer(Modifier.height(10.dp))

            if (disponible) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = JojoPaleta.VerdeTexto,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Disponible",
                        color = JojoPaleta.VerdeTexto,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = precio.comoPesos(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = JojoPaleta.Naranja
                )
            } else {
                Text(text = motivoAgotado, fontSize = 13.sp, color = JojoPaleta.TextoSecundario)
            }
        }
    }
}