package com.example.jojoaplicacion.domain.validation

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadoresTest {

    @Test
    fun agregados_exigeEntreUnoYDos() {
        assertNotNull(ArmadoValidator.validarAgregados(0))
        assertNull(ArmadoValidator.validarAgregados(1))
        assertNull(ArmadoValidator.validarAgregados(2))
        assertNotNull(ArmadoValidator.validarAgregados(3))
    }

    @Test
    fun telefono_aceptaFormatosChilenos() {
        listOf("+56 9 1234 5678", "912345678", "56912345678").forEach {
            assertNull(it, CheckoutValidator.validarTelefono(it))
        }
        listOf("", "12345", "+56 8 1234 5678").forEach {
            assertNotNull(it, CheckoutValidator.validarTelefono(it))
        }
    }

    @Test
    fun hora_esObligatoria() {
        assertNotNull(CheckoutValidator.validarHora(""))
        assertNull(CheckoutValidator.validarHora("13:30"))
    }
}