package eus.birtlh.g3.preventive.controller;

import eus.birtlh.g3.preventive.dto.plan.CreatePreventivePlanRequest;
import eus.birtlh.g3.preventive.dto.plan.PreventivePlanResponse;
import eus.birtlh.g3.preventive.dto.plan.UpdatePreventivePlanRequest;
import eus.birtlh.g3.preventive.exceptions.plan.PreventivePlanNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.stream.Stream;

import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PreventivePlanControllerTest extends PreventiveMvcSupport {

    @ParameterizedTest
    @ValueSource(strings = {"todos", "codigo", "nombre", "estado"})
    @DisplayName("La API de planes devuelve páginas por código, nombre y activación")
    void listarPlanes_devuelveUnaPaginaYAplicaLosFiltrosDeCodigoNombreYEstado(String filtro) throws Exception {
        var respuesta = pagina(PLAN);
        var peticion = switch (filtro) {
            case "todos" -> {
                when(planes.getAllPreventivePlans(1, 1)).thenReturn(respuesta);
                yield get(PLANES);
            }
            case "codigo" -> {
                when(planes.getPreventivePlansByCode(1, 1, "pln")).thenReturn(respuesta);
                yield get(PLANES + "/by-code").param("code", "pln");
            }
            case "nombre" -> {
                when(planes.getPreventivePlansByName(1, 1, "rev")).thenReturn(respuesta);
                yield get(PLANES + "/by-name").param("name", "rev");
            }
            case "estado" -> {
                when(planes.getPreventivePlansByActive(1, 1, true)).thenReturn(respuesta);
                yield get(PLANES + "/by-status").param("active", "true");
            }
            default -> throw new AssertionError(filtro);
        };
        comprobarPagina(mvc.perform(como(paginada(peticion), ROLE_ADMINISTRATOR)), "preventivePlanCode", "PLN0000001");
    }

    @Test
    @DisplayName("La API devuelve el plan solicitado o responde 404")
    void consultarPlan_devuelveLosDatosO404SiNoExiste() throws Exception {
        when(planes.getPreventivePlanById(1L)).thenReturn(PLAN);
        when(planes.getPreventivePlanById(9L)).thenThrow(new PreventivePlanNotFoundException("Plan inexistente."));
        mvc.perform(como(get(PLANES + "/1"), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.preventivePlanCode").value("PLN0000001"));
        mvc.perform(como(get(PLANES + "/9"), ROLE_ADMINISTRATOR))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("Plan inexistente."));
    }

    @Test
    @DisplayName("Crear un plan devuelve 201 y la ubicación del detalle")
    void crearPlan_devuelve201ConElPlanYLaCabeceraLocation() throws Exception {
        var solicitud = new CreatePreventivePlanRequest("Revisión", null);
        when(planes.createPreventivePlan(solicitud)).thenReturn(PLAN);
        mvc.perform(como(conCuerpo(post(PLANES), solicitud), ROLE_ADMINISTRATOR))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith(PLANES + "/1")))
                .andExpect(jsonPath("$.data.preventivePlanCode").value("PLN0000001"));
    }

    @Test
    @DisplayName("Editar un plan devuelve 200 con los datos actualizados")
    void actualizarPlan_devuelve200ConLosDatosActualizados() throws Exception {
        var solicitud = new UpdatePreventivePlanRequest("Nuevo plan", null, false);
        var actualizado = new PreventivePlanResponse(1L, "PLN0000001", "Nuevo plan", null, false, FECHA, FECHA);
        when(planes.updatePreventivePlan(1L, solicitud)).thenReturn(actualizado);
        mvc.perform(como(conCuerpo(put(PLANES + "/1"), solicitud), ROLE_ADMINISTRATOR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Nuevo plan"))
                .andExpect(jsonPath("$.data.active").value(false));
    }

    @ParameterizedTest
    @MethodSource("peticionesInvalidas")
    @DisplayName("La API de planes rechaza los parámetros y cuerpos inválidos")
    void rutasDePlanes_rechazanIdsPaginacionFiltrosOCuerposInvalidos(MockHttpServletRequestBuilder peticion) throws Exception {
        mvc.perform(como(peticion, ROLE_ADMINISTRATOR)).andExpect(status().isBadRequest());
        verifyNoInteractions(planes);
    }

    private static Stream<MockHttpServletRequestBuilder> peticionesInvalidas() {
        return Stream.of(get(PLANES + "/0"), get(PLANES).param("page", "-1"), get(PLANES).param("size", "0"),
                get(PLANES + "/by-code").param("code", " "), get(PLANES + "/by-name"),
                get(PLANES + "/by-status").param("active", "otro"),
                post(PLANES).contentType(MediaType.APPLICATION_JSON).content("{}"),
                put(PLANES + "/1").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Plan\"}"));
    }

    @Test
    @DisplayName("Las rutas de planes exigen autenticación y rol de administrador")
    void rutasDePlanes_exigenAutenticacionYRolAdministrador() throws Exception {
        for (var peticion : new MockHttpServletRequestBuilder[]{get(PLANES), post(PLANES), put(PLANES + "/1")}) {
            mvc.perform(peticion).andExpect(status().isUnauthorized());
            mvc.perform(como(peticion, ROLE_INSPECTOR)).andExpect(status().isForbidden());
        }
        verifyNoInteractions(planes);
    }
}
