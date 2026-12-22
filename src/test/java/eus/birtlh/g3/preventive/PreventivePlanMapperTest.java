package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.mapper.PreventivePlanMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static eus.birtlh.g3.preventive.PreventiveTestData.FECHA;
import static eus.birtlh.g3.preventive.PreventiveTestData.plan;
import static org.assertj.core.api.Assertions.assertThat;

class PreventivePlanMapperTest {

    @Test
    @DisplayName("La respuesta del plan incluye su código, activación y fechas")
    void convertirPlan_exponeElCodigoLosTextosLaActivacionYLasFechas() {
        var plan = plan();
        plan.deactivate();
        var respuesta = PreventivePlanMapper.toResponse(plan);
        assertThat(respuesta.id()).isEqualTo(1L);
        assertThat(respuesta.preventivePlanCode()).isEqualTo("PLN0000001");
        assertThat(respuesta.name()).isEqualTo("Revisión");
        assertThat(respuesta.description()).isEqualTo("Comprobar la presión.");
        assertThat(respuesta.active()).isFalse();
        assertThat(respuesta.createdAt()).isEqualTo(FECHA);
        assertThat(respuesta.updatedAt()).isEqualTo(FECHA);
    }
}
