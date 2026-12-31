package eus.birtlh.g3.auth.event;

import java.time.Instant;

/**
 * Evento de dominio publicado cuando una combinación de correo electrónico e IP pasa a estar
 * bloqueada temporalmente por exceso de intentos fallidos.
 *
 * @param email        correo electrónico normalizado con el que se intentó iniciar sesión
 * @param ipAddress    dirección IP desde la que se realizaron los intentos
 * @param blockedAt    instante en que se activó el bloqueo
 * @param blockedUntil instante previsto de finalización del bloqueo
 */
public record LoginTemporarilyBlockedEvent(
        String email,
        String ipAddress,
        Instant blockedAt,
        Instant blockedUntil
) {
}
