package com.escom.agpaa.dto;

import com.escom.agpaa.models.UsuarioModel;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Usuario sin datos sensibles (nunca se expone el hash de la contraseña). */
public record UsuarioResponse(
        @Schema(example = "1") @JsonProperty("id_usuario") Long idUsuario,
        @Schema(example = "2021630001") @JsonProperty("boleta_empleado") String boletaEmpleado,
        @Schema(example = "Ana") String nombre,
        @Schema(example = "Pérez") @JsonProperty("primer_apellido") String primerApellido,
        @Schema(example = "López") @JsonProperty("segundo_apellido") String segundoApellido,
        @Schema(example = "Ana Pérez") @JsonProperty("nombre_completo") String nombreCompleto,
        @Schema(example = "alumno.prueba@alumno.ipn.mx") @JsonProperty("correo_institucional") String correoInstitucional,
        @Schema(example = "ALUMNO") String rol,
        @Schema(example = "2026-12-04T10:00:00") @JsonProperty("fecha_registro") String fechaRegistro,
        @Schema(example = "true") Boolean activo) {

    public static UsuarioResponse de(UsuarioModel u) {
        return new UsuarioResponse(u.getIdUsuario(), u.getBoletaEmpleado(), u.getNombre(), u.getPrimerApellido(),
                u.getSegundoApellido(), u.getNombreCompleto(), u.getCorreoInstitucional(), u.getRol().name(),
                u.getFechaRegistro() != null ? u.getFechaRegistro().toString() : null, u.getActivo());
    }
}
