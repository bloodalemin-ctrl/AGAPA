package com.escom.agpaa.repositories;

import com.escom.agpaa.models.UsuarioModel;
import com.escom.agpaa.models.RolUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<UsuarioModel, Long> {
    Optional<UsuarioModel> findByCorreoInstitucional(String correoInstitucional);
    List<UsuarioModel> findByRol(RolUsuario rol);
}