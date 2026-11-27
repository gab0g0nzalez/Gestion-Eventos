package com.example.myapplication.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.viewmodel.UsuarioViewModel

/**
 * Resumen del registro (Guía 11): observa el mismo UsuarioViewModel y muestra los datos ingresados.
 * Los parámetros opcionales permiten confirmar la creación de la cuenta en el servidor.
 */
@Composable
fun ResumenScreen(
    viewModel: UsuarioViewModel,
    onConfirmar: (() -> Unit)? = null,
    onCorregir: (() -> Unit)? = null,
    error: String? = null,
    cargando: Boolean = false
) {
    val estado by viewModel.estado.collectAsState()

    Column(Modifier.safeDrawingPadding().padding(16.dp)) {
        Text("Resumen del Registro", style = MaterialTheme.typography.headlineMedium)
        Text("Nombre: ${estado.nombre}")
        Text("Correo: ${estado.correo}")
        Text("Dirección: ${estado.direccion}")
        Text("Área: ${estado.area}")
        Text("Contraseña: ${"*".repeat(estado.clave.length)}")
        Text("Términos: ${if (estado.aceptaTerminos) "Aceptados" else "No aceptados"}")

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }

        if (onConfirmar != null) {
            Row(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                if (onCorregir != null) {
                    OutlinedButton(onClick = onCorregir, enabled = !cargando) { Text("Corregir") }
                }
                Button(
                    onClick = onConfirmar,
                    enabled = !cargando,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(if (cargando) "Creando cuenta..." else "Confirmar y crear cuenta")
                }
            }
        }
    }
}
