package eus.birtlh.g3.auth.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Configuración de la protección de inicio de sesión bajo el prefijo {@code security.login-protection}.
 *
 * @param maxFailedAttempts número de intentos fallidos que activa el bloqueo temporal
 * @param failureWindow     intervalo en el que se cuentan los intentos fallidos
 * @param blockDuration     duración del bloqueo tras alcanzar el límite
 * @param cacheMaximumSize  número máximo de combinaciones de correo electrónico y dirección IP
 *                          que puede conservar la caché de cada instancia
 */
@Validated
@ConfigurationProperties(
        prefix = "security.login-protection"
)
public record LoginProtectionProperties(
        @Positive(
                message = "El límite de intentos fallidos debe ser mayor que cero."
        )
        int maxFailedAttempts,

        // TODO: Validar al arrancar que failureWindow y blockDuration sean de al menos 1 segundo con @DurationMin.
        @NotNull(
                message = "La ventana de recuento de intentos fallidos es obligatoria."
        )
        Duration failureWindow,

        @NotNull(
                message = "La duración del bloqueo temporal es obligatoria."
        )
        Duration blockDuration,

        @Positive(
                message = "El tamaño máximo de la caché debe ser mayor que cero."
        )
        long cacheMaximumSize
) {
}
