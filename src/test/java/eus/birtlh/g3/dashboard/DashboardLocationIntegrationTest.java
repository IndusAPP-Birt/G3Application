package eus.birtlh.g3.dashboard;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:g3-dashboard-location-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.sql.init.mode=never"
})
@AutoConfigureMockMvc
@Transactional
@Sql("/incidencias/datos-repositorios.sql")
class DashboardLocationIntegrationTest {

    private static final String RUTA = "/api/dashboard/admin/by-location";
    private static final String PREVENTIVOS_POR_MAQUINA = "/api/preventives/by-machine/{machineId}";
    private static final String INCIDENCIAS_POR_MAQUINA = "/api/incidents/by-machine/{machineId}";
    private static final String ADMINISTRADOR = "ROLE_ADMINISTRATOR";
    private static final long MAQUINA_CON_REGISTROS = 101L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void prepararUbicacionesEIncidencias() {
        jdbcTemplate.update("UPDATE machines SET location = 'Nave 1' WHERE id = 101");
        jdbcTemplate.update("""
                INSERT INTO machines (id, asset_code, name, location, commissioned_at, status, created_at, updated_at)
                VALUES (102, 'MAQ-BOMBA-00', 'Bomba auxiliar', 'Nave 1', DATE '2020-01-01',
                        'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                       (103, 'MAQ-MOTOR-01', 'Motor de reserva', NULL, DATE '2020-01-01',
                        'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                       (104, 'MAQ-MOTOR-02', 'Motor auxiliar', '   ', DATE '2020-01-01',
                        'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                       (105, 'MAQ-GRUA-01', 'Grúa', 'Almacén', DATE '2020-01-01',
                        'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """);
        jdbcTemplate.update("""
                INSERT INTO incidents (incident_code, preventive_id, description, severity, status,
                                       reported_by_inspector_id, responsible_inspector_id, created_at, updated_at)
                VALUES ('INC0000101', 101, 'Pérdida de presión.', 'HIGH', 'OPEN', 101, 101,
                        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
                       ('INC0000102', 101, 'La bomba vibra.', 'MEDIUM', 'OPEN', 101, 101,
                        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """);
    }

    @Test
    @DisplayName("El administrador ve los recuentos por máquina en el orden de ubicación y código patrimonial")
    void consultarUbicaciones_devuelveRecuentosSinDuplicarPreventivos() throws Exception {
        mockMvc.perform(como(get(RUTA), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].location").value("Almacén"))
                .andExpect(jsonPath("$.data[1].location").value("Nave 1"))
                .andExpect(jsonPath("$.data[1].machines.length()").value(2))
                .andExpect(jsonPath("$.data[1].machines[0].assetCode").value("MAQ-BOMBA-00"))
                .andExpect(jsonPath("$.data[1].machines[0].preventiveCount").value(0))
                .andExpect(jsonPath("$.data[1].machines[0].incidentCount").value(0))
                .andExpect(jsonPath("$.data[1].machines[1].id").value(101))
                .andExpect(jsonPath("$.data[1].machines[1].assetCode").value("MAQ-BOMBA-01"))
                .andExpect(jsonPath("$.data[1].machines[1].name").value("Bomba"))
                .andExpect(jsonPath("$.data[1].machines[1].preventiveCount").value(2))
                .andExpect(jsonPath("$.data[1].machines[1].incidentCount").value(2))
                .andExpect(jsonPath("$.data[2].location").value(nullValue()))
                .andExpect(jsonPath("$.data[2].machines.length()").value(2))
                .andExpect(jsonPath("$.data[2].machines[0].assetCode").value("MAQ-MOTOR-01"))
                .andExpect(jsonPath("$.data[2].machines[1].assetCode").value("MAQ-MOTOR-02"))
                .andExpect(jsonPath("$.message").value("Máquinas agrupadas por ubicación obtenidas correctamente."));
    }

    @Test
    @DisplayName("La consulta sin JWT devuelve 401")
    void consultarUbicaciones_sinTokenDevuelve401() throws Exception {
        mockMvc.perform(get(RUTA)).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN"})
    @DisplayName("La consulta con un rol distinto de administrador devuelve 403")
    void consultarUbicaciones_conRolNoPermitidoDevuelve403(String rol) throws Exception {
        mockMvc.perform(como(get(RUTA), rol)).andExpect(status().isForbidden());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            PREVENTIVOS_POR_MAQUINA + ", preventiveCount, preventiveCode, PRV0000102, PRV0000101",
            INCIDENCIAS_POR_MAQUINA + ", incidentCount, incidentCode, INC0000102, INC0000101"
    })
    @DisplayName("El detalle conserva el total del resumen y ordena los resultados por ID descendente")
    void consultarDetallePorMaquina_devuelvePaginasConLosTotalesDelResumen(
            String ruta, String contador, String campoCodigo, String primerCodigo, String segundoCodigo
    ) throws Exception {
        var resumen = mockMvc.perform(como(get(RUTA), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[1].machines[1].id").value((int) MAQUINA_CON_REGISTROS))
                .andReturn();
        int total = JsonPath.read(resumen.getResponse().getContentAsString(), "$.data[1].machines[1]." + contador);
        String rutaCodigo = "$.data.content[0]." + campoCodigo;

        mockMvc.perform(como(get(ruta, MAQUINA_CON_REGISTROS).param("size", "1"), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath(rutaCodigo).value(primerCodigo))
                .andExpect(jsonPath("$.data.totalElements").value(total))
                .andExpect(jsonPath("$.data.totalPages").value(2));
        mockMvc.perform(como(get(ruta, MAQUINA_CON_REGISTROS).param("page", "1").param("size", "1"), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath(rutaCodigo).value(segundoCodigo))
                .andExpect(jsonPath("$.data.totalElements").value(total))
                .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @ParameterizedTest(name = "{0}, máquina {1}")
    @CsvSource({
            PREVENTIVOS_POR_MAQUINA + ", 102",
            INCIDENCIAS_POR_MAQUINA + ", 102",
            PREVENTIVOS_POR_MAQUINA + ", 999",
            INCIDENCIAS_POR_MAQUINA + ", 999"
    })
    @DisplayName("El detalle devuelve una página vacía si el ID no tiene registros asociados")
    void consultarDetallePorMaquina_devuelvePaginaVaciaSinRegistros(String ruta, long machineId) throws Exception {
        mockMvc.perform(como(get(ruta, machineId), ADMINISTRADOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isEmpty())
                .andExpect(jsonPath("$.data.totalElements").value(0))
                .andExpect(jsonPath("$.data.totalPages").value(0));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {PREVENTIVOS_POR_MAQUINA, INCIDENCIAS_POR_MAQUINA})
    @DisplayName("El detalle rechaza los IDs y la paginación inválidos")
    void consultarDetallePorMaquina_rechazaParametrosInvalidos(String ruta) throws Exception {
        mockMvc.perform(como(get(ruta, 0), ADMINISTRADOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.machineId[0]").value("El ID debe ser mayor que cero."));
        mockMvc.perform(como(get(ruta, "abc"), ADMINISTRADOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'machineId' tiene un formato inválido."));
        mockMvc.perform(como(get(ruta, MAQUINA_CON_REGISTROS).param("page", "-1"), ADMINISTRADOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.page[0]").exists());
        mockMvc.perform(como(get(ruta, MAQUINA_CON_REGISTROS).param("size", "101"), ADMINISTRADOR))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.size[0]").exists());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {PREVENTIVOS_POR_MAQUINA, INCIDENCIAS_POR_MAQUINA})
    @DisplayName("Los listados por máquina exigen un JWT de administrador")
    void consultarDetallePorMaquina_exigeAutenticacionYRolAdministrador(String ruta) throws Exception {
        mockMvc.perform(get(ruta, MAQUINA_CON_REGISTROS)).andExpect(status().isUnauthorized());
        mockMvc.perform(como(get(ruta, MAQUINA_CON_REGISTROS), "ROLE_INSPECTOR")).andExpect(status().isForbidden());
        mockMvc.perform(como(get(ruta, MAQUINA_CON_REGISTROS), "ROLE_MAINTENANCE_TECHNICIAN"))
                .andExpect(status().isForbidden());
    }

    private MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, String rol) {
        String token = "jwt-" + rol;
        when(jwtDecoder.decode(token)).thenReturn(Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject("solicitante@example.com")
                .claim("role", rol)
                .build());
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
