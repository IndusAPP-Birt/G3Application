package eus.birtlh.g3.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configura la documentación OpenAPI y la autenticación JWT expuesta en Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    /**
     * Describe la API, define el orden de sus grupos de operaciones y declara el esquema HTTP
     * Bearer utilizado por sus operaciones protegidas.
     *
     * @return configuración OpenAPI que consumirá Swagger UI
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("G3 Application API")
                        .version("0.1.0")
                        .description("API REST para la gestión de mantenimiento industrial."))
                .tags(List.of(
                        new Tag().name("Autenticación"),
                        new Tag().name("Usuarios"),
                        new Tag().name("Máquinas"),
                        new Tag().name("Planes preventivos"),
                        new Tag().name("Asignaciones de planes preventivos"),
                        new Tag().name("Preventivos"),
                        new Tag().name("Incidencias de preventivos"),
                        new Tag().name("Incidencias")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components().addSecuritySchemes(
                        SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                ));
    }
}
