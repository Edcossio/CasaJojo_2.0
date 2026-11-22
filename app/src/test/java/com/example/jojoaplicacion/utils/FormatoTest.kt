package com.example.jojoaplicacion.utils

import org.junit.Assert.assertTrue
import org.junit.Test

class FormatoTest {

    @Test
    fun `comoPesos formatea correctamente montos en pesos chilenos`() {
        val cero = 0.comoPesos()
        val milQuinientos = 1500.comoPesos()
        val promo = 15990.comoPesos()

        assertTrue(cero.startsWith("$") && cero.contains("0"))
        assertTrue(milQuinientos.startsWith("$") && milQuinientos.contains("1") && milQuinientos.contains("500"))
        assertTrue(promo.startsWith("$") && promo.contains("15") && promo.contains("990"))
    }
}