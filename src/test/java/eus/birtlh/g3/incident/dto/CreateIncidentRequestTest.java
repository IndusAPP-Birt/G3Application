package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.incident.IncidentSeverity;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CreateIncidentRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final String DESCRIPCION_OBLIGATORIA = "La descripción de la incidencia es obligatoria.";

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("El alta recorta la descripción y conserva la gravedad")
    void crearSolicitud_recortaLaDescripcionYConservaLaGravedad() {
        CreateIncidentRequest solicitud = new CreateIncidentRequest(
                "  La bomba pierde presión.  ", IncidentSeverity.HIGH
        );

        assertThat(solicitud.description()).isEqualTo("La bomba pierde presión.");
        assertThat(solicitud.severity()).isEqualTo(IncidentSeverity.HIGH);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(IncidentSeverity.class)
    @DisplayName("El alta admite todas las gravedades y hasta 2000 caracteres tras el recorte")
    void validarAlta_admiteUnaDescripcionDeHastaDosMilCaracteresYTodasLasGravedades(IncidentSeverity gravedad) {
        Validator validator = VALIDATOR_FACTORY.getValidator();

        assertThat(validator.validate(new CreateIncidentRequest("x", gravedad))).isEmpty();
        assertThat(validator.validate(new CreateIncidentRequest(" " + "x".repeat(2_000) + " ", gravedad))).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("solicitudesInvalidas")
    @DisplayName("El alta rechaza la descripción inválida y la gravedad omitida")
    void validarAlta_rechazaDescripcionAusenteEnBlancoODemasiadoLargaYGravedadAusente(
            String caso, CreateIncidentRequest solicitud, String campo, String mensaje
    ) {
        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .singleElement().satisfies(error -> {
                    assertThat(error.getPropertyPath().toString()).isEqualTo(campo);
                    assertThat(error.getMessage()).isEqualTo(mensaje);
                });
    }

    private static Stream<Arguments> solicitudesInvalidas() {
        return Stream.of(
                arguments("Descripción omitida", new CreateIncidentRequest(null, IncidentSeverity.HIGH),
                        "description", DESCRIPCION_OBLIGATORIA),
                arguments("Descripción vacía", new CreateIncidentRequest("", IncidentSeverity.HIGH),
                        "description", DESCRIPCION_OBLIGATORIA),
                arguments("Descripción en blanco", new CreateIncidentRequest(" 	 ", IncidentSeverity.HIGH),
                        "description", DESCRIPCION_OBLIGATORIA),
                arguments("Descripción demasiado larga", new CreateIncidentRequest("x".repeat(2_001), IncidentSeverity.HIGH),
                        "description", "La descripción de la incidencia no puede superar los 2000 caracteres."),
                arguments("Gravedad omitida", new CreateIncidentRequest("La bomba pierde presión.", null),
                        "severity", "La gravedad de la incidencia es obligatoria.")
        );
    }
}
