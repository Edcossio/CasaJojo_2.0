package com.example.jojoaplicacion.network

import retrofit2.Response
import retrofit2.http.*

// --- DTOs ---

data class ProductoResponseDto(
    val idProducto: Long,
    val nombre: String,
    val categoria: String,
    val precio: Int,
    val disponible: Boolean,
    val menuId: Long?
)

data class ItemPedidoDto(
    val titulo: String,
    val detalle: String?,
    val cantidad: Int,
    val precioUnitario: Int,
    val productoIds: List<Long>,
    val menuId: Long?
)

data class ComandaRequestDto(
    val token: String,
    val nombreCliente: String,
    val telefonoCliente: String,
    val horaRetiro: String,
    val metodoPago: String,
    val observaciones: String?,
    val items: List<ItemPedidoDto>
)

data class ComandaResponseDto(
    val idComanda: Long,
    val nombreCliente: String,
    val telefonoCliente: String,
    val horaRetiro: String,
    val metodoPago: String,
    val estadoPedido: String,
    val estadoPago: String,
    val total: Int,
    val observaciones: String?,
    val creadaEn: Long,
    val actualizadaEn: Long,
    val modificable: Boolean,
    val items: List<ItemPedidoDto>
)

data class ComandaCocinaResponseDto(
    val idComanda: Long,
    val nombreCliente: String,
    val horaRetiro: String,
    val estadoPedido: String,
    val indicaciones: String?,
    val items: List<ItemCocinaDto>
)

data class ItemCocinaDto(
    val titulo: String,
    val detalle: String?,
    val cantidad: Int
)

data class AvanzarEstadoRequestDto(
    val desde: String
)

data class LoginRequestDto(
    val username: String,
    val password: String
)

data class OperadorDto(
    val idOperador: Long,
    val username: String,
    val rol: String,
    val activo: Boolean
)

data class LoginResponseDto(
    val token: String,
    val operador: OperadorDto
)

data class ProductoRequestDto(val nombre: String, val categoria: String, val precio: Int)
data class MenuRequestDto(val nombre: String, val precio: Int, val minAgregados: Int, val maxAgregados: Int, val incluyeEnsalada: Boolean, val incluyePostre: Boolean, val incluyeBebida: Boolean)
data class DisponibilidadRequestDto(val disponible: Boolean)
data class PrecioRequestDto(val precio: Int)
data class AsignarMenuRequestDto(val menuId: Long?)
data class EditarObservacionesRequestDto(val observaciones: String?)

data class MenuResponseDto(
    val idMenu: Long,
    val nombre: String,
    val precio: Int,
    val disponible: Boolean,
    val minAgregados: Int,
    val maxAgregados: Int,
    val incluyeEnsalada: Boolean,
    val incluyePostre: Boolean,
    val incluyeBebida: Boolean
)

interface CasaJojoApi {

    // --- Público ---
    @GET("api/productos")
    suspend fun getProductos(): List<ProductoResponseDto>

    @GET("api/menus")
    suspend fun getMenus(): List<MenuResponseDto>

    @POST("api/pedidos")
    suspend fun crearComanda(@Body request: ComandaRequestDto): ComandaResponseDto

    @GET("api/pedidos/{token}")
    suspend fun obtenerComandaPorToken(@Path("token") token: String): ComandaResponseDto

    @PATCH("api/pedidos/{token}")
    suspend fun editarObservaciones(
        @Path("token") token: String,
        @Body request: EditarObservacionesRequestDto
    ): ComandaResponseDto

    @DELETE("api/pedidos/{token}")
    suspend fun cancelarPedido(@Path("token") token: String): Response<Unit>

    // --- Operador (el Bearer lo agrega AuthInterceptor) ---
    @POST("api/operadores/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>

    @GET("api/comandas")
    suspend fun getMonitor(@Query("estado") estado: String? = null): List<ComandaResponseDto>

    @GET("api/comandas/cocina")
    suspend fun getComandasCocina(): List<ComandaCocinaResponseDto>

    @PATCH("api/comandas/{id}/estado")
    suspend fun actualizarEstadoComanda(
        @Path("id") idComanda: Long,
        @Body request: AvanzarEstadoRequestDto
    ): ComandaResponseDto

    @PATCH("api/comandas/{id}/pago")
    suspend fun actualizarEstadoPago(@Path("id") idComanda: Long): ComandaResponseDto

    // --- Operador: productos ---
    @POST("api/productos")
    suspend fun crearProducto(@Body request: ProductoRequestDto): ProductoResponseDto

    @PATCH("api/productos/{id}/disponibilidad")
    suspend fun cambiarDisponibilidadProducto(
        @Path("id") id: Long,
        @Body request: DisponibilidadRequestDto
    ): ProductoResponseDto

    @PATCH("api/productos/{id}/precio")
    suspend fun cambiarPrecioProducto(
        @Path("id") id: Long,
        @Body request: PrecioRequestDto
    ): ProductoResponseDto

    @PATCH("api/productos/{id}/menu")
    suspend fun asignarMenuProducto(
        @Path("id") id: Long,
        @Body request: AsignarMenuRequestDto
    ): ProductoResponseDto

    // --- Operador: menús ---
    @POST("api/menus")
    suspend fun crearMenu(@Body request: MenuRequestDto): MenuResponseDto

    @PUT("api/menus/{id}")
    suspend fun actualizarMenu(
        @Path("id") id: Long,
        @Body request: MenuRequestDto
    ): MenuResponseDto

    @PATCH("api/menus/{id}/disponibilidad")
    suspend fun cambiarDisponibilidadMenu(
        @Path("id") id: Long,
        @Body request: DisponibilidadRequestDto
    ): MenuResponseDto

    @DELETE("api/menus/{id}")
    suspend fun eliminarMenu(@Path("id") id: Long): Response<Unit>
}