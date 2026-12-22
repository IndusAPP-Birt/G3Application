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

class RecordIncidentActionRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final String TRABAJO_OBLIGATORIO = "El trabajo realizado es obligatorio.";

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("La actuación recorta los extremos del texto del trabajo realizado")
    void crearSolicitud_recortaElTextoDelTrabajoRealizado() {
        RecordIncidentActionRequest solicitud = new RecordIncidentActionRequest("  Se sustituyó la válvula.  ");

        assertThat(solicitud.workPerformed()).isEqualTo("Se sustituyó la válvula.");
    }

    @ParameterizedTest(name = "{0} caracteres")
    @ValueSource(ints = {1, 2_000})
    @DisplayName("La actuación admite hasta 2000 caracteres tras el recorte")
    void validarActuacion_admiteUnTextoDeHastaDosMilCaracteres(int longitud) {
        RecordIncidentActionRequest solicitud = new RecordIncidentActionRequest(" " + "x".repeat(longitud) + " ");

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("textosInvalidos")
    @DisplayName("La actuación rechaza el texto ausente, en blanco o demasiado largo")
    void validarActuacion_rechazaTextoAusenteEnBlancoODemasiadoLargo(String caso, String texto, String mensaje) {
        RecordIncidentActionRequest solicitud = new RecordIncidentActionRequest(texto);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .singleElement().satisfies(error -> {
                    assertThat(error.getPropertyPath().toString()).isEqualTo("workPerformed");
                    assertThat(error.getMessage()).isEqualTo(mensaje);
                });
    }

    private static Stream<Arguments> textosInvalidos() {
        return Stream.of(
                arguments("Texto omitido", null, TRABAJO_OBLIGATORIO),
                arguments("Texto vacío", "", TRABAJO_OBLIGATORIO),
                arguments("Texto en blanco", " 	 ", TRABAJO_OBLIGATORIO),
                arguments("Texto demasiado largo", "x".repeat(2_001),
                        "El trabajo realizado no puede superar los 2000 caracteres.")
        );
    }
}
