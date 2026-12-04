# 🏫 AGPAA — ESCOM IPN

**Portal Institucional de Gestión de Asesorías Académicas y Directorio Interactivo de Cubículos**

Sistema web full-stack desarrollado con **Java (Spring Boot)** en el backend, **Angular** en el frontend y **PostgreSQL** como motor de base de datos relacional.

## 📋 Requisitos Previos

Antes de comenzar, la máquina receptora debe tener instalados:

1. **Java JDK 17 o 21**: Verificar con `java -version`.

2. **Node.js (v18 LTS o v20 LTS)** y **npm**: Verificar con `node -v` y `npm -v`.

3. **PostgreSQL (v14 o superior)**: Con servicio activo localmente en el puerto `5432`.

4. **Angular CLI** (opcional pero recomendado): `npm install -g @angular/cli`.

## 🗄️ 1. Configuración de la Base de Datos (PostgreSQL)

1. Abre **pgAdmin** o la consola `psql`:

   ```
   psql -U postgres
   
   ```

2. Crea la base de datos para el proyecto:

   ```
   CREATE DATABASE agpaa_db;
   
   ```

3. *(Opcional)* Si tienes el archivo de respaldo `.sql`, restáuralo:

   ```
   psql -U postgres -d agpaa_db -f respaldo_agpaa.sql
   
   ```

## ☕ 2. Configuración y Ejecución del Backend (Spring Boot)

1. Entra a la carpeta del backend:

   ```
   cd agpaa
   
   ```

2. Configura las credenciales de tu base de datos local en `src/main/resources/application.properties`:

   ```
   spring.application.name=agpaa
   
   # Configuración de PostgreSQL
   spring.datasource.url=jdbc:postgresql://localhost:5432/agpaa_db
   spring.datasource.username=postgres
   spring.datasource.password=TU_PASSWORD_AQUI
   spring.datasource.driver-class-name=org.postgresql.Driver
   
   # Hibernate / JPA
   spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   
   server.port=8080
   
   ```

3. Compilar y ejecutar la aplicación:

   * **En Windows (PowerShell/CMD):**

     ```
     .\mvnw clean spring-boot:run
     
     ```

   * **En Linux/macOS:**

     ```
     chmod +x mvnw
     ./mvnw clean spring-boot:run
     
     ```

4. El backend estará listo y escuchando peticiones en: `http://localhost:8080/api`

## 🅰️ 3. Configuración y Ejecución del Frontend (Angular)

En una **segunda terminal**, realiza lo siguiente:

1. Entra al directorio del frontend:

   ```
   cd frontend
   
   ```

2. Instala las dependencias de Node.js:

   ```
   npm install
   
   ```

   *(Si npm presenta conflictos de dependencias en Windows, usar: `npm install --legacy-peer-deps`)*

3. Inicia el servidor de desarrollo:

   ```
   ng serve --open
   # O alternativamente:
   npm start
   
   ```

4. Tu navegador se abrirá automáticamente en: `http://localhost:4200`

## 📦 4. Cómo Compilar para Producción (Distribución Final)

Si deseas generar los ejecutables listos para desplegar en un servidor:

### Backend (Archivo .JAR ejecutable):

```
cd agpaa
.\mvnw clean package -DskipTests

```

El archivo ejecutable se generará en `target/agpaa-0.0.1-SNAPSHOT.jar` y se puede correr con:

```
java -jar target/agpaa-0.0.1-SNAPSHOT.jar

```

### Frontend (Archivos estáticos HTML/CSS/JS):

```
cd frontend
ng build --configuration production

```

Los archivos optimizados se generarán en la carpeta `dist/frontend/browser/`, listos para servirse mediante Nginx, Apache o directamente desde Spring Boot.

## 👥 Cuentas de Prueba Preconfiguradas

| **Rol** | **Correo Institucional** | **Contraseña** | 
| **Docente** | `cmujicaa@ipn.mx` | `juan1` | 
| **Alumno** | `egarcial1900@alumno.ipn.mx` | *(La definida al registrarse)* | 
