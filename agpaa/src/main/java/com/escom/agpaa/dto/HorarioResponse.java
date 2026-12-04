package com.escom.agpaa.dto;

import com.escom.agpaa.models.HorarioAtencionModel;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/** Bloque de atención. */
public record HorarioResponse(
        @Schema(example = "1") @JsonProperty("id_horario") Long idHorario,
        @Schema(example = "1") @JsonProperty("id_docente") Long idDocente,
        @Schema(example = "2") @JsonProperty("dia_semana") Integer diaSemana,
        @Schema(example = "Martes") @JsonProperty("dia_nombre") String diaNombre,
        @Schema(example = "12:00") @JsonProperty("hora_inicio") String horaInicio,
        @Schema(example = "13:30") @JsonProperty("hora_fin") String horaFin) {

    private static final String[] DIAS = {"", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};

    public static String nombreDia(int dia) {
        return dia >= 1 && dia <= 5 ? DIAS[dia] : "Día " + dia;
    }

    public static HorarioResponse de(HorarioAtencionModel h) {
        return new HorarioResponse(h.getIdHorario(), h.getDocente().getIdDocente(), h.getDiaSemana(),
                nombreDia(h.getDiaSemana()), h.getHoraInicio().toString(), h.getHoraFin().toString());
    }
}
