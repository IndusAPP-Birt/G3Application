package eus.birtlh.g3.preventive.dto;

import eus.birtlh.g3.preventive.dto.execution.RecordPreventiveWorkRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.error;
import static eus.birtlh.g3.preventive.dto.PreventiveDtoAssertions.sinErrores;
import static org.assertj.core.api.Assertions.assertThat;

class RecordPreventiveWorkRequestTest {

    @Test
    @DisplayName("La solicitud recorta el trabajo realizado")
    void crearSolicitud_recortaElTrabajoRealizado() {
        assertThat(new RecordPreventiveWorkRequest(" Se sustituyó el filtro. ").workPerformed())
                .isEqualTo("Se sustituyó el filtro.");
    }

    @Test
    @DisplayName("El informe debe contener texto y respetar la longitud máxima")
    void validarSolicitud_aceptaLaLongitudMaximaYRechazaTextoAusenteEnBlancoODemasiadoLargo() {
        sinErrores(new RecordPreventiveWorkRequest(" " + "X".repeat(2000) + " "));
        for (String texto : new String[]{null, "", "  "}) {
            error(new RecordPreventiveWorkRequest(texto), "workPerformed", "El trabajo realizado es obligatorio.");
        }
        error(new RecordPreventiveWorkRequest("X".repeat(2001)), "workPerformed",
                "El trabajo realizado no puede superar los 2000 caracteres.");
    }
}
