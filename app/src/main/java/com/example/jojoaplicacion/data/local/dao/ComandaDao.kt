package com.example.jojoaplicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.jojoaplicacion.data.local.entity.ComandaConItems
import com.example.jojoaplicacion.data.local.entity.ComandaEntity
import com.example.jojoaplicacion.data.local.entity.ComandaItemEntity
import kotlinx.coroutines.flow.Flow

<<<<<<< HEAD
/** Los estados se pasan como String El tiempo de actualización lo fija SQLite. */
=======
/** Cache local del cliente. El monitor/cocina del operador leen de la API, no de acá. */
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
@Dao
abstract class ComandaDao {

    // ---------- Escritura ----------
    @Insert
    abstract suspend fun insertarComanda(comanda: ComandaEntity): Long

    @Insert
    abstract suspend fun insertarItems(items: List<ComandaItemEntity>)

    @Transaction
    open suspend fun crear(comanda: ComandaEntity, items: List<ComandaItemEntity>): Long {
        val id = insertarComanda(comanda)
        insertarItems(items.map { it.copy(comandaId = id) })
        return id
    }

    @Query("SELECT idComanda FROM comandas WHERE token = :token")
    abstract suspend fun idPorToken(token: String): Long?

<<<<<<< HEAD
    // ---------- Lectura ----------
=======
    @Query("SELECT token FROM comandas WHERE idComanda = :id")
    abstract suspend fun obtenerToken(id: Long): String?
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)

    // ---------- Lectura ----------
    @Transaction
    @Query("SELECT * FROM comandas WHERE idComanda = :id")
    abstract fun observarPorId(id: Long): Flow<ComandaConItems?>

    @Transaction
    @Query("SELECT * FROM comandas ORDER BY creadaEn DESC")
    abstract fun observarHistorial(): Flow<List<ComandaConItems>>

<<<<<<< HEAD
    /** Monitor del operador  */
    @Transaction
=======
    /** Todo lo que aún no se retira: incluye LISTO para detectar el paso a RETIRADO. */
    @Query("SELECT * FROM comandas WHERE estadoPedido != 'RETIRADO'")
    abstract suspend fun obtenerActivosList(): List<ComandaEntity>

    // ---------- Sync desde el servidor ----------
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
    @Query(
        "UPDATE comandas SET estadoPedido = :estado, estadoPago = :pago, actualizadaEn = :actualizadaEn " +
                "WHERE idComanda = :id"
    )
    abstract suspend fun sincronizar(id: Long, estado: String, pago: String, actualizadaEn: Long)

<<<<<<< HEAD
    /** Modo Cocina  */
    @Transaction
    @Query("SELECT * FROM comandas WHERE estadoPedido IN (:estados) ORDER BY horaRetiro ASC, idComanda ASC")
    abstract fun observarPorEstados(estados: List<String>): Flow<List<ComandaConItems>>

    @Query("SELECT estadoPedido AS estado, COUNT(*) AS cantidad FROM comandas GROUP BY estadoPedido")
    abstract fun observarConteos(): Flow<List<ConteoEstadoRow>>

    @Query("SELECT estadoPedido FROM comandas WHERE idComanda = :id")
    abstract suspend fun obtenerEstado(id: Long): String?

    // ---------- Transiciones protegidas (la condición va en el WHERE: check-and-update atómico) ----------

    @Query(
        "UPDATE comandas SET estadoPedido = :hacia, actualizadaEn = (strftime('%s','now') * 1000) " +
                "WHERE idComanda = :id AND estadoPedido = :desde"
    )
    abstract suspend fun avanzarEstado(id: Long, desde: String, hacia: String): Int

    @Query("UPDATE comandas SET estadoPago = :estadoPago, actualizadaEn = (strftime('%s','now') * 1000) WHERE idComanda = :id")
    abstract suspend fun actualizarEstadoPago(id: Long, estadoPago: String): Int

    // ---------- solo modificable mientras esté RECIBIDO ----------
=======
    /** Pedido que ya no existe en el servidor (404). El FK con CASCADE borra los ítems. */
    @Query("DELETE FROM comandas WHERE idComanda = :id")
    abstract suspend fun eliminar(id: Long)
>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)

    // ---------- solo modificable mientras esté RECIBIDO ----------
    @Query(
        "UPDATE comandas SET total = :total, observaciones = :observaciones, " +
                "actualizadaEn = (strftime('%s','now') * 1000) WHERE idComanda = :id AND estadoPedido = 'RECIBIDO'"
    )
    abstract suspend fun actualizarCabeceraSiRecibido(id: Long, total: Int, observaciones: String?): Int

    @Query("DELETE FROM comanda_items WHERE comandaId = :id")
    abstract suspend fun borrarItems(id: Long)

    @Transaction
    open suspend fun reemplazarSiRecibido(
        id: Long,
        items: List<ComandaItemEntity>,
        total: Int,
        observaciones: String?
    ): Boolean {
        if (actualizarCabeceraSiRecibido(id, total, observaciones) == 0) return false
        borrarItems(id)
        insertarItems(items.map { it.copy(comandaId = id) })
        return true
    }

    @Query("DELETE FROM comandas WHERE idComanda = :id AND estadoPedido = 'RECIBIDO'")
    abstract suspend fun cancelarSiRecibido(id: Long): Int
}