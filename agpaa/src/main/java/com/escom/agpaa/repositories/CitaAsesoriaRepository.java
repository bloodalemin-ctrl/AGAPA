package com.escom.agpaa.repositories;

import com.escom.agpaa.models.CitaAsesoriaModel;
import com.escom.agpaa.models.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Acceso a datos de citas de asesoría. */
@Repository
public interface CitaAsesoriaRepository extends JpaRepository<CitaAsesoriaModel, Long> {

    List<CitaAsesoriaModel> findByAlumno_IdUsuarioOrderByFechaDescHoraDesc(Long idUsuario);

    List<CitaAsesoriaModel> findByDocente_IdDocenteOrderByFechaDesc(Long idDocente);

    /** RN-05: ¿ya existe una cita en ese estado para el mismo docente, fecha y hora? */
    boolean existsByDocente_IdDocenteAndFechaAndHoraAndEstado(
            Long idDocente, LocalDate fecha, LocalTime hora, EstadoCita estado);

    /** Igual que el anterior pero excluyendo una cita (para aceptar/editar). */
    boolean existsByDocente_IdDocenteAndFechaAndHoraAndEstadoAndIdCitaNot(
            Long idDocente, LocalDate fecha, LocalTime hora, EstadoCita estado, Long idCita);
}
