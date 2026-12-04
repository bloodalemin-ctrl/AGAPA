package com.escom.agpaa.controllers;

import com.escom.agpaa.dto.ErrorResponse;
import com.escom.agpaa.dto.LoginRequest;
import com.escom.agpaa.dto.LoginResponse;
import com.escom.agpaa.services.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/** Autenticación (CU-01). */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Autenticación", description = "Inicio de sesión con BCrypt")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión (CU-01)",
            description = "Valida correo y contraseña. id_docente es \"\" si el usuario no es docente. "
                    + "Usuarios de prueba: alumno.prueba@alumno.ipn.mx / docente.prueba@ipn.mx, contraseña Test1234!")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión iniciada"),
            @ApiResponse(responseCode = "400", description = "Datos incompletos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))})
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return usuarioService.login(req);
    }
}
