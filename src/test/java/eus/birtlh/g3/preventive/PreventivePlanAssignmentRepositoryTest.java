package eus.birtlh.g3.preventive;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;

import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreventivePlanAssignmentRepositoryTest extends PreventivePersistenceSupport {

    @Test
    @DisplayName("La asignación conserva sus relaciones y su calendario al persistir")
    void guardarAsignacion_persisteLaPlanificacionYLasRelaciones() {
        var plan = plan("PLN0000001", "Bomba");
        var original = asignacion("PPA0000001", plan, 101);
        entityManager.flush();
        entityManager.clear();
        var guardada = asignaciones.findById(original.getId()).orElseThrow();
        assertThat(guardada.getPreventivePlan().getId()).isEqualTo(plan.getId());
        assertThat(guardada.getMachine().getId()).isEqualTo(101L);
        assertThat(guardada.getIntervalDays()).isEqualTo(30);
        assertThat(guardada.getNoticeDays()).isEqualTo(5);
        assertThat(guardada.getNextDueDate()).isEqualTo(VENCIMIENTO);
        assertThat(guardada.isActive()).isTrue();
        assertThat(guardada.getCreatedAt()).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("La persistencia impide duplicar el código PPA o la pareja de plan y máquina")
    void guardarAsignacion_rechazaUnCodigoDuplicadoOUnaParejaDePlanYMaquinaDuplicada(boolean mismoCodigo) {
        var plan = plan("PLN0000001", "Bomba");
        asignacion("PPA0000001", plan, 101);
        asignaciones.flush();
        assertThatThrownBy(() -> {
            asignacion(mismoCodigo ? "PPA0000001" : "PPA0000002", plan, mismoCodigo ? 102 : 101);
            asignaciones.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La búsqueda parcial de asignaciones por código ignora las mayúsculas")
    void buscarAsignacionesPorCodigo_devuelveCoincidenciasParcialesSinDistinguirMayusculas() {
        var plan = plan("PLN0000001", "Bomba");
        var primera = asignacion("PPA1230001", plan, 101);
        var segunda = asignacion("PPA1230002", plan, 102);
        asignacion("PPA9990001", plan("PLN0000002", "Válvula"), 101);
        var pagina = asignaciones.findByPreventivePlanAssignmentCodeContainingIgnoreCase("pPa123", pagina(0, 1));
        assertThat(pagina.getContent()).extracting(PreventivePlanAssignment::getId).containsExactly(segunda.getId());
        assertThat(pagina.getTotalElements()).isEqualTo(2);
        assertThat(pagina.getTotalPages()).isEqualTo(2);
        assertThat(asignaciones.findByPreventivePlanAssignmentCodeContainingIgnoreCase("pPa123", pagina(1, 1)).getContent())
                .extracting(PreventivePlanAssignment::getId).containsExactly(primera.getId());
        assertThat(asignaciones.findByPreventivePlanAssignmentCodeContainingIgnoreCase("ppa1230001", LISTADO).getContent())
                .extracting(PreventivePlanAssignment::getId).containsExactly(primera.getId());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("El filtro de asignaciones distingue activas e inactivas")
    void filtrarAsignacionesPorActivacion_devuelveSoloLasQueCumplenElCriterio(boolean activa) {
        var plan = plan("PLN0000001", "Bomba");
        var primera = asignacion("PPA0000001", plan, 101);
        var segunda = asignacion("PPA0000002", plan, 102);
        segunda.deactivate();
        assertThat(asignaciones.findByActive(activa, LISTADO).getContent())
                .extracting(PreventivePlanAssignment::getId).containsExactly((activa ? primera : segunda).getId());
    }

    @Test
    @DisplayName("Los filtros por máquina y por plan devuelven sus asignaciones")
    void filtrarAsignacionesPorMaquinaOPlan_devuelveSoloLasRelacionadas() {
        var plan = plan("PLN0000001", "Bomba");
        var primera = asignacion("PPA0000001", plan, 101);
        var segunda = asignacion("PPA0000002", plan, 102);
        var tercera = asignacion("PPA0000003", plan("PLN0000002", "Válvula"), 101);
        assertThat(asignaciones.findByMachineId(101L, LISTADO).getContent())
                .extracting(PreventivePlanAssignment::getId).containsExactly(tercera.getId(), primera.getId());
        assertThat(asignaciones.findByPreventivePlanId(plan.getId(), LISTADO).getContent())
                .extracting(PreventivePlanAssignment::getId).containsExactly(segunda.getId(), primera.getId());
    }
}
