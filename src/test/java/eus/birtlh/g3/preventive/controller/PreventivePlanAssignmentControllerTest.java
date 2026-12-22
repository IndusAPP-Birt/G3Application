package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.machine.exception.MachineNotActiveException;
import eus.birtlh.g3.preventive.dto.assignment.CreatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.dto.assignment.PreventivePlanAssignmentResponse;
import eus.birtlh.g3.preventive.dto.assignment.UpdatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.exceptions.assignment.PreventivePlanAssignmentAlreadyExistsException;
import eus.birtlh.g3.preventive.exceptions.assignment.PreventivePlanAssignmentNotFoundException;
import eus.birtlh.g3.preventive.exceptions.plan.PreventivePlanInactiveException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.stream.Stream;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_MAINTENANCE_TECHNICIAN;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PreventivePlanAssignmentControllerTest extends PreventiveMvcSupport {

    private static final CreatePreventivePlanAssignmentRequest ALTA =
            new CreatePreventivePlanAssignmentRequest(1L, 2L, 30, 5, VENCIMIENTO);

    @ParameterizedTest
    @ValueSource(strings = {"todas", "codigo", "estado", "maquina", "plan"})
    @DisplayName("La API de asignaciones devuelve páginas con cada filtro")
    void listarAsignaciones_devuelvePaginasPorCodigoEstadoMaquinaOPlan(String filtro) throws Exception {
        var respuesta = pagina(ASIGNACION_DE_PLAN);
        var peticion = switch (filtro) {
            case "todas" -> {
                when(asignaciones.getAllPreventivePlanAssignments(1, 1)).thenReturn(respuesta);
                yield get(ASIGNACIONES);
            }
            case "codigo" -> {
                when(asignaciones.getPreventivePlanAssignmentsByCode(1, 1, "ppa")).thenReturn(respuesta);
                yield get(ASIGNACIONES + "/by-code").param("code", "ppa");
            }
            case "estado" -> {
                when(asignaciones.getPreventivePlanAssignmentsByActive(1, 1, true)).thenReturn(respuesta);
                yield get(ASIGNACIONES + "/by-status").param("active", "true");
            }
            case "maquina" -> {
                when(asignaciones.getPreventivePlanAssignmentsByMachineId(1, 1, 2L)).thenReturn(respuesta);
                yield get(ASIGNACIONES + "/by-machine/2");
            }
            case "plan" -> {
                when(asignaciones.getPreventivePlanAssignmentsByPreventivePlanId(1, 1, 1L)).thenReturn(respuesta);
                yield get(ASIGNACIONES + "/by-preventive-plan/1");
            }
            default -> throw new AssertionError(filtro);
        };
        comprobarPagina(mvc.perform(como(paginada(peticion), ROLE_ADMINISTRATOR)),
                "preventivePlanAssignmentCode", "PPA0000001");
    }

    @Test
    @DisplayName("La API devuelve la asignación solicitada o responde 404")
    void consultarAsignacion_devuelveLosDatosO404SiNoExiste() throws Exception {
        when(asignaciones.getPreventivePlanAssignmentById(3L)).thenReturn(ASIGNACION_DE_PLAN);
        when(asignaciones.getPreventivePlanAssignmentById(9L))
                .thenThrow(new PreventivePlanAssignmentNotFoundException("Asignación inexistente."));
        mvc.perform(como(get(ASIGNACIONES + "/3"), ROLE_ADMINISTRATOR)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.preventivePlanAssignmentCode").value("PPA0000001"));
        mvc.perform(como(get(ASIGNACIONES + "/9"), ROLE_ADMINISTRATOR)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Asignación inexistente."));
    }

    @Test
    @DisplayName("Crear una asignación devuelve 201 y la ubicación del detalle")
    void crearAsignacion_devuelve201ConLaAsignacionYLaCabeceraLocation() throws Exception {
        when(asignaciones.createPreventivePlanAssignment(ALTA)).thenReturn(ASIGNACION_DE_PLAN);
        mvc.perform(como(conCuerpo(post(ASIGNACIONES), ALTA), ROLE_ADMINISTRATOR)).andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith(ASIGNACIONES + "/3")))
                .andExpect(jsonPath("$.data.preventivePlanAssignmentCode").value("PPA0000001"));
    }

    @Test
    @DisplayName("Editar una asignación devuelve 200 con el calendario actualizado")
    void actualizarAsignacion_devuelve200ConElCalendarioYLaActivacionActualizados() throws Exception {
        var solicitud = new UpdatePreventivePlanAssignmentRequest(45, 0, VENCIMIENTO.plusDays(2), false);
        var actualizada = new PreventivePlanAssignmentResponse(3L, "PPA0000001", PLAN, MAQUINA,
                45, 0, VENCIMIENTO.plusDays(2), false, FECHA, FECHA);
        when(asignaciones.updatePreventivePlanAssignment(3L, solicitud)).thenReturn(actualizada);
        mvc.perform(como(conCuerpo(put(ASIGNACIONES + "/3"), solicitud), ROLE_ADMINISTRATOR)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.intervalDays").value(45))
                .andExpect(jsonPath("$.data.noticeDays").value(0))
                .andExpect(jsonPath("$.data.nextDueDate").value("2026-02-03"))
                .andExpect(jsonPath("$.data.active").value(false));
    }

    @ParameterizedTest
    @MethodSource("peticionesInvalidas")
    @DisplayName("La API de asignaciones rechaza los parámetros y cuerpos inválidos")
    void rutasDeAsignaciones_rechazanIdsPaginacionFiltrosOCuerposInvalidos(MockHttpServletRequestBuilder peticion) throws Exception {
        mvc.perform(como(peticion, ROLE_ADMINISTRATOR)).andExpect(status().isBadRequest());
        verifyNoInteractions(asignaciones);
    }

    private static Stream<MockHttpServletRequestBuilder> peticionesInvalidas() {
        return Stream.of(get(ASIGNACIONES + "/0"), get(ASIGNACIONES + "/by-machine/0"), get(ASIGNACIONES + "/by-preventive-plan/0"),
                get(ASIGNACIONES).param("page", "-1"), get(ASIGNACIONES).param("size", "0"),
                get(ASIGNACIONES + "/by-code").param("code", " "), get(ASIGNACIONES + "/by-status").param("active", "otro"),
                post(ASIGNACIONES).contentType(MediaType.APPLICATION_JSON).content("{}"),
                put(ASIGNACIONES + "/3").contentType(MediaType.APPLICATION_JSON).content("{}"));
    }

    @ParameterizedTest
    @MethodSource("conflictos")
    @DisplayName("Las reglas de activación y unicidad se traducen en HTTP 409")
    void rutasDeAsignaciones_devuelvenConflictoParaLasReglasDeActivacionOUnicidad(RuntimeException error) throws Exception {
        when(asignaciones.createPreventivePlanAssignment(ALTA)).thenThrow(error);
        mvc.perform(como(conCuerpo(post(ASIGNACIONES), ALTA), ROLE_ADMINISTRATOR))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value(error.getMessage()));
    }

    private static Stream<RuntimeException> conflictos() {
        return Stream.of(new PreventivePlanInactiveException("Plan inactivo."),
                new MachineNotActiveException("Máquina inactiva."),
                new PreventivePlanAssignmentAlreadyExistsException("Asignación duplicada."));
    }

    @Test
    @DisplayName("Las rutas de asignaciones exigen autenticación y rol de administrador")
    void rutasDeAsignaciones_exigenAutenticacionYRolAdministrador() throws Exception {
        for (var peticion : new MockHttpServletRequestBuilder[]{get(ASIGNACIONES), post(ASIGNACIONES), put(ASIGNACIONES + "/3")}) {
            mvc.perform(peticion).andExpect(status().isUnauthorized());
            mvc.perform(como(peticion, ROLE_MAINTENANCE_TECHNICIAN)).andExpect(status().isForbidden());
        }
        verifyNoInteractions(asignaciones);
    }
}
