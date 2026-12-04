package com.escom.agpaa.models;

/**
 * Estados del ciclo de vida de una cita de asesoría.
 * PENDIENTE → ACEPTADA/RECHAZADA → EN_CURSO (check-in de ambos) → CONCLUIDA; CANCELADA en cualquier momento previo.
 * EN_CURSO y CONCLUIDA extienden el diccionario del análisis para el flujo QR/bitácora.
 */
public enum EstadoCita {
    PENDIENTE, ACEPTADA, EN_CURSO, CONCLUIDA, RECHAZADA, CANCELADA
}
