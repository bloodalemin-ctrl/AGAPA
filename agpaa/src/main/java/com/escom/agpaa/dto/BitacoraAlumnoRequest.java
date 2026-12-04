package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Borrador de bitácora que redacta el alumno. */
public record BitacoraAlumnoRequest(
        @Schema(example = "Repasar regla de la cadena") String acuerdos,
        @Schema(example = "Dudas resueltas sobre derivadas implícitas") String observaciones) {}
