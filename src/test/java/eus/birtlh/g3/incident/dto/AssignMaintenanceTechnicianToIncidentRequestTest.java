package eus.birtlh.g3.incident.dto;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class AssignMaintenanceTechnicianToIncidentRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("La asignación admite un ID positivo de técnico")
    void validarAsignacion_admiteUnIdPositivo() {
        AssignMaintenanceTechnicianToIncidentRequest solicitud = new AssignMaintenanceTechnicianToIncidentRequest(1L);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "ID {0}")
    @CsvSource({
            ", El ID del técnico de mantenimiento es obligatorio.",
            "0, El ID debe ser mayor que cero.",
            "-1, El ID debe ser mayor que cero."
    })
    @DisplayName("La asignación rechaza el ID de técnico omitido o no positivo")
    void validarAsignacion_rechazaElIdAusenteOCeroONegativo(Long id, String mensaje) {
        AssignMaintenanceTechnicianToIncidentRequest solicitud = new AssignMaintenanceTechnicianToIncidentRequest(id);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .singleElement().satisfies(error -> {
                    assertThat(error.getPropertyPath().toString()).isEqualTo("maintenanceTechnicianId");
                    assertThat(error.getMessage()).isEqualTo(mensaje);
                });
    }
}
