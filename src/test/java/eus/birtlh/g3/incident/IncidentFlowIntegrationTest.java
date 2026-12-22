package eus.birtlh.g3.incident;

import com.jayway.jsonpath.JsonPath;
import eus.birtlh.g3.auth.service.JwtService;
import eus.birtlh.g3.incident.dto.AssignMaintenanceTechnicianToIncidentRequest;
import eus.birtlh.g3.incident.dto.CreateIncidentRequest;
import eus.birtlh.g3.incident.dto.ReassignResponsibleInspectorRequest;
import eus.birtlh.g3.incident.dto.RecordIncidentActionRequest;
import eus.birtlh.g3.incident.dto.RejectIncidentResolutionRequest;
import eus.birtlh.g3.incident.repository.IncidentActionRepository;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.UserPrincipal;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import eus.birtlh.g3.user.UserService;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import eus.birtlh.g3.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = "spring.sql.init.mode=never")
@AutoConfigureMockMvc
@Transactional
@Sql("/incidencias/datos-repositorios.sql")
class IncidentFlowIntegrationTest {

    private static final String INCIDENCIAS = "/api/incidents";
    private static final String PREVENTIVOS = "/api/preventives";
    private static final long PREVENTIVO = 101L;
    private static final long OTRO_PREVENTIVO = 102L;
    private static final long ID_ANE = 101L;
    private static final long ID_LEIRE = 102L;
    private static final long ID_IKER = 201L;
    private static final long ID_UNAI = 202L;
    private static final String ANE = "ane@example.com";
    private static final String LEIRE = "leire@example.com";
    private static final String IKER = "iker@example.com";
    private static final String UNAI = "unai@example.com";
    private static final String ADMINISTRADOR = "admin.incidencias@example.com";
    private static final String DESCRIPCION = "La bomba pierde presión.";
    private static final String TRABAJO = "Se revisó la válvula.";
    private static final String MOTIVO = "La pérdida de presión continúa.";
    private static final Instant FECHA_RECHAZO = Instant.parse("2026-01-15T12:00:00Z");

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserSecurityDetailsService securityDetailsService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PreventiveRepository preventiveRepository;
    @Autowired
    private IncidentRepository incidentRepository;
    @Autowired
    private IncidentActionRepository actionRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final Map<String, String> tokens = new HashMap<>();

    @BeforeEach
    void crearAdministrador() {
        userService.createUser(new CreateUserRequest(
                "Administración", null, ADMINISTRADOR, "ClavePrueba123!", Role.ROLE_ADMINISTRATOR
        ));
    }

    @Test
    @DisplayName("El inspector comunica y cierra la incidencia tras el trabajo y la resolución del técnico")
    void inspectorComunicaYTecnicoRepara_hastaCerrarLaIncidenciaConSuHistorial() throws Exception {
        iniciarPreventivo(PREVENTIVO, ID_ANE, ANE);
        long id = comunicar(PREVENTIVO, ANE);

        asignarTecnico(id, ID_IKER, ANE).andExpect(jsonPath("$.data.status.code").value("ASSIGNED"));
        cambiarEstado(id, "/start", IKER).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status.code").value("IN_PROGRESS"));
        EntradaHistorial trabajo = registrarTrabajo(id, TRABAJO, IKER);
        cambiarEstado(id, "/resolve", IKER).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status.code").value("RESOLVED"))
                .andExpect(jsonPath("$.data.resolvedAt").isNotEmpty());
        cambiarEstado(id, "/close", ANE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status.code").value("CLOSED"))
                .andExpect(jsonPath("$.data.closedAt").isNotEmpty());

        entityManager.clear();
        consultarDetalle(id, ANE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status.code").value("CLOSED"))
                .andExpect(jsonPath("$.data.reportedByInspector.id").value((int) ID_ANE))
                .andExpect(jsonPath("$.data.assignedTechnician.id").value((int) ID_IKER))
                .andExpect(jsonPath("$.data.incidentActions.length()").value(1))
                .andExpect(jsonPath("$.data.incidentActions[0].incidentActionCode").value(trabajo.codigo()))
                .andExpect(jsonPath("$.data.incidentActions[0].recordedBy.id").value((int) ID_IKER));
    }

    @Test
    @DisplayName("Tras un rechazo solo una actuación posterior permite resolver de nuevo")
    void inspectorRechaza_laIncidenciaRequiereTrabajoPosteriorParaVolverAResolverse() throws Exception {
        iniciarPreventivo(PREVENTIVO, ID_ANE, ANE);
        long id = comunicar(PREVENTIVO, ANE);
        iniciarIncidencia(id, ID_IKER, ANE, IKER);
        EntradaHistorial anterior = registrarTrabajo(id, TRABAJO, IKER);
        cambiarEstado(id, "/resolve", IKER).andExpect(status().isOk());

        mockMvc.perform(como(conCuerpo(put(INCIDENCIAS + "/{id}/reject-resolution", id),
                        new RejectIncidentResolutionRequest(MOTIVO)), ANE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status.code").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.resolvedAt").isEmpty())
                .andExpect(jsonPath("$.data.resolutionRejectedAt").isNotEmpty())
                .andExpect(jsonPath("$.data.resolutionRejectedReason").value(MOTIVO))
                .andExpect(jsonPath("$.data.assignedTechnician.id").value((int) ID_IKER));

        entityManager.clear();
        IncidentAction rechazo = actionRepository.findByIncidentIdOrderByCreatedAtAsc(id).stream()
                .filter(entrada -> entrada.getType() == IncidentActionType.RESOLUTION_REJECTED)
                .findFirst().orElseThrow();
        Long idRechazo = rechazo.getId();
        String codigoRechazo = rechazo.getIncidentActionCode();
        assertThat(codigoRechazo).matches("REJ[0-9]{7}");
        assertThat(rechazo.getCreatedAt()).isEqualTo(incidentRepository.findById(id).orElseThrow().getResolutionRejectedAt());

        // Fija los instantes para probar el límite temporal con la precisión de la base de datos.
        fijarFechaActuacion(anterior.id(), FECHA_RECHAZO.minusSeconds(1));
        fijarFechaActuacion(idRechazo, FECHA_RECHAZO);
        assertThat(jdbcTemplate.update("UPDATE incidents SET resolution_rejected_at = ? WHERE id = ?",
                FECHA_RECHAZO.atOffset(ZoneOffset.UTC), id)).isEqualTo(1);
        entityManager.clear();
        comprobarResolucionSinActuacionPosterior(id);

        EntradaHistorial revision = registrarTrabajo(id, "Se sustituyó la válvula.", IKER);
        fijarFechaActuacion(revision.id(), FECHA_RECHAZO);
        entityManager.clear();
        comprobarResolucionSinActuacionPosterior(id);

        fijarFechaActuacion(revision.id(), FECHA_RECHAZO.plusSeconds(1));
        entityManager.clear();
        cambiarEstado(id, "/resolve", IKER).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status.code").value("RESOLVED"))
                .andExpect(jsonPath("$.data.resolutionRejectedAt").isEmpty())
                .andExpect(jsonPath("$.data.resolutionRejectedReason").isEmpty());
        consultarDetalle(id, ANE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.incidentActions.length()").value(3))
                .andExpect(jsonPath("$.data.incidentActions[0].incidentActionCode").value(anterior.codigo()))
                .andExpect(jsonPath("$.data.incidentActions[1].incidentActionCode").value(codigoRechazo))
                .andExpect(jsonPath("$.data.incidentActions[1].type").value("RESOLUTION_REJECTED"))
                .andExpect(jsonPath("$.data.incidentActions[1].workPerformed").value(MOTIVO))
                .andExpect(jsonPath("$.data.incidentActions[1].recordedBy.id").value((int) ID_ANE))
                .andExpect(jsonPath("$.data.incidentActions[2].incidentActionCode").value(revision.codigo()));
    }

    @Test
    @DisplayName("El traspaso conserva la lectura del comunicador y transfiere la gestión al nuevo responsable")
    void administradorTraspasaLaResponsabilidad_elComunicadorConservaLecturaYElNuevoInspectorGestiona() throws Exception {
        iniciarPreventivo(PREVENTIVO, ID_ANE, ANE);
        long id = comunicar(PREVENTIVO, ANE);
        traspasar(id, ID_LEIRE)
                .andExpect(jsonPath("$.data.reportedByInspector.id").value((int) ID_ANE))
                .andExpect(jsonPath("$.data.responsibleInspector.id").value((int) ID_LEIRE));

        consultarDetalle(id, ANE).andExpect(status().isOk());
        consultarDetalle(id, LEIRE).andExpect(status().isOk());
        asignarTecnico(id, ID_IKER, LEIRE).andExpect(jsonPath("$.data.assignedTechnician.id").value((int) ID_IKER));
        mockMvc.perform(como(conCuerpo(put(INCIDENCIAS + "/{id}/assignment", id),
                        new AssignMaintenanceTechnicianToIncidentRequest(ID_UNAI)), ANE))
                .andExpect(status().isForbidden());
        consultarDetalle(id, LEIRE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedTechnician.id").value((int) ID_IKER));
    }

    @Test
    @DisplayName("Los listados personales distinguen incidencias comunicadas y gestionadas tras un traspaso")
    void inspectorConsultaSusListados_distingueLasIncidenciasComunicadasDeLasGestionadas() throws Exception {
        iniciarPreventivo(PREVENTIVO, ID_ANE, ANE);
        iniciarPreventivo(OTRO_PREVENTIVO, ID_LEIRE, LEIRE);
        long transferida = comunicar(PREVENTIVO, ANE);
        long recibida = comunicar(OTRO_PREVENTIVO, LEIRE);
        comunicar(OTRO_PREVENTIVO, LEIRE);
        traspasar(transferida, ID_LEIRE);
        traspasar(recibida, ID_ANE);
        asignarTecnico(recibida, ID_IKER, ANE);

        comprobarListadoPersonal("/reported-by-me", transferida, null, null);
        comprobarListadoPersonal("/managed-by-me", recibida, null, null);
        comprobarListadoPersonal("/reported-by-me/by-code", transferida, "code", "inc");
        comprobarListadoPersonal("/managed-by-me/by-code", recibida, "code", "inc");
        comprobarListadoPersonal("/reported-by-me/by-status", transferida, "status", "OPEN");
        comprobarListadoPersonal("/managed-by-me/by-status", recibida, "status", "ASSIGNED");

        comunicar(PREVENTIVO, ANE, IncidentSeverity.MEDIUM);
        comprobarListadoPersonal("/reported-by-me/by-severity", transferida, "severity", "HIGH");
        comprobarListadoPersonal("/managed-by-me/by-severity", recibida, "severity", "HIGH");
    }

    @Test
    @DisplayName("La reasignación cambia el acceso del técnico y conserva la autoría del historial")
    void tecnicoReasignado_pierdeAccesoYElNuevoTecnicoConservaElHistorialDeTrabajo() throws Exception {
        iniciarPreventivo(PREVENTIVO, ID_ANE, ANE);
        long id = comunicar(PREVENTIVO, ANE);
        iniciarIncidencia(id, ID_IKER, ANE, IKER);
        EntradaHistorial trabajo = registrarTrabajo(id, TRABAJO, IKER);
        consultarDetalle(id, IKER).andExpect(status().isOk());

        asignarTecnico(id, ID_UNAI, ANE).andExpect(jsonPath("$.data.status.code").value("IN_PROGRESS"));

        consultarDetalle(id, IKER).andExpect(status().isForbidden());
        mockMvc.perform(como(get(INCIDENCIAS + "/{id}/actions/{actuacionId}", id, trabajo.id()), IKER))
                .andExpect(status().isForbidden());
        mockMvc.perform(como(get(INCIDENCIAS + "/me/by-code").param("code", "INC"), IKER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
        mockMvc.perform(como(get(INCIDENCIAS + "/me/by-status").param("status", "IN_PROGRESS"), UNAI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value((int) id));

        long gravedadMedia = comunicar(PREVENTIVO, ANE, IncidentSeverity.MEDIUM);
        asignarTecnico(gravedadMedia, ID_UNAI, ANE);
        mockMvc.perform(como(get(INCIDENCIAS + "/me/by-severity").param("severity", "HIGH"), IKER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
        mockMvc.perform(como(get(INCIDENCIAS + "/me/by-severity").param("severity", "HIGH"), UNAI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value((int) id));

        mockMvc.perform(como(get(INCIDENCIAS + "/{id}/actions/{actuacionId}", id, trabajo.id()), UNAI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recordedBy.id").value((int) ID_IKER));
        consultarDetalle(id, UNAI).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedTechnician.id").value((int) ID_UNAI))
                .andExpect(jsonPath("$.data.incidentActions[0].incidentActionCode").value(trabajo.codigo()));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"ACT", "REJ"})
    @DisplayName("La búsqueda por código aplica los permisos antes de paginar y calcular el total")
    void buscarACTyREJ_porRol_devuelveSoloCoincidenciasVisiblesYCuentaElTotalCorrecto(String prefijo) throws Exception {
        guardarHistorialParaBusqueda(1, ID_ANE, ID_LEIRE, ID_IKER);
        guardarHistorialParaBusqueda(2, ID_LEIRE, ID_ANE, ID_IKER);
        guardarHistorialParaBusqueda(3, ID_LEIRE, ID_LEIRE, ID_UNAI);
        entityManager.clear();

        String fragmento = " " + prefijo.toLowerCase(Locale.ROOT) + "123 ";
        comprobarPaginaDeActuaciones(ADMINISTRADOR, fragmento, 0, 3, prefijo + "1230003");
        comprobarPaginaDeActuaciones(ADMINISTRADOR, fragmento, 1, 3, prefijo + "1230002");
        for (String correo : List.of(ANE, IKER)) {
            comprobarPaginaDeActuaciones(correo, fragmento, 0, 2, prefijo + "1230002");
            comprobarPaginaDeActuaciones(correo, fragmento, 1, 2, prefijo + "1230001");
            comprobarPaginaDeActuaciones(correo, prefijo + "1230001", 0, 1, prefijo + "1230001");
            mockMvc.perform(como(get(INCIDENCIAS + "/actions/by-code").param("code", prefijo + "1230003"), correo))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content").isEmpty())
                    .andExpect(jsonPath("$.data.totalElements").value(0))
                    .andExpect(jsonPath("$.data.totalPages").value(0));
        }
        comprobarPaginaDeActuaciones(UNAI, fragmento, 0, 1, prefijo + "1230003");
    }

    @Test
    @DisplayName("El listado por preventivo y el detalle de la incidencia aplican permisos distintos")
    void listarIncidenciasDeUnPreventivo_compruebaElPermisoDeListadoYElDeDetalle() throws Exception {
        iniciarPreventivo(PREVENTIVO, ID_ANE, ANE);
        iniciarPreventivo(OTRO_PREVENTIVO, ID_LEIRE, LEIRE);
        long id = comunicar(PREVENTIVO, ANE);
        comunicar(OTRO_PREVENTIVO, LEIRE);
        String listado = PREVENTIVOS + "/{id}/incidents";

        for (String correo : List.of(ADMINISTRADOR, ANE, LEIRE)) {
            mockMvc.perform(como(get(listado, PREVENTIVO), correo))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.totalElements").value(1))
                    .andExpect(jsonPath("$.data.content[0].id").value((int) id));
        }
        mockMvc.perform(como(get(listado, PREVENTIVO), IKER)).andExpect(status().isForbidden());
        consultarDetalle(id, ANE).andExpect(status().isOk());
        consultarDetalle(id, ADMINISTRADOR).andExpect(status().isOk());
        consultarDetalle(id, LEIRE).andExpect(status().isForbidden());
    }

    private void iniciarPreventivo(long id, long idInspector, String inspector) throws Exception {
        mockMvc.perform(como(conCuerpo(put(PREVENTIVOS + "/{id}/assignment", id),
                        new AssignInspectorToPreventiveRequest(idInspector)), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ASSIGNED"));
        mockMvc.perform(como(put(PREVENTIVOS + "/{id}/start", id), inspector))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
    }

    private long comunicar(long preventivoId, String inspector) throws Exception {
        return comunicar(preventivoId, inspector, IncidentSeverity.HIGH);
    }

    private long comunicar(long preventivoId, String inspector, IncidentSeverity gravedad) throws Exception {
        MvcResult resultado = mockMvc.perform(como(conCuerpo(post(PREVENTIVOS + "/{id}/incidents", preventivoId),
                        new CreateIncidentRequest(DESCRIPCION, gravedad)), inspector))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status.code").value("OPEN"))
                .andReturn();
        long id = leerId(resultado);
        assertThat(resultado.getResponse().getHeader(HttpHeaders.LOCATION))
                .isEqualTo("http://localhost" + INCIDENCIAS + "/" + id);
        String codigo = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.incidentCode");
        assertThat(codigo).matches("INC[0-9]{7}");
        return id;
    }

    private ResultActions consultarDetalle(long id, String correo) throws Exception {
        return mockMvc.perform(como(get(INCIDENCIAS + "/{id}", id), correo));
    }

    private ResultActions asignarTecnico(long id, long idTecnico, String inspector) throws Exception {
        return mockMvc.perform(como(conCuerpo(put(INCIDENCIAS + "/{id}/assignment", id),
                        new AssignMaintenanceTechnicianToIncidentRequest(idTecnico)), inspector))
                .andExpect(status().isOk());
    }

    private void iniciarIncidencia(long id, long idTecnico, String inspector, String tecnico) throws Exception {
        asignarTecnico(id, idTecnico, inspector);
        cambiarEstado(id, "/start", tecnico).andExpect(status().isOk());
    }

    private ResultActions traspasar(long id, long idInspector) throws Exception {
        return mockMvc.perform(como(conCuerpo(put(INCIDENCIAS + "/{id}/responsible-inspector", id),
                        new ReassignResponsibleInspectorRequest(idInspector)), ADMINISTRADOR))
                .andExpect(status().isOk());
    }

    private ResultActions cambiarEstado(long id, String operacion, String correo) throws Exception {
        return mockMvc.perform(como(put(INCIDENCIAS + "/{id}" + operacion, id), correo));
    }

    private EntradaHistorial registrarTrabajo(long id, String trabajo, String tecnico) throws Exception {
        MvcResult resultado = mockMvc.perform(como(conCuerpo(post(INCIDENCIAS + "/{id}/actions", id),
                        new RecordIncidentActionRequest(trabajo)), tecnico))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.type").value("WORK_PERFORMED"))
                .andReturn();
        long idActuacion = leerId(resultado);
        String codigo = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.incidentActionCode");
        assertThat(codigo).matches("ACT[0-9]{7}");
        assertThat(resultado.getResponse().getHeader(HttpHeaders.LOCATION))
                .isEqualTo("http://localhost" + INCIDENCIAS + "/" + id + "/actions/" + idActuacion);
        return new EntradaHistorial(idActuacion, codigo);
    }

    private void comprobarResolucionSinActuacionPosterior(long id) throws Exception {
        cambiarEstado(id, "/resolve", IKER).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Debe registrarse una actuación posterior al rechazo antes de volver a resolver la incidencia."
                ));
    }

    private void fijarFechaActuacion(long id, Instant fecha) {
        assertThat(jdbcTemplate.update("UPDATE incident_actions SET created_at = ? WHERE id = ?",
                fecha.atOffset(ZoneOffset.UTC), id)).isEqualTo(1);
    }

    private void comprobarListadoPersonal(String ruta, long id, String filtro, String valor) throws Exception {
        MockHttpServletRequestBuilder peticion = get(INCIDENCIAS + ruta);
        if (filtro != null) {
            peticion.param(filtro, valor);
        }
        mockMvc.perform(como(peticion, ANE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value((int) id));
    }

    private void guardarHistorialParaBusqueda(int numero, long idComunicador, long idResponsable, long idTecnico) {
        String sufijo = "123000" + numero;
        User comunicador = userRepository.getReferenceById(idComunicador);
        User responsable = userRepository.getReferenceById(idResponsable);
        User tecnico = userRepository.getReferenceById(idTecnico);
        Incident incidencia = new Incident(
                "INC" + sufijo, preventiveRepository.getReferenceById(PREVENTIVO),
                DESCRIPCION, IncidentSeverity.HIGH, comunicador
        );
        incidencia.reassignResponsibleInspector(responsable);
        incidencia.assignTechnician(tecnico);
        incidencia.start();
        incidencia.resolve();
        incidencia.rejectResolution(MOTIVO);
        ReflectionTestUtils.setField(incidencia, "resolutionRejectedAt", FECHA_RECHAZO);
        incidentRepository.saveAndFlush(incidencia);

        IncidentAction trabajo = new IncidentAction("ACT" + sufijo, incidencia, TRABAJO, tecnico);
        ReflectionTestUtils.setField(trabajo, "createdAt", FECHA_RECHAZO.minusSeconds(1));
        actionRepository.saveAndFlush(trabajo);
        actionRepository.saveAndFlush(IncidentAction.resolutionRejected("REJ" + sufijo, incidencia, MOTIVO, responsable, FECHA_RECHAZO));
    }

    private void comprobarPaginaDeActuaciones(String correo, String codigo, int pagina, int total, String primerCodigo)
            throws Exception {
        mockMvc.perform(como(get(INCIDENCIAS + "/actions/by-code").param("code", codigo)
                        .param("page", String.valueOf(pagina)).param("size", "1"), correo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(pagina))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(total))
                .andExpect(jsonPath("$.data.totalPages").value(total))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].incidentActionCode").value(primerCodigo));
    }

    private MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(cuerpo));
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, String correo) {
        String token = tokens.computeIfAbsent(correo, clave ->
                jwtService.generateAccessToken((UserPrincipal) securityDetailsService.loadUserByUsername(clave))
        );
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private static long leerId(MvcResult resultado) throws Exception {
        Number id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.data.id");
        return id.longValue();
    }

    private record EntradaHistorial(long id, String codigo) {
    }
}
