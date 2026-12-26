package eus.birtlh.g3.dashboard.controller;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import eus.birtlh.g3.config.SecurityConfig;
import eus.birtlh.g3.dashboard.DashboardService;
import eus.birtlh.g3.dashboard.dto.incident.IncidentClosureTimeResponse;
import eus.birtlh.g3.dashboard.dto.incident.MachineIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.incident.MachineIncidentCountResponse;
import eus.birtlh.g3.dashboard.dto.incident.MonthlyClosedIncidentsResponse;
import eus.birtlh.g3.dashboard.dto.incident.WeeklyIncidentActivityResponse;
import eus.birtlh.g3.dashboard.dto.preventive.MonthlyCompletedPreventivesResponse;
import eus.birtlh.g3.dashboard.dto.preventive.MonthlyPreventiveComplianceResponse;
import eus.birtlh.g3.dashboard.dto.preventive.PreventiveGenerationForecastItemResponse;
import eus.birtlh.g3.dashboard.dto.preventive.PreventiveGenerationForecastResponse;
import eus.birtlh.g3.dashboard.dto.preventive.WeeklyPreventiveActivityResponse;
import eus.birtlh.g3.dashboard.dto.summary.AdminDashboardResponse;
import eus.birtlh.g3.dashboard.dto.summary.IncidentsBySeverityResponse;
import eus.birtlh.g3.dashboard.dto.summary.IncidentsByStatusResponse;
import eus.birtlh.g3.dashboard.dto.summary.InspectorPreventiveWorkloadResponse;
import eus.birtlh.g3.dashboard.dto.summary.PreventivesByStatusResponse;
import eus.birtlh.g3.dashboard.dto.summary.TechnicianIncidentWorkloadResponse;
import eus.birtlh.g3.dashboard.dto.work.InspectorWorkResponse;
import eus.birtlh.g3.dashboard.dto.work.MyWorkResponse;
import eus.birtlh.g3.dashboard.dto.work.TechnicianWorkResponse;
import eus.birtlh.g3.dashboard.exception.InvalidDashboardDateRangeException;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(DashboardController.class)
@Import({SecurityConfig.class, JwtRolesConverter.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class DashboardControllerTest {

    private static final String BASE = "/api/dashboard";
    private static final String MI_TRABAJO = BASE + "/me";
    private static final String ADMIN = BASE + "/admin";
    private static final String CUMPLIMIENTO = ADMIN + "/preventives/compliance-by-month";
    private static final String CORREO = "ane@example.com";
    private static final LocalDate DESDE = LocalDate.of(2026, 12, 14);
    private static final LocalDate HASTA = LocalDate.of(2026, 12, 18);
    private static final String ERROR_AUTENTICACION = "No se ha proporcionado un token de acceso válido.";
    private static final String ERROR_PERMISOS = "No tienes permisos para acceder a este recurso.";

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private DashboardService servicio;
    @MockitoBean
    private JwtDecoder jwtDecoder;
    @MockitoBean
    private UserSecurityDetailsService userSecurityDetailsService;

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN"})
    @DisplayName("Mi trabajo devuelve el bloque del rol y usa el correo del JWT")
    void consultarMiTrabajo_devuelveElBloqueDelRolYUsaElCorreoDelJwt(Role rol) throws Exception {
        MyWorkResponse respuesta;
        if (rol == ROLE_INSPECTOR) {
            respuesta = new MyWorkResponse(new InspectorWorkResponse(2, 3, 1, 4, 5), null);
        } else {
            respuesta = new MyWorkResponse(null, new TechnicianWorkResponse(4, 2, 1));
        }
        when(servicio.getMyWork(CORREO, rol)).thenReturn(respuesta);

        ResultActions resultado = mockMvc.perform(como(get(MI_TRABAJO), rol))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").exists());

        if (rol == ROLE_INSPECTOR) {
            resultado.andExpect(jsonPath("$.data.inspector.assignedPreventives").value(2))
                    .andExpect(jsonPath("$.data.inspector.inProgressPreventives").value(3))
                    .andExpect(jsonPath("$.data.inspector.overduePreventives").value(1))
                    .andExpect(jsonPath("$.data.inspector.incidentsAwaitingTechnician").value(4))
                    .andExpect(jsonPath("$.data.inspector.incidentsAwaitingReview").value(5))
                    .andExpect(jsonPath("$.data.technician").value(nullValue()));
        } else {
            resultado.andExpect(jsonPath("$.data.technician.assignedIncidents").value(4))
                    .andExpect(jsonPath("$.data.technician.inProgressIncidents").value(2))
                    .andExpect(jsonPath("$.data.technician.incidentsAwaitingActionAfterRejection").value(1))
                    .andExpect(jsonPath("$.data.inspector").value(nullValue()));
        }
        verify(servicio).getMyWork(CORREO, rol);
    }

    @ParameterizedTest
    @EnumSource(value = Acceso.class, names = {"SIN_JWT", "JWT_INVALIDO", "ADMINISTRADOR"})
    @DisplayName("Mi trabajo rechaza los JWT ausentes o inválidos y al administrador")
    void consultarMiTrabajo_rechazaPeticionesSinJwtOConRolAdministrador(Acceso acceso) throws Exception {
        comprobarAccesoRechazado(MI_TRABAJO, acceso);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("consultasAdministrativas")
    @DisplayName("Cada indicador administrativo devuelve su contrato JSON")
    void consultarIndicadoresAdministrativos_devuelveElContratoJsonDeCadaRuta(ConsultaAdministrativa consulta)
            throws Exception {
        when(consulta.llamada().apply(servicio)).thenReturn(consulta.respuesta());

        mockMvc.perform(como(get(consulta.ruta()), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json(consulta.jsonEsperado()))
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.timestamp").exists());

        consulta.llamada().apply(verify(servicio));
    }

    @ParameterizedTest(name = "{0} · {1}")
    @MethodSource("accesosAdministrativosRechazados")
    @DisplayName("Los indicadores administrativos exigen JWT válido y rol de administrador")
    void consultarIndicadoresAdministrativos_exigeJwtYRolAdministrador(String ruta, Acceso acceso) throws Exception {
        comprobarAccesoRechazado(ruta, acceso);
    }

    @ParameterizedTest(name = "{0}, con fechas: {1}")
    @MethodSource("consultasConRango")
    @DisplayName("Los indicadores de actividad delegan las fechas ausentes o un rango ISO válido")
    void consultarActividad_delegaFechasAusentesOUnRangoIsoValido(ConsultaActividad consulta, boolean conFechas)
            throws Exception {
        LocalDate desde = null;
        LocalDate hasta = null;
        MockHttpServletRequestBuilder peticion = get(consulta.ruta());
        if (conFechas) {
            desde = DESDE;
            hasta = HASTA;
            peticion.param("from", desde.toString()).param("to", hasta.toString());
        }
        when(consulta.consultar(servicio, desde, hasta)).thenReturn(consulta.respuesta());

        mockMvc.perform(como(peticion, ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.from").value(DESDE.toString()))
                .andExpect(jsonPath("$.data.to").value(HASTA.toString()));

        consulta.consultar(verify(servicio), desde, hasta);
    }

    @ParameterizedTest(name = "{0}, parámetro {1}")
    @MethodSource("fechasIlegibles")
    @DisplayName("Una fecha ilegible devuelve 400 antes de invocar el servicio")
    void consultarActividad_rechazaFechasConFormatoInvalido(ConsultaActividad consulta, String parametro)
            throws Exception {
        mockMvc.perform(como(get(consulta.ruta()).param(parametro, "fecha-invalida"), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro '" + parametro + "' tiene un formato inválido."));
        verifyNoInteractions(servicio);
    }

    @ParameterizedTest(name = "{0}, desde {1}, hasta {2}")
    @MethodSource("rangosRechazados")
    @DisplayName("Un rango inválido devuelve 400 con el motivo indicado por el servicio")
    void consultarActividad_conRangoInvalidoDevuelve400ConElMotivo(
            ConsultaActividad consulta, LocalDate desde, LocalDate hasta, String mensaje
    ) throws Exception {
        when(consulta.consultar(servicio, desde, hasta)).thenThrow(new InvalidDashboardDateRangeException(mensaje));
        MockHttpServletRequestBuilder peticion = get(consulta.ruta()).param("from", desde.toString());
        if (hasta != null) {
            peticion.param("to", hasta.toString());
        }

        mockMvc.perform(como(peticion, ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(mensaje));
        consulta.consultar(verify(servicio), desde, hasta);
    }

    @ParameterizedTest
    @CsvSource(value = {"null,null", "11,null", "null,22", "11,22"}, nullValues = "null")
    @DisplayName("Cumplimiento admite los filtros ausentes y los ID positivos por separado o juntos")
    void consultarCumplimiento_delegaFiltrosAusentesOIdsPositivos(Long maquinaId, Long planId) throws Exception {
        when(servicio.getMonthlyPreventiveCompliance(maquinaId, planId)).thenReturn(cumplimiento());
        MockHttpServletRequestBuilder peticion = get(CUMPLIMIENTO);
        if (maquinaId != null) {
            peticion.param("machineId", maquinaId.toString());
        }
        if (planId != null) {
            peticion.param("preventivePlanId", planId.toString());
        }

        mockMvc.perform(como(peticion, ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].onTimePercentage").value(75.0));
        verify(servicio).getMonthlyPreventiveCompliance(maquinaId, planId);
    }

    @ParameterizedTest(name = "{0} = {1}")
    @CsvSource({
            "machineId,no-numerico", "machineId,0", "machineId,-1",
            "preventivePlanId,no-numerico", "preventivePlanId,0", "preventivePlanId,-1"
    })
    @DisplayName("Cumplimiento devuelve 400 para un ID no numérico, cero o negativo")
    void consultarCumplimiento_rechazaIdsNoNumericosCeroONegativos(String parametro, String valor) throws Exception {
        ResultActions resultado = mockMvc.perform(como(get(CUMPLIMIENTO).param(parametro, valor), ROLE_ADMINISTRATOR))
                .andExpect(status().isBadRequest());
        if ("no-numerico".equals(valor)) {
            resultado.andExpect(jsonPath("$.message").value("El parámetro '" + parametro + "' tiene un formato inválido."));
        } else {
            resultado.andExpect(jsonPath("$.errors." + parametro + "[0]").value("El ID debe ser mayor que cero."));
        }
        verifyNoInteractions(servicio);
    }

    private void comprobarAccesoRechazado(String ruta, Acceso acceso) throws Exception {
        MockHttpServletRequestBuilder peticion = get(ruta);
        if (acceso == Acceso.JWT_INVALIDO) {
            when(jwtDecoder.decode("jwt-invalido")).thenThrow(new BadJwtException("Token inválido"));
            peticion.header(HttpHeaders.AUTHORIZATION, "Bearer jwt-invalido");
        }
        if (acceso.rol != null) {
            peticion = como(peticion, acceso.rol);
        }

        mockMvc.perform(peticion)
                .andExpect(status().is(acceso.estado))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value(acceso.mensaje))
                .andExpect(jsonPath("$.errors").isEmpty());
        verifyNoInteractions(servicio);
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

    private static Stream<ConsultaAdministrativa> consultasAdministrativas() {
        var resumen = new AdminDashboardResponse(
                1, 2, 3, 7,
                new PreventivesByStatusResponse(1, 2, 3, 4),
                new IncidentsByStatusResponse(1, 2, 3, 4, 5),
                new IncidentsBySeverityResponse(1, 2, 3, 4),
                List.of(new InspectorPreventiveWorkloadResponse(11, "Ane", "García", 2, 1)),
                List.of(new TechnicianIncidentWorkloadResponse(22, "Iker", "López", 3, 1))
        );
        var prevision = new PreventiveGenerationForecastResponse(
                DESDE, DESDE.plusDays(6),
                List.of(new PreventiveGenerationForecastItemResponse(1, "Bomba", "Revisión", HASTA, DESDE)),
                List.of()
        );

        return Stream.concat(
                Stream.of(
                        new ConsultaAdministrativa(ADMIN, DashboardService::getAdminDashboard, resumen, """
                                {"data":{
                                  "unassignedPreventives":1,"overduePreventives":2,
                                  "unassignedIncidents":3,"severeIncidentsPendingClosure":7,
                                  "preventivesByStatus":{"pending":1,"assigned":2,"inProgress":3,"completed":4},
                                  "incidentsByStatus":{"open":1,"assigned":2,"inProgress":3,"resolved":4,"closed":5},
                                  "incidentsBySeverity":{"low":1,"medium":2,"high":3,"critical":4},
                                  "inspectorPreventiveWorkload":[
                                    {"inspectorId":11,"name":"Ane","lastName":"García","assignedCount":2,"inProgressCount":1}
                                  ],
                                  "technicianIncidentWorkload":[
                                    {"technicianId":22,"name":"Iker","lastName":"López","assignedCount":3,"inProgressCount":1}
                                  ]
                                }}
                                """),
                        new ConsultaAdministrativa(ADMIN + "/incidents/closed-by-month",
                                DashboardService::getMonthlyClosedIncidents,
                                List.of(new MonthlyClosedIncidentsResponse("2026-12", 3)),
                                """
                                {"data":[{"month":"2026-12","closedCount":3}]}
                                """),
                        new ConsultaAdministrativa(ADMIN + "/preventives/generation-forecast",
                                DashboardService::getPreventiveGenerationForecast, prevision,
                                """
                                {"data":{"from":"2026-12-14","to":"2026-12-20","eligibleNow":[
                                  {"assignmentId":1,"machineName":"Bomba","planName":"Revisión",
                                   "dueDate":"2026-12-18","eligibleFrom":"2026-12-14"}
                                ],"upcoming":[]}}
                                """),
                        new ConsultaAdministrativa(ADMIN + "/preventives/completed-by-month",
                                DashboardService::getMonthlyCompletedPreventives,
                                List.of(new MonthlyCompletedPreventivesResponse("2026-12", 4)),
                                """
                                {"data":[{"month":"2026-12","completedCount":4}]}
                                """),
                        new ConsultaAdministrativa(CUMPLIMIENTO,
                                servicio -> servicio.getMonthlyPreventiveCompliance(null, null), cumplimiento(),
                                """
                                {"data":[{"month":"2026-11","dueCount":4,"completedOnTimeCount":3,
                                          "completedLateCount":1,"overdueIncompleteCount":0,"onTimePercentage":75}]}
                                """)
                ),
                Stream.of(ConsultaActividad.values()).map(consulta -> new ConsultaAdministrativa(
                        consulta.ruta(), servicio -> consulta.consultar(servicio, null, null),
                        consulta.respuesta(), consulta.jsonEsperado
                ))
        );
    }

    private static List<MonthlyPreventiveComplianceResponse> cumplimiento() {
        return List.of(new MonthlyPreventiveComplianceResponse("2026-11", 4, 3, 1, 0, new BigDecimal("75.00")));
    }

    private static Stream<Arguments> accesosAdministrativosRechazados() {
        return consultasAdministrativas().flatMap(consulta -> Stream.of(
                arguments(consulta.ruta(), Acceso.SIN_JWT),
                arguments(consulta.ruta(), Acceso.JWT_INVALIDO),
                arguments(consulta.ruta(), Acceso.INSPECTOR),
                arguments(consulta.ruta(), Acceso.TECNICO)
        ));
    }

    private static Stream<Arguments> consultasConRango() {
        return Stream.of(ConsultaActividad.values()).flatMap(consulta -> Stream.of(
                arguments(consulta, false), arguments(consulta, true)
        ));
    }

    private static Stream<Arguments> fechasIlegibles() {
        return Stream.of(ConsultaActividad.values()).flatMap(consulta -> Stream.of(
                arguments(consulta, "from"), arguments(consulta, "to")
        ));
    }

    private static Stream<Arguments> rangosRechazados() {
        return Stream.of(ConsultaActividad.values()).flatMap(consulta -> Stream.of(
                arguments(consulta, DESDE, null, "Indica las dos fechas del periodo: from y to."),
                arguments(consulta, HASTA, DESDE, "La fecha inicial debe ser anterior o igual a la fecha final.")
        ));
    }

    private record ConsultaAdministrativa(
            String ruta, Function<DashboardService, Object> llamada, Object respuesta, String jsonEsperado
    ) {
        @Override
        public String toString() {
            return ruta;
        }
    }

    private enum Acceso {
        SIN_JWT(null, 401, ERROR_AUTENTICACION),
        JWT_INVALIDO(null, 401, ERROR_AUTENTICACION),
        ADMINISTRADOR(ROLE_ADMINISTRATOR, 403, ERROR_PERMISOS),
        INSPECTOR(ROLE_INSPECTOR, 403, ERROR_PERMISOS),
        TECNICO(ROLE_MAINTENANCE_TECHNICIAN, 403, ERROR_PERMISOS);

        private final Role rol;
        private final int estado;
        private final String mensaje;

        Acceso(Role rol, int estado, String mensaje) {
            this.rol = rol;
            this.estado = estado;
            this.mensaje = mensaje;
        }
    }

    private enum ConsultaActividad {
        INCIDENCIAS("/incidents/weekly-activity", DashboardService::getWeeklyIncidentActivity,
                new WeeklyIncidentActivityResponse(DESDE, HASTA, 7, 5), """
                {"data":{"from":"2026-12-14","to":"2026-12-18","reportedCount":7,"closedCount":5}}
                """),
        CIERRE("/incidents/closure-time", DashboardService::getIncidentClosureTime,
                new IncidentClosureTimeResponse(DESDE, HASTA, 4, new BigDecimal("60.50")), """
                {"data":{"from":"2026-12-14","to":"2026-12-18","closedCount":4,"medianMinutes":60.50}}
                """),
        MAQUINAS("/incidents/by-machine", DashboardService::getMachineIncidentActivity,
                new MachineIncidentActivityResponse(DESDE, HASTA, List.of(
                        new MachineIncidentCountResponse(1, "MAQ-1", "Bomba", "Nave 1", 2),
                        new MachineIncidentCountResponse(2, "MAQ-2", "Torno", null, 0)
                )), """
                {"data":{"from":"2026-12-14","to":"2026-12-18","machines":[
                  {"machineId":1,"assetCode":"MAQ-1","machineName":"Bomba","location":"Nave 1","incidentCount":2},
                  {"machineId":2,"assetCode":"MAQ-2","machineName":"Torno","location":null,"incidentCount":0}
                ]}}
                """),
        PREVENTIVOS("/preventives/weekly-activity", DashboardService::getWeeklyPreventiveActivity,
                new WeeklyPreventiveActivityResponse(DESDE, HASTA, 8, 6), """
                {"data":{"from":"2026-12-14","to":"2026-12-18","generatedCount":8,"completedCount":6}}
                """);

        private final String ruta;
        private final ConsultaPorFechas llamada;
        private final Object respuesta;
        private final String jsonEsperado;

        ConsultaActividad(String ruta, ConsultaPorFechas llamada, Object respuesta, String jsonEsperado) {
            this.ruta = ADMIN + ruta;
            this.llamada = llamada;
            this.respuesta = respuesta;
            this.jsonEsperado = jsonEsperado;
        }

        String ruta() {
            return ruta;
        }

        Object respuesta() {
            return respuesta;
        }

        Object consultar(DashboardService servicio, LocalDate desde, LocalDate hasta) {
            return llamada.consultar(servicio, desde, hasta);
        }
    }

    @FunctionalInterface
    private interface ConsultaPorFechas {
        Object consultar(DashboardService servicio, LocalDate desde, LocalDate hasta);
    }
}
