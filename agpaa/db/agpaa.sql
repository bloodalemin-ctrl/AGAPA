-- =====================================================================
-- AGPAA · Sistema de asesorías alumno–docente (ESCOM-IPN)
-- Script de base de datos: DDL + DML (PostgreSQL 15+ / Supabase)
--
-- * Re-ejecutable: CREATE ... IF NOT EXISTS + inserts idempotentes.
-- * Debe coincidir con las entidades JPA (la app arranca con ddl-auto=validate).
-- * Contraseña de TODOS los usuarios de prueba: Test1234!  (BCrypt costo 12, RNF-01)
-- =====================================================================

-- =========================== DDL ====================================

-- Catálogo de departamentos académicos (antes era un entero suelto en docentes)
CREATE TABLE IF NOT EXISTS departamentos (
    id_departamento SERIAL       PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL UNIQUE
);

-- Usuarios del sistema (alumnos, docentes y administradores)
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario           BIGSERIAL    PRIMARY KEY,
    boleta_empleado      VARCHAR(20)  UNIQUE,
    nombre               VARCHAR(100) NOT NULL,
    primer_apellido      VARCHAR(100) NOT NULL,
    segundo_apellido     VARCHAR(100),
    correo_institucional VARCHAR(150) NOT NULL UNIQUE,
    password_hash        VARCHAR(255) NOT NULL,
    rol                  VARCHAR(20)  NOT NULL
        CHECK (rol IN ('ALUMNO','DOCENTE','ADMIN','ADMINISTRATIVO')),
    fecha_registro       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    activo               BOOLEAN      DEFAULT TRUE,
    -- RN-01: los alumnos solo se registran con correo @alumno.ipn.mx
    CONSTRAINT ck_usuarios_correo_alumno
        CHECK (rol <> 'ALUMNO' OR correo_institucional LIKE '%@alumno.ipn.mx'),
    -- RN-02: la boleta es obligatoria para alumnos
    CONSTRAINT ck_usuarios_boleta_alumno
        CHECK (rol <> 'ALUMNO' OR boleta_empleado IS NOT NULL)
);

-- Perfil docente (1:1 con usuarios)
CREATE TABLE IF NOT EXISTS docentes (
    id_docente         BIGSERIAL   PRIMARY KEY,
    id_usuario         BIGINT      NOT NULL UNIQUE
        REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    id_departamento    INT
        REFERENCES departamentos(id_departamento) ON DELETE SET NULL,
    cubiculo_numero    VARCHAR(20),
    es_tiempo_completo BOOLEAN     DEFAULT TRUE,
    -- Botón de emergencia del docente: "no disponible" temporalmente
    en_emergencia      BOOLEAN     DEFAULT FALSE
);

-- Bloques de atención semanales del docente (1 = lunes ... 5 = viernes)
CREATE TABLE IF NOT EXISTS horarios_atencion (
    id_horario  BIGSERIAL PRIMARY KEY,
    id_docente  BIGINT    NOT NULL REFERENCES docentes(id_docente) ON DELETE CASCADE,
    dia_semana  INT       NOT NULL CHECK (dia_semana BETWEEN 1 AND 5),
    hora_inicio TIME      NOT NULL,
    hora_fin    TIME      NOT NULL,
    CONSTRAINT ck_horario_rango CHECK (hora_fin > hora_inicio)
);

-- Citas de asesoría
CREATE TABLE IF NOT EXISTS citas_asesoria (
    id_cita                BIGSERIAL   PRIMARY KEY,
    id_alumno              BIGINT      NOT NULL REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    id_docente             BIGINT      NOT NULL REFERENCES docentes(id_docente) ON DELETE CASCADE,
    materia_tema           TEXT        NOT NULL,
    fecha                  DATE        NOT NULL,
    hora                   TIME        NOT NULL,
    estado                 VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
        CHECK (estado IN ('PENDIENTE','ACEPTADA','EN_CURSO','CONCLUIDA','RECHAZADA','CANCELADA')),
    -- RN-03: bloques fijos de 90 minutos
    duracion_minutos       INT         DEFAULT 90 CHECK (duracion_minutos = 90),
    modalidad              VARCHAR(30) DEFAULT 'PRESENCIAL'
        CHECK (modalidad IN ('PRESENCIAL','VIRTUAL')),
    enlace_reunion         VARCHAR(255),
    checkin_alumno         BOOLEAN     DEFAULT FALSE,
    checkin_docente        BOOLEAN     DEFAULT FALSE,
    bitacora_acuerdos      TEXT,
    bitacora_observaciones TEXT,
    asistio_alumno         BOOLEAN
);

-- RN-05 / RSK-01: un docente no puede tener dos citas ACEPTADAS en el mismo bloque.
-- Índice único PARCIAL: solo aplica a filas con estado = 'ACEPTADA'.
CREATE UNIQUE INDEX IF NOT EXISTS ux_cita_aceptada
    ON citas_asesoria (id_docente, fecha, hora) WHERE estado = 'ACEPTADA';

CREATE INDEX IF NOT EXISTS ix_citas_alumno  ON citas_asesoria (id_alumno);
CREATE INDEX IF NOT EXISTS ix_citas_docente ON citas_asesoria (id_docente, fecha);

-- Archivos subidos (binario guardado en la BD: el disco de Render gratis es efímero)
CREATE TABLE IF NOT EXISTS archivos (
    id_archivo      BIGSERIAL    PRIMARY KEY,
    nombre_original VARCHAR(255) NOT NULL,
    tipo_contenido  VARCHAR(100),
    tamano_bytes    BIGINT       NOT NULL CHECK (tamano_bytes <= 5242880),
    hash_sha256     VARCHAR(64),
    contenido       BYTEA        NOT NULL,
    id_usuario      BIGINT       REFERENCES usuarios(id_usuario) ON DELETE SET NULL,
    id_cita         BIGINT       REFERENCES citas_asesoria(id_cita) ON DELETE SET NULL,
    fecha_subida    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- =========================== DML ====================================

INSERT INTO departamentos (nombre) VALUES
    ('Ingeniería en Sistemas Computacionales'),
    ('Ciencias e Ingeniería de la Computación'),
    ('Formación Básica')
ON CONFLICT (nombre) DO NOTHING;

-- Hash BCrypt (costo 12) de "Test1234!"
INSERT INTO usuarios (boleta_empleado, nombre, primer_apellido, segundo_apellido,
                      correo_institucional, password_hash, rol) VALUES
    ('2021630001', 'Ana',    'Pérez',     'López',   'alumno.prueba@alumno.ipn.mx',
     '$2a$12$WHjPTuacoPYFnToF4WmRye8nFyQm3OTL1eW2o.8X59pR3AOMAEWrm', 'ALUMNO'),
    ('2021630002', 'Luis',   'Martínez',  'Ruiz',    'luis.martinez@alumno.ipn.mx',
     '$2a$12$WHjPTuacoPYFnToF4WmRye8nFyQm3OTL1eW2o.8X59pR3AOMAEWrm', 'ALUMNO'),
    ('2022630003', 'Sofía',  'Torres',    'Vega',    'sofia.torres@alumno.ipn.mx',
     '$2a$12$WHjPTuacoPYFnToF4WmRye8nFyQm3OTL1eW2o.8X59pR3AOMAEWrm', 'ALUMNO'),
    ('E-10001',    'Carlos', 'Ramírez',   'Soto',    'docente.prueba@ipn.mx',
     '$2a$12$WHjPTuacoPYFnToF4WmRye8nFyQm3OTL1eW2o.8X59pR3AOMAEWrm', 'DOCENTE'),
    ('E-10002',    'María',  'González',  'Díaz',    'maria.gonzalez@ipn.mx',
     '$2a$12$WHjPTuacoPYFnToF4WmRye8nFyQm3OTL1eW2o.8X59pR3AOMAEWrm', 'DOCENTE'),
    ('E-10003',    'Jorge',  'Hernández', 'Castro',  'jorge.hernandez@ipn.mx',
     '$2a$12$WHjPTuacoPYFnToF4WmRye8nFyQm3OTL1eW2o.8X59pR3AOMAEWrm', 'DOCENTE'),
    ('E-90001',    'Admin',  'AGPAA',     NULL,      'admin.prueba@ipn.mx',
     '$2a$12$WHjPTuacoPYFnToF4WmRye8nFyQm3OTL1eW2o.8X59pR3AOMAEWrm', 'ADMIN')
ON CONFLICT (correo_institucional) DO NOTHING;

-- Perfiles docentes (se buscan los ids por correo para no depender de secuencias)
INSERT INTO docentes (id_usuario, id_departamento, cubiculo_numero, es_tiempo_completo)
SELECT u.id_usuario, d.id_departamento, v.cubiculo, TRUE
FROM (VALUES
        ('docente.prueba@ipn.mx',  'Ingeniería en Sistemas Computacionales',  'C-102'),
        ('maria.gonzalez@ipn.mx',  'Ciencias e Ingeniería de la Computación', 'C-205'),
        ('jorge.hernandez@ipn.mx', 'Formación Básica',                        'C-301')
     ) AS v(correo, depto, cubiculo)
JOIN usuarios u      ON u.correo_institucional = v.correo
JOIN departamentos d ON d.nombre = v.depto
ON CONFLICT (id_usuario) DO NOTHING;

-- Horarios de atención: bloques de 90 min que respetan recesos (10:00–10:30 y 17:30–18:00)
INSERT INTO horarios_atencion (id_docente, dia_semana, hora_inicio, hora_fin)
SELECT dc.id_docente, v.dia, v.ini::time, v.fin::time
FROM (VALUES
        ('docente.prueba@ipn.mx',  1, '07:00', '08:30'),
        ('docente.prueba@ipn.mx',  3, '12:00', '13:30'),
        ('maria.gonzalez@ipn.mx',  2, '08:30', '10:00'),
        ('maria.gonzalez@ipn.mx',  4, '13:30', '15:00'),
        ('jorge.hernandez@ipn.mx', 1, '16:00', '17:30'),
        ('jorge.hernandez@ipn.mx', 5, '10:30', '12:00')
     ) AS v(correo, dia, ini, fin)
JOIN usuarios u  ON u.correo_institucional = v.correo
JOIN docentes dc ON dc.id_usuario = u.id_usuario
WHERE NOT EXISTS (
    SELECT 1 FROM horarios_atencion h
    WHERE h.id_docente = dc.id_docente AND h.dia_semana = v.dia AND h.hora_inicio = v.ini::time
);

-- Citas de ejemplo en distintos estados
INSERT INTO citas_asesoria (id_alumno, id_docente, materia_tema, fecha, hora, estado,
                            duracion_minutos, modalidad, enlace_reunion,
                            checkin_alumno, checkin_docente, bitacora_acuerdos,
                            bitacora_observaciones, asistio_alumno)
SELECT a.id_usuario, dc.id_docente, v.tema, v.fecha::date, v.hora::time, v.estado,
       90, v.modalidad, v.enlace, v.ca, v.cd, v.acuerdos, v.obs, v.asistio
FROM (VALUES
        ('alumno.prueba@alumno.ipn.mx', 'docente.prueba@ipn.mx',  'Cálculo: derivadas',
         '2026-12-07', '07:00', 'PENDIENTE', 'PRESENCIAL', 'Cubículo', FALSE, FALSE,
         NULL, NULL, NULL::boolean),
        ('alumno.prueba@alumno.ipn.mx', 'maria.gonzalez@ipn.mx',  'Estructuras de datos: árboles AVL',
         '2026-12-08', '08:30', 'ACEPTADA',  'VIRTUAL', 'https://meet.google.com/abc-defg-hij', FALSE, FALSE,
         NULL, NULL, NULL::boolean),
        ('luis.martinez@alumno.ipn.mx', 'docente.prueba@ipn.mx',  'Bases de datos: normalización',
         '2026-12-09', '12:00', 'RECHAZADA', 'PRESENCIAL', 'Cubículo', FALSE, FALSE,
         NULL, NULL, NULL::boolean),
        ('sofia.torres@alumno.ipn.mx',  'jorge.hernandez@ipn.mx', 'Álgebra lineal: matrices',
         '2026-11-30', '16:00', 'CONCLUIDA', 'PRESENCIAL', 'Cubículo', TRUE, TRUE,
         'Repasar eliminación gaussiana', 'El alumno resolvió 5 ejercicios', TRUE),
        ('luis.martinez@alumno.ipn.mx', 'maria.gonzalez@ipn.mx',  'Programación orientada a objetos',
         '2026-12-10', '13:30', 'CANCELADA', 'PRESENCIAL', 'Cubículo', FALSE, FALSE,
         NULL, NULL, NULL::boolean)
     ) AS v(alumno, docente, tema, fecha, hora, estado, modalidad, enlace, ca, cd, acuerdos, obs, asistio)
JOIN usuarios a  ON a.correo_institucional = v.alumno
JOIN usuarios ud ON ud.correo_institucional = v.docente
JOIN docentes dc ON dc.id_usuario = ud.id_usuario
WHERE NOT EXISTS (
    SELECT 1 FROM citas_asesoria c
    WHERE c.id_alumno = a.id_usuario AND c.id_docente = dc.id_docente
      AND c.fecha = v.fecha::date AND c.hora = v.hora::time
);

-- Archivo de ejemplo (texto plano) para que la tabla no esté vacía
INSERT INTO archivos (nombre_original, tipo_contenido, tamano_bytes, hash_sha256, contenido, id_usuario)
SELECT 'bienvenida.txt', 'text/plain',
       octet_length(convert_to('Archivo de ejemplo de AGPAA', 'UTF8')),
       encode(sha256(convert_to('Archivo de ejemplo de AGPAA', 'UTF8')), 'hex'),
       convert_to('Archivo de ejemplo de AGPAA', 'UTF8'),
       u.id_usuario
FROM usuarios u
WHERE u.correo_institucional = 'admin.prueba@ipn.mx'
  AND NOT EXISTS (SELECT 1 FROM archivos WHERE nombre_original = 'bienvenida.txt');

-- Verificación rápida
SELECT 'departamentos' AS tabla, count(*) FROM departamentos
UNION ALL SELECT 'usuarios', count(*) FROM usuarios
UNION ALL SELECT 'docentes', count(*) FROM docentes
UNION ALL SELECT 'horarios_atencion', count(*) FROM horarios_atencion
UNION ALL SELECT 'citas_asesoria', count(*) FROM citas_asesoria
UNION ALL SELECT 'archivos', count(*) FROM archivos;
