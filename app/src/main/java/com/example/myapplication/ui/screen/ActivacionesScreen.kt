package com.example.myapplication.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.OportunidadResumen
import com.example.myapplication.domain.Activaciones
import com.example.myapplication.ui.components.Insignia
import com.example.myapplication.ui.components.PantallaSecundaria
import com.example.myapplication.viewmodel.HomeViewModel

/**
 * Módulo de gestión de activaciones: oportunidades que hay que coordinar (confirmar participación,
 * condiciones, responsable, evidencias) y las ya realizadas. El trabajo se hace en el detalle.
 */
@Composable
fun ActivacionesScreen(
    homeVm: HomeViewModel,
    onAtras: () -> Unit,
    onAbrir: (Long) -> Unit
) {
    val oportunidades by homeVm.oportunidades.collectAsState()
    val porCoordinar = Activaciones.porCoordinar(oportunidades)
    val realizadas = Activaciones.realizadas(oportunidades)

    PantallaSecundaria(titulo = "Gestión de activaciones", onAtras = onAtras) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Abra una oportunidad para confirmar la participación, registrar condiciones, asignar " +
                    "responsable, adjuntar evidencias y registrar el resultado.",
                style = MaterialTheme.typography.bodySmall
            )
            Text("Por coordinar (${porCoordinar.size})", style = MaterialTheme.typography.titleMedium)
            if (porCoordinar.isEmpty()) Text("No hay activaciones por coordinar.")
            porCoordinar.forEach { TarjetaActivacion(it, onAbrir) }

            Text("Realizadas (${realizadas.size})", style = MaterialTheme.typography.titleMedium)
            if (realizadas.isEmpty()) Text("Aún no hay activaciones realizadas.")
            realizadas.forEach { TarjetaActivacion(it, onAbrir) }
        }
    }
}

@Composable
private fun TarjetaActivacion(o: OportunidadResumen, onAbrir: (Long) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), onClick = { onAbrir(o.id) }) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Insignia(o.estado.etiqueta)
            Text(o.nombre, style = MaterialTheme.typography.titleSmall)
            Text(
                "${o.eventoNombre ?: "-"} · ${o.eventoFecha ?: "-"} · ${o.eventoComuna ?: "-"}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                "Responsable: ${o.responsableNombre ?: "Sin asignar"} · ${o.organizacionNombre ?: "-"}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
