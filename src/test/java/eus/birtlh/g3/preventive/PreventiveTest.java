package eus.birtlh.g3.preventive;

import eus.birtlh.g3.preventive.exceptions.execution.PreventiveWorkReportRequiredException;
import eus.birtlh.g3.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;

import static eus.birtlh.g3.preventive.PreventiveTestData.ADMINISTRADOR;
import static eus.birtlh.g3.preventive.PreventiveTestData.INSPECTOR;
import static eus.birtlh.g3.preventive.PreventiveTestData.TRABAJO;
import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.plan;
import static eus.birtlh.g3.preventive.PreventiveTestData.preventivo;
import static eus.birtlh.g3.preventive.PreventiveTestData.usuario;
import static eus.birtlh.g3.user.Role.ROLE_ADMINISTRATOR;
import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreventiveTest {

    private Preventive preventivo;
    private User inspector;
    private User administrador;

    @BeforeEach
    void prepararPreventivo() {
        preventivo = preventivo();
        inspector = usuario(10, INSPECTOR, ROLE_INSPECTOR, true);
        administrador = usuario(11, ADMINISTRADOR, ROLE_ADMINISTRATOR, true);
    }

    @Test
    @DisplayName("El preventivo nace pendiente con una copia de los datos del plan")
    void crearPreventivo_iniciaPendienteYCopiaLosDatosDelPlanYElVencimiento() {
        var plan = preventivo.getPreventivePlanAssignment().getPreventivePlan();
        plan.changeName("Nuevo nombre");
        plan.changeDescription("Nueva descripción");
        assertThat(preventivo.getStatus()).isEqualTo(PreventiveStatus.PENDING);
        assertThat(preventivo.getPlanName()).isEqualTo("Revisión");
        assertThat(preventivo.getPlanDescription()).isEqualTo("Comprobar la presión.");
        assertThat(preventivo.getDueDate()).isEqualTo(VENCIMIENTO);
        assertThat(preventivo.getAssignedInspector()).isNull();
    }

    @Test
    @DisplayName("La primera asignación registra al inspector, al administrador y la fecha")
    void asignarInspector_registraElInspectorElAdministradorYLaFecha() {
        preventivo.assignInspector(inspector, administrador);
        assertThat(preventivo.getStatus()).isEqualTo(PreventiveStatus.ASSIGNED);
        assertThat(preventivo.getAssignedInspector()).isSameAs(inspector);
        assertThat(preventivo.getAssignedByAdministrator()).isSameAs(administrador);
        assertThat(preventivo.getAssignedAt()).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    @DisplayName("El traspaso conserva el estado, el inicio y el trabajo previo")
    void reasignarInspector_conservaElEstadoElInicioYElTrabajoPrevio(boolean enProgreso) {
        preventivo.assignInspector(inspector, administrador);
        if (enProgreso) {
            preventivo.start();
            preventivo.recordWorkPerformed(TRABAJO);
        }
        Instant inicio = preventivo.getStartedAt();
        String trabajo = preventivo.getWorkPerformed();
        var nuevoInspector = usuario(12, "leire@example.com", ROLE_INSPECTOR, true);

        preventivo.reassignInspector(nuevoInspector, administrador);

        assertThat(preventivo.getAssignedInspector()).isSameAs(nuevoInspector);
        assertThat(preventivo.getStatus()).isEqualTo(enProgreso ? PreventiveStatus.IN_PROGRESS : PreventiveStatus.ASSIGNED);
        assertThat(preventivo.getStartedAt()).isEqualTo(inicio);
        assertThat(preventivo.getWorkPerformed()).isEqualTo(trabajo);
    }

    @Test
    @DisplayName("El inicio cambia el estado y registra su fecha")
    void iniciarPreventivo_cambiaAEnProgresoYRegistraLaFecha() {
        preventivo.assignInspector(inspector, administrador);
        preventivo.start();
        assertThat(preventivo.getStatus()).isEqualTo(PreventiveStatus.IN_PROGRESS);
        assertThat(preventivo.getStartedAt()).isNotNull();
    }

    @Test
    @DisplayName("La corrección del informe no cambia el estado")
    void registrarTrabajo_actualizaElInformeYConservaElEstado() {
        preventivo.start();
        preventivo.recordWorkPerformed("Informe inicial.");
        preventivo.recordWorkPerformed(TRABAJO);
        assertThat(preventivo.getWorkPerformed()).isEqualTo(TRABAJO);
        assertThat(preventivo.getStatus()).isEqualTo(PreventiveStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("La finalización registra la fecha cuando existe un informe")
    void completarPreventivo_conTrabajoRegistraLaFechaYCambiaACompletado() {
        preventivo.start();
        preventivo.recordWorkPerformed(TRABAJO);
        preventivo.complete();
        assertThat(preventivo.getStatus()).isEqualTo(PreventiveStatus.COMPLETED);
        assertThat(preventivo.getCompletedAt()).isNotNull();
        assertThat(preventivo.getWorkPerformed()).isEqualTo(TRABAJO);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    @DisplayName("Si falta el informe, el preventivo permanece en progreso")
    void completarPreventivo_siFaltaTrabajoConservaElEstadoYLaFechaDeFinalizacion(String trabajo) {
        preventivo.start();
        preventivo.recordWorkPerformed(trabajo);
        assertThatThrownBy(preventivo::complete).isInstanceOf(PreventiveWorkReportRequiredException.class);
        assertThat(preventivo.getStatus()).isEqualTo(PreventiveStatus.IN_PROGRESS);
        assertThat(preventivo.getCompletedAt()).isNull();
    }
}
