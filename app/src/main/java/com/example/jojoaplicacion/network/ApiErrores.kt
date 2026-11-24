package com.example.jojoaplicacion.network

import com.google.gson.Gson
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException

private data class ApiErrorDto(val message: String? = null)

private val gson = Gson()

/** Lee el "message" del ApiError del backend a partir de un errorBody (puede ser null). */
fun extraerMensajeApi(cuerpo: ResponseBody?, codigo: Int): String {
    val mensaje = try {
        cuerpo?.string()?.let { gson.fromJson(it, ApiErrorDto::class.java)?.message }
    } catch (e: Exception) {
        null
    }
    return mensaje?.takeIf { it.isNotBlank() } ?: when (codigo) {
        401 -> "Tu sesión expiró. Vuelve a ingresar."
        403 -> "No tienes permiso para esta acción."
        404 -> "No se encontró lo que buscabas."
        409 -> "La operación choca con el estado actual."
        422 -> "El pedido no es válido."
        in 500..599 -> "El servidor tuvo un problema. Intenta más tarde."
        else -> "Error inesperado ($codigo)."
    }
}

fun HttpException.mensajeApi(): String = extraerMensajeApi(response()?.errorBody(), code())

fun Throwable.extraerMensajeApi(): String = when (this) {
    is HttpException -> mensajeApi()
    is IOException -> "No hay conexión con el servidor. Revisa tu internet."
    else -> "No se pudo completar la operación."
}