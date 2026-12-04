package com.escom.agpaa.services;

import com.escom.agpaa.dto.HorarioRequest;
import com.escom.agpaa.dto.HorarioResponse;
import com.escom.agpaa.dto.HorariosDocenteResponse;
import com.escom.agpaa.exceptions.BadRequestException;
import com.escom.agpaa.exceptions.NotFoundException;
import com.escom.agpaa.models.HorarioAtencionModel;
import com.escom.agpaa.repositories.DocenteRepository;
import com.escom.agpaa.repositories.HorarioAtencionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

/** Gestión de horarios de atención (CU-13). */
@Service
public class HorarioService {

    private final HorarioAtencionRepository horarioRepo;
    private final DocenteRepository docenteRepo;

    public HorarioService(HorarioAtencionRepository horarioRepo, DocenteRepository docenteRepo) {
        this.horarioRepo = horarioRepo;
        this.docenteRepo = docenteRepo;
    }

    @Transactional(readOnly = true)
    public List<HorarioResponse> listarTodos() {
        return horarioRepo.findAll().stream().map(HorarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public HorariosDocenteResponse listarPorDocente(Long idDocente) {
        if (!docenteRepo.existsById(idDocente)) throw new NotFoundException("Docente " + idDocente + " no encontrado");
        List<HorarioResponse> lista = horarioRepo.findByDocente_IdDocenteOrderByDiaSemanaAscHoraInicioAsc(idDocente)
                .stream().map(HorarioResponse::de).toList();
        return new HorariosDocenteResponse(idDocente, lista);
    }

    @Transactional(readOnly = true)
    public HorarioResponse obtener(Long id) {
        return HorarioResponse.de(buscar(id));
    }

    @Transactional
    public HorarioResponse crear(HorarioRequest req) {
        HorarioAtencionModel h = new HorarioAtencionModel();
        aplicar(h, req);
        return HorarioResponse.de(horarioRepo.save(h));
    }

    @Transactional
    public HorarioResponse actualizar(Long id, HorarioRequest req) {
        HorarioAtencionModel h = buscar(id);
        aplicar(h, req);
        return HorarioResponse.de(horarioRepo.save(h));
    }

    @Transactional
    public void eliminar(Long id) {
        horarioRepo.delete(buscar(id));
    }

    private HorarioAtencionModel buscar(Long id) {
        return horarioRepo.findById(id).orElseThrow(() -> new NotFoundException("Horario " + id + " no encontrado"));
    }

    /** Valida RN-03 (bloques completos de 90 min) y RN-04 (sin cruzar recesos). */
    private void aplicar(HorarioAtencionModel h, HorarioRequest req) {
        if (!req.horaFin().isAfter(req.horaInicio())) {
            throw new BadRequestException("hora_fin debe ser posterior a hora_inicio");
        }
        long minutos = Duration.between(req.horaInicio(), req.horaFin()).toMinutes();
        if (minutos % ReglasNegocio.DURACION_BLOQUE_MIN != 0) {
            throw new BadRequestException("El horario debe formarse con bloques completos de 90 minutos (RN-03)");
        }
        if (ReglasNegocio.cruzaReceso(req.horaInicio(), req.horaFin())) {
            throw new BadRequestException("El horario no puede cruzar los recesos 10:00–10:30 ni 17:30–18:00 (RN-04)");
        }
        h.setDocente(docenteRepo.findById(req.idDocente())
                .orElseThrow(() -> new NotFoundException("Docente " + req.idDocente() + " no encontrado")));
        h.setDiaSemana(req.diaSemana());
        h.setHoraInicio(req.horaInicio());
        h.setHoraFin(req.horaFin());
    }
}
