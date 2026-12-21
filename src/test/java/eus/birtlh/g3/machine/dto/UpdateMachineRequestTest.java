package eus.birtlh.g3.machine.dto;

import eus.birtlh.g3.machine.MachineStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class UpdateMachineRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final String NOMBRE_OBLIGATORIO = "El nombre es obligatorio.";

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("La actualización recorta los textos y conserva sus mayúsculas y minúsculas")
    void crearSolicitud_recortaLosTextosYConservaSusMayusculasYMinusculas() {
        UpdateMachineRequest solicitud = new UpdateMachineRequest(
                "  Bomba auxiliar  ", "  Fagor  ", "  Ba-01  ", "  Sn-Bomba-01  ", "  Nave 1  ", MachineStatus.INACTIVE
        );

        assertThat(solicitud.name()).isEqualTo("Bomba auxiliar");
        assertThat(solicitud.manufacturer()).isEqualTo("Fagor");
        assertThat(solicitud.model()).isEqualTo("Ba-01");
        assertThat(solicitud.serialNumber()).isEqualTo("Sn-Bomba-01");
        assertThat(solicitud.location()).isEqualTo("Nave 1");
        assertThat(solicitud.status()).isEqualTo(MachineStatus.INACTIVE);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("datosValidos")
    @DisplayName("La actualización admite los límites de longitud y los campos opcionales omitidos")
    void validarActualizacion_admiteLasLongitudesLimiteYLosCamposOpcionalesOmitidos(
            String caso, UpdateMachineRequest solicitud
    ) {
        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("camposInvalidos")
    @DisplayName("La actualización rechaza el nombre ausente o en blanco y las longitudes fuera de rango")
    void validarActualizacion_rechazaElNombreAusenteOEnBlancoYLasLongitudesFueraDeRango(
            String caso, String campo, String valor, String mensaje
    ) {
        assertThat(VALIDATOR_FACTORY.getValidator().validateValue(UpdateMachineRequest.class, campo, valor))
                .extracting(ConstraintViolation::getMessage)
                .contains(mensaje);
    }

    @Test
    @DisplayName("La actualización exige el estado operativo y admite todos los estados definidos")
    void validarActualizacion_exigeElEstadoOperativoYAdmiteTodosLosEstadosDefinidos() {
        Validator validator = VALIDATOR_FACTORY.getValidator();

        assertThat(validator.validateValue(UpdateMachineRequest.class, "status", null))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly("El estado operativo es obligatorio.");
        assertThat(MachineStatus.values())
                .allSatisfy(estado -> assertThat(validator.validateValue(UpdateMachineRequest.class, "status", estado)).isEmpty());
    }

    private static Stream<Arguments> datosValidos() {
        return Stream.of(
                arguments("Longitudes mínimas", new UpdateMachineRequest("Ba", "Fa", "B1", "S1", "N1", MachineStatus.ACTIVE)),
                arguments("Longitudes máximas", new UpdateMachineRequest(
                        "n".repeat(100), "f".repeat(100), "m".repeat(100),
                        "s".repeat(100), "u".repeat(150), MachineStatus.ACTIVE
                )),
                arguments("Campos opcionales omitidos", new UpdateMachineRequest("Bomba", null, null, null, null, MachineStatus.ACTIVE))
        );
    }

    private static Stream<Arguments> camposInvalidos() {
        Stream<Arguments> nombreObligatorio = Stream.of(
                arguments("Nombre ausente", "name", null, NOMBRE_OBLIGATORIO),
                arguments("Nombre en blanco", "name", "   ", NOMBRE_OBLIGATORIO)
        );
        Stream<Arguments> longitudesInvalidas = Stream.of(
                fueraDeRango("name", 100, "El nombre debe tener entre 2 y 100 caracteres."),
                fueraDeRango("manufacturer", 100, "El fabricante, si se indica, debe tener entre 2 y 100 caracteres."),
                fueraDeRango("model", 100, "El modelo, si se indica, debe tener entre 2 y 100 caracteres."),
                fueraDeRango("serialNumber", 100, "El número de serie, si se indica, debe tener entre 2 y 100 caracteres."),
                fueraDeRango("location", 150, "La ubicación, si se indica, debe tener entre 2 y 150 caracteres.")
        ).flatMap(casos -> casos);
        return Stream.concat(nombreObligatorio, longitudesInvalidas);
    }

    private static Stream<Arguments> fueraDeRango(String campo, int maximo, String mensaje) {
        return Stream.of(
                arguments(campo + " demasiado corto", campo, "a", mensaje),
                arguments(campo + " demasiado largo", campo, "a".repeat(maximo + 1), mensaje)
        );
    }
}
