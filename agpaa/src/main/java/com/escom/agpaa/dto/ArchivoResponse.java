package com.escom.agpaa.dto;

import com.escom.agpaa.models.ArchivoModel;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/** Metadatos de un archivo (sin el binario). */
public record ArchivoResponse(
        @Schema(example = "1") @JsonProperty("id_archivo") Long idArchivo,
        @Schema(example = "horario.pdf") @JsonProperty("nombre_original") String nombreOriginal,
        @Schema(example = "application/pdf") @JsonProperty("tipo_contenido") String tipoContenido,
        @Schema(example = "48213") @JsonProperty("tamano_bytes") Long tamanoBytes,
        @Schema(example = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08")
        @JsonProperty("hash_sha256") String hashSha256,
        @Schema(example = "1") @JsonProperty("id_usuario") Long idUsuario,
        @Schema(example = "2") @JsonProperty("id_cita") Long idCita,
        @Schema(example = "2026-12-04T10:15:00") @JsonProperty("fecha_subida") LocalDateTime fechaSubida,
        @Schema(example = "/api/archivos/1/descargar") @JsonProperty("url_descarga") String urlDescarga) {

    /** Constructor usado por la consulta de proyección del repositorio. */
    public ArchivoResponse(Long idArchivo, String nombreOriginal, String tipoContenido, Long tamanoBytes,
                           String hashSha256, Long idUsuario, Long idCita, LocalDateTime fechaSubida) {
        this(idArchivo, nombreOriginal, tipoContenido, tamanoBytes, hashSha256, idUsuario, idCita, fechaSubida,
                "/api/archivos/" + idArchivo + "/descargar");
    }

    public static ArchivoResponse de(ArchivoModel a) {
        return new ArchivoResponse(a.getIdArchivo(), a.getNombreOriginal(), a.getTipoContenido(), a.getTamanoBytes(),
                a.getHashSha256(),
                a.getUsuario() != null ? a.getUsuario().getIdUsuario() : null,
                a.getCita() != null ? a.getCita().getIdCita() : null,
                a.getFechaSubida());
    }
}
