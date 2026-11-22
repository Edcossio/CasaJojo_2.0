package com.example.jojoaplicacion.data

import androidx.room.withTransaction
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.local.dao.MenuDao
import com.example.jojoaplicacion.data.local.dao.ProductoDao
import com.example.jojoaplicacion.data.repository.MenuRepositoryRoom
import com.example.jojoaplicacion.data.repository.SesionRepository
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.network.CasaJojoApi
import com.example.jojoaplicacion.network.MenuResponseDto
import com.example.jojoaplicacion.network.ProductoResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.slot
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class MenuRepositoryTest {

    private lateinit var api: CasaJojoApi
    private lateinit var db: AppDatabase
    private lateinit var menuDao: MenuDao
    private lateinit var productoDao: ProductoDao
    private lateinit var sesion: SesionRepository
    private lateinit var repository: MenuRepositoryRoom

    @Before
    fun setup() {
        api = mockk()
        db = mockk(relaxed = true)
        menuDao = mockk(relaxed = true)
        productoDao = mockk(relaxed = true)
        sesion = mockk(relaxed = true)

        every { db.menuDao() } returns menuDao
        every { db.productoDao() } returns productoDao

        mockkStatic("androidx.room.RoomDatabaseKt")
        val lambdaSlot = slot<suspend () -> Any?>()
        coEvery { db.withTransaction(capture(lambdaSlot)) } coAnswers {
            lambdaSlot.captured.invoke()
        }

        repository = MenuRepositoryRoom(db = db, api = api, sesion = sesion)
    }

    @After
    fun tearDown() {
        unmockkStatic("androidx.room.RoomDatabaseKt")
    }

    @Test
    fun `sincronizar descarga menus y productos y los guarda en Room`() = runTest {
        val menusMock = listOf(
            MenuResponseDto(1L, "Menú 1", 4600, true, 1, 2, true, false, false)
        )
        val productosMock = listOf(
            ProductoResponseDto(10L, "Cerdo mongoliano", "PROTEINA", 3000, true, 1L)
        )

        coEvery { api.getMenus() } returns menusMock
        coEvery { api.getProductos() } returns productosMock

        val ok = repository.sincronizar()

        assertTrue(ok)
        coVerify(exactly = 1) { menuDao.insertarTodos(any()) }
        coVerify(exactly = 1) { productoDao.insertarTodos(any()) }
    }

    @Test
    fun `sincronizar retorna false si falla la red sin romper la app`() = runTest {
        coEvery { api.getMenus() } throws IOException("Sin conexión")

        val ok = repository.sincronizar()

        assertFalse(ok)
        coVerify(exactly = 0) { menuDao.insertarTodos(any()) }
    }

    @Test
    fun `agregarProducto crea producto en backend y lo guarda en Room`() = runTest {
        every { sesion.exigirOperador() } just runs
        val creado = ProductoResponseDto(25L, "Pollo asado", "PROTEINA", 3000, true, null)
        coEvery { api.crearProducto(any()) } returns creado

        val id = repository.agregarProducto("Pollo asado", CategoriaProducto.PROTEINA, 3000)

        assertEquals(25L, id)
        coVerify(exactly = 1) { api.crearProducto(any()) }
        coVerify(exactly = 1) { productoDao.insertarProducto(any()) }
    }


}