package com.example.jojoaplicacion.data.repository

import com.example.jojoaplicacion.data.ModoApp
import com.example.jojoaplicacion.data.UserPreferencesRepository
import com.example.jojoaplicacion.network.CasaJojoApi
import com.example.jojoaplicacion.network.LoginRequestDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface ResultadoLogin {
    data object Exito : ResultadoLogin
    data object CredencialesInvalidas : ResultadoLogin
    data object SinConexion : ResultadoLogin
    data class Error(val mensaje: String) : ResultadoLogin
}

class SesionRepository(
    private val api: CasaJojoApi,
    private val prefs: UserPreferencesRepository,
    private val scope: CoroutineScope
) {
    private val _activa = MutableStateFlow(false)
    val activa: StateFlow<Boolean> = _activa.asStateFlow()

    @Volatile
    var token: String? = null
        private set

    private val rolesValidos = setOf("OPERADOR", "ADMIN")

    /** Se llama al arrancar la app: recupera el JWT guardado. */
    suspend fun restaurar() {
        val t = prefs.tokenFlow.first()
        val rol = prefs.rolFlow.first()
        if (!t.isNullOrBlank() && rol in rolesValidos) {
            token = t
            _activa.value = true
        }
    }

    suspend fun ingresar(usuario: String, clave: String): ResultadoLogin {
        val resp = try {
            api.login(LoginRequestDto(usuario.trim(), clave))
        } catch (e: IOException) {
            return ResultadoLogin.SinConexion
        }
        if (resp.code() == 401) return ResultadoLogin.CredencialesInvalidas
        val body = resp.body()
        if (!resp.isSuccessful || body == null) {
            return ResultadoLogin.Error("Error del servidor (${resp.code()})")
        }
        if (!body.operador.activo || body.operador.rol !in rolesValidos) {
            return ResultadoLogin.Error("Esta cuenta no tiene acceso de operador")
        }
        prefs.guardarModo(ModoApp.OPERADOR)
        prefs.guardarSesion(body.token, body.operador.rol)
        token = body.token
        _activa.value = true
        return ResultadoLogin.Exito
    }

    suspend fun cerrar() {
        token = null
        _activa.value = false
        prefs.cerrarSesion()
    }

    /** Llamado desde el interceptor (hilo de OkHttp) ante un 401. */
    fun expirar() {
        scope.launch { cerrar() }
    }

    fun exigirOperador() = check(_activa.value) { "Ingresa con tu acceso de operador" }

    suspend fun cerrarDefinitivo() {
        cerrar()
        prefs.olvidarModo()
    }

    suspend fun modo(): String? = prefs.modoFlow.first()
    suspend fun elegirCliente() = prefs.guardarModo(ModoApp.CLIENTE)
    suspend fun olvidarModo() = prefs.olvidarModo()
}