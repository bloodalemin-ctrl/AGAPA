package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Alta/edición de departamento. */
public record DepartamentoRequest(
        @Schema(example = "Ingeniería en Inteligencia Artificial") @NotBlank @Size(max = 120) String nombre) {}
