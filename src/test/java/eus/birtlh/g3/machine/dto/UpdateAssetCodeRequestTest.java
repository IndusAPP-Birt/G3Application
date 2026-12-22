package eus.birtlh.g3.machine.dto;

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

class UpdateAssetCodeRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final String CODIGO_OBLIGATORIO = "El código patrimonial es obligatorio.";
    private static final String LONGITUD_INVALIDA = "El código patrimonial debe tener entre 2 y 50 caracteres.";

    @AfterAll
    static void cerrarValidador() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    @DisplayName("La corrección recorta el código patrimonial y lo normaliza a mayúsculas")
    void crearSolicitud_recortaElCodigoPatrimonialYLoNormalizaAMayusculas() {
        UpdateAssetCodeRequest solicitud = new UpdateAssetCodeRequest("  maq-bomba-01  ");

        assertThat(solicitud.assetCode()).isEqualTo("MAQ-BOMBA-01");
    }

    @ParameterizedTest(name = "{0} caracteres")
    @ValueSource(ints = {2, 50})
    @DisplayName("El código patrimonial admite las longitudes mínima y máxima")
    void validarCodigoPatrimonial_admiteLasLongitudesLimite(int longitud) {
        UpdateAssetCodeRequest solicitud = new UpdateAssetCodeRequest("a".repeat(longitud));

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud)).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("codigosInvalidos")
    @DisplayName("La corrección rechaza un código patrimonial ausente, en blanco o fuera de rango")
    void validarCodigoPatrimonial_rechazaValoresAusentesEnBlancoOFueraDeRango(String caso, String codigo, String mensaje) {
        UpdateAssetCodeRequest solicitud = new UpdateAssetCodeRequest(codigo);

        assertThat(VALIDATOR_FACTORY.getValidator().validate(solicitud))
                .extracting(ConstraintViolation::getMessage)
                .contains(mensaje);
    }

    private static Stream<Arguments> codigosInvalidos() {
        return Stream.of(
                arguments("Código ausente", null, CODIGO_OBLIGATORIO),
                arguments("Código en blanco", "   ", CODIGO_OBLIGATORIO),
                arguments("Código demasiado corto", "a", LONGITUD_INVALIDA),
                arguments("Código demasiado largo", "a".repeat(51), LONGITUD_INVALIDA)
        );
    }
}
