package com.example.jojoaplicacion.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

private fun abrirAjustesDeAvisos(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
    }
    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

/** Permiso POST_NOTIFICATIONS (Android 13+) pedido solo cuando el usuario lo necesita. */
@Composable
fun TarjetaAvisos() {
    val context = LocalContext.current
    var activados by remember { mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled()) }
    var denegado by remember { mutableStateOf(false) }

    val lanzador = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        activados = NotificationManagerCompat.from(context).areNotificationsEnabled()
        denegado = !activados
    }

    // Al volver desde Ajustes se vuelve a leer el estado.
    val owner = context as? LifecycleOwner
    DisposableEffect(owner) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                activados = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        owner?.lifecycle?.addObserver(observador)
        onDispose { owner?.lifecycle?.removeObserver(observador) }
    }

    if (activados) {
        ChipEstado(
            texto = "🔔 Avisos de estado activados",
            colorTexto = JojoPaleta.Ok,
            colorFondo = JojoPaleta.OkFondo
        )
        return
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = JojoPaleta.Tarjeta),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, JojoPaleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "🔔 Entérate cuando esté listo",
                color = JojoPaleta.TextoPrincipal,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (denegado) "Los avisos están desactivados. Puedes activarlos desde Ajustes."
                else "Te avisamos cuando tu pedido pase a preparación y cuando puedas retirarlo.",
                color = JojoPaleta.TextoSecundario,
                fontSize = 13.sp
            )
            if (denegado || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                BotonPrincipal(
                    texto = "Abrir ajustes de avisos",
                    onClick = { abrirAjustesDeAvisos(context) }
                )
            } else {
                BotonPrincipal(
                    texto = "Activar avisos",
                    onClick = { lanzador.launch(Manifest.permission.POST_NOTIFICATIONS) }
                )
            }
        }
    }
}