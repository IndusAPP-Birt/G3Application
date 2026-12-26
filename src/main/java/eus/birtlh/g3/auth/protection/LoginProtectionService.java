package eus.birtlh.g3.auth.protection;

import com.github.benmanes.caffeine.cache.Cache;
import eus.birtlh.g3.auth.config.LoginProtectionProperties;
import eus.birtlh.g3.auth.event.LoginTemporarilyBlockedEvent;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Aplica el bloqueo temporal de inicio de sesión por correo electrónico y dirección IP.
 *
 * <p>Los intentos se registran en una caché local por combinación de correo electrónico
 * normalizado y dirección IP. Cada nuevo bloqueo publica un {@link LoginTemporarilyBlockedEvent}.</p>
 *
 * <p>Con peticiones concurrentes, un inicio de sesión que empezó antes de activarse el bloqueo
 * puede completarse correctamente y eliminar ese bloqueo mediante {@link #registerSuccess}.</p>
 */
@Service
@RequiredArgsConstructor
public class LoginProtectionService {

    private final Cache<LoginAttemptKey, LoginAttempt> loginAttemptsCache;
    private final LoginProtectionProperties properties;
    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Consulta cuándo termina el bloqueo vigente para el correo electrónico y la dirección IP.
     *
     * @param email     correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP del cliente
     * @return instante de desbloqueo o un {@link Optional} vacío si no hay un bloqueo vigente
     */
    public Optional<Instant> blockedUntil(String email, String ipAddress) {
        LoginAttempt attempt = loginAttemptsCache.getIfPresent(
                loginAttemptKey(email, ipAddress)
        );

        if (attempt == null || !attempt.isBlockedAt(Instant.now())) {
            return Optional.empty();
        }

        return Optional.of(attempt.blockedUntil());
    }

    /**
     * Registra un intento fallido y activa el bloqueo si se alcanza el límite configurado.
     *
     * <p>El recuento se actualiza de forma atómica por combinación de correo electrónico y
     * dirección IP. Conserva el bloqueo vigente aunque haya vencido la ventana de recuento.
     * Cuando se activa un nuevo bloqueo, publica su evento después de guardar el nuevo estado.</p>
     *
     * @param email     correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP del cliente
     */
    public void registerFailure(String email, String ipAddress) {
        Instant now = Instant.now();
        LoginAttemptKey key = loginAttemptKey(email, ipAddress);
        AtomicReference<LoginTemporarilyBlockedEvent> blockedEvent = new AtomicReference<>();

        loginAttemptsCache.asMap().compute(key, (ignored, currentAttempt) -> {
                    if (currentAttempt != null && currentAttempt.isBlockedAt(now)) {
                        return currentAttempt;
                    }

                    LoginAttempt updatedAttempt;

                    // TODO: Extraer a shouldStartNewWindow la condición que reinicia el recuento.
                    if (
                            currentAttempt == null
                                    || !now.isBefore(
                                    currentAttempt.windowStartedAt().plus(
                                            properties.failureWindow()
                                    )
                            )
                                    || currentAttempt.blockedUntil() != null
                    ) {
                        updatedAttempt = failedAttempt(1, now, now);
                    } else {
                        updatedAttempt = failedAttempt(
                                currentAttempt.failedAttempts() + 1,
                                currentAttempt.windowStartedAt(),
                                now
                        );
                    }

                    if (updatedAttempt.blockedUntil() != null) {
                        blockedEvent.set(
                                new LoginTemporarilyBlockedEvent(
                                        key.email(),
                                        key.ipAddress(),
                                        now,
                                        updatedAttempt.blockedUntil()
                                )
                        );
                    }

                    return updatedAttempt;
                }
        );

        LoginTemporarilyBlockedEvent event = blockedEvent.get();

        if (event != null) {
            applicationEventPublisher.publishEvent(event);
        }
    }

    /**
     * Elimina la entrada de caché de esa combinación tras un inicio de sesión correcto.
     *
     * @param email     correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP del cliente
     */
    public void registerSuccess(String email, String ipAddress) {
        loginAttemptsCache.invalidate(loginAttemptKey(email, ipAddress));
    }

    /**
     * Recorta y convierte a minúsculas el correo electrónico para combinarlo con la dirección IP.
     *
     * @param email     correo electrónico recibido en el inicio de sesión
     * @param ipAddress dirección IP del cliente
     * @return clave de caché correspondiente al intento
     */
    @Contract("_, _ -> new")
    private @NonNull LoginAttemptKey loginAttemptKey(
            @NonNull String email,
            String ipAddress
    ) {
        return new LoginAttemptKey(
                email.strip().toLowerCase(Locale.ROOT),
                ipAddress
        );
    }

    /**
     * Crea el estado del recuento y calcula el fin del bloqueo si se alcanza el límite.
     *
     * @param failedAttempts  número de intentos fallidos acumulados
     * @param windowStartedAt instante de inicio de la ventana de conteo
     * @param now             instante de referencia para calcular el fin del bloqueo
     * @return estado actualizado del intento
     */
    private @NonNull LoginAttempt failedAttempt(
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
}
