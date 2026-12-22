package eus.birtlh.g3.preventive.dto;

import eus.birtlh.g3.preventive.dto.execution.AssignInspectorToPreventiveRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.error;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.sinErrores;

class AssignInspectorToPreventiveRequestTest {

    @Test
    @DisplayName("El ID del inspector debe ser mayor que cero")
    void validarSolicitud_aceptaUnIdPositivoYRechazaUnoAusenteONoPositivo() {
        sinErrores(new AssignInspectorToPreventiveRequest(1L));
        error(new AssignInspectorToPreventiveRequest(null), "inspectorId", "El ID del inspector es obligatorio.");
        for (long id : new long[]{0L, -1L}) {
            error(new AssignInspectorToPreventiveRequest(id), "inspectorId", "El ID debe ser mayor que cero.");
        }
    }
}
