package com.example.gestioneventos.eventos.repositorio;

import com.example.gestioneventos.eventos.modelo.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    long countByOrganizacionId(Long organizacionId);
}
