package eus.birtlh.g3.machine;

import com.jayway.jsonpath.JsonPath;
import eus.birtlh.g3.auth.dto.LoginRequest;
import eus.birtlh.g3.machine.dto.CreateMachineRequest;
import eus.birtlh.g3.machine.dto.UpdateAssetCodeRequest;
import eus.birtlh.g3.machine.dto.UpdateMachineRequest;
import eus.birtlh.g3.machine.repository.MachineRepository;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserService;
import eus.birtlh.g3.user.dto.CreateUserRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDate;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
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
class MachineFlowIntegrationTest {

    private static final String MACHINES = "/api/machines";
    private static final String CORREO = "personal.maquinas@example.com";
    private static final String CLAVE = "ClaveMaquinas123!";
    private static final LocalDate FECHA_SERVICIO = LocalDate.of(2020, 1, 1);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private MachineRepository machineRepository;

    @Test
    @DisplayName("El administrador registra, consulta, actualiza y corrige el código de una máquina")
    void administrador_creaConsultaActualizaYCorrigeElCodigoPatrimonialDeUnaMaquina() throws Exception {
        String token = iniciarSesion(ROLE_ADMINISTRATOR);
        CreateMachineRequest alta = new CreateMachineRequest(
                " maq-bomba-01 ", "Bomba", "Fagor", null, "SN-BOMBA-01", "Nave 1", FECHA_SERVICIO
        );
        MvcResult creacion = mockMvc.perform(conToken(conCuerpo(post(MACHINES), alta), token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-01"))
                .andExpect(jsonPath("$.data.status.code").value("ACTIVE"))
                .andReturn();
        String location = creacion.getResponse().getHeader(HttpHeaders.LOCATION);
        assertThat(location).isNotBlank();
        URI detalle = URI.create(location);
        Number id = JsonPath.read(creacion.getResponse().getContentAsString(), "$.data.id");
        assertThat(detalle.getPath()).isEqualTo(MACHINES + "/" + id);

        mockMvc.perform(conToken(get(detalle), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Bomba"));
        UpdateMachineRequest actualizacion = new UpdateMachineRequest(
                "Bomba auxiliar", null, null, "SN-BOMBA-01", null, MachineStatus.INACTIVE
        );
        mockMvc.perform(conToken(conCuerpo(put(detalle), actualizacion), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Bomba auxiliar"))
                .andExpect(jsonPath("$.data.status.code").value("INACTIVE"))
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-01"))
                .andExpect(jsonPath("$.data.commissionedAt").value("2020-01-01"))
                .andExpect(jsonPath("$.data.location").isEmpty());
        mockMvc.perform(conToken(conCuerpo(put(MACHINES + "/{id}/asset-code", id),
                        new UpdateAssetCodeRequest(" maq-bomba-03 ")), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-03"))
                .andExpect(jsonPath("$.data.name").value("Bomba auxiliar"))
                .andExpect(jsonPath("$.data.serialNumber").value("SN-BOMBA-01"))
                .andExpect(jsonPath("$.data.status.code").value("INACTIVE"));
        mockMvc.perform(conToken(get(MACHINES + "/by-asset-code").param("assetCode", "bomba-03"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id").value(id.intValue()));
    }

    @ParameterizedTest
    @EnumSource(value = Conflicto.class)
    @DisplayName("Los conflictos de número de serie o de código patrimonial conservan la máquina")
    void administrador_compruebaQueUnConflictoConservaLaMaquinaSinCambios(Conflicto conflicto) throws Exception {
        Machine bomba = guardarMaquina("MAQ-BOMBA-01", "SN-BOMBA-01", MachineStatus.ACTIVE);
        guardarMaquina("MAQ-BOMBA-02", "SN-BOMBA-02", MachineStatus.INACTIVE);
        String token = iniciarSesion(ROLE_ADMINISTRATOR);
        String ruta = MACHINES + "/" + bomba.getId();

        MockHttpServletRequestBuilder peticion;
        String mensaje;
        if (conflicto == Conflicto.NUMERO_DE_SERIE) {
            peticion = conCuerpo(put(ruta), new UpdateMachineRequest(
                    "Nombre distinto", null, null, "SN-BOMBA-02", null, MachineStatus.RETIRED
            ));
            mensaje = "El número de serie SN-BOMBA-02 ya está en uso.";
        } else {
            peticion = conCuerpo(put(ruta + "/asset-code"), new UpdateAssetCodeRequest("MAQ-BOMBA-02"));
            mensaje = "El código patrimonial MAQ-BOMBA-02 ya está en uso.";
        }
        mockMvc.perform(conToken(peticion, token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(mensaje));

        mockMvc.perform(conToken(get(ruta), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-01"))
                .andExpect(jsonPath("$.data.name").value("Equipo de prueba"))
                .andExpect(jsonPath("$.data.serialNumber").value("SN-BOMBA-01"))
                .andExpect(jsonPath("$.data.status.code").value("ACTIVE"));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = Role.class, names = {"ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN"})
    @DisplayName("Inspector y técnico pueden consultar el inventario pero no modificarlo")
    void inspectorOTecnico_consultaMaquinasYRecibeUnErrorAlIntentarModificarlas(Role rol) throws Exception {
        Machine bomba = guardarMaquina("MAQ-BOMBA-01", "SN-BOMBA-01", MachineStatus.ACTIVE);
        String token = iniciarSesion(rol);
        String ruta = MACHINES + "/" + bomba.getId();

        mockMvc.perform(conToken(get(MACHINES), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
        mockMvc.perform(conToken(get(ruta), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.assetCode").value("MAQ-BOMBA-01"));
        mockMvc.perform(conToken(conCuerpo(put(ruta), new UpdateMachineRequest(
                "Nombre distinto", null, null, null, null, MachineStatus.RETIRED
        )), token)).andExpect(status().isForbidden());
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = Role.class, names = {"ROLE_INSPECTOR", "ROLE_MAINTENANCE_TECHNICIAN"})
    @DisplayName("Inspector y técnico pueden filtrar por número de serie y estado")
    void inspectorOTecnico_filtraPorNumeroDeSerieYEstadoPeroNoPorCodigoPatrimonial(Role rol) throws Exception {
        guardarMaquina("MAQ-BOMBA-01", "SN-BOMBA-01", MachineStatus.ACTIVE);
        guardarMaquina("MAQ-MOTOR-01", "SN-MOTOR-01", MachineStatus.RETIRED);
        String token = iniciarSesion(rol);

        mockMvc.perform(conToken(get(MACHINES + "/by-serial-number").param("serialNumber", "sn-bomba"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].serialNumber").value("SN-BOMBA-01"));
        mockMvc.perform(conToken(get(MACHINES + "/by-status").param("status", "ACTIVE"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].assetCode").value("MAQ-BOMBA-01"))
                .andExpect(jsonPath("$.data.content[0].status.code").value("ACTIVE"));
        mockMvc.perform(conToken(get(MACHINES + "/by-asset-code").param("assetCode", "maq-bomba"), token))
                .andExpect(status().isForbidden());
    }

    private Machine guardarMaquina(String codigo, String numeroDeSerie, MachineStatus estado) {
        Machine maquina = new Machine(
                codigo, "Equipo de prueba", null, null, numeroDeSerie, null, FECHA_SERVICIO
        );
        maquina.changeStatus(estado);
        return machineRepository.saveAndFlush(maquina);
    }

    private String iniciarSesion(Role rol) throws Exception {
        userService.createUser(new CreateUserRequest("Ane", null, CORREO, CLAVE, rol));
        MvcResult login = mockMvc.perform(conCuerpo(post("/api/auth/login"), new LoginRequest(CORREO, CLAVE)))
                .andExpect(status().isOk())
                .andReturn();
        String token = JsonPath.read(login.getResponse().getContentAsString(), "$.data.accessToken");
        assertThat(token).isNotBlank();
        return token;
    }

    private static MockHttpServletRequestBuilder conToken(MockHttpServletRequestBuilder peticion, String token) {
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    private MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(cuerpo));
    }

    private enum Conflicto {
        NUMERO_DE_SERIE,
        CODIGO_PATRIMONIAL
    }
}
