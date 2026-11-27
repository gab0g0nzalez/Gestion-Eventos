package com.example.myapplication.data.remote

/**
 * Direcciones de los servicios. Cada URL base debe terminar en "/".
 *
 * - Emulador de Android Studio: 10.0.2.2 es el computador donde corren los microservicios.
 * - Celular físico: reemplace 10.0.2.2 por la IP local del computador (por ejemplo 192.168.1.50)
 *   y conecte ambos a la misma red WiFi.
 */
object ApiConfig {
    private const val HOST = "10.0.2.2"

    const val USUARIOS_URL = "http://$HOST:8081/"
    const val EVENTOS_URL = "http://$HOST:8082/"
    const val OPORTUNIDADES_URL = "http://$HOST:8083/"

    /** Dirección para abrir el archivo de una evidencia (foto o documento) guardada en el servidor. */
    fun urlArchivoEvidencia(id: Long) = "${OPORTUNIDADES_URL}api/evidencias/$id/archivo"

    /** API pública externa (no pertenece al sistema): JSONPlaceholder. */
    const val API_EXTERNA_URL = "https://jsonplaceholder.typicode.com/"

    /** Cada cuántos milisegundos la app vuelve a consultar los microservicios mientras está abierta. */
    const val INTERVALO_SINCRONIZACION_MS = 10_000L
}
