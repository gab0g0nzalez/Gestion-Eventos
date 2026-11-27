package com.example.gestioneventos.oportunidades.cliente;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Cliente HTTP hacia eventos-service (catálogo de contactos). */
@Component
public class EventosClient {

    private static final Logger log = LoggerFactory.getLogger(EventosClient.class);

    private final RestClient cliente;

    public EventosClient(@Value("${servicios.eventos.url}") String urlBase) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);
        fabrica.setReadTimeout(4000);
        this.cliente = RestClient.builder().baseUrl(urlBase).requestFactory(fabrica).build();
    }

    /**
     * Actualiza la fecha de último contacto. Es una operación secundaria: si eventos-service no responde,
     * el seguimiento igual se guarda y solo se deja un aviso en el log.
     */
    public void registrarUltimoContacto(Long contactoId, String fecha) {
        try {
            cliente.patch()
                    .uri("/api/contactos/{id}/ultimo-contacto?fecha={fecha}", contactoId, fecha)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("No se pudo actualizar el último contacto {}: {}", contactoId, e.getMessage());
        }
    }
}
