package com.example.myapplication.ui.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.EvidenciaEntity
import com.example.myapplication.data.Perfil
import com.example.myapplication.data.remote.ApiConfig
import com.example.myapplication.domain.DatosCondiciones
import com.example.myapplication.domain.Permisos
import com.example.myapplication.data.PropuestaEntity
import com.example.myapplication.data.Prioridad
import com.example.myapplication.data.TipoAccion
import com.example.myapplication.data.UsuarioEntity
import com.example.myapplication.domain.DatosPropuesta
import com.example.myapplication.domain.DatosResultado
import com.example.myapplication.domain.DatosSeguimiento
import com.example.myapplication.ui.components.CampoTexto
import com.example.myapplication.ui.components.ConfirmarEliminacion
import com.example.myapplication.ui.components.PantallaSecundaria
import com.example.myapplication.ui.components.SelectorDesplegable
import com.example.myapplication.ui.components.TarjetaInfo
import com.example.myapplication.ui.components.pesos
import com.example.myapplication.viewmodel.CatalogoViewModel
import com.example.myapplication.viewmodel.OportunidadViewModel

@Composable
fun OportunidadDetalleScreen(
    id: Long,
    qrContent: String?,
    onQrContentConsumed: () -> Unit,
    opVm: OportunidadViewModel,
    catVm: CatalogoViewModel,
    perfil: Perfil?,
    onAtras: () -> Unit,
    onEditar: (Long) -> Unit
) {
    LaunchedEffect(id) { opVm.seleccionar(id) }
    val contexto = LocalContext.current
    val evidencias by opVm.evidencias.collectAsState()

    // Adjuntar fotos o documentos desde el dispositivo (módulo de gestión de activaciones)
    fun adjuntar(uri: Uri?) {
        if (uri == null) return
        val archivo = leerArchivo(contexto, uri)
        if (archivo == null) {
            Toast.makeText(contexto, "No se pudo leer el archivo o supera los 10 MB", Toast.LENGTH_LONG).show()
        } else {
            opVm.adjuntarEvidencia(id, archivo.nombre, archivo.tipo, archivo.contenido)
        }
    }
    val selectorFoto = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { adjuntar(it) }
    val selectorDocumento = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { adjuntar(it) }

    val oportunidad by opVm.oportunidad.collectAsState()
    val seguimientos by opVm.seguimientos.collectAsState()
    val propuestas by opVm.propuestas.collectAsState()
    val historial by opVm.historial.collectAsState()
    val resultado by opVm.resultado.collectAsState()
    val eventos by catVm.eventos.collectAsState()
    val contactos by catVm.contactos.collectAsState()
    val usuarios by catVm.usuarios.collectAsState()

    var dialogo by remember { mutableStateOf<String?>(null) }
    var propuestaARespender by remember { mutableStateOf<PropuestaEntity?>(null) }
    var confirmarEliminar by remember { mutableStateOf(false) }

    if (confirmarEliminar) {
        ConfirmarEliminacion(
            titulo = "Eliminar oportunidad",
            mensaje = "Se eliminarán también su seguimiento, propuestas, historial y resultado. Esta acción no se puede deshacer.",
            onConfirmar = {
                confirmarEliminar = false
                opVm.eliminarOportunidad(id, onAtras)
            },
            onCancelar = { confirmarEliminar = false }
        )
    }

    PantallaSecundaria(titulo = "Detalle de oportunidad", onAtras = onAtras) { padding ->
        val actual = oportunidad
        if (actual == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@PantallaSecundaria
        }

        val evento = eventos.find { it.id == actual.eventoId }
        val contacto = contactos.find { it.id == actual.contactoId }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaInfo(actual.nombre) {
                Text("Tipo: ${actual.tipo.etiqueta}")
                Text("Descripción: ${actual.descripcion.ifBlank { "-" }}")
                Text("Fuente: ${actual.fuenteInformacion.ifBlank { "-" }}")
                Text("Detectada: ${actual.fechaDeteccion} · Última actualización: ${actual.fechaUltimaActualizacion}")
                Text("Evento: ${evento?.nombre ?: "-"} (${evento?.fechaInicio ?: "-"}, ${evento?.comuna ?: "-"})")
                Text("Contacto: ${contacto?.let { "${it.nombre} · ${it.cargo}" } ?: "Sin contacto"}")
                Text("Potencial: ${actual.potencialComercial}/5 · Afinidad con el público: ${actual.afinidadPublico}/5")
                Text("Observaciones: ${actual.observaciones.ifBlank { "-" }}")
                if (Permisos.puedeRegistrar(perfil)) {
                    OutlinedButton(onClick = { onEditar(actual.id) }) { Text("Modificar datos") }
                    OutlinedButton(onClick = { confirmarEliminar = true }) { Text("Eliminar oportunidad") }
                }
            }

            // Ejecutivo comercial y supervisor: cambian el estado y registran gestiones
            TarjetaInfo("Gestión comercial") {
                if (Permisos.puedeGestionar(perfil)) {
                    SelectorDesplegable(
                        etiqueta = "Estado",
                        opciones = EstadoOportunidad.entries,
                        seleccionado = actual.estado,
                        etiquetaDe = { it.etiqueta },
                        onSeleccion = { opVm.cambiarEstado(actual.id, it) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { dialogo = "seguimiento" }, modifier = Modifier.weight(1f)) {
                            Text("Seguimiento")
                        }
                        Button(onClick = { dialogo = "propuesta" }, modifier = Modifier.weight(1f)) {
                            Text("Propuesta")
                        }
                    }
                } else {
                    Text("Estado: ${actual.estado.etiqueta}")
                    Text("Prioridad: ${actual.prioridad.etiqueta}")
                    Text("Responsable: ${usuarios.find { it.id == actual.responsableId }?.nombre ?: "Sin asignar"}")
                    Text("Su perfil solo consulta; los cambios los hacen el ejecutivo o el supervisor.", style = MaterialTheme.typography.bodySmall)
                }
            }

            // Supervisor: evalúa, ajusta prioridad y reasigna responsable
            if (Permisos.puedeSupervisar(perfil)) {
                TarjetaInfo("Supervisión y prioridades") {
                    SelectorDesplegable(
                        etiqueta = "Prioridad",
                        opciones = Prioridad.entries,
                        seleccionado = actual.prioridad,
                        etiquetaDe = { it.etiqueta },
                        onSeleccion = { opVm.cambiarPrioridad(actual.id, it) }
                    )
                    SelectorDesplegable<UsuarioEntity?>(
                        etiqueta = "Responsable",
                        opciones = listOf<UsuarioEntity?>(null) + usuarios,
                        seleccionado = usuarios.find { it.id == actual.responsableId },
                        etiquetaDe = { it?.nombre ?: "Sin asignar" },
                        onSeleccion = { opVm.asignarResponsable(actual.id, it?.id) }
                    )
                }
            }

            // Módulo de gestión de activaciones (disponible para todos los perfiles)
            if (Permisos.puedeUsarActivaciones(perfil)) {
                TarjetaInfo("Gestión de activaciones") {
                    Text("Coordinar participación", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Espacios: ${evento?.espaciosDisponibles ?: "-"} · Costo: ${evento?.let { pesos(it.costoReferencial) } ?: "-"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Requisitos: ${evento?.requisitos?.ifBlank { "-" } ?: "-"}", style = MaterialTheme.typography.bodySmall)
                    Text("Condiciones: ${evento?.condicionesParticipacion?.ifBlank { "-" } ?: "-"}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { opVm.confirmarParticipacion(actual.id) },
                            enabled = actual.estado != EstadoOportunidad.PARTICIPACION_CONFIRMADA,
                            modifier = Modifier.weight(1f)
                        ) { Text(if (actual.estado == EstadoOportunidad.PARTICIPACION_CONFIRMADA) "Confirmada" else "Confirmar participación") }
                        OutlinedButton(
                            onClick = { dialogo = "condiciones" },
                            enabled = evento != null,
                            modifier = Modifier.weight(1f)
                        ) { Text("Registrar condiciones") }
                    }
                    if (!Permisos.puedeSupervisar(perfil)) {
                        SelectorDesplegable<UsuarioEntity?>(
                            etiqueta = "Responsable de la activación",
                            opciones = listOf<UsuarioEntity?>(null) + usuarios,
                            seleccionado = usuarios.find { it.id == actual.responsableId },
                            etiquetaDe = { it?.nombre ?: "Sin asignar" },
                            onSeleccion = { opVm.asignarResponsable(actual.id, it?.id) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { selectorFoto.launch("image/*") }, modifier = Modifier.weight(1f)) {
                            Text("Adjuntar foto")
                        }
                        OutlinedButton(onClick = { selectorDocumento.launch("*/*") }, modifier = Modifier.weight(1f)) {
                            Text("Adjuntar documento")
                        }
                    }
                    HorizontalDivider()
                    Text("Registrar resultados", style = MaterialTheme.typography.titleSmall)
                    Button(onClick = { dialogo = "resultado" }, modifier = Modifier.fillMaxWidth()) {
                        Text("Registrar resultado de activación")
                    }
                }
            }

            TarjetaInfo("Seguimientos (${seguimientos.size})") {
                if (seguimientos.isEmpty()) Text("Sin seguimientos registrados.")
                seguimientos.forEach { s ->
                    Text("${s.fecha} ${s.hora} · ${s.tipoAccion.etiqueta}", style = MaterialTheme.typography.labelLarge)
                    Text("Resultado: ${s.resultado}")
                    s.fechaProximoSeguimiento?.let {
                        Text("Próximo: $it · ${s.proximaAccion.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall)
                    }
                    HorizontalDivider()
                }
            }

            TarjetaInfo("Propuestas (${propuestas.size})") {
                if (propuestas.isEmpty()) Text("Sin propuestas enviadas.")
                propuestas.forEach { p ->
                    Text("Enviada ${p.fechaEnvio}: ${p.descripcion}")
                    Text("Costo referencial: ${pesos(p.costoReferencial)}", style = MaterialTheme.typography.bodySmall)
                    if (p.respondida) {
                        Text("Respuesta: ${p.respuesta}")
                    } else {
                        OutlinedButton(onClick = {
                            propuestaARespender = p
                            dialogo = "respuesta"
                        }) { Text("Registrar respuesta") }
                    }
                    HorizontalDivider()
                }
            }

            TarjetaInfo("Resultado de la activación") {
                val r = resultado
                if (r == null) {
                    Text("Sin resultado registrado.")
                } else {
                    Text("Fecha: ${r.fechaRealizacion} · Estado final: ${r.estadoFinal}")
                    Text("Asistentes: ${r.cantidadAsistentes} · Contactos generados: ${r.contactosGenerados}")
                    Text("Personas interesadas: ${r.personasInteresadas} · Inscripciones: ${r.inscripciones}")
                    Text("Evaluación: ${r.evaluacion.ifBlank { "-" }}")
                    Text("Aprendizajes: ${r.aprendizajes.ifBlank { "-" }}")
                }
            }

            TarjetaInfo("Evidencias (${evidencias.size})") {
                if (evidencias.isEmpty()) Text("Sin fotos ni documentos adjuntos.")
                evidencias.forEach { ev ->
                    Text(ev.nombreArchivo, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${ev.tipoContenido} · ${tamanoLegible(ev.tamano)} · ${ev.fecha}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row {
                        TextButton(onClick = { abrirEvidencia(contexto, ev) }) { Text("Abrir") }
                        if (Permisos.puedeUsarActivaciones(perfil)) {
                            TextButton(onClick = { opVm.eliminarEvidencia(ev.id) }) { Text("Eliminar") }
                        }
                    }
                    HorizontalDivider()
                }
            }

            TarjetaInfo("Historial (${historial.size})") {
                if (historial.isEmpty()) Text("Sin movimientos.")
                historial.forEach { h ->
                    Text("${h.fecha} · ${h.descripcion}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        when (dialogo) {
            "seguimiento" -> DialogoSeguimiento(
                oportunidadId = actual.id,
                onGuardar = { opVm.registrarSeguimiento(it) },
                onCerrar = { dialogo = null }
            )
            "propuesta" -> DialogoPropuesta(
                oportunidadId = actual.id,
                onGuardar = { opVm.registrarPropuesta(it) },
                onCerrar = { dialogo = null }
            )
            "resultado" -> DialogoResultado(
                oportunidadId = actual.id,
                onGuardar = { opVm.guardarResultado(it) },
                onCerrar = { dialogo = null }
            )
            "condiciones" -> evento?.let { ev ->
                DialogoCondiciones(
                    inicial = DatosCondiciones(
                        eventoId = ev.id,
                        fechaInicio = ev.fechaInicio,
                        fechaTermino = ev.fechaTermino,
                        espacios = ev.espaciosDisponibles.toString(),
                        costo = ev.costoReferencial.toString(),
                        requisitos = ev.requisitos,
                        condiciones = ev.condicionesParticipacion
                    ),
                    onGuardar = { opVm.guardarCondiciones(it) },
                    onCerrar = { dialogo = null }
                )
            }
            "respuesta" -> propuestaARespender?.let { propuesta ->
                DialogoRespuesta(
                    onGuardar = { texto -> opVm.responderPropuesta(propuesta, texto) },
                    onCerrar = { dialogo = null }
                )
            }
        }
    }
}

@Composable
private fun DialogoSeguimiento(
    oportunidadId: Long,
    onGuardar: (DatosSeguimiento) -> Map<String, String>,
    onCerrar: () -> Unit
) {
    var d by remember { mutableStateOf(DatosSeguimiento(oportunidadId = oportunidadId)) }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Registrar seguimiento") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectorDesplegable("Tipo de acción", TipoAccion.entries, d.tipo, { it.etiqueta }, { d = d.copy(tipo = it) })
                CampoTexto("Fecha (AAAA-MM-DD)", d.fecha, { d = d.copy(fecha = it) }, error = errores["fecha"])
                CampoTexto("Hora (HH:MM)", d.hora, { d = d.copy(hora = it) }, error = errores["hora"])
                CampoTexto("Resultado", d.resultado, { d = d.copy(resultado = it) }, error = errores["resultado"], lineas = 2)
                CampoTexto("Próxima acción", d.proximaAccion, { d = d.copy(proximaAccion = it) })
                CampoTexto(
                    "Fecha próximo seguimiento (AAAA-MM-DD)", d.fechaProximoSeguimiento,
                    { d = d.copy(fechaProximoSeguimiento = it) }, error = errores["fechaProximoSeguimiento"]
                )
                CampoTexto("Observaciones", d.observaciones, { d = d.copy(observaciones = it) }, lineas = 2)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onGuardar(d)
                if (e.isEmpty()) onCerrar() else errores = e
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
private fun DialogoPropuesta(
    oportunidadId: Long,
    onGuardar: (DatosPropuesta) -> Map<String, String>,
    onCerrar: () -> Unit
) {
    var d by remember { mutableStateOf(DatosPropuesta(oportunidadId = oportunidadId)) }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Registrar propuesta enviada") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoTexto("Fecha de envío (AAAA-MM-DD)", d.fechaEnvio, { d = d.copy(fechaEnvio = it) }, error = errores["fechaEnvio"])
                CampoTexto("Descripción de la propuesta", d.descripcion, { d = d.copy(descripcion = it) }, error = errores["descripcion"], lineas = 2)
                CampoTexto("Condiciones de participación", d.condiciones, { d = d.copy(condiciones = it) }, lineas = 2)
                CampoTexto("Costo referencial ficticio (pesos)", d.costo, { d = d.copy(costo = it) }, error = errores["costo"], teclado = KeyboardType.Number)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onGuardar(d)
                if (e.isEmpty()) onCerrar() else errores = e
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
private fun DialogoResultado(
    oportunidadId: Long,
    onGuardar: (DatosResultado) -> Map<String, String>,
    onCerrar: () -> Unit
) {
    var d by remember { mutableStateOf(DatosResultado(oportunidadId = oportunidadId)) }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Registrar resultado ficticio") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoTexto("Fecha de realización (AAAA-MM-DD)", d.fechaRealizacion, { d = d.copy(fechaRealizacion = it) }, error = errores["fechaRealizacion"])
                CampoTexto("Estado final", d.estadoFinal, { d = d.copy(estadoFinal = it) }, error = errores["estadoFinal"])
                CampoTexto("Asistentes estimados", d.asistentes, { d = d.copy(asistentes = it) }, error = errores["asistentes"], teclado = KeyboardType.Number)
                CampoTexto("Contactos generados", d.contactos, { d = d.copy(contactos = it) }, error = errores["contactos"], teclado = KeyboardType.Number)
                CampoTexto("Personas interesadas", d.interesadas, { d = d.copy(interesadas = it) }, error = errores["interesadas"], teclado = KeyboardType.Number)
                CampoTexto("Inscripciones", d.inscripciones, { d = d.copy(inscripciones = it) }, error = errores["inscripciones"], teclado = KeyboardType.Number)
                CampoTexto("Observaciones del equipo", d.observaciones, { d = d.copy(observaciones = it) }, lineas = 2)
                CampoTexto("Evaluación general", d.evaluacion, { d = d.copy(evaluacion = it) }, lineas = 2)
                CampoTexto("Aprendizajes para futuras activaciones", d.aprendizajes, { d = d.copy(aprendizajes = it) }, lineas = 2)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = d.cerrar, onCheckedChange = { d = d.copy(cerrar = it) })
                    Text("Cerrar oportunidad (activación realizada)")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onGuardar(d)
                if (e.isEmpty()) onCerrar() else errores = e
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
private fun DialogoRespuesta(
    onGuardar: (String) -> Map<String, String>,
    onCerrar: () -> Unit
) {
    var texto by remember { mutableStateOf("") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Respuesta a la propuesta") },
        text = {
            CampoTexto(
                "Respuesta recibida (ficticia)", texto, { texto = it },
                error = errores["respuesta"], lineas = 2
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onGuardar(texto)
                if (e.isEmpty()) onCerrar() else errores = e
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}


@Composable
private fun DialogoCondiciones(
    inicial: DatosCondiciones,
    onGuardar: (DatosCondiciones) -> Map<String, String>,
    onCerrar: () -> Unit
) {
    var d by remember { mutableStateOf(inicial) }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Condiciones de participación") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CampoTexto("Fecha de inicio (AAAA-MM-DD)", d.fechaInicio, { d = d.copy(fechaInicio = it) }, error = errores["fechaInicio"])
                CampoTexto("Fecha de término (AAAA-MM-DD)", d.fechaTermino, { d = d.copy(fechaTermino = it) }, error = errores["fechaTermino"])
                CampoTexto("Espacios disponibles", d.espacios, { d = d.copy(espacios = it) }, error = errores["espacios"], teclado = KeyboardType.Number)
                CampoTexto("Costo referencial ficticio (pesos)", d.costo, { d = d.copy(costo = it) }, error = errores["costo"], teclado = KeyboardType.Number)
                CampoTexto("Requisitos", d.requisitos, { d = d.copy(requisitos = it) }, lineas = 2)
                CampoTexto("Condiciones de participación", d.condiciones, { d = d.copy(condiciones = it) }, lineas = 2)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onGuardar(d)
                if (e.isEmpty()) onCerrar() else errores = e
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

private const val MAXIMO_BYTES = 10L * 1024 * 1024

private class ArchivoLeido(val nombre: String, val tipo: String, val contenido: ByteArray)

/** Lee el archivo elegido por el usuario; devuelve null si no se puede leer o supera los 10 MB. */
private fun leerArchivo(contexto: Context, uri: Uri): ArchivoLeido? {
    val resolver = contexto.contentResolver
    var nombre = "archivo"
    var tamano = -1L
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
        if (c.moveToFirst()) {
            c.getString(0)?.let { nombre = it }
            if (!c.isNull(1)) tamano = c.getLong(1)
        }
    }
    if (tamano > MAXIMO_BYTES) return null
    val tipo = resolver.getType(uri) ?: "application/octet-stream"
    val bytes: ByteArray? = try {
        resolver.openInputStream(uri)?.use { it.readBytes() }
    } catch (e: Exception) {
        null
    }
    if (bytes == null) return null
    if (bytes.size > MAXIMO_BYTES) return null
    return ArchivoLeido(nombre, tipo, bytes)
}

private fun abrirEvidencia(contexto: Context, evidencia: EvidenciaEntity) {
    try {
        contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ApiConfig.urlArchivoEvidencia(evidencia.id))))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(contexto, "No hay una aplicación para abrir este archivo", Toast.LENGTH_LONG).show()
    }
}

private fun tamanoLegible(bytes: Long): String = when {
    bytes >= 1024 * 1024 -> "%.1f MB".format(java.util.Locale.US, bytes / (1024.0 * 1024.0))
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}
