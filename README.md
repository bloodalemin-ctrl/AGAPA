# AGPAA · Gestión de Asesorías Alumno–Docente (ESCOM-IPN)

Segundo Avance del proyecto. API REST en **Spring Boot 4.1.1 / Java 17** con base de datos
**PostgreSQL en Supabase**, gestión de archivos, correos automáticos por SMTP, documentación
**Swagger (springdoc 3.x)** y despliegue con **Docker en Render**. El frontend Angular 21 es opcional.

| Recurso | URL |
|---|---|
| API pública | `https://<TU-SERVICIO>.onrender.com` |
| Swagger UI | `https://<TU-SERVICIO>.onrender.com/swagger-ui/index.html` |
| OpenAPI JSON | `https://<TU-SERVICIO>.onrender.com/v3/api-docs` |

> Plan gratuito de Render: tras ~15 min sin tráfico la instancia se duerme; la primera petición tarda ~50 s.

## Usuarios de prueba (contraseña `Test1234!`)

| Rol | Correo |
|---|---|
| Alumno | `alumno.prueba@alumno.ipn.mx` |
| Docente | `docente.prueba@ipn.mx` |
| Admin | `admin.prueba@ipn.mx` |

## Estructura

```
AGAPA/
├── agpaa/                     ← backend (Spring Boot)
│   ├── db/agpaa.sql           ← DDL + DML (re-ejecutable)
│   ├── Dockerfile
│   ├── .env.example           ← variables de entorno (sin secretos)
│   └── src/main/java/com/escom/agpaa/
│       ├── config/            AppConfig (seguridad, CORS, BCrypt 12), OpenApiConfig, AsyncConfig
│       ├── controllers/       Auth, Usuario, Departamento, Docente, Horario, Cita, Archivo
│       ├── dto/               records de entrada/salida documentados con @Schema
│       ├── exceptions/        GlobalExceptionHandler → {"detail": "..."}
│       ├── models/            6 entidades JPA + enums
│       ├── repositories/      Spring Data JPA
│       └── services/          lógica de negocio, EmailService, ArchivoService, PdfParserService
└── frontend/                  ← Angular 21 (opcional)
```

## Entidades y CRUD

| Entidad | Tabla | Endpoints base |
|---|---|---|
| Usuario | `usuarios` | `/api/usuarios` (+ `/registro`, `/api/auth/login`) |
| Departamento | `departamentos` | `/api/departamentos` |
| Docente | `docentes` | `/api/docentes` |
| Horario de atención | `horarios_atencion` | `/api/horarios` |
| Cita de asesoría | `citas_asesoria` | `/api/asesorias` |
| Archivo | `archivos` | `/api/archivos` |

Reglas de negocio del análisis: RN-01 correo `@alumno.ipn.mx` (alumnos) / `@ipn.mx` (personal),
RN-02 boleta obligatoria, RN-03 bloques de 90 min, RN-04 recesos 10:00–10:30 y 17:30–18:00,
RN-05 sin traslape (validación en servicio + índice único parcial), RNF-01 BCrypt costo 12.

## Ejecutar en local

Requisitos: Git, JDK 17, (opcional) Node 20.19+/22.12+ para el frontend.

```bash
git clone https://github.com/bloodalemin-ctrl/AGAPA.git
cd AGAPA/agpaa
cp .env.example .env          # llena los valores reales (NO se sube a GitHub)
set -a; source .env; set +a   # Linux/macOS. En PowerShell: $env:DB_URL="..." etc.
./mvnw spring-boot:run        # Windows: .\mvnw spring-boot:run
```

Abre `http://localhost:8080/swagger-ui/index.html`.

Base de datos: ejecuta `agpaa/db/agpaa.sql` en el SQL Editor de Supabase (o en un PostgreSQL local).
La app arranca con `ddl-auto=validate`: Hibernate solo comprueba que el esquema coincida.

Frontend (opcional):

```bash
cd frontend && npm install && npm start   # http://localhost:4200
```

## Variables de entorno

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:postgresql://aws-0-<region>.pooler.supabase.com:5432/postgres?sslmode=require` |
| `DB_USER` | `postgres.<project-ref>` |
| `DB_PASSWORD` | contraseña de la BD |
| `MAIL_HOST` / `MAIL_PORT` | `sandbox.smtp.mailtrap.io` / `2525` (o `smtp.gmail.com` / `587`) |
| `MAIL_USER` / `MAIL_PASSWORD` | credenciales SMTP (Gmail: contraseña de aplicación) |
| `MAIL_FROM` | remitente |
| `MAIL_REDIRECT_TO` | (opcional) redirige todos los correos a esta bandeja |
| `CORS_ORIGINS` | `http://localhost:4200,https://<frontend>.onrender.com` |

## Despliegue (Render)

1. New → Web Service → este repo → **Root Directory `agpaa`** → Runtime **Docker** → plan Free.
2. Añadir las variables de entorno de la tabla anterior.
3. Supabase se conecta por el **Session pooler (puerto 5432)**: la conexión directa es solo IPv6.
4. Render gratis bloquea SMTP 25/465/587 → en producción se usa **Mailtrap por el puerto 2525**.
