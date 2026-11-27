package com.example.myapplication.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Clientes Retrofit de los tres microservicios (se crean una sola vez, al primer uso). */
object ServiciosRemotos {

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun retrofit(urlBase: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val usuarios: UsuariosApi by lazy { retrofit(ApiConfig.USUARIOS_URL).create(UsuariosApi::class.java) }
    val eventos: EventosApi by lazy { retrofit(ApiConfig.EVENTOS_URL).create(EventosApi::class.java) }
    val oportunidades: OportunidadesApi by lazy {
        retrofit(ApiConfig.OPORTUNIDADES_URL).create(OportunidadesApi::class.java)
    }
}
