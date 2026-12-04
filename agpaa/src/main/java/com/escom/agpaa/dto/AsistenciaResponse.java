package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Resultado de la confirmación dual de asistencia. */
public record AsistenciaResponse(
        @Schema(example = "Asistencia confirmada. Esperando a la otra parte.") String mensaje,
        @Schema(example = "ACEPTADA") String estado,
        @JsonProperty("checkin_alumno") boolean checkinAlumno,
        @JsonProperty("checkin_docente") boolean checkinDocente) {}
