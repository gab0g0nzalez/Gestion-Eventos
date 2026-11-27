package com.example.gestioneventos.eventos.cliente;

import com.example.gestioneventos.comun.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Cliente HTTP hacia oportunidades-service. Impide eliminar eventos, organizaciones o contactos
 * que todavía tienen oportunidades asociadas.
 */
@Component
public class OportunidadesClient {

    public record Conteo(long total) {
    }

    private final RestClient cliente;

    public OportunidadesClient(@Value("${servicios.oportunidades.url}") String urlBase) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);
        fabrica.setReadTimeout(4000);
        this.cliente = RestClient.builder().baseUrl(urlBase).requestFactory(fabrica).build();
    }

    public long contarPorEvento(Long eventoId) {
        return contar("eventoId", eventoId);
    }

    public long contarPorOrganizacion(Long organizacionId) {
        return contar("organizacionId", organizacionId);
    }

    public long contarPorContacto(Long contactoId) {
        return contar("contactoId", contactoId);
    }

    private long contar(String parametro, Long id) {
        try {
            Conteo respuesta = cliente.get()
                    .uri("/api/oportunidades/conteo?" + parametro + "={id}", id)
                    .retrieve()
                    .body(Conteo.class);
            return respuesta == null ? 0 : respuesta.total();
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException(
                    "No se pudo verificar las oportunidades asociadas (servicio de oportunidades no disponible)", e);
        }
    }
}
