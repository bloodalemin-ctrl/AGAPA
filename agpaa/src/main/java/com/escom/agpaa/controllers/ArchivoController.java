package com.escom.agpaa.controllers;

import com.escom.agpaa.dto.ArchivoResponse;
import com.escom.agpaa.dto.ErrorResponse;
import com.escom.agpaa.dto.MensajeResponse;
import com.escom.agpaa.models.ArchivoModel;
import com.escom.agpaa.services.ArchivoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

/** Subida, listado, descarga, reemplazo y borrado de archivos (almacenados en la BD). */
@RestController
@RequestMapping("/api/archivos")
@Tag(name = "7. Archivos", description = "Gestión de archivos: PDF, PNG, JPG o TXT de máximo 5 MB")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Archivo vacío, tipo no permitido o mayor a 5 MB",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Archivo, usuario o cita no encontrado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
public class ArchivoController {

    private final ArchivoService service;

    public ArchivoController(ArchivoService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Sube un archivo",
            description = "Valida tipo y tamaño, calcula SHA-256 y guarda el binario en PostgreSQL. "
                    + "Opcionalmente se asocia a un usuario y/o a una cita.")
    @ApiResponse(responseCode = "201", description = "Archivo guardado")
    public ResponseEntity<ArchivoResponse> subir(
            @Parameter(description = "Archivo a subir") @RequestParam("file") MultipartFile file,
            @Parameter(description = "id del usuario que sube (opcional)") @RequestParam(required = false) Long idUsuario,
            @Parameter(description = "id de la cita relacionada (opcional)") @RequestParam(required = false) Long idCita) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.subir(file, idUsuario, idCita));
    }

    @GetMapping
    @Operation(summary = "Lista los archivos (solo metadatos, sin binario)")
    @ApiResponse(responseCode = "200", description = "Lista")
    public List<ArchivoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Metadatos de un archivo")
    @ApiResponse(responseCode = "200", description = "Metadatos")
    public ArchivoResponse metadatos(@PathVariable Long id) {
        return service.metadatos(id);
    }

    @GetMapping("/{id}/descargar")
    @Operation(summary = "Descarga el archivo original", description = "Devuelve los mismos bytes que se subieron (mismo SHA-256)")
    @ApiResponse(responseCode = "200", description = "Contenido binario",
            content = @Content(mediaType = "application/octet-stream", schema = @Schema(type = "string", format = "binary")))
    public ResponseEntity<byte[]> descargar(@PathVariable Long id) {
        ArchivoModel a = service.obtener(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(a.getNombreOriginal(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(
                        a.getTipoContenido() != null ? a.getTipoContenido() : "application/octet-stream"))
                .contentLength(a.getContenido().length)
                .body(a.getContenido());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Reemplaza el contenido de un archivo")
    @ApiResponse(responseCode = "200", description = "Archivo reemplazado")
    public ArchivoResponse reemplazar(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return service.reemplazar(id, file);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un archivo")
    @ApiResponse(responseCode = "200", description = "Archivo eliminado")
    public MensajeResponse eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new MensajeResponse("Archivo eliminado");
    }
}
