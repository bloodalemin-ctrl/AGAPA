package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Docente del directorio (CU-06). Conserva las claves que usa el frontend. */
public record DocenteResponse(
        @Schema(example = "1") @JsonProperty("id_docente") Long idDocente,
        @Schema(example = "4") @JsonProperty("id_usuario") Long idUsuario,
        @Schema(example = "Carlos Ramírez") @JsonProperty("nombre_completo") String nombreCompleto,
        @Schema(example = "docente.prueba@ipn.mx") String correo,
        @Schema(example = "1") @JsonProperty("id_departamento") Integer idDepartamento,
        @Schema(example = "Ingeniería en Sistemas Computacionales") String departamento,
        @Schema(example = "C-102") String cubiculo,
        @Schema(description = "Salón de referencia para el plano", example = "2005") String salon,
        @Schema(example = "Lunes (07:00-08:30) ") String horario,
        @Schema(example = "Disponible", allowableValues = {"Disponible", "No disponible"}) String estado,
        @Schema(example = "true") @JsonProperty("es_tiempo_completo") Boolean esTiempoCompleto) {}
