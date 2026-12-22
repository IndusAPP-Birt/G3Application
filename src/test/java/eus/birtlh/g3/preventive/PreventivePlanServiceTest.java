package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.preventive.dto.plan.CreatePreventivePlanRequest;
import eus.birtlh.g3.preventive.dto.plan.PreventivePlanResponse;
import eus.birtlh.g3.preventive.dto.plan.UpdatePreventivePlanRequest;
import eus.birtlh.g3.preventive.exceptions.plan.PreventivePlanNotFoundException;
import eus.birtlh.g3.preventive.repository.PreventivePlanRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static eus.birtlh.g3.preventive.PreventiveTestData.datosPersistidos;
import static eus.birtlh.g3.preventive.PreventiveTestData.plan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PreventivePlanServiceTest {

    private final PreventivePlanRepository repositorio = mock(PreventivePlanRepository.class);
    private final FunctionalCodeGenerator generador = mock(FunctionalCodeGenerator.class);
    private final PreventivePlanService servicio = new PreventivePlanService(repositorio, generador);

    @Test
    @DisplayName("El servicio guarda el plan activo con un código PLN")
    void crearPlan_generaCodigoPLNYGuardaUnPlanActivo() {
        when(generador.generate(eq("PLN"), any())).thenReturn("PLN1230001");
        when(repositorio.save(any(PreventivePlan.class))).thenAnswer(
                llamada -> datosPersistidos(llamada.getArgument(0, PreventivePlan.class), 7L));

        var respuesta = servicio.createPreventivePlan(new CreatePreventivePlanRequest(" Revisión ", " Medir presión. "));

        assertThat(respuesta.id()).isEqualTo(7L);
        assertThat(respuesta.preventivePlanCode()).isEqualTo("PLN1230001");
        assertThat(respuesta.name()).isEqualTo("Revisión");
        assertThat(respuesta.description()).isEqualTo("Medir presión.");
        assertThat(respuesta.active()).isTrue();
        verify(repositorio).save(any(PreventivePlan.class));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("El servicio actualiza los datos y la activación del plan")
    void actualizarPlan_modificaLosDatosYLaActivacionDelPlanExistente(boolean activo) {
        var existente = plan();
        if (activo) {
            existente.deactivate();
        }
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        var respuesta = servicio.updatePreventivePlan(1L, new UpdatePreventivePlanRequest("Nuevo plan", null, activo));

        assertThat(respuesta.name()).isEqualTo("Nuevo plan");
        assertThat(respuesta.description()).isNull();
        assertThat(respuesta.active()).isEqualTo(activo);
        assertThat(respuesta.preventivePlanCode()).isEqualTo("PLN0000001");
    }

    @Test
    @DisplayName("Consultar o editar un plan inexistente devuelve el error previsto")
    void consultarOActualizarPlan_siNoExisteDevuelveElErrorEsperado() {
        assertThatThrownBy(() -> servicio.getPreventivePlanById(9L))
                .isInstanceOf(PreventivePlanNotFoundException.class).hasMessageContaining("9");
        assertThatThrownBy(() -> servicio.updatePreventivePlan(9L, new UpdatePreventivePlanRequest("Nuevo", null, true)))
                .isInstanceOf(PreventivePlanNotFoundException.class).hasMessageContaining("9");
        verify(repositorio, never()).save(any(PreventivePlan.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"todos", "codigo", "estado", "nombre"})
    @DisplayName("El listado de planes aplica el filtro, el orden y la paginación")
    void listarPlanes_respetaLosFiltrosElOrdenYLosMetadatosDePaginacion(String filtro) {
        var pagina = PageRequest.of(1, 1, Sort.by("id").descending());
        var resultado = new PageImpl<>(List.of(plan()), pagina, 3);

        var respuesta = switch (filtro) {
            case "todos" -> {
                when(repositorio.findAll(pagina)).thenReturn(resultado);
                yield servicio.getAllPreventivePlans(1, 1);
            }
            case "codigo" -> {
                when(repositorio.findByPreventivePlanCodeContainingIgnoreCase("pLn", pagina)).thenReturn(resultado);
                yield servicio.getPreventivePlansByCode(1, 1, "pLn");
            }
            case "estado" -> {
                when(repositorio.findByActive(false, pagina)).thenReturn(resultado);
                yield servicio.getPreventivePlansByActive(1, 1, false);
            }
            case "nombre" -> {
                when(repositorio.findByNameContainingIgnoreCase("rev", pagina)).thenReturn(resultado);
                yield servicio.getPreventivePlansByName(1, 1, " rev ");
            }
            default -> throw new AssertionError(filtro);
        };

        assertThat(respuesta.page()).isEqualTo(1);
        assertThat(respuesta.size()).isEqualTo(1);
        assertThat(respuesta.totalElements()).isEqualTo(3);
        assertThat(respuesta.totalPages()).isEqualTo(3);
        assertThat(respuesta.content()).extracting(PreventivePlanResponse::preventivePlanCode)
                .containsExactly("PLN0000001");
    }
}
