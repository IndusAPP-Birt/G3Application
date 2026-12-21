package eus.birtlh.g3.auth.protection;

import java.time.Instant;

/**
 * Estado temporal de los intentos fallidos asociados a una clave de inicio de sesión.
 *
 * @param failedAttempts  número de fallos acumulados dentro de la ventana vigente
 * @param windowStartedAt instante en que empezó la ventana de conteo
 * @param blockedUntil    instante hasta el que permanece bloqueada la clave; puede ser {@code null}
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
    public boolean isBlockedAt(Instant now) {
        return blockedUntil != null && blockedUntil.isAfter(now);
    }
}
