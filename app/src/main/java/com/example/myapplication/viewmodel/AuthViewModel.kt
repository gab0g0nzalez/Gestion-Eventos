package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Repositorio
import com.example.myapplication.data.ResultadoAuth
import com.example.myapplication.data.UsuarioEntity
import com.example.myapplication.domain.Validar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val loginCorreo: String = "",
    val loginClave: String = "",
    val loginError: String? = null,
    /** Error devuelto por el servidor al confirmar el registro (por ejemplo, correo repetido). */
    val registroError: String? = null,
    val cargando: Boolean = false
)

class AuthViewModel(private val repo: Repositorio) : ViewModel() {

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    val usuario: StateFlow<UsuarioEntity?> =
        repo.usuarioActual().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun editar(cambio: (AuthUiState) -> AuthUiState) {
        _ui.update(cambio)
    }

    fun iniciarSesion(onOk: () -> Unit) {
        val actual = _ui.value
        if (actual.loginCorreo.isBlank() || actual.loginClave.isBlank()) {
            _ui.update { it.copy(loginError = "Ingrese correo y clave") }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(cargando = true) }
            when (val r = repo.iniciarSesion(actual.loginCorreo, actual.loginClave)) {
                ResultadoAuth.Ok -> {
                    _ui.update { AuthUiState() }
                    onOk()
                }
                is ResultadoAuth.ErrorRed -> _ui.update { it.copy(loginError = r.mensaje, cargando = false) }
                else -> _ui.update { it.copy(loginError = "Correo o clave incorrectos", cargando = false) }
            }
        }
    }

    /**
     * Crea la cuenta en usuarios-service. Los datos ya fueron validados por UsuarioViewModel
     * (formulario de registro) y se confirman en la pantalla de resumen.
     */
    fun registrar(
        nombre: String,
        correo: String,
        clave: String,
        area: String,
        zona: String,
        onOk: () -> Unit
    ) {
        val errores = Validar.registro(nombre, correo, clave, area, zona, aceptaTerminos = true)
        if (errores.isNotEmpty()) {
            _ui.update { it.copy(registroError = errores.values.first()) }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(cargando = true, registroError = null) }
            when (val r = repo.registrarUsuario(nombre, correo, clave, area, zona)) {
                ResultadoAuth.Ok -> {
                    _ui.update { AuthUiState() }
                    onOk()
                }
                ResultadoAuth.CorreoDuplicado ->
                    _ui.update { it.copy(registroError = "Ya existe una cuenta con ese correo", cargando = false) }
                is ResultadoAuth.ErrorRed -> _ui.update { it.copy(registroError = r.mensaje, cargando = false) }
                else -> _ui.update { it.copy(registroError = "No se pudo registrar", cargando = false) }
            }
        }
    }

    fun limpiarErrores() {
        _ui.update { it.copy(loginError = null, registroError = null) }
    }

    fun cerrarSesion(onSalir: () -> Unit) {
        repo.cerrarSesion()
        onSalir()
    }
}
