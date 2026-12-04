package eus.birtlh.g3.auth.protection;

import com.github.benmanes.caffeine.cache.Cache;
import eus.birtlh.g3.auth.config.LoginProtectionProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

/**
 * Limita temporalmente los intentos fallidos de inicio de sesión mediante una caché local.
 *
 * <p>La protección se aplica a la combinación de correo electrónico normalizado e IP cliente.
 * Un inicio de sesión correcto elimina los fallos acumulados para esa combinación.</p>
 */
@Service
@RequiredArgsConstructor
public class LoginProtectionService {

    private final Cache<LoginAttemptKey, LoginAttempt> loginAttemptsCache;
    private final LoginProtectionProperties properties;

    /**
     * Obtiene el instante hasta el que permanece bloqueado un intento de inicio de sesión.
     *
     * @param email correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP cliente recibida en la petición
     * @return instante de desbloqueo, o vacío si la clave no está bloqueada
     */
    public Optional<Instant> blockedUntil(String email, String ipAddress) {
        LoginAttempt attempt = loginAttemptsCache.getIfPresent(
                loginAttemptKey(email, ipAddress)
        );

        if (
                attempt == null
                        || attempt.blockedUntil() == null
                        || !attempt.blockedUntil().isAfter(Instant.now())
        ) {
            return Optional.empty();
        }

        return Optional.of(attempt.blockedUntil());
    }

    /**
     * Construye la clave de caché a partir del correo normalizado y la IP cliente.
     *
     * @param email correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP cliente recibida en la petición
     * @return clave de caché correspondiente al intento
     */
    private LoginAttemptKey loginAttemptKey(String email, String ipAddress) {
        return new LoginAttemptKey(
                email.strip().toLowerCase(Locale.ROOT),
                ipAddress
        );
    }

    /**
     * Registra un fallo de autenticación y bloquea temporalmente la clave si alcanza el umbral.
     *
     * <p>La actualización es atómica para cada clave. Si la ventana o un bloqueo anterior ya han
     * caducado, inicia un nuevo conteo.</p>
     *
     * @param email correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP cliente recibida en la petición
     */
    public void registerFailure(String email, String ipAddress) {
        Instant now = Instant.now();
        LoginAttemptKey key = loginAttemptKey(email, ipAddress);

        loginAttemptsCache.asMap().compute(key, (ignored, currentAttempt) -> {
            if (
                    currentAttempt == null
                            || !now.isBefore(
                            currentAttempt.windowStartedAt().plus(
                                    properties.failureWindow()
                            )
                    )
                            || (
                            currentAttempt.blockedUntil() != null
                                    && !currentAttempt.blockedUntil().isAfter(now)
                    )
            ) {
                return failedAttempt(1, now, now);
            }

            if (
                    currentAttempt.blockedUntil() != null
                            && currentAttempt.blockedUntil().isAfter(now)
            ) {
                return currentAttempt;
            }

            return failedAttempt(
                    currentAttempt.failedAttempts() + 1,
                    currentAttempt.windowStartedAt(),
                    now
            );
        });
    }

    /**
     * Crea el nuevo estado de intento, incluyendo el bloqueo cuando se alcanza el umbral.
     *
     * @param failedAttempts número de fallos acumulados
     * @param windowStartedAt instante de inicio de la ventana de conteo
     * @param now instante usado para evaluar y calcular el bloqueo
     * @return estado actualizado del intento
     */
    private LoginAttempt failedAttempt(
            int failedAttempts,
            Instant windowStartedAt,
            Instant now
    ) {
        Instant blockedUntil = failedAttempts >= properties.maxFailedAttempts()
                ? now.plus(properties.blockDuration())
                : null;

        return new LoginAttempt(
                failedAttempts,
                windowStartedAt,
                blockedUntil
        );
    }

    /**
     * Elimina los fallos acumulados tras un inicio de sesión correcto.
     *
     * @param email correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP cliente recibida en la petición
     */
    public void registerSuccess(String email, String ipAddress) {
        loginAttemptsCache.invalidate(loginAttemptKey(email, ipAddress));
    }
}
