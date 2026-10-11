package com.example.jojoaplicacion.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.jojoaplicacion.ui.screens.*
import com.example.jojoaplicacion.viewmodel.*

private const val RUTA_PEDIDOS = "operador/pedidos"
private const val RUTA_STOCK = "operador/stock"
private const val RUTA_COCINA = "operador/cocina"
private const val RUTA_LOGIN = "login_operador"

private fun NavHostController.irATabOperador(ruta: String) {
    navigate(ruta) {
        popUpTo(RUTA_PEDIDOS) { inclusive = false }
        launchSingleTop = true
    }
}

/** Si la sesión de operador no está activa, redirige al login (sin pelear con una salida voluntaria). */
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
                    popUpTo("home") { inclusive = false }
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
    onPedidoAbierto: () -> Unit
) {
    val sesionActiva by operadorViewModel.sesionActiva.collectAsState()

    // Toque en una notificación: abre el ticket del pedido.
    LaunchedEffect(pedidoAbrir) {
        if (pedidoAbrir != null) {
            navController.navigate("ticket/$pedidoAbrir") { launchSingleTop = true }
            onPedidoAbierto()
        }
    }

    NavHost(navController = navController, startDestination = "home") {

        composable("home") {
            HomeScreen(
                viewModel = menuViewModel,
                cartViewModel = cartViewModel,
                ticketViewModel = ticketViewModel,
                onIrAArmarMenu = { id -> navController.navigate("arma_menu/$id") },
                onIrACheckout = { navController.navigate("checkout") },
                onIrAHistorial = { navController.navigate("historial") { launchSingleTop = true } },
                onIrAPedido = { id -> navController.navigate("ticket/$id") },
                onIrALoginOperador = { navController.navigate(RUTA_LOGIN) { launchSingleTop = true } }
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
                        popUpTo(RUTA_LOGIN) { inclusive = true }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(RUTA_PEDIDOS) {
            GuardiaOperador(sesionActiva, navController, RUTA_PEDIDOS) {
                OperadorPedidosScreen(
                    viewModel = operadorViewModel,
                    onIrAStock = { navController.irATabOperador(RUTA_STOCK) },
                    onIrACocina = { navController.irATabOperador(RUTA_COCINA) },
                    onSalir = {
                        operadorViewModel.salir()
                        navController.navigate("home") { popUpTo("home") { inclusive = true } }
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