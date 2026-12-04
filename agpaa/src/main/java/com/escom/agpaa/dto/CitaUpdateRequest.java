package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

/** Edición parcial de una cita (PUT): solo se aplican los campos no nulos. */
public record CitaUpdateRequest(
        @Schema(type = "string", example = "2026-12-15") LocalDate fecha,
        @Schema(type = "string", example = "13:30") LocalTime hora,
        @Schema(example = "Cálculo: integrales") @JsonProperty("materia_tema") String materiaTema,
        @Schema(example = "VIRTUAL", allowableValues = {"PRESENCIAL", "VIRTUAL"}) String modalidad,
        @Schema(example = "https://meet.google.com/xyz") @JsonProperty("enlace_reunion") @Size(max = 255) String enlaceReunion,
        @Schema(example = "CANCELADA",
                allowableValues = {"PENDIENTE", "ACEPTADA", "EN_CURSO", "CONCLUIDA", "RECHAZADA", "CANCELADA"})
        String estado) {}
