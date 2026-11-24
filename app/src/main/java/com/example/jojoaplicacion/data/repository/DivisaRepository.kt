package com.example.jojoaplicacion.data.repository

import com.example.jojoaplicacion.network.ExternalApiService
import kotlinx.coroutines.CancellationException

interface DivisaRepository {
    /** Retorna cuántos USD equivale 1 CLP, o null si la API externa no responde. */
    suspend fun obtenerTasaUsd(): Double?
}

class DivisaRepositoryRetrofit(
    private val api: ExternalApiService
) : DivisaRepository {

    override suspend fun obtenerTasaUsd(): Double? = try {
        val respuesta = api.obtenerTasasClp()
        if (respuesta.result == "success") respuesta.rates["USD"] else null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null // Degradación elegante: no interfiere con el flujo de compra
    }
}