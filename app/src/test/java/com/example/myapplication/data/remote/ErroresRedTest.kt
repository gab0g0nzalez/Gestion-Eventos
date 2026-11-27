package com.example.myapplication.data.remote

import com.example.myapplication.data.Perfil
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** Crea una HttpException como la que lanzaría Retrofit ante una respuesta de error del servidor. */
fun errorHttp(codigo: Int, cuerpo: String = ""): HttpException =
    HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType())))

class ErroresRedTest : StringSpec({

    "un error de entrada/salida se informa como falta de conexión" {
        ErroresRed.mensaje(IOException("timeout")) shouldBe ErroresRed.SIN_CONEXION
    }

    "una excepción cualquiera usa su propio mensaje o uno genérico" {
        ErroresRed.mensaje(IllegalStateException("falló")) shouldBe "falló"
        ErroresRed.mensaje(RuntimeException()) shouldBe "Error inesperado"
    }

    "un error HTTP con mensaje y detalles los une" {
        val e = errorHttp(400, """{"mensaje":"Datos inválidos","detalles":{"nombre":"obligatorio","correo":"inválido"}}""")
        ErroresRed.mensaje(e) shouldBe "Datos inválidos: obligatorio, inválido"
    }

    "un error HTTP solo con mensaje muestra ese mensaje" {
        ErroresRed.mensaje(errorHttp(409, """{"mensaje":"Tiene oportunidades asociadas"}""")) shouldBe
            "Tiene oportunidades asociadas"
    }

    "un error HTTP sin cuerpo o con cuerpo ilegible muestra el código" {
        ErroresRed.mensaje(errorHttp(500)) shouldBe "El servidor respondió con error 500"
        ErroresRed.mensaje(errorHttp(502, "<html>Bad gateway</html>")) shouldBe "El servidor respondió con error 502"
    }

    "esConflicto solo es verdadero para HTTP 409" {
        ErroresRed.esConflicto(errorHttp(409)) shouldBe true
        ErroresRed.esConflicto(errorHttp(404)) shouldBe false
        ErroresRed.esConflicto(IOException()) shouldBe false
    }

    "el DTO de usuario se convierte a entidad sin clave" {
        val dto = UsuarioDto(7, "Ana", "ana@ejemplo.com", Perfil.SUPERVISOR, "Ventas", "RM", true, "c", "a")
        val e = dto.aEntidad()
        e.id shouldBe 7
        e.nombre shouldBe "Ana"
        e.perfil shouldBe Perfil.SUPERVISOR
        e.claveHash shouldBe ""
        e.activo shouldBe true
    }

    "las URL base de los servicios apuntan a puertos distintos" {
        val urls = listOf(ApiConfig.USUARIOS_URL, ApiConfig.EVENTOS_URL, ApiConfig.OPORTUNIDADES_URL)
        urls.distinct().size shouldBe 3
        urls.all { it.endsWith("/") } shouldBe true
    }
})
