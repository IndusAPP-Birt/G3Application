package eus.birtlh.g3.auth.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Propiedades externalizadas para limitar temporalmente los intentos fallidos de inicio de
 * sesión.
 *
 * <p>Se enlaza con el prefijo {@code security.login-protection}. La protección conserva su estado
 * en una caché local, por lo que sus valores se aplican a la instancia actual de la API.</p>
 *
 * @param maxFailedAttempts número de fallos que activa el bloqueo temporal
 * @param failureWindow ventana temporal en la que se acumulan los fallos
 * @param blockDuration duración del bloqueo tras alcanzar el umbral
 * @param cacheMaximumSize número máximo de claves que puede conservar la caché
 */
@Validated
@ConfigurationProperties(prefix = "security.login-protection")
public record LoginProtectionProperties(
        @Positive
        int maxFailedAttempts,

        @NotNull
        Duration failureWindow,

        @NotNull
        Duration blockDuration,

        @Positive
        long cacheMaximumSize
) {
}
