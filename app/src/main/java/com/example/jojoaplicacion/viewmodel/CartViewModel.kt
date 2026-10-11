package com.example.jojoaplicacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jojoaplicacion.model.ItemComanda
import com.example.jojoaplicacion.model.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class LineaCarrito(val item: ItemComanda, val observaciones: String = "")

/** Carrito en memoria, compartido por toda la Activity. */
class CartViewModel : ViewModel() {

    private val _lineas = MutableStateFlow<List<LineaCarrito>>(emptyList())
    val lineas: StateFlow<List<LineaCarrito>> = _lineas.asStateFlow()

    val total: StateFlow<Int> = _lineas
        .map { l -> l.sumOf { it.item.subtotal } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    fun agregar(linea: LineaCarrito) {
        _lineas.update { it + linea }
    }

    fun agregarIndividual(producto: Producto) {
        agregar(
            LineaCarrito(
                ItemComanda(
                    titulo = producto.nombre,
                    precioUnitario = producto.precio,
                    productoIds = listOf(producto.idProducto)
                )
            )
        )
    }

    fun quitar(indice: Int) {
        _lineas.update { l -> l.filterIndexed { i, _ -> i != indice } }
    }

    fun vaciar() {
        _lineas.value = emptyList()
    }

    fun items(): List<ItemComanda> = _lineas.value.map { it.item }

    /** Una sola nota por comanda: si hay varias líneas, se antepone el nombre del plato. */
    fun observacionesCombinadas(): String? {
        val todas = _lineas.value
        val conTexto = todas.filter { it.observaciones.isNotBlank() }
        return when {
            conTexto.isEmpty() -> null
            todas.size == 1 -> conTexto.first().observaciones.trim()
            else -> conTexto.joinToString("; ") { "${it.item.titulo}: ${it.observaciones.trim()}" }
        }
    }
}