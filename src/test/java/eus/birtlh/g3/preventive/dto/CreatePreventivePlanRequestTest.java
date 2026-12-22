package eus.birtlh.g3.preventive.dto;

import eus.birtlh.g3.preventive.dto.plan.CreatePreventivePlanRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.error;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.sinErrores;
import static org.assertj.core.api.Assertions.assertThat;

class CreatePreventivePlanRequestTest {

    @Test
    @DisplayName("El alta del plan recorta el nombre y la descripción")
    void crearSolicitud_recortaElNombreYLaDescripcion() {
        var solicitud = new CreatePreventivePlanRequest("  Revisión   ", "  Medir presión. ");
        assertThat(solicitud.name()).isEqualTo("Revisión");
        assertThat(solicitud.description()).isEqualTo("Medir presión.");
    }

    @Test
    @DisplayName("El alta admite una descripción ausente y longitudes en el límite")
    void validarSolicitud_aceptaDescripcionAusenteYLongitudesMaximas() {
        sinErrores(new CreatePreventivePlanRequest("AB", null));
        sinErrores(new CreatePreventivePlanRequest(" " + "N".repeat(150), "D".repeat(1000) + " "));
    }

    @Test
    @DisplayName("El alta rechaza un nombre inválido o una descripción demasiado larga")
    void validarSolicitud_rechazaNombreAusenteEnBlancoODemasiadoLargoYDescripcionDemasiadoLarga() {
        for (String nombre : new String[]{null, " "}) {
            error(new CreatePreventivePlanRequest(nombre, null), "name", "El nombre es obligatorio.");
        }
        for (String nombre : new String[]{"N", "N".repeat(151)}) {
            error(new CreatePreventivePlanRequest(nombre, null), "name",
                    "El nombre debe tener entre 2 y 150 caracteres.");
        }
        error(new CreatePreventivePlanRequest("Plan", "D".repeat(1001)), "description",
                "La descripción no puede superar los 1000 caracteres.");
    }
}
