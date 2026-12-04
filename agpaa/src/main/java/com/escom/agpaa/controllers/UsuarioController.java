package com.escom.agpaa.controllers;

import com.escom.agpaa.dto.*;
import com.escom.agpaa.services.UsuarioService;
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

/** CRUD de usuarios y registro (CU-02). */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "2. Usuarios", description = "Registro y CRUD de usuarios (alumnos, docentes, admin)")
@ApiResponses({
        @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping("/registro")
    @Operation(summary = "Registra un usuario (CU-02)",
            description = "RN-01: alumno con correo @alumno.ipn.mx, personal con @ipn.mx. RN-02: boleta obligatoria para alumnos. "
                    + "Si el rol es DOCENTE se crea su perfil docente. Envía correo de bienvenida.")
    @ApiResponse(responseCode = "201", description = "Usuario registrado")
    public ResponseEntity<MensajeResponse> registrar(@Valid @RequestBody RegistroRequest req) {
        service.registrar(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(new MensajeResponse("Registro exitoso"));
    }

    @GetMapping
    @Operation(summary = "Lista usuarios", description = "Filtro opcional por rol")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios")
    public List<UsuarioResponse> listar(
            @Parameter(description = "ALUMNO, DOCENTE, ADMIN o ADMINISTRATIVO") @RequestParam(required = false) String rol) {
        return service.listar(rol);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un usuario por id")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return UsuarioResponse.de(service.obtener(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un usuario", description = "Solo cambia los campos enviados (nombre, apellidos, contraseña, activo)")
    @ApiResponse(responseCode = "200", description = "Usuario actualizado")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest req) {
        return UsuarioResponse.de(service.actualizar(id, req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina un usuario", description = "Borra en cascada su perfil docente y sus citas")
    @ApiResponse(responseCode = "200", description = "Usuario eliminado")
    public MensajeResponse eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return new MensajeResponse("Usuario eliminado");
    }
}
