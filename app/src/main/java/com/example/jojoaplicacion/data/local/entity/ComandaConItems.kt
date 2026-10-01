package com.example.jojoaplicacion.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class ComandaConItems(
    @Embedded val comanda: ComandaEntity,
    @Relation(parentColumn = "idComanda", entityColumn = "comandaId")
    val items: List<ComandaItemEntity>
)
