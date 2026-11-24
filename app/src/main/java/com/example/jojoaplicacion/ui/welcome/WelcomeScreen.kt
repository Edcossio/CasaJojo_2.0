package com.example.jojoaplicacion.ui.welcome

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jojoaplicacion.ui.components.BotonPrincipal
import com.example.jojoaplicacion.ui.components.BotonSecundario
import com.example.jojoaplicacion.ui.components.JojoPaleta

@Composable
fun WelcomeScreen(
    onNavegarCliente: () -> Unit,
    onNavegarOperador: () -> Unit
) {
    Scaffold(containerColor = JojoPaleta.Fondo) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "LA CASA JOJO",
                color = JojoPaleta.Naranja,
                style = MaterialTheme.typography.titleMedium,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "¿Cómo deseas ingresar?",
                color = JojoPaleta.TextoPrincipal,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(48.dp))

            BotonPrincipal(
                texto = "Ingresar como Cliente",
                onClick = onNavegarCliente
            )

            Spacer(modifier = Modifier.height(16.dp))

            BotonSecundario(
                texto = "Acceso de Personal",
                onClick = onNavegarOperador
            )
        }
    }
}