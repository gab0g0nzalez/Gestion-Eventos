package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ContactoEntity
import com.example.myapplication.data.Eliminacion
import com.example.myapplication.data.EventoEntity
import com.example.myapplication.data.OrganizacionEntity
import com.example.myapplication.data.Repositorio
import com.example.myapplication.data.UsuarioEntity
import com.example.myapplication.domain.DatosContacto
import com.example.myapplication.domain.DatosEvento
import com.example.myapplication.domain.DatosOrganizacion
import com.example.myapplication.domain.Validar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Eventos, organizaciones y contactos ficticios, más la lista de usuarios para asignar responsables. */
class CatalogoViewModel(private val repo: Repositorio) : ViewModel() {

    val eventos: StateFlow<List<EventoEntity>> =
        repo.observarEventos().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val organizaciones: StateFlow<List<OrganizacionEntity>> =
        repo.observarOrganizaciones().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val contactos: StateFlow<List<ContactoEntity>> =
        repo.observarContactos().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val usuarios: StateFlow<List<UsuarioEntity>> =
        repo.observarUsuarios().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** id = 0 crea un evento nuevo; otro valor edita el existente. */
    fun guardarEvento(datos: DatosEvento, id: Long = 0L): Map<String, String> {
        val errores = Validar.evento(datos)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            repo.guardarEvento(
                EventoEntity(
                    id = id,
                    nombre = datos.nombre.trim(),
                    tipo = datos.tipo,
                    descripcion = datos.descripcion.trim(),
                    fechaInicio = datos.fechaInicio,
                    fechaTermino = datos.fechaTermino,
                    horario = datos.horario.trim(),
                    ubicacion = datos.ubicacion.trim(),
                    comuna = datos.comuna.trim(),
                    region = datos.region.trim(),
                    organizacionId = datos.organizacionId,
                    publicoEsperado = datos.publicoEsperado.trim(),
                    publicoObjetivo = datos.publicoObjetivo.trim(),
                    cantidadAsistentes = datos.asistentes.toInt(),
                    condicionesParticipacion = datos.condiciones.trim(),
                    requisitos = datos.requisitos.trim(),
                    costoReferencial = datos.costo.toLong(),
                    espaciosDisponibles = datos.espacios.toInt(),
                    observaciones = datos.observaciones.trim()
                )
            )
        }
        return emptyMap()
    }

    fun guardarOrganizacion(datos: DatosOrganizacion, id: Long = 0L): Map<String, String> {
        val errores = Validar.organizacion(datos)
        if (errores.isNotEmpty()) return errores
        viewModelScope.launch {
            repo.guardarOrganizacion(
                OrganizacionEntity(
                    id = id,
                    nombre = datos.nombre.trim(),
                    tipo = datos.tipo,
                    rubro = datos.rubro.trim(),
                    comuna = datos.comuna.trim(),
                    region = datos.region.trim(),
                    sitioWeb = datos.sitioWeb.trim(),
                    publicoAsociado = datos.publicoAsociado.trim(),
                    observaciones = datos.observaciones.trim()
                )
            )
        }
        return emptyMap()
    }

    fun guardarContacto(datos: DatosContacto, id: Long = 0L): Map<String, String> {
        val errores = Validar.contacto(datos)
        if (errores.isNotEmpty()) return errores
        val organizacionId = datos.organizacionId ?: return errores
        // Al editar se conserva la fecha del último contacto, que el formulario no muestra.
        val ultimoContacto = contactos.value.find { it.id == id }?.fechaUltimoContacto
        viewModelScope.launch {
            repo.guardarContacto(
                ContactoEntity(
                    id = id,
                    nombre = datos.nombre.trim(),
                    organizacionId = organizacionId,
                    cargo = datos.cargo.trim(),
                    area = datos.area,
                    correo = datos.correo.trim(),
                    telefono = datos.telefono.trim(),
                    medioPreferido = datos.medio,
                    fechaUltimoContacto = ultimoContacto,
                    observaciones = datos.observaciones.trim()
                )
            )
        }
        return emptyMap()
    }

    // ---------- Eliminación ----------

    /** onResultado recibe Realizada o Bloqueada (con el motivo para mostrar al usuario). */
    fun eliminarEvento(id: Long, onResultado: (Eliminacion) -> Unit) {
        viewModelScope.launch { onResultado(repo.eliminarEvento(id)) }
    }

    fun eliminarOrganizacion(id: Long, onResultado: (Eliminacion) -> Unit) {
        viewModelScope.launch { onResultado(repo.eliminarOrganizacion(id)) }
    }

    fun eliminarContacto(id: Long, onResultado: (Eliminacion) -> Unit) {
        viewModelScope.launch { onResultado(repo.eliminarContacto(id)) }
    }
}
