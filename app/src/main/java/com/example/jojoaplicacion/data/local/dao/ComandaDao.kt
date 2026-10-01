package com.example.jojoaplicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.jojoaplicacion.data.local.entity.ComandaConItems
import com.example.jojoaplicacion.data.local.entity.ComandaEntity
import com.example.jojoaplicacion.data.local.entity.ComandaItemEntity
import com.example.jojoaplicacion.data.local.entity.ConteoEstadoRow
import kotlinx.coroutines.flow.Flow

/** Los estados se pasan como String (.name del enum). El tiempo de actualización lo fija SQLite. */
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

    // ---------- Lectura reactiva ----------

    @Transaction
    @Query("SELECT * FROM comandas WHERE idComanda = :id")
    abstract fun observarPorId(id: Long): Flow<ComandaConItems?>

    @Transaction
    @Query("SELECT * FROM comandas ORDER BY creadaEn DESC")
    abstract fun observarHistorial(): Flow<List<ComandaConItems>>

    /** Monitor del operador (RF-09): orden por hora de retiro + filtros opcionales. */
    @Transaction
    @Query(
        """
        SELECT * FROM comandas
        WHERE (:estado IS NULL OR estadoPedido = :estado)
          AND (:idComanda IS NULL OR idComanda = :idComanda)
          AND (:desde IS NULL OR creadaEn >= :desde)
          AND (:hasta IS NULL OR creadaEn < :hasta)
          AND (:totalMin IS NULL OR total >= :totalMin)
          AND (:totalMax IS NULL OR total <= :totalMax)
        ORDER BY horaRetiro ASC, idComanda ASC
        """
    )
    abstract fun observarMonitor(
        estado: String?,
        idComanda: Long?,
        desde: Long?,
        hasta: Long?,
        totalMin: Int?,
        totalMax: Int?
    ): Flow<List<ComandaConItems>>

    /** Modo Cocina (RF-10). */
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

    // ---------- RF-12: solo modificable mientras esté RECIBIDO ('RECIBIDO' = EstadoPedido.RECIBIDO.name) ----------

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