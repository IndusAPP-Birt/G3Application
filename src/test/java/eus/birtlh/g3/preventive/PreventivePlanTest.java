package eus.birtlh.g3.preventive;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PreventivePlanTest {

    @Test
    @DisplayName("El plan nuevo conserva sus datos y queda activo")
    void crearPlan_conservaElCodigoElNombreYLaDescripcionEIniciaActivo() {
        PreventivePlan plan = new PreventivePlan("PLN0000001", "Revisión", "Medir la presión.");
        assertThat(plan.getPreventivePlanCode()).isEqualTo("PLN0000001");
        assertThat(plan.getName()).isEqualTo("Revisión");
        assertThat(plan.getDescription()).isEqualTo("Medir la presión.");
        assertThat(plan.isActive()).isTrue();
    }

    @Test
    @DisplayName("El plan cambia sus datos y su activación sin perder el código")
    void modificarPlan_actualizaLosDatosYLaActivacionSinCambiarElCodigo() {
        PreventivePlan plan = PreventiveTestData.plan();
        plan.changeName("Inspección");
        plan.changeDescription(null);
        plan.deactivate();
        assertThat(plan.isActive()).isFalse();
        plan.activate();
        assertThat(plan.isActive()).isTrue();
        assertThat(plan.getName()).isEqualTo("Inspección");
        assertThat(plan.getDescription()).isNull();
        assertThat(plan.getPreventivePlanCode()).isEqualTo("PLN0000001");
    }
}
