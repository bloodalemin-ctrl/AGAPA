package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Mensaje + estado resultante de la cita. */
public record EstadoResponse(
        @Schema(example = "QR validado: reunión iniciada.") String mensaje,
        @Schema(example = "EN_CURSO") String estado) {}
