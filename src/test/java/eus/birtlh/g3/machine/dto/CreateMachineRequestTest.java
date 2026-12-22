package eus.birtlh.g3.machine.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CreateMachineRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final LocalDate FECHA_SERVICIO = LocalDate.of(2020, 1, 1);
    private static final String CODIGO_OBLIGATORIO = "El código patrimonial es obligatorio.";
    private static final String NOMBRE_OBLIGATORIO = "El nombre es obligatorio.";

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("El alta recorta los textos y normaliza el código patrimonial a mayúsculas")
    void crearSolicitud_recortaLosTextosYNormalizaElCodigoPatrimonialAMayusculas() {
        CreateMachineRequest solicitud = new CreateMachineRequest(
                "  maq-bomba-01  ", "  Bomba auxiliar  ", "  Fagor  ", "  Ba-01  ",
                "  Sn-Bomba-01  ", "  Nave 1  ", FECHA_SERVICIO
        );

        assertThat(solicitud.assetCode()).isEqualTo("MAQ-BOMBA-01");
        assertThat(solicitud.name()).isEqualTo("Bomba auxiliar");
        assertThat(solicitud.manufacturer()).isEqualTo("Fagor");
        assertThat(solicitud.model()).isEqualTo("Ba-01");
        assertThat(solicitud.serialNumber()).isEqualTo("Sn-Bomba-01");
        assertThat(solicitud.location()).isEqualTo("Nave 1");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("datosValidos")
    @DisplayName("El alta admite los límites de longitud y los campos opcionales omitidos")
    void validarAlta_admiteLasLongitudesLimiteYLosCamposOpcionalesOmitidos(String caso, CreateMachineRequest solicitud) {
        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("camposObligatoriosInvalidos")
    @DisplayName("El alta rechaza los campos obligatorios ausentes o en blanco")
    void validarAlta_rechazaCamposObligatoriosAusentesOEnBlanco(String caso, String campo, Object valor, String mensaje) {
        assertThat(VALIDATOR_FACTORY.getValidator().validateValue(CreateMachineRequest.class, campo, valor))
                .extracting(ConstraintViolation::getMessage)
                .contains(mensaje);
    }

    @ParameterizedTest(name = "{0}, longitud {1}")
    @MethodSource("longitudesInvalidas")
    @DisplayName("El alta rechaza textos fuera de sus límites de longitud")
    void validarAlta_rechazaLongitudesFueraDeRango(String campo, int longitud, String mensaje) {
        assertThat(VALIDATOR_FACTORY.getValidator().validateValue(CreateMachineRequest.class, campo, "a".repeat(longitud)))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly(mensaje);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({"Ayer, -1, true", "Hoy, 0, true", "Mañana, 1, false"})
    @DisplayName("La fecha de puesta en servicio puede ser de hoy o anterior")
    void validarFechaDePuestaEnServicio_admiteHoyYFechasPasadasYRechazaFechasFuturas(
            String caso, int dias, boolean valida
    ) {
        Clock reloj = Clock.fixed(Instant.parse("2026-01-15T12:00:00Z"), ZoneOffset.UTC);
        Validator validator = VALIDATOR_FACTORY.usingContext().clockProvider(() -> reloj).getValidator();
        LocalDate fecha = LocalDate.now(reloj).plusDays(dias);
        CreateMachineRequest solicitud = new CreateMachineRequest("MAQ-01", "Bomba", null, null, null, null, fecha);

        if (valida) {
            assertThat(validator.validate(solicitud)).isEmpty();
        } else {
            assertThat(validator.validate(solicitud))
                    .extracting(ConstraintViolation::getMessage)
                    .containsExactly("La fecha de puesta en servicio no puede ser futura.");
        }
    }

    private static Stream<Arguments> datosValidos() {
        return Stream.of(
                arguments("Longitudes mínimas", new CreateMachineRequest(
                        "A1", "Ba", "Fa", "B1", "S1", "N1", FECHA_SERVICIO
                )),
                arguments("Longitudes máximas", new CreateMachineRequest(
                        "a".repeat(50), "n".repeat(100), "f".repeat(100), "m".repeat(100),
                        "s".repeat(100), "u".repeat(150), FECHA_SERVICIO
                )),
                arguments("Campos opcionales omitidos", new CreateMachineRequest(
                        "MAQ-01", "Bomba", null, null, null, null, FECHA_SERVICIO
                ))
        );
    }

    private static Stream<Arguments> camposObligatoriosInvalidos() {
        return Stream.of(
                arguments("Código patrimonial ausente", "assetCode", null, CODIGO_OBLIGATORIO),
                arguments("Código patrimonial en blanco", "assetCode", "   ", CODIGO_OBLIGATORIO),
                arguments("Nombre ausente", "name", null, NOMBRE_OBLIGATORIO),
                arguments("Nombre en blanco", "name", "   ", NOMBRE_OBLIGATORIO),
                arguments("Fecha de puesta en servicio ausente", "commissionedAt", null,
                        "La fecha de puesta en servicio es obligatoria.")
        );
    }

    private static Stream<Arguments> longitudesInvalidas() {
        return Stream.of(
                fueraDeRango("assetCode", 50, "El código patrimonial debe tener entre 2 y 50 caracteres."),
                fueraDeRango("name", 100, "El nombre debe tener entre 2 y 100 caracteres."),
                fueraDeRango("manufacturer", 100, "El fabricante, si se indica, debe tener entre 2 y 100 caracteres."),
                fueraDeRango("model", 100, "El modelo, si se indica, debe tener entre 2 y 100 caracteres."),
                fueraDeRango("serialNumber", 100, "El número de serie, si se indica, debe tener entre 2 y 100 caracteres."),
                fueraDeRango("location", 150, "La ubicación, si se indica, debe tener entre 2 y 150 caracteres.")
        ).flatMap(casos -> casos);
    }

    private static Stream<Arguments> fueraDeRango(String campo, int maximo, String mensaje) {
        return Stream.of(arguments(campo, 1, mensaje), arguments(campo, maximo + 1, mensaje));
    }
}
