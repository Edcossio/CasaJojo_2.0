package com.example.jojoaplicacion.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 10.0.2.2 = localhost del PC desde el emulador. En celu físico: IP LAN del PC.
    private const val BASE_URL = "http://192.168.100.5:8080/"

    fun crear(token: () -> String?, onNoAutorizado: () -> Unit): CasaJojoApi {
        val http = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                android.util.Log.d("JOJO_NET", "Conectando a: ${request.url}")
                try {
                    chain.proceed(request)
                } catch (e: Exception) {
                    android.util.Log.e("JOJO_NET", "Fallo real de red: ${e.message}", e)
                    throw e
                }
            }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CasaJojoApi::class.java)
    }
}