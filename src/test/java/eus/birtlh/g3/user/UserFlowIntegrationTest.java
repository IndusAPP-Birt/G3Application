package eus.birtlh.g3.user;

import com.jayway.jsonpath.JsonPath;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import eus.birtlh.g3.user.dto.ResetUserPasswordRequest;
import eus.birtlh.g3.user.dto.UpdateUserRequest;
import eus.birtlh.g3.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.sql.init.mode=never",
        "security.login-protection.max-failed-attempts=5"
})
@AutoConfigureMockMvc
@Transactional
class UserFlowIntegrationTest {

    private static final String USERS = "/api/users";
    private static final String LOGIN = "/api/auth/login";
    private static final String CORREO_ADMINISTRADOR = "admin.flujo@example.com";
    private static final String CLAVE_ADMINISTRADOR = "ClaveAdmin123!";
    private static final String CLAVE_INICIAL = "ClaveInicial123!";
    private static final String CLAVE_NUEVA = "ClaveNueva456!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String tokenAdministrador;

    @BeforeEach
    void iniciarSesionComoAdministrador() throws Exception {
        userRepository.saveAndFlush(new User(
                "USR0000001", "Ane", "García", CORREO_ADMINISTRADOR,
                passwordEncoder.encode(CLAVE_ADMINISTRADOR), ROLE_ADMINISTRATOR
        ));
        tokenAdministrador = iniciarSesion(CORREO_ADMINISTRADOR, CLAVE_ADMINISTRADOR);
    }

    @Test
    @DisplayName("El administrador crea, consulta, actualiza y restablece un usuario")
    void administrador_creaConsultaActualizaYRestableceLaContrasenaDeUnUsuario() throws Exception {
        String correo = "alta.flujo@example.com";
        MvcResult alta = crearUsuario(correo);
        assertThat(alta.getResponse().getHeader(HttpHeaders.LOCATION))
                .isNotBlank();
        URI ubicacion = URI.create(alta.getResponse().getHeader(HttpHeaders.LOCATION));
        long id = leerId(alta);
        String codigo = JsonPath.read(alta.getResponse().getContentAsString(), "$.data.userCode");
        assertThat(codigo).matches("USR[0-9]{7}");
        assertThat(ubicacion.getPath()).isEqualTo(USERS + "/" + id);

        mockMvc.perform(conToken(get(ubicacion), tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userCode").value(codigo))
                .andExpect(jsonPath("$.data.email").value(correo));
        mockMvc.perform(conToken(get(USERS + "/{id}", id), tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userCode").value(codigo));
        mockMvc.perform(conToken(get(USERS + "/by-code").param("code", codigo.substring(3)), tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value((int) id))
                .andExpect(jsonPath("$.data.content[0].userCode").value(codigo));
        mockMvc.perform(conToken(get(USERS + "/by-code").param("code", codigo), tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value((int) id))
                .andExpect(jsonPath("$.data.content[0].userCode").value(codigo));

        String correoActualizado = "actualizado.flujo@example.com";
        UpdateUserRequest actualizacion = new UpdateUserRequest(
                "Leire", "López", correoActualizado, ROLE_MAINTENANCE_TECHNICIAN, true
        );
        mockMvc.perform(conToken(conCuerpo(put(USERS + "/{id}", id), actualizacion), tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Leire"))
                .andExpect(jsonPath("$.data.lastName").value("López"))
                .andExpect(jsonPath("$.data.email").value(correoActualizado))
                .andExpect(jsonPath("$.data.role.code").value(ROLE_MAINTENANCE_TECHNICIAN.name()))
                .andExpect(jsonPath("$.data.userCode").value(codigo));

        mockMvc.perform(conToken(restablecerContrasena(id), tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userCode").value(codigo))
                .andExpect(jsonPath("$.data.email").value(correoActualizado))
                .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.passwordHash").doesNotHaveJsonPath());
    }

    @Test
    @DisplayName("Tras restablecer la contraseña, el login acepta la nueva y rechaza la anterior")
    void iniciarSesion_despuesDeRestablecerLaContrasena_aceptaLaNuevaYRechazaLaAnterior() throws Exception {
        String correo = "restablecimiento.flujo@example.com";
        long id = leerId(crearUsuario(correo));
        iniciarSesion(correo, CLAVE_INICIAL);

        mockMvc.perform(conToken(restablecerContrasena(id), tokenAdministrador))
                .andExpect(status().isOk());

        comprobarLoginRechazado(correo, CLAVE_INICIAL);
        String tokenUsuario = iniciarSesion(correo, CLAVE_NUEVA);
        mockMvc.perform(conToken(get(USERS + "/me"), tokenUsuario))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value((int) id))
                .andExpect(jsonPath("$.data.email").value(correo));
    }

    @Test
    @DisplayName("El login rechaza una cuenta deshabilitada aunque la contraseña sea correcta")
    void iniciarSesion_rechazaUnaCuentaDeshabilitada() throws Exception {
        String correo = "deshabilitado.flujo@example.com";
        long id = leerId(crearUsuario(correo));
        iniciarSesion(correo, CLAVE_INICIAL);

        UpdateUserRequest deshabilitacion = new UpdateUserRequest("Iker", null, correo, ROLE_INSPECTOR, false);
        mockMvc.perform(conToken(conCuerpo(put(USERS + "/{id}", id), deshabilitacion), tokenAdministrador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false));

        comprobarLoginRechazado(correo, CLAVE_INICIAL);
    }

    private MvcResult crearUsuario(String correo) throws Exception {
        CreateUserRequest alta = new CreateUserRequest("Iker", null, correo, CLAVE_INICIAL, ROLE_INSPECTOR);
        return mockMvc.perform(conToken(conCuerpo(post(USERS), alta), tokenAdministrador))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.enabled").value(true))
                .andReturn();
    }

    private MockHttpServletRequestBuilder restablecerContrasena(long id) {
        return conCuerpo(put(USERS + "/{id}/password", id), new ResetUserPasswordRequest(CLAVE_NUEVA));
    }

    private String iniciarSesion(String correo, String password) throws Exception {
        MvcResult login = mockMvc.perform(conCuerpo(post(LOGIN), new LoginRequest(correo, password)))
                .andExpect(status().isOk())
                .andReturn();
        String token = JsonPath.read(login.getResponse().getContentAsString(), "$.data.accessToken");
        assertThat(token).isNotBlank();
        return token;
    }

    private void comprobarLoginRechazado(String correo, String password) throws Exception {
        mockMvc.perform(conCuerpo(post(LOGIN), new LoginRequest(correo, password)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Credenciales no válidas."))
                .andExpect(jsonPath("$.data.accessToken").doesNotHaveJsonPath());
    }

    private MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(cuerpo));
    }

    private static MockHttpServletRequestBuilder conToken(MockHttpServletRequestBuilder peticion, String token) {
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private static long leerId(MvcResult resultado) throws Exception {
        Number id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.id");
        return id.longValue();
    }
}
