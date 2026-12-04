package com.escom.agpaa.services;

import java.time.LocalTime;

/**
 * Reglas de negocio del análisis (Cap. 3) que comparten varios servicios.
 */
public final class ReglasNegocio {

    /** RN-03: toda asesoría dura exactamente 90 minutos. */
    public static final int DURACION_BLOQUE_MIN = 90;

    /** RN-04: recesos institucionales de ESCOM. */
    public static final LocalTime RECESO_MAT_INICIO = LocalTime.of(10, 0);
    public static final LocalTime RECESO_MAT_FIN = LocalTime.of(10, 30);
    public static final LocalTime RECESO_VESP_INICIO = LocalTime.of(17, 30);
    public static final LocalTime RECESO_VESP_FIN = LocalTime.of(18, 0);

    /** RN-01: dominios de correo institucional. */
    public static final String DOMINIO_ALUMNO = "@alumno.ipn.mx";
    public static final String DOMINIO_PERSONAL = "@ipn.mx";

    private ReglasNegocio() {}

    /**
     * RN-04: indica si el intervalo [inicio, fin) se cruza con algún receso
     * (10:00–10:30 o 17:30–18:00).
     */
    public static boolean cruzaReceso(LocalTime inicio, LocalTime fin) {
        return seTraslapan(inicio, fin, RECESO_MAT_INICIO, RECESO_MAT_FIN)
                || seTraslapan(inicio, fin, RECESO_VESP_INICIO, RECESO_VESP_FIN);
    }

    /** RN-04 aplicado a una cita: el bloque de 90 min que inicia en {@code hora}. */
    public static boolean bloqueEnReceso(LocalTime hora) {
        LocalTime fin = hora.plusMinutes(DURACION_BLOQUE_MIN);
        // Si el bloque pasa de medianoche, no es un horario válido de atención
        if (fin.isBefore(hora)) return true;
        return cruzaReceso(hora, fin);
    }

    private static boolean seTraslapan(LocalTime a1, LocalTime a2, LocalTime b1, LocalTime b2) {
        return a1.isBefore(b2) && b1.isBefore(a2);
    }
}
