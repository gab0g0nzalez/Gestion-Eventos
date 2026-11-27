package com.example.myapplication.data

import android.content.SharedPreferences

/** Dónde se recuerda quién inició sesión (solo el id del usuario, nunca la clave). */
interface SesionStore {
    fun leer(): Long
    fun guardar(id: Long)
    fun borrar()
}

class SharedPrefsSesionStore(private val prefs: SharedPreferences) : SesionStore {
    override fun leer(): Long = prefs.getLong(CLAVE, -1L)
    override fun guardar(id: Long) = prefs.edit().putLong(CLAVE, id).apply()
    override fun borrar() = prefs.edit().remove(CLAVE).apply()

    private companion object {
        const val CLAVE = "usuario_id"
    }
}
