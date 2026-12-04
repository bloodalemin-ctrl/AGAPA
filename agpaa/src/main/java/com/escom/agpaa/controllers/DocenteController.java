package com.escom.agpaa.controllers;

import com.escom.agpaa.dto.*;
import com.escom.agpaa.services.ArchivoService;
import com.escom.agpaa.services.CitaService;
import com.escom.agpaa.services.DocenteService;
import com.escom.agpaa.services.HorarioService;
import com.escom.agpaa.services.PdfParserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Directorio y perfil de docentes (CU-06, CU-10, CU-12, CU-13). */
@RestController
@RequestMapping("/api/docentes")
@Tag(name = "4. Docentes", description = "Directorio, perfil, cubículo, emergencia, solicitudes y horarios del docente")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Docente no encontrado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
public class DocenteController {

    private final DocenteService docenteService;
    private final HorarioService horarioService;
    private final CitaService citaService;
    private final PdfParserService pdfParserService;
    private final ArchivoService archivoService;

    public DocenteController(DocenteService docenteService, HorarioService horarioService,
                             CitaService citaService, PdfParserService pdfParserService,
                             ArchivoService archivoService) {
        this.docenteService = docenteService;
        this.horarioService = horarioService;
        this.citaService = citaService;
        this.pdfParserService = pdfParserService;
        this.archivoService = archivoService;
    }

    @GetMapping
    @Operation(summary = "Directorio de docentes (CU-06)", description = "Incluye cubículo, salón para el plano, horario y estado")
    @ApiResponse(responseCode = "200", description = "Lista de docentes")
    public List<DocenteResponse> listar() {
        return docenteService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un docente")
    @ApiResponse(responseCode = "200", description = "Docente")
    public DocenteResponse obtener(@PathVariable Long id) {
        return docenteService.obtenerResponse(id);
    }

    @PostMapping
    @Operation(summary = "Crea el perfil docente de un usuario con rol DOCENTE")
    @ApiResponse(responseCode = "201", description = "Perfil creado")
    public ResponseEntity<DocenteResponse> crear(@Valid @RequestBody DocenteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(docenteService.crear(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza departamento, cubículo o tiempo completo")
    @ApiResponse(responseCode = "200", description = "Actualizado")
    public DocenteResponse actualizar(@PathVariable Long id, @Valid @RequestBody DocenteRequest req) {
        return docenteService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina el perfil docente", description = "Borra en cascada sus horarios y citas")
    @ApiResponse(responseCode = "200", description = "Eliminado")
    public MensajeResponse eliminar(@PathVariable Long id) {
        docenteService.eliminar(id);
        return new MensajeResponse("Docente eliminado");
    }

    @PatchMapping("/{id}/actualizar-cubiculo")
    @Operation(summary = "Actualiza el cubículo (CU-12)")
    @ApiResponse(responseCode = "200", description = "Cubículo actualizado")
    public MensajeResponse actualizarCubiculo(@PathVariable Long id,
                                              @Parameter(example = "C-205") @RequestParam("nuevo_cubiculo") String nuevoCubiculo) {
        docenteService.actualizarCubiculo(id, nuevoCubiculo);
        return new MensajeResponse("Cubículo actualizado");
    }

    @PatchMapping("/{id}/emergencia")
    @Operation(summary = "Activa/desactiva el modo emergencia", description = "Con noDisponible=true el docente no recibe solicitudes")
    @ApiResponse(responseCode = "200", description = "Estado cambiado")
    public EmergenciaResponse emergencia(@PathVariable Long id, @RequestParam boolean noDisponible) {
        return docenteService.cambiarEmergencia(id, noDisponible);
    }

    @GetMapping("/{id}/solicitudes")
    @Operation(summary = "Bandeja de solicitudes del docente (CU-10)")
    @ApiResponse(responseCode = "200", description = "Citas del docente")
    public List<CitaResponse> solicitudes(@PathVariable Long id) {
        return citaService.listarPorDocente(id);
    }

    @GetMapping("/{id}/horarios-completo")
    @Operation(summary = "Horarios de atención del docente (CU-13)")
    @ApiResponse(responseCode = "200", description = "Horarios")
    public HorariosDocenteResponse horarios(@PathVariable Long id) {
        return horarioService.listarPorDocente(id);
    }

    @PostMapping(value = "/{id}/importar-horario-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Procesa el PDF de horario del docente",
            description = "Procesa el PDF con Tabula (filas de asesoría/atención/tutoría/clase) y además lo guarda "
                    + "en /api/archivos asociado al usuario del docente. Campo multipart: archivo")
    @ApiResponse(responseCode = "200", description = "PDF procesado")
    public ImportarHorarioResponse importarHorarioPdf(@PathVariable Long id,
                                                      @RequestParam("archivo") MultipartFile archivo) throws Exception {
        var docente = docenteService.obtener(id); // 404 si no existe
        if (archivo.isEmpty()) {
            throw new com.escom.agpaa.exceptions.BadRequestException("El archivo PDF es requerido.");
        }
        var bloques = pdfParserService.extraerHorariosDesdePdf(archivo);   // procesar
        var guardado = archivoService.subir(archivo, docente.getUsuario().getIdUsuario(), null); // almacenar
        return new ImportarHorarioResponse("PDF procesado exitosamente", bloques, guardado.idArchivo());
    }
}
