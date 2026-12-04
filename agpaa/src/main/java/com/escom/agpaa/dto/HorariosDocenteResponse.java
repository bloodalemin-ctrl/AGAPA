package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Horarios completos de un docente (formato que usa el frontend). */
public record HorariosDocenteResponse(
        @Schema(example = "1") @JsonProperty("id_docente") Long idDocente,
        @JsonProperty("horarios_atencion") List<HorarioResponse> horariosAtencion) {}
