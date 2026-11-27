package com.example.myapplication.viewmodel

import com.example.myapplication.model.UsuarioErrores
import com.example.myapplication.model.UsuarioUiState
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

/** Pruebas del formulario de registro de la Guía 11. */
class UsuarioViewModelTest : StringSpec({

    fun llenar(vm: UsuarioViewModel) {
        vm.onNombreChange("Ana")
        vm.onCorreoChange("ana@ejemplo.com")
        vm.onClaveChange("123456")
        vm.onDireccionChange("Santiago")
        vm.onAreaChange("Ventas")
        vm.onAceptarTerminosChange(true)
    }

    "el estado inicial está vacío y sin errores" {
        UsuarioViewModel().estado.value shouldBe UsuarioUiState()
    }

    "cada onChange actualiza su campo" {
        val vm = UsuarioViewModel()
        llenar(vm)
        val e = vm.estado.value
        e.nombre shouldBe "Ana"
        e.correo shouldBe "ana@ejemplo.com"
        e.clave shouldBe "123456"
        e.direccion shouldBe "Santiago"
        e.area shouldBe "Ventas"
        e.aceptaTerminos shouldBe true
    }

    "un formulario completo es válido y no deja errores" {
        val vm = UsuarioViewModel()
        llenar(vm)
        vm.validarFormulario() shouldBe true
        vm.estado.value.errores shouldBe UsuarioErrores()
    }

    "un formulario vacío es inválido y marca todos los campos" {
        val vm = UsuarioViewModel()
        vm.validarFormulario() shouldBe false
        val e = vm.estado.value.errores
        e.nombre shouldBe "Campo obligatorio"
        e.correo shouldBe "Correo inválido"
        e.clave shouldBe "Debe tener al menos 6 caracteres"
        e.direccion shouldBe "Campo obligatorio"
        e.area shouldBe "Campo obligatorio"
    }

    "un correo sin arroba o una clave corta son inválidos" {
        val vm = UsuarioViewModel()
        llenar(vm)
        vm.onCorreoChange("sin-arroba")
        vm.onClaveChange("123")
        vm.validarFormulario() shouldBe false
        vm.estado.value.errores.correo shouldBe "Correo inválido"
        vm.estado.value.errores.clave shouldBe "Debe tener al menos 6 caracteres"
        vm.estado.value.errores.nombre shouldBe null
    }

    "al editar un campo se limpia solo su error" {
        val vm = UsuarioViewModel()
        vm.validarFormulario()
        vm.onNombreChange("Ana")
        vm.estado.value.errores.nombre shouldBe null
        vm.estado.value.errores.correo shouldBe "Correo inválido"
        vm.onCorreoChange("a@b.cl"); vm.onClaveChange("123456"); vm.onDireccionChange("x"); vm.onAreaChange("y")
        vm.estado.value.errores shouldBe UsuarioErrores()
    }

    "reiniciar devuelve el formulario al estado inicial" {
        val vm = UsuarioViewModel()
        llenar(vm)
        vm.reiniciar()
        vm.estado.value shouldBe UsuarioUiState()
    }
})
