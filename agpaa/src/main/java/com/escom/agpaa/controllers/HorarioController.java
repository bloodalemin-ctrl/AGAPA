package com.escom.agpaa.controllers;

import com.escom.agpaa.dto.*;
import com.escom.agpaa.services.HorarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD de horarios de atención (CU-13). */
@RestController
@RequestMapping("/api/horarios")
@Tag(name = "5. Horarios de atención", description = "Bloques semanales de 90 min fuera de recesos")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Bloque inválido (RN-03/RN-04)",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Horario o docente no encontrado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
public class HorarioController {

    private final HorarioService service;

    public HorarioController(HorarioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todos los horarios")
    @ApiResponse(responseCode = "200", description = "Lista")
    public List<HorarioResponse> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un horario")
    @ApiResponse(responseCode = "200", description = "Horario")
    public HorarioResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registra un bloque de atención", description = "Duración múltiplo de 90 min y sin cruzar recesos")
    @ApiResponse(responseCode = "200", description = "Horario registrado")
    public MensajeResponse crear(@Valid @RequestBody HorarioRequest req) {
        service.crear(req);
        return new MensajeResponse("Horario registrado");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifica un bloque de atención")
    @ApiResponse(responseCode = "200", description = "Horario actualizado")
    public HorarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody HorarioRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un bloque de atención")
    @ApiResponse(responseCode = "200", description = "Horario eliminado")
    public MensajeResponse eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new MensajeResponse("Horario eliminado");
    }
}
