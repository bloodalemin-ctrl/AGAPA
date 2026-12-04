package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Resultado del botón de emergencia del docente. */
public record EmergenciaResponse(
        @Schema(example = "Estado cambiado a: NO DISPONIBLE (Emergencia)") String mensaje,
        @JsonProperty("no_disponible") boolean noDisponible) {}
