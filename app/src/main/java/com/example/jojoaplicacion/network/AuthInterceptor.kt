package com.example.jojoaplicacion.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val token: () -> String?,
    private val onNoAutorizado: () -> Unit
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val t = token()
        val request = if (t != null) {
            chain.request().newBuilder().header("Authorization", "Bearer $t").build()
        } else chain.request()
        val response = chain.proceed(request)
        // Token vencido (24 h) o inválido en ruta de operador: se cierra la sesión local.
        if (response.code == 401 && t != null) onNoAutorizado()
        return response
    }
}