package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.EventoExterno
import com.example.myapplication.data.remote.ErroresRed
import com.example.myapplication.repository.EventosExternosRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Catálogo de eventos externos: solo consulta, sin tocar los datos propios de la app. */
open class EventosExternosViewModel(
    private val repository: EventosExternosRepository = EventosExternosRepository()
) : ViewModel() {

    private val _eventos = MutableStateFlow<List<EventoExterno>>(emptyList())
    open val eventos: StateFlow<List<EventoExterno>> = _eventos.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    open val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    open val error: StateFlow<String?> = _error.asStateFlow()

    open fun cargar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _eventos.value = repository.catalogo()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = ErroresRed.mensaje(e)
            }
            _cargando.value = false
        }
    }
}
