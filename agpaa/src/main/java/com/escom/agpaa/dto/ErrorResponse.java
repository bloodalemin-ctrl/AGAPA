package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Respuesta de error uniforme. */
@Schema(description = "Error de la API")
public record ErrorResponse(
        @Schema(description = "Motivo del error", example = "El profesor ya tiene una cita aceptada en este horario.")
        String detail) {}
