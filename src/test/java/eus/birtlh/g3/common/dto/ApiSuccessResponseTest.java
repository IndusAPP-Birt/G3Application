package eus.birtlh.g3.common.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ApiSuccessResponseTest {

    @Test
    @DisplayName("La respuesta correcta conserva los datos y el mensaje y registra la fecha")
    void crearRespuestaCorrecta_conservaLosDatosYElMensajeYRegistraLaFecha() {
        List<String> datos = List.of("dato de prueba");
        Instant antes = Instant.now();

        ApiSuccessResponse<List<String>> respuesta = ApiSuccessResponse.success(datos, "Consulta correcta.");

        Instant despues = Instant.now();
        assertThat(respuesta.data()).isEqualTo(datos);
        assertThat(respuesta.message()).isEqualTo("Consulta correcta.");
        assertThat(respuesta.timestamp()).isBetween(antes, despues);
    }

    @Test
    @DisplayName("La respuesta correcta admite un mensaje nulo")
    void crearRespuestaCorrecta_admiteUnMensajeNulo() {
        ApiSuccessResponse<String> respuesta = ApiSuccessResponse.success("dato", null);

        assertThat(respuesta.data()).isEqualTo("dato");
        assertThat(respuesta.message()).isNull();
        assertThat(respuesta.timestamp()).isNotNull();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("camposObligatoriosNulos")
    @DisplayName("El constructor rechaza los datos o la fecha si son nulos")
    void construirRespuestaCorrecta_rechazaLosDatosOLaFechaNulos(String caso, String datos, Instant fecha, String mensaje) {
        assertThatThrownBy(() -> new ApiSuccessResponse<>(datos, "Consulta correcta.", fecha))
                .isInstanceOf(NullPointerException.class)
                .hasMessage(mensaje);
    }

    private static Stream<Arguments> camposObligatoriosNulos() {
        return Stream.of(
                arguments("Datos nulos", null, Instant.EPOCH, "El campo 'data' es obligatorio."),
                arguments("Fecha nula", "dato", null, "El campo 'timestamp' es obligatorio.")
        );
    }
}
