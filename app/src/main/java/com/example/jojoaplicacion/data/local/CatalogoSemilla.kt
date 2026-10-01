package com.example.jojoaplicacion.data.local

import com.example.jojoaplicacion.data.local.entity.MenuEntity
import com.example.jojoaplicacion.data.local.entity.ProductoEntity
import com.example.jojoaplicacion.model.CategoriaProducto.*

/**
 * Catálogo inicial (datos FICTICIOS, RNF-07).
 * `precio` de cada producto = precio individual (a la carta); el combo lo define el tipo de menú.
 * Los precios individuales son placeholders hasta definirlos con el cliente.
 */
object CatalogoSemilla {
    val menus = listOf(
        MenuEntity(idMenu = 1, nombre = "Menú 1", precio = 4600),
        MenuEntity(idMenu = 2, nombre = "Menú 2", precio = 4800)
    )

    val productos = listOf(
        ProductoEntity(1, "Cerdo mongoliano", PROTEINA, 3000, menuId = 1),
        ProductoEntity(2, "Pollo al horno", PROTEINA, 3000, menuId = 2),
        ProductoEntity(3, "Carne mechada", PROTEINA, 3000, disponible = false, menuId = 2),

        ProductoEntity(10, "Arroz", AGREGADO, 1500),
        ProductoEntity(11, "Puré", AGREGADO, 1500),
        ProductoEntity(12, "Fideos", AGREGADO, 1500),
        ProductoEntity(13, "Verduras", AGREGADO, 1500),

        ProductoEntity(20, "Mix", ENSALADA, 1500),
        ProductoEntity(21, "Tomate", ENSALADA, 1500),

        ProductoEntity(30, "Flan casero", POSTRE, 1500),
        ProductoEntity(31, "Fruta del día", POSTRE, 1200),
        ProductoEntity(40, "Bebida individual", BEBIDA, 1000)
    )
}