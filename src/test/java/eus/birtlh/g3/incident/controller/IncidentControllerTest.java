package eus.birtlh.g3.incident.controller;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.config.SecurityConfig;
import eus.birtlh.g3.incident.IncidentActionType;
import eus.birtlh.g3.incident.IncidentService;
import eus.birtlh.g3.incident.IncidentSeverity;
import eus.birtlh.g3.incident.IncidentStatus;
import eus.birtlh.g3.incident.dto.AssignMaintenanceTechnicianToIncidentRequest;
import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.incident.dto.IncidentDetailResponse;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import eus.birtlh.g3.incident.dto.ReassignResponsibleInspectorRequest;
import eus.birtlh.g3.incident.dto.RecordIncidentActionRequest;
import eus.birtlh.g3.incident.dto.RejectIncidentResolutionRequest;
import eus.birtlh.g3.incident.exception.IncidentAccessDeniedException;
import eus.birtlh.g3.incident.exception.IncidentActionNotFoundException;
import eus.birtlh.g3.incident.exception.IncidentActionRequiredException;
import eus.birtlh.g3.incident.exception.IncidentNotFoundException;
import eus.birtlh.g3.incident.exception.InvalidIncidentStatusTransitionException;
import eus.birtlh.g3.incident.exception.MaintenanceTechnicianNotAssignedToIncidentException;
import eus.birtlh.g3.incident.exception.UserIsNotMaintenanceTechnicianException;
import eus.birtlh.g3.incident.mapper.IncidentStatusMapper;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import eus.birtlh.g3.user.dto.UserResponse;
import eus.birtlh.g3.user.exception.UserNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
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
@WebMvcTest(IncidentController.class)
@Import({SecurityConfig.class, JwtRolesConverter.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class IncidentControllerTest {

    private static final String BASE = "/api/incidents";
    private static final String CORREO = "solicitante@example.com";
    private static final String JWT_INVALIDO = "No se ha proporcionado un token de acceso válido.";
    private static final String ACCESO_DENEGADO = "No tienes permisos para acceder a este recurso.";
    private static final String PARAMETROS_INVALIDOS = "La solicitud contiene parámetros inválidos.";
    private static final String INC = "INC0000001";
    private static final String ACT = "ACT0000001";
    private static final String REJ = "REJ0000001";
    private static final String DESCRIPCION = "La bomba pierde presión.";
    private static final String MOTIVO = "La fuga continúa.";
    private static final Instant FECHA = Instant.parse("2026-01-15T12:00:00Z");
    private static final CatalogOptionResponse GRAVEDAD = new CatalogOptionResponse("HIGH", "Alta");
    private static final CatalogOptionResponse EN_PROGRESO = new CatalogOptionResponse("IN_PROGRESS", "En progreso");
    private static final UserResponse TECNICO = new UserResponse(31L, "USR0000031", "Iker", null, "iker@example.com",
            new CatalogOptionResponse("ROLE_MAINTENANCE_TECHNICIAN", "Técnico de mantenimiento"), true, FECHA, FECHA);
    private static final UserResponse INSPECTOR = new UserResponse(21L, "USR0000021", "Ane", null, "ane@example.com",
            new CatalogOptionResponse("ROLE_INSPECTOR", "Inspector"), true, FECHA, FECHA);
    private static final IncidentResponse INCIDENCIA = incidencia(IncidentStatus.IN_PROGRESS);
    private static final IncidentActionResponse ACTUACION = new IncidentActionResponse(
            4L, ACT, 1L, "Se revisó la válvula.", TECNICO, FECHA, IncidentActionType.WORK_PERFORMED, TECNICO
    );
    private static final IncidentActionResponse RECHAZO = new IncidentActionResponse(
            5L, REJ, 1L, MOTIVO, null, FECHA.plusSeconds(60), IncidentActionType.RESOLUTION_REJECTED, INSPECTOR
    );
    private static final IncidentDetailResponse DETALLE = new IncidentDetailResponse(
            1L, INC, null, DESCRIPCION, GRAVEDAD, EN_PROGRESO, INSPECTOR, INSPECTOR, TECNICO,
            FECHA, FECHA, null, null, MOTIVO, FECHA.plusSeconds(60), List.of(ACTUACION, RECHAZO), FECHA, FECHA
    );
    private static final AssignMaintenanceTechnicianToIncidentRequest ASIGNACION =
            new AssignMaintenanceTechnicianToIncidentRequest(31L);
    private static final ReassignResponsibleInspectorRequest TRASPASO = new ReassignResponsibleInspectorRequest(21L);
    private static final RecordIncidentActionRequest TRABAJO = new RecordIncidentActionRequest("Se revisó la válvula.");
    private static final RejectIncidentResolutionRequest SOLICITUD_RECHAZO = new RejectIncidentResolutionRequest(MOTIVO);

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
    @DisplayName("Los catálogos incluyen códigos y descripciones")
    void listarCatalogos_devuelveLosCodigosYDescripcionesDeEstadosYGravedades() throws Exception {
        when(incidentService.getAllStatuses()).thenReturn(List.of(EN_PROGRESO));
        when(incidentService.getAllSeverities()).thenReturn(List.of(GRAVEDAD));

        mockMvc.perform(como(get(BASE + "/statuses"), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].code").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data[0].description").value("En progreso"));
        mockMvc.perform(como(get(BASE + "/severities"), ROLE_MAINTENANCE_TECHNICIAN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].code").value("HIGH"))
                .andExpect(jsonPath("$.data[0].description").value("Alta"));
    }

    @ParameterizedTest(name = "{0}, tamaño {1}")
    @MethodSource("tamanosPorRuta")
    @DisplayName("Las consultas paginadas aplican los valores predeterminados y admiten los tamaños límite")
    void rutasPaginadas_aplicanLosValoresPredeterminadosYAdmitenTamanosLimite(
            ConsultaPaginada consulta, Integer tamano
    ) throws Exception {
        int size = tamano == null ? 20 : tamano;
        consulta.preparar().configurar(incidentService, 0, size, false);
        MockHttpServletRequestBuilder peticion = get(URI.create(BASE + consulta.ruta()));
        if (tamano != null) {
            peticion.param("size", tamano.toString());
        }

        mockMvc.perform(como(peticion, consulta.rolDePrueba()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(size));
    }

    @ParameterizedTest(name = "{0}, {1}={2}")
    @MethodSource("paginacionesInvalidas")
    @DisplayName("Las consultas paginadas rechazan números fuera de rango y texto")
    void rutasPaginadas_rechazanParametrosFueraDeRangoONoNumericos(
            ConsultaPaginada consulta, String campo, String valor
    ) throws Exception {
        ResultActions resultado = mockMvc.perform(como(get(URI.create(BASE + consulta.ruta())).param(campo, valor),
                        consulta.rolDePrueba()))
                .andExpect(status().isBadRequest());
        if ("texto".equals(valor)) {
            resultado.andExpect(jsonPath("$.message").value("El parámetro '" + campo + "' tiene un formato inválido."));
        } else {
            resultado.andExpect(jsonPath("$.message").value(PARAMETROS_INVALIDOS))
                    .andExpect(jsonPath("$.errors." + campo).isArray());
        }
        verifyNoInteractions(incidentService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("consultasPaginadas")
    @DisplayName("Las páginas vacías devuelven 200 con contenido vacío y los metadatos de la consulta")
    void rutasPaginadas_devuelvenContenidoVacioYConservanLosMetadatos(ConsultaPaginada consulta) throws Exception {
        consulta.preparar().configurar(incidentService, 5, 20, true);
        boolean actuaciones = consulta.ruta().startsWith("/actions/");

        mockMvc.perform(como(get(URI.create(BASE + consulta.ruta())).param("page", "5"), consulta.rolDePrueba()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.page").value(5))
                .andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.totalElements").value(actuaciones ? 0 : 2))
                .andExpect(jsonPath("$.data.totalPages").value(actuaciones ? 0 : 1));
    }

    @Test
    @DisplayName("El detalle devuelve el historial y distingue el trabajo del rechazo")
    void consultarDetalle_devuelveElHistorialDeLaIncidencia() throws Exception {
        when(incidentService.getIncidentById(1L, CORREO)).thenReturn(DETALLE);

        mockMvc.perform(como(get(BASE + "/1"), ROLE_INSPECTOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.incidentCode").value(INC))
                .andExpect(jsonPath("$.data.incidentActions.length()").value(2))
                .andExpect(jsonPath("$.data.incidentActions[0].incidentActionCode").value(ACT))
                .andExpect(jsonPath("$.data.incidentActions[0].type").value("WORK_PERFORMED"))
                .andExpect(jsonPath("$.data.incidentActions[1].incidentActionCode").value(REJ))
                .andExpect(jsonPath("$.data.incidentActions[1].type").value("RESOLUTION_REJECTED"));
    }

    @Test
    @DisplayName("La consulta por ID devuelve la entrada de historial solicitada")
    void consultarActuacionPorId_devuelveLaEntradaDelHistorialSolicitada() throws Exception {
        when(incidentService.getIncidentActionById(1L, 5L, CORREO)).thenReturn(RECHAZO);

        mockMvc.perform(como(get(BASE + "/1/actions/5"), ROLE_MAINTENANCE_TECHNICIAN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.incidentActionCode").value(REJ))
                .andExpect(jsonPath("$.data.workPerformed").value(MOTIVO))
                .andExpect(jsonPath("$.data.recordedBy.id").value(21))
                .andExpect(jsonPath("$.data.performedByTechnician").isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("busquedasPorCodigo")
    @DisplayName("El filtro por código devuelve la página solicitada de incidencias o actuaciones")
    void buscarPorCodigo_devuelveLaPaginaDeIncidenciasOActuaciones(ConsultaPaginada consulta) throws Exception {
        consulta.preparar().configurar(incidentService, 1, 1, false);
        boolean actuaciones = consulta.ruta().startsWith("/actions/");

        mockMvc.perform(como(get(URI.create(BASE + consulta.ruta())).param("page", "1").param("size", "1"),
                        consulta.rolDePrueba()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(actuaciones
                        ? "Actuaciones obtenidas correctamente." : "Incidencias obtenidas correctamente."))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.content[0]." + (actuaciones ? "incidentActionCode" : "incidentCode"))
                        .value(actuaciones ? REJ : INC));
    }

    @ParameterizedTest(name = "{0}, código {1}")
    @MethodSource("codigosInvalidos")
    @DisplayName("Las búsquedas rechazan códigos omitidos, en blanco o superiores a diez caracteres")
    void buscarPorCodigo_rechazaElTextoOmitidoVacioEnBlancoOSuperiorADiezCaracteres(
            ConsultaPaginada consulta, String codigo, String mensaje
    ) throws Exception {
        MockHttpServletRequestBuilder peticion = get(BASE + URI.create(consulta.ruta()).getPath());
        if (codigo != null) {
            peticion.param("code", codigo);
        }
        mockMvc.perform(como(peticion, consulta.rolDePrueba()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(PARAMETROS_INVALIDOS))
                .andExpect(jsonPath("$.errors.code[0]").value(mensaje));
        verifyNoInteractions(incidentService);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("consultasPersonales")
    @DisplayName("Cada ruta personal delega con el correo del JWT y el filtro de la ruta")
    void rutasPersonales_deleganConElSujetoDelJwtYElFiltroDeLaRuta(ConsultaPaginada consulta) throws Exception {
        consulta.preparar().configurar(incidentService, 2, 5, false);

        mockMvc.perform(como(get(URI.create(BASE + consulta.ruta())).param("page", "2").param("size", "5"),
                        consulta.rolDePrueba()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(2))
                .andExpect(jsonPath("$.data.size").value(5))
                .andExpect(jsonPath("$.data.content[0].incidentCode").value(INC));
    }

    @ParameterizedTest(name = "{0}, {2}={3}")
    @MethodSource("filtrosInvalidos")
    @DisplayName("Los filtros por estado y gravedad rechazan parámetros omitidos o desconocidos")
    void filtrarPorEstadoOGravedad_rechazaUnParametroOmitidoODesconocido(
            String ruta, Role rol, String campo, String valor
    ) throws Exception {
        MockHttpServletRequestBuilder peticion = get(BASE + ruta);
        if (valor != null) {
            peticion.param(campo, valor);
        }

        ResultActions resultado = mockMvc.perform(como(peticion, rol)).andExpect(status().isBadRequest());
        if (valor == null) {
            resultado.andExpect(jsonPath("$.message").value(PARAMETROS_INVALIDOS))
                    .andExpect(jsonPath("$.errors." + campo + "[0]").value("El parámetro es obligatorio."));
        } else {
            resultado.andExpect(jsonPath("$.message").value("El parámetro '" + campo + "' tiene un formato inválido."));
        }
        verifyNoInteractions(incidentService);
    }

    @ParameterizedTest(name = "ID {0}")
    @ValueSource(strings = {"0", "-1", "texto"})
    @DisplayName("Las rutas con ID rechazan valores no positivos o no numéricos")
    void rutasPorId_rechazanIdsNoPositivosONoNumericos(String id) throws Exception {
        for (String ruta : List.of("/" + id, "/" + id + "/actions/5", "/1/actions/" + id,
                "/by-technician/" + id, "/by-reporter/" + id)) {
            mockMvc.perform(como(get(BASE + ruta), ROLE_ADMINISTRATOR)).andExpect(status().isBadRequest());
        }
        for (Gestion gestion : casosGestion().toList()) {
            mockMvc.perform(como(peticion(HttpMethod.PUT, "/" + id + gestion.sufijo(), gestion.cuerpo()), gestion.rol()))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(como(peticion(HttpMethod.POST, "/" + id + "/actions", TRABAJO), ROLE_MAINTENANCE_TECHNICIAN))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(incidentService);
    }

    @Test
    @DisplayName("Registrar trabajo devuelve 201 y la ubicación del detalle de la actuación")
    void registrarActuacion_devuelveLaActuacionCreadaYSuUbicacion() throws Exception {
        when(incidentService.recordWorkPerformed(1L, TRABAJO, CORREO)).thenReturn(ACTUACION);

        mockMvc.perform(como(peticion(HttpMethod.POST, "/1/actions", TRABAJO), ROLE_MAINTENANCE_TECHNICIAN))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/incidents/1/actions/4"))
                .andExpect(jsonPath("$.message").value("Actuación registrada correctamente."))
                .andExpect(jsonPath("$.data.incidentActionCode").value(ACT))
                .andExpect(jsonPath("$.data.type").value("WORK_PERFORMED"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosGestion")
    @DisplayName("Las operaciones de gestión devuelven la incidencia actualizada")
    void rutasDeGestion_devuelvenLaIncidenciaActualizada(Gestion gestion) throws Exception {
        gestion.preparar().accept(incidentService);

        mockMvc.perform(como(peticion(HttpMethod.PUT, "/1" + gestion.sufijo(), gestion.cuerpo()), gestion.rol()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(gestion.mensaje()))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.status.code").value(gestion.estado().name()));
    }

    @ParameterizedTest(name = "{0}, acceso {1}")
    @MethodSource("casosDePermisos")
    @DisplayName("Las rutas comprueban el JWT y los permisos de cada rol")
    void rutasDeIncidencias_aplicanLosPermisosDeCadaRol(Ruta ruta, Acceso acceso) throws Exception {
        MockHttpServletRequestBuilder peticion = peticion(ruta.metodo(), ruta.ruta(), ruta.cuerpo());
        if (acceso == Acceso.SIN_JWT || acceso == Acceso.JWT_INVALIDO) {
            if (acceso == Acceso.JWT_INVALIDO) {
                when(jwtDecoder.decode("jwt-invalido")).thenThrow(new BadJwtException("Token de prueba inválido"));
                peticion.header(HttpHeaders.AUTHORIZATION, "Bearer jwt-invalido");
            }
            mockMvc.perform(peticion).andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(JWT_INVALIDO));
            verifyNoInteractions(incidentService);
        } else if (ruta.roles().contains(acceso.rol)) {
            ruta.preparar().accept(incidentService);
            mockMvc.perform(como(peticion, acceso.rol)).andExpect(status().is(ruta.exito()));
        } else {
            mockMvc.perform(como(peticion, acceso.rol)).andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.message").value(ACCESO_DENEGADO));
            verifyNoInteractions(incidentService);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("casosDeError")
    @DisplayName("La API devuelve el estado y el cuerpo de error esperados")
    void rutasDeIncidencias_devuelvenElEstadoYElCuerpoDeErrorEsperados(
            String caso, MockHttpServletRequestBuilder peticion, Role rol, Consumer<IncidentService> preparar,
            int estado, String mensaje, String campo
    ) throws Exception {
        preparar.accept(incidentService);

        ResultActions resultado = mockMvc.perform(como(peticion, rol))
                .andExpect(status().is(estado))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(mensaje))
                .andExpect(jsonPath("$.timestamp").exists());
        if (campo == null) {
            resultado.andExpect(jsonPath("$.errors").isEmpty());
        } else {
            resultado.andExpect(jsonPath("$.errors." + campo).isArray());
            verifyNoInteractions(incidentService);
        }
    }

    private static Stream<ConsultaPaginada> consultasPaginadas() {
        return Stream.concat(Stream.of(
                consulta("", ROLE_ADMINISTRATOR, (s, p, t, v) -> when(s.getAllIncidents(p, t))
                        .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/by-code?code=inc000", ROLE_ADMINISTRATOR, (s, p, t, v) -> when(s.getIncidentsByCode(p, t, "inc000"))
                        .thenReturn(pagina(p, t, INCIDENCIA, v))),
                new ConsultaPaginada("/actions/by-code?code=rej", todosLosRoles(),
                        (s, p, t, v) -> when(s.getIncidentActionsByCode(p, t, "rej", CORREO))
                                .thenReturn(v ? new PageResponse<>(List.of(), p, t, 0, 0) : pagina(p, t, RECHAZO, false))),
                consulta("/by-technician/31", ROLE_ADMINISTRATOR, (s, p, t, v) -> when(s.getIncidentsByAssignedTechnicianId(p, t, 31L))
                        .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/by-reporter/21", ROLE_ADMINISTRATOR, (s, p, t, v) -> when(s.getIncidentsByReportedByInspectorId(p, t, 21L))
                        .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/by-status?status=IN_PROGRESS", ROLE_ADMINISTRATOR,
                        (s, p, t, v) -> when(s.getIncidentsByStatus(p, t, IncidentStatus.IN_PROGRESS))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/by-severity?severity=HIGH", ROLE_ADMINISTRATOR,
                        (s, p, t, v) -> when(s.getIncidentsBySeverity(p, t, IncidentSeverity.HIGH))
                                .thenReturn(pagina(p, t, INCIDENCIA, v)))
        ), consultasPersonales());
    }

    private static Stream<ConsultaPaginada> consultasPersonales() {
        return Stream.of(
                consulta("/me", ROLE_MAINTENANCE_TECHNICIAN,
                        (s, p, t, v) -> when(s.getIncidentsByAssignedTechnicianEmail(p, t, CORREO, null))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/me/by-code?code=inc000", ROLE_MAINTENANCE_TECHNICIAN,
                        (s, p, t, v) -> when(s.getIncidentsByAssignedTechnicianEmail(p, t, CORREO, "inc000"))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/me/by-status?status=IN_PROGRESS", ROLE_MAINTENANCE_TECHNICIAN,
                        (s, p, t, v) -> when(s.getAssignedIncidentsByStatus(p, t, CORREO, IncidentStatus.IN_PROGRESS))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/me/by-severity?severity=HIGH", ROLE_MAINTENANCE_TECHNICIAN,
                        (s, p, t, v) -> when(s.getAssignedIncidentsBySeverity(p, t, CORREO, IncidentSeverity.HIGH))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/reported-by-me", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getIncidentsByReportedByInspectorEmail(p, t, CORREO, null))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/reported-by-me/by-code?code=inc000", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getIncidentsByReportedByInspectorEmail(p, t, CORREO, "inc000"))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/reported-by-me/by-status?status=IN_PROGRESS", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getReportedIncidentsByStatus(p, t, CORREO, IncidentStatus.IN_PROGRESS))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/reported-by-me/by-severity?severity=HIGH", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getReportedIncidentsBySeverity(p, t, CORREO, IncidentSeverity.HIGH))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/managed-by-me", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getIncidentsByResponsibleInspectorEmail(p, t, CORREO))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/managed-by-me/by-code?code=inc000", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getManagedIncidentsByCode(p, t, CORREO, "inc000"))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/managed-by-me/by-status?status=IN_PROGRESS", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getManagedIncidentsByStatus(p, t, CORREO, IncidentStatus.IN_PROGRESS))
                                .thenReturn(pagina(p, t, INCIDENCIA, v))),
                consulta("/managed-by-me/by-severity?severity=HIGH", ROLE_INSPECTOR,
                        (s, p, t, v) -> when(s.getManagedIncidentsBySeverity(p, t, CORREO, IncidentSeverity.HIGH))
                                .thenReturn(pagina(p, t, INCIDENCIA, v)))
        );
    }

    private static Stream<Arguments> tamanosPorRuta() {
        return consultasPaginadas().flatMap(consulta -> Stream.of(
                arguments(consulta, null), arguments(consulta, 1), arguments(consulta, 100)
        ));
    }

    private static Stream<Arguments> paginacionesInvalidas() {
        return consultasPaginadas().flatMap(consulta -> Stream.of(
                arguments(consulta, "page", "-1"), arguments(consulta, "page", "texto"),
                arguments(consulta, "size", "0"), arguments(consulta, "size", "101"), arguments(consulta, "size", "texto")
        ));
    }

    private static Stream<ConsultaPaginada> busquedasPorCodigo() {
        return consultasPaginadas().filter(consulta -> consulta.ruta().contains("?code="));
    }

    private static Stream<Arguments> codigosInvalidos() {
        return busquedasPorCodigo().flatMap(consulta -> Stream.of(
                arguments(consulta, null, "El parámetro es obligatorio."),
                arguments(consulta, "", "El texto de búsqueda del código funcional es obligatorio."),
                arguments(consulta, "   ", "El texto de búsqueda del código funcional es obligatorio."),
                arguments(consulta, "INC12345678", "El texto de búsqueda del código funcional no puede superar los 10 caracteres.")
        ));
    }

    private static Stream<Arguments> filtrosInvalidos() {
        return consultasPaginadas().filter(consulta -> consulta.ruta().contains("?status=") || consulta.ruta().contains("?severity="))
                .flatMap(consulta -> {
                    URI uri = URI.create(consulta.ruta());
                    String campo = uri.getPath().endsWith("/by-status") ? "status" : "severity";
                    return Stream.of(arguments(uri.getPath(), consulta.rolDePrueba(), campo, null),
                            arguments(uri.getPath(), consulta.rolDePrueba(), campo, "DESCONOCIDO"));
                });
    }

    private static Stream<Gestion> casosGestion() {
        return Stream.of(
                new Gestion("/assignment", ROLE_INSPECTOR, ASIGNACION, IncidentStatus.ASSIGNED,
                        "Técnico de mantenimiento asignado correctamente.",
                        s -> when(s.assignMaintenanceTechnicianToIncident(1L, ASIGNACION, CORREO))
                                .thenReturn(incidencia(IncidentStatus.ASSIGNED))),
                new Gestion("/responsible-inspector", ROLE_ADMINISTRATOR, TRASPASO, IncidentStatus.OPEN,
                        "Inspector responsable actualizado correctamente.",
                        s -> when(s.reassignResponsibleInspector(1L, 21L, CORREO)).thenReturn(incidencia(IncidentStatus.OPEN))),
                new Gestion("/start", ROLE_MAINTENANCE_TECHNICIAN, null, IncidentStatus.IN_PROGRESS,
                        "Incidencia iniciada correctamente.", s -> when(s.startIncident(1L, CORREO)).thenReturn(INCIDENCIA)),
                new Gestion("/resolve", ROLE_MAINTENANCE_TECHNICIAN, null, IncidentStatus.RESOLVED,
                        "Incidencia resuelta correctamente.",
                        s -> when(s.resolveIncident(1L, CORREO)).thenReturn(incidencia(IncidentStatus.RESOLVED))),
                new Gestion("/reject-resolution", ROLE_INSPECTOR, SOLICITUD_RECHAZO, IncidentStatus.IN_PROGRESS,
                        "Resolución rechazada correctamente.",
                        s -> when(s.rejectIncidentResolution(1L, MOTIVO, CORREO)).thenReturn(INCIDENCIA)),
                new Gestion("/close", ROLE_INSPECTOR, null, IncidentStatus.CLOSED,
                        "Incidencia cerrada correctamente.",
                        s -> when(s.closeIncident(1L, CORREO)).thenReturn(incidencia(IncidentStatus.CLOSED)))
        );
    }

    private static Stream<Arguments> casosDePermisos() {
        Stream<Ruta> paginas = consultasPaginadas().map(consulta -> new Ruta(
                HttpMethod.GET, consulta.ruta(), consulta.roles(), null, 200,
                s -> consulta.preparar().configurar(s, 0, 20, false)
        ));
        Stream<Ruta> detalleCatalogosYRegistro = Stream.of(
                lectura("/statuses", s -> when(s.getAllStatuses()).thenReturn(List.of(EN_PROGRESO))),
                lectura("/severities", s -> when(s.getAllSeverities()).thenReturn(List.of(GRAVEDAD))),
                lectura("/1", s -> when(s.getIncidentById(1L, CORREO)).thenReturn(DETALLE)),
                lectura("/1/actions/5", s -> when(s.getIncidentActionById(1L, 5L, CORREO)).thenReturn(RECHAZO)),
                new Ruta(HttpMethod.POST, "/1/actions", Set.of(ROLE_MAINTENANCE_TECHNICIAN), TRABAJO, 201,
                        s -> when(s.recordWorkPerformed(1L, TRABAJO, CORREO)).thenReturn(ACTUACION))
        );
        Stream<Ruta> gestion = casosGestion().map(caso -> new Ruta(
                HttpMethod.PUT, "/1" + caso.sufijo(), Set.of(caso.rol()), caso.cuerpo(), 200, caso.preparar()
        ));
        return Stream.of(paginas, detalleCatalogosYRegistro, gestion).flatMap(rutas -> rutas)
                .flatMap(ruta -> Arrays.stream(Acceso.values()).map(acceso -> arguments(ruta, acceso)));
    }

    private static Stream<Arguments> casosDeError() {
        String actuacionRequerida = "Debe registrarse al menos una actuación antes de resolver la incidencia.";
        String tecnicoInvalido = "El usuario indicado no tiene el rol de técnico de mantenimiento.";
        String lecturaDenegada = "El usuario autenticado no puede consultar esta incidencia.";
        String tecnicoAjeno = "La incidencia no está asignada al técnico de mantenimiento autenticado.";
        String incidenciaInexistente = "No existe una incidencia con el ID 99.";
        String actuacionInexistente = "No existe una actuación con el ID 99 en la incidencia con el ID 1.";
        String cuentaInexistente = "Usuario autenticado no encontrado.";
        String estadoIncompatible = "Solo se puede cerrar una incidencia resuelta.";

        return Stream.of(
                cuerpoInvalido("Asignación sin técnico", put(BASE + "/1/assignment"), ROLE_INSPECTOR, "{}", "maintenanceTechnicianId"),
                cuerpoInvalido("Traspaso con ID cero", put(BASE + "/1/responsible-inspector"), ROLE_ADMINISTRATOR,
                        """
                        {"inspectorId":0}
                        """, "inspectorId"),
                cuerpoInvalido("Actuación sin trabajo", post(BASE + "/1/actions"), ROLE_MAINTENANCE_TECHNICIAN, "{}", "workPerformed"),
                cuerpoInvalido("Rechazo con motivo en blanco", put(BASE + "/1/reject-resolution"), ROLE_INSPECTOR,
                        """
                        {"reason":"   "}
                        """, "reason"),
                errorDeServicio("Falta una actuación de trabajo", put(BASE + "/1/resolve"), ROLE_MAINTENANCE_TECHNICIAN,
                        400, actuacionRequerida, s -> when(s.resolveIncident(1L, CORREO))
                                .thenThrow(new IncidentActionRequiredException(actuacionRequerida))),
                errorDeServicio("El destinatario no es técnico", json(put(BASE + "/1/assignment"), """
                        {"maintenanceTechnicianId":31}
                        """), ROLE_INSPECTOR, 400, tecnicoInvalido, s -> when(s.assignMaintenanceTechnicianToIncident(1L, ASIGNACION, CORREO))
                                .thenThrow(new UserIsNotMaintenanceTechnicianException(tecnicoInvalido))),
                errorDeServicio("Detalle de una incidencia ajena", get(BASE + "/1"), ROLE_INSPECTOR,
                        403, lecturaDenegada, s -> when(s.getIncidentById(1L, CORREO))
                                .thenThrow(new IncidentAccessDeniedException(lecturaDenegada))),
                errorDeServicio("Técnico no asignado", put(BASE + "/1/start"), ROLE_MAINTENANCE_TECHNICIAN,
                        403, tecnicoAjeno, s -> when(s.startIncident(1L, CORREO))
                                .thenThrow(new MaintenanceTechnicianNotAssignedToIncidentException(tecnicoAjeno))),
                errorDeServicio("Incidencia inexistente", get(BASE + "/99"), ROLE_ADMINISTRATOR,
                        404, incidenciaInexistente, s -> when(s.getIncidentById(99L, CORREO))
                                .thenThrow(new IncidentNotFoundException(incidenciaInexistente))),
                errorDeServicio("Actuación inexistente en la incidencia", get(BASE + "/1/actions/99"), ROLE_ADMINISTRATOR,
                        404, actuacionInexistente, s -> when(s.getIncidentActionById(1L, 99L, CORREO))
                                .thenThrow(new IncidentActionNotFoundException(actuacionInexistente))),
                errorDeServicio("Cuenta autenticada inexistente", get(BASE + "/actions/by-code").param("code", "rej"), ROLE_INSPECTOR,
                        404, cuentaInexistente, s -> when(s.getIncidentActionsByCode(0, 20, "rej", CORREO))
                                .thenThrow(new UserNotFoundException(cuentaInexistente))),
                errorDeServicio("Cierre en un estado incompatible", put(BASE + "/1/close"), ROLE_INSPECTOR,
                        409, estadoIncompatible, s -> when(s.closeIncident(1L, CORREO))
                                .thenThrow(new InvalidIncidentStatusTransitionException(estadoIncompatible)))
        );
    }

    private static Arguments cuerpoInvalido(String caso, MockHttpServletRequestBuilder peticion, Role rol, String cuerpo, String campo) {
        return arguments(caso, json(peticion, cuerpo), rol, (Consumer<IncidentService>) s -> {}, 400, PARAMETROS_INVALIDOS, campo);
    }

    private static Arguments errorDeServicio(
            String caso, MockHttpServletRequestBuilder peticion, Role rol, int estado, String mensaje,
            Consumer<IncidentService> preparar
    ) {
        return arguments(caso, peticion, rol, preparar, estado, mensaje, null);
    }

    private MockHttpServletRequestBuilder peticion(HttpMethod metodo, String ruta, Object cuerpo) {
        MockHttpServletRequestBuilder peticion = request(metodo, URI.create(BASE + ruta));
        return cuerpo == null ? peticion : json(peticion, objectMapper.writeValueAsString(cuerpo));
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

    private static <T> PageResponse<T> pagina(int page, int size, T dato, boolean vacia) {
        return vacia ? new PageResponse<>(List.of(), page, size, 2, 1)
                : new PageResponse<>(List.of(dato), page, size, (long) page * size + 1, page + 1);
    }

    private static IncidentResponse incidencia(IncidentStatus estado) {
        return new IncidentResponse(1L, INC, null, DESCRIPCION, GRAVEDAD, IncidentStatusMapper.toResponse(estado),
                INSPECTOR, INSPECTOR, TECNICO, FECHA, FECHA, null, null, null, null, FECHA, FECHA);
    }

    private static ConsultaPaginada consulta(String ruta, Role rol, PrepararPagina preparar) {
        return new ConsultaPaginada(ruta, Set.of(rol), preparar);
    }

    private static Ruta lectura(String ruta, Consumer<IncidentService> preparar) {
        return new Ruta(HttpMethod.GET, ruta, todosLosRoles(), null, 200, preparar);
    }

    private static Set<Role> todosLosRoles() {
        return Set.of(ROLE_ADMINISTRATOR, ROLE_INSPECTOR, ROLE_MAINTENANCE_TECHNICIAN);
    }

    @FunctionalInterface
    private interface PrepararPagina {
        void configurar(IncidentService servicio, int page, int size, boolean vacia);
    }

    private record ConsultaPaginada(String ruta, Set<Role> roles, PrepararPagina preparar) {
        Role rolDePrueba() {
            return roles.contains(ROLE_ADMINISTRATOR) ? ROLE_ADMINISTRATOR : roles.iterator().next();
        }

        @Override
        public String toString() {
            return BASE + ruta;
        }
    }

    private record Gestion(String sufijo, Role rol, Object cuerpo, IncidentStatus estado, String mensaje,
                           Consumer<IncidentService> preparar) {
        @Override
        public String toString() {
            return sufijo;
        }
    }

    private record Ruta(HttpMethod metodo, String ruta, Set<Role> roles, Object cuerpo, int exito,
                        Consumer<IncidentService> preparar) {
        @Override
        public String toString() {
            return metodo + " " + BASE + ruta;
        }
    }

    private enum Acceso {
        SIN_JWT(null),
        JWT_INVALIDO(null),
        ADMINISTRADOR(ROLE_ADMINISTRATOR),
        INSPECTOR(ROLE_INSPECTOR),
        TECNICO(ROLE_MAINTENANCE_TECHNICIAN);

        private final Role rol;

        Acceso(Role rol) {
            this.rol = rol;
        }
    }
}
