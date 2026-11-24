package com.example.jojoaplicacion.utils

import com.example.jojoaplicacion.model.EstadoPago
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.MetodoPago
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeChile: Locale = Locale.forLanguageTag("es-CL")

fun Int.comoPesos(): String = "$" + NumberFormat.getIntegerInstance(localeChile).format(this)

fun Long.comoFechaHora(): String = SimpleDateFormat("dd/MM HH:mm", localeChile).format(Date(this))

fun EstadoPedido.etiqueta(): String = when (this) {
    EstadoPedido.RECIBIDO -> "Recibido"
    EstadoPedido.EN_PREPARACION -> "En preparación"
    EstadoPedido.LISTO -> "Listo para retiro"
    EstadoPedido.RETIRADO -> "Retirado"
}

fun EstadoPago.etiqueta(): String = when (this) {
    EstadoPago.PENDIENTE -> "Pendiente"
    EstadoPago.PAGADO -> "Pagado"
}

fun MetodoPago.etiqueta(): String = when (this) {
    MetodoPago.EFECTIVO -> "Efectivo al retiro"
    MetodoPago.TRANSFERENCIA -> "Transferencia bancaria"
}