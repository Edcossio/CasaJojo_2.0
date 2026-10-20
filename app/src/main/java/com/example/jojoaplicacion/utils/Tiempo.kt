package com.example.jojoaplicacion.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Minutos que faltan para la hora de retiro "HH:mm" de hoy (negativo = atrasado). */
fun minutosParaRetiro(horaRetiro: String, ahora: Calendar = Calendar.getInstance()): Int? {
    val partes = horaRetiro.split(":")
    val h = partes.getOrNull(0)?.toIntOrNull() ?: return null
    val m = partes.getOrNull(1)?.toIntOrNull() ?: return null
    val objetivo = (ahora.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, h)
        set(Calendar.MINUTE, m)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return ((objetivo.timeInMillis - ahora.timeInMillis) / 60_000L).toInt()
}

fun etiquetaRetiro(minutos: Int?): String = when {
    minutos == null -> ""
    minutos < 0 -> "atrasado ${-minutos} min"
    minutos == 0 -> "ahora"
    minutos < 60 -> "en $minutos min"
    else -> "en ${minutos / 60} h ${minutos % 60} min"
}

fun Long.comoFecha(): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-CL")).format(java.util.Date(this))