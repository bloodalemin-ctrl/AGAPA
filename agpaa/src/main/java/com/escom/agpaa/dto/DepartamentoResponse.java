package com.escom.agpaa.dto;

import com.escom.agpaa.models.DepartamentoModel;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Departamento académico. */
public record DepartamentoResponse(
        @Schema(example = "1") @JsonProperty("id_departamento") Integer idDepartamento,
        @Schema(example = "Ingeniería en Sistemas Computacionales") String nombre) {

    public static DepartamentoResponse de(DepartamentoModel d) {
        return new DepartamentoResponse(d.getIdDepartamento(), d.getNombre());
    }
}
