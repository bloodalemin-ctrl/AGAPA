package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * Alta/edición de perfil docente. En el alta id_usuario es obligatorio y debe
 * pertenecer a un usuario con rol DOCENTE; en la edición se ignora.
 */
public record DocenteRequest(
        @Schema(example = "4") @JsonProperty("id_usuario") Long idUsuario,
        @Schema(example = "1") @JsonProperty("id_departamento") Integer idDepartamento,
        @Schema(example = "C-102") @JsonProperty("cubiculo_numero") @Size(max = 20) String cubiculoNumero,
        @Schema(example = "true") @JsonProperty("es_tiempo_completo") Boolean esTiempoCompleto) {}
