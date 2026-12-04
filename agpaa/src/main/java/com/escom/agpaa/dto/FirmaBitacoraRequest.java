package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Firma del docente sobre la bitácora (concluye la cita). */
public record FirmaBitacoraRequest(
        @Schema(example = "true") Boolean asistio,
        @Schema(example = "El alumno llegó puntual") String notaDocente) {}
