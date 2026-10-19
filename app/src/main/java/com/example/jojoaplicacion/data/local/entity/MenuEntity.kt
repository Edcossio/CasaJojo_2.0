package com.example.jojoaplicacion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tipo de menú: fija el precio del combo y qué lleva (composición configurable por el operador). */
@Entity(tableName = "menus")
data class MenuEntity(
    @PrimaryKey(autoGenerate = true) val idMenu: Long = 0,
    val nombre: String,
    val precio: Int,
    val disponible: Boolean = true,
    val minAgregados: Int = 1,
    val maxAgregados: Int = 2,
    val incluyeEnsalada: Boolean = true,
    val incluyePostre: Boolean = false,
    val incluyeBebida: Boolean = false
)