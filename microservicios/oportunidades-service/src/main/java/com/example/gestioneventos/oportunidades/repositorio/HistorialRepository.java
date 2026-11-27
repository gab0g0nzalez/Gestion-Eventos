package com.example.gestioneventos.oportunidades.repositorio;

import com.example.gestioneventos.oportunidades.modelo.Historial;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialRepository extends JpaRepository<Historial, Long> {

    void deleteByOportunidadId(Long oportunidadId);
}
