package com.escom.agpaa.controllers;

import com.escom.agpaa.dto.*;
import com.escom.agpaa.services.CitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Citas de asesoría (CU-07 a CU-11) y flujo de asistencia/bitácora. */
@RestController
@RequestMapping("/api/asesorias")
@Tag(name = "6. Asesorías", description = "Solicitud, respuesta, asistencia (QR) y bitácora de citas")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Regla de negocio incumplida (receso, traslape, 90 min, fecha)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Cita, alumno o docente no encontrado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
public class CitaController {

    private final CitaService service;

    public CitaController(CitaService service) {
        this.service = service;
    }

    @PostMapping("/solicitar")
    @Operation(summary = "Solicita una asesoría (CU-07/08)",
            description = "Valida RN-03 (90 min), RN-04 (recesos 10:00–10:30 y 17:30–18:00), RN-05 (sin traslape), "
                    + "día hábil y fecha futura. Estado inicial PENDIENTE. Notifica por correo al docente.")
    @ApiResponse(responseCode = "201", description = "Solicitud creada")
    public ResponseEntity<MensajeResponse> solicitar(@Valid @RequestBody SolicitudCitaRequest req) {
        service.solicitar(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MensajeResponse("Solicitud de asesoría enviada con éxito"));
    }

    @GetMapping
    @Operation(summary = "Lista todas las citas")
    @ApiResponse(responseCode = "200", description = "Lista")
    public List<CitaResponse> listar() {
        return service.listarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una cita")
    @ApiResponse(responseCode = "200", description = "Cita")
    public CitaResponse obtener(@PathVariable Long id) {
        return service.obtenerResponse(id);
    }

    @GetMapping("/alumno/{idAlumno}")
    @Operation(summary = "Citas de un alumno (CU-09)")
    @ApiResponse(responseCode = "200", description = "Citas del alumno")
    public List<CitaResponse> porAlumno(@PathVariable Long idAlumno) {
        return service.listarPorAlumno(idAlumno);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita una cita", description = "Reprogramar, cambiar tema/modalidad o estado (p. ej. CANCELADA)")
    @ApiResponse(responseCode = "200", description = "Cita actualizada")
    public CitaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CitaUpdateRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una cita")
    @ApiResponse(responseCode = "200", description = "Cita eliminada")
    public MensajeResponse eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new MensajeResponse("Cita eliminada");
    }

    @PatchMapping("/{id}/responder")
    @Operation(summary = "El docente acepta o rechaza (CU-11)", description = "Solo citas PENDIENTES. Notifica por correo al alumno.")
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    public MensajeResponse responder(@PathVariable Long id,
                                     @RequestParam boolean aceptar,
                                     @Parameter(description = "Enlace de reunión (opcional)") @RequestParam(required = false) String enlace) {
        service.responder(id, aceptar, enlace);
        return new MensajeResponse("Estado actualizado");
    }

    @PatchMapping("/{id}/confirmar-asistencia")
    @Operation(summary = "Confirmación dual de asistencia", description = "Cuando ALUMNO y DOCENTE confirman, pasa a EN_CURSO")
    @ApiResponse(responseCode = "200", description = "Asistencia registrada")
    public AsistenciaResponse confirmarAsistencia(@PathVariable Long id,
                                                  @Parameter(example = "ALUMNO") @RequestParam String rol) {
        return service.confirmarAsistencia(id, rol);
    }

    @PostMapping("/{id}/validar-qr")
    @Operation(summary = "Check-in por código QR", description = "El token debe contener AGPAA-CITA-{id}")
    @ApiResponse(responseCode = "200", description = "QR válido, cita EN_CURSO")
    public EstadoResponse validarQr(@PathVariable Long id, @Valid @RequestBody QrRequest req) {
        return service.validarQr(id, req.tokenQr());
    }

    @PostMapping("/{id}/bitacora-alumno")
    @Operation(summary = "El alumno envía el borrador de bitácora")
    @ApiResponse(responseCode = "200", description = "Borrador guardado")
    public MensajeResponse bitacoraAlumno(@PathVariable Long id, @RequestBody BitacoraAlumnoRequest req) {
        service.bitacoraAlumno(id, req);
        return new MensajeResponse("Borrador de bitácora enviado al docente para firma.");
    }

    @PatchMapping("/{id}/firmar-bitacora")
    @Operation(summary = "El docente firma la bitácora y concluye la cita")
    @ApiResponse(responseCode = "200", description = "Cita CONCLUIDA")
    public MensajeResponse firmarBitacora(@PathVariable Long id, @RequestBody FirmaBitacoraRequest req) {
        service.firmarBitacora(id, req);
        return new MensajeResponse("Bitácora firmada digitalmente y asesoría CONCLUIDA.");
    }

    @PatchMapping("/{id}/concluir-bitacora")
    @Operation(summary = "Concluye la cita con bitácora completa")
    @ApiResponse(responseCode = "200", description = "Cita CONCLUIDA")
    public MensajeResponse concluirBitacora(@PathVariable Long id, @RequestBody ConcluirBitacoraRequest req) {
        service.concluirBitacora(id, req);
        return new MensajeResponse("Bitácora guardada exitosamente.");
    }
}
