package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Respuesta simple de confirmación. */
@Schema(description = "Mensaje de confirmación")
public record MensajeResponse(
        @Schema(example = "Operación realizada con éxito") String mensaje) {}
