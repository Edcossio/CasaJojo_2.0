package com.example.jojoaplicacion.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.jojoaplicacion.ui.components.JojoPaleta
import com.example.jojoaplicacion.ui.screens.*
import com.example.jojoaplicacion.viewmodel.*
import com.example.jojoaplicacion.ui.welcome.WelcomeScreen
private const val RUTA_PEDIDOS = "operador/pedidos"
private const val RUTA_STOCK = "operador/stock"
private const val RUTA_COCINA = "operador/cocina"
private const val RUTA_LOGIN = "login_operador"

private const val RUTA_WELCOME = "welcome"
private fun NavHostController.irATabOperador(ruta: String) {
    navigate(ruta) {
        popUpTo(RUTA_PEDIDOS) { inclusive = false }
        launchSingleTop = true
    }
}

/** Si la sesión de operador no está activa, redirige al login */
@Composable
private fun GuardiaOperador(
    sesionActiva: Boolean,
    navController: NavHostController,
    ruta: String,
    contenido: @Composable () -> Unit
) {
    if (sesionActiva) {
        contenido()
    } else {
        LaunchedEffect(Unit) {
            if (navController.currentDestination?.route == ruta) {
                navController.navigate(RUTA_LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true } // login queda como única entrada
                    launchSingleTop = true
                }
            }
        }
    }
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    menuViewModel: MenuViewModel,
    cartViewModel: CartViewModel,
    armaMenuViewModel: ArmaMenuViewModel,
    checkoutViewModel: CheckoutViewModel,
    ticketViewModel: TicketViewModel,
    operadorViewModel: OperadorViewModel,
    pedidoAbrir: Long?,
    onPedidoAbierto: () -> Unit,
    inicioViewModel: InicioViewModel
) {
    val sesionActiva by operadorViewModel.sesionActiva.collectAsState()
    val destino by inicioViewModel.destino.collectAsState()

<<<<<<< HEAD
=======
    val inicio = destino
    if (inicio == null) { // leyendo DataStore (milisegundos): pantalla del color de la app
        Box(Modifier.fillMaxSize().background(JojoPaleta.Fondo))
        return
    }

>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
    // Toque en una notificacion abre el pedido.
    LaunchedEffect(pedidoAbrir) {
        if (pedidoAbrir != null) {
            navController.navigate("ticket/$pedidoAbrir") { launchSingleTop = true }
            onPedidoAbierto()
        }
        val startDestination = when (inicio) {
            DestinoInicial.WELCOME -> RUTA_WELCOME
            DestinoInicial.CLIENTE -> "home"
            DestinoInicial.OPERADOR_PEDIDOS -> RUTA_PEDIDOS
            DestinoInicial.OPERADOR_LOGIN -> RUTA_LOGIN
        }
    }

    val startDestination = RUTA_WELCOME
    NavHost(navController = navController, startDestination = startDestination) {
        composable(RUTA_WELCOME) {
            WelcomeScreen(
                onNavegarCliente = {
                    inicioViewModel.elegirCliente()
                    navController.navigate("home") { popUpTo(RUTA_WELCOME) { inclusive = true } }
                },
                onNavegarOperador = { navController.navigate(RUTA_LOGIN) }
            )
        }

        composable("home") {
            HomeScreen(
                viewModel = menuViewModel,
                cartViewModel = cartViewModel,
                ticketViewModel = ticketViewModel,
                onIrAArmarMenu = { id -> navController.navigate("arma_menu/$id") },
                onIrACheckout = { navController.navigate("checkout") },
                onIrAHistorial = { navController.navigate("historial") { launchSingleTop = true } },
                onIrAPedido = { id -> navController.navigate("ticket/$id") },
                onIrAPersonal = { navController.navigate(RUTA_LOGIN) { launchSingleTop = true } }

            )
        }

        composable(
            route = "arma_menu/{idProteina}",
            arguments = listOf(navArgument("idProteina") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("idProteina") ?: 0L
            ArmaTuMenuScreen(
                viewModel = armaMenuViewModel,
                idProteina = id,
                onAgregado = { linea ->
                    cartViewModel.agregar(linea)
                    navController.popBackStack()
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable("checkout") {
            CheckoutScreen(
                viewModel = checkoutViewModel,
                cartViewModel = cartViewModel,
                onPedidoCreado = { id ->
                    navController.navigate("ticket/$id") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = "ticket/{idComanda}",
            arguments = listOf(navArgument("idComanda") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("idComanda") ?: 0L
            TicketScreen(
                idComanda = id,
                viewModel = ticketViewModel,
                onVolver = { navController.popBackStack() },
                onVerHistorial = { navController.navigate("historial") { launchSingleTop = true } },
                onVolverAHome = {
                    navController.navigate("home") { popUpTo("home") { inclusive = true } }
                }
            )
        }

        composable("historial") {
            HistorialScreen(
                viewModel = ticketViewModel,
                onAbrirTicket = { id -> navController.navigate("ticket/$id") },
                onIrAMenu = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ---------- Operador ----------
        composable(RUTA_LOGIN) {
            OperadorLoginScreen(
                viewModel = operadorViewModel,
                onLoginExitoso = {
                    navController.navigate(RUTA_PEDIDOS) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onVolver = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else { // arrancó directo en login (sesión expirada): vuelve a elegir rol
                        inicioViewModel.olvidarModo()
                        navController.navigate(RUTA_WELCOME) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(RUTA_PEDIDOS) {
            GuardiaOperador(sesionActiva, navController, RUTA_PEDIDOS) {
                OperadorPedidosScreen(
                    viewModel = operadorViewModel,
                    onIrAStock = { navController.irATabOperador(RUTA_STOCK) },
                    onIrACocina = { navController.irATabOperador(RUTA_COCINA) },
                    onSalir = {
                        navController.navigate(RUTA_WELCOME) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                        operadorViewModel.salir()
                    }
                )
            }
        }

        composable(RUTA_STOCK) {
            GuardiaOperador(sesionActiva, navController, RUTA_STOCK) {
                OperadorStockScreen(
                    viewModel = operadorViewModel,
                    onIrAPedidos = { navController.irATabOperador(RUTA_PEDIDOS) },
                    onIrACocina = { navController.irATabOperador(RUTA_COCINA) }
                )
            }
        }

        composable(RUTA_COCINA) {
            GuardiaOperador(sesionActiva, navController, RUTA_COCINA) {
                CocinaScreen(
                    viewModel = operadorViewModel,
                    onSalir = { navController.irATabOperador(RUTA_PEDIDOS) }
                )
            }
        }
    }
}