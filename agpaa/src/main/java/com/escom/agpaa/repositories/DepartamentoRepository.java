package com.escom.agpaa.repositories;

import com.escom.agpaa.models.DepartamentoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Acceso a datos de departamentos. */
@Repository
public interface DepartamentoRepository extends JpaRepository<DepartamentoModel, Integer> {
    boolean existsByNombreIgnoreCase(String nombre);
}
