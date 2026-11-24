package com.example.jojoaplicacion

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.example.jojoaplicacion.ui.navigation.AppNavGraph
import com.example.jojoaplicacion.ui.theme.CasaJojoTheme
import com.example.jojoaplicacion.utils.NotificationHelper
import com.example.jojoaplicacion.viewmodel.ArmaMenuViewModel
import com.example.jojoaplicacion.viewmodel.CartViewModel
import com.example.jojoaplicacion.viewmodel.CheckoutViewModel
import com.example.jojoaplicacion.viewmodel.InicioViewModel
import com.example.jojoaplicacion.viewmodel.JojoViewModelFactory
import com.example.jojoaplicacion.viewmodel.MenuViewModel
import com.example.jojoaplicacion.viewmodel.OperadorViewModel
import com.example.jojoaplicacion.viewmodel.TicketViewModel

class MainActivity : ComponentActivity() {

    private val factory by lazy {
        JojoViewModelFactory((application as JojoApplication).container)
    }

    private val menuViewModel: MenuViewModel by viewModels { factory }
    private val cartViewModel: CartViewModel by viewModels { factory }
    private val armaMenuViewModel: ArmaMenuViewModel by viewModels { factory }
    private val checkoutViewModel: CheckoutViewModel by viewModels { factory }
    private val ticketViewModel: TicketViewModel by viewModels { factory }
    private val operadorViewModel: OperadorViewModel by viewModels { factory }

    private val inicioViewModel: InicioViewModel by viewModels { factory }
    private var pedidoAbrir by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        // Solo en arranque limpio: tras una rotación no hay que reabrir el ticket.
        if (savedInstanceState == null) pedidoAbrir = idPedidoDe(intent)

        setContent {
            CasaJojoTheme {
                val navController = rememberNavController()
                AppNavGraph(
                    navController = navController,
                    inicioViewModel = inicioViewModel,
                    menuViewModel = menuViewModel,
                    cartViewModel = cartViewModel,
                    armaMenuViewModel = armaMenuViewModel,
                    checkoutViewModel = checkoutViewModel,
                    ticketViewModel = ticketViewModel,
                    operadorViewModel = operadorViewModel,
                    pedidoAbrir = pedidoAbrir,
                    onPedidoAbierto = { pedidoAbrir = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pedidoAbrir = idPedidoDe(intent)
    }

    private fun idPedidoDe(intent: Intent?): Long? {
        val id = intent?.getLongExtra(NotificationHelper.EXTRA_PEDIDO_ID, -1L) ?: -1L
        intent?.removeExtra(NotificationHelper.EXTRA_PEDIDO_ID)
        return id.takeIf { it > 0 }
    }
}