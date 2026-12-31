package eus.birtlh.g3.notification.incident;

import eus.birtlh.g3.incident.event.IncidentResolutionRejectedEvent;
import eus.birtlh.g3.notification.email.EmailNotification;
import eus.birtlh.g3.notification.email.EmailNotificationService;
import eus.birtlh.g3.notification.telegram.TelegramNotificationService;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Notifica el rechazo de una resolución al técnico asignado y al chat central de Telegram.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IncidentResolutionRejectedNotificationListener {

    private static final String EMAIL_BODY_TEMPLATE =
            loadTemplate("notifications/email/incident-resolution-rejected.txt");
    private static final String TELEGRAM_BODY_TEMPLATE =
            loadTemplate("notifications/telegram/incident-resolution-rejected.txt");

    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;
    private final TelegramNotificationService telegramNotificationService;

    /**
     * Envía al técnico asignado y al chat central de Telegram el código REJ y el motivo del rechazo
     * tras confirmar la transacción que devuelve la incidencia a {@code IN_PROGRESS}.
     *
     * @param event códigos funcionales de la incidencia y del rechazo, ID del técnico asignado y motivo del rechazo
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(@NonNull IncidentResolutionRejectedEvent event) {
        User technician = userRepository.findById(event.technicianId())
                .orElse(null);

        if (technician == null) {
            log.warn(
                    "Se omiten los avisos de rechazo de la incidencia {} porque no se encontró al técnico {}.",
                    event.incidentCode(),
                    event.technicianId()
            );
            return;
        }

        // TODO: Omitir los apellidos cuando no estén disponibles para evitar mostrar null en Telegram.
        String technicianName = "%s %s".formatted(technician.getName(), technician.getLastName());
        String subject = "Resolución rechazada · Incidencia %s".formatted(event.incidentCode());
        String emailBody = EMAIL_BODY_TEMPLATE.formatted(
                event.incidentCode(),
                event.rejectionActionCode(),
                event.reason()
        );

        String telegramBody = TELEGRAM_BODY_TEMPLATE.formatted(
                event.incidentCode(),
                event.rejectionActionCode(),
                technicianName,
                event.reason()
        );

        try {
            emailNotificationService.sendEmail(
                    new EmailNotification(
                            technician.getEmail(),
                            subject,
                            emailBody
                    )
            );
        } catch (MailException exception) {
            log.error(
                    "No se ha podido enviar el correo de rechazo de la incidencia {}.",
                    event.incidentCode(),
                    exception
            );
        }

        try {
            telegramNotificationService.sendMessage(telegramBody);
        } catch (RestClientException exception) {
            log.error(
                    "No se ha podido enviar a Telegram el rechazo de la incidencia {}.",
                    event.incidentCode(),
                    exception
            );
        }
    }

    /**
     * Lee en UTF-8 una plantilla del aviso de rechazo.
     *
     * @param path ruta de la plantilla en los recursos de la aplicación
     * @return contenido de la plantilla
     * @throws UncheckedIOException si no se puede leer la plantilla
     */
    private static @NonNull String loadTemplate(String path) {
        var resource = new ClassPathResource(path);

        try {
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "No se pudo cargar la plantilla de notificación: " + path,
                    exception
            );
        }
    }
}
