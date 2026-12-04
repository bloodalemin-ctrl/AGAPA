package com.escom.agpaa.services;

import com.escom.agpaa.dto.ArchivoResponse;
import com.escom.agpaa.exceptions.BadRequestException;
import com.escom.agpaa.exceptions.NotFoundException;
import com.escom.agpaa.models.ArchivoModel;
import com.escom.agpaa.repositories.ArchivoRepository;
import com.escom.agpaa.repositories.CitaAsesoriaRepository;
import com.escom.agpaa.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Gestión de archivos: subir, procesar (validar tipo/tamaño y calcular SHA-256),
 * almacenar en PostgreSQL y recuperar.
 */
@Service
public class ArchivoService {

    /** Límite de 5 MB (también configurado en spring.servlet.multipart). */
    public static final long MAX_BYTES = 5L * 1024 * 1024;

    /** Tipos permitidos por extensión → MIME. */
    private static final Map<String, String> TIPOS = Map.of(
            "pdf", "application/pdf",
            "png", "image/png",
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "txt", "text/plain");

    private final ArchivoRepository archivoRepo;
    private final UsuarioRepository usuarioRepo;
    private final CitaAsesoriaRepository citaRepo;

    public ArchivoService(ArchivoRepository archivoRepo, UsuarioRepository usuarioRepo,
                          CitaAsesoriaRepository citaRepo) {
        this.archivoRepo = archivoRepo;
        this.usuarioRepo = usuarioRepo;
        this.citaRepo = citaRepo;
    }

    /** Valida y guarda el archivo; opcionalmente lo asocia a un usuario y/o a una cita. */
    @Transactional
    public ArchivoResponse subir(MultipartFile file, Long idUsuario, Long idCita) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Debe enviar un archivo no vacío en el campo 'file'");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BadRequestException("El archivo excede el límite de 5 MB");
        }
        String nombre = limpiarNombre(file.getOriginalFilename());
        String extension = nombre.contains(".")
                ? nombre.substring(nombre.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        String mime = TIPOS.get(extension);
        if (mime == null) {
            throw new BadRequestException("Tipo de archivo no permitido. Use PDF, PNG, JPG o TXT");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("No se pudo leer el archivo: " + e.getMessage());
        }
        if ("pdf".equals(extension) && !empiezaCon(bytes, "%PDF")) {
            throw new BadRequestException("El contenido no corresponde a un PDF válido");
        }

        ArchivoModel a = new ArchivoModel();
        a.setNombreOriginal(nombre);
        a.setTipoContenido(mime);
        a.setTamanoBytes((long) bytes.length);
        a.setHashSha256(sha256(bytes));
        a.setContenido(bytes);
        if (idUsuario != null) {
            a.setUsuario(usuarioRepo.findById(idUsuario)
                    .orElseThrow(() -> new NotFoundException("Usuario " + idUsuario + " no encontrado")));
        }
        if (idCita != null) {
            a.setCita(citaRepo.findById(idCita)
                    .orElseThrow(() -> new NotFoundException("Cita " + idCita + " no encontrada")));
        }
        return ArchivoResponse.de(archivoRepo.save(a));
    }

    @Transactional(readOnly = true)
    public List<ArchivoResponse> listar() {
        return archivoRepo.listarMetadatos();
    }

    @Transactional(readOnly = true)
    public ArchivoResponse metadatos(Long id) {
        return ArchivoResponse.de(obtener(id));
    }

    /** Devuelve la entidad completa (incluye el binario) para descargarla. */
    @Transactional(readOnly = true)
    public ArchivoModel obtener(Long id) {
        ArchivoModel a = archivoRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Archivo " + id + " no encontrado"));
        a.getContenido(); // fuerza la carga dentro de la transacción
        return a;
    }

    /** Reemplaza el contenido de un archivo existente (actualización del CRUD). */
    @Transactional
    public ArchivoResponse reemplazar(Long id, MultipartFile file) {
        ArchivoModel actual = obtener(id);
        ArchivoResponse nuevo = subir(file,
                actual.getUsuario() != null ? actual.getUsuario().getIdUsuario() : null,
                actual.getCita() != null ? actual.getCita().getIdCita() : null);
        // Se copia el contenido nuevo al registro original y se elimina el temporal
        ArchivoModel temporal = archivoRepo.findById(nuevo.idArchivo()).orElseThrow();
        actual.setNombreOriginal(temporal.getNombreOriginal());
        actual.setTipoContenido(temporal.getTipoContenido());
        actual.setTamanoBytes(temporal.getTamanoBytes());
        actual.setHashSha256(temporal.getHashSha256());
        actual.setContenido(temporal.getContenido());
        actual.setFechaSubida(java.time.LocalDateTime.now());
        archivoRepo.delete(temporal);
        return ArchivoResponse.de(archivoRepo.save(actual));
    }

    @Transactional
    public void eliminar(Long id) {
        if (!archivoRepo.existsById(id)) throw new NotFoundException("Archivo " + id + " no encontrado");
        archivoRepo.deleteById(id);
    }

    // ------------------------------------------------------------------ auxiliares

    /** Evita rutas y caracteres raros en el nombre (p. ej. "../../x.pdf"). */
    private static String limpiarNombre(String original) {
        String n = original == null ? "archivo" : original.replace("\\", "/");
        n = n.substring(n.lastIndexOf('/') + 1).replaceAll("[\\r\\n\"]", "_").trim();
        if (n.isEmpty()) n = "archivo";
        return n.length() > 255 ? n.substring(n.length() - 255) : n;
    }

    private static boolean empiezaCon(byte[] datos, String prefijo) {
        byte[] p = prefijo.getBytes();
        if (datos.length < p.length) return false;
        for (int i = 0; i < p.length; i++) if (datos[i] != p[i]) return false;
        return true;
    }

    static String sha256(byte[] datos) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(datos));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
