package com.escom.agpaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;

/** Resultado de procesar el PDF de horario. El PDF además queda guardado como Archivo. */
public record ImportarHorarioResponse(
        @Schema(example = "PDF procesado exitosamente") String mensaje,
        @JsonProperty("bloques_detectados") List<Map<String, String>> bloquesDetectados,
        @Schema(description = "id del PDF guardado en /api/archivos", example = "2")
        @JsonProperty("id_archivo") Long idArchivo) {}
