package com.example.gestioneventos.oportunidades.repositorio;

import com.example.gestioneventos.oportunidades.modelo.Seguimiento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeguimientoRepository extends JpaRepository<Seguimiento, Long> {

    void deleteByOportunidadId(Long oportunidadId);
}
