package eus.birtlh.g3.incident.controller;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.config.SecurityConfig;
import eus.birtlh.g3.incident.IncidentService;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.dto.CreateIncidentRequest;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import eus.birtlh.g3.preventive.exception.assignment.InspectorNotAssignedToPreventiveException;
import eus.birtlh.g3.preventive.exception.execution.InvalidPreventiveStatusTransitionException;
import eus.birtlh.g3.preventive.exception.execution.PreventiveNotFoundException;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(PreventiveIncidentController.class)
@Import({SecurityConfig.class, JwtRolesConverter.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class PreventiveIncidentControllerTest {

    private static final String RUTA = "/api/preventives/{id}/incidents";
    private static final long PREVENTIVO = 10L;
    private static final String CORREO = "inspector@example.com";
    private static final String JWT_INVALIDO = "No se ha proporcionado un token de acceso válido.";
    private static final String ACCESO_DENEGADO = "No tienes permisos para acceder a este recurso.";
    private static final String PARAMETROS_INVALIDOS = "La solicitud contiene parámetros inválidos.";
    private static final String INC = "INC0000001";
    private static final String DESCRIPCION = "La bomba pierde presión.";
    private static final CreateIncidentRequest ALTA = new CreateIncidentRequest(DESCRIPCION, IncidentSeverity.HIGH);
    private static final Instant FECHA = Instant.parse("2026-01-15T12:00:00Z");
    private static final IncidentResponse INCIDENCIA = new IncidentResponse(
            1L, INC, null, DESCRIPCION, new CatalogOptionResponse("HIGH", "Alta"),
            new CatalogOptionResponse("OPEN", "Abierta"), null, null, null, null, null, null, null, null, null, FECHA, FECHA
    );

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private IncidentService incidentService;
    @MockitoBean
    private JwtDecoder jwtDecoder;
    @MockitoBean
    private UserSecurityDetailsService userSecurityDetailsService;

    @Test
    @DisplayName("El listado por preventivo devuelve la página solicitada y sus metadatos")
    void listarIncidenciasDeUnPreventivo_devuelveUnaPaginaConLosMetadatosEsperados() throws Exception {
        when(incidentService.getIncidentsByPreventiveId(1, 1, PREVENTIVO))
                .thenReturn(new PageResponse<>(List.of(INCIDENCIA), 1, 1, 2, 2));

        mockMvc.perform(como(get(RUTA, PREVENTIVO).param("page", "1").param("size", "1"), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Incidencias obtenidas correctamente."))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0].incidentCode").value(INC));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("listadosInvalidos")
    @DisplayName("El listado rechaza un ID no positivo o una paginación inválida")
    void listarIncidenciasDeUnPreventivo_rechazaIdNoPositivoOPaginacionInvalida(
            String caso, MockHttpServletRequestBuilder peticion, String mensaje, String campo
    ) throws Exception {
        ResultActions resultado = mockMvc.perform(como(peticion, ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(mensaje));
        if (campo != null) {
            resultado.andExpect(jsonPath("$.errors." + campo).isArray());
        }
        verifyNoInteractions(incidentService);
    }

    @Test
    @DisplayName("El alta devuelve 201 y la ubicación del detalle de la incidencia")
    void comunicarIncidencia_devuelveLaIncidenciaCreadaYLaUbicacionDeSuDetalle() throws Exception {
        when(incidentService.createIncident(PREVENTIVO, ALTA, CORREO)).thenReturn(INCIDENCIA);

        mockMvc.perform(como(conCuerpo(post(RUTA, PREVENTIVO)), ROLE_INSPECTOR))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/incidents/1"))
                .andExpect(jsonPath("$.message").value("Incidencia creada correctamente."))
                .andExpect(jsonPath("$.data.incidentCode").value(INC))
                .andExpect(jsonPath("$.data.status.code").value("OPEN"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("altasInvalidas")
    @DisplayName("El alta rechaza los ID inválidos y los cuerpos que incumplen las restricciones")
    void comunicarIncidencia_rechazaElIdOElCuerpoInvalido(
            String caso, MockHttpServletRequestBuilder peticion, String mensaje, String campo
    ) throws Exception {
        ResultActions resultado = mockMvc.perform(como(peticion, ROLE_INSPECTOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(mensaje));
        if (campo != null) {
            resultado.andExpect(jsonPath("$.errors." + campo).isArray());
        }
        verifyNoInteractions(incidentService);
    }

    @ParameterizedTest(name = "{0}, rol {1}, JWT inválido {2}")
    @MethodSource("casosDePermisos")
    @DisplayName("El listado admite administrador e inspector y el alta exige un inspector autenticado")
    void rutasDeIncidenciasDeUnPreventivo_aplicanLosPermisosDeCadaRol(
            HttpMethod metodo, Role rol, boolean tokenInvalido
    ) throws Exception {
        MockHttpServletRequestBuilder peticion = request(metodo, RUTA, PREVENTIVO);
        if (metodo == HttpMethod.POST) {
            conCuerpo(peticion);
        }

        if (rol == null) {
            if (tokenInvalido) {
                when(jwtDecoder.decode("jwt-invalido")).thenThrow(new BadJwtException("Token de prueba inválido"));
                peticion.header(HttpHeaders.AUTHORIZATION, "Bearer jwt-invalido");
            }
            mockMvc.perform(peticion).andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(JWT_INVALIDO));
            verifyNoInteractions(incidentService);
        } else if (metodo == HttpMethod.GET && (rol == ROLE_ADMINISTRATOR || rol == ROLE_INSPECTOR)) {
            when(incidentService.getIncidentsByPreventiveId(0, 20, PREVENTIVO))
                    .thenReturn(new PageResponse<>(List.of(INCIDENCIA), 0, 20, 1, 1));
            mockMvc.perform(como(peticion, rol)).andExpect(status().isOk());
        } else if (metodo == HttpMethod.POST && rol == ROLE_INSPECTOR) {
            when(incidentService.createIncident(PREVENTIVO, ALTA, CORREO)).thenReturn(INCIDENCIA);
            mockMvc.perform(como(peticion, rol)).andExpect(status().isCreated());
        } else {
            mockMvc.perform(como(peticion, rol)).andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value(ACCESO_DENEGADO));
            verifyNoInteractions(incidentService);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosDeError")
    @DisplayName("La API traduce los errores del servicio a su estado y cuerpo HTTP")
    void rutasDeIncidenciasDeUnPreventivo_devuelvenElEstadoYElCuerpoDeErrorEsperados(
            String caso, HttpMethod metodo, Role rol, Consumer<IncidentService> preparar, int estado, String mensaje
    ) throws Exception {
        preparar.accept(incidentService);
        MockHttpServletRequestBuilder peticion = request(metodo, RUTA, PREVENTIVO);
        if (metodo == HttpMethod.POST) {
            conCuerpo(peticion);
        }

        mockMvc.perform(como(peticion, rol))
                .andExpect(status().is(estado))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(mensaje))
                .andExpect(jsonPath("$.errors").isEmpty())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    private static Stream<Arguments> listadosInvalidos() {
        return Stream.of(
                arguments("ID cero", get(RUTA, 0), PARAMETROS_INVALIDOS, "preventiveId"),
                arguments("ID negativo", get(RUTA, -1), PARAMETROS_INVALIDOS, "preventiveId"),
                arguments("Página negativa", get(RUTA, PREVENTIVO).param("page", "-1"), PARAMETROS_INVALIDOS, "page"),
                arguments("Tamaño cero", get(RUTA, PREVENTIVO).param("size", "0"), PARAMETROS_INVALIDOS, "size"),
                arguments("Tamaño superior a cien", get(RUTA, PREVENTIVO).param("size", "101"), PARAMETROS_INVALIDOS, "size"),
                arguments("Página no numérica", get(RUTA, PREVENTIVO).param("page", "texto"),
                        "El parámetro 'page' tiene un formato inválido.", null),
                arguments("Tamaño no numérico", get(RUTA, PREVENTIVO).param("size", "texto"),
                        "El parámetro 'size' tiene un formato inválido.", null)
        );
    }

    private static Stream<Arguments> altasInvalidas() {
        String cuerpoValido = """
                {"description":"La bomba pierde presión.","severity":"HIGH"}
                """;
        return Stream.of(
                arguments("ID cero", json(post(RUTA, 0), cuerpoValido), PARAMETROS_INVALIDOS, "preventiveId"),
                arguments("ID negativo", json(post(RUTA, -1), cuerpoValido), PARAMETROS_INVALIDOS, "preventiveId"),
                arguments("ID no numérico", json(post(RUTA, "texto"), cuerpoValido),
                        "El parámetro 'preventiveId' tiene un formato inválido.", null),
                arguments("Descripción omitida", json(post(RUTA, PREVENTIVO), """
                        {"severity":"HIGH"}
                        """), PARAMETROS_INVALIDOS, "description"),
                arguments("Gravedad omitida", json(post(RUTA, PREVENTIVO), """
                        {"description":"La bomba pierde presión."}
                        """), PARAMETROS_INVALIDOS, "severity"),
                arguments("JSON inválido", json(post(RUTA, PREVENTIVO), "{"),
                        "El cuerpo de la solicitud no tiene un formato válido.", null)
        );
    }

    private static Stream<Arguments> casosDePermisos() {
        return Stream.of(HttpMethod.GET, HttpMethod.POST).flatMap(metodo -> Stream.concat(
                Stream.of(arguments(metodo, null, false), arguments(metodo, null, true)),
                Arrays.stream(Role.values()).map(rol -> arguments(metodo, rol, false))
        ));
    }

    private static Stream<Arguments> casosDeError() {
        String noExiste = "No existe un preventivo con el ID 10.";
        String inspectorAjeno = "El preventivo no está asignado al inspector autenticado.";
        String estadoIncompatible = "Solo se pueden comunicar incidencias en un preventivo en progreso.";
        String inspectorInexistente = "Inspector autenticado no encontrado.";
        return Stream.of(
                error("Listado de un preventivo inexistente", HttpMethod.GET, ROLE_ADMINISTRATOR, 404, noExiste,
                        s -> when(s.getIncidentsByPreventiveId(0, 20, PREVENTIVO)).thenThrow(new PreventiveNotFoundException(noExiste))),
                error("Alta en un preventivo inexistente", HttpMethod.POST, ROLE_INSPECTOR, 404, noExiste,
                        s -> when(s.createIncident(PREVENTIVO, ALTA, CORREO)).thenThrow(new PreventiveNotFoundException(noExiste))),
                error("Alta de un inspector no asignado", HttpMethod.POST, ROLE_INSPECTOR, 403, inspectorAjeno,
                        s -> when(s.createIncident(PREVENTIVO, ALTA, CORREO))
                                .thenThrow(new InspectorNotAssignedToPreventiveException(inspectorAjeno))),
                error("Alta de un inspector inexistente", HttpMethod.POST, ROLE_INSPECTOR, 404, inspectorInexistente,
                        s -> when(s.createIncident(PREVENTIVO, ALTA, CORREO)).thenThrow(new UserNotFoundException(inspectorInexistente))),
                error("Alta fuera de progreso", HttpMethod.POST, ROLE_INSPECTOR, 409, estadoIncompatible,
                        s -> when(s.createIncident(PREVENTIVO, ALTA, CORREO))
                                .thenThrow(new InvalidPreventiveStatusTransitionException(estadoIncompatible)))
        );
    }

    private static Arguments error(
            String caso, HttpMethod metodo, Role rol, int estado, String mensaje, Consumer<IncidentService> preparar
    ) {
        return arguments(caso, metodo, rol, preparar, estado, mensaje);
    }

    private MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion) {
        return json(peticion, objectMapper.writeValueAsString(ALTA));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, Role rol) {
        String token = "jwt-" + rol.name();
        when(jwtDecoder.decode(token)).thenReturn(Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject(CORREO)
                .claim("role", rol.name())
                .build());
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
