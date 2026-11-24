package com.example.jojoaplicacion.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.jojoaplicacion.model.CategoriaProducto

/** El precio del combo vive en MenuEntity via `menuId` (solo proteínas). */
@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey val idProducto: Long,
    val nombre: String,
    val categoria: CategoriaProducto,
    val precio: Int,
    val disponible: Boolean = true,
    val menuId: Long? = null
)