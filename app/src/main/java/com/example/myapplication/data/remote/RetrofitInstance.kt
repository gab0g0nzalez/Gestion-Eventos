package com.example.myapplication.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton que contiene la configuración de Retrofit para la API externa
object RetrofitInstance {

    // Se instancia el servicio de la API una sola vez
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.API_EXTERNA_URL)                  // URL base de la API
            .addConverterFactory(GsonConverterFactory.create())  // Conversor JSON
            .build()
            .create(ApiService::class.java)                      // Implementa la interfaz ApiService
    }
}
