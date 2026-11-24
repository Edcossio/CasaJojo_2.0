package com.example.jojoaplicacion.utils

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.jojoaplicacion.MainActivity
import com.example.jojoaplicacion.R
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.EstadoPedido

/** Recurso nativo #2: notificaciones locales con NotificationManager. */
class NotificationHelper(private val context: Context) {

    init {
        crearCanal()
    }

    private fun crearCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL_ID, "Estado de tus pedidos", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Avisos cuando tu pedido cambia de estado"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    fun descartar(idComanda: Long) {
        NotificationManagerCompat.from(context).cancel(idComanda.toInt())
    }

    @SuppressLint("MissingPermission") // se valida con areNotificationsEnabled() antes de notificar
    fun avisarCambioDeEstado(comanda: Comanda) {
        val (titulo, texto) = when (comanda.estadoPedido) {
            EstadoPedido.EN_PREPARACION ->
                "Tu pedido #${comanda.idComanda} está en preparación" to
                        "Ya lo estamos cocinando. Retiro a las ${comanda.horaRetiro}."
            EstadoPedido.LISTO ->
                "¡Tu pedido #${comanda.idComanda} está listo!" to "Pasa a retirarlo al local."
            EstadoPedido.RECIBIDO, EstadoPedido.RETIRADO -> return
        }
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return // sin permiso o canal apagado: la app sigue funcionando

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_PEDIDO_ID, comanda.idComanda)
        }
        val pendiente = PendingIntent.getActivity(
            context,
            comanda.idComanda.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setColor(0xFFFF6D00.toInt())
            .setContentIntent(pendiente)
            .setAutoCancel(true)
            .build()
        try {
            manager.notify(comanda.idComanda.toInt(), notificacion) // mismo id: reemplaza el aviso anterior
        } catch (_: SecurityException) {
        }
    }

    companion object {
        const val CANAL_ID = "estado_pedidos"
        const val EXTRA_PEDIDO_ID = "pedido_id"
    }
}