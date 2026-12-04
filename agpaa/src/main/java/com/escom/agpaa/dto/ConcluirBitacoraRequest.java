package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Cierre de la cita con bitácora completa. */
public record ConcluirBitacoraRequest(
        @Schema(example = "Entregar ejercicios el lunes") String acuerdos,
        @Schema(example = "Buen avance") String observaciones,
        @Schema(example = "true") Boolean asistio) {}
