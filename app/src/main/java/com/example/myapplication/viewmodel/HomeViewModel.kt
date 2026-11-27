package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Repositorio
import com.example.myapplication.data.OportunidadResumen
import com.example.myapplication.domain.Alerta
import com.example.myapplication.domain.Supervision
import com.example.myapplication.domain.ResumenSupervision
import com.example.myapplication.domain.Indicadores
import com.example.myapplication.domain.ResumenIndicadores
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Datos del panel de inicio: indicadores y alertas. */
class HomeViewModel(repo: Repositorio) : ViewModel() {

    val indicadores: StateFlow<ResumenIndicadores> = repo.observarOportunidadesEntidades()
        .map { Indicadores.calcular(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResumenIndicadores())

    val alertas: StateFlow<List<Alerta>> = repo.observarAlertas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Servicios que no respondieron en la última sincronización; la pantalla de inicio los muestra. */
    val sinConexion: StateFlow<List<String>> = repo.serviciosSinConexion

    private val resumen = repo.observarResumenOportunidades()

    /** Panel de supervisión: carga por responsable, oportunidades sin responsable y alta prioridad. */
    val supervision: StateFlow<ResumenSupervision> = resumen
        .map { Supervision.calcular(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResumenSupervision())

    /** Lista completa (la usan los módulos de supervisión y de activaciones). */
    val oportunidades: StateFlow<List<OportunidadResumen>> = resumen
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
