package eus.birtlh.g3.auth.exception;

import java.time.Instant;

/**
 * Indica que una combinación de correo electrónico e IP ha superado el límite de intentos de
 * inicio de sesión y permanece bloqueada temporalmente.
 */
public class LoginTemporarilyBlockedException extends RuntimeException {

    private final Instant blockedUntil;

    /**
     * Crea la excepción con el instante en que finaliza el bloqueo temporal.
     *
     * @param blockedUntil instante a partir del cual puede reintentarse el inicio de sesión
     */
    public LoginTemporarilyBlockedException(Instant blockedUntil) {
        super("Demasiados intentos de inicio de sesión. Inténtelo de nuevo más tarde.");
        this.blockedUntil = blockedUntil;
    }

    /**
     * Obtiene el instante en que finaliza el bloqueo temporal.
     *
     * @return instante de desbloqueo
     */
    public Instant getBlockedUntil() {
        return blockedUntil;
    }
}
