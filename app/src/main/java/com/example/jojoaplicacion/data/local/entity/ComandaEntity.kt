package com.example.jojoaplicacion.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.jojoaplicacion.model.EstadoPago
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.MetodoPago

@Entity(
    tableName = "comandas",
    indices = [Index(value = ["token"], unique = true), Index(value = ["horaRetiro"])]
)
data class ComandaEntity(
    @PrimaryKey(autoGenerate = true) val idComanda: Long = 0,
    val token: String,
    val nombreCliente: String,
    val telefonoCliente: String,
    val horaRetiro: String,
    val metodoPago: MetodoPago,
    val estadoPedido: EstadoPedido = EstadoPedido.RECIBIDO,
    val estadoPago: EstadoPago = EstadoPago.PENDIENTE,
    val total: Int,
    val observaciones: String? = null,
    val creadaEn: Long = System.currentTimeMillis(),
    val actualizadaEn: Long = creadaEn
)