# AGPAA · Gestión de Asesorías Alumno–Docente (ESCOM-IPN)

Entrega Final del proyecto. desarrollada con *FrontEnd en Angular 21** y **API REST en Spring Boot 4.1.1 / Java 17**, base de datos **PostgreSQL en Supabase**, gestión de archivos adjuntos, notificaciones automáticas por correo, generación y descarga de constancias oficiales en **PDF**, documentación **Swagger  y despliegue en **Render**.

* **FrontEnd (Angular 21):** `https://agapa.onrender.com`
* **BackEnd (Spring Boot):** `https://agpaa-api.onrender.com`
* **Repositorio:** `https://github.com/bloodalemin-ctrl/AGAPA.git`
* * **Documentacion Swagger:** `https://agpaa-api.onrender.com/swagger-ui/index.html`
* 

---

## Usuarios de prueba (contraseña `Test1234!`) y (Benita12#) para el de alumno

Usa estas cuentas para recorrer y probar todo el flujo en el portal:

| Rol | Correo | Qué puedes probar con este usuario |
| :--- | :--- | :--- |
| **Alumno** | `abenitezl2200@alumno.ipn.mx` | Ver directorio y mapa de cubículos, agendar asesorías de 90 min, escanear/validar el token QR del docente, redactar la bitácora y descargar/imprimir la constancia en PDF. |
| **Docente** | `jorge.hernandez@ipn.mx` | Administrar horarios/emergencia o subir horario PDF, aceptar o rechazar solicitudes, proyectar el código QR de asistencia, revisar y firmar la bitácora para concluir la asesoría. |
| **Admin** | `admin.prueba@ipn.mx` | Revisar y administrar catálogos, usuarios y gestión general del sistema desde el panel administrativo. |

---

## Mini manual de usuario

### 1. Cómo llegar a una asesoría `CONCLUIDA`

1. **Agendar asesoría (Alumno):** Inicia sesión con `alumno.prueba@alumno.ipn.mx`, ve a ** Agendar Asesoría**, selecciona profesor, fecha, hora (bloque de 90 min), unidad de aprendizaje, motivo y modalidad (`PRESENCIAL` o `VIRTUAL`), y envía la solicitud. Queda en estado **`PENDIENTE`**.
2. **Aceptar solicitud (Docente):** Inicia sesión con `docente.prueba@ipn.mx`, entra a **📋 Mis Citas y Bitácoras** y haz clic en **✓ Aceptar** sobre la cita pendiente. Pasa a **`ACEPTADA`** y se dispara el correo de notificación.
3. **Asistencia por código QR (Docente y Alumno):**
   * Con la cita en **`ACEPTADA`**, el **Docente** hace clic en **📱 Proyectar Código QR de Asistencia** para mostrar el código y el token (`AGPAA-CITA-...`).
   * El **Alumno** hace clic en ** Escanear QR del Profesor**, ingresa o pega el token y confirma. La cita cambia a **`EN_CURSO`**.
4. **Llenar bitácora (Alumno):** Con la cita en **`EN_CURSO`** (o `ACEPTADA`), el **Alumno** abre ** Llenar Bitácora de la Asesoría**, completa los acuerdos y observaciones (o usa un botón de llenado rápido) y envía el reporte.
5. **Firmar bitácora y concluir (Docente):** Con la cita en **`EN_CURSO`**, el **Docente** abre **🖋️ Revisar y Firmar Bitácora**, revisa los acuerdos del alumno, escribe su nota de validación y pulsa ** Firmar y Concluir Asesoría**. La cita pasa a **`CONCLUIDA`**.

### 2. Generación y descarga de constancia en PDF

* Una vez que la cita está en estado **`CONCLUIDA`** (o tiene bitácora registrada), en **📋 Mis Citas y Bitácoras** se habilitan los botones ** Descargar Constancia PDF** e **🖨️ Imprimir Constancia Firmada**.
* Al pulsar ** Descargar Constancia PDF**, el FrontEnd genera con `jsPDF` y descarga automáticamente el archivo `constancia-asesoria-folio-<id>.pdf` con los datos institucionales del IPN / ESCOM, folio, estado, alumno, docente, fecha, hora, duración, modalidad, acuerdos, observaciones y espacios de firma.
* También puedes usar **🖨️ Imprimir Constancia Firmada** para abrir la vista imprimible y guardar o imprimir desde el navegador.
 ## Esto se puede ver con los usarios de prueba del inicio para visualizar rapido 

---

## Notificaciones por correo y comprobante (`MAIL_REDIRECT_TO`)

Debido a que en entorno de pruebas/evaluación no tenemos acceso a las bandejas de todos los correos institucionales de prueba, el sistema utiliza **`MAIL_REDIRECT_TO`** configurado hacia mi correo personal para redirigir y verificar las notificaciones enviadas por la aplicación (mostrando en el cuerpo el destinatario original previsto, por ejemplo `abenitezl2200@alumno.ipn.mx`).

Así se ve la notificación cuando un docente acepta una asesoría (folio `AGPAA-CITA-13`, materia `calculo — derivadas`, estado `ACEPTADA`, con indicación del destinatario original):

<img width="358" height="655" alt="Captura desde 2026-12-14 14-03-46" src="https://github.com/user-attachments/assets/0a67c8fb-9afd-4713-ad3b-6b029ea8d02d" />

## Estructura del repositorio

```text
AGAPA/
├── agpaa/                          ← BackEnd (Spring Boot 4.1.1 / Java 17)
│   ├── db/
│   │   ├── agpaa.sql               ← DDL + DML (re-ejecutable)
│   │   ├── diccionario_datos.md    ← Diccionario de datos de las 6 entidades
│   │   └── modelo_er.png           ← Modelo Entidad-Relación (E-R)
│   ├── Dockerfile
│   ├── .env.example                ← Variables de entorno (sin secretos)
│   └── src/main/java/com/escom/agpaa/
│       ├── config/                 ← AppConfig (seguridad, CORS, BCrypt 12), OpenApiConfig, AsyncConfig
│       ├── controllers/            ← Auth, Usuario, Departamento, Docente, Horario, Cita, Archivo
│       ├── dto/                    ← records de entrada/salida documentados con @Schema
│       ├── exceptions/             ← GlobalExceptionHandler → {"detail": "..."}
│       ├── models/                 ← 6 entidades JPA + enums
│       ├── repositories/           ← Spring Data JPA
│       └── services/               ← Lógica de negocio, EmailService, ArchivoService, PdfParserService
├── frontend/                       ← FrontEnd (Angular 21)
│   ├── src/app/
│   │   ├── components/             ← admin, archivos-cita, mapa, mi-horario, mi-perfil
│   │   ├── services/               ← api.service.ts
│   │   ├── app.component.ts        ← Flujo principal, QR, bitácoras y descarga PDF (jsPDF)
│   │   └── app.component.html
│   └── package.json
└── docs/
    └── comprobante-correo-aceptada.png
