package com.escom.agpaa.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Metadatos de la documentación OpenAPI / Swagger UI (/swagger-ui/index.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI agpaaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AGPAA API")
                        .version("2.0")
                        .description("""
                                API REST del Sistema de Gestión de Asesorías Alumno–Docente (ESCOM-IPN).

                                **Usuarios de prueba** (contraseña `Test1234!`):
                                * Alumno: `alumno.prueba@alumno.ipn.mx`
                                * Docente: `docente.prueba@ipn.mx`
                                * Admin: `admin.prueba@ipn.mx`

                                Reglas de negocio: bloques de 90 min (RN-03), recesos 10:00–10:30 y 17:30–18:00 (RN-04),
                                sin traslape de citas aceptadas (RN-05). Errores con formato `{"detail": "..."}`.
                                """)
                        .contact(new Contact().name("Equipo AGPAA · ESCOM IPN")))
                // URL relativa: Swagger usa el mismo host desde el que se abre (local o Render)
                .servers(List.of(new Server().url("/").description("Servidor actual")));
    }
}
