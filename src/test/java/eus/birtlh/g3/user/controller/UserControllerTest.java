package eus.birtlh.g3.user.controller;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.config.SecurityConfig;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import eus.birtlh.g3.user.UserService;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import eus.birtlh.g3.user.dto.ResetUserPasswordRequest;
import eus.birtlh.g3.user.dto.UpdateUserRequest;
import eus.birtlh.g3.user.dto.UserResponse;
import eus.birtlh.g3.user.exception.AdministrativeAccountProtectionException;
import eus.birtlh.g3.user.exception.EmailAlreadyInUseException;
import eus.birtlh.g3.user.exception.UserAccessDeniedException;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.Instant;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, JwtRolesConverter.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class UserControllerTest {

    private static final String USERS = "/api/users";
    private static final String CORREO = "ane@example.com";
    private static final String CORREO_AUTENTICADO = "solicitante@example.com";
    private static final Instant FECHA = Instant.parse("2026-01-01T10:00:00Z");
    private static final UserResponse INSPECTOR = perfil(1L, "Ane", ROLE_INSPECTOR, true);
    private static final UserResponse INSPECTOR_DESHABILITADO = perfil(2L, "Iker", ROLE_INSPECTOR, false);
    private static final UserResponse TECNICO = perfil(3L, "Unai", ROLE_MAINTENANCE_TECHNICIAN, true);
    private static final List<CatalogOptionResponse> ROLES = List.of(
            opcion(ROLE_ADMINISTRATOR), opcion(ROLE_INSPECTOR), opcion(ROLE_MAINTENANCE_TECHNICIAN)
    );
    private static final CreateUserRequest ALTA =
            new CreateUserRequest("Ane", "García", CORREO, "ClaveInicial123!", ROLE_INSPECTOR);
    private static final UpdateUserRequest ACTUALIZACION =
            new UpdateUserRequest("Leire", "García", CORREO, ROLE_INSPECTOR, false);
    private static final ResetUserPasswordRequest RESTABLECIMIENTO = new ResetUserPasswordRequest("ClaveNueva123!");
    private static final String JWT_INVALIDO = "No se ha proporcionado un token de acceso válido.";
    private static final String ACCESO_DENEGADO = "No tienes permisos para acceder a este recurso.";
    private static final String ROL_NO_PERMITIDO =
            "El usuario autenticado no puede consultar usuarios habilitados con el rol solicitado.";
    private static final String USUARIO_NO_ENCONTRADO = "No existe un usuario con el ID 99.";
    private static final String CUENTA_NO_ENCONTRADA = "Usuario autenticado no encontrado.";
    private static final String CORREO_OCUPADO =
            "La dirección de correo electrónico " + CORREO + " ya está en uso.";
    private static final String PROTECCION_ADMINISTRATIVA =
            "Un administrador no puede deshabilitarse ni cambiar su propio rol.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private UserSecurityDetailsService userSecurityDetailsService;

    @Test
    @DisplayName("El catálogo devuelve los códigos y las descripciones de los roles")
    void listarRoles_devuelveLosCodigosYDescripciones() throws Exception {
        when(userService.getAllRoles()).thenReturn(ROLES);

        mockMvc.perform(como(get(USERS + "/roles"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].code").value("ROLE_ADMINISTRATOR"))
                .andExpect(jsonPath("$.data[0].description").value("Administrador"))
                .andExpect(jsonPath("$.data[1].code").value("ROLE_INSPECTOR"))
                .andExpect(jsonPath("$.data[1].description").value("Inspector"))
                .andExpect(jsonPath("$.data[2].code").value("ROLE_MAINTENANCE_TECHNICIAN"))
                .andExpect(jsonPath("$.data[2].description").value("Técnico de mantenimiento"));
    }

    @Test
    @DisplayName("El listado devuelve usuarios por ID con la paginación predeterminada")
    void listarUsuarios_ordenaPorIdConLaPaginacionPredeterminada() throws Exception {
        when(userService.getAllUsers(0, 20)).thenReturn(pagina(TECNICO, INSPECTOR));

        mockMvc.perform(como(get(USERS), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.content[0].id").value(3))
                .andExpect(jsonPath("$.data.content[1].id").value(1));
    }

    @ParameterizedTest(name = "Tamaño {0}")
    @ValueSource(ints = {1, 100})
    @DisplayName("El listado admite los tamaños límite de página")
    void listarUsuarios_admiteLosTamanosLimiteDePagina(int size) throws Exception {
        when(userService.getAllUsers(0, size)).thenReturn(new PageResponse<>(List.of(INSPECTOR), 0, size, 1, 1));

        mockMvc.perform(como(get(USERS).param("size", String.valueOf(size)), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.size").value(size));
    }

    @ParameterizedTest(name = "{0}={1}")
    @CsvSource({"page, -1", "size, 0", "size, 101", "page, texto", "size, texto"})
    @DisplayName("El listado rechaza la paginación inválida")
    void listarUsuarios_rechazaLosParametrosDePaginacionInvalidos(String campo, String valor) throws Exception {
        mockMvc.perform(como(get(USERS).param(campo, valor), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isString());
        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("Un número de página fuera del total devuelve contenido vacío")
    void listarUsuarios_devuelveUnaPaginaVaciaCuandoLaPaginaNoTieneResultados() throws Exception {
        when(userService.getAllUsers(9, 20)).thenReturn(new PageResponse<>(List.of(), 9, 20, 1, 1));

        mockMvc.perform(como(get(USERS).param("page", "9"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(9))
                .andExpect(jsonPath("$.data.content").isEmpty());
    }

    @Test
    @DisplayName("La consulta por ID devuelve el perfil solicitado")
    void consultarUsuarioPorId_devuelveElPerfilSolicitado() throws Exception {
        when(userService.getUserById(1L)).thenReturn(INSPECTOR);

        mockMvc.perform(como(get(USERS + "/1"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.userCode").value("USR0000001"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotHaveJsonPath());
    }

    @Test
    @DisplayName("La búsqueda por fragmento de código funcional devuelve una página de usuarios")
    void buscarUsuariosPorCodigo_devuelveLaPaginaSolicitada() throws Exception {
        when(userService.getUsersByCode(1, 1, "usr000"))
                .thenReturn(new PageResponse<>(List.of(INSPECTOR), 1, 1, 2, 2));

        mockMvc.perform(como(get(USERS + "/by-code")
                .param("code", "usr000")
                .param("page", "1")
                .param("size", "1"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Usuarios obtenidos correctamente."))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].id").value(1))
                .andExpect(jsonPath("$.data.content[0].userCode").value("USR0000001"));
    }

    @Test
    @DisplayName("La búsqueda por código funcional devuelve 200 con una página vacía si no hay coincidencias")
    void buscarUsuariosPorCodigo_devuelveUnaPaginaVaciaSinCoincidencias() throws Exception {
        when(userService.getUsersByCode(0, 20, "9999")).thenReturn(pagina());

        mockMvc.perform(como(get(USERS + "/by-code").param("code", "9999"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @ParameterizedTest(name = "ID {0}")
    @ValueSource(strings = {"0", "-1", "texto"})
    @DisplayName("La consulta por ID rechaza un ID inválido")
    void consultarUsuarioPorId_rechazaUnIdInvalido(String id) throws Exception {
        mockMvc.perform(como(get(USERS + "/{id}", id), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @CsvSource({
            "'', El texto de búsqueda del código funcional es obligatorio.",
            "'   ', El texto de búsqueda del código funcional es obligatorio.",
            "USR12345678, El texto de búsqueda del código funcional no puede superar los 10 caracteres."
    })
    @DisplayName("La búsqueda por código rechaza un fragmento en blanco o demasiado largo")
    void buscarUsuariosPorCodigo_rechazaUnFragmentoInvalido(String codigo, String mensaje) throws Exception {
        mockMvc.perform(como(get(USERS + "/by-code").param("code", codigo), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.code[0]").value(mensaje));
        verifyNoInteractions(userService);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Role.class)
    @DisplayName("Cualquier rol autenticado puede consultar su propio perfil")
    void consultarMiPerfil_devuelveElPerfilPropioParaCualquierRolAutenticado(Role rol) throws Exception {
        when(userService.getAuthenticatedUser(CORREO_AUTENTICADO))
                .thenReturn(perfil(1L, "Ane", rol, true, CORREO_AUTENTICADO));

        mockMvc.perform(como(get(USERS + "/me"), rol))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(CORREO_AUTENTICADO))
                .andExpect(jsonPath("$.data.role.code").value(rol.name()));
    }

    @ParameterizedTest(name = "La búsqueda tiene coincidencias: {0}")
    @ValueSource(booleans = {true, false})
    @DisplayName("La búsqueda por correo devuelve coincidencias o una página vacía")
    void buscarUsuariosPorCorreo_devuelveCoincidenciasOUnaPaginaVacia(boolean hayCoincidencias) throws Exception {
        String fragmento = hayCoincidencias ? "ANE" : "sin-coincidencias";
        when(userService.getUsersByEmail(0, 20, fragmento))
                .thenReturn(hayCoincidencias ? pagina(INSPECTOR) : pagina());

        mockMvc.perform(como(get(USERS + "/by-email").param("email", fragmento), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(hayCoincidencias ? 1 : 0));
    }

    @ParameterizedTest(name = "enabled={0}")
    @ValueSource(booleans = {true, false})
    @DisplayName("El filtro devuelve cuentas con el estado de habilitación solicitado")
    void filtrarUsuariosPorEstado_devuelveSoloElEstadoDeHabilitacionSolicitado(boolean habilitado) throws Exception {
        when(userService.getUsersByEnabled(0, 20, habilitado))
                .thenReturn(pagina(habilitado ? INSPECTOR : INSPECTOR_DESHABILITADO));

        mockMvc.perform(como(get(USERS + "/by-status").param("enabled", String.valueOf(habilitado)), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].enabled").value(habilitado));
    }

    @Test
    @DisplayName("El filtro por rol incluye cuentas habilitadas y deshabilitadas")
    void filtrarUsuariosPorRol_incluyeUsuariosHabilitadosYDeshabilitados() throws Exception {
        when(userService.getUsersByRole(0, 20, ROLE_INSPECTOR)).thenReturn(pagina(INSPECTOR, INSPECTOR_DESHABILITADO));

        mockMvc.perform(como(get(USERS + "/by-role").param("role", ROLE_INSPECTOR.name()), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[0].enabled").value(true))
                .andExpect(jsonPath("$.data.content[1].enabled").value(false));
    }

    @Test
    @DisplayName("El inspector puede consultar técnicos de mantenimiento habilitados")
    void filtrarHabilitadosPorRol_devuelveSoloLosUsuariosQueCumplenAmbosFiltros() throws Exception {
        when(userService.getActiveUsersByRole(0, 20, ROLE_MAINTENANCE_TECHNICIAN, CORREO_AUTENTICADO))
                .thenReturn(pagina(TECNICO));

        mockMvc.perform(como(get(USERS + "/active-by-role").param("role", ROLE_MAINTENANCE_TECHNICIAN.name()), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].role.code").value(ROLE_MAINTENANCE_TECHNICIAN.name()))
                .andExpect(jsonPath("$.data.content[0].enabled").value(true));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = Role.class, names = {"ROLE_ADMINISTRATOR", "ROLE_INSPECTOR"})
    @DisplayName("El inspector recibe un 403 al consultar usuarios habilitados de otros roles")
    void filtrarHabilitadosPorRol_comoInspector_rechazaConsultarOtrosRoles(Role rol) throws Exception {
        when(userService.getActiveUsersByRole(0, 20, rol, CORREO_AUTENTICADO))
                .thenThrow(new UserAccessDeniedException(ROL_NO_PERMITIDO));

        mockMvc.perform(como(get(USERS + "/active-by-role").param("role", rol.name()), ROLE_INSPECTOR))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(ROL_NO_PERMITIDO));
    }

    @Test
    @DisplayName("El alta devuelve el perfil creado y su URL en Location")
    void crearUsuario_devuelveElPerfilCreadoYSuUbicacion() throws Exception {
        when(userService.createUser(ALTA)).thenReturn(INSPECTOR);

        mockMvc.perform(como(conCuerpo(post(USERS), ALTA), ROLE_ADMINISTRATOR))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/users/1"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.userCode").value("USR0000001"))
                .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.passwordHash").doesNotHaveJsonPath());
    }

    @Test
    @DisplayName("La actualización devuelve el perfil actualizado")
    void actualizarUsuario_devuelveElPerfilActualizado() throws Exception {
        when(userService.updateUser(1L, ACTUALIZACION, CORREO_AUTENTICADO))
                .thenReturn(perfil(1L, "Leire", ROLE_INSPECTOR, false));

        mockMvc.perform(como(conCuerpo(put(USERS + "/1"), ACTUALIZACION), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Leire"))
                .andExpect(jsonPath("$.data.enabled").value(false));
    }

    @Test
    @DisplayName("El restablecimiento devuelve el perfil sin exponer la contraseña ni el hash")
    void restablecerContrasena_devuelveElPerfilSinLaContrasenaNiElHash() throws Exception {
        when(userService.resetUserPassword(1L, RESTABLECIMIENTO)).thenReturn(INSPECTOR);

        mockMvc.perform(como(conCuerpo(put(USERS + "/1/password"), RESTABLECIMIENTO), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.password").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.passwordHash").doesNotHaveJsonPath());
    }

    @ParameterizedTest(name = "{0} con {1}")
    @MethodSource("casosDePermisos")
    @DisplayName("Las rutas de usuarios aplican los permisos de cada rol")
    void rutasDeUsuarios_aplicanLosPermisosDeCadaRol(Ruta ruta, Role rol) throws Exception {
        MockHttpServletRequestBuilder peticion = request(ruta.metodo(), URI.create(ruta.url()));
        if (ruta.cuerpo() != null) {
            conCuerpo(peticion, ruta.cuerpo());
        }

        if (rol == null) {
            mockMvc.perform(peticion)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(JWT_INVALIDO));
            verifyNoInteractions(userService);
        } else if (ruta.roles().contains(rol)) {
            ruta.preparar().accept(userService);
            mockMvc.perform(como(peticion, rol)).andExpect(status().is(ruta.exito()));
        } else {
            mockMvc.perform(como(peticion, rol))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value(ACCESO_DENEGADO));
            verifyNoInteractions(userService);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosDeError")
    @DisplayName("La API devuelve el estado y el cuerpo de error esperados")
    void rutasDeUsuarios_devuelvenElEstadoYElCuerpoDeErrorEsperados(
            String caso, MockHttpServletRequestBuilder peticion, Consumer<UserService> preparar,
            int estado, String mensaje, String campo
    ) throws Exception {
        preparar.accept(userService);
        if (estado == 401) {
            when(jwtDecoder.decode("jwt-invalido")).thenThrow(new BadJwtException("Token de prueba inválido"));
            peticion.header(HttpHeaders.AUTHORIZATION, "Bearer jwt-invalido");
        } else {
            como(peticion, ROLE_ADMINISTRATOR);
        }

        ResultActions resultado = mockMvc.perform(peticion)
                .andExpect(status().is(estado))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(mensaje))
                .andExpect(jsonPath("$.timestamp").exists());
        if (campo != null) {
            resultado.andExpect(jsonPath("$.errors." + campo).isArray());
        } else {
            resultado.andExpect(jsonPath("$.errors").isEmpty());
        }
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, Role rol) {
        String token = "jwt-" + rol.name();
        when(jwtDecoder.decode(token)).thenReturn(Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject(CORREO_AUTENTICADO)
                .claim("role", rol.name())
                .build());
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(cuerpo));
    }

    private static Stream<Arguments> casosDePermisos() {
        return Stream.of(
                consulta("/roles", servicio -> when(servicio.getAllRoles()).thenReturn(ROLES)),
                consulta("", servicio -> when(servicio.getAllUsers(0, 20)).thenReturn(pagina(INSPECTOR))),
                consulta("/1", servicio -> when(servicio.getUserById(1L)).thenReturn(INSPECTOR)),
                consulta("/by-code?code=0001", servicio -> when(servicio.getUsersByCode(0, 20, "0001"))
                        .thenReturn(pagina(INSPECTOR))),
                consulta("/me", servicio -> when(servicio.getAuthenticatedUser(CORREO_AUTENTICADO)).thenReturn(INSPECTOR),
                        ROLE_INSPECTOR, ROLE_MAINTENANCE_TECHNICIAN),
                consulta("/by-email?email=ane", servicio -> when(servicio.getUsersByEmail(0, 20, "ane"))
                        .thenReturn(pagina(INSPECTOR))),
                consulta("/by-status?enabled=true", servicio -> when(servicio.getUsersByEnabled(0, 20, true))
                        .thenReturn(pagina(INSPECTOR))),
                consulta("/by-role?role=ROLE_INSPECTOR", servicio -> when(servicio.getUsersByRole(0, 20, ROLE_INSPECTOR))
                        .thenReturn(pagina(INSPECTOR))),
                consulta("/active-by-role?role=ROLE_MAINTENANCE_TECHNICIAN",
                        servicio -> when(servicio.getActiveUsersByRole(0, 20, ROLE_MAINTENANCE_TECHNICIAN, CORREO_AUTENTICADO))
                                .thenReturn(pagina(TECNICO)), ROLE_INSPECTOR),
                new Ruta(HttpMethod.POST, USERS, ALTA, 201, Set.of(ROLE_ADMINISTRATOR),
                        servicio -> when(servicio.createUser(ALTA)).thenReturn(INSPECTOR)),
                new Ruta(HttpMethod.PUT, USERS + "/1", ACTUALIZACION, 200, Set.of(ROLE_ADMINISTRATOR),
                        servicio -> when(servicio.updateUser(1L, ACTUALIZACION, CORREO_AUTENTICADO)).thenReturn(INSPECTOR)),
                new Ruta(HttpMethod.PUT, USERS + "/1/password", RESTABLECIMIENTO, 200, Set.of(ROLE_ADMINISTRATOR),
                        servicio -> when(servicio.resetUserPassword(1L, RESTABLECIMIENTO)).thenReturn(INSPECTOR))
        ).flatMap(ruta -> Stream.concat(Stream.of((Role) null), Arrays.stream(Role.values()))
                .map(rol -> arguments(ruta, rol)));
    }

    private static Stream<Arguments> casosDeError() {
        return Stream.of(
                error("JWT inválido", get(USERS), 401, JWT_INVALIDO, null),
                error("Correo omitido", get(USERS + "/by-email"), 400,
                        "La solicitud contiene parámetros inválidos.", "email"),
                error("Código omitido", get(USERS + "/by-code"), 400,
                        "La solicitud contiene parámetros inválidos.", "code"),
                error("Página inválida en búsqueda por código",
                        get(USERS + "/by-code").param("code", "0001").param("page", "-1"), 400,
                        "La solicitud contiene parámetros inválidos.", "page"),
                error("Tamaño inferior al mínimo en búsqueda por código",
                        get(USERS + "/by-code").param("code", "0001").param("size", "0"), 400,
                        "La solicitud contiene parámetros inválidos.", "size"),
                error("Tamaño superior al máximo en búsqueda por código",
                        get(USERS + "/by-code").param("code", "0001").param("size", "101"), 400,
                        "La solicitud contiene parámetros inválidos.", "size"),
                error("Estado inválido", get(USERS + "/by-status").param("enabled", "desconocido"), 400,
                        "El parámetro 'enabled' tiene un formato inválido.", null),
                error("Rol inválido", get(USERS + "/by-role").param("role", "ROLE_DESCONOCIDO"), 400,
                        "El parámetro 'role' tiene un formato inválido.", null),
                error("Alta sin nombre", json(post(USERS), """
                        {"email":"ane@example.com","password":"ClaveInicial123!","role":"ROLE_INSPECTOR"}
                        """), 400, "La solicitud contiene datos inválidos.", "name"),
                error("Actualización sin estado de habilitación", json(put(USERS + "/1"), """
                        {"name":"Leire","email":"ane@example.com","role":"ROLE_INSPECTOR"}
                        """), 400, "La solicitud contiene parámetros inválidos.", "enabled"),
                error("Restablecimiento con contraseña corta", json(put(USERS + "/1/password"), """
                        {"password":"corta"}
                        """), 400, "La solicitud contiene parámetros inválidos.", "password"),
                error("JSON inválido", json(post(USERS), "{"), 400,
                        "El cuerpo de la solicitud no tiene un formato válido.", null),
                errorDeServicio("ID inexistente", get(USERS + "/99"), 404, USUARIO_NO_ENCONTRADO,
                        servicio -> when(servicio.getUserById(99L)).thenThrow(new UserNotFoundException(USUARIO_NO_ENCONTRADO))),
                errorDeServicio("Perfil propio inexistente", get(USERS + "/me"), 404, CUENTA_NO_ENCONTRADA,
                        servicio -> when(servicio.getAuthenticatedUser(CORREO_AUTENTICADO))
                                .thenThrow(new UserNotFoundException(CUENTA_NO_ENCONTRADA))),
                errorDeServicio("Solicitante del filtro inexistente",
                        get(USERS + "/active-by-role").param("role", ROLE_INSPECTOR.name()), 404, CUENTA_NO_ENCONTRADA,
                        servicio -> when(servicio.getActiveUsersByRole(0, 20, ROLE_INSPECTOR, CORREO_AUTENTICADO))
                                .thenThrow(new UserNotFoundException(CUENTA_NO_ENCONTRADA))),
                errorDeServicio("Correo en uso durante el alta", json(post(USERS), """
                        {"name":"Ane","lastName":"García","email":"ane@example.com","password":"ClaveInicial123!","role":"ROLE_INSPECTOR"}
                        """), 409, CORREO_OCUPADO,
                        servicio -> when(servicio.createUser(ALTA)).thenThrow(new EmailAlreadyInUseException(CORREO_OCUPADO))),
                errorDeServicio("Correo en uso durante la actualización", actualizarUsuario(1), 409, CORREO_OCUPADO,
                        servicio -> when(servicio.updateUser(1L, ACTUALIZACION, CORREO_AUTENTICADO))
                                .thenThrow(new EmailAlreadyInUseException(CORREO_OCUPADO))),
                errorDeServicio("Cuenta administrativa protegida", actualizarUsuario(1), 409, PROTECCION_ADMINISTRATIVA,
                        servicio -> when(servicio.updateUser(1L, ACTUALIZACION, CORREO_AUTENTICADO))
                                .thenThrow(new AdministrativeAccountProtectionException(PROTECCION_ADMINISTRATIVA))),
                errorDeServicio("Usuario inexistente al actualizar", actualizarUsuario(99), 404, USUARIO_NO_ENCONTRADO,
                        servicio -> when(servicio.updateUser(99L, ACTUALIZACION, CORREO_AUTENTICADO))
                                .thenThrow(new UserNotFoundException(USUARIO_NO_ENCONTRADO))),
                errorDeServicio("Usuario inexistente al restablecer la contraseña", json(put(USERS + "/99/password"),
                        """
                        {"password":"ClaveNueva123!"}
                        """), 404, USUARIO_NO_ENCONTRADO,
                        servicio -> when(servicio.resetUserPassword(99L, RESTABLECIMIENTO))
                                .thenThrow(new UserNotFoundException(USUARIO_NO_ENCONTRADO)))
        );
    }

    private static Arguments error(
            String caso, MockHttpServletRequestBuilder peticion, int estado, String mensaje, String campo
    ) {
        return arguments(caso, peticion, (Consumer<UserService>) servicio -> {}, estado, mensaje, campo);
    }

    private static Arguments errorDeServicio(
            String caso, MockHttpServletRequestBuilder peticion, int estado, String mensaje, Consumer<UserService> preparar
    ) {
        return arguments(caso, peticion, preparar, estado, mensaje, null);
    }

    private static MockHttpServletRequestBuilder actualizarUsuario(long id) {
        return json(put(USERS + "/{id}", id), """
                {"name":"Leire","lastName":"García","email":"ane@example.com","role":"ROLE_INSPECTOR","enabled":false}
                """);
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    private static Ruta consulta(String sufijo, Consumer<UserService> preparar, Role... rolesAdicionales) {
        return new Ruta(HttpMethod.GET, USERS + sufijo, null, 200,
                EnumSet.of(ROLE_ADMINISTRATOR, rolesAdicionales), preparar);
    }

    private static PageResponse<UserResponse> pagina(UserResponse... usuarios) {
        return new PageResponse<>(List.of(usuarios), 0, 20, usuarios.length, usuarios.length == 0 ? 0 : 1);
    }

    private static UserResponse perfil(long id, String nombre, Role rol, boolean habilitado) {
        return perfil(id, nombre, rol, habilitado, CORREO);
    }

    private static UserResponse perfil(long id, String nombre, Role rol, boolean habilitado, String correo) {
        return new UserResponse(id, "USR000000" + id, nombre, "García", correo,
                opcion(rol), habilitado, FECHA, FECHA);
    }

    private static CatalogOptionResponse opcion(Role rol) {
        String descripcion = switch (rol) {
            case ROLE_ADMINISTRATOR -> "Administrador";
            case ROLE_INSPECTOR -> "Inspector";
            case ROLE_MAINTENANCE_TECHNICIAN -> "Técnico de mantenimiento";
        };
        return new CatalogOptionResponse(rol.name(), descripcion);
    }

    private record Ruta(
            HttpMethod metodo, String url, Object cuerpo, int exito, Set<Role> roles, Consumer<UserService> preparar
    ) {
        @Override
        public String toString() {
            return metodo + " " + url;
        }
    }
}
