package eus.birtlh.g3.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Comparator;
import java.util.List;

/**
 * Configura la documentación OpenAPI y la autenticación JWT expuesta en Swagger UI.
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
            "Incidencias"
    );

    /**
     * Describe la API y declara el esquema HTTP Bearer
     * utilizado por sus operaciones protegidas.
     *
     * @param buildProperties metadatos de construcción del proyecto
     * @return configuración OpenAPI que consumirá Swagger UI
     */
    @Bean
    public OpenAPI openAPI(BuildProperties buildProperties) {
        return new OpenAPI()
                .info(new Info()
                        .title("G3 Application API")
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
     * Ordena los grupos de operaciones según el recorrido funcional de la API.
     *
     * <p>Los grupos no contemplados se conservan después de los configurados.</p>
     *
     * @return personalizador que reordena los tags de la especificación generada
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
