package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

/** Solicitud de asesoría (CU-07/CU-08). */
public record SolicitudCitaRequest(
        @Schema(example = "1") @JsonProperty("id_docente") @NotNull Long idDocente,
        @Schema(example = "1") @JsonProperty("id_alumno") @NotNull Long idAlumno,
        @Schema(type = "string", example = "2026-12-14") @NotNull LocalDate fecha,
        @Schema(type = "string", example = "12:00") @NotNull LocalTime hora,
        @Schema(example = "Cálculo: derivadas") @JsonProperty("materia_tema") @NotBlank String materiaTema,
        @Schema(description = "RN-03: siempre 90", example = "90") @JsonProperty("duracion_minutos") Integer duracionMinutos,
        @Schema(example = "PRESENCIAL", allowableValues = {"PRESENCIAL", "VIRTUAL"}) String modalidad,
        @Schema(example = "https://meet.google.com/abc-defg-hij") @JsonProperty("enlace_reunion")
        @Size(max = 255) String enlaceReunion) {}
