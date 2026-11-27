
package com.example.myapplication.ui.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.utils.QrScanner
import com.example.myapplication.viewmodel.QrViewModel

@Composable
fun QrScannerScreen(
    viewModel: QrViewModel,
    onQrRead: (String) -> Unit,
    hasCameraPermission: Boolean,
    permisoRechazado: Boolean = false,
    onRequestPermission: () -> Unit,
    onAbrirAjustes: () -> Unit = {}
) {
    val qrResult by viewModel.qrResult.observeAsState()
    val context = LocalContext.current

    var isScanning by remember { mutableStateOf(true) }
    var qrAlreadyProcessed by remember { mutableStateOf(false) }

    // Al entrar a la pantalla: limpiar el resultado de un escaneo anterior (el ViewModel
    // vive mientras la actividad viva, así que si no se limpia, la cámara nunca se abre)
    // y pedir el permiso automáticamente.
    LaunchedEffect(Unit) {
        viewModel.clearResult()
        if (!hasCameraPermission) {
            onRequestPermission()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!hasCameraPermission) {
            Text(
                text = "Permiso de cámara requerido",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = if (permisoRechazado)
                    "Rechazaste el permiso de cámara. Actívalo desde los ajustes de la app."
                else
                    "Para escanear códigos QR, necesitamos acceso a la cámara.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            if (permisoRechazado) {
                // Android no vuelve a mostrar el diálogo tras un rechazo: hay que ir a Ajustes
                Button(onClick = onAbrirAjustes) {
                    Text("Abrir ajustes de la app")
                }
            } else {
                Button(onClick = onRequestPermission) {
                    Text("Conceder permiso de cámara")
                }
            }

        } else if (qrResult == null && isScanning) {
            Text(
                text = "Escanea un código QR",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                QrScanner(
                    onQrCodeScanned = { qrContent ->
                        if (!qrAlreadyProcessed && qrContent.isNotBlank()) {
                            qrAlreadyProcessed = true
                            isScanning = false

                            viewModel.onQrDetected(qrContent)

                            Toast.makeText(
                                context,
                                "¡Código QR detectado!",
                                Toast.LENGTH_SHORT
                            ).show()

                            // Envía el contenido a AppNavigation.
                            onQrRead(qrContent)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Marco visual para centrar el código QR.
                Surface(
                    modifier = Modifier
                        .size(250.dp)
                        .align(Alignment.Center),
                    color = Color.Transparent,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(
                        2.dp,
                        MaterialTheme.colorScheme.primary
                    )
                ) {}
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Enfoca el código QR en el marco central.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "La cámara debería activarse automáticamente.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

        } else if (qrResult != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "QR detectado",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = qrResult?.content.orEmpty(),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.clearResult()
                        qrAlreadyProcessed = false
                        isScanning = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Escanear otro código QR")
                }
            }
        }
    }
}