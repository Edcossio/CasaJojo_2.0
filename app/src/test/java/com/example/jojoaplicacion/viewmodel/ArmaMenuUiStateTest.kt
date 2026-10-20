package com.example.jojoaplicacion.viewmodel

import com.example.jojoaplicacion.model.Menu
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArmaMenuUiStateTest {

    @Test
    fun `estado es invalido si no se seleccionan los agregados minimos`() {
        val menu = Menu(nombre = "Test", precio = 1000, minAgregados = 1, maxAgregados = 2, incluyeEnsalada = false)

        val estado = ArmaMenuUiState(
            menu = menu,
            agregadosSeleccionados = emptySet(), // 0 agregados
            ensaladaSeleccionada = null
        )

        assertFalse(estado.esValido)
    }

    @Test
    fun `estado es valido si cumple con el minimo de agregados y no pide ensalada`() {
        val menu = Menu(nombre = "Test", precio = 1000, minAgregados = 1, maxAgregados = 2, incluyeEnsalada = false)

        val estado = ArmaMenuUiState(
            menu = menu,
            agregadosSeleccionados = setOf(10L), // 1 agregado
            ensaladaSeleccionada = null
        )

        assertTrue(estado.esValido)
    }

    @Test
    fun `el boton de agregar mas se bloquea al llegar al maximo`() {
        val menu = Menu(nombre = "Test", precio = 1000, minAgregados = 1, maxAgregados = 2, incluyeEnsalada = false)

        val estado = ArmaMenuUiState(
            menu = menu,
            agregadosSeleccionados = setOf(10L, 11L) // 2 agregados (el max)
        )

        assertFalse(estado.puedeAgregarMas)
    }
}