package com.escom.agpaa.services;

import com.escom.agpaa.dto.DocenteRequest;
import com.escom.agpaa.dto.DocenteResponse;
import com.escom.agpaa.dto.EmergenciaResponse;
import com.escom.agpaa.dto.HorarioResponse;
import com.escom.agpaa.exceptions.BadRequestException;
import com.escom.agpaa.exceptions.NotFoundException;
import com.escom.agpaa.models.DocenteModel;
import com.escom.agpaa.models.HorarioAtencionModel;
import com.escom.agpaa.models.RolUsuario;
import com.escom.agpaa.models.UsuarioModel;
import com.escom.agpaa.repositories.DepartamentoRepository;
import com.escom.agpaa.repositories.DocenteRepository;
import com.escom.agpaa.repositories.HorarioAtencionRepository;
import com.escom.agpaa.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Directorio de docentes (CU-06), cubículo (CU-12), emergencia y CRUD de perfiles. */
@Service
public class DocenteService {

    private final DocenteRepository docenteRepo;
    private final UsuarioRepository usuarioRepo;
    private final DepartamentoRepository departamentoRepo;
    private final HorarioAtencionRepository horarioRepo;

    public DocenteService(DocenteRepository docenteRepo, UsuarioRepository usuarioRepo,
                          DepartamentoRepository departamentoRepo, HorarioAtencionRepository horarioRepo) {
        this.docenteRepo = docenteRepo;
        this.usuarioRepo = usuarioRepo;
        this.departamentoRepo = departamentoRepo;
        this.horarioRepo = horarioRepo;
    }

    @Transactional(readOnly = true)
    public List<DocenteResponse> listar() {
        return docenteRepo.findAll().stream().map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public DocenteModel obtener(Long id) {
        return docenteRepo.findById(id).orElseThrow(() -> new NotFoundException("Docente " + id + " no encontrado"));
    }

    @Transactional(readOnly = true)
    public DocenteResponse obtenerResponse(Long id) {
        return aResponse(obtener(id));
    }

    /** Crea el perfil docente de un usuario existente con rol DOCENTE. */
    @Transactional
    public DocenteResponse crear(DocenteRequest req) {
        if (req.idUsuario() == null) throw new BadRequestException("id_usuario es obligatorio");
        UsuarioModel u = usuarioRepo.findById(req.idUsuario())
                .orElseThrow(() -> new NotFoundException("Usuario " + req.idUsuario() + " no encontrado"));
        if (u.getRol() != RolUsuario.DOCENTE) {
            throw new BadRequestException("El usuario debe tener rol DOCENTE");
        }
        if (docenteRepo.findByUsuario_IdUsuario(u.getIdUsuario()).isPresent()) {
            throw new BadRequestException("El usuario ya tiene perfil docente");
        }
        DocenteModel d = new DocenteModel();
        d.setUsuario(u);
        aplicar(d, req);
        return aResponse(docenteRepo.save(d));
    }

    @Transactional
    public DocenteResponse actualizar(Long id, DocenteRequest req) {
        DocenteModel d = obtener(id);
        aplicar(d, req);
        return aResponse(docenteRepo.save(d));
    }

    /** Elimina el perfil docente (la BD borra en cascada sus horarios y citas). */
    @Transactional
    public void eliminar(Long id) {
        docenteRepo.delete(obtener(id));
    }

    /** CU-12: actualización rápida del cubículo. */
    @Transactional
    public void actualizarCubiculo(Long id, String cubiculo) {
        if (cubiculo == null || cubiculo.isBlank() || cubiculo.length() > 20) {
            throw new BadRequestException("Cubículo inválido (1 a 20 caracteres)");
        }
        DocenteModel d = obtener(id);
        d.setCubiculoNumero(cubiculo.trim());
        docenteRepo.save(d);
    }

    /** Botón de emergencia: el docente aparece como "No disponible" y no recibe solicitudes. */
    @Transactional
    public EmergenciaResponse cambiarEmergencia(Long id, boolean noDisponible) {
        DocenteModel d = obtener(id);
        d.setEnEmergencia(noDisponible);
        docenteRepo.save(d);
        return new EmergenciaResponse(noDisponible
                ? "Estado cambiado a: NO DISPONIBLE (Emergencia)"
                : "Estado restablecido a: DISPONIBLE", noDisponible);
    }

    private void aplicar(DocenteModel d, DocenteRequest req) {
        if (req.idDepartamento() != null) {
            d.setDepartamento(departamentoRepo.findById(req.idDepartamento())
                    .orElseThrow(() -> new NotFoundException("Departamento " + req.idDepartamento() + " no encontrado")));
        }
        if (req.cubiculoNumero() != null) d.setCubiculoNumero(req.cubiculoNumero().trim());
        if (req.esTiempoCompleto() != null) d.setEsTiempoCompleto(req.esTiempoCompleto());
    }

    private DocenteResponse aResponse(DocenteModel d) {
        String cub = d.getCubiculoNumero() != null ? d.getCubiculoNumero() : "C-101";
        List<HorarioAtencionModel> horarios =
                horarioRepo.findByDocente_IdDocenteOrderByDiaSemanaAscHoraInicioAsc(d.getIdDocente());
        StringBuilder h = new StringBuilder();
        for (HorarioAtencionModel x : horarios) {
            h.append(HorarioResponse.nombreDia(x.getDiaSemana())).append(" (")
                    .append(x.getHoraInicio()).append("-").append(x.getHoraFin()).append(") ");
        }
        UsuarioModel u = d.getUsuario();
        return new DocenteResponse(
                d.getIdDocente(), u.getIdUsuario(), u.getNombreCompleto(), u.getCorreoInstitucional(),
                d.getDepartamento() != null ? d.getDepartamento().getIdDepartamento() : null,
                d.getDepartamento() != null ? d.getDepartamento().getNombre() : "Sin departamento",
                cub, salonDeCubiculo(cub),
                h.length() > 0 ? h.toString() : "Sin horario registrado",
                Boolean.TRUE.equals(d.getEnEmergencia()) ? "No disponible" : "Disponible",
                d.getEsTiempoCompleto());
    }

    /** Salón de referencia para el plano del edificio (misma regla que usaba el frontend). */
    static String salonDeCubiculo(String cub) {
        if (cub.contains("110") || cub.contains("205")) return "1110";
        if (cub.contains("301") || cub.contains("213")) return "3213";
        return "2005";
    }
}
