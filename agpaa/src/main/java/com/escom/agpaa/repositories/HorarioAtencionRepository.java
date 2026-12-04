package com.escom.agpaa.repositories;

import com.escom.agpaa.models.HorarioAtencionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HorarioAtencionRepository extends JpaRepository<HorarioAtencionModel, Long> {
    List<HorarioAtencionModel> findByDocente_IdDocente(Long idDocente);
}