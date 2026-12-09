package eus.birtlh.g3.user.dto;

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

import static eus.birtlh.g3.user.Role.ROLE_INSPECTOR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class UpdateUserRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("La actualización recorta el nombre y los apellidos y normaliza el correo")
    void crearSolicitud_recortaNombreYApellidosYNormalizaElCorreo() {
        UpdateUserRequest request = new UpdateUserRequest(
                "  Ane  ", "  García  ", "  ANE@EXAMPLE.COM  ", ROLE_INSPECTOR, true
        );

        assertThat(request.name()).isEqualTo("Ane");
        assertThat(request.lastName()).isEqualTo("García");
        assertThat(request.email()).isEqualTo("ane@example.com");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("datosValidos")
    @DisplayName("La actualización admite los límites de longitud y los apellidos omitidos")
    void validarActualizacion_admiteLasLongitudesLimiteYLosApellidosOmitidos(
            String caso, String nombre, String apellidos, String correo
    ) {
        UpdateUserRequest request = new UpdateUserRequest(nombre, apellidos, correo, ROLE_INSPECTOR, true);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(request)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("camposInvalidos")
    @DisplayName("La actualización rechaza los campos inválidos")
    void validarActualizacion_rechazaLosCamposInvalidos(String caso, String campo, Object valor, String mensaje) {
        assertThat(VALIDATOR_FACTORY.getValidator().validateValue(UpdateUserRequest.class, campo, valor))
                .extracting(ConstraintViolation::getMessage)
                .contains(mensaje);
    }

    @Test
    @DisplayName("El estado es obligatorio y admite habilitar o deshabilitar la cuenta")
    void validarActualizacion_exigeElEstadoYAdmiteHabilitarODeshabilitar() {
        Validator validator = VALIDATOR_FACTORY.getValidator();

        assertThat(validator.validateValue(UpdateUserRequest.class, "enabled", null))
                .extracting(ConstraintViolation::getMessage)
                .containsExactly("El estado de habilitación es obligatorio.");
        assertThat(validator.validateValue(UpdateUserRequest.class, "enabled", true)).isEmpty();
        assertThat(validator.validateValue(UpdateUserRequest.class, "enabled", false)).isEmpty();
    }

    private static Stream<Arguments> datosValidos() {
        String correoLimite = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(61);
        return Stream.of(
                arguments("Longitudes mínimas", "An", "Li", "ane@example.com"),
                arguments("Longitudes máximas", "a".repeat(100), "b".repeat(100), correoLimite),
                arguments("Apellidos omitidos", "Ane", null, "ane@example.com")
        );
    }

    private static Stream<Arguments> camposInvalidos() {
        return Stream.of(
                arguments("Nombre ausente", "name", null, "El nombre es obligatorio."),
                arguments("Nombre en blanco", "name", "   ", "El nombre es obligatorio."),
                arguments("Nombre demasiado corto", "name", "A", "El nombre debe tener entre 2 y 100 caracteres."),
                arguments("Nombre demasiado largo", "name", "a".repeat(101),
                        "El nombre debe tener entre 2 y 100 caracteres."),
                arguments("Apellidos demasiado cortos", "lastName", "A",
                        "Los apellidos, si se indican, deben tener entre 2 y 100 caracteres."),
                arguments("Apellidos demasiado largos", "lastName", "a".repeat(101),
                        "Los apellidos, si se indican, deben tener entre 2 y 100 caracteres."),
                arguments("Correo ausente", "email", null, "La dirección de correo electrónico es obligatoria."),
                arguments("Correo en blanco", "email", "   ", "La dirección de correo electrónico es obligatoria."),
                arguments("Correo con formato inválido", "email", "ane.example.com",
                        "La dirección de correo electrónico debe tener un formato válido."),
                arguments("Correo demasiado largo", "email", "a".repeat(255),
                        "La dirección de correo electrónico no puede superar los 254 caracteres."),
                arguments("Rol ausente", "role", null, "El rol es obligatorio.")
        );
    }
}
