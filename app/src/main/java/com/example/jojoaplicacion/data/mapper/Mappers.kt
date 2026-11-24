package com.example.jojoaplicacion.data.mapper

import com.example.jojoaplicacion.data.local.entity.ClientePerfilEntity
import com.example.jojoaplicacion.data.local.entity.ComandaConItems
import com.example.jojoaplicacion.data.local.entity.ComandaItemEntity
import com.example.jojoaplicacion.data.local.entity.ProductoEntity

import com.example.jojoaplicacion.model.PerfilCliente
import com.example.jojoaplicacion.model.Producto
import com.example.jojoaplicacion.data.local.entity.MenuEntity
import com.example.jojoaplicacion.model.Menu
import com.example.jojoaplicacion.network.ProductoResponseDto
import com.example.jojoaplicacion.network.MenuResponseDto
import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Comanda
import com.example.jojoaplicacion.model.ItemComanda
import com.example.jojoaplicacion.model.MetodoPago
import com.example.jojoaplicacion.model.EstadoPedido
import com.example.jojoaplicacion.model.EstadoPago
import com.example.jojoaplicacion.network.ComandaResponseDto
import com.example.jojoaplicacion.network.ItemPedidoDto

fun ProductoEntity.toDomain() = Producto(idProducto, nombre, categoria, precio, disponible, menuId)

fun MenuEntity.toDomain() = Menu(
    idMenu, nombre, precio, disponible, minAgregados, maxAgregados,
    incluyeEnsalada, incluyePostre, incluyeBebida
)

fun Menu.toEntity() = MenuEntity(
    idMenu, nombre, precio, disponible, minAgregados, maxAgregados,
    incluyeEnsalada, incluyePostre, incluyeBebida
)

fun ClientePerfilEntity.toDomain() = PerfilCliente(nombre, telefono)

fun ComandaItemEntity.toDomain() = ItemComanda(
    titulo = titulo,
    detalle = detalle,
    cantidad = cantidad,
    precioUnitario = precioUnitario,
    productoIds = productoIds.split(",").filter { it.isNotBlank() }.map { it.toLong() },
    menuId = menuId
)

fun ItemComanda.toEntity(comandaId: Long = 0) = ComandaItemEntity(
    comandaId = comandaId,
    titulo = titulo,
    detalle = detalle,
    cantidad = cantidad,
    precioUnitario = precioUnitario,
    productoIds = productoIds.joinToString(","),
    menuId = menuId
)

fun ComandaConItems.toDomain() = Comanda(
    idComanda = comanda.idComanda,
    nombreCliente = comanda.nombreCliente,
    telefonoCliente = comanda.telefonoCliente,
    horaRetiro = comanda.horaRetiro,
    metodoPago = comanda.metodoPago,
    estadoPedido = comanda.estadoPedido,
    estadoPago = comanda.estadoPago,
    total = comanda.total,
    observaciones = comanda.observaciones,
    creadaEn = comanda.creadaEn,
    actualizadaEn = comanda.actualizadaEn,
    items = items.map { it.toDomain() }
)

fun ItemPedidoDto.toDomain() = ItemComanda(
    titulo = titulo,
    detalle = detalle,
    cantidad = cantidad,
    precioUnitario = precioUnitario,
    productoIds = productoIds,
    menuId = menuId
)

fun ComandaResponseDto.toDomain() = Comanda(
    idComanda = idComanda,
    nombreCliente = nombreCliente,
    telefonoCliente = telefonoCliente,
    horaRetiro = horaRetiro,
    metodoPago = MetodoPago.valueOf(metodoPago),
    estadoPedido = EstadoPedido.valueOf(estadoPedido),
    estadoPago = EstadoPago.valueOf(estadoPago),
    total = total,
    observaciones = observaciones,
    creadaEn = creadaEn,
    actualizadaEn = actualizadaEn,
    items = items.map { it.toDomain() }
)

fun ProductoResponseDto.toEntity() = ProductoEntity(
    idProducto, nombre, CategoriaProducto.valueOf(categoria), precio, disponible, menuId
)

fun MenuResponseDto.toEntity() = MenuEntity(
    idMenu, nombre, precio, disponible, minAgregados, maxAgregados,
    incluyeEnsalada, incluyePostre, incluyeBebida
)