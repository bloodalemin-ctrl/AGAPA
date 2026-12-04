package com.escom.agpaa.services;

import com.escom.agpaa.dto.*;
import com.escom.agpaa.exceptions.BadRequestException;
import com.escom.agpaa.exceptions.NotFoundException;
import com.escom.agpaa.exceptions.UnauthorizedException;
import com.escom.agpaa.models.DocenteModel;
import com.escom.agpaa.models.RolUsuario;
import com.escom.agpaa.models.UsuarioModel;
import com.escom.agpaa.repositories.DepartamentoRepository;
import com.escom.agpaa.repositories.DocenteRepository;
import com.escom.agpaa.repositories.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Lógica de usuarios: autenticación (CU-01), registro (CU-02) y CRUD.
 * Aplica RN-01 (dominio de correo), RN-02 (boleta de alumno) y RNF-01 (BCrypt costo 12).
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;
    private final DocenteRepository docenteRepo;
    private final DepartamentoRepository departamentoRepo;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UsuarioService(UsuarioRepository usuarioRepo, DocenteRepository docenteRepo,
                          DepartamentoRepository departamentoRepo, PasswordEncoder passwordEncoder,
                          EmailService emailService) {
        this.usuarioRepo = usuarioRepo;
        this.docenteRepo = docenteRepo;
        this.departamentoRepo = departamentoRepo;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /** CU-01: valida credenciales y devuelve los datos de sesión. */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        UsuarioModel u = usuarioRepo.findByCorreoInstitucionalIgnoreCase(req.correo().trim())
                .filter(x -> passwordEncoder.matches(req.contrasena(), x.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException("Correo o contraseña incorrectos"));
        if (Boolean.FALSE.equals(u.getActivo())) {
            throw new UnauthorizedException("La cuenta está desactivada");
        }
        Object idDocente = "";
        if (u.getRol() == RolUsuario.DOCENTE) {
            idDocente = docenteRepo.findByUsuario_IdUsuario(u.getIdUsuario())
                    .<Object>map(DocenteModel::getIdDocente).orElse("");
        }
        return new LoginResponse("Inicio de sesión exitoso", u.getIdUsuario(), u.getNombreCompleto(),
                u.getRol().name(), idDocente);
    }

    /** CU-02: registra un usuario. Si es DOCENTE se crea también su perfil docente. */
    @Transactional
    public UsuarioModel registrar(RegistroRequest req) {
        RolUsuario rol = parseRol(req.rol());
        String correo = req.correoInstitucional().trim().toLowerCase(Locale.ROOT);
        String boleta = req.boletaEmpleado() != null && !req.boletaEmpleado().isBlank()
                ? req.boletaEmpleado().trim() : null;

        // RN-01: alumnos solo @alumno.ipn.mx; personal (docente/admin) solo @ipn.mx
        if (rol == RolUsuario.ALUMNO && !correo.endsWith(ReglasNegocio.DOMINIO_ALUMNO)) {
            throw new BadRequestException("Los alumnos deben registrarse con un correo @alumno.ipn.mx");
        }
        if (rol != RolUsuario.ALUMNO && !correo.endsWith(ReglasNegocio.DOMINIO_PERSONAL)) {
            throw new BadRequestException("Docentes y administradores deben usar un correo @ipn.mx");
        }
        // RN-02: boleta obligatoria y única para alumnos
        if (rol == RolUsuario.ALUMNO && boleta == null) {
            throw new BadRequestException("La boleta es obligatoria para alumnos");
        }
        if (usuarioRepo.existsByCorreoInstitucionalIgnoreCase(correo)) {
            throw new BadRequestException("El correo ya está registrado");
        }
        if (boleta != null && usuarioRepo.existsByBoletaEmpleado(boleta)) {
            throw new BadRequestException("La boleta o número de empleado ya está registrado");
        }

        UsuarioModel u = new UsuarioModel();
        u.setBoletaEmpleado(boleta);
        u.setNombre(req.nombre().trim());
        u.setPrimerApellido(req.primerApellido().trim());
        u.setSegundoApellido(req.segundoApellido());
        u.setCorreoInstitucional(correo);
        u.setPasswordHash(passwordEncoder.encode(req.contrasena())); // BCrypt costo 12 (AppConfig)
        u.setRol(rol);
        u = usuarioRepo.save(u);

        if (rol == RolUsuario.DOCENTE) {
            DocenteModel d = new DocenteModel();
            d.setUsuario(u);
            departamentoRepo.findById(1).ifPresent(d::setDepartamento);
            docenteRepo.save(d);
        }

        // Correo automático: bienvenida
        emailService.enviar(u.getCorreoInstitucional(), "Bienvenido(a) a AGPAA",
                "<p>Hola " + u.getNombreCompleto() + ",</p><p>Tu cuenta con rol <b>" + rol.name()
                        + "</b> fue creada correctamente. Ya puedes iniciar sesión con <b>"
                        + u.getCorreoInstitucional() + "</b>.</p>");
        return u;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String rol) {
        List<UsuarioModel> lista = (rol == null || rol.isBlank())
                ? usuarioRepo.findAll() : usuarioRepo.findByRol(parseRol(rol));
        return lista.stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioModel obtener(Long id) {
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuario " + id + " no encontrado"));
    }

    /** Actualización parcial: correo, rol y boleta no se cambian (identidad institucional). */
    @Transactional
    public UsuarioModel actualizar(Long id, UsuarioUpdateRequest req) {
        UsuarioModel u = obtener(id);
        if (req.nombre() != null && !req.nombre().isBlank()) u.setNombre(req.nombre().trim());
        if (req.primerApellido() != null && !req.primerApellido().isBlank()) u.setPrimerApellido(req.primerApellido().trim());
        if (req.segundoApellido() != null) u.setSegundoApellido(req.segundoApellido());
        if (req.contrasena() != null && !req.contrasena().isBlank()) u.setPasswordHash(passwordEncoder.encode(req.contrasena()));
        if (req.activo() != null) u.setActivo(req.activo());
        return usuarioRepo.save(u);
    }

    /** Elimina el usuario. La BD borra en cascada su perfil docente y sus citas. */
    @Transactional
    public void eliminar(Long id) {
        usuarioRepo.delete(obtener(id));
    }

    private RolUsuario parseRol(String rol) {
        try {
            return RolUsuario.valueOf(rol.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new BadRequestException("Rol inválido: " + rol + ". Use ALUMNO, DOCENTE, ADMIN o ADMINISTRATIVO");
        }
    }
}
