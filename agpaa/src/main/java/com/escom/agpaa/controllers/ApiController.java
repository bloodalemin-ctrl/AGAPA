package com.escom.agpaa.controllers;

import com.escom.agpaa.models.*;
import com.escom.agpaa.models.CitaAsesoriaModel.EstadoCita;
import com.escom.agpaa.repositories.*;
import com.escom.agpaa.services.PdfParserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    private final UsuarioRepository usuarioRepo;
    private final DocenteRepository docenteRepo;
    private final HorarioAtencionRepository horarioRepo;
    private final CitaAsesoriaRepository citaRepo;
    private final PasswordEncoder passwordEncoder;
    private final PdfParserService pdfParserService;

    public ApiController(
            UsuarioRepository usuarioRepo,
            DocenteRepository docenteRepo,
            HorarioAtencionRepository horarioRepo,
            CitaAsesoriaRepository citaRepo,
            PasswordEncoder passwordEncoder,
            PdfParserService pdfParserService) {
        this.usuarioRepo = usuarioRepo;
        this.docenteRepo = docenteRepo;
        this.horarioRepo = horarioRepo;
        this.citaRepo = citaRepo;
        this.passwordEncoder = passwordEncoder;
        this.pdfParserService = pdfParserService;
    }

    // 1. LOGIN CON BCRYPT
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String correo = body.get("correo");
        String password = body.get("contrasena");

        Optional<UsuarioModel> optUser = usuarioRepo.findByCorreoInstitucional(correo);
        if (optUser.isEmpty() || !passwordEncoder.matches(password, optUser.get().getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("detail", "Correo o contraseña incorrectos"));
        }

        UsuarioModel u = optUser.get();
        Long idDocente = null;
        if (u.getRol() == RolUsuario.DOCENTE) {
            idDocente = docenteRepo.findByUsuario_IdUsuario(u.getIdUsuario())
                    .map(DocenteModel::getIdDocente).orElse(null);
        }

        return ResponseEntity.ok(Map.of(
                "mensaje", "Inicio de sesión exitoso",
                "id_usuario", u.getIdUsuario(),
                "nombre_completo", u.getNombre() + " " + u.getPrimerApellido(),
                "rol", u.getRol().name(),
                "id_docente", idDocente != null ? idDocente : ""
        ));
    }

    // 2. REGISTRO DE ALUMNO CON SEGUNDO APELLIDO Y BOLETA
    @PostMapping("/usuarios/registro")
    public ResponseEntity<?> registrarUsuario(@RequestBody Map<String, String> body) {
        String correo = body.get("correo_institucional");
        if (usuarioRepo.findByCorreoInstitucional(correo).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "El correo ya está registrado"));
        }

        UsuarioModel u = new UsuarioModel();
        u.setBoletaEmpleado(body.get("boleta_empleado"));
        u.setNombre(body.get("nombre"));
        u.setPrimerApellido(body.get("primer_apellido"));
        u.setSegundoApellido(body.get("segundo_apellido"));
        u.setCorreoInstitucional(correo);
        u.setPasswordHash(passwordEncoder.encode(body.get("contrasena")));
        u.setRol(RolUsuario.valueOf(body.get("rol")));

        usuarioRepo.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensaje", "Registro exitoso"));
    }

    // 3. DIRECTORIO DE DOCENTES CON SALÓN PARA EL PLANO
    @GetMapping("/docentes")
    public List<Map<String, Object>> obtenerDocentes() {
        List<DocenteModel> docentes = docenteRepo.findAll();
        List<Map<String, Object>> respuesta = new ArrayList<>();

        for (DocenteModel d : docentes) {
            String cub = d.getCubiculoNumero() != null ? d.getCubiculoNumero() : "C-101";
            String salon = "2005";
            if (cub.contains("102")) salon = "2005";
            else if (cub.contains("110") || cub.contains("205")) salon = "1110";
            else if (cub.contains("301") || cub.contains("213")) salon = "3213";

            List<HorarioAtencionModel> horarios = horarioRepo.findByDocente_IdDocente(d.getIdDocente());
            StringBuilder hStr = new StringBuilder();
            for (HorarioAtencionModel h : horarios) {
                hStr.append("Día ").append(h.getDiaSemana()).append(" (")
                    .append(h.getHoraInicio()).append("-").append(h.getHoraFin()).append(") ");
            }

            Map<String, Object> map = new HashMap<>();
            map.put("id_docente", d.getIdDocente());
            map.put("id_usuario", d.getUsuario().getIdUsuario());
            map.put("nombre_completo", d.getUsuario().getNombre() + " " + d.getUsuario().getPrimerApellido());
            map.put("departamento", "Ingeniería en Sistemas Computacionales");
            map.put("cubiculo", cub);
            map.put("salon", salon);
            map.put("horario", hStr.length() > 0 ? hStr.toString() : "Sin horario registrado");
            map.put("estado", "Disponible");

            respuesta.add(map);
        }
        return respuesta;
    }

    // 4. SOLICITUD DE ASESORÍAS CON VALIDACIÓN DE DURACIÓN Y RECESOS
    @PostMapping("/asesorias/solicitar")
    public ResponseEntity<?> solicitarAsesoria(@RequestBody Map<String, Object> body) {
        Long idDocente = Long.valueOf(body.get("id_docente").toString());
        Long idAlumno = Long.valueOf(body.get("id_alumno").toString());
        LocalTime hora = LocalTime.parse(body.get("hora").toString());
        LocalDate fecha = LocalDate.parse(body.get("fecha").toString());

        // Validar recesos de ESCOM
        if ((hora.isAfter(LocalTime.of(9, 59)) && hora.isBefore(LocalTime.of(10, 30))) ||
            (hora.isAfter(LocalTime.of(17, 59)) && hora.isBefore(LocalTime.of(18, 30)))) {
            return ResponseEntity.badRequest().body(Map.of("detail", "No se permiten asesorías en horarios de receso institucional."));
        }

        // Validar traslape con citas confirmadas
        if (citaRepo.findByDocente_IdDocenteAndFechaAndHoraAndEstado(idDocente, fecha, hora, EstadoCita.ACEPTADA).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "El profesor ya tiene una cita aceptada en este horario."));
        }

        CitaAsesoriaModel c = new CitaAsesoriaModel();
        c.setAlumno(usuarioRepo.findById(idAlumno).orElseThrow());
        c.setDocente(docenteRepo.findById(idDocente).orElseThrow());
        c.setFecha(fecha);
        c.setHora(hora);
        c.setMateriaTema(body.get("materia_tema").toString());
        c.setEstado(EstadoCita.PENDIENTE);

        if (body.containsKey("duracion_minutos")) {
            c.setDuracionMinutos(Integer.valueOf(body.get("duracion_minutos").toString()));
        }
        if (body.containsKey("modalidad")) {
            c.setModalidad(body.get("modalidad").toString());
        }
        if (body.containsKey("enlace_reunion")) {
            c.setEnlaceReunion(body.get("enlace_reunion").toString());
        }

        citaRepo.save(c);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensaje", "Solicitud de asesoría enviada con éxito"));
    }

    // 5. OBTENER ASESORÍAS POR ALUMNO
    @GetMapping("/asesorias/alumno/{idAlumno}")
    public List<Map<String, Object>> obtenerPorAlumno(@PathVariable Long idAlumno) {
        List<CitaAsesoriaModel> citas = citaRepo.findByAlumno_IdUsuario(idAlumno);
        List<Map<String, Object>> resp = new ArrayList<>();
        for (CitaAsesoriaModel c : citas) {
            Map<String, Object> map = new HashMap<>();
            map.put("id_cita", c.getIdCita());
            map.put("docente_nombre", c.getDocente().getUsuario().getNombre() + " " + c.getDocente().getUsuario().getPrimerApellido());
            map.put("cubiculo", c.getDocente().getCubiculoNumero() != null ? c.getDocente().getCubiculoNumero() : "N/A");
            map.put("fecha", c.getFecha().toString());
            map.put("hora", c.getHora().toString());
            map.put("materia_tema", c.getMateriaTema());
            map.put("estado", c.getEstado().name());
            map.put("duracion_minutos", c.getDuracionMinutos());
            map.put("modalidad", c.getModalidad());
            map.put("enlace_reunion", c.getEnlaceReunion());
            map.put("checkin_alumno", c.getCheckinAlumno());
            map.put("checkin_docente", c.getCheckinDocente());
            map.put("bitacora_acuerdos", c.getBitacoraAcuerdos());
            map.put("bitacora_observaciones", c.getBitacoraObservaciones());
            resp.add(map);
        }
        return resp;
    }

    // 6. OBTENER SOLICITUDES POR DOCENTE
    @GetMapping("/docentes/{idDocente}/solicitudes")
    public List<Map<String, Object>> obtenerPorDocente(@PathVariable Long idDocente) {
        List<CitaAsesoriaModel> citas = citaRepo.findByDocente_IdDocenteOrderByFechaDesc(idDocente);
        List<Map<String, Object>> resp = new ArrayList<>();
        for (CitaAsesoriaModel c : citas) {
            Map<String, Object> map = new HashMap<>();
            map.put("id_cita", c.getIdCita());
            map.put("alumno_nombre", c.getAlumno().getNombre() + " " + c.getAlumno().getPrimerApellido());
            map.put("correo_alumno", c.getAlumno().getCorreoInstitucional());
            map.put("fecha", c.getFecha().toString());
            map.put("hora", c.getHora().toString());
            map.put("materia_tema", c.getMateriaTema());
            map.put("estado", c.getEstado().name());
            map.put("duracion_minutos", c.getDuracionMinutos());
            map.put("modalidad", c.getModalidad());
            map.put("enlace_reunion", c.getEnlaceReunion());
            map.put("checkin_alumno", c.getCheckinAlumno());
            map.put("checkin_docente", c.getCheckinDocente());
            map.put("bitacora_acuerdos", c.getBitacoraAcuerdos());
            map.put("bitacora_observaciones", c.getBitacoraObservaciones());
            resp.add(map);
        }
        return resp;
    }

    // 7. RESPONDER SOLICITUD DOCENTE (ACEPTAR / RECHAZAR)
    @PatchMapping("/asesorias/{idCita}/responder")
    public ResponseEntity<?> responderCita(
            @PathVariable Long idCita, 
            @RequestParam boolean aceptar,
            @RequestParam(required = false) String enlace) {
        CitaAsesoriaModel c = citaRepo.findById(idCita).orElseThrow();
        c.setEstado(aceptar ? EstadoCita.ACEPTADA : EstadoCita.RECHAZADA);
        if (enlace != null && !enlace.isBlank()) {
            c.setEnlaceReunion(enlace);
        }
        citaRepo.save(c);
        return ResponseEntity.ok(Map.of("mensaje", "Estado actualizado"));
    }

    // 8. ACTUALIZAR CUBÍCULO DOCENTE
    @PatchMapping("/docentes/{idDocente}/actualizar-cubiculo")
    public ResponseEntity<?> actualizarCubiculo(@PathVariable Long idDocente, @RequestParam String nuevo_cubiculo) {
        DocenteModel d = docenteRepo.findById(idDocente).orElseThrow();
        d.setCubiculoNumero(nuevo_cubiculo);
        docenteRepo.save(d);
        return ResponseEntity.ok(Map.of("mensaje", "Cubículo actualizado"));
    }

    // 9. GESTIÓN DE HORARIOS DE ATENCIÓN
    @GetMapping("/docentes/{idDocente}/horarios-completo")
    public Map<String, Object> obtenerHorariosDocente(@PathVariable Long idDocente) {
        List<HorarioAtencionModel> lista = horarioRepo.findByDocente_IdDocente(idDocente);
        String[] dias = {"", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};
        List<Map<String, Object>> hList = new ArrayList<>();
        for (HorarioAtencionModel h : lista) {
            hList.add(Map.of(
                    "id_horario", h.getIdHorario(),
                    "dia_semana", h.getDiaSemana(),
                    "dia_nombre", dias[h.getDiaSemana()],
                    "hora_inicio", h.getHoraInicio().toString(),
                    "hora_fin", h.getHoraFin().toString()
            ));
        }
        return Map.of("id_docente", idDocente, "horarios_atencion", hList);
    }

    @PostMapping("/horarios")
    public ResponseEntity<?> agregarHorario(@RequestBody Map<String, Object> body) {
        Long idDocente = Long.valueOf(body.get("id_docente").toString());
        HorarioAtencionModel h = new HorarioAtencionModel();
        h.setDocente(docenteRepo.findById(idDocente).orElseThrow());
        h.setDiaSemana(Integer.valueOf(body.get("dia_semana").toString()));
        h.setHoraInicio(LocalTime.parse(body.get("hora_inicio").toString()));
        h.setHoraFin(LocalTime.parse(body.get("hora_fin").toString()));
        horarioRepo.save(h);
        return ResponseEntity.ok(Map.of("mensaje", "Horario registrado"));
    }

    @DeleteMapping("/horarios/{idHorario}")
    public ResponseEntity<?> eliminarHorario(@PathVariable Long idHorario) {
        horarioRepo.deleteById(idHorario);
        return ResponseEntity.ok(Map.of("mensaje", "Horario eliminado"));
    }

    // 10. IMPORTAR HORARIO DESDE PDF
    @PostMapping("/docentes/{idDocente}/importar-horario-pdf")
    public ResponseEntity<?> importarHorarioPdf(
            @PathVariable Long idDocente, 
            @RequestParam("archivo") MultipartFile archivo) {
        if (archivo.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "El archivo PDF es requerido."));
        }

        try {
            List<Map<String, String>> resultados = pdfParserService.extraerHorariosDesdePdf(archivo);
            return ResponseEntity.ok(Map.of(
                    "mensaje", "PDF procesado exitosamente",
                    "bloques_detectados", resultados
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("detail", "Error al parsear el PDF: " + e.getMessage()));
        }
    }

// 11. CONFIRMACIÓN DUAL DE ASISTENCIA (SEGURO CONTRA NULLs)
@PatchMapping("/asesorias/{idCita}/confirmar-asistencia")
public ResponseEntity<?> confirmarAsistencia(
        @PathVariable Long idCita,
        @RequestParam String rol) {

    return citaRepo.findById(idCita).map(cita -> {
        if ("ALUMNO".equalsIgnoreCase(rol)) {
            cita.setCheckinAlumno(true);
        } else if ("DOCENTE".equalsIgnoreCase(rol)) {
            cita.setCheckinDocente(true);
        }

        boolean checkAlumno = Boolean.TRUE.equals(cita.getCheckinAlumno());
        boolean checkDocente = Boolean.TRUE.equals(cita.getCheckinDocente());
        boolean ambosConfirmaron = checkAlumno && checkDocente;

        if (ambosConfirmaron) {
            cita.setEstado(EstadoCita.EN_CURSO);
        }

        citaRepo.save(cita);

        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", ambosConfirmaron 
                ? "¡Ambos han confirmado! La reunión ha iniciado (EN_CURSO)." 
                : "Asistencia confirmada. Esperando a la otra parte.");
        resp.put("estado", cita.getEstado() != null ? cita.getEstado().name() : "PENDIENTE");
        resp.put("checkin_alumno", checkAlumno);
        resp.put("checkin_docente", checkDocente);

        return ResponseEntity.ok(resp);
    }).orElse(ResponseEntity.notFound().build());
}

// 12. CONCLUIR Y FIRMAR BITÁCORA (SEGURO CONTRA NULLs)
@PatchMapping("/asesorias/{idCita}/concluir-bitacora")
public ResponseEntity<?> concluirConBitacora(
        @PathVariable Long idCita,
        @RequestBody Map<String, Object> body) {

    return citaRepo.findById(idCita).map(cita -> {
        cita.setEstado(EstadoCita.CONCLUIDA);
        if (body.get("acuerdos") != null) {
            cita.setBitacoraAcuerdos(body.get("acuerdos").toString());
        }
        if (body.get("observaciones") != null) {
            cita.setBitacoraObservaciones(body.get("observaciones").toString());
        }
        if (body.get("asistio") != null) {
            cita.setAsistioAlumno(Boolean.valueOf(body.get("asistio").toString()));
        }

        citaRepo.save(cita);

        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Bitácora guardada exitosamente.");
        return ResponseEntity.ok(resp);
    }).orElse(ResponseEntity.notFound().build());
}
// A. Conmutar Estado de Emergencia del Docente
@PatchMapping("/docentes/{idDocente}/emergencia")
public ResponseEntity<?> toggleEmergencia(@PathVariable Long idDocente, @RequestParam boolean noDisponible) {
    return docenteRepo.findById(idDocente).map(doc -> {
        // Asumiendo que agregas 'estadoEmergencia' en DocenteModel (o lo guardas temporalmente)
        doc.setEsTiempoCompleto(!noDisponible); // O un campo dedicado
        docenteRepo.save(doc);
        return ResponseEntity.ok(Map.of(
            "mensaje", noDisponible ? "Estado cambiado a: NO DISPONIBLE (Emergencia)" : "Estado restablecido a: DISPONIBLE",
            "no_disponible", noDisponible
        ));
    }).orElse(ResponseEntity.notFound().build());
}

// B. Check-in mediante Código QR escaneado por el Alumno
@PostMapping("/asesorias/{idCita}/validar-qr")
public ResponseEntity<?> validarQrCheckin(@PathVariable Long idCita, @RequestBody Map<String, String> body) {
    String tokenQr = body.get("token_qr");
    return citaRepo.findById(idCita).map(cita -> {
        // Valida que el token coincida con el folio o secreto de la cita
        if (tokenQr != null && tokenQr.contains("AGPAA-CITA-" + idCita)) {
            cita.setCheckinDocente(true);
            cita.setCheckinAlumno(true);
            cita.setEstado(EstadoCita.EN_CURSO);
            citaRepo.save(cita);

            Map<String, Object> resp = new HashMap<>();
            resp.put("mensaje", "🎉 ¡QR Validado con éxito! Ambos confirmados y reunión INICIADA.");
            resp.put("estado", "EN_CURSO");
            return ResponseEntity.ok(resp);
        } else {
            return ResponseEntity.badRequest().body(Map.of("detail", "Código QR inválido o expirado."));
        }
    }).orElse(ResponseEntity.notFound().build());
}

// C. Alumno crea Bitácora Inicial
@PostMapping("/asesorias/{idCita}/bitacora-alumno")
public ResponseEntity<?> crearBitacoraAlumno(@PathVariable Long idCita, @RequestBody Map<String, Object> body) {
    return citaRepo.findById(idCita).map(cita -> {
        cita.setBitacoraAcuerdos((String) body.get("acuerdos"));
        cita.setBitacoraObservaciones((String) body.get("observaciones"));
        citaRepo.save(cita);
        return ResponseEntity.ok(Map.of("mensaje", "Borrador de bitácora enviado al docente para firma."));
    }).orElse(ResponseEntity.notFound().build());
}

// D. Docente Firma la Bitácora y Concluye
@PatchMapping("/asesorias/{idCita}/firmar-bitacora")
public ResponseEntity<?> firmarBitacoraDocente(@PathVariable Long idCita, @RequestBody Map<String, Object> body) {
    return citaRepo.findById(idCita).map(cita -> {
        cita.setEstado(EstadoCita.CONCLUIDA);
        cita.setAsistioAlumno(Boolean.valueOf(body.getOrDefault("asistio", true).toString()));
        if (body.containsKey("notaDocente")) {
            String anterior = cita.getBitacoraObservaciones() != null ? cita.getBitacoraObservaciones() + "\n" : "";
            cita.setBitacoraObservaciones(anterior + "[Nota de Firma Docente]: " + body.get("notaDocente"));
        }
        citaRepo.save(cita);
        return ResponseEntity.ok(Map.of("mensaje", "Bitácora firmada digitalmente y asesoría CONCLUIDA."));
    }).orElse(ResponseEntity.notFound().build());
}
}