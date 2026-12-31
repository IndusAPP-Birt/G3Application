package eus.birtlh.g3.auth.protection;

import org.jetbrains.annotations.Contract;

import java.time.Instant;

// TODO: Renombrar el record a LoginAttemptState y actualizar sus referencias.

/**
 * Estado temporal de los intentos fallidos asociados a una clave de inicio de sesión.
 *
 * @param failedAttempts  número de fallos acumulados en la ventana de recuento registrada
 * @param windowStartedAt instante en que empezó la ventana de conteo
 * @param blockedUntil    instante previsto de finalización del bloqueo, o {@code null} si la entrada nunca se bloqueó
 */
public record LoginAttempt(
        int failedAttempts,
        Instant windowStartedAt,
        Instant blockedUntil
) {
    /**
     * Comprueba si el bloqueo sigue vigente en el instante indicado.
     *
     * @param now instante en el que se comprueba el bloqueo
     * @return {@code true} si el bloqueo termina después de ese instante
     */
    @Contract(pure = true)
    public boolean isBlockedAt(Instant now) {
        return blockedUntil != null && blockedUntil.isAfter(now);
    }
}
