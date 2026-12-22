package eus.birtlh.g3.common.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ApiErrorResponseTest {

    private static final String MENSAJE = "La solicitud contiene datos inválidos.";

    @Test
    @DisplayName("Un error general devuelve su mensaje, una fecha actual y un mapa vacío")
    void crearErrorGeneral_devuelveElMensajeLaFechaYUnMapaVacio() {
        Instant antes = Instant.now();

        ApiErrorResponse respuesta = ApiErrorResponse.error("No existe el recurso solicitado.");

        Instant despues = Instant.now();
        assertThat(respuesta.message()).isEqualTo("No existe el recurso solicitado.");
        assertThat(respuesta.errors()).isEmpty();
        assertThat(respuesta.timestamp()).isBetween(antes, despues);
    }

    @Test
    @DisplayName("La respuesta de validación conserva los mensajes agrupados y el orden de cada lista")
    void crearErrorDeValidacion_conservaLosMensajesAgrupadosPorCampo() {
        Map<String, List<String>> errores = Map.of(
                "nombre", List.of("El nombre es obligatorio.", "El nombre es demasiado corto."),
                "id", List.of("El ID debe ser mayor que cero.")
        );
        Instant antes = Instant.now();

        ApiErrorResponse respuesta = ApiErrorResponse.validation(MENSAJE, errores);

        Instant despues = Instant.now();
        assertThat(respuesta.message()).isEqualTo(MENSAJE);
        assertThat(respuesta.errors()).isEqualTo(errores);
        assertThat(respuesta.timestamp()).isBetween(antes, despues);
    }

    @Test
    @DisplayName("La respuesta hace una copia inmutable del mapa y de las listas de errores")
    void construirError_copiaElMapaYLasListasYExponeColeccionesInmutables() {
        List<String> erroresNombre = new ArrayList<>(List.of("Nombre obligatorio.", "Nombre demasiado corto."));
        List<String> erroresId = new ArrayList<>(List.of("ID inválido."));
        Map<String, List<String>> originales = new HashMap<>(Map.of("nombre", erroresNombre, "id", erroresId));

        ApiErrorResponse respuesta = new ApiErrorResponse(MENSAJE, originales, Instant.EPOCH);
        erroresNombre.clear();
        erroresId.add("Error posterior.");
        originales.remove("id");
        originales.put("otro", List.of("Otro error."));

        assertThat(respuesta.errors()).isEqualTo(Map.of(
                "nombre", List.of("Nombre obligatorio.", "Nombre demasiado corto."),
                "id", List.of("ID inválido.")
        ));
        assertThatThrownBy(() -> respuesta.errors().put("otro", List.of("Otro error.")))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> respuesta.errors().get("nombre").add("Otro error."))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> respuesta.errors().get("id").clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("camposObligatoriosNulos")
    @DisplayName("El constructor rechaza el mensaje, el mapa o la fecha si son nulos")
    void construirError_rechazaElMensajeElMapaOLaFechaNulos(
            String caso, String mensaje, Map<String, List<String>> errores, Instant fecha, String error
    ) {
        assertThatThrownBy(() -> new ApiErrorResponse(mensaje, errores, fecha))
                .isInstanceOf(NullPointerException.class)
                .hasMessage(error);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("erroresConNulos")
    @DisplayName("El mapa de errores no admite claves, listas ni mensajes nulos")
    void construirError_rechazaClavesListasOMensajesDeValidacionNulos(String caso, Map<String, List<String>> errores) {
        assertThatThrownBy(() -> new ApiErrorResponse(MENSAJE, errores, Instant.EPOCH))
                .isInstanceOf(NullPointerException.class);
    }

    private static Stream<Arguments> camposObligatoriosNulos() {
        return Stream.of(
                arguments("Mensaje nulo", null, Map.of(), Instant.EPOCH, "El campo 'message' es obligatorio."),
                arguments("Mapa nulo", MENSAJE, null, Instant.EPOCH, "El campo 'errors' es obligatorio."),
                arguments("Fecha nula", MENSAJE, Map.of(), null, "El campo 'timestamp' es obligatorio.")
        );
    }

    private static Stream<Arguments> erroresConNulos() {
        return Stream.of(
                arguments("Clave nula", Collections.singletonMap(null, List.of("Error."))),
                arguments("Lista nula", Collections.singletonMap("nombre", null)),
                arguments("Mensaje de validación nulo", Map.of("nombre", Arrays.asList("Error.", null)))
        );
    }
}
