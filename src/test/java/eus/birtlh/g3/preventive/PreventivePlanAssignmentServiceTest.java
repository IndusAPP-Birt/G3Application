package eus.birtlh.g3.preventive;

import eus.birtlh.g3.common.FunctionalCodeGenerator;
import eus.birtlh.g3.machine.MachineStatus;
import eus.birtlh.g3.machine.exception.MachineNotActiveException;
import eus.birtlh.g3.machine.exception.MachineNotFoundException;
import eus.birtlh.g3.machine.repository.MachineRepository;
import eus.birtlh.g3.preventive.dto.assignment.CreatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.dto.assignment.PreventivePlanAssignmentResponse;
import eus.birtlh.g3.preventive.dto.assignment.UpdatePreventivePlanAssignmentRequest;
import eus.birtlh.g3.preventive.exceptions.assignment.PreventivePlanAssignmentAlreadyExistsException;
import eus.birtlh.g3.preventive.exceptions.assignment.PreventivePlanAssignmentNotFoundException;
import eus.birtlh.g3.preventive.exceptions.plan.PreventivePlanInactiveException;
import eus.birtlh.g3.preventive.exceptions.plan.PreventivePlanNotFoundException;
import eus.birtlh.g3.preventive.repository.PreventivePlanAssignmentRepository;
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

import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.asignacion;
import static eus.birtlh.g3.preventive.PreventiveTestData.datosPersistidos;
import static eus.birtlh.g3.preventive.PreventiveTestData.maquina;
import static eus.birtlh.g3.preventive.PreventiveTestData.plan;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PreventivePlanAssignmentServiceTest {

    private static final CreatePreventivePlanAssignmentRequest ALTA =
            new CreatePreventivePlanAssignmentRequest(1L, 2L, 30, 5, VENCIMIENTO);

    private final PreventivePlanAssignmentRepository repositorio = mock(PreventivePlanAssignmentRepository.class);
    private final PreventivePlanRepository planes = mock(PreventivePlanRepository.class);
    private final MachineRepository maquinas = mock(MachineRepository.class);
    private final FunctionalCodeGenerator generador = mock(FunctionalCodeGenerator.class);
    private final PreventivePlanAssignmentService servicio =
            new PreventivePlanAssignmentService(repositorio, planes, maquinas, generador);

    @Test
    @DisplayName("El servicio guarda la asignación con un código PPA")
    void crearAsignacion_generaCodigoPPAYGuardaElPlanLaMaquinaYElCalendario() {
        prepararReferencias();
        when(generador.generate(eq("PPA"), any())).thenReturn("PPA1230001");
        when(repositorio.save(any(PreventivePlanAssignment.class))).thenAnswer(
                llamada -> datosPersistidos(llamada.getArgument(0, PreventivePlanAssignment.class), 3L));

        var respuesta = servicio.createPreventivePlanAssignment(ALTA);

        assertThat(respuesta.preventivePlanAssignmentCode()).isEqualTo("PPA1230001");
        assertThat(respuesta.preventivePlan().id()).isEqualTo(1L);
        assertThat(respuesta.machine().id()).isEqualTo(2L);
        assertThat(respuesta.intervalDays()).isEqualTo(30);
        assertThat(respuesta.noticeDays()).isEqualTo(5);
        assertThat(respuesta.nextDueDate()).isEqualTo(VENCIMIENTO);
        assertThat(respuesta.active()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"plan inexistente", "plan inactivo", "maquina inexistente", "maquina inactiva"})
    @DisplayName("El alta de una asignación exige un plan y una máquina existentes y activos")
    void crearAsignacion_rechazaReferenciasInexistentesOInactivas(String caso) {
        var plan = plan();
        if (caso.equals("plan inactivo")) {
            plan.deactivate();
        }
        when(planes.findById(1L)).thenReturn(caso.equals("plan inexistente") ? Optional.empty() : Optional.of(plan));
        when(maquinas.findById(2L)).thenReturn(caso.equals("maquina inexistente") ? Optional.empty()
                : Optional.of(maquina(MachineStatus.INACTIVE)));
        Class<? extends RuntimeException> error = switch (caso) {
            case "plan inexistente" -> PreventivePlanNotFoundException.class;
            case "plan inactivo" -> PreventivePlanInactiveException.class;
            case "maquina inexistente" -> MachineNotFoundException.class;
            case "maquina inactiva" -> MachineNotActiveException.class;
            default -> throw new AssertionError(caso);
        };

        assertThatThrownBy(() -> servicio.createPreventivePlanAssignment(ALTA)).isInstanceOf(error);
        verifyNoInteractions(repositorio, generador);
    }

    @Test
    @DisplayName("Una pareja de plan y máquina solo puede tener una asignación")
    void crearAsignacion_rechazaUnaParejaDePlanYMaquinaYaAsignadaAunqueEsteDesactivada() {
        prepararReferencias();
        when(repositorio.existsByPreventivePlanIdAndMachineId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.createPreventivePlanAssignment(ALTA))
                .isInstanceOf(PreventivePlanAssignmentAlreadyExistsException.class);
        verify(repositorio, never()).save(any(PreventivePlanAssignment.class));
        verifyNoInteractions(generador);
    }

    @Test
    @DisplayName("La actualización cambia el calendario y conserva las relaciones")
    void actualizarAsignacion_reprogramaElCalendarioYConservaElPlanYLaMaquina() {
        var asignacion = asignacion();
        asignacion.deactivate();
        when(repositorio.findById(3L)).thenReturn(Optional.of(asignacion));

        var respuesta = servicio.updatePreventivePlanAssignment(3L, cambios(true));

        assertThat(respuesta.intervalDays()).isEqualTo(60);
        assertThat(respuesta.noticeDays()).isEqualTo(0);
        assertThat(respuesta.nextDueDate()).isEqualTo(VENCIMIENTO.plusDays(2));
        assertThat(respuesta.active()).isTrue();
        assertThat(respuesta.preventivePlan().id()).isEqualTo(1L);
        assertThat(respuesta.machine().id()).isEqualTo(2L);
        assertThat(respuesta.preventivePlanAssignmentCode()).isEqualTo("PPA0000001");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("La activación exige un plan y una máquina activos")
    void actualizarAsignacion_rechazaLaActivacionConPlanOMaquinaInactivos(boolean planInactivo) {
        var asignacion = asignacionNoElegible(planInactivo);
        asignacion.deactivate();
        when(repositorio.findById(3L)).thenReturn(Optional.of(asignacion));

        assertThatThrownBy(() -> servicio.updatePreventivePlanAssignment(3L, cambios(true)))
                .isInstanceOf(planInactivo ? PreventivePlanInactiveException.class : MachineNotActiveException.class);
        assertThat(asignacion.isActive()).isFalse();
        assertThat(asignacion.getNextDueDate()).isEqualTo(VENCIMIENTO);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("La desactivación admite un plan o una máquina inactivos")
    void actualizarAsignacion_permiteDesactivarConPlanOMaquinaInactivos(boolean planInactivo) {
        var asignacion = asignacionNoElegible(planInactivo);
        when(repositorio.findById(3L)).thenReturn(Optional.of(asignacion));

        var respuesta = servicio.updatePreventivePlanAssignment(3L, cambios(false));

        assertThat(respuesta.active()).isFalse();
        assertThat(respuesta.nextDueDate()).isEqualTo(VENCIMIENTO.plusDays(2));
    }

    @Test
    @DisplayName("Consultar o editar una asignación inexistente devuelve el error previsto")
    void consultarOActualizarAsignacion_siNoExisteDevuelveElErrorEsperado() {
        assertThatThrownBy(() -> servicio.getPreventivePlanAssignmentById(9L))
                .isInstanceOf(PreventivePlanAssignmentNotFoundException.class).hasMessageContaining("9");
        assertThatThrownBy(() -> servicio.updatePreventivePlanAssignment(9L, cambios(true)))
                .isInstanceOf(PreventivePlanAssignmentNotFoundException.class).hasMessageContaining("9");
    }

    @ParameterizedTest
    @ValueSource(strings = {"todas", "codigo", "estado", "maquina", "plan"})
    @DisplayName("El listado de asignaciones aplica el filtro, el orden y la paginación")
    void listarAsignaciones_respetaLosFiltrosElOrdenYLosMetadatosDePaginacion(String filtro) {
        var pagina = PageRequest.of(1, 1, Sort.by("id").descending());
        var resultado = new PageImpl<>(List.of(asignacion()), pagina, 3);

        var respuesta = switch (filtro) {
            case "todas" -> {
                when(repositorio.findAll(pagina)).thenReturn(resultado);
                yield servicio.getAllPreventivePlanAssignments(1, 1);
            }
            case "codigo" -> {
                when(repositorio.findByPreventivePlanAssignmentCodeContainingIgnoreCase("ppa", pagina)).thenReturn(resultado);
                yield servicio.getPreventivePlanAssignmentsByCode(1, 1, " ppa ");
            }
            case "estado" -> {
                when(repositorio.findByActive(true, pagina)).thenReturn(resultado);
                yield servicio.getPreventivePlanAssignmentsByActive(1, 1, true);
            }
            case "maquina" -> {
                when(repositorio.findByMachineId(2L, pagina)).thenReturn(resultado);
                yield servicio.getPreventivePlanAssignmentsByMachineId(1, 1, 2L);
            }
            case "plan" -> {
                when(repositorio.findByPreventivePlanId(1L, pagina)).thenReturn(resultado);
                yield servicio.getPreventivePlanAssignmentsByPreventivePlanId(1, 1, 1L);
            }
            default -> throw new AssertionError(filtro);
        };

        assertThat(respuesta.page()).isEqualTo(1);
        assertThat(respuesta.size()).isEqualTo(1);
        assertThat(respuesta.totalElements()).isEqualTo(3);
        assertThat(respuesta.totalPages()).isEqualTo(3);
        assertThat(respuesta.content()).extracting(PreventivePlanAssignmentResponse::preventivePlanAssignmentCode)
                .containsExactly("PPA0000001");
    }

    private void prepararReferencias() {
        when(planes.findById(1L)).thenReturn(Optional.of(plan()));
        when(maquinas.findById(2L)).thenReturn(Optional.of(maquina(MachineStatus.ACTIVE)));
    }

    private PreventivePlanAssignment asignacionNoElegible(boolean planInactivo) {
        var plan = plan();
        if (planInactivo) {
            plan.deactivate();
        }
        return datosPersistidos(new PreventivePlanAssignment("PPA0000001", plan,
                maquina(planInactivo ? MachineStatus.ACTIVE : MachineStatus.INACTIVE), 30, 5, VENCIMIENTO), 3L);
    }

    private UpdatePreventivePlanAssignmentRequest cambios(boolean activa) {
        return new UpdatePreventivePlanAssignmentRequest(60, 0, VENCIMIENTO.plusDays(2), activa);
    }
}
