package com.example.jojoaplicacion.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    //tu IP Elástica de AWS EC2
    private const val BASE_URL = "http://107.23.146.94:8080/"

    fun crear(token: () -> String?, onNoAutorizado: () -> Unit): CasaJojoApi {
        val http = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(token, onNoAutorizado))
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
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CasaJojoApi::class.java)
    }
}