package com.example.jojoaplicacion.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Acceso de demostración (datos ficticios, RNF-07): usuario "demo" · clave "jojo-demo". Sin garantías de producción. */
class SesionRepository {
    private val _activa = MutableStateFlow(false)
    val activa: StateFlow<Boolean> = _activa.asStateFlow()

    fun ingresar(usuario: String, clave: String): Boolean {
        val valido = usuario.trim() == "demo" && clave == "jojo-demo"
        _activa.value = valido
        return valido
    }

    fun cerrar() {
        _activa.value = false
    }

    fun exigirOperador() = check(_activa.value) { "Ingresa con tu acceso de operador" }
}