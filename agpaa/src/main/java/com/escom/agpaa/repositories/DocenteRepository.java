package com.escom.agpaa.repositories;

import com.escom.agpaa.models.DocenteModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DocenteRepository extends JpaRepository<DocenteModel, Long> {
    Optional<DocenteModel> findByUsuario_IdUsuario(Long idUsuario);
}