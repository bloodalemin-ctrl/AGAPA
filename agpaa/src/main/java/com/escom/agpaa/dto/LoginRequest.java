package com.escom.agpaa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Credenciales de inicio de sesión (CU-01). */
public record LoginRequest(
        @Schema(example = "alumno.prueba@alumno.ipn.mx") @NotBlank String correo,
        @Schema(example = "Test1234!") @NotBlank String contrasena) {}
