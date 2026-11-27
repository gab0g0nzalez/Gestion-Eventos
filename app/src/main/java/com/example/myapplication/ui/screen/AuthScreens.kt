package com.example.myapplication.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.CampoTexto
import com.example.myapplication.ui.components.PantallaSecundaria
import com.example.myapplication.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    ui: AuthUiState,
    onEditar: ((AuthUiState) -> AuthUiState) -> Unit,
    onIngresar: () -> Unit,
    onIrRegistro: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Gestión de oportunidades", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Ingrese con una cuenta ficticia.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        CampoTexto(
            etiqueta = "Correo",
            valor = ui.loginCorreo,
            onCambio = { v -> onEditar { it.copy(loginCorreo = v, loginError = null) } },
            teclado = KeyboardType.Email
        )
        Spacer(Modifier.height(8.dp))
        CampoTexto(
            etiqueta = "Clave",
            valor = ui.loginClave,
            onCambio = { v -> onEditar { it.copy(loginClave = v, loginError = null) } },
            contrasena = true,
            teclado = KeyboardType.Password
        )
        ui.loginError?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onIngresar, modifier = Modifier.fillMaxWidth()) {
            Text("Ingresar")
        }
        TextButton(onClick = onIrRegistro, modifier = Modifier.fillMaxWidth()) {
            Text("Crear cuenta ficticia")
        }
        Text(
            "Cuenta de prueba: comercial@ejemplo.com / 123456",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
