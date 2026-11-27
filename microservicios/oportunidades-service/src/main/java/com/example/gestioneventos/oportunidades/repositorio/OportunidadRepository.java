package com.example.gestioneventos.oportunidades.repositorio;

import com.example.gestioneventos.oportunidades.modelo.Oportunidad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OportunidadRepository extends JpaRepository<Oportunidad, Long> {

    long countByEventoId(Long eventoId);

    long countByOrganizacionId(Long organizacionId);

    long countByContactoId(Long contactoId);
}
