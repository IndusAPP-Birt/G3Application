package eus.birtlh.g3.user.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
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

class CreateUserRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("El alta recorta el nombre y los apellidos y normaliza el correo")
    void crearSolicitud_recortaNombreYApellidosYNormalizaElCorreo() {
        CreateUserRequest request = new CreateUserRequest(
                "  Ane  ", "  García  ", "  ANE@EXAMPLE.COM  ", "Clave123!", ROLE_INSPECTOR
        );

        assertThat(request.name()).isEqualTo("Ane");
        assertThat(request.lastName()).isEqualTo("García");
        assertThat(request.email()).isEqualTo("ane@example.com");
    }

    @Test
    @DisplayName("El alta conserva los espacios de la contraseña")
    void crearSolicitud_respetaLosEspaciosDeLaContrasena() {
        String password = "  Clave123!  ";
        CreateUserRequest request = new CreateUserRequest(
                "Ane", "García", "ane@example.com", password, ROLE_INSPECTOR
        );

        assertThat(request.password()).isEqualTo(password);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("datosValidos")
    @DisplayName("El alta admite los límites de longitud y los apellidos omitidos")
    void validarAlta_admiteLasLongitudesLimiteYLosApellidosOmitidos(
            String caso, String nombre, String apellidos, String correo, String password
    ) {
        CreateUserRequest request = new CreateUserRequest(nombre, apellidos, correo, password, ROLE_INSPECTOR);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(request)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("camposInvalidos")
    @DisplayName("El alta rechaza los campos inválidos")
    void validarAlta_rechazaLosCamposInvalidos(String caso, String campo, Object valor, String mensaje) {
        assertThat(VALIDATOR_FACTORY.getValidator().validateValue(CreateUserRequest.class, campo, valor))
                .extracting(ConstraintViolation::getMessage)
                .contains(mensaje);
    }

    private static Stream<Arguments> datosValidos() {
        String correoLimite = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(61);
        return Stream.of(
                arguments("Longitudes mínimas", "An", "Li", "ane@example.com", "x".repeat(8)),
                arguments("Longitudes máximas", "a".repeat(100), "b".repeat(100), correoLimite, "x".repeat(64)),
                arguments("Apellidos omitidos", "Ane", null, "ane@example.com", "Clave123!")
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
                arguments("Contraseña ausente", "password", null, "La contraseña es obligatoria."),
                arguments("Contraseña vacía", "password", "", "La contraseña es obligatoria."),
                arguments("Contraseña en blanco", "password", " ".repeat(8), "La contraseña es obligatoria."),
                arguments("Contraseña demasiado corta", "password", "x".repeat(7),
                        "La contraseña debe tener entre 8 y 64 caracteres."),
                arguments("Contraseña demasiado larga", "password", "x".repeat(65),
                        "La contraseña debe tener entre 8 y 64 caracteres."),
                arguments("Rol ausente", "role", null, "El rol es obligatorio.")
        );
    }
}
