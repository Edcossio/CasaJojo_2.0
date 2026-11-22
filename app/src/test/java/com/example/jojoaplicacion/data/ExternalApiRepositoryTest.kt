package com.example.jojoaplicacion.data

import com.example.jojoaplicacion.data.repository.DivisaRepositoryRetrofit

import com.example.jojoaplicacion.network.ExternalApiService
import com.example.jojoaplicacion.network.TipoCambioResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals

import org.junit.Assert.assertNull

import org.junit.Test
import java.io.IOException

class ExternalApiRepositoryTest {

    @Test
    fun `divisaRepository retorna tasa USD cuando la API responde success`() = runTest {
        val api = mockk<ExternalApiService>()
        coEvery { api.obtenerTasasClp() } returns TipoCambioResponseDto(
            result = "success",
            baseCode = "CLP",
            rates = mapOf("USD" to 0.00105, "EUR" to 0.00098)
        )

        val repo = DivisaRepositoryRetrofit(api)
        val tasa = repo.obtenerTasaUsd()

        assertEquals(0.00105, tasa!!, 0.00001)
    }

    @Test
    fun `divisaRepository retorna null si hay error de red`() = runTest {
        val api = mockk<ExternalApiService>()
        coEvery { api.obtenerTasasClp() } throws IOException("Timeout")

        val repo = DivisaRepositoryRetrofit(api)
        assertNull(repo.obtenerTasaUsd())
    }




}