package com.example.gestioneventos.oportunidades.repositorio;

import com.example.gestioneventos.oportunidades.modelo.Evidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {

    List<Evidencia> findByOportunidadId(Long oportunidadId);
}
