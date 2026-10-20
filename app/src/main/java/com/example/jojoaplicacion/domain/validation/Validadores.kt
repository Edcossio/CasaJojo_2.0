package com.example.jojoaplicacion.domain.validation

import com.example.jojoaplicacion.model.CategoriaProducto
import com.example.jojoaplicacion.model.Menu

/** Reglas puras de negocio: sin Android ni Compose, testeables en JVM (IE 2.2.1). */


object MenuValidator {
    const val MAX_NOMBRE = 40
    const val TOPE_AGREGADOS = 4

    fun validarNombre(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el nombre del menú"
        valor.trim().length < 2 -> "El nombre es demasiado corto"
        else -> null
    }

    fun validarPrecio(valor: String): String? {
        if (valor.isBlank()) return "Ingresa el precio del menú"
        val precio = valor.toIntOrNull()
        return if (precio == null || precio <= 0) "El precio debe ser mayor a $0" else null
    }

    fun validarAgregados(min: Int, max: Int): String? = when {
        min < 0 -> "El mínimo no puede ser negativo"
        max < 1 -> "Debe permitir al menos 1 agregado"
        min > max -> "El mínimo no puede superar el máximo"
        max > TOPE_AGREGADOS -> "Máximo $TOPE_AGREGADOS agregados"
        else -> null
    }
}
object ProductoValidator {
    const val MAX_NOMBRE = 40

    /** Agregados y ensaladas van incluidos en el precio del menú (decisión D6): su precio es siempre 0. */
    fun esIncluidoEnMenu(categoria: CategoriaProducto): Boolean =
        categoria == CategoriaProducto.AGREGADO || categoria == CategoriaProducto.ENSALADA

    fun validarNombre(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el nombre del producto"
        valor.trim().length < 2 -> "El nombre es demasiado corto"
        else -> null
    }

    fun validarPrecio(valor: String): String? {
        if (valor.isBlank()) return "Ingresa el precio"
        val precio = valor.toIntOrNull()
        return if (precio == null || precio <= 0) "El precio debe ser mayor a $0" else null
    }
}
object ArmadoValidator {
    const val MAX_OBSERVACIONES = 120

    fun validarAgregados(cantidad: Int, min: Int, max: Int): String? = when {
        cantidad < min -> if (min == 1) "Elige al menos 1 agregado" else "Elige al menos $min agregados"
        cantidad > max -> "Máximo $max agregados"
        else -> null
    }

    fun validarEnsalada(idSeleccionado: Long?): String? =
        if (idSeleccionado == null) "Elige una ensalada" else null

    fun validarPostre(idSeleccionado: Long?): String? =
        if (idSeleccionado == null) "Elige un postre" else null

    fun validarBebida(idSeleccionado: Long?): String? =
        if (idSeleccionado == null) "Elige una bebida" else null

    /** Regla pura usada por el repositorio (defensa en profundidad): ¿la combinación respeta lo que lleva el menú? */
    fun esComposicionValida(
        menu: Menu,
        proteinas: Int,
        agregados: Int,
        ensaladas: Int,
        postres: Int,
        bebidas: Int
    ): Boolean =
        proteinas == 1 &&
                validarAgregados(agregados, menu.minAgregados, menu.maxAgregados) == null &&
                ensaladas == (if (menu.incluyeEnsalada) 1 else 0) &&
                postres == (if (menu.incluyePostre) 1 else 0) &&
                bebidas == (if (menu.incluyeBebida) 1 else 0)
}

object CheckoutValidator {
    private val regexTelefono = Regex("^(\\+?56)?9\\d{8}$")

    fun validarNombre(valor: String): String? = when {
        valor.isBlank() -> "Ingresa tu nombre"
        valor.trim().length < 2 -> "El nombre es demasiado corto"
        else -> null
    }

    fun validarTelefono(valor: String): String? {
        if (valor.isBlank()) return "Ingresa tu teléfono"
        val limpio = valor.filterNot { it.isWhitespace() }
        return if (regexTelefono.matches(limpio)) null else "Formato inválido. Ej: +56 9 1234 5678"
    }

    fun validarHora(valor: String): String? =
        if (valor.isBlank()) "Selecciona una hora de retiro" else null



}