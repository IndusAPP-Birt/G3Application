package eus.birtlh.g3.auth;

import com.github.benmanes.caffeine.cache.Cache;
import com.jayway.jsonpath.JsonPath;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.auth.protection.LoginAttempt;
import eus.birtlh.g3.auth.protection.LoginAttemptKey;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserService;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:g3-auth-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.sql.init.mode=never",
        "security.login-protection.max-failed-attempts=3",
        "security.login-protection.failure-window=10m",
        "security.login-protection.block-duration=5m"
})
@AutoConfigureMockMvc
@Transactional
class AuthFlowIntegrationTest {

    private static final String LOGIN = "/api/auth/login";
    private static final String PERFIL = "/api/users/me";
    private static final String CORREO = "inspector.auth@example.com";
    private static final String CLAVE = "ClavePrueba123!";
    private static final String CLAVE_INCORRECTA = "ClaveDistinta456!";
    private static final String IP = "192.0.2.10";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private Cache<LoginAttemptKey, LoginAttempt> loginAttemptsCache;

    @BeforeEach
    void prepararInspector() {
        loginAttemptsCache.invalidateAll();
        userService.createUser(new CreateUserRequest("Ane", "García", CORREO, CLAVE, Role.ROLE_INSPECTOR));
    }

    @AfterEach
    void limpiarIntentos() {
        loginAttemptsCache.invalidateAll();
    }

    @Test
    @DisplayName("El JWT emitido al iniciar sesión permite consultar el perfil del usuario persistido")
    void iniciarSesion_conCredencialesValidasPermiteConsultarElPerfilPropio() throws Exception {
        String token = iniciarSesion();

        mockMvc.perform(get(PERFIL).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(CORREO))
                .andExpect(jsonPath("$.data.role.code").value("ROLE_INSPECTOR"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "token-invalido")
    @DisplayName("Una ruta protegida devuelve 401 en JSON si el JWT falta o es inválido")
    void consultarRutaProtegida_sinTokenOConTokenInvalidoDevuelve401EnJson(String token) throws Exception {
        MockHttpServletRequestBuilder peticion = get(PERFIL);
        if (token != null) {
            peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        mockMvc.perform(peticion)
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("No se ha proporcionado un token de acceso válido."))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Un JWT de inspector recibe 403 en una ruta reservada a administración")
    void consultarRutaAdministrativa_conTokenDeInspectorDevuelve403EnJson() throws Exception {
        String token = iniciarSesion();

        mockMvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("No tienes permisos para acceder a este recurso."))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("El tercer fallo devuelve 401 y la siguiente petición recibe 429 con Retry-After")
    void iniciarSesion_trasAlcanzarElLimiteLaSiguientePeticionDevuelve429ConRetryAfter() throws Exception {
        comprobarCredencialesInvalidas();
        comprobarCredencialesInvalidas();
        comprobarCredencialesInvalidas();

        MvcResult resultado = login(CLAVE)
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.message").value("Demasiados intentos de inicio de sesión. Inténtelo de nuevo más tarde."))
                .andExpect(jsonPath("$.data.accessToken").doesNotHaveJsonPath())
                .andReturn();

        assertThat(Long.parseLong(resultado.getResponse().getHeader(HttpHeaders.RETRY_AFTER))).isBetween(1L, 300L);
    }

    @Test
    @DisplayName("Un acceso correcto antes del límite reinicia el recuento de fallos")
    void iniciarSesion_unAccesoValidoAntesDelUmbralReiniciaElRecuento() throws Exception {
        comprobarCredencialesInvalidas();
        comprobarCredencialesInvalidas();

        iniciarSesion();

        comprobarCredencialesInvalidas();
        comprobarCredencialesInvalidas();
        comprobarCredencialesInvalidas();
        login(CLAVE).andExpect(status().isTooManyRequests());
    }

    private String iniciarSesion() throws Exception {
        MvcResult resultado = login(CLAVE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andReturn();
        String token = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.accessToken");
        assertThat(token).isNotBlank();
        return token;
    }

    private void comprobarCredencialesInvalidas() throws Exception {
        login(CLAVE_INCORRECTA)
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.message").value("Credenciales no válidas."));
    }

    private ResultActions login(String contrasena) throws Exception {
        return mockMvc.perform(post(LOGIN).contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest(CORREO, contrasena)))
                .with(peticion -> {
                    peticion.setRemoteAddr(IP);
                    return peticion;
                }));
    }
}
