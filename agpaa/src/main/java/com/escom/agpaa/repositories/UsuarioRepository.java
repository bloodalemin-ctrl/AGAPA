package com.escom.agpaa.repositories;

import com.escom.agpaa.models.RolUsuario;
import com.escom.agpaa.models.UsuarioModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Acceso a datos de usuarios. */
@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {
    Optional<UsuarioModel> findByCorreoInstitucionalIgnoreCase(String correoInstitucional);
    boolean existsByCorreoInstitucionalIgnoreCase(String correoInstitucional);
    boolean existsByBoletaEmpleado(String boletaEmpleado);
    List<UsuarioModel> findByRol(RolUsuario rol);
}
