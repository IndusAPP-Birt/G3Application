package eus.birtlh.g3.config;

import eus.birtlh.g3.auth.service.JwtService;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.ServletRequestPathUtils;

import java.util.List;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:g3-config-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.sql.init.mode=never",
        "management.health.mail.enabled=false",
        "security.cors.allowed-origins=https://indusapp.example.test, https://admin.example.test"
})
@AutoConfigureMockMvc
class SecurityConfigTest {

    private static final String ORIGEN_PERMITIDO = "https://indusapp.example.test";
    private static final String SEGUNDO_ORIGEN = "https://admin.example.test";
    private static final String ORIGEN_AJENO = "https://otro.example.test";
    private static final String RUTA_PROTEGIDA = "/api/users";
    private static final String RUTA_SIN_REGLA = "/ruta-sin-regla-de-seguridad";
    private static final String TOKEN_INVALIDO = "No se ha proporcionado un token de acceso válido.";
    private static final String ACCESO_DENEGADO = "No tienes permisos para acceder a este recurso.";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;

    @Test
    @DisplayName("CORS recorta los orígenes permitidos y omite las entradas vacías")
    void configurarCors_recortaLosOrigenesYOmiteLosValoresVacios() {
        SecurityConfig configuracion = new SecurityConfig();
        UrlBasedCorsConfigurationSource origenes = configuracion.corsConfigurationSource(
                "  " + ORIGEN_PERMITIDO + " , , " + SEGUNDO_ORIGEN + "  , "
        );
        UrlBasedCorsConfigurationSource sinOrigenes = configuracion.corsConfigurationSource(" ,  , ");

        assertThat(corsPara(origenes, RUTA_PROTEGIDA).getAllowedOrigins())
                .containsExactly(ORIGEN_PERMITIDO, SEGUNDO_ORIGEN);
        assertThat(corsPara(sinOrigenes, RUTA_PROTEGIDA).getAllowedOrigins()).isEmpty();
    }

    @Test
    @DisplayName("La configuración CORS define métodos y cabeceras para la API y desactiva las credenciales")
    void configurarCors_registraMetodosCabecerasYCredencialesSoloParaLaApi() {
        UrlBasedCorsConfigurationSource origenes = new SecurityConfig().corsConfigurationSource(ORIGEN_PERMITIDO);
        CorsConfiguration cors = corsPara(origenes, "/api/incidents/1/actions");

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedMethods()).containsExactly("GET", "POST", "PUT", "OPTIONS");
        assertThat(cors.getAllowedHeaders()).containsExactly(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, HttpHeaders.ACCEPT);
        assertThat(cors.getExposedHeaders()).containsExactly(HttpHeaders.LOCATION);
        assertThat(cors.getAllowCredentials()).isFalse();
        assertThat(corsPara(origenes, "/actuator/health")).isNull();
    }

    @Test
    @DisplayName("La petición previa de un origen permitido devuelve las cabeceras CORS sin exigir JWT")
    void peticionPreviaCors_desdeUnOrigenPermitidoDevuelveLasCabecerasSinJwt() throws Exception {
        mockMvc.perform(peticionPrevia(ORIGEN_PERMITIDO))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ORIGEN_PERMITIDO))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, containsString("POST")))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, containsString(HttpHeaders.AUTHORIZATION)))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, containsString(HttpHeaders.CONTENT_TYPE)))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS));
    }

    @Test
    @DisplayName("La petición previa de un origen no permitido devuelve 403 sin autorizar el origen")
    void peticionPreviaCors_desdeUnOrigenNoPermitidoDevuelve403SinAutorizarElOrigen() throws Exception {
        mockMvc.perform(peticionPrevia(ORIGEN_AJENO))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    @DisplayName("Swagger UI y el documento OpenAPI se pueden consultar sin JWT")
    void consultarSwaggerYOpenApi_admiteElAccesoSinJwt() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("G3 — API de IndusAPP"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    @Test
    @DisplayName("Health es público y el índice y las métricas de Actuator exigen el rol de administrador")
    void consultarActuator_permiteHealthSinJwtYReservaElIndiceYLasMetricasAAdministracion() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        for (String ruta : List.of("/actuator", "/actuator/metrics")) {
            mockMvc.perform(get(ruta))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(TOKEN_INVALIDO));
            mockMvc.perform(como(get(ruta), ROLE_INSPECTOR))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value(ACCESO_DENEGADO));
            mockMvc.perform(como(get(ruta), ROLE_MAINTENANCE_TECHNICIAN))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value(ACCESO_DENEGADO));
        }
        mockMvc.perform(como(get("/actuator"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.metrics.href").exists());
        mockMvc.perform(como(get("/actuator/metrics"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Role.class)
    @DisplayName("Una ruta sin regla aplicable devuelve 401 sin JWT y 403 con cualquier rol autenticado")
    void solicitarUnaRutaSinReglaAplicable_exigeAutenticacionYDeniegaElAccesoConJwt(Role rol) throws Exception {
        mockMvc.perform(get(RUTA_SIN_REGLA))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(TOKEN_INVALIDO));
        mockMvc.perform(como(get(RUTA_SIN_REGLA), rol))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(ACCESO_DENEGADO));
    }

    private static CorsConfiguration corsPara(UrlBasedCorsConfigurationSource origenes, String ruta) {
        MockHttpServletRequest peticion = new MockHttpServletRequest("GET", ruta);
        ServletRequestPathUtils.parseAndCache(peticion);
        return origenes.getCorsConfiguration(peticion);
    }

    private static MockHttpServletRequestBuilder peticionPrevia(String origen) {
        return options(RUTA_PROTEGIDA)
                .header(HttpHeaders.ORIGIN, origen)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization, Content-Type");
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, Role rol) {
        UserPrincipal principal = mock(UserPrincipal.class);
        when(principal.getUsername()).thenReturn("config@example.com");
        when(principal.getRole()).thenReturn(rol);

        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateAccessToken(principal));
    }
}
