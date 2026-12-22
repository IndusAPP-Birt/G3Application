package eus.birtlh.g3.preventive.dto;

import eus.birtlh.g3.preventive.dto.assignment.CreatePreventivePlanAssignmentRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.VENCIMIENTO;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.error;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.sinErrores;

class CreatePreventivePlanAssignmentRequestTest {

    @Test
    @DisplayName("El alta admite un intervalo positivo y cero días de aviso")
    void validarSolicitud_aceptaIntervaloPositivoYDiasDeAvisoCero() {
        sinErrores(new CreatePreventivePlanAssignmentRequest(1L, 2L, 1, 0, VENCIMIENTO));
    }

    @Test
    @DisplayName("El alta detecta IDs inválidos y errores de calendario")
    void validarSolicitud_rechazaIdentificadoresCalendarioOFechaInvalidos() {
        var ausencias = new CreatePreventivePlanAssignmentRequest(null, null, 0, -1, null);
        error(ausencias, "preventivePlanId", "El ID del plan preventivo es obligatorio.");
        error(ausencias, "machineId", "El ID de la máquina es obligatorio.");
        error(ausencias, "intervalDays", "El intervalo entre vencimientos debe ser mayor que cero.");
        error(ausencias, "noticeDays", "Los días de aviso deben ser cero o más.");
        error(ausencias, "nextDueDate", "La fecha del próximo vencimiento es obligatoria.");
        var idsInvalidos = new CreatePreventivePlanAssignmentRequest(0L, -1L, 1, 0, VENCIMIENTO);
        error(idsInvalidos, "preventivePlanId", "El ID debe ser mayor que cero.");
        error(idsInvalidos, "machineId", "El ID debe ser mayor que cero.");
    }
}
