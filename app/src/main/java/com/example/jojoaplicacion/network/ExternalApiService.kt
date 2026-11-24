package com.example.jojoaplicacion.network

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

data class TipoCambioResponseDto(
    val result: String,
    @SerializedName("base_code") val baseCode: String,
    val rates: Map<String, Double>
)

interface ExternalApiService {
    @GET("v6/latest/CLP")
    suspend fun obtenerTasasClp(): TipoCambioResponseDto
}

object ExternalRetrofitClient {
    private const val BASE_URL = "https://open.er-api.com/"

    fun crear(): ExternalApiService {
        val http = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalApiService::class.java)
    }
}