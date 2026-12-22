package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.mapper.PreventivePlanAssignmentMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.asignacion;
import static org.assertj.core.api.Assertions.assertThat;

class PreventivePlanAssignmentMapperTest {

    @Test
    @DisplayName("La respuesta de la asignación incluye sus relaciones y su calendario")
    void convertirAsignacion_exponeElPlanLaMaquinaElCalendarioYLaActivacion() {
        var respuesta = PreventivePlanAssignmentMapper.toResponse(asignacion());
        assertThat(respuesta.preventivePlanAssignmentCode()).isEqualTo("PPA0000001");
        assertThat(respuesta.preventivePlan().preventivePlanCode()).isEqualTo("PLN0000001");
        assertThat(respuesta.machine().assetCode()).isEqualTo("BOM-001");
        assertThat(respuesta.intervalDays()).isEqualTo(30);
        assertThat(respuesta.noticeDays()).isEqualTo(5);
        assertThat(respuesta.nextDueDate()).isEqualTo(VENCIMIENTO);
        assertThat(respuesta.active()).isTrue();
    }
}
