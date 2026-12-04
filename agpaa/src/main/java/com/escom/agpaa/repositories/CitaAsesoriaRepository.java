package com.escom.agpaa.repositories;

import com.escom.agpaa.models.CitaAsesoriaModel;
import com.escom.agpaa.models.CitaAsesoriaModel.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaAsesoriaRepository extends JpaRepository<CitaAsesoriaModel, Long> {
    List<CitaAsesoriaModel> findByAlumno_IdUsuario(Long idUsuario);
    List<CitaAsesoriaModel> findByDocente_IdDocenteOrderByFechaDesc(Long idDocente);
    Optional<CitaAsesoriaModel> findByDocente_IdDocenteAndFechaAndHoraAndEstado(
        Long idDocente, 
        LocalDate fecha, 
        LocalTime hora, 
        EstadoCita estado
    );
}