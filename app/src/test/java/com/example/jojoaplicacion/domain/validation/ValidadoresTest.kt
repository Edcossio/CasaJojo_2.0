package com.example.jojoaplicacion.domain.validation

import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Menu
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadoresTest {

    // --- 1. CheckoutValidator ---
    @Test
    fun `checkout valido con datos chilenos correctos`() {
        assertNull(CheckoutValidator.validarNombre("Eduardo Cossio"))
        assertNull(CheckoutValidator.validarTelefono("+56 9 1234 5678"))
        assertNull(CheckoutValidator.validarHora("13:30"))
    }

    @Test
    fun `checkout invalido con nombre corto, telefono mal formateado o sin hora`() {
        assertNotNull(CheckoutValidator.validarNombre("E"))
        assertNotNull(CheckoutValidator.validarTelefono("12345"))
        assertNotNull(CheckoutValidator.validarHora(""))
    }

    // --- 2. ArmadoValidator ---
    @Test
    fun `armado menu valido cuando cumple composicion exacta`() {
        val menu = Menu(
            idMenu = 1L,
            nombre = "Menú Clásico",
            precio = 4600,
            minAgregados = 1,
            maxAgregados = 2,
            incluyeEnsalada = true,
            incluyePostre = false,
            incluyeBebida = false
        )

        val valido = ArmadoValidator.esComposicionValida(
            menu = menu,
            proteinas = 1,
            agregados = 2,
            ensaladas = 1,
            postres = 0,
            bebidas = 0
        )
        assertTrue(valido)
    }

    @Test
    fun `armado menu invalido cuando falta ensalada obligatoria`() {
        val menu = Menu(nombre = "Menú Clásico", precio = 4600, incluyeEnsalada = true)
        assertNotNull(ArmadoValidator.validarEnsalada(null))
        assertFalse(ArmadoValidator.esComposicionValida(menu, 1, 1, 0, 0, 0))
    }

    // --- 3. MenuValidator ---
    @Test
    fun `menu validator detecta precio cero, nombre corto y agregados invertidos`() {
        assertNotNull(MenuValidator.validarNombre("A"))
        assertNotNull(MenuValidator.validarPrecio("0"))
        assertNotNull(MenuValidator.validarAgregados(min = 3, max = 1))
    }

    @Test
    fun `menu validator aprueba datos correctos`() {
        assertNull(MenuValidator.validarNombre("Menú Ejecutivo"))
        assertNull(MenuValidator.validarPrecio("5200"))
        assertNull(MenuValidator.validarAgregados(min = 1, max = 2))
    }

    // --- 4. ProductoValidator ---
    @Test
    fun `producto validator aprueba datos validos y detecta incluidos en menu`() {
        assertNull(ProductoValidator.validarNombre("Cerdo mongoliano"))
        assertNull(ProductoValidator.validarPrecio("3000"))
        assertTrue(ProductoValidator.esIncluidoEnMenu(CategoriaProducto.AGREGADO))
        assertFalse(ProductoValidator.esIncluidoEnMenu(CategoriaProducto.POSTRE))
    }

    @Test
    fun `producto validator falla con precio no numerico`() {
        assertNotNull(ProductoValidator.validarNombre(""))
        assertNotNull(ProductoValidator.validarPrecio("abc"))
    }
}