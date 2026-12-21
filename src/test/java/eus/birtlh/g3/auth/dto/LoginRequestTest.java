package eus.birtlh.g3.auth.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class LoginRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final String CORREO = "ane@example.com";
    private static final String CORREO_OBLIGATORIO = "La dirección de correo electrónico es obligatoria.";

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("El login recorta el correo y lo convierte a minúsculas")
    void crearSolicitud_recortaElCorreoYLoConvierteAMinusculas() {
        LoginRequest solicitud = new LoginRequest("  ANE@EXAMPLE.COM  ", "Clave123!");

        assertThat(solicitud.email()).isEqualTo(CORREO);
    }

    @Test
    @DisplayName("El login conserva los espacios y las mayúsculas de la contraseña")
    void crearSolicitud_conservaLaContrasenaTalComoSeRecibe() {
        String contrasena = "  Clave Con Espacios  ";

        assertThat(new LoginRequest(CORREO, contrasena).password()).isEqualTo(contrasena);
    }

    @Test
    @DisplayName("Se valida el correo tras normalizarlo y se admite una contraseña no vacía")
    void validarSolicitud_admiteUnCorreoConLaLongitudMaximaYUnaContrasenaNoVacia() {
        String correoLimite = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(61);
        assertThat(correoLimite).hasSize(254);
        LoginRequest solicitud = new LoginRequest(" " + correoLimite + " ", "x");

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("correosInvalidos")
    @DisplayName("El login rechaza los correos ausentes, en blanco, con formato inválido o demasiado largos")
    void validarSolicitud_rechazaCorreoAusenteEnBlancoConFormatoInvalidoODemasiadoLargo(
            String caso, String correo, String mensaje
    ) {
        LoginRequest solicitud = new LoginRequest(correo, "Clave123!");

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .allSatisfy(error -> assertThat(error.getPropertyPath().toString()).isEqualTo("email"))
                .extracting(ConstraintViolation::getMessage)
                .contains(mensaje);
    }

    @ParameterizedTest
    @NullSource
    @EmptySource
    @ValueSource(strings = " \t ")
    @DisplayName("El login exige una contraseña que contenga algún carácter distinto de espacio")
    void validarSolicitud_rechazaLaContrasenaAusenteVaciaOEnBlanco(String contrasena) {
        LoginRequest solicitud = new LoginRequest(CORREO, contrasena);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .singleElement().satisfies(error -> {
                    assertThat(error.getPropertyPath().toString()).isEqualTo("password");
                    assertThat(error.getMessage()).isEqualTo("La contraseña es obligatoria.");
                });
    }

    private static Stream<Arguments> correosInvalidos() {
        return Stream.of(
                arguments("Correo omitido", null, CORREO_OBLIGATORIO),
                arguments("Correo vacío", "", CORREO_OBLIGATORIO),
                arguments("Correo en blanco", "   ", CORREO_OBLIGATORIO),
                arguments("Correo con formato inválido", "ane.example.com",
                        "La dirección de correo electrónico debe tener un formato válido."),
                arguments("Correo demasiado largo", "a".repeat(255),
                        "La dirección de correo electrónico no puede superar los 254 caracteres.")
        );
    }
}
