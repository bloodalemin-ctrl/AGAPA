package com.escom.agpaa.services;

import com.escom.agpaa.dto.*;
import com.escom.agpaa.exceptions.BadRequestException;
import com.escom.agpaa.exceptions.NotFoundException;
import com.escom.agpaa.models.*;
import com.escom.agpaa.repositories.CitaAsesoriaRepository;
import com.escom.agpaa.repositories.DocenteRepository;
import com.escom.agpaa.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

/**
 * Ciclo de vida de las citas de asesoría: solicitud (CU-07/08), consulta (CU-09/10),
 * respuesta del docente (CU-11), check-in dual / QR y bitácora.
 */
@Service
public class CitaService {

    private static final ZoneId ZONA_CDMX = ZoneId.of("America/Mexico_City");

    private final CitaAsesoriaRepository citaRepo;
    private final UsuarioRepository usuarioRepo;
    private final DocenteRepository docenteRepo;
    private final EmailService emailService;

    public CitaService(CitaAsesoriaRepository citaRepo, UsuarioRepository usuarioRepo,
                       DocenteRepository docenteRepo, EmailService emailService) {
        this.citaRepo = citaRepo;
        this.usuarioRepo = usuarioRepo;
        this.docenteRepo = docenteRepo;
        this.emailService = emailService;
    }

    // ------------------------------------------------------------------ consultas

    @Transactional(readOnly = true)
    public List<CitaResponse> listarTodas() {
        return citaRepo.findAll().stream().map(CitaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CitaResponse obtenerResponse(Long id) {
        return CitaResponse.de(buscar(id));
    }

    /** CU-09: citas del alumno. */
    @Transactional(readOnly = true)
    public List<CitaResponse> listarPorAlumno(Long idAlumno) {
        return citaRepo.findByAlumno_IdUsuarioOrderByFechaDescHoraDesc(idAlumno).stream().map(CitaResponse::de).toList();
    }

    /** CU-10: bandeja de solicitudes del docente. */
    @Transactional(readOnly = true)
    public List<CitaResponse> listarPorDocente(Long idDocente) {
        return citaRepo.findByDocente_IdDocenteOrderByFechaDesc(idDocente).stream().map(CitaResponse::de).toList();
    }

    // ------------------------------------------------------------------ solicitud

    /**
     * CU-07/CU-08: el alumno solicita una asesoría. Valida:
     * RN-03 (90 min), RN-04 (recesos), RN-05 (sin traslape con citas ACEPTADAS),
     * fecha futura en día hábil, rol del alumno y disponibilidad del docente.
     */
    @Transactional
    public CitaAsesoriaModel solicitar(SolicitudCitaRequest r) {
        UsuarioModel alumno = usuarioRepo.findById(r.idAlumno())
                .orElseThrow(() -> new NotFoundException("Alumno " + r.idAlumno() + " no encontrado"));
        if (alumno.getRol() != RolUsuario.ALUMNO) {
            throw new BadRequestException("Solo los alumnos pueden solicitar asesorías");
        }
        DocenteModel docente = docenteRepo.findById(r.idDocente())
                .orElseThrow(() -> new NotFoundException("Docente " + r.idDocente() + " no encontrado"));
        if (Boolean.TRUE.equals(docente.getEnEmergencia())) {
            throw new BadRequestException("El profesor no está disponible temporalmente (emergencia)");
        }

        validarFechaHora(r.fecha(), r.hora());

        // RN-03: duración fija de 90 minutos
        if (r.duracionMinutos() != null && r.duracionMinutos() != ReglasNegocio.DURACION_BLOQUE_MIN) {
            throw new BadRequestException("Las asesorías duran exactamente 90 minutos (RN-03)");
        }
        // RN-05: el docente no puede tener otra cita ACEPTADA en ese bloque
        if (citaRepo.existsByDocente_IdDocenteAndFechaAndHoraAndEstado(
                docente.getIdDocente(), r.fecha(), r.hora(), EstadoCita.ACEPTADA)) {
            throw new BadRequestException("El profesor ya tiene una cita aceptada en este horario.");
        }

        CitaAsesoriaModel c = new CitaAsesoriaModel();
        c.setAlumno(alumno);
        c.setDocente(docente);
        c.setFecha(r.fecha());
        c.setHora(r.hora());
        c.setMateriaTema(r.materiaTema().trim());
        c.setEstado(EstadoCita.PENDIENTE);
        c.setDuracionMinutos(ReglasNegocio.DURACION_BLOQUE_MIN);
        c.setModalidad(normalizarModalidad(r.modalidad()));
        c.setEnlaceReunion(r.enlaceReunion());
        c = citaRepo.save(c);

        // Correo automático 1: aviso al docente de la nueva solicitud
        emailService.enviar(docente.getUsuario().getCorreoInstitucional(),
                "Nueva solicitud de asesoría",
                "<p>Hola " + docente.getUsuario().getNombreCompleto() + ",</p>"
                        + "<p><b>" + alumno.getNombreCompleto() + "</b> (" + alumno.getCorreoInstitucional()
                        + ") solicitó una asesoría:</p>" + detalle(c)
                        + "<p>Ingresa a AGPAA para aceptarla o rechazarla.</p>");
        return c;
    }

    // ------------------------------------------------------------------ respuesta del docente

    /** CU-11: el docente acepta o rechaza una solicitud PENDIENTE. */
    @Transactional
    public CitaAsesoriaModel responder(Long idCita, boolean aceptar, String enlace) {
        CitaAsesoriaModel c = buscar(idCita);
        if (c.getEstado() != EstadoCita.PENDIENTE) {
            throw new BadRequestException("Solo se pueden responder citas PENDIENTES (estado actual: " + c.getEstado() + ")");
        }
        if (aceptar && citaRepo.existsByDocente_IdDocenteAndFechaAndHoraAndEstadoAndIdCitaNot(
                c.getDocente().getIdDocente(), c.getFecha(), c.getHora(), EstadoCita.ACEPTADA, idCita)) {
            throw new BadRequestException("Ya aceptó otra cita en este mismo horario (RN-05)");
        }
        c.setEstado(aceptar ? EstadoCita.ACEPTADA : EstadoCita.RECHAZADA);
        if (enlace != null && !enlace.isBlank()) c.setEnlaceReunion(enlace.trim());
        c = citaRepo.save(c);

        // Correo automático 2: aviso al alumno de la respuesta del docente
        emailService.enviar(c.getAlumno().getCorreoInstitucional(),
                aceptar ? "Tu asesoría fue ACEPTADA" : "Tu asesoría fue RECHAZADA",
                "<p>Hola " + c.getAlumno().getNombreCompleto() + ",</p>"
                        + "<p>El profesor <b>" + c.getDocente().getUsuario().getNombreCompleto() + "</b> "
                        + (aceptar ? "<span style='color:green'>aceptó</span>" : "<span style='color:#b00'>rechazó</span>")
                        + " tu solicitud:</p>" + detalle(c));
        return c;
    }

    // ------------------------------------------------------------------ CRUD genérico

    /** Edición parcial (reprogramar, cambiar tema/modalidad o estado). Revalida reglas si cambia fecha/hora. */
    @Transactional
    public CitaResponse actualizar(Long idCita, CitaUpdateRequest r) {
        CitaAsesoriaModel c = buscar(idCita);
        LocalDate fecha = r.fecha() != null ? r.fecha() : c.getFecha();
        LocalTime hora = r.hora() != null ? r.hora() : c.getHora();
        if (r.fecha() != null || r.hora() != null) validarFechaHora(fecha, hora);
        EstadoCita estado = r.estado() != null ? parseEstado(r.estado()) : c.getEstado();
        if (estado == EstadoCita.ACEPTADA && citaRepo.existsByDocente_IdDocenteAndFechaAndHoraAndEstadoAndIdCitaNot(
                c.getDocente().getIdDocente(), fecha, hora, EstadoCita.ACEPTADA, idCita)) {
            throw new BadRequestException("El profesor ya tiene una cita aceptada en este horario.");
        }
        c.setFecha(fecha);
        c.setHora(hora);
        boolean seCancela = estado == EstadoCita.CANCELADA && c.getEstado() != EstadoCita.CANCELADA;
        c.setEstado(estado);
        if (r.materiaTema() != null && !r.materiaTema().isBlank()) c.setMateriaTema(r.materiaTema().trim());
        if (r.modalidad() != null) c.setModalidad(normalizarModalidad(r.modalidad()));
        if (r.enlaceReunion() != null) c.setEnlaceReunion(r.enlaceReunion());
        c = citaRepo.save(c);
        if (seCancela) {
            // Correo automático 3: cancelación, a ambas partes
            String cuerpo = "<p>La siguiente asesoría fue <b>CANCELADA</b>:</p>" + detalle(c);
            emailService.enviar(c.getAlumno().getCorreoInstitucional(), "Asesoría cancelada", cuerpo);
            emailService.enviar(c.getDocente().getUsuario().getCorreoInstitucional(), "Asesoría cancelada", cuerpo);
        }
        return CitaResponse.de(c);
    }

    @Transactional
    public void eliminar(Long idCita) {
        citaRepo.delete(buscar(idCita));
    }

    // ------------------------------------------------------------------ asistencia y bitácora

    /** Confirmación dual: cuando alumno y docente confirman, la cita pasa a EN_CURSO. */
    @Transactional
    public AsistenciaResponse confirmarAsistencia(Long idCita, String rol) {
        CitaAsesoriaModel c = buscar(idCita);
        if ("ALUMNO".equalsIgnoreCase(rol)) c.setCheckinAlumno(true);
        else if ("DOCENTE".equalsIgnoreCase(rol)) c.setCheckinDocente(true);
        else throw new BadRequestException("rol debe ser ALUMNO o DOCENTE");

        boolean a = Boolean.TRUE.equals(c.getCheckinAlumno());
        boolean d = Boolean.TRUE.equals(c.getCheckinDocente());
        if (a && d) c.setEstado(EstadoCita.EN_CURSO);
        citaRepo.save(c);
        return new AsistenciaResponse(a && d
                ? "¡Ambos han confirmado! La reunión ha iniciado (EN_CURSO)."
                : "Asistencia confirmada. Esperando a la otra parte.",
                c.getEstado().name(), a, d);
    }

    /** Check-in por QR: el token debe contener AGPAA-CITA-{id}. */
    @Transactional
    public EstadoResponse validarQr(Long idCita, String tokenQr) {
        CitaAsesoriaModel c = buscar(idCita);
        if (tokenQr == null || !tokenQr.contains("AGPAA-CITA-" + idCita)) {
            throw new BadRequestException("Código QR inválido o expirado.");
        }
        c.setCheckinAlumno(true);
        c.setCheckinDocente(true);
        c.setEstado(EstadoCita.EN_CURSO);
        citaRepo.save(c);
        return new EstadoResponse("🎉 ¡QR Validado con éxito! Ambos confirmados y reunión INICIADA.", "EN_CURSO");
    }

    /** El alumno envía el borrador de bitácora para que el docente lo firme. */
    @Transactional
    public void bitacoraAlumno(Long idCita, BitacoraAlumnoRequest r) {
        CitaAsesoriaModel c = buscar(idCita);
        c.setBitacoraAcuerdos(r.acuerdos());
        c.setBitacoraObservaciones(r.observaciones());
        citaRepo.save(c);
    }

    /** El docente firma la bitácora: la cita queda CONCLUIDA. */
    @Transactional
    public void firmarBitacora(Long idCita, FirmaBitacoraRequest r) {
        CitaAsesoriaModel c = buscar(idCita);
        c.setEstado(EstadoCita.CONCLUIDA);
        c.setAsistioAlumno(r.asistio() == null || r.asistio());
        if (r.notaDocente() != null && !r.notaDocente().isBlank()) {
            String previo = c.getBitacoraObservaciones() != null ? c.getBitacoraObservaciones() + "\n" : "";
            c.setBitacoraObservaciones(previo + "[Nota de Firma Docente]: " + r.notaDocente());
        }
        citaRepo.save(c);
    }

    /** Cierre directo con bitácora completa. */
    @Transactional
    public void concluirBitacora(Long idCita, ConcluirBitacoraRequest r) {
        CitaAsesoriaModel c = buscar(idCita);
        c.setEstado(EstadoCita.CONCLUIDA);
        if (r.acuerdos() != null) c.setBitacoraAcuerdos(r.acuerdos());
        if (r.observaciones() != null) c.setBitacoraObservaciones(r.observaciones());
        if (r.asistio() != null) c.setAsistioAlumno(r.asistio());
        citaRepo.save(c);
    }

    // ------------------------------------------------------------------ auxiliares

    private CitaAsesoriaModel buscar(Long id) {
        return citaRepo.findById(id).orElseThrow(() -> new NotFoundException("Cita " + id + " no encontrada"));
    }

    /** Fecha no pasada, de lunes a viernes, y bloque de 90 min fuera de recesos (RN-04). */
    private void validarFechaHora(LocalDate fecha, LocalTime hora) {
        if (fecha.isBefore(LocalDate.now(ZONA_CDMX))) {
            throw new BadRequestException("No se pueden agendar asesorías en fechas pasadas");
        }
        if (fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new BadRequestException("Las asesorías solo se agendan de lunes a viernes");
        }
        if (ReglasNegocio.bloqueEnReceso(hora)) {
            throw new BadRequestException("No se permiten asesorías en horario de receso institucional "
                    + "(10:00–10:30 y 17:30–18:00). El bloque de 90 min no debe cruzarlos.");
        }
    }

    /** Tabla HTML con los datos de la cita para los correos. */
    private String detalle(CitaAsesoriaModel c) {
        return "<table style='border-collapse:collapse'>"
                + fila("Folio", "AGPAA-CITA-" + c.getIdCita())
                + fila("Tema", c.getMateriaTema())
                + fila("Fecha", c.getFecha().toString())
                + fila("Hora", c.getHora() + " (" + c.getDuracionMinutos() + " min)")
                + fila("Modalidad", c.getModalidad())
                + fila("Lugar / enlace", c.getEnlaceReunion() != null ? c.getEnlaceReunion()
                        : "Cubículo " + c.getDocente().getCubiculoNumero())
                + fila("Estado", c.getEstado().name())
                + "</table>";
    }

    private static String fila(String k, String v) {
        return "<tr><td style='padding:4px 10px;color:#666'>" + k + "</td><td style='padding:4px 10px'><b>"
                + (v == null ? "-" : v) + "</b></td></tr>";
    }

    private String normalizarModalidad(String m) {
        if (m == null || m.isBlank()) return "PRESENCIAL";
        String v = m.trim().toUpperCase(Locale.ROOT);
        if (!v.equals("PRESENCIAL") && !v.equals("VIRTUAL")) {
            throw new BadRequestException("modalidad debe ser PRESENCIAL o VIRTUAL");
        }
        return v;
    }

    private EstadoCita parseEstado(String e) {
        try {
            return EstadoCita.valueOf(e.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new BadRequestException("Estado inválido: " + e);
        }
    }
}
