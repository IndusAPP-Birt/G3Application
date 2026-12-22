package eus.birtlh.g3.preventive;

import com.jayway.jsonpath.JsonPath;
import eus.birtlh.g3.auth.service.JwtService;
import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.preventive.dto.assignment.CreatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
import eus.birtlh.g3.preventive.dto.execution.RecordPreventiveWorkRequest;
import eus.birtlh.g3.preventive.dto.plan.CreatePreventivePlanRequest;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
import eus.birtlh.g3.preventive.repository.PreventivePlanRepository;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.UserPrincipal;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;

import static eus.birtlh.g3.preventive.PreventiveTestData.ADMIN;
import static eus.birtlh.g3.preventive.PreventiveTestData.ANE;
import static eus.birtlh.g3.preventive.PreventiveTestData.LEIRE;
import static eus.birtlh.g3.preventive.PreventiveTestData.TRABAJO;
import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.cargarMaquinasYUsuarios;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:g3-preventive-flow-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.sql.init.mode=never",
        "preventive.generation.zone=Europe/Madrid"
})
@AutoConfigureMockMvc
@Transactional
class PreventiveFlowIntegrationTest {

    private static final String PLANES = "/api/preventive-plans";
    private static final String ASIGNACIONES = "/api/preventive-plan-assignments";
    private static final String PREVENTIVOS = "/api/preventives";
    private static final long ID_ANE = 201L;
    private static final long ID_LEIRE = 202L;

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private UserSecurityDetailsService usuarios;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private PreventivePlanRepository planes;
    @Autowired
    private PreventivePlanAssignmentRepository asignaciones;
    @Autowired
    private PreventiveRepository preventivos;
    @Autowired
    private PreventiveGenerationService generador;

    @BeforeEach
    void prepararMaquinasYUsuarios() {
        cargarMaquinasYUsuarios(jdbc);
    }

    @Test
    @DisplayName("El administrador planifica y el inspector completa el preventivo")
    void administradorConfiguraLaPlanificacion_elInspectorCompletaElPreventivo() throws Exception {
        LocalDate vencimiento = LocalDate.now(ZoneId.of("Europe/Madrid")).plusDays(1);
        long plan = id(mvc.perform(como(conCuerpo(post(PLANES),
                new CreatePreventivePlanRequest("Revisión", "Controlar presión.")), ADMIN)).andExpect(status().isCreated()));
        long asignacion = id(mvc.perform(como(conCuerpo(post(ASIGNACIONES),
                new CreatePreventivePlanAssignmentRequest(plan, 101L, 30, 5, vencimiento)), ADMIN))
                .andExpect(status().isCreated()));

        mvc.perform(como(post(PREVENTIVOS + "/generate"), ADMIN))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.generatedCount").value(1));
        long preventivo = id(mvc.perform(como(get(PREVENTIVOS), ADMIN))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.data.content[0].dueDate").value(vencimiento.toString())), "$.data.content[0].id");
        mvc.perform(como(get(ASIGNACIONES + "/{id}", asignacion), ADMIN)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nextDueDate").value(vencimiento.plusDays(30).toString()));

        asignar(preventivo, ID_ANE).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ASSIGNED"));
        ejecutar(preventivo, "start", ANE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS")).andExpect(jsonPath("$.data.startedAt").exists());
        registrarTrabajo(preventivo, ANE).andExpect(status().isOk()).andExpect(jsonPath("$.data.workPerformed").value(TRABAJO));
        ejecutar(preventivo, "completion", ANE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED")).andExpect(jsonPath("$.data.completedAt").exists());

        entityManager.flush();
        entityManager.clear();
        var guardado = preventivos.findById(preventivo).orElseThrow();
        assertThat(guardado.getWorkPerformed()).isEqualTo(TRABAJO);
        assertThat(guardado.getStatus()).isEqualTo(PreventiveStatus.COMPLETED);
    }

    @Test
    @DisplayName("La generación avanza el calendario y conserva los datos históricos")
    void generarPreventivos_avanzaElCalendarioYConservaLosDatosDelPlanOriginal() throws Exception {
        var asignacion = persistirAsignacion("PLN0000001", "PPA0000001", 101);
        assertThat(generador.generatePendingPreventives(VENCIMIENTO.minusDays(6))).isZero();
        assertThat(generador.generatePendingPreventives(VENCIMIENTO.minusDays(5))).isEqualTo(1);
        assertThat(generador.generatePendingPreventives(VENCIMIENTO.minusDays(5))).isZero();
        asignacion.getPreventivePlan().changeName("Plantilla actualizada");
        asignacion.getPreventivePlan().changeDescription("Descripción actualizada");
        entityManager.flush();
        entityManager.clear();

        mvc.perform(como(get(PREVENTIVOS), ADMIN)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].planName").value("Revisión"))
                .andExpect(jsonPath("$.data.content[0].planDescription").value("Medir presión."))
                .andExpect(jsonPath("$.data.content[0].dueDate").value(VENCIMIENTO.toString()));
        assertThat(asignaciones.findById(asignacion.getId()).orElseThrow().getNextDueDate())
                .isEqualTo(VENCIMIENTO.plusDays(30));
    }

    @Test
    @DisplayName("El traspaso cambia el acceso y deja disponible el informe anterior")
    void reasignarPreventivo_cambiaLaVisibilidadYConservaElTrabajoRealizado() throws Exception {
        long preventivo = preventivos.save(new Preventive("PRV0000001",
                persistirAsignacion("PLN0000001", "PPA0000001", 101), VENCIMIENTO)).getId();
        asignar(preventivo, ID_ANE).andExpect(status().isOk());
        ejecutar(preventivo, "start", ANE).andExpect(status().isOk());
        registrarTrabajo(preventivo, ANE).andExpect(status().isOk());

        asignar(preventivo, ID_LEIRE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assignedInspector.id").value((int) ID_LEIRE))
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.workPerformed").value(TRABAJO));
        mvc.perform(como(get(PREVENTIVOS + "/me"), ANE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
        mvc.perform(como(get(PREVENTIVOS + "/me"), LEIRE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].preventiveCode").value("PRV0000001"))
                .andExpect(jsonPath("$.data.content[0].workPerformed").value(TRABAJO));
        ejecutar(preventivo, "completion", ANE).andExpect(status().isForbidden());
        ejecutar(preventivo, "completion", LEIRE).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));
    }

    @ParameterizedTest
    @CsvSource({"/api/preventive-plans,pln123,preventivePlanCode,PLN",
            "/api/preventive-plan-assignments,ppa123,preventivePlanAssignmentCode,PPA",
            "/api/preventives,prv123,preventiveCode,PRV"})
    @DisplayName("Los códigos PLN, PPA y PRV se pueden buscar por coincidencia parcial")
    void buscarPorCodigoFuncional_devuelveCoincidenciasPaginadasParaPlanAsignacionYPreventivo(
            String ruta, String fragmento, String campo, String prefijo
    ) throws Exception {
        var primera = persistirAsignacion("PLN1230001", "PPA1230001", 101);
        var segunda = persistirAsignacion("PLN1230002", "PPA1230002", 102);
        var excluida = persistirAsignacion("PLN9990001", "PPA9990001", 101);
        preventivos.save(new Preventive("PRV1230001", primera, VENCIMIENTO));
        preventivos.save(new Preventive("PRV1230002", segunda, VENCIMIENTO));
        preventivos.save(new Preventive("PRV9990001", excluida, VENCIMIENTO));

        buscarPagina(ruta + "/by-code", "code", fragmento, ADMIN, campo, prefijo + "1230002", 0);
        buscarPagina(ruta + "/by-code", "code", fragmento, ADMIN, campo, prefijo + "1230001", 1);

        mvc.perform(como(get(ruta + "/by-code").param("code", prefijo.toLowerCase(Locale.ROOT) + "1230001"), ADMIN))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0]." + campo).value(prefijo + "1230001"));
    }

    @ParameterizedTest
    @CsvSource({"by-code,code,prv123", "by-status,status,ASSIGNED"})
    @DisplayName("Las búsquedas personales solo cuentan los preventivos del inspector")
    void buscarMisPreventivosPorCodigoOEstado_devuelveSoloLosPropiosYCuentaElTotalCorrecto(
            String filtro, String parametro, String valor
    ) throws Exception {
        var asignacion = persistirAsignacion("PLN0000001", "PPA0000001", 101);
        var primero = preventivos.save(new Preventive("PRV1230001", asignacion, VENCIMIENTO));
        var segundo = preventivos.save(new Preventive("PRV1230002", asignacion, VENCIMIENTO.plusDays(1)));
        var ajeno = preventivos.save(new Preventive("PRV1230003", asignacion, VENCIMIENTO.plusDays(2)));
        var fueraDelFiltro = preventivos.save(new Preventive("PRV9990001", asignacion, VENCIMIENTO.plusDays(3)));
        asignar(primero.getId(), ID_ANE).andExpect(status().isOk());
        asignar(segundo.getId(), ID_ANE).andExpect(status().isOk());
        asignar(ajeno.getId(), ID_LEIRE).andExpect(status().isOk());
        asignar(fueraDelFiltro.getId(), ID_ANE).andExpect(status().isOk());
        ejecutar(fueraDelFiltro.getId(), "start", ANE).andExpect(status().isOk());

        String ruta = PREVENTIVOS + "/me/" + filtro;
        buscarPagina(ruta, parametro, valor, ANE, "preventiveCode", "PRV1230002", 0);
        buscarPagina(ruta, parametro, valor, ANE, "preventiveCode", "PRV1230001", 1);
        mvc.perform(como(get(PREVENTIVOS + "/me/by-code").param("code", "prv1230003"), ANE))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalElements").value(0))
                .andExpect(jsonPath("$.data.content").isEmpty());
    }

    @Test
    @DisplayName("La finalización sin informe devuelve un error y conserva el estado")
    void completarSinTrabajoRegistrado_devuelveElErrorYConservaElPreventivoEnProgreso() throws Exception {
        long preventivo = preventivos.save(new Preventive("PRV0000001",
                persistirAsignacion("PLN0000001", "PPA0000001", 101), VENCIMIENTO)).getId();
        asignar(preventivo, ID_ANE).andExpect(status().isOk());
        ejecutar(preventivo, "start", ANE).andExpect(status().isOk());
        ejecutar(preventivo, "completion", ANE).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Debe registrar el trabajo realizado antes de completar el preventivo."));

        entityManager.flush();
        entityManager.clear();
        mvc.perform(como(get(PREVENTIVOS + "/{id}", preventivo), ADMIN)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.completedAt").doesNotExist());
    }

    private PreventivePlanAssignment persistirAsignacion(String codigoPlan, String codigoAsignacion, long maquina) {
        var plan = planes.save(new PreventivePlan(codigoPlan, "Revisión", "Medir presión."));
        return asignaciones.save(new PreventivePlanAssignment(codigoAsignacion, plan,
                entityManager.getReference(Machine.class, maquina), 30, 5, VENCIMIENTO));
    }

    private ResultActions asignar(long preventivo, long inspector) throws Exception {
        return mvc.perform(como(conCuerpo(put(PREVENTIVOS + "/{id}/assignment", preventivo),
                new AssignInspectorToPreventiveRequest(inspector)), ADMIN));
    }

    private ResultActions ejecutar(long preventivo, String accion, String correo) throws Exception {
        return mvc.perform(como(put(PREVENTIVOS + "/{id}/" + accion, preventivo), correo));
    }

    private ResultActions registrarTrabajo(long preventivo, String correo) throws Exception {
        return mvc.perform(como(conCuerpo(put(PREVENTIVOS + "/{id}/work-performed", preventivo),
                new RecordPreventiveWorkRequest(TRABAJO)), correo));
    }

    private void buscarPagina(String ruta, String parametro, String valor, String correo,
                              String campo, String esperado, int pagina) throws Exception {
        mvc.perform(como(get(ruta).param(parametro, valor).param("size", "1").param("page", String.valueOf(pagina)),
                correo)).andExpect(status().isOk()).andExpect(jsonPath("$.data.page").value(pagina))
                .andExpect(jsonPath("$.data.totalElements").value(2)).andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content[0]." + campo).value(esperado));
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, String correo) {
        var principal = (UserPrincipal) usuarios.loadUserByUsername(correo);
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtService.generateAccessToken(principal));
    }

    private MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(cuerpo));
    }

    private long id(ResultActions resultado) throws Exception {
        return id(resultado, "$.data.id");
    }

    private long id(ResultActions resultado, String ruta) throws Exception {
        Number id = JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), ruta);
        return id.longValue();
    }
}
