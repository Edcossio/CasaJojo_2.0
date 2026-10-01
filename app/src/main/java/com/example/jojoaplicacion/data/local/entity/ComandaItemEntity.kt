package com.example.jojoaplicacion.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "comanda_items",
    foreignKeys = [
        ForeignKey(
            entity = ComandaEntity::class,
            parentColumns = ["idComanda"],
            childColumns = ["comandaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("comandaId")]
)
data class ComandaItemEntity(
    @PrimaryKey(autoGenerate = true) val idItem: Long = 0,
    val comandaId: Long,
    val titulo: String,
    val detalle: String? = null,
    val cantidad: Int = 1,
    val precioUnitario: Int,
    val productoIds: String = "",
    /** null = compra a la carta; distinto de null = combo armado con ese tipo de menú. */
    val menuId: Long? = null
)