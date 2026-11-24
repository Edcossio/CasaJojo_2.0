package com.example.jojoaplicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.jojoaplicacion.data.local.entity.ProductoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY idProducto")
    fun observarCatalogo(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE idProducto = :id")
    suspend fun obtener(id: Long): ProductoEntity?

    @Query("SELECT COUNT(*) FROM productos")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(productos: List<ProductoEntity>)

    @Query("UPDATE productos SET disponible = :disponible WHERE idProducto = :idProducto")
    suspend fun actualizarDisponibilidad(idProducto: Long, disponible: Boolean): Int

    @Query("UPDATE productos SET precio = :nuevoPrecio WHERE idProducto = :idProducto")
    suspend fun actualizarPrecio(idProducto: Long, nuevoPrecio: Int): Int

    @Query("UPDATE productos SET menuId = :menuId WHERE idProducto = :idProducto")
    suspend fun asignarMenu(idProducto: Long, menuId: Long?): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarProducto(producto: ProductoEntity)

    @Query("DELETE FROM productos WHERE idProducto NOT IN (:ids)")
    suspend fun borrarFueraDe(ids: List<Long>)
}