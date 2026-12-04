package com.escom.agpaa.repositories;

import com.escom.agpaa.models.DocenteModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/** Acceso a datos de docentes. */
@Repository
public interface DocenteRepository extends JpaRepository<DocenteModel, Long> {
    Optional<DocenteModel> findByUsuario_IdUsuario(Long idUsuario);
    boolean existsByDepartamento_IdDepartamento(Integer idDepartamento);
}
