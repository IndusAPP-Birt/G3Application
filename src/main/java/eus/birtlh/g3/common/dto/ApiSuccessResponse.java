package eus.birtlh.g3.common.dto;

import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.time.Instant;
import java.util.Objects;

/**
 * Cuerpo de una respuesta correcta de la API.
 *
 * @param <T>       tipo de los datos devueltos
 * @param data      datos de la respuesta, obligatorios
 * @param message   mensaje informativo opcional
 * @param timestamp instante de creación de la respuesta, obligatorio
 */
public record ApiSuccessResponse<T>(
        T data,
        String message,
        Instant timestamp
) {
    /**
     * Comprueba que la respuesta tenga datos y un instante de creación.
     *
     * @throws NullPointerException si {@code data} o {@code timestamp} son {@code null}
     */
    public ApiSuccessResponse {
        Objects.requireNonNull(data, "El campo 'data' es obligatorio.");
        Objects.requireNonNull(timestamp, "El campo 'timestamp' es obligatorio.");
    }

    /**
     * Crea una respuesta correcta con el instante actual del servidor.
     *
     * @param data    datos de la respuesta, obligatorios
     * @param message mensaje informativo opcional
     * @param <T>     tipo de los datos devueltos
     * @return respuesta con los datos, el mensaje y el instante actual
     * @throws NullPointerException si {@code data} es {@code null}
     */
    @Contract("_, _ -> new")
    public static <T> @NonNull ApiSuccessResponse<T> success(T data, String message) {
        return new ApiSuccessResponse<>(
                data,
                message,
                Instant.now()
        );
    }
}
