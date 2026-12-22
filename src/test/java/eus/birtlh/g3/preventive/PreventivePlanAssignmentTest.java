package eus.birtlh.g3.preventive;

import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.MachineStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static eus.birtlh.g3.preventive.PreventiveTestData.VENCIMIENTO;
import static eus.birtlh.g3.preventive.PreventiveTestData.asignacion;
import static eus.birtlh.g3.preventive.PreventiveTestData.maquina;
import static eus.birtlh.g3.preventive.PreventiveTestData.plan;
import static org.assertj.core.api.Assertions.assertThat;

class PreventivePlanAssignmentTest {

    @Test
    @DisplayName("La asignación nace activa con su plan, máquina y calendario")
    void crearAsignacion_conservaElPlanLaMaquinaYElCalendarioEIniciaActiva() {
        PreventivePlan plan = plan();
        Machine maquina = maquina(MachineStatus.ACTIVE);
        var asignacion = new PreventivePlanAssignment("PPA0000001", plan, maquina, 30, 5, VENCIMIENTO);
        assertThat(asignacion.getPreventivePlanAssignmentCode()).isEqualTo("PPA0000001");
        assertThat(asignacion.getPreventivePlan()).isSameAs(plan);
        assertThat(asignacion.getMachine()).isSameAs(maquina);
        assertThat(asignacion.getIntervalDays()).isEqualTo(30);
        assertThat(asignacion.getNoticeDays()).isEqualTo(5);
        assertThat(asignacion.getNextDueDate()).isEqualTo(VENCIMIENTO);
        assertThat(asignacion.isActive()).isTrue();
    }

    @Test
    @DisplayName("La edición actualiza el intervalo, el aviso y el próximo vencimiento")
    void editarCalendario_reprogramaLaFechaYActualizaElIntervaloYLosDiasDeAviso() {
        var asignacion = asignacion();
        asignacion.changeIntervalDays(15);
        asignacion.changeNoticeDays(0);
        asignacion.scheduleNextDueDate(VENCIMIENTO.plusDays(2));
        assertThat(asignacion.getIntervalDays()).isEqualTo(15);
        assertThat(asignacion.getNoticeDays()).isZero();
        assertThat(asignacion.getNextDueDate()).isEqualTo(VENCIMIENTO.plusDays(2));
    }

    @Test
    @DisplayName("La fecha de generación se adelanta según los días de aviso")
    void calcularPrimeraFechaElegible_restaLosDiasDeAvisoAlVencimiento() {
        var asignacion = asignacion();
        assertThat(asignacion.firstEligibleGenerationDate()).isEqualTo(VENCIMIENTO.minusDays(5));
        asignacion.changeNoticeDays(0);
        assertThat(asignacion.firstEligibleGenerationDate()).isEqualTo(VENCIMIENTO);
    }

    @Test
    @DisplayName("El vencimiento avanza un intervalo desde la fecha anterior")
    void avanzarVencimiento_sumaElIntervaloAlVencimientoAnterior() {
        var asignacion = asignacion();
        asignacion.advanceNextDueDate();
        assertThat(asignacion.getNextDueDate()).isEqualTo(VENCIMIENTO.plusDays(30));
    }

    @ParameterizedTest
    @CsvSource({"true,true,ACTIVE,true", "false,true,ACTIVE,false", "true,false,ACTIVE,false",
            "true,true,INACTIVE,false", "true,true,RETIRED,false"})
    @DisplayName("La generación exige que la asignación, el plan y la máquina estén activos")
    void habilitarGeneracion_requiereAsignacionYPlanActivosYMaquinaActiva(
            boolean activa, boolean planActivo, MachineStatus estado, boolean elegible
    ) {
        PreventivePlan plan = plan();
        if (!planActivo) {
            plan.deactivate();
        }
        var asignacion = new PreventivePlanAssignment("PPA0000001", plan, maquina(estado), 30, 5, VENCIMIENTO);
        if (!activa) {
            asignacion.deactivate();
        }
        assertThat(asignacion.isGenerationEnabled()).isEqualTo(elegible);
    }
}
