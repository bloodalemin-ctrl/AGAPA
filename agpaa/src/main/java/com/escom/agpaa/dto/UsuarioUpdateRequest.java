package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/** Actualización parcial de usuario: solo se cambian los campos no nulos. */
public record UsuarioUpdateRequest(
        @Schema(example = "Diego") @Size(max = 100) String nombre,
        @Schema(example = "Luna") @JsonProperty("primer_apellido") @Size(max = 100) String primerApellido,
        @Schema(example = "Mora") @JsonProperty("segundo_apellido") @Size(max = 100) String segundoApellido,
        @Schema(description = "Nueva contraseña (opcional)", example = "Nueva1234!")
        @Size(min = 6, max = 72) String contrasena,
        @Schema(example = "true") Boolean activo) {}
