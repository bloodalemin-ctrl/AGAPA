package com.escom.agpaa.services;

import com.escom.agpaa.dto.DepartamentoRequest;
import com.escom.agpaa.dto.DepartamentoResponse;
import com.escom.agpaa.exceptions.BadRequestException;
import com.escom.agpaa.exceptions.NotFoundException;
import com.escom.agpaa.models.DepartamentoModel;
import com.escom.agpaa.repositories.DepartamentoRepository;
import com.escom.agpaa.repositories.DocenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD del catálogo de departamentos. */
@Service
public class DepartamentoService {

    private final DepartamentoRepository repo;
    private final DocenteRepository docenteRepo;

    public DepartamentoService(DepartamentoRepository repo, DocenteRepository docenteRepo) {
        this.repo = repo;
        this.docenteRepo = docenteRepo;
    }

    @Transactional(readOnly = true)
    public List<DepartamentoResponse> listar() {
        return repo.findAll().stream().map(DepartamentoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public DepartamentoModel obtener(Integer id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Departamento " + id + " no encontrado"));
    }

    @Transactional
    public DepartamentoModel crear(DepartamentoRequest req) {
        if (repo.existsByNombreIgnoreCase(req.nombre().trim())) {
            throw new BadRequestException("Ya existe un departamento con ese nombre");
        }
        DepartamentoModel d = new DepartamentoModel();
        d.setNombre(req.nombre().trim());
        return repo.save(d);
    }

    @Transactional
    public DepartamentoModel actualizar(Integer id, DepartamentoRequest req) {
        DepartamentoModel d = obtener(id);
        String nuevo = req.nombre().trim();
        if (!nuevo.equalsIgnoreCase(d.getNombre()) && repo.existsByNombreIgnoreCase(nuevo)) {
            throw new BadRequestException("Ya existe un departamento con ese nombre");
        }
        d.setNombre(nuevo);
        return repo.save(d);
    }

    /** No se permite borrar un departamento con docentes asignados. */
    @Transactional
    public void eliminar(Integer id) {
        DepartamentoModel d = obtener(id);
        if (docenteRepo.existsByDepartamento_IdDepartamento(id)) {
            throw new BadRequestException("No se puede eliminar: hay docentes asignados a este departamento");
        }
        repo.delete(d);
    }
}
