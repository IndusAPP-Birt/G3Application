package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.auth.config.JwtRolesConverter;
import eus.birtlh.g3.auth.security.RestAccessDeniedHandler;
import eus.birtlh.g3.auth.security.RestAuthenticationEntryPoint;
import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.config.SecurityConfig;
import eus.birtlh.g3.machine.dto.MachineResponse;
import eus.birtlh.g3.preventive.PreventiveGenerationService;
import eus.birtlh.g3.preventive.PreventivePlanAssignmentService;
import eus.birtlh.g3.preventive.PreventivePlanService;
import eus.birtlh.g3.preventive.PreventiveService;
import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.dto.assignment.PreventivePlanAssignmentResponse;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.preventive.dto.plan.PreventivePlanResponse;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.UserSecurityDetailsService;
import eus.birtlh.g3.user.dto.UserResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static eus.birtlh.g3.preventive.PreventiveStatus.ASSIGNED;
import static eus.birtlh.g3.preventive.PreventiveStatus.COMPLETED;
import static eus.birtlh.g3.preventive.PreventiveStatus.PENDING;
import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest({PreventivePlanController.class, PreventivePlanAssignmentController.class, PreventiveController.class})
@Import({SecurityConfig.class, JwtRolesConverter.class, RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
abstract class PreventiveMvcSupport {

    static final String PLANES = "/api/preventive-plans";
    static final String ASIGNACIONES = "/api/preventive-plan-assignments";
    static final String PREVENTIVOS = "/api/preventives";
    static final String ADMINISTRADOR = "admin@example.com";
    static final String INSPECTOR = "ane@example.com";
    static final String TRABAJO = "Se comprobó la presión.";
    static final LocalDate VENCIMIENTO = LocalDate.of(2026, 2, 1);
    static final Instant FECHA = Instant.parse("2026-01-15T10:00:00Z");
    static final PreventivePlanResponse PLAN =
            new PreventivePlanResponse(1L, "PLN0000001", "Revisión", "Comprobar la presión.", true, FECHA, FECHA);
    static final MachineResponse MAQUINA = new MachineResponse(2L, "BOM-001", "Bomba",
            null, null, null, null, LocalDate.of(2020, 1, 1),
            new CatalogOptionResponse("ACTIVE", "Activa"), FECHA, FECHA);
    static final PreventivePlanAssignmentResponse ASIGNACION_DE_PLAN = new PreventivePlanAssignmentResponse(
            3L, "PPA0000001", PLAN, MAQUINA, 30, 5, VENCIMIENTO, true, FECHA, FECHA);

    private static final UserResponse INSPECTOR_ASIGNADO = new UserResponse(10L, "USR0000010", "Ane",
            null, INSPECTOR, new CatalogOptionResponse("ROLE_INSPECTOR", "Inspector"), true, FECHA, FECHA);
    private static final UserResponse ADMINISTRADOR_ASIGNANTE = new UserResponse(11L, "USR0000011", "Mikel",
            null, ADMINISTRADOR, new CatalogOptionResponse("ROLE_ADMINISTRATOR", "Administrador"), true, FECHA, FECHA);

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;

    @MockitoBean
    PreventivePlanService planes;
    @MockitoBean
    PreventivePlanAssignmentService asignaciones;
    @MockitoBean
    PreventiveService preventivos;
    @MockitoBean
    PreventiveGenerationService generador;
    @MockitoBean
    JwtDecoder jwtDecoder;
    @MockitoBean
    UserSecurityDetailsService userSecurityDetailsService;

    MockHttpServletRequestBuilder como(MockHttpServletRequestBuilder peticion, Role rol) {
        String correo = rol == ROLE_ADMINISTRATOR ? ADMINISTRADOR : INSPECTOR;
        String token = "jwt-" + rol.name();
        when(jwtDecoder.decode(token)).thenReturn(Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject(correo)
                .claim("role", rol.name())
                .build());
        return peticion.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }

    MockHttpServletRequestBuilder conCuerpo(MockHttpServletRequestBuilder peticion, Object cuerpo) {
        return peticion.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(cuerpo));
    }

    MockHttpServletRequestBuilder paginada(MockHttpServletRequestBuilder peticion) {
        return peticion.param("page", "1").param("size", "1");
    }

    static <T> PageResponse<T> pagina(T elemento) {
        return new PageResponse<>(List.of(elemento), 1, 1, 3, 3);
    }

    static PreventiveResponse preventivo(PreventiveStatus estado, String trabajo) {
        boolean asignado = estado != PENDING;
        return new PreventiveResponse(4L, "PRV0000001", ASIGNACION_DE_PLAN, PLAN.name(), PLAN.description(),
                asignado ? ADMINISTRADOR_ASIGNANTE : null, asignado ? INSPECTOR_ASIGNADO : null,
                VENCIMIENTO, estado, trabajo, asignado ? FECHA : null,
                asignado && estado != ASSIGNED ? FECHA : null, estado == COMPLETED ? FECHA : null, FECHA, FECHA);
    }

    void comprobarPagina(ResultActions resultado, String campo, String codigo) throws Exception {
        resultado.andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(3))
                .andExpect(jsonPath("$.data.content[0]." + campo).value(codigo));
    }
}
