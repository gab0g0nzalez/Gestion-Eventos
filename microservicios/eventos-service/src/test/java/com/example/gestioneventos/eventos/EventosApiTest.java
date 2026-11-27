package com.example.gestioneventos.eventos;

import com.example.gestioneventos.comun.ServicioNoDisponibleException;
import com.example.gestioneventos.eventos.cliente.OportunidadesClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:eventos-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class EventosApiTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OportunidadesClient oportunidades;

    private static final String ORGANIZACION = """
            {"nombre":"Org de prueba","tipo":"EMPRESA","rubro":"Servicios","comuna":"Santiago","region":"RM"}
            """;

    private static String evento(long organizacionId, String inicio, String termino) {
        return """
                {"nombre":"Evento de prueba","tipo":"FERIA_EMPRESARIAL","fechaInicio":"%s","fechaTermino":"%s",
                 "horario":"10:00-18:00","ubicacion":"Recinto","comuna":"Santiago","region":"RM",
                 "organizacionId":%d,"cantidadAsistentes":50,"costoReferencial":1000,"espaciosDisponibles":3}
                """.formatted(inicio, termino, organizacionId);
    }

    @Test
    void creaActualizaYConsultaUnaOrganizacion() throws Exception {
        mvc.perform(put("/api/organizaciones/1").contentType(MediaType.APPLICATION_JSON)
                        .content(ORGANIZACION.replace("Org de prueba", "Org renombrada")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Org renombrada"));
        mvc.perform(get("/api/organizaciones/1")).andExpect(jsonPath("$.nombre").value("Org renombrada"));
        mvc.perform(post("/api/organizaciones").contentType(MediaType.APPLICATION_JSON).content(ORGANIZACION))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void rechazaUnEventoConOrganizacionInexistente() throws Exception {
        mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON)
                        .content(evento(9999, "2030-05-10", "2030-05-10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("La organización indicada no existe"));
    }

    @Test
    void rechazaUnEventoQueTerminaAntesDeEmpezar() throws Exception {
        mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON)
                        .content(evento(1, "2030-05-10", "2030-05-09")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void noEliminaUnEventoConOportunidadesAsociadas() throws Exception {
        when(oportunidades.contarPorEvento(anyLong())).thenReturn(2L);
        mvc.perform(delete("/api/eventos/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Tiene 2 oportunidad(es) asociada(s). Elimínelas primero."));
    }

    @Test
    void eliminaUnEventoSinOportunidades() throws Exception {
        when(oportunidades.contarPorEvento(anyLong())).thenReturn(0L);
        String respuesta = mvc.perform(post("/api/eventos").contentType(MediaType.APPLICATION_JSON)
                        .content(evento(1, "2030-06-01", "2030-06-02")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(delete("/api/eventos/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/eventos/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void respondeServicioNoDisponibleSiNoSePuedeVerificarLasOportunidades() throws Exception {
        when(oportunidades.contarPorContacto(anyLong())).thenThrow(new ServicioNoDisponibleException("caído"));
        mvc.perform(delete("/api/contactos/1")).andExpect(status().isServiceUnavailable());
    }
}
