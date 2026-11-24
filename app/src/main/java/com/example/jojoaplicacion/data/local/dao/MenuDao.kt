package com.example.jojoaplicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.jojoaplicacion.data.local.entity.MenuEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MenuDao {

    @Query("SELECT * FROM menus ORDER BY precio ASC, idMenu ASC")
    abstract fun observarMenus(): Flow<List<MenuEntity>>

    @Query("SELECT * FROM menus WHERE idMenu = :id")
    abstract suspend fun obtener(id: Long): MenuEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertar(menu: MenuEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarTodos(menus: List<MenuEntity>)

    @Update
    abstract suspend fun actualizar(menu: MenuEntity): Int

    @Query("UPDATE menus SET disponible = :disponible WHERE idMenu = :id")
    abstract suspend fun actualizarDisponibilidad(id: Long, disponible: Boolean): Int

    @Query("UPDATE productos SET menuId = NULL WHERE menuId = :id")
    abstract suspend fun desvincularProductos(id: Long)

    @Query("DELETE FROM menus WHERE idMenu = :id")
    abstract suspend fun borrar(id: Long): Int

<<<<<<< HEAD
=======
    @Query("DELETE FROM menus WHERE idMenu NOT IN (:ids)")
    abstract suspend fun borrarFueraDe(ids: List<Long>)

>>>>>>> c479912 (feat(app): actualizar integracion backend, sesion, divisas, navegacion y vistas)
    /** Sin FK en SQLite (así que desvinculamos a mano dentro de la misma transacción.) */
    @Transaction
    open suspend fun eliminar(id: Long): Boolean {
        desvincularProductos(id)
        return borrar(id) > 0
    }
}