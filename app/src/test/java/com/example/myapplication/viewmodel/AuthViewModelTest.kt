package com.example.myapplication.viewmodel

import com.example.myapplication.data.Repositorio
import com.example.myapplication.data.ResultadoAuth
import com.example.myapplication.usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    fun crear(repo: Repositorio = mockk()): Pair<AuthViewModel, Repositorio> {
        every { repo.usuarioActual() } returns flowOf(usuario())
        return AuthViewModel(repo) to repo
    }

    "el usuario de la sesión se expone desde el repositorio" {
        val (vm, _) = crear()
        vm.usuario.value shouldBe usuario()
    }

    "editar modifica el estado del formulario" {
        val (vm, _) = crear()
        vm.editar { it.copy(loginCorreo = "a@b.cl") }
        vm.ui.value.loginCorreo shouldBe "a@b.cl"
    }

    "iniciarSesion exige correo y clave sin llamar al servidor" {
        val (vm, repo) = crear()
        var abrio = false
        vm.iniciarSesion { abrio = true }
        vm.ui.value.loginError shouldBe "Ingrese correo y clave"
        abrio shouldBe false
        coVerify(exactly = 0) { repo.iniciarSesion(any(), any()) }
    }

    "iniciarSesion correcto limpia el formulario y avanza" {
        val (vm, repo) = crear()
        coEvery { repo.iniciarSesion("a@b.cl", "123456") } returns ResultadoAuth.Ok
        vm.editar { it.copy(loginCorreo = "a@b.cl", loginClave = "123456") }
        var abrio = false

        vm.iniciarSesion { abrio = true }

        abrio shouldBe true
        vm.ui.value.loginClave shouldBe ""
        vm.ui.value.cargando shouldBe false
    }

    "iniciarSesion con credenciales inválidas muestra el error" {
        val (vm, repo) = crear()
        coEvery { repo.iniciarSesion(any(), any()) } returns ResultadoAuth.CredencialesInvalidas
        vm.editar { it.copy(loginCorreo = "a@b.cl", loginClave = "mala") }
        var abrio = false

        vm.iniciarSesion { abrio = true }

        abrio shouldBe false
        vm.ui.value.loginError shouldBe "Correo o clave incorrectos"
        vm.ui.value.cargando shouldBe false
    }

    "iniciarSesion con error de red muestra el mensaje de red" {
        val (vm, repo) = crear()
        coEvery { repo.iniciarSesion(any(), any()) } returns ResultadoAuth.ErrorRed("Sin conexión")
        vm.editar { it.copy(loginCorreo = "a@b.cl", loginClave = "x") }

        vm.iniciarSesion {}

        vm.ui.value.loginError shouldBe "Sin conexión"
    }

    "registrar valida los datos antes de llamar al servidor" {
        val (vm, repo) = crear()
        var abrio = false
        vm.registrar("", "x", "123", "", "", { abrio = true })
        vm.ui.value.registroError shouldBe "Campo obligatorio"
        abrio shouldBe false
        coVerify(exactly = 0) { repo.registrarUsuario(any(), any(), any(), any(), any()) }
    }

    "registrar correcto limpia el estado y avanza" {
        val (vm, repo) = crear()
        coEvery { repo.registrarUsuario("Ana", "ana@ejemplo.com", "123456", "Ventas", "RM") } returns ResultadoAuth.Ok
        var abrio = false

        vm.registrar("Ana", "ana@ejemplo.com", "123456", "Ventas", "RM") { abrio = true }

        abrio shouldBe true
        vm.ui.value.registroError shouldBe null
        vm.ui.value.cargando shouldBe false
    }

    "registrar con correo repetido informa el error" {
        val (vm, repo) = crear()
        coEvery { repo.registrarUsuario(any(), any(), any(), any(), any()) } returns ResultadoAuth.CorreoDuplicado

        vm.registrar("Ana", "ana@ejemplo.com", "123456", "Ventas", "RM") {}

        vm.ui.value.registroError shouldBe "Ya existe una cuenta con ese correo"
        vm.ui.value.cargando shouldBe false
    }

    "registrar con error de red o resultado inesperado informa el problema" {
        val (vm, repo) = crear()

        coEvery { repo.registrarUsuario(any(), any(), any(), any(), any()) } returns ResultadoAuth.ErrorRed("Sin conexión")
        vm.registrar("Ana", "ana@ejemplo.com", "123456", "Ventas", "RM") {}
        vm.ui.value.registroError shouldBe "Sin conexión"

        coEvery { repo.registrarUsuario(any(), any(), any(), any(), any()) } returns ResultadoAuth.CredencialesInvalidas
        vm.registrar("Ana", "ana@ejemplo.com", "123456", "Ventas", "RM") {}
        vm.ui.value.registroError shouldBe "No se pudo registrar"
    }

    "limpiarErrores borra los mensajes de error" {
        val (vm, _) = crear()
        vm.iniciarSesion {}
        vm.registrar("", "", "", "", "") {}
        vm.limpiarErrores()
        vm.ui.value.loginError shouldBe null
        vm.ui.value.registroError shouldBe null
    }

    "cerrarSesion cierra en el repositorio y avisa a la pantalla" {
        val (vm, repo) = crear()
        every { repo.cerrarSesion() } just runs
        var salio = false
        vm.cerrarSesion { salio = true }
        salio shouldBe true
        verify { repo.cerrarSesion() }
    }
})
