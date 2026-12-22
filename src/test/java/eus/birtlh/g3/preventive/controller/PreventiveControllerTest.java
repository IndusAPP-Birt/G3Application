package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
import eus.birtlh.g3.preventive.dto.execution.RecordPreventiveWorkRequest;
import eus.birtlh.g3.preventive.exceptions.assignment.InspectorNotAssignedToPreventiveException;
import eus.birtlh.g3.preventive.exceptions.execution.InvalidPreventiveStatusTransitionException;
import eus.birtlh.g3.preventive.exceptions.execution.PreventiveNotFoundException;
import eus.birtlh.g3.preventive.exceptions.execution.PreventiveWorkReportRequiredException;
import eus.birtlh.g3.user.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.stream.Stream;

import static eus.birtlh.g3.preventive.PreventiveStatus.ASSIGNED;
import static eus.birtlh.g3.preventive.PreventiveStatus.COMPLETED;
import static eus.birtlh.g3.preventive.PreventiveStatus.IN_PROGRESS;
import static eus.birtlh.g3.preventive.PreventiveStatus.PENDING;
import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PreventiveControllerTest extends PreventiveMvcSupport {

    private static final long ID = 4;
    private static final AssignInspectorToPreventiveRequest ASIGNACION = new AssignInspectorToPreventiveRequest(10L);
    private static final RecordPreventiveWorkRequest INFORME = new RecordPreventiveWorkRequest(TRABAJO);

    @Test
    @DisplayName("La generación manual devuelve el total generado")
    void generarPreventivos_devuelve200ConElTotalGenerado() throws Exception {
        when(generador.generatePendingPreventives()).thenReturn(2);
        mvc.perform(como(post(PREVENTIVOS + "/generate"), ROLE_ADMINISTRATOR)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.generatedCount").value(2));
        verify(generador).generatePendingPreventives();
    }

    @ParameterizedTest
    @ValueSource(strings = {"todos", "codigo", "plan", "estado", "inspector", "vencimiento"})
    @DisplayName("La API de preventivos devuelve páginas con los filtros de administración")
    void listarPreventivos_devuelvePaginasConLosFiltrosAdministrativos(String filtro) throws Exception {
        var respuesta = pagina(preventivo(PENDING, null));
        var peticion = switch (filtro) {
            case "todos" -> {
                when(preventivos.getAllPreventives(1, 1)).thenReturn(respuesta);
                yield get(PREVENTIVOS);
            }
            case "codigo" -> {
                when(preventivos.getPreventivesByCode(1, 1, "prv")).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/by-code").param("code", "prv");
            }
            case "plan" -> {
                when(preventivos.getPreventivesByPreventivePlanId(1, 1, 1L)).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/by-plan/1");
            }
            case "estado" -> {
                when(preventivos.getPreventivesByStatus(1, 1, PENDING)).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/by-status").param("status", "PENDING");
            }
            case "inspector" -> {
                when(preventivos.getPreventivesByAssignedInspectorId(1, 1, 10L)).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/by-inspector/10");
            }
            case "vencimiento" -> {
                when(preventivos.getPreventivesByDueDate(1, 1, VENCIMIENTO, VENCIMIENTO)).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/by-due-date").param("from", VENCIMIENTO.toString()).param("to", VENCIMIENTO.toString());
            }
            default -> throw new AssertionError(filtro);
        };

        comprobarPagina(mvc.perform(como(paginada(peticion), ROLE_ADMINISTRATOR)), "preventiveCode", "PRV0000001");
    }

    @Test
    @DisplayName("La API devuelve el preventivo solicitado o responde 404")
    void consultarPreventivo_devuelveLosDatosO404SiNoExiste() throws Exception {
        when(preventivos.getPreventiveById(ID)).thenReturn(preventivo(PENDING, null));
        when(preventivos.getPreventiveById(99L)).thenThrow(new PreventiveNotFoundException("Preventivo inexistente."));
        mvc.perform(como(get(PREVENTIVOS + "/4"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.preventiveCode").value("PRV0000001"));
        mvc.perform(como(get(PREVENTIVOS + "/99"), ROLE_ADMINISTRATOR))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("Preventivo inexistente."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"listado", "codigo", "estado"})
    @DisplayName("El inspector puede consultar su listado y filtrar por código o estado")
    void consultarMisPreventivos_admiteLasRutasDeListadoCodigoYEstado(String filtro) throws Exception {
        var respuesta = pagina(preventivo(ASSIGNED, null));
        var peticion = switch (filtro) {
            case "listado" -> {
                when(preventivos.getPreventivesByAuthenticatedAssignedInspector(1, 1, INSPECTOR, null)).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/me");
            }
            case "codigo" -> {
                when(preventivos.getPreventivesByAuthenticatedAssignedInspector(1, 1, INSPECTOR, " prv ")).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/me/by-code").param("code", " prv ");
            }
            case "estado" -> {
                when(preventivos.getAssignedPreventivesByStatus(1, 1, INSPECTOR, ASSIGNED)).thenReturn(respuesta);
                yield get(PREVENTIVOS + "/me/by-status").param("status", "ASSIGNED");
            }
            default -> throw new AssertionError(filtro);
        };
        comprobarPagina(mvc.perform(como(paginada(peticion), ROLE_INSPECTOR)), "preventiveCode", "PRV0000001");
    }

    @Test
    @DisplayName("El listado de asignaciones propias usa al administrador autenticado")
    void consultarAsignadosPorMi_usaElAdministradorAutenticado() throws Exception {
        when(preventivos.getPreventivesAssignedByAuthenticatedAdministrator(1, 1, ADMINISTRADOR))
                .thenReturn(pagina(preventivo(ASSIGNED, null)));
        comprobarPagina(mvc.perform(como(paginada(get(PREVENTIVOS + "/assigned-by-me")), ROLE_ADMINISTRATOR)),
                "preventiveCode", "PRV0000001");
        verify(preventivos).getPreventivesAssignedByAuthenticatedAdministrator(1, 1, ADMINISTRADOR);
    }

    @ParameterizedTest
    @MethodSource("peticionesInvalidas")
    @DisplayName("La API de preventivos rechaza los parámetros y cuerpos inválidos")
    void rutasDePreventivos_rechazanIdsPaginacionFiltrosOCuerposInvalidos(
            MockHttpServletRequestBuilder peticion, Role rol
    ) throws Exception {
        mvc.perform(como(peticion, rol)).andExpect(status().isBadRequest());
        verifyNoInteractions(preventivos, generador);
    }

    private static Stream<Arguments> peticionesInvalidas() {
        return Stream.of(
                arguments(get(PREVENTIVOS + "/0"), ROLE_ADMINISTRATOR),
                arguments(get(PREVENTIVOS).param("page", "-1"), ROLE_ADMINISTRATOR),
                arguments(get(PREVENTIVOS + "/me").param("size", "0"), ROLE_INSPECTOR),
                arguments(get(PREVENTIVOS + "/by-code").param("code", " "), ROLE_ADMINISTRATOR),
                arguments(get(PREVENTIVOS + "/me/by-code").param("code", " "), ROLE_INSPECTOR),
                arguments(get(PREVENTIVOS + "/me/by-status").param("status", "INVALIDO"), ROLE_INSPECTOR),
                arguments(get(PREVENTIVOS + "/by-due-date").param("from", "ayer"), ROLE_ADMINISTRATOR),
                arguments(put(PREVENTIVOS + "/4/assignment").contentType(MediaType.APPLICATION_JSON).content("{}"), ROLE_ADMINISTRATOR),
                arguments(put(PREVENTIVOS + "/4/work-performed").contentType(MediaType.APPLICATION_JSON).content("{}"), ROLE_INSPECTOR)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"assignment", "start", "work-performed", "completion"})
    @DisplayName("La asignación y las operaciones de ejecución devuelven el preventivo actualizado")
    void actualizarPreventivo_devuelve200ConLosDatosTrasAsignarIniciarRegistrarOCompletar(String operacion) throws Exception {
        var respuesta = switch (operacion) {
            case "assignment" -> preventivo(ASSIGNED, null);
            case "start" -> preventivo(IN_PROGRESS, null);
            case "work-performed" -> preventivo(IN_PROGRESS, TRABAJO);
            case "completion" -> preventivo(COMPLETED, TRABAJO);
            default -> throw new AssertionError(operacion);
        };
        var peticion = put(PREVENTIVOS + "/4/" + operacion);
        Role rol = ROLE_INSPECTOR;
        switch (operacion) {
            case "assignment" -> {
                rol = ROLE_ADMINISTRATOR;
                conCuerpo(peticion, ASIGNACION);
                when(preventivos.assignInspectorToPreventive(ID, ASIGNACION, ADMINISTRADOR)).thenReturn(respuesta);
            }
            case "start" -> when(preventivos.startPreventive(ID, INSPECTOR)).thenReturn(respuesta);
            case "work-performed" -> {
                conCuerpo(peticion, INFORME);
                when(preventivos.recordWorkPerformed(ID, INFORME, INSPECTOR)).thenReturn(respuesta);
            }
            case "completion" -> when(preventivos.completePreventive(ID, INSPECTOR)).thenReturn(respuesta);
            default -> throw new AssertionError(operacion);
        }

        mvc.perform(como(peticion, rol)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value(respuesta.status().name()))
                .andExpect(jsonPath("$.data.assignedInspector.id").value(10));
    }

    @ParameterizedTest
    @MethodSource("erroresDeEjecucion")
    @DisplayName("El estado HTTP de la finalización depende de la regla incumplida")
    void actualizarPreventivo_devuelveElErrorSegunLaReglaIncumplida(RuntimeException error, int estado) throws Exception {
        when(preventivos.completePreventive(ID, INSPECTOR)).thenThrow(error);
        mvc.perform(como(put(PREVENTIVOS + "/4/completion"), ROLE_INSPECTOR))
                .andExpect(status().is(estado)).andExpect(jsonPath("$.message").value(error.getMessage()));
    }

    private static Stream<Arguments> erroresDeEjecucion() {
        return Stream.of(arguments(new PreventiveWorkReportRequiredException("Trabajo obligatorio."), 400),
                arguments(new InspectorNotAssignedToPreventiveException("Inspector no asignado."), 403),
                arguments(new PreventiveNotFoundException("Preventivo inexistente."), 404),
                arguments(new InvalidPreventiveStatusTransitionException("Transición no válida."), 409));
    }

    @ParameterizedTest
    @MethodSource("permisos")
    @DisplayName("La autorización de preventivos aplica el rol requerido por cada ruta")
    void rutasDePreventivos_aplicanLosPermisosSegunRolYOperacion(
            HttpMethod metodo, String ruta, Role rol, int estado
    ) throws Exception {
        when(preventivos.getAllStatuses()).thenReturn(List.of(new CatalogOptionResponse("PENDING", "Pendiente")));
        var peticion = request(metodo, PREVENTIVOS + ruta);
        mvc.perform(rol == null ? peticion : como(peticion, rol)).andExpect(status().is(estado));
    }

    private static Stream<Arguments> permisos() {
        return Stream.of(arguments(HttpMethod.GET, "", null, 401),
                arguments(HttpMethod.GET, "/by-code", ROLE_INSPECTOR, 403),
                arguments(HttpMethod.GET, "/me", ROLE_ADMINISTRATOR, 403),
                arguments(HttpMethod.GET, "/me/by-code", ROLE_MAINTENANCE_TECHNICIAN, 403),
                arguments(HttpMethod.GET, "/me/by-status", ROLE_MAINTENANCE_TECHNICIAN, 403),
                arguments(HttpMethod.GET, "/assigned-by-me", ROLE_INSPECTOR, 403),
                arguments(HttpMethod.GET, "/statuses", ROLE_ADMINISTRATOR, 200),
                arguments(HttpMethod.GET, "/statuses", ROLE_INSPECTOR, 200),
                arguments(HttpMethod.GET, "/statuses", ROLE_MAINTENANCE_TECHNICIAN, 403),
                arguments(HttpMethod.POST, "/generate", ROLE_INSPECTOR, 403),
                arguments(HttpMethod.PUT, "/4/assignment", ROLE_INSPECTOR, 403),
                arguments(HttpMethod.PUT, "/4/start", ROLE_ADMINISTRATOR, 403),
                arguments(HttpMethod.PUT, "/4/work-performed", ROLE_ADMINISTRATOR, 403),
                arguments(HttpMethod.PUT, "/4/completion", ROLE_ADMINISTRATOR, 403));
    }
}
