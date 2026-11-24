package com.example.jojoaplicacion.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.jojoaplicacion.ui.components.BotonPrincipal
import com.example.jojoaplicacion.ui.components.BotonSecundario
import com.example.jojoaplicacion.ui.components.CampoFormulario
import com.example.jojoaplicacion.ui.components.EncabezadoPantalla
import com.example.jojoaplicacion.ui.components.ErrorTexto
import com.example.jojoaplicacion.ui.components.JojoPaleta
import com.example.jojoaplicacion.ui.components.coloresCampoJojo
import com.example.jojoaplicacion.viewmodel.OperadorViewModel

@Composable
fun OperadorLoginScreen(
    viewModel: OperadorViewModel,
    onLoginExitoso: () -> Unit,
    onVolver: () -> Unit
) {
    val s by viewModel.login.collectAsState()
    val sesion by viewModel.sesionActiva.collectAsState()

    LaunchedEffect(sesion) { if (sesion) onLoginExitoso() }

    Scaffold(
        containerColor = JojoPaleta.Fondo,
        modifier = Modifier.imePadding(),
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonPrincipal(texto = "Ingresar al panel", onClick = viewModel::ingresar, cargando = s.cargando)
                BotonSecundario(texto = "Volver", onClick = onVolver)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            EncabezadoPantalla(titulo = "Caja y cocina", subtitulo = "Acceso separado del cliente")

            Card(
                colors = CardDefaults.cardColors(containerColor = JojoPaleta.TealFondo),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, JojoPaleta.Teal.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Acceso de demostración · datos ficticios. Usuario: demo · Clave: jojo-demo.",
                    color = JojoPaleta.Teal,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }

            CampoFormulario(
                valor = s.usuario,
                onCambio = viewModel::cambiarUsuario,
                etiqueta = "Usuario",
                iconoInicial = Icons.Default.Person,
                error = s.errorUsuario
            )

            OutlinedTextField(
                value = s.clave,
                onValueChange = viewModel::cambiarClave,
                label = { Text("Clave") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = JojoPaleta.TextoSecundario) },
                trailingIcon = {
                    TextButton(onClick = viewModel::alternarMostrarClave) {
                        Text(if (s.mostrarClave) "Ocultar" else "Mostrar", color = JojoPaleta.Naranja)
                    }
                },
                visualTransformation = if (s.mostrarClave) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { viewModel.ingresar() }),
                isError = s.errorClave != null,
                singleLine = true,
                supportingText = {
                    AnimatedVisibility(visible = s.errorClave != null) {
                        Text("⚠ ${s.errorClave.orEmpty()}", color = MaterialTheme.colorScheme.error)
                    }
                },
                colors = coloresCampoJojo(),
                modifier = Modifier.fillMaxWidth()
            )

            ErrorTexto(s.errorGeneral)
            Spacer(Modifier.height(8.dp))
        }
    }
}