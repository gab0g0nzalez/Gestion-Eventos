package com.example.gestioneventos.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:usuarios-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class UsuariosApiTest {

    @Autowired
    private MockMvc mvc;

    private static final String REGISTRO = """
            {"nombre":"Ana Prueba","correo":"ana@ejemplo.com","clave":"secreta1","area":"Ventas","zona":"RM"}
            """;

    @Test
    void registraUnUsuarioYNuncaDevuelveLaClave() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(REGISTRO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.correo").value("ana@ejemplo.com"))
                .andExpect(content().string(not(containsString("secreta1"))))
                .andExpect(content().string(not(containsString("claveHash"))));
    }

    @Test
    void noPermiteRegistrarDosVecesElMismoCorreo() throws Exception {
        String cuerpo = REGISTRO.replace("ana@ejemplo.com", "repetido@ejemplo.com");
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya existe una cuenta con ese correo"));
    }

    @Test
    void rechazaDatosInvalidosConDetalleDeCampos() throws Exception {
        String invalido = """
                {"nombre":"","correo":"no-es-correo","clave":"123","area":"","zona":""}
                """;
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.correo").exists())
                .andExpect(jsonPath("$.detalles.clave").exists());
    }

    @Test
    void iniciaSesionConElUsuarioDeDemostracion() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"comercial@ejemplo.com\",\"clave\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ejecutivo Demo"));
    }

    @Test
    void respondeNoAutorizadoConClaveIncorrecta() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"comercial@ejemplo.com\",\"clave\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listaUsuariosYResponde404SiNoExiste() throws Exception {
        mvc.perform(get("/api/usuarios")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").exists());
        mvc.perform(get("/api/usuarios/99999")).andExpect(status().isNotFound());
    }
}
