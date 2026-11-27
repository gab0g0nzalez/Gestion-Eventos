package com.example.gestioneventos.oportunidades.repositorio;

import com.example.gestioneventos.oportunidades.modelo.Propuesta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropuestaRepository extends JpaRepository<Propuesta, Long> {

    void deleteByOportunidadId(Long oportunidadId);
}
