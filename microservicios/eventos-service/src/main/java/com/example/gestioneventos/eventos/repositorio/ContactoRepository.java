package com.example.gestioneventos.eventos.repositorio;

import com.example.gestioneventos.eventos.modelo.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {

    long countByOrganizacionId(Long organizacionId);
}
