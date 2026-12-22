package eus.birtlh.g3.incident.dto;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class RejectIncidentResolutionRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final String MOTIVO_OBLIGATORIO = "El motivo del rechazo es obligatorio.";

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("El rechazo recorta los extremos del motivo")
    void crearSolicitud_recortaElMotivoDelRechazo() {
        RejectIncidentResolutionRequest solicitud = new RejectIncidentResolutionRequest("  La válvula sigue perdiendo presión.  ");

        assertThat(solicitud.reason()).isEqualTo("La válvula sigue perdiendo presión.");
    }

    @ParameterizedTest(name = "{0} caracteres")
    @ValueSource(ints = {1, 500})
    @DisplayName("El rechazo admite un motivo de hasta 500 caracteres tras el recorte")
    void validarRechazo_admiteUnMotivoDeHastaQuinientosCaracteres(int longitud) {
        RejectIncidentResolutionRequest solicitud = new RejectIncidentResolutionRequest(" " + "x".repeat(longitud) + " ");

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("motivosInvalidos")
    @DisplayName("El rechazo exige un motivo y rechaza los textos demasiado largos")
    void validarRechazo_rechazaMotivoAusenteEnBlancoODemasiadoLargo(String caso, String motivo, String mensaje) {
        RejectIncidentResolutionRequest solicitud = new RejectIncidentResolutionRequest(motivo);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .singleElement().satisfies(error -> {
                    assertThat(error.getPropertyPath().toString()).isEqualTo("reason");
                    assertThat(error.getMessage()).isEqualTo(mensaje);
                });
    }

    private static Stream<Arguments> motivosInvalidos() {
        return Stream.of(
                arguments("Motivo omitido", null, MOTIVO_OBLIGATORIO),
                arguments("Motivo vacío", "", MOTIVO_OBLIGATORIO),
                arguments("Motivo en blanco", " 	 ", MOTIVO_OBLIGATORIO),
                arguments("Motivo demasiado largo", "x".repeat(501),
                        "El motivo del rechazo no puede superar los 500 caracteres.")
        );
    }
}
