package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.mapper.PreventiveMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static eus.birtlh.g3.preventive.PreventiveTestData.ADMINISTRADOR;
import static eus.birtlh.g3.preventive.PreventiveTestData.INSPECTOR;
import static eus.birtlh.g3.preventive.PreventiveTestData.TRABAJO;
import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.preventivo;
import static eus.birtlh.g3.preventive.PreventiveTestData.usuario;
import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static org.assertj.core.api.Assertions.assertThat;

class PreventiveMapperTest {

    @Test
    @DisplayName("La respuesta conserva los datos históricos del plan y presenta la máquina")
    void convertirPreventivo_exponeLosDatosCopiadosDelPlanYLaMaquina() {
        var preventivo = preventivo();
        preventivo.getPreventivePlanAssignment().getPreventivePlan().changeName("Plan actualizado");
        var respuesta = PreventiveMapper.toResponse(preventivo);
        assertThat(respuesta.planName()).isEqualTo("Revisión");
        assertThat(respuesta.planDescription()).isEqualTo("Comprobar la presión.");
        assertThat(respuesta.preventivePlanAssignment().machine().assetCode()).isEqualTo("BOM-001");
        assertThat(respuesta.assignedInspector()).isNull();
        assertThat(respuesta.assignedByAdministrator()).isNull();
        assertThat(respuesta.dueDate()).isEqualTo(VENCIMIENTO);
    }

    @Test
    @DisplayName("La respuesta incluye los responsables, el estado, las fechas y el informe")
    void convertirPreventivo_conservaElEstadoLasFechasElTrabajoYLosUsuariosAsignados() {
        var preventivo = preventivo();
        preventivo.assignInspector(usuario(10, INSPECTOR, ROLE_INSPECTOR, true),
                usuario(11, ADMINISTRADOR, ROLE_ADMINISTRATOR, true));
        preventivo.start();
        preventivo.recordWorkPerformed(TRABAJO);
        preventivo.complete();
        var respuesta = PreventiveMapper.toResponse(preventivo);
        assertThat(respuesta.status()).isEqualTo(PreventiveStatus.COMPLETED);
        assertThat(respuesta.assignedAt()).isEqualTo(preventivo.getAssignedAt());
        assertThat(respuesta.startedAt()).isEqualTo(preventivo.getStartedAt());
        assertThat(respuesta.completedAt()).isEqualTo(preventivo.getCompletedAt());
        assertThat(respuesta.workPerformed()).isEqualTo(TRABAJO);
        assertThat(respuesta.assignedInspector().email()).isEqualTo(INSPECTOR);
        assertThat(respuesta.assignedByAdministrator().email()).isEqualTo(ADMINISTRADOR);
    }
}
