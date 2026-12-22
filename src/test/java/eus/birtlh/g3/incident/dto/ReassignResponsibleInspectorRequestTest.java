package eus.birtlh.g3.incident.dto;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class ReassignResponsibleInspectorRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("El traspaso admite un ID positivo de inspector")
    void validarTraspaso_admiteUnIdPositivo() {
        ReassignResponsibleInspectorRequest solicitud = new ReassignResponsibleInspectorRequest(1L);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "ID {0}")
    @CsvSource({
            ", El ID del inspector es obligatorio.",
            "0, El ID debe ser mayor que cero.",
            "-1, El ID debe ser mayor que cero."
    })
    @DisplayName("El traspaso rechaza el ID de inspector omitido o no positivo")
    void validarTraspaso_rechazaElIdAusenteOCeroONegativo(Long id, String mensaje) {
        ReassignResponsibleInspectorRequest solicitud = new ReassignResponsibleInspectorRequest(id);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .singleElement().satisfies(error -> {
                    assertThat(error.getPropertyPath().toString()).isEqualTo("inspectorId");
                    assertThat(error.getMessage()).isEqualTo(mensaje);
                });
    }
}
