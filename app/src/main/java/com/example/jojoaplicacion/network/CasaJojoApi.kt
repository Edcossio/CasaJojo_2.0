package com.example.jojoaplicacion.network

import retrofit2.Response
import retrofit2.http.*

// DTOs para solicitudes y respuestas de la API
data class ProductoResponseDto(
    val idProducto: Long,
    val nombre: String,
    val categoria: String,
    val precio: Int,
    val disponible: Boolean
)

data class ItemPedidoDto(
    val idProducto: Long,
    val cantidad: Int
)

data class ComandaRequestDto(
    val nombreCliente: String,
    val telefonoCliente: String,
    val horaRetiro: String, // Formato "HH:mm:ss" o "HH:mm"
    val metodoPago: String,
    val observaciones: String?,
    val items: List<ItemPedidoDto>
)

data class ComandaDetalleResponseDto(
    val nombreProducto: String,
    val cantidad: Int,
    val precioHistorico: Int
)

data class ComandaResponseDto(
    val idComanda: Long,
    val nombreCliente: String,
    val estadoPreparacion: String,
    val estadoPago: String,
    val total: Int,
    val horaRetiro: String,
    val observaciones: String?,
    val detalles: List<ComandaDetalleResponseDto>
)

data class LoginRequestDto(
    val username: String,
    val password: String
)

data class LoginResponseDto(
    val operador: OperadorDto,
    val token: String
)

data class OperadorDto(
    val idOperador: Long,
    val username: String,
    val rol: String,
    val activo: Boolean
)

interface CasaJojoApi {

    // --- CLIENTE ---
    @GET("api/productos/menu")
    suspend fun getMenu(): List<ProductoResponseDto>

    @POST("api/comandas")
    suspend fun crearComanda(@Body request: ComandaRequestDto): ComandaResponseDto

    // --- OPERADOR / COCINA ---
    @POST("api/operadores/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>

    @GET("api/comandas/estados")
    suspend fun getComandasPorEstados(
        @Header("Authorization") token: String,
        @Query("estados") estados: List<String>
    ): List<ComandaResponseDto>

    @PUT("api/comandas/{id}/estado")
    suspend fun actualizarEstadoComanda(
        @Header("Authorization") token: String,
        @Path("id") idComanda: Long,
        @Query("estado") nuevoEstado: String
    ): ComandaResponseDto

    @PUT("api/comandas/{id}/pago")
    suspend fun actualizarEstadoPago(
        @Header("Authorization") token: String,
        @Path("id") idComanda: Long,
        @Query("estado") nuevoEstadoPago: String
    ): ComandaResponseDto
}