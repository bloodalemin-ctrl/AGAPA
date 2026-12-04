package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

/** Alta/edición de bloque de atención (CU-13). */
public record HorarioRequest(
        @Schema(example = "1") @JsonProperty("id_docente") @NotNull Long idDocente,
        @Schema(description = "1 = lunes ... 5 = viernes", example = "2")
        @JsonProperty("dia_semana") @NotNull @Min(1) @Max(5) Integer diaSemana,
        @Schema(type = "string", example = "12:00") @JsonProperty("hora_inicio") @NotNull LocalTime horaInicio,
        @Schema(type = "string", example = "13:30") @JsonProperty("hora_fin") @NotNull LocalTime horaFin) {}
