package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.Repositorio

/** Fabrica simple para inyectar el repositorio en los ViewModels sin librerías adicionales (Hilt). */
class Fabrica(private val repo: Repositorio) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val vm: ViewModel = when (modelClass) {
            AuthViewModel::class.java -> AuthViewModel(repo)
            HomeViewModel::class.java -> HomeViewModel(repo)
            OportunidadViewModel::class.java -> OportunidadViewModel(repo)
            CatalogoViewModel::class.java -> CatalogoViewModel(repo)
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
        return vm as T
    }
}
