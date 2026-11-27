package com.example.myapplication.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.ContactoEntity
import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.EventoEntity
import com.example.myapplication.data.OportunidadEntity
import com.example.myapplication.data.OrganizacionEntity
import com.example.myapplication.data.Prioridad
import com.example.myapplication.data.TipoOportunidad
import com.example.myapplication.data.UsuarioEntity
import com.example.myapplication.domain.DatosOportunidad
import com.example.myapplication.ui.components.CampoTexto
import com.example.myapplication.ui.components.PantallaSecundaria
import com.example.myapplication.ui.components.SelectorDesplegable
import com.example.myapplication.viewmodel.CatalogoViewModel
import com.example.myapplication.viewmodel.OportunidadViewModel
import org.json.JSONObject
import java.text.Normalizer

/** id == 0 crea una oportunidad nueva; id > 0 modifica la existente. */
@Composable
fun OportunidadFormScreen(
    id: Long,
    qrContent: String? = null,
    onQrContentConsumed: () -> Unit = {},
    opVm: OportunidadViewModel,
    catVm: CatalogoViewModel,
    onGuardado: (Long) -> Unit,
    onVolver: () -> Unit,
    onAbrirEscaner: () -> Unit
) {
    val inicial by produceState<OportunidadEntity?>(initialValue = null, id) {
        value = if (id > 0) opVm.obtener(id) else null
    }
    val eventos by catVm.eventos.collectAsState()
    val organizaciones by catVm.organizaciones.collectAsState()
    val contactos by catVm.contactos.collectAsState()
    val usuarios by catVm.usuarios.collectAsState()

    PantallaSecundaria(
        titulo = if (id > 0) "Modificar oportunidad" else "Nueva oportunidad",
        onAtras = onVolver
    ) { padding ->
        if (id > 0 && inicial == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            FormularioOportunidad(
                padding = padding,
                datosIniciales = inicial?.aDatos() ?: DatosOportunidad(),
                qrContent = qrContent,
                onQrContentConsumed = onQrContentConsumed,
                eventos = eventos,
                organizaciones = organizaciones,
                contactos = contactos,
                usuarios = usuarios,
                onGuardar = { datos -> opVm.guardarOportunidad(id.takeIf { it > 0 }, datos, onGuardado) },
                onAbrirEscaner = onAbrirEscaner
            )
        }
    }
}

@Composable
private fun FormularioOportunidad(
    padding: PaddingValues,
    datosIniciales: DatosOportunidad,
    qrContent: String?,
    onQrContentConsumed: () -> Unit,
    eventos: List<EventoEntity>,
    organizaciones: List<OrganizacionEntity>,
    contactos: List<ContactoEntity>,
    usuarios: List<UsuarioEntity>,
    onGuardar: (DatosOportunidad) -> Map<String, String>,
    onAbrirEscaner: () -> Unit
) {
    var d by remember { mutableStateOf(datosIniciales) }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var mensajeQr by remember { mutableStateOf<String?>(null) }

    // Al volver del escáner, interpreta el contenido del QR y rellena los campos reconocidos.
    LaunchedEffect(qrContent, eventos, contactos, usuarios) {
        if (!qrContent.isNullOrBlank()) {
            val campos = leerCamposQr(qrContent)
            fun campo(vararg nombres: String): String? =
                nombres.firstNotNullOfOrNull { nombre ->
                    campos[normalizarClaveQr(nombre)]?.takeIf { it.isNotBlank() }
                }

            val tipoTexto = campo("tipo", "tipo oportunidad", "tipo_oportunidad")
            val prioridadTexto = campo("prioridad")
            val estadoTexto = campo("estado")
            val eventoTexto = campo("evento", "evento asociado", "nombre evento")
            val contactoTexto = campo("contacto", "contacto corporativo", "nombre contacto")
            val responsableTexto = campo("responsable", "responsable interno")

            // IDs numéricos del QR (eventoId, contactoId, responsableId) tienen prioridad sobre los nombres
            val eventoIdTexto = campo("eventoId", "evento id")?.toLongOrNull()
            val contactoIdTexto = campo("contactoId", "contacto id")?.toLongOrNull()
            val responsableIdTexto = campo("responsableId", "responsable id")?.toLongOrNull()

            val evento = eventoIdTexto?.let { id -> eventos.firstOrNull { it.id == id } }
                ?: eventoTexto?.let { valor ->
                    eventos.firstOrNull { normalizarClaveQr(it.nombre) == normalizarClaveQr(valor) }
                }
            val contacto = contactoIdTexto?.let { id -> contactos.firstOrNull { it.id == id } }
                ?: contactoTexto?.let { valor ->
                    contactos.firstOrNull { normalizarClaveQr(it.nombre) == normalizarClaveQr(valor) }
                }
            val responsable = responsableIdTexto?.let { id -> usuarios.firstOrNull { it.id == id } }
                ?: responsableTexto?.let { valor ->
                    usuarios.firstOrNull { normalizarClaveQr(it.nombre) == normalizarClaveQr(valor) }
                }

            d = d.copy(
                nombre = campo("nombre", "nombre oportunidad", "oportunidad") ?: d.nombre,
                tipo = tipoTexto?.let { valor -> TipoOportunidad.entries.firstOrNull {
                    normalizarClaveQr(it.name) == normalizarClaveQr(valor) ||
                        normalizarClaveQr(it.etiqueta) == normalizarClaveQr(valor)
                } } ?: d.tipo,
                descripcion = campo("descripcion", "descripción") ?: d.descripcion,
                fuente = campo("fuente", "fuente informacion", "fuente de información") ?: "Código QR",
                fechaDeteccion = campo("fechaDeteccion", "fecha deteccion", "fecha detección", "fecha") ?: d.fechaDeteccion,
                prioridad = prioridadTexto?.let { valor -> Prioridad.entries.firstOrNull {
                    normalizarClaveQr(it.name) == normalizarClaveQr(valor) ||
                        normalizarClaveQr(it.etiqueta) == normalizarClaveQr(valor)
                } } ?: d.prioridad,
                potencial = campo("potencial", "potencial comercial") ?: d.potencial,
                afinidad = campo("afinidad", "afinidad publico", "afinidad público", "afinidad con el público objetivo") ?: d.afinidad,
                // "NUEVA" es el estado inicial de una oportunidad recién detectada
                estado = estadoTexto?.let { valor ->
                    if (normalizarClaveQr(valor) == "nueva") EstadoOportunidad.EVENTO_IDENTIFICADO
                    else EstadoOportunidad.entries.firstOrNull {
                        normalizarClaveQr(it.name) == normalizarClaveQr(valor) ||
                            normalizarClaveQr(it.etiqueta) == normalizarClaveQr(valor)
                    }
                } ?: d.estado,
                eventoId = evento?.id ?: d.eventoId,
                contactoId = contacto?.id ?: d.contactoId,
                responsableId = responsable?.id ?: d.responsableId,
                observaciones = campo("observaciones", "notas") ?: d.observaciones
            )
            val reconocidos = listOf("nombre", "descripcion", "tipo", "evento", "contacto", "responsable",
                "fecha", "prioridad", "estado", "potencial", "afinidad", "observaciones")
                .any { campos.containsKey(normalizarClaveQr(it)) }
            mensajeQr = if (reconocidos) "Datos del QR cargados. Revisa los campos antes de guardar."
                else "Se leyó el QR, pero no se reconocieron campos. Usa JSON o pares clave: valor."
            onQrContentConsumed()
        }
    }

    val eventoSeleccionado = eventos.find { it.id == d.eventoId }
    val contactosDisponibles = contactos.filter {
        eventoSeleccionado == null || it.organizacionId == eventoSeleccionado.organizacionId
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        mensajeQr?.let { mensaje ->
            Text(mensaje, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
        }
        CampoTexto("Nombre de la oportunidad", d.nombre, { d = d.copy(nombre = it) }, error = errores["nombre"])
        SelectorDesplegable("Tipo", TipoOportunidad.entries, d.tipo, { it.etiqueta }, { d = d.copy(tipo = it) })
        CampoTexto("Descripción", d.descripcion, { d = d.copy(descripcion = it) }, lineas = 3)
        CampoTexto("Fuente de información (ficticia)", d.fuente, { d = d.copy(fuente = it) })
        CampoTexto(
            "Fecha de detección (AAAA-MM-DD)", d.fechaDeteccion,
            { d = d.copy(fechaDeteccion = it) }, error = errores["fechaDeteccion"]
        )
        SelectorDesplegable(
            etiqueta = "Evento asociado",
            opciones = eventos,
            seleccionado = eventoSeleccionado,
            etiquetaDe = { it.nombre },
            onSeleccion = { evento -> d = d.copy(eventoId = evento.id, contactoId = null) },
            error = errores["evento"],
            textoVacio = "Seleccionar evento"
        )
        Text(
            "Organización: ${organizaciones.find { it.id == eventoSeleccionado?.organizacionId }?.nombre ?: "se toma del evento"}",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            "Fecha y comuna: ${eventoSeleccionado?.let { "${it.fechaInicio} · ${it.comuna}" } ?: "se toman del evento"}",
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            "Público esperado: ${eventoSeleccionado?.publicoEsperado?.ifBlank { "no informado" } ?: "se toma del evento"}",
            style = MaterialTheme.typography.bodySmall
        )
        SelectorDesplegable<ContactoEntity?>(
            etiqueta = "Contacto corporativo",
            opciones = listOf<ContactoEntity?>(null) + contactosDisponibles,
            seleccionado = contactos.find { it.id == d.contactoId },
            etiquetaDe = { it?.nombre ?: "Sin contacto" },
            onSeleccion = { c -> d = d.copy(contactoId = c?.id) }
        )
        SelectorDesplegable<UsuarioEntity?>(
            etiqueta = "Responsable interno",
            opciones = listOf<UsuarioEntity?>(null) + usuarios,
            seleccionado = usuarios.find { it.id == d.responsableId },
            etiquetaDe = { it?.nombre ?: "Sin asignar" },
            onSeleccion = { u -> d = d.copy(responsableId = u?.id) }
        )
        SelectorDesplegable("Prioridad", Prioridad.entries, d.prioridad, { it.etiqueta }, { d = d.copy(prioridad = it) })
        SelectorDesplegable("Estado", EstadoOportunidad.entries, d.estado, { it.etiqueta }, { d = d.copy(estado = it) })
        CampoTexto(
            "Potencial comercial (1 a 5)", d.potencial,
            { d = d.copy(potencial = it) }, error = errores["potencial"], teclado = KeyboardType.Number
        )
        CampoTexto(
            "Afinidad con el público objetivo (1 a 5)", d.afinidad,
            { d = d.copy(afinidad = it) }, error = errores["afinidad"], teclado = KeyboardType.Number
        )
        CampoTexto("Observaciones", d.observaciones, { d = d.copy(observaciones = it) }, lineas = 3)

        OutlinedButton(
            onClick = onAbrirEscaner,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Escanear código QR")
        }

        Button(
            onClick = { errores = onGuardar(d) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar oportunidad")
        }
    }
}

/** Acepta un objeto JSON o texto con pares clave: valor / clave=valor. */
private fun leerCamposQr(contenido: String): Map<String, String> {
    val resultado = mutableMapOf<String, String>()
    val texto = contenido.trim()
    try {
        val json = JSONObject(texto)
        val claves = json.keys()
        while (claves.hasNext()) {
            val clave = claves.next()
            val valor = json.opt(clave)
            if (valor != null && valor != JSONObject.NULL && valor !is JSONObject) {
                resultado[normalizarClaveQr(clave)] = valor.toString().trim()
            }
        }
        return resultado
    } catch (_: Exception) {
        // Si no es JSON, se procesa como texto legible.
    }

    texto.split("\\n", ";", "|").forEach { linea ->
        val separador = when {
            linea.contains(":") -> ":"
            linea.contains("=") -> "="
            else -> null
        }
        if (separador != null) {
            val partes = linea.split(separador, limit = 2)
            if (partes.size == 2) resultado[normalizarClaveQr(partes[0])] = partes[1].trim()
        }
    }
    return resultado
}

private fun normalizarClaveQr(valor: String): String =
    Normalizer.normalize(valor.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()

/** Convierte la entidad guardada en datos editables del formulario. */
private fun OportunidadEntity.aDatos(): DatosOportunidad = DatosOportunidad(
    nombre = nombre,
    tipo = tipo,
    descripcion = descripcion,
    fuente = fuenteInformacion,
    fechaDeteccion = fechaDeteccion,
    responsableId = responsableId,
    prioridad = prioridad,
    potencial = potencialComercial.toString(),
    afinidad = afinidadPublico.toString(),
    eventoId = eventoId,
    contactoId = contactoId,
    estado = estado,
    observaciones = observaciones
)