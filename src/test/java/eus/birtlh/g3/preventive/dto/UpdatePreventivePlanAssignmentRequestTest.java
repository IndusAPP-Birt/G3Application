package eus.birtlh.g3.preventive.dto;

import eus.birtlh.g3.preventive.dto.assignment.UpdatePreventivePlanAssignmentRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.VENCIMIENTO;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.error;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.sinErrores;

class UpdatePreventivePlanAssignmentRequestTest {

    @Test
    @DisplayName("La edición admite activar o desactivar con un calendario válido")
    void validarSolicitud_aceptaLosDosValoresDeActivacionConCalendarioValido() {
        sinErrores(new UpdatePreventivePlanAssignmentRequest(1, 0, VENCIMIENTO, true));
        sinErrores(new UpdatePreventivePlanAssignmentRequest(30, 5, VENCIMIENTO, false));
    }

    @Test
    @DisplayName("La edición detecta un calendario inválido o la activación ausente")
    void validarSolicitud_rechazaCalendarioInvalidoOActivacionAusente() {
        var solicitud = new UpdatePreventivePlanAssignmentRequest(0, -1, null, null);
        error(solicitud, "intervalDays", "El intervalo entre vencimientos debe ser mayor que cero.");
        error(solicitud, "noticeDays", "Los días de aviso deben ser cero o más.");
        error(solicitud, "nextDueDate", "La fecha del próximo vencimiento es obligatoria.");
        error(solicitud, "active", "El estado de activación de la asignación es obligatorio.");
    }
}
