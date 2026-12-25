package eus.birtlh.g3.auth.exception;

import java.time.Instant;

/**
 * Indica que una combinación de correo electrónico e IP ha alcanzado el límite de intentos de
 * inicio de sesión y permanece bloqueada temporalmente.
 */
public class LoginTemporarilyBlockedException extends RuntimeException {

    private final Instant blockedUntil;

    /**
     * Crea la excepción con el instante previsto de finalización del bloqueo temporal.
     *
     * @param blockedUntil instante previsto de finalización del bloqueo
     */
    public LoginTemporarilyBlockedException(Instant blockedUntil) {
        super("Demasiados intentos de inicio de sesión. Inténtelo de nuevo más tarde.");
        this.blockedUntil = blockedUntil;
    }

    /**
     * Obtiene el instante previsto de finalización del bloqueo temporal.
     *
     * @return instante de desbloqueo
     */
    public Instant getBlockedUntil() {
        return blockedUntil;
    }
}
