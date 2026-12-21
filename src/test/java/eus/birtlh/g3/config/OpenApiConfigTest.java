package eus.birtlh.g3.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.info.BuildProperties;

import java.util.List;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigTest {

    private static final String VERSION = "9.8.7-test";
    private static final String ESQUEMA = "bearerAuth";
    private final OpenApiConfig configuracion = new OpenApiConfig();

    @Test
    @DisplayName("El documento recoge la versión de compilación, el título y la descripción de la API")
    void configurarDocumento_devuelveLosMetadatosYLaVersionDeCompilacion() {
        OpenAPI documento = configuracion.openAPI(metadatosDeCompilacion());

        assertThat(documento.getInfo().getVersion()).isEqualTo(VERSION);
        assertThat(documento.getInfo().getTitle()).isEqualTo("G3 — API de IndusAPP");
        assertThat(documento.getInfo().getDescription()).isEqualTo("API REST para la gestión de mantenimiento industrial.");
    }

    @Test
    @DisplayName("El requisito global referencia el esquema HTTP Bearer para JWT declarado en los componentes")
    void configurarDocumento_declaraBearerAuthComoEsquemaHttpParaJwtYComoRequisitoGlobal() {
        OpenAPI documento = configuracion.openAPI(metadatosDeCompilacion());

        assertThat(documento.getComponents().getSecuritySchemes()).containsOnlyKeys(ESQUEMA);
        SecurityScheme esquema = documento.getComponents().getSecuritySchemes().get(ESQUEMA);
        assertThat(esquema.getType()).isEqualTo(SecurityScheme.Type.HTTP);
        assertThat(esquema.getScheme()).isEqualTo("bearer");
        assertThat(esquema.getBearerFormat()).isEqualTo("JWT");
        assertThat(documento.getSecurity()).singleElement().satisfies(requisito -> {
            assertThat(requisito).containsOnlyKeys(ESQUEMA);
            assertThat(requisito.get(ESQUEMA)).isEmpty();
        });
    }

    @Test
    @DisplayName("Las etiquetas adicionales quedan después de las configuradas y conservan su orden relativo")
    void ordenarEtiquetas_respetaElOrdenConfiguradoYColocaLasAdicionalesAlFinal() {
        OpenAPI documento = new OpenAPI().tags(List.of(
                new Tag().name("Incidencias"),
                new Tag().name("Zeta adicional"),
                new Tag().name("Preventivos"),
                new Tag().name("Usuarios"),
                new Tag().name("Asignaciones de planes preventivos"),
                new Tag().name("Alfa adicional"),
                new Tag().name("Incidencias de preventivos"),
                new Tag().name("Autenticación"),
                new Tag().name("Planes preventivos"),
                new Tag().name("Máquinas")
        ));

        configuracion.tagOrderCustomizer().customise(documento);

        assertThat(documento.getTags()).extracting(Tag::getName).containsExactly(
                "Autenticación", "Usuarios", "Máquinas", "Planes preventivos",
                "Asignaciones de planes preventivos", "Preventivos", "Incidencias de preventivos",
                "Incidencias", "Zeta adicional", "Alfa adicional"
        );
    }

    @Test
    @DisplayName("El personalizador admite que las etiquetas estén vacías o ausentes")
    void ordenarEtiquetas_admiteUnaListaVaciaOAusente() {
        OpenAPI sinEtiquetas = new OpenAPI().tags(null);
        OpenAPI etiquetasVacias = new OpenAPI().tags(List.of());
        OpenApiCustomizer personalizador = configuracion.tagOrderCustomizer();

        personalizador.customise(sinEtiquetas);
        personalizador.customise(etiquetasVacias);

        assertThat(sinEtiquetas.getTags()).isNull();
        assertThat(etiquetasVacias.getTags()).isEmpty();
    }

    private static BuildProperties metadatosDeCompilacion() {
        Properties propiedades = new Properties();
        propiedades.setProperty("version", VERSION);
        return new BuildProperties(propiedades);
    }
}
