package com.example.jojoaplicacion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Un único perfil por dispositivo (id fijo = 1). */
@Entity(tableName = "cliente_perfil")
data class ClientePerfilEntity(
    @PrimaryKey val id: Int = 1,
    val nombre: String,
    val telefono: String
)
