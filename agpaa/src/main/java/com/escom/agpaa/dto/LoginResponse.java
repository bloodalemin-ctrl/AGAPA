package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Datos de sesión que el frontend guarda en localStorage. */
public record LoginResponse(
        @Schema(example = "Inicio de sesión exitoso") String mensaje,
        @Schema(example = "1") @JsonProperty("id_usuario") Long idUsuario,
        @Schema(example = "Ana Pérez") @JsonProperty("nombre_completo") String nombreCompleto,
        @Schema(example = "ALUMNO") String rol,
        @Schema(description = "id del docente, o \"\" si el usuario no es docente", example = "1")
        @JsonProperty("id_docente") Object idDocente) {}
