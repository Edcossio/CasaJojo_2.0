package com.example.jojoaplicacion.domain.validation

import com.example.jojoaplicacion.model.Menu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadoresTest {

    // ---------- ArmadoValidator ----------
    @Test
    fun `armado valido cuando cumple exactamente la composicion`() {
        val menu = Menu(idMenu = 1, nombre = "Clásico", precio = 4600, minAgregados = 1, maxAgregados = 2, incluyeEnsalada = true, incluyePostre = false)

        val esValido = ArmadoValidator.esComposicionValida(
            menu = menu, proteinas = 1, agregados = 2, ensaladas = 1, postres = 0, bebidas = 0
        )
        assertTrue(esValido)
    }

    @Test
    fun `armado invalido si excede el maximo de agregados`() {
        val menu = Menu(nombre = "Test", precio = 1000, minAgregados = 1, maxAgregados = 2)

        val esValido = ArmadoValidator.esComposicionValida(
            menu = menu, proteinas = 1, agregados = 3, ensaladas = 1, postres = 0, bebidas = 0
        )
        assertFalse(esValido)
    }

    @Test
    fun `armado invalido si falta la ensalada requerida`() {
        val menu = Menu(nombre = "Test", precio = 1000, minAgregados = 1, maxAgregados = 2, incluyeEnsalada = true)

        val esValido = ArmadoValidator.esComposicionValida(
            menu = menu, proteinas = 1, agregados = 1, ensaladas = 0, postres = 0, bebidas = 0
        )
        assertFalse(esValido)
    }

    // ---------- MenuValidator ----------
    @Test
    fun `nombre de menu es invalido si esta en blanco o es muy corto`() {
        assertEquals("Ingresa el nombre del menú", MenuValidator.validarNombre(""))
        assertEquals("El nombre es demasiado corto", MenuValidator.validarNombre("A"))
        assertNull(MenuValidator.validarNombre("Menú Premium"))
    }

    @Test
    fun `precio de menu es invalido si es cero o negativo`() {
        assertEquals("El precio debe ser mayor a $0", MenuValidator.validarPrecio("0"))
        assertEquals("El precio debe ser mayor a $0", MenuValidator.validarPrecio("-500"))
        assertNull(MenuValidator.validarPrecio("4800"))
    }

    // ---------- CheckoutValidator ----------
    @Test
    fun `telefono valido acepta formatos chilenos correctos`() {
        assertNull(CheckoutValidator.validarTelefono("+56912345678"))
        assertNull(CheckoutValidator.validarTelefono("912345678"))
    }

    @Test
    fun `telefono invalido rechaza letras o largos incorrectos`() {
        assertEquals("Formato inválido. Ej: +56 9 1234 5678", CheckoutValidator.validarTelefono("12345"))
        assertEquals("Formato inválido. Ej: +56 9 1234 5678", CheckoutValidator.validarTelefono("+5691234567a"))
    }
}