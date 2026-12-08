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
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ResetUserPasswordRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("El restablecimiento conserva los espacios de la contraseña")
    void crearSolicitud_respetaLosEspaciosDeLaContrasena() {
        String password = "  Clave123!  ";

        assertThat(new ResetUserPasswordRequest(password).password()).isEqualTo(password);
    }

    @ParameterizedTest(name = "{0} caracteres")
    @ValueSource(ints = {8, 64})
    @DisplayName("La contraseña admite las longitudes límite")
    void validarContrasena_admiteLasLongitudesLimite(int longitud) {
        ResetUserPasswordRequest request = new ResetUserPasswordRequest("x".repeat(longitud));

        assertThat(VALIDATOR_FACTORY.getValidator().validate(request)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("contrasenasInvalidas")
    @DisplayName("La contraseña rechaza valores ausentes, en blanco o fuera de rango")
    void validarContrasena_rechazaValoresAusentesEnBlancoOFueraDeRango(
            String caso, String password, String mensaje
    ) {
        ResetUserPasswordRequest request = new ResetUserPasswordRequest(password);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(request))
                .extracting(ConstraintViolation::getMessage)
                .contains(mensaje);
    }

    private static Stream<Arguments> contrasenasInvalidas() {
        return Stream.of(
                arguments("Contraseña ausente", null, "La contraseña es obligatoria."),
                arguments("Contraseña vacía", "", "La contraseña es obligatoria."),
                arguments("Contraseña en blanco", " ".repeat(8), "La contraseña es obligatoria."),
                arguments("Contraseña demasiado corta", "x".repeat(7),
                        "La contraseña debe tener entre 8 y 64 caracteres."),
                arguments("Contraseña demasiado larga", "x".repeat(65),
                        "La contraseña debe tener entre 8 y 64 caracteres.")
        );
    }
}
