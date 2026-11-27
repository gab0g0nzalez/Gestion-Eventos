package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.PantallaSecundaria
import com.example.myapplication.viewmodel.EventosExternosViewModel

/**
 * Catálogo de eventos externos (API REST opcional). Solo se consulta: ID, nombre, fecha,
 * comuna y organización. No se mezcla con los datos propios ni con los microservicios.
 */
@Composable
fun EventosExternosScreen(viewModel: EventosExternosViewModel, onAtras: () -> Unit = {}) {
    val eventos by viewModel.eventos.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) { viewModel.cargar() }

    PantallaSecundaria(titulo = "Eventos externos", onAtras = onAtras) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Integración opcional con un servicio de prueba (jsonplaceholder.typicode.com). " +
                        "Las fechas son ficticias. No es un requisito del caso ni una integración productiva.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            item {
                OutlinedButton(onClick = { viewModel.cargar() }, enabled = !cargando) { Text("Actualizar catálogo") }
            }
            error?.let { mensaje ->
                item { Text(mensaje, color = MaterialTheme.colorScheme.error) }
            }
            if (cargando) {
                item { Text("Cargando catálogo…") }
            } else if (eventos.isEmpty() && error == null) {
                item { Text("Sin eventos para mostrar.") }
            }
            items(eventos) { evento ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Evento: ${evento.nombre}", style = MaterialTheme.typography.titleMedium)
                        Text("ID del evento: ${evento.id}", style = MaterialTheme.typography.bodySmall)
                        Text("Fecha (ficticia): ${evento.fecha}", style = MaterialTheme.typography.bodyMedium)
                        Text("Comuna / ubicación: ${evento.comuna}", style = MaterialTheme.typography.bodyMedium)
                        Text("Organización: ${evento.organizacion}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
