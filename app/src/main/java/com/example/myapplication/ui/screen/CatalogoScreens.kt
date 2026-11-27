package com.example.myapplication.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.AreaContacto
import com.example.myapplication.data.ContactoEntity
import com.example.myapplication.data.Eliminacion
import com.example.myapplication.data.EventoEntity
import com.example.myapplication.data.OrganizacionEntity
import com.example.myapplication.data.MedioContacto
import com.example.myapplication.data.TipoOportunidad
import com.example.myapplication.data.TipoOrganizacion
import com.example.myapplication.domain.DatosContacto
import com.example.myapplication.domain.DatosEvento
import com.example.myapplication.domain.DatosOrganizacion
import com.example.myapplication.domain.aDatos
import androidx.compose.foundation.layout.Row
import com.example.myapplication.ui.components.AvisoNoEliminable
import com.example.myapplication.ui.components.CampoTexto
import com.example.myapplication.ui.components.ConfirmarEliminacion
import com.example.myapplication.ui.components.PantallaSecundaria
import com.example.myapplication.ui.components.SelectorDesplegable
import com.example.myapplication.viewmodel.CatalogoViewModel

// ---------- Eventos ----------

@Composable
fun EventosScreen(
    catVm: CatalogoViewModel,
    onAtras: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Long) -> Unit = {}
) {
    val eventos by catVm.eventos.collectAsState()
    val organizaciones by catVm.organizaciones.collectAsState()
    var aEliminar by remember { mutableStateOf<EventoEntity?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }

    PantallaSecundaria(titulo = "Eventos", onAtras = onAtras) { padding ->
        aEliminar?.let { evento ->
            ConfirmarEliminacion(
                titulo = "Eliminar evento",
                mensaje = "¿Eliminar \"${evento.nombre}\"? Esta acción no se puede deshacer.",
                onConfirmar = {
                    aEliminar = null
                    catVm.eliminarEvento(evento.id) { r ->
                        if (r is Eliminacion.Bloqueada) aviso = r.motivo
                    }
                },
                onCancelar = { aEliminar = null }
            )
        }
        aviso?.let { motivo -> AvisoNoEliminable(motivo) { aviso = null } }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            item {
                Button(onClick = onNuevo, modifier = Modifier.fillMaxWidth()) { Text("Registrar evento") }
            }
            if (eventos.isEmpty()) {
                item { Text("Sin eventos registrados.") }
            }
            items(eventos, key = { it.id }) { e ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(e.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("${e.tipo.etiqueta} · ${e.fechaInicio} ${e.horario}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${e.ubicacion}, ${e.comuna}, ${e.region}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Organización: ${organizaciones.find { it.id == e.organizacionId }?.nombre ?: "-"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Público esperado: ${e.publicoEsperado} · Asistentes estimados: ${e.cantidadAsistentes}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("Condiciones: ${e.condicionesParticipacion}", style = MaterialTheme.typography.bodySmall)
                        Row {
                            TextButton(onClick = { onEditar(e.id) }) { Text("Editar") }
                            TextButton(onClick = { aEliminar = e }) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventoFormScreen(catVm: CatalogoViewModel, id: Long = 0L, onGuardado: () -> Unit, onAtras: () -> Unit) {
    val organizaciones by catVm.organizaciones.collectAsState()
    val eventos by catVm.eventos.collectAsState()
    var d by remember { mutableStateOf(DatosEvento()) }
    var cargado by remember { mutableStateOf(id == 0L) }
    // Al editar, el formulario se llena una sola vez con el registro guardado.
    LaunchedEffect(eventos) {
        if (!cargado) eventos.find { it.id == id }?.let { d = it.aDatos(); cargado = true }
    }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    PantallaSecundaria(titulo = if (id == 0L) "Nuevo evento" else "Editar evento", onAtras = onAtras) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CampoTexto("Nombre del evento", d.nombre, { d = d.copy(nombre = it) }, error = errores["nombre"])
            SelectorDesplegable("Tipo", TipoOportunidad.entries, d.tipo, { it.etiqueta }, { d = d.copy(tipo = it) })
            CampoTexto("Descripción", d.descripcion, { d = d.copy(descripcion = it) }, lineas = 2)
            CampoTexto("Fecha de inicio (AAAA-MM-DD)", d.fechaInicio, { d = d.copy(fechaInicio = it) }, error = errores["fechaInicio"])
            CampoTexto("Fecha de término (AAAA-MM-DD)", d.fechaTermino, { d = d.copy(fechaTermino = it) }, error = errores["fechaTermino"])
            CampoTexto("Horario (HH:MM-HH:MM)", d.horario, { d = d.copy(horario = it) }, error = errores["horario"])
            CampoTexto("Dirección o ubicación general (ficticia)", d.ubicacion, { d = d.copy(ubicacion = it) }, error = errores["ubicacion"])
            CampoTexto("Comuna", d.comuna, { d = d.copy(comuna = it) }, error = errores["comuna"])
            CampoTexto("Región", d.region, { d = d.copy(region = it) }, error = errores["region"])
            SelectorDesplegable(
                etiqueta = "Organización responsable",
                opciones = organizaciones,
                seleccionado = organizaciones.find { it.id == d.organizacionId },
                etiquetaDe = { it.nombre },
                onSeleccion = { d = d.copy(organizacionId = it.id) },
                error = errores["organizacion"],
                textoVacio = "Seleccionar organización"
            )
            CampoTexto("Público esperado", d.publicoEsperado, { d = d.copy(publicoEsperado = it) })
            CampoTexto("Público objetivo", d.publicoObjetivo, { d = d.copy(publicoObjetivo = it) })
            CampoTexto("Cantidad estimada de asistentes", d.asistentes, { d = d.copy(asistentes = it) }, error = errores["asistentes"], teclado = KeyboardType.Number)
            CampoTexto("Condiciones de participación", d.condiciones, { d = d.copy(condiciones = it) }, lineas = 2)
            CampoTexto("Requisitos", d.requisitos, { d = d.copy(requisitos = it) }, lineas = 2)
            CampoTexto("Costo referencial ficticio (pesos)", d.costo, { d = d.copy(costo = it) }, error = errores["costo"], teclado = KeyboardType.Number)
            CampoTexto("Espacios disponibles", d.espacios, { d = d.copy(espacios = it) }, error = errores["espacios"], teclado = KeyboardType.Number)
            CampoTexto("Observaciones", d.observaciones, { d = d.copy(observaciones = it) }, lineas = 2)
            Button(
                onClick = {
                    val e = catVm.guardarEvento(d, id)
                    if (e.isEmpty()) onGuardado() else errores = e
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar evento") }
        }
    }
}

// ---------- Organizaciones ----------

@Composable
fun OrganizacionesScreen(
    catVm: CatalogoViewModel,
    onAtras: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Long) -> Unit = {}
) {
    val organizaciones by catVm.organizaciones.collectAsState()
    var aEliminar by remember { mutableStateOf<OrganizacionEntity?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }

    PantallaSecundaria(titulo = "Organizaciones", onAtras = onAtras) { padding ->
        aEliminar?.let { org ->
            ConfirmarEliminacion(
                titulo = "Eliminar organización",
                mensaje = "¿Eliminar \"${org.nombre}\"? Esta acción no se puede deshacer.",
                onConfirmar = {
                    aEliminar = null
                    catVm.eliminarOrganizacion(org.id) { r ->
                        if (r is Eliminacion.Bloqueada) aviso = r.motivo
                    }
                },
                onCancelar = { aEliminar = null }
            )
        }
        aviso?.let { motivo -> AvisoNoEliminable(motivo) { aviso = null } }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            item {
                Button(onClick = onNuevo, modifier = Modifier.fillMaxWidth()) { Text("Registrar organización") }
            }
            if (organizaciones.isEmpty()) {
                item { Text("Sin organizaciones registradas.") }
            }
            items(organizaciones, key = { it.id }) { o ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(o.nombre, style = MaterialTheme.typography.titleMedium)
                        Text("${o.tipo.etiqueta} · ${o.rubro}", style = MaterialTheme.typography.bodySmall)
                        Text("${o.comuna}, ${o.region}", style = MaterialTheme.typography.bodySmall)
                        Text("Público asociado: ${o.publicoAsociado}", style = MaterialTheme.typography.bodySmall)
                        Row {
                            TextButton(onClick = { onEditar(o.id) }) { Text("Editar") }
                            TextButton(onClick = { aEliminar = o }) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrganizacionFormScreen(catVm: CatalogoViewModel, id: Long = 0L, onGuardado: () -> Unit, onAtras: () -> Unit) {
    val organizaciones by catVm.organizaciones.collectAsState()
    var d by remember { mutableStateOf(DatosOrganizacion()) }
    var cargado by remember { mutableStateOf(id == 0L) }
    LaunchedEffect(organizaciones) {
        if (!cargado) organizaciones.find { it.id == id }?.let { d = it.aDatos(); cargado = true }
    }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    PantallaSecundaria(titulo = if (id == 0L) "Nueva organización" else "Editar organización", onAtras = onAtras) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Use nombres ficticios o autorizados.", style = MaterialTheme.typography.bodySmall)
            CampoTexto("Nombre ficticio o autorizado", d.nombre, { d = d.copy(nombre = it) }, error = errores["nombre"])
            SelectorDesplegable("Tipo de organización", TipoOrganizacion.entries, d.tipo, { it.etiqueta }, { d = d.copy(tipo = it) })
            CampoTexto("Rubro", d.rubro, { d = d.copy(rubro = it) }, error = errores["rubro"])
            CampoTexto("Comuna", d.comuna, { d = d.copy(comuna = it) }, error = errores["comuna"])
            CampoTexto("Región", d.region, { d = d.copy(region = it) }, error = errores["region"])
            CampoTexto("Sitio web ficticio o público (opcional)", d.sitioWeb, { d = d.copy(sitioWeb = it) })
            CampoTexto("Público asociado", d.publicoAsociado, { d = d.copy(publicoAsociado = it) })
            CampoTexto("Observaciones", d.observaciones, { d = d.copy(observaciones = it) }, lineas = 2)
            Button(
                onClick = {
                    val e = catVm.guardarOrganizacion(d, id)
                    if (e.isEmpty()) onGuardado() else errores = e
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar organización") }
        }
    }
}

// ---------- Contactos ----------

@Composable
fun ContactosScreen(
    catVm: CatalogoViewModel,
    onAtras: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Long) -> Unit = {}
) {
    val contactos by catVm.contactos.collectAsState()
    val organizaciones by catVm.organizaciones.collectAsState()
    var aEliminar by remember { mutableStateOf<ContactoEntity?>(null) }
    var aviso by remember { mutableStateOf<String?>(null) }

    PantallaSecundaria(titulo = "Contactos", onAtras = onAtras) { padding ->
        aEliminar?.let { contacto ->
            ConfirmarEliminacion(
                titulo = "Eliminar contacto",
                mensaje = "¿Eliminar a \"${contacto.nombre}\"? Esta acción no se puede deshacer.",
                onConfirmar = {
                    aEliminar = null
                    catVm.eliminarContacto(contacto.id) { r ->
                        if (r is Eliminacion.Bloqueada) aviso = r.motivo
                    }
                },
                onCancelar = { aEliminar = null }
            )
        }
        aviso?.let { motivo -> AvisoNoEliminable(motivo) { aviso = null } }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            item {
                Button(onClick = onNuevo, modifier = Modifier.fillMaxWidth()) { Text("Registrar contacto") }
            }
            if (contactos.isEmpty()) {
                item { Text("Sin contactos registrados.") }
            }
            items(contactos, key = { it.id }) { c ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(c.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${c.cargo} · ${c.area.etiqueta}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Organización: ${organizaciones.find { it.id == c.organizacionId }?.nombre ?: "-"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Medio preferido: ${c.medioPreferido.etiqueta} · ${c.correo.ifBlank { c.telefono }}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Último contacto: ${c.fechaUltimoContacto ?: "sin registro"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row {
                            TextButton(onClick = { onEditar(c.id) }) { Text("Editar") }
                            TextButton(onClick = { aEliminar = c }) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactoFormScreen(catVm: CatalogoViewModel, id: Long = 0L, onGuardado: () -> Unit, onAtras: () -> Unit) {
    val organizaciones by catVm.organizaciones.collectAsState()
    val contactos by catVm.contactos.collectAsState()
    var d by remember { mutableStateOf(DatosContacto()) }
    var cargado by remember { mutableStateOf(id == 0L) }
    LaunchedEffect(contactos) {
        if (!cargado) contactos.find { it.id == id }?.let { d = it.aDatos(); cargado = true }
    }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    PantallaSecundaria(titulo = if (id == 0L) "Nuevo contacto" else "Editar contacto", onAtras = onAtras) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Nombres, correos y teléfonos deben ser ficticios.", style = MaterialTheme.typography.bodySmall)
            CampoTexto("Nombre ficticio", d.nombre, { d = d.copy(nombre = it) }, error = errores["nombre"])
            SelectorDesplegable(
                etiqueta = "Organización",
                opciones = organizaciones,
                seleccionado = organizaciones.find { it.id == d.organizacionId },
                etiquetaDe = { it.nombre },
                onSeleccion = { d = d.copy(organizacionId = it.id) },
                error = errores["organizacion"],
                textoVacio = "Seleccionar organización"
            )
            CampoTexto("Cargo o función", d.cargo, { d = d.copy(cargo = it) }, error = errores["cargo"])
            SelectorDesplegable("Área de contacto", AreaContacto.entries, d.area, { it.etiqueta }, { d = d.copy(area = it) })
            CampoTexto("Correo ficticio", d.correo, { d = d.copy(correo = it) }, error = errores["correo"], teclado = KeyboardType.Email)
            CampoTexto("Teléfono ficticio", d.telefono, { d = d.copy(telefono = it) }, error = errores["medio"], teclado = KeyboardType.Phone)
            SelectorDesplegable("Medio de contacto preferente", MedioContacto.entries, d.medio, { it.etiqueta }, { d = d.copy(medio = it) })
            CampoTexto("Observaciones", d.observaciones, { d = d.copy(observaciones = it) }, lineas = 2)
            Button(
                onClick = {
                    val e = catVm.guardarContacto(d, id)
                    if (e.isEmpty()) onGuardado() else errores = e
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar contacto") }
        }
    }
}
