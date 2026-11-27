package com.example.gestioneventos.oportunidades;

import com.example.gestioneventos.oportunidades.cliente.EventosClient;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:oportunidades-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class OportunidadesApiTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EventosClient eventos;

    private static final String NUEVA = """
            {"nombre":"Oportunidad de prueba","tipo":"FERIA_EMPRESARIAL","fechaDeteccion":"2030-01-10",
             "prioridad":"MEDIA","potencialComercial":3,"afinidadPublico":4,"estado":"EVENTO_IDENTIFICADO",
             "eventoId":1,"organizacionId":1,"contactoId":1}
            """;

    private long crear() throws Exception {
        String json = mvc.perform(post("/api/oportunidades?usuarioId=1")
                        .contentType(MediaType.APPLICATION_JSON).content(NUEVA))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Long.parseLong(json.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    @Test
    void creaUnaOportunidadYDejaRegistroEnElHistorial() throws Exception {
        long id = crear();
        mvc.perform(get("/api/historial"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].oportunidadId").value(hasItem((int) id)));
    }

    @Test
    void rechazaPotencialFueraDeRango() throws Exception {
        mvc.perform(post("/api/oportunidades").contentType(MediaType.APPLICATION_JSON)
                        .content(NUEVA.replace("\"potencialComercial\":3", "\"potencialComercial\":9")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.potencialComercial").exists());
    }

    @Test
    void cambiaElEstadoYLoRegistraEnElHistorial() throws Exception {
        long id = crear();
        mvc.perform(patch("/api/oportunidades/" + id + "/estado?estado=CONTACTO_REALIZADO&usuarioId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONTACTO_REALIZADO"));
        mvc.perform(get("/api/historial"))
                .andExpect(jsonPath("$[*].descripcion").value(hasItem("Estado: Evento identificado → Contacto realizado")));
    }

    @Test
    void registraUnSeguimientoYActualizaElUltimoContacto() throws Exception {
        long id = crear();
        String seguimiento = """
                {"tipoAccion":"LLAMADA","fecha":"2030-01-11","hora":"10:30","resultado":"Contesta y pide propuesta",
                 "proximaAccion":"Enviar propuesta","fechaProximoSeguimiento":"2030-01-15"}
                """;
        mvc.perform(post("/api/oportunidades/" + id + "/seguimientos?usuarioId=1")
                        .contentType(MediaType.APPLICATION_JSON).content(seguimiento))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.oportunidadId").value(id));
        Mockito.verify(eventos).registrarUltimoContacto(1L, "2030-01-11");
    }

    @Test
    void registrarUnaPropuestaMueveLaOportunidadAPropuestaEnviada() throws Exception {
        long id = crear();
        String propuesta = """
                {"fechaEnvio":"2030-01-12","descripcion":"Stand básico","condicionesParticipacion":"","costoReferencial":50000}
                """;
        mvc.perform(post("/api/oportunidades/" + id + "/propuestas")
                        .contentType(MediaType.APPLICATION_JSON).content(propuesta))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/oportunidades/" + id)).andExpect(jsonPath("$.estado").value("PROPUESTA_ENVIADA"));
    }

    @Test
    void cuentaOportunidadesPorEventoYEliminaTodoLoRelacionado() throws Exception {
        long id = crear();
        mvc.perform(get("/api/oportunidades/conteo?eventoId=1")).andExpect(jsonPath("$.total").value(greaterThan(0)));
        mvc.perform(delete("/api/oportunidades/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/oportunidades/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void elConteoExigeUnParametro() throws Exception {
        mvc.perform(get("/api/oportunidades/conteo")).andExpect(status().isBadRequest());
    }

    @Test
    void adjuntaUnaFotoLaListaYLaDescarga() throws Exception {
        long id = crear();
        byte[] bytes = {1, 2, 3, 4};
        MockMultipartFile foto = new MockMultipartFile("archivo", "stand.png", "image/png", bytes);
        String json = mvc.perform(multipart("/api/oportunidades/" + id + "/evidencias?usuarioId=1").file(foto))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombreArchivo").value("stand.png"))
                .andExpect(jsonPath("$.tamano").value(4))
                .andReturn().getResponse().getContentAsString();
        long evidenciaId = Long.parseLong(json.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mvc.perform(get("/api/evidencias")).andExpect(jsonPath("$[*].oportunidadId").value(hasItem((int) id)));
        mvc.perform(get("/api/evidencias/" + evidenciaId + "/archivo"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content().bytes(bytes));
        mvc.perform(delete("/api/evidencias/" + evidenciaId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/evidencias/" + evidenciaId + "/archivo")).andExpect(status().isNotFound());
    }

    @Test
    void rechazaArchivosDeTipoNoPermitido() throws Exception {
        long id = crear();
        MockMultipartFile exe = new MockMultipartFile("archivo", "virus.exe", "application/x-msdownload", new byte[]{1});
        mvc.perform(multipart("/api/oportunidades/" + id + "/evidencias").file(exe))
                .andExpect(status().isBadRequest());
    }
}
