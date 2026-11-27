package com.example.gestioneventos.eventos.repositorio;

import com.example.gestioneventos.eventos.modelo.Organizacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizacionRepository extends JpaRepository<Organizacion, Long> {
}
