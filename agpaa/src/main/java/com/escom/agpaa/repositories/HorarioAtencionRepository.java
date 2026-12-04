package com.escom.agpaa.repositories;

import com.escom.agpaa.models.HorarioAtencionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Acceso a datos de horarios de atención. */
@Repository
public interface HorarioAtencionRepository extends JpaRepository<HorarioAtencionModel, Long> {
    List<HorarioAtencionModel> findByDocente_IdDocenteOrderByDiaSemanaAscHoraInicioAsc(Long idDocente);
}
