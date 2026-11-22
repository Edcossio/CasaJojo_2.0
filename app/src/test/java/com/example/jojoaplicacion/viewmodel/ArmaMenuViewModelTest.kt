package com.example.jojoaplicacion.viewmodel

import com.example.jojoaplicacion.data.repository.MenuRepository
import com.example.jojoaplicacion.data.repository.TipoMenuRepository
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.utils.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArmaMenuViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `arma menu respeta maximos de agregados y construye linea de carrito`() = runTest {
        val menuRepo = mockk<MenuRepository>()
        val tipoMenuRepo = mockk<TipoMenuRepository>()

        val menu = Menu(1L, "Menú 1", 4600, disponible = true, minAgregados = 1, maxAgregados = 2, incluyeEnsalada = true)
        val prot = Producto(1L, "Cerdo mongoliano", CategoriaProducto.PROTEINA, 3000, true, menuId = 1L)
        val ag1 = Producto(10L, "Arroz", CategoriaProducto.AGREGADO, 1500, true)
        val ag2 = Producto(11L, "Puré", CategoriaProducto.AGREGADO, 1500, true)
        val ag3 = Producto(12L, "Fideos", CategoriaProducto.AGREGADO, 1500, true)
        val ens = Producto(20L, "Mix", CategoriaProducto.ENSALADA, 1500, true)

        every { menuRepo.observarCatalogo() } returns flowOf(listOf(prot, ag1, ag2, ag3, ens))
        every { tipoMenuRepo.observarMenus() } returns flowOf(listOf(menu))

        val vm = ArmaMenuViewModel(menuRepo, tipoMenuRepo)
        vm.iniciar(1L)
        advanceUntilIdle()

        // No válido antes de elegir
        assertFalse(vm.estado.value.esValido)
        assertNull(vm.construirLinea())

        // Límite máximo 2 agregados: el 3ro no debe entrar
        vm.alternarAgregado(10L)
        vm.alternarAgregado(11L)
        vm.alternarAgregado(12L)
        assertEquals(2, vm.estado.value.agregadosSeleccionados.size)

        // Seleccionar ensalada obligatoria
        vm.seleccionarEnsalada(20L)
        vm.cambiarObservaciones("Sin cilantro")
        assertTrue(vm.estado.value.esValido)

        val linea = vm.construirLinea()
        assertNotNull(linea)
        assertEquals(4600, linea!!.item.precioUnitario)
        assertEquals("Sin cilantro", linea.observaciones)
    }
}