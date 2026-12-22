package eus.birtlh.g3.preventive.dto;

import eus.birtlh.g3.preventive.dto.plan.UpdatePreventivePlanRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.error;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.sinErrores;
import static org.assertj.core.api.Assertions.assertThat;

class UpdatePreventivePlanRequestTest {

    @Test
    @DisplayName("La edición recorta los textos y conserva la activación solicitada")
    void crearSolicitud_recortaLosTextosYConservaLaActivacion() {
        var solicitud = new UpdatePreventivePlanRequest("  Revisión  ", " Medir presión. ", false);
        assertThat(solicitud.name()).isEqualTo("Revisión");
        assertThat(solicitud.description()).isEqualTo("Medir presión.");
        assertThat(solicitud.active()).isFalse();
        sinErrores(solicitud);
    }

    @Test
    @DisplayName("La edición rechaza los textos inválidos y la activación ausente")
    void validarSolicitud_rechazaTextosInvalidosOActivacionAusente() {
        var solicitud = new UpdatePreventivePlanRequest(" ", "D".repeat(1001), null);
        error(solicitud, "name", "El nombre es obligatorio.");
        error(solicitud, "description", "La descripción no puede superar los 1000 caracteres.");
        error(solicitud, "active", "El estado de activación del plan es obligatorio.");
        error(new UpdatePreventivePlanRequest("N".repeat(151), null, true), "name",
                "El nombre debe tener entre 2 y 150 caracteres.");
    }
}
