package com.escom.agpaa.repositories;

import com.escom.agpaa.dto.ArchivoResponse;
import com.escom.agpaa.models.ArchivoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Acceso a datos de archivos. */
@Repository
public interface ArchivoRepository extends JpaRepository<ArchivoModel, Long> {

    /** Lista metadatos SIN cargar el binario (consulta de proyección). */
    @Query("""
           select new com.escom.agpaa.dto.ArchivoResponse(
               a.idArchivo, a.nombreOriginal, a.tipoContenido, a.tamanoBytes, a.hashSha256,
               u.idUsuario, c.idCita, a.fechaSubida)
           from ArchivoModel a left join a.usuario u left join a.cita c
           order by a.idArchivo desc
           """)
    List<ArchivoResponse> listarMetadatos();
}
