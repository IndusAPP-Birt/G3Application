package eus.birtlh.g3.notification.auth;

import eus.birtlh.g3.auth.event.LoginTemporarilyBlockedEvent;
import eus.birtlh.g3.notification.email.EmailNotification;
import eus.birtlh.g3.notification.email.EmailNotificationService;
import eus.birtlh.g3.user.Role;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Avisa por correo a los administradores habilitados cuando se bloquean temporalmente los intentos
 * de inicio de sesión para una combinación de correo electrónico y dirección IP.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class LoginTemporarilyBlockedEmailNotificationListener {

    private static final DateTimeFormatter BLOCK_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu 'a las' HH:mm:ss")
                    .withZone(ZoneId.of("Europe/Madrid"));
    private static final String EMAIL_BODY_TEMPLATE = loadEmailBodyTemplate();

    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;

    /**
     * Envía un aviso a cada administrador habilitado. Si falla un envío, registra el error y
     * continúa con los demás destinatarios.
     *
     * <p>El correo muestra el inicio y el fin del bloqueo en hora peninsular española.</p>
     *
     * @param event datos del bloqueo activado por exceso de intentos fallidos
     */
    // TODO: Valorar desacoplar el envío de correos del procesamiento del bloqueo
    //  para evitar que SMTP retrase la petición de inicio de sesión.
    @EventListener
    public void handle(LoginTemporarilyBlockedEvent event) {
        List<User> administrators = userRepository.findAllByRoleAndEnabledTrue(Role.ROLE_ADMINISTRATOR);

        if (administrators.isEmpty()) {
            log.warn(
                    "No hay administradores habilitados para notificar un bloqueo temporal de inicio de sesión."
            );
            return;
        }

        String blockedAt = BLOCK_TIME_FORMATTER.format(event.blockedAt());
        String blockedUntil = BLOCK_TIME_FORMATTER.format(event.blockedUntil());

        for (User administrator : administrators) {
            EmailNotification notification = new EmailNotification(
                    administrator.getEmail(),
                    "Alerta de seguridad: bloqueo temporal de inicio de sesión",
                    EMAIL_BODY_TEMPLATE.formatted(
                            event.email(),
                            event.ipAddress(),
                            blockedAt,
                            blockedUntil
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

    /**
     * Lee en UTF-8 la plantilla del correo de bloqueo temporal de inicio de sesión.
     *
     * @return contenido de la plantilla del correo
     * @throws UncheckedIOException si no se puede leer la plantilla
     */
    private static @NonNull String loadEmailBodyTemplate() {
        var resource = new ClassPathResource("notifications/email/login-temporarily-blocked.txt");

        try {
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "No se pudo cargar la plantilla del correo de bloqueo temporal.",
                    exception
            );
        }
    }
}
