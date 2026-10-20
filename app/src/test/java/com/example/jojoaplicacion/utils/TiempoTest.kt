package com.example.jojoaplicacion.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class TiempoTest {

    @Test
    fun `calcula correctamente los minutos para el retiro en el futuro`() {
        val ahora = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0) // <--- AGREGAR ESTO
        }

        val minutos = minutosParaRetiro("13:30", ahora)
        assertEquals(90, minutos)
    }

    @Test
    fun `calcula correctamente los minutos negativos si esta atrasado`() {
        val ahora = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 14)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0) // <--- AGREGAR ESTO
        }

        val minutos = minutosParaRetiro("13:00", ahora)
        assertEquals(-60, minutos)
    }

    @Test
    fun `maneja correctamente un formato de hora invalido`() {
        val ahora = Calendar.getInstance()
        assertNull(minutosParaRetiro("HORA_INVALIDA", ahora))
        assertNull(minutosParaRetiro("", ahora))
    }

    @Test
    fun `genera la etiqueta de retiro correctamente`() {
        assertEquals("atrasado 15 min", etiquetaRetiro(-15))
        assertEquals("ahora", etiquetaRetiro(0))
        assertEquals("en 30 min", etiquetaRetiro(30))
        assertEquals("en 1 h 15 min", etiquetaRetiro(75))
    }
}