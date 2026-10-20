package com.example.jojoaplicacion.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.jojoaplicacion.data.local.AppDatabase
import com.example.jojoaplicacion.data.local.dao.ComandaDao
import com.example.jojoaplicacion.data.local.entity.ComandaEntity
import com.example.jojoaplicacion.data.local.entity.ComandaItemEntity
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.MetodoPago
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComandaDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ComandaDao

    @Before
    fun crearBd() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        dao = db.comandaDao()
    }

    @After
    fun cerrarBd() {
        db.close()
    }

    private fun comanda(hora: String = "13:30") = ComandaEntity(
        nombreCliente = "Cliente Demo",
        telefonoCliente = "+56 9 1234 5678",
        horaRetiro = hora,
        metodoPago = MetodoPago.EFECTIVO,
        total = 4800
    )

    private fun item(titulo: String = "Pollo al horno") =
        ComandaItemEntity(comandaId = 0, titulo = titulo, precioUnitario = 4800)

    @Test
    fun literalRecibido_coincideConElEnum() = runBlocking<Unit> {
        // Si alguien renombra el enum, las queries con 'RECIBIDO' dejarían de proteger RF-12.
        val id = dao.crear(comanda(), listOf(item()))
        assertEquals(EstadoPedido.RECIBIDO, dao.observarPorId(id).first()!!.comanda.estadoPedido)
        assertTrue(dao.reemplazarSiRecibido(id, listOf(item("Otro")), 1000, null))
    }

    @Test
    fun rf12_noEditaNiCancelaUnaComandaEnPreparacion() = runBlocking<Unit> {
        val id = dao.crear(comanda(), listOf(item()))
        dao.avanzarEstado(id, "RECIBIDO", "EN_PREPARACION")

        assertFalse(dao.reemplazarSiRecibido(id, listOf(item("Otro")), 9999, "x"))
        assertEquals(0, dao.cancelarSiRecibido(id))

        val guardada = dao.observarPorId(id).first()!!
        assertEquals(4800, guardada.comanda.total)
        assertEquals("Pollo al horno", guardada.items.single().titulo)
    }

    @Test
    fun cancelarEnRecibido_eliminaComandaEItems() = runBlocking<Unit> {
        val id = dao.crear(comanda(), listOf(item()))
        assertEquals(1, dao.cancelarSiRecibido(id))
        assertNull(dao.observarPorId(id).first())
    }

    @Test
    fun monitor_ordenaPorHoraDeRetiro() = runBlocking<Unit> {
        dao.crear(comanda("13:45"), listOf(item()))
        dao.crear(comanda("13:00"), listOf(item()))
        val horas = dao.observarMonitor(null, null, null, null, null, null)
            .first().map { it.comanda.horaRetiro }
        assertEquals(listOf("13:00", "13:45"), horas)
    }
}
