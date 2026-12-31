package eus.birtlh.g3.common.dto;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Cuerpo de una respuesta de error de la API.
 *
 * <p>El mapa {@code errors} está vacío cuando el error se comunica solo con el mensaje general.</p>
 *
 * @param message   mensaje general del error, obligatorio
 * @param errors    mapa obligatorio de mensajes de validación agrupados por campo o parámetro de la solicitud.
 *                  Puede estar vacío.
 * @param timestamp instante de creación de la respuesta, obligatorio
 */
public record ApiErrorResponse(
        String message,
        Map<String, List<String>> errors,
        Instant timestamp
) {
    /**
     * Comprueba los campos obligatorios y copia el mapa de errores y sus listas como colecciones inmutables.
     *
     * @throws NullPointerException si algún campo es nulo, el mapa contiene claves o listas nulas,
     *                              o una lista contiene un mensaje nulo
     */
    public ApiErrorResponse {
        Objects.requireNonNull(message, "El campo 'message' es obligatorio.");
        Objects.requireNonNull(errors, "El campo 'errors' es obligatorio.");
        Objects.requireNonNull(timestamp, "El campo 'timestamp' es obligatorio.");

        errors = errors.entrySet()
                .stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> List.copyOf(entry.getValue())
                ));
    }

    /**
     * Crea una respuesta de error con un mensaje general y un mapa de detalles vacío.
     *
     * @param message mensaje general del error, obligatorio
     * @return respuesta de error con el instante actual del servidor
     * @throws NullPointerException si {@code message} es {@code null}
     */
    @Contract("_ -> new")
    public static @NonNull ApiErrorResponse error(String message) {
        return new ApiErrorResponse(
                message,
                Map.of(),
                Instant.now()
        );
    }

    /**
     * Crea una respuesta de error de validación con detalles agrupados por campo o parámetro.
     *
     * @param message mensaje general del error, obligatorio
     * @param errors  mapa de mensajes de validación, obligatorio
     * @return respuesta con los errores de validación y el instante actual del servidor
     * @throws NullPointerException si algún parámetro es nulo, el mapa contiene claves o listas nulas,
     *                              o una lista contiene un mensaje nulo
     */
    @Contract("_, _ -> new")
    public static @NonNull ApiErrorResponse validation(
            String message,
            Map<String, List<String>> errors
    ) {
        return new ApiErrorResponse(
                message,
                errors,
                Instant.now()
        );
    }
}
