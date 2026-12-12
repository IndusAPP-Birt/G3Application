package eus.birtlh.g3.auth.protection;

/**
 * Clave de la protección de inicio de sesión, formada por el correo normalizado y la IP cliente.
 *
 * @param email     correo electrónico normalizado con el que se intenta iniciar sesión
 * @param ipAddress dirección IP desde la que se realiza el intento
 */
public record LoginAttemptKey(
        String email,
        String ipAddress
) {
}
