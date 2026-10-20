package com.example.jojoaplicacion.ui.components

import android.app.TimePickerDialog
import android.content.Context
import java.util.Calendar
import java.util.Locale

/** Recurso nativo #1: selector de hora de Android. Entrega "HH:mm". */
fun mostrarSelectorHora(context: Context, horaInicial: String, onHoraSeleccionada: (String) -> Unit) {
    val partes = horaInicial.split(":")
    val ahora = Calendar.getInstance()
    val hora = partes.getOrNull(0)?.toIntOrNull() ?: ahora.get(Calendar.HOUR_OF_DAY)
    val minuto = partes.getOrNull(1)?.toIntOrNull() ?: ahora.get(Calendar.MINUTE)

    TimePickerDialog(
        context,
        { _, h, m -> onHoraSeleccionada(String.format(Locale.US, "%02d:%02d", h, m)) },
        hora,
        minuto,
        true
    ).show()
}