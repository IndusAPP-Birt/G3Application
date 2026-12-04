package eus.birtlh.g3.notification;

import eus.birtlh.g3.auth.event.LoginTemporarilyBlockedEvent;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Envía una alerta por correo a los administradores habilitados cuando se bloquea temporalmente
 * un inicio de sesión.
 *
 * <p>Los fallos de envío se registran sin afectar al bloqueo ni a la respuesta de autenticación.</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class LoginTemporarilyBlockedEmailNotificationListener {

    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;

    /**
     * Notifica a cada administrador habilitado el nuevo bloqueo temporal.
     *
     * @param event evento publicado al activar el bloqueo por exceso de intentos fallidos
     */
    @EventListener
    public void handle(LoginTemporarilyBlockedEvent event) {
        List<User> administrators = userRepository.findAllByRoleAndEnabledTrue(
                Role.ROLE_ADMINISTRATOR
        );

        if (administrators.isEmpty()) {
            log.warn(
                    "No hay administradores habilitados para notificar un bloqueo temporal de inicio de sesión."
            );
            return;
        }

        for (User administrator : administrators) {
            EmailNotification notification = new EmailNotification(
                    administrator.getEmail(),
                    "Alerta de seguridad: bloqueo temporal de inicio de sesión",
                    """
                    Se ha bloqueado temporalmente un inicio de sesión por exceso de intentos fallidos.

                    Correo intentado: %s
                    IP cliente: %s
                    Inicio del bloqueo: %s
                    Fin del bloqueo: %s
                    """.formatted(
                            event.email(),
                            event.ipAddress(),
                            event.blockedAt(),
                            event.blockedUntil()
                    )
            );

            try {
                emailNotificationService.sendEmail(notification);
            } catch (MailException exception) {
                log.error(
                        "No se ha podido enviar la alerta de bloqueo temporal al administrador {}.",
                        administrator.getId(),
                        exception
                );
            }
        }
    }
}
