package eus.birtlh.g3.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.jspecify.annotations.NonNull;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Comparator;
import java.util.List;

/**
 * Configura la documentación OpenAPI que muestra Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    private static final List<String> TAG_ORDER = List.of(
            "Autenticación",
            "Usuarios",
            "Máquinas",
            "Planes preventivos",
            "Asignaciones de planes preventivos",
            "Preventivos",
            "Incidencias de preventivos",
            "Incidencias",
            "Dashboard"
    );

    /**
     * Describe la API con la versión de la compilación, declara el esquema Bearer para JWT
     * y lo establece como requisito de seguridad global del documento.
     *
     * @param buildProperties metadatos de compilación de los que se obtiene la versión de la API
     * @return especificación OpenAPI con los metadatos, el esquema Bearer y el requisito global
     */
    @Bean
    public OpenAPI openAPI(@NonNull BuildProperties buildProperties) {
        return new OpenAPI()
                .info(new Info()
                        .title("G3 — API de IndusAPP")
                        .version(buildProperties.getVersion())
                        .description(
                                "API REST para la gestión de mantenimiento industrial."
                        ))
                .addSecurityItem(
                        new SecurityRequirement().addList(SECURITY_SCHEME_NAME)
                )
                .components(new Components().addSecuritySchemes(
                        SECURITY_SCHEME_NAME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                ));
    }

    /**
     * Ordena los grupos de operaciones de OpenAPI según el orden definido en {@code TAG_ORDER}.
     *
     * @return personalizador que coloca los grupos adicionales después de los grupos configurados
     */
    @Bean
    public OpenApiCustomizer tagOrderCustomizer() {
        return openApi -> {
            if (openApi.getTags() == null) {
                return;
            }

            openApi.setTags(
                    openApi.getTags().stream()
                            .sorted(Comparator.comparingInt(tag -> {
                                int index = TAG_ORDER.indexOf(tag.getName());
                                return index >= 0 ? index : Integer.MAX_VALUE;
                            }))
                            .toList()
            );
        };
    }
}
