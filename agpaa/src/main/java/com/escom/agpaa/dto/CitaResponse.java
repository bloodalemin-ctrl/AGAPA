package com.escom.agpaa.dto;

import com.escom.agpaa.models.CitaAsesoriaModel;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Cita de asesoría con datos del alumno y del docente (claves que usa el frontend). */
public record CitaResponse(
        @Schema(example = "1") @JsonProperty("id_cita") Long idCita,
        @Schema(example = "1") @JsonProperty("id_alumno") Long idAlumno,
        @Schema(example = "Ana Pérez") @JsonProperty("alumno_nombre") String alumnoNombre,
        @Schema(example = "alumno.prueba@alumno.ipn.mx") @JsonProperty("correo_alumno") String correoAlumno,
        @Schema(example = "1") @JsonProperty("id_docente") Long idDocente,
        @Schema(example = "Carlos Ramírez") @JsonProperty("docente_nombre") String docenteNombre,
        @Schema(example = "C-102") String cubiculo,
        @Schema(example = "2026-12-14") String fecha,
        @Schema(example = "12:00") String hora,
        @Schema(example = "Cálculo: derivadas") @JsonProperty("materia_tema") String materiaTema,
        @Schema(example = "PENDIENTE") String estado,
        @Schema(example = "90") @JsonProperty("duracion_minutos") Integer duracionMinutos,
        @Schema(example = "PRESENCIAL") String modalidad,
        @Schema(example = "Cubículo") @JsonProperty("enlace_reunion") String enlaceReunion,
        @JsonProperty("checkin_alumno") Boolean checkinAlumno,
        @JsonProperty("checkin_docente") Boolean checkinDocente,
        @JsonProperty("bitacora_acuerdos") String bitacoraAcuerdos,
        @JsonProperty("bitacora_observaciones") String bitacoraObservaciones,
        @JsonProperty("asistio_alumno") Boolean asistioAlumno) {

    public static CitaResponse de(CitaAsesoriaModel c) {
        var a = c.getAlumno();
        var d = c.getDocente();
        return new CitaResponse(
                c.getIdCita(), a.getIdUsuario(), a.getNombreCompleto(), a.getCorreoInstitucional(),
                d.getIdDocente(), d.getUsuario().getNombreCompleto(),
                d.getCubiculoNumero() != null ? d.getCubiculoNumero() : "N/A",
                c.getFecha().toString(), c.getHora().toString(), c.getMateriaTema(), c.getEstado().name(),
                c.getDuracionMinutos(), c.getModalidad(), c.getEnlaceReunion(),
                c.getCheckinAlumno(), c.getCheckinDocente(),
                c.getBitacoraAcuerdos(), c.getBitacoraObservaciones(), c.getAsistioAlumno());
    }
}
