package com.example.jojoaplicacion.model

enum class RangoFecha(val etiqueta: String) {
    TODOS("Todas"),
    HOY("Hoy"),
    ULTIMA_SEMANA("Última semana"),
    ULTIMO_MES("Último mes"),
    PERSONALIZADO("Personalizado")
}

data class Producto(
    val idProducto: Long,
    val nombre: String,
    val categoria: CategoriaProducto,
    val precio: Int,
    val disponible: Boolean,
    val menuId: Long? = null
)

data class Menu(
    val idMenu: Long = 0,
    val nombre: String,
    val precio: Int,
    val disponible: Boolean = true,
    val minAgregados: Int = 1,
    val maxAgregados: Int = 2,
    val incluyeEnsalada: Boolean = true,
    val incluyePostre: Boolean = false,
    val incluyeBebida: Boolean = false
)

data class ItemComanda(
    val titulo: String,
    val detalle: String? = null,
    val cantidad: Int = 1,
    val precioUnitario: Int,
    val productoIds: List<Long> = emptyList(),
    /** null = compra a la carta es distinto del null = combo armado con ese tipo de menú. */
    val menuId: Long? = null
) {
    val subtotal: Int get() = cantidad * precioUnitario
}

data class Comanda(
    val idComanda: Long,
    val nombreCliente: String,
    val telefonoCliente: String,
    val horaRetiro: String,
    val metodoPago: MetodoPago,
    val estadoPedido: EstadoPedido,
    val estadoPago: EstadoPago,
    val total: Int,
    val observaciones: String?,
    val creadaEn: Long,
    val actualizadaEn: Long,
    val items: List<ItemComanda>
) {
    val enCurso: Boolean
        get() = estadoPedido == EstadoPedido.RECIBIDO || estadoPedido == EstadoPedido.EN_PREPARACION
    val modificable: Boolean get() = estadoPedido == EstadoPedido.RECIBIDO
}

data class PerfilCliente(val nombre: String, val telefono: String)

data class NuevaComanda(
    val nombreCliente: String,
    val telefonoCliente: String,
    val horaRetiro: String,
    val metodoPago: MetodoPago,
    val observaciones: String?,
    val items: List<ItemComanda>,
    val token: String
) {
    val total: Int get() = items.sumOf { it.subtotal }
}

data class ItemCocina(val titulo: String, val detalle: String?, val cantidad: Int)

data class ComandaCocina(
    val idComanda: Long,
    val nombreCliente: String,
    val horaRetiro: String,
    val estadoPedido: EstadoPedido,
    val indicaciones: String?,
    val items: List<ItemCocina>
)

fun Comanda.paraCocina() = ComandaCocina(
    idComanda = idComanda,
    nombreCliente = nombreCliente,
    horaRetiro = horaRetiro,
    estadoPedido = estadoPedido,
    indicaciones = observaciones,
    items = items.map { ItemCocina(it.titulo, it.detalle, it.cantidad) }
)

data class FiltroComandas(
    val estado: EstadoPedido? = null,
    val idComanda: Long? = null,
    val desde: Long? = null,
    val hasta: Long? = null,
    val totalMin: Int? = null,
    val totalMax: Int? = null
)

sealed interface ResultadoOperacion {
    data object Exito : ResultadoOperacion
    data object BloqueadaPorEstado : ResultadoOperacion
    data object NoExiste : ResultadoOperacion
}

class PedidoInvalidoException(message: String) : Exception(message)