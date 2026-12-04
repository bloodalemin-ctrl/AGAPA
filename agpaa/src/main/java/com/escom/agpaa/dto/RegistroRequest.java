package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Alta de usuario (CU-02). Alumnos: correo @alumno.ipn.mx y boleta obligatoria. */
public record RegistroRequest(
        @Schema(example = "2023630099") @JsonProperty("boleta_empleado") @Size(max = 20) String boletaEmpleado,
        @Schema(example = "Diego") @NotBlank @Size(max = 100) String nombre,
        @Schema(example = "Luna") @JsonProperty("primer_apellido") @NotBlank @Size(max = 100) String primerApellido,
        @Schema(example = "Mora") @JsonProperty("segundo_apellido") @Size(max = 100) String segundoApellido,
        @Schema(example = "diego.luna@alumno.ipn.mx") @JsonProperty("correo_institucional")
        @NotBlank @Email @Size(max = 150) String correoInstitucional,
        @Schema(example = "Test1234!") @NotBlank @Size(min = 6, max = 72) String contrasena,
        @Schema(example = "ALUMNO", allowableValues = {"ALUMNO", "DOCENTE", "ADMIN", "ADMINISTRATIVO"})
        @NotBlank String rol) {}
