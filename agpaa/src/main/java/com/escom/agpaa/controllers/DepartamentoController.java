package com.escom.agpaa.controllers;

import com.escom.agpaa.dto.*;
import com.escom.agpaa.services.DepartamentoService;
import io.swagger.v3.oas.annotations.Operation;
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

/** CRUD del catálogo de departamentos. */
@RestController
@RequestMapping("/api/departamentos")
@Tag(name = "3. Departamentos", description = "Catálogo de departamentos académicos")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Nombre duplicado o departamento en uso",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Departamento no encontrado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
public class DepartamentoController {

    private final DepartamentoService service;

    public DepartamentoController(DepartamentoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista departamentos")
    @ApiResponse(responseCode = "200", description = "Lista")
    public List<DepartamentoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un departamento")
    @ApiResponse(responseCode = "200", description = "Departamento")
    public DepartamentoResponse obtener(@PathVariable Integer id) {
        return DepartamentoResponse.de(service.obtener(id));
    }

    @PostMapping
    @Operation(summary = "Crea un departamento")
    @ApiResponse(responseCode = "201", description = "Creado")
    public ResponseEntity<DepartamentoResponse> crear(@Valid @RequestBody DepartamentoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(DepartamentoResponse.de(service.crear(req)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Renombra un departamento")
    @ApiResponse(responseCode = "200", description = "Actualizado")
    public DepartamentoResponse actualizar(@PathVariable Integer id, @Valid @RequestBody DepartamentoRequest req) {
        return DepartamentoResponse.de(service.actualizar(id, req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un departamento", description = "Falla con 400 si tiene docentes asignados")
    @ApiResponse(responseCode = "200", description = "Eliminado")
    public MensajeResponse eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return new MensajeResponse("Departamento eliminado");
    }
}
