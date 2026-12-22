package eus.birtlh.g3.preventive;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreventivePlanRepositoryTest extends PreventivePersistenceSupport {

    @Test
    @DisplayName("La persistencia asigna ID y fechas y rechaza códigos PLN duplicados")
    void guardarPlan_asignaIdYFechasYRechazaUnCodigoDuplicado() {
        PreventivePlan plan = plan("PLN0000001", "Revisión");
        entityManager.flush();
        entityManager.clear();
        var guardado = planes.findById(plan.getId()).orElseThrow();
        assertThat(guardado.getId()).isNotNull();
        assertThat(guardado.getCreatedAt()).isNotNull();
        assertThat(guardado.getUpdatedAt()).isEqualTo(guardado.getCreatedAt());
        assertThatThrownBy(() -> planes.saveAndFlush(new PreventivePlan("PLN0000001", "Duplicado", null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("La búsqueda parcial de planes por código ignora las mayúsculas")
    void buscarPlanesPorCodigo_devuelveCoincidenciasParcialesSinDistinguirMayusculas() {
        var primero = plan("PLN1230001", "Primer plan");
        var segundo = plan("PLN1230002", "Segundo plan");
        plan("PLN9990001", "Otro plan");

        var primera = planes.findByPreventivePlanCodeContainingIgnoreCase("pLn123", pagina(0, 1));
        var segunda = planes.findByPreventivePlanCodeContainingIgnoreCase("pLn123", pagina(1, 1));
        assertThat(primera.getContent()).extracting(PreventivePlan::getId).containsExactly(segundo.getId());
        assertThat(segunda.getContent()).extracting(PreventivePlan::getId).containsExactly(primero.getId());
        assertThat(primera.getTotalElements()).isEqualTo(2);
        assertThat(primera.getTotalPages()).isEqualTo(2);
        assertThat(planes.findByPreventivePlanCodeContainingIgnoreCase("pln1230001", LISTADO).getContent())
                .extracting(PreventivePlan::getId).containsExactly(primero.getId());
    }

    @Test
    @DisplayName("La búsqueda parcial de planes por nombre ignora las mayúsculas")
    void buscarPlanesPorNombre_devuelveCoincidenciasParcialesSinDistinguirMayusculas() {
        var primero = plan("PLN0000001", "Revisión de bomba");
        var segundo = plan("PLN0000002", "Bomba auxiliar");
        plan("PLN0000003", "Compresor");
        assertThat(planes.findByNameContainingIgnoreCase("bOmBa", LISTADO).getContent())
                .extracting(PreventivePlan::getId).containsExactly(segundo.getId(), primero.getId());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("El filtro de planes distingue activos e inactivos")
    void filtrarPlanesPorActivacion_devuelveSoloLosQueCumplenElCriterio(boolean activo) {
        var primero = plan("PLN0000001", "Activo");
        var segundo = plan("PLN0000002", "Inactivo");
        segundo.deactivate();
        assertThat(planes.findByActive(activo, LISTADO).getContent())
                .extracting(PreventivePlan::getId).containsExactly((activo ? primero : segundo).getId());
    }
}
