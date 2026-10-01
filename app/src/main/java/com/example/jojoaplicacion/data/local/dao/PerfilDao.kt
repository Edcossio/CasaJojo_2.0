package com.example.jojoaplicacion.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.jojoaplicacion.data.local.entity.ClientePerfilEntity

@Dao
interface PerfilDao {

    @Query("SELECT * FROM cliente_perfil WHERE id = 1 LIMIT 1")
    suspend fun obtener(): ClientePerfilEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(perfil: ClientePerfilEntity)

    @Query("DELETE FROM cliente_perfil")
    suspend fun borrar()
}
