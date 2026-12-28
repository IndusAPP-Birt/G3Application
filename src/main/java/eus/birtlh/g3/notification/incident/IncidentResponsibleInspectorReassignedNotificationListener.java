package eus.birtlh.g3.notification.incident;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentResponsibleInspectorReassignedEvent;
import eus.birtlh.g3.incident.mapper.IncidentSeverityMapper;
import eus.birtlh.g3.incident.repository.IncidentRepository;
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
 * Notifica por correo y Telegram el cambio de inspector responsable de una incidencia.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IncidentResponsibleInspectorReassignedNotificationListener {

    private static final String EMAIL_BODY_TEMPLATE =
            loadTemplate("notifications/email/incident-responsible-inspector-reassigned.txt");
    private static final String TELEGRAM_BODY_TEMPLATE =
            loadTemplate("notifications/telegram/incident-responsible-inspector-reassigned.txt");

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;
    private final TelegramNotificationService telegramNotificationService;

    /**
     * Avisa al nuevo inspector responsable por correo y al chat central por Telegram
     * tras confirmarse el traspaso.
     *
     * <p>Si falta la incidencia o el nuevo inspector responsable, registra el motivo por el que
     * se omiten los avisos. Los fallos de envío se registran por separado para cada canal.</p>
     *
     * @param event ID de la incidencia, ID del nuevo inspector responsable e ID del administrador
     *              que realizó el traspaso
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(@NonNull IncidentResponsibleInspectorReassignedEvent event) {
        Incident incident = incidentRepository
                .findForAssignmentNotificationById(event.incidentId())
                .orElse(null);
        User inspector = userRepository.findById(event.inspectorId())
                .orElse(null);

        if (incident == null || inspector == null) {
            log.warn(
                    "Se omiten los avisos de traspaso porque no se encontró la incidencia {} o el inspector {}.",
                    event.incidentId(),
                    event.inspectorId()
            );
            return;
        }

        String incidentCode = incident.getIncidentCode();

        var preventive = incident.getPreventive();
        var machine = preventive.getPreventivePlanAssignment().getMachine();
        String machineLabel = "%s · %s".formatted(machine.getAssetCode(), machine.getName());

        User administrator = userRepository.findById(event.reassignedByAdministratorId())
                .orElse(null);

        String administratorName = "No disponible";
        if (administrator != null) {
            String lastName = administrator.getLastName();
            administratorName = lastName == null || lastName.isBlank()
                    ? administrator.getName()
                    : administrator.getName() + " " + lastName;
        }

        String preventiveCode = preventive.getPreventiveCode();
        String description = incident.getDescription();
        String severity = IncidentSeverityMapper.toResponse(incident.getSeverity()).description();
        String inspectorEmail = inspector.getEmail();

        EmailNotification notification = new EmailNotification(
                inspectorEmail,
                "Cambio de inspector responsable de la incidencia %s".formatted(incidentCode),
                EMAIL_BODY_TEMPLATE.formatted(
                        incidentCode,
                        machineLabel,
                        preventiveCode,
                        description,
                        severity,
                        administratorName
                )
        );
        sendEmail(notification, event);

        String message = TELEGRAM_BODY_TEMPLATE.formatted(
                incidentCode,
                machineLabel,
                preventiveCode,
                description,
                severity,
                inspectorEmail,
                administratorName
        );
        sendTelegram(message, event);
    }

    /**
     * Envía el correo al nuevo inspector responsable y registra el error si falla el envío.
     *
     * @param notification correo que se envía al nuevo inspector responsable
     * @param event        datos del traspaso para el registro de errores
     */
    private void sendEmail(
            EmailNotification notification,
            IncidentResponsibleInspectorReassignedEvent event
    ) {
        try {
            emailNotificationService.sendEmail(notification);
        } catch (MailException exception) {
            log.error(
                    "No se ha podido enviar el correo de cambio de responsable de la incidencia {} al inspector {}.",
                    event.incidentId(),
                    event.inspectorId(),
                    exception
            );
        }
    }

    /**
     * Envía el aviso al chat central y registra el error si falla el envío.
     *
     * @param message texto del aviso de Telegram
     * @param event   datos del traspaso para el registro de errores
     */
    private void sendTelegram(
            String message,
            IncidentResponsibleInspectorReassignedEvent event
    ) {
        try {
            telegramNotificationService.sendMessage(message);
        } catch (RestClientException exception) {
            log.error(
                    "No se ha podido enviar al chat de Telegram el aviso de traspaso de la incidencia {} al inspector {}.",
                    event.incidentId(),
                    event.inspectorId(),
                    exception
            );
        }
    }

    /**
     * Lee en UTF-8 una plantilla de aviso de traspaso de una incidencia.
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
