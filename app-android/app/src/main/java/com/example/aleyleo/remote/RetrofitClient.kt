package com.example.aleyleo.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Igual que el ejemplo del profesor: un único objeto que crea Retrofit una sola vez (by lazy).
// 10.0.2.2 es la dirección del computador visto desde el emulador (localhost del PC).
object RetrofitClient {

    const val BASE_URL = "http://10.0.2.2:8080/"

    // Token JWT de la sesión. Se llena al iniciar sesión o al abrir la app (desde la tabla sesion de Room).
    var token: String = ""

    // OkHttp es el "cartero" que usa Retrofit. El interceptor agrega el token a cada petición:
    // Authorization: Bearer <token>
    private val cliente by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val peticion = chain.request().newBuilder()
                if (token.isNotEmpty()) {
                    peticion.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(peticion.build())
            }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val api: AleYLeoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())   // JSON <-> data class
            .build()
            .create(AleYLeoApi::class.java)
    }
}
