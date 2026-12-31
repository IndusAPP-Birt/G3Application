package eus.birtlh.g3.notification.incident;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentAssignedEvent;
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
 * Notifica por correo y Telegram la asignación inicial o la reasignación de una incidencia.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IncidentAssignedNotificationListener {

    private static final String EMAIL_BODY_TEMPLATE =
            loadTemplate("notifications/email/incident-assigned.txt");
    private static final String TELEGRAM_BODY_TEMPLATE =
            loadTemplate("notifications/telegram/incident-assigned.txt");

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;
    private final TelegramNotificationService telegramNotificationService;

    /**
     * Avisa al técnico por correo y al chat central por Telegram tras confirmarse
     * la asignación o reasignación.
     *
     * <p>Si falta la incidencia o el técnico, registra el motivo por el que se omiten los avisos.
     * Los fallos de envío se registran por separado para cada canal.</p>
     *
     * @param event ID de la incidencia, ID del técnico asignado, ID del inspector que realizó
     *              la asignación y tipo de asignación
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(@NonNull IncidentAssignedEvent event) {
        Incident incident = incidentRepository
                .findForAssignmentNotificationById(event.incidentId())
                .orElse(null);
        User maintenanceTechnician = userRepository.findById(event.maintenanceTechnicianId())
                .orElse(null);

        if (incident == null || maintenanceTechnician == null) {
            log.warn(
                    "Se omiten los avisos de asignación porque no se encontró la incidencia {} o el técnico {}.",
                    event.incidentId(),
                    event.maintenanceTechnicianId()
            );
            return;
        }

        boolean reassignment = event.reassignment();
        String incidentCode = incident.getIncidentCode();
        String subject = "Incidencia %s %s".formatted(incidentCode, reassignment ? "reasignada" : "asignada");

        var preventive = incident.getPreventive();
        var machine = preventive.getPreventivePlanAssignment().getMachine();
        String machineLabel = "%s · %s".formatted(machine.getAssetCode(), machine.getName());

        User assigningInspector = userRepository.findById(event.assignedByInspectorId())
                .orElse(null);

        String inspectorName = "No disponible";
        if (assigningInspector != null) {
            String lastName = assigningInspector.getLastName();
            inspectorName = lastName == null || lastName.isBlank()
                    ? assigningInspector.getName()
                    : assigningInspector.getName() + " " + lastName;
        }

        String preventiveCode = preventive.getPreventiveCode();
        String description = incident.getDescription();
        String severity = IncidentSeverityMapper.toResponse(incident.getSeverity()).description();
        String assignedByLabel = reassignment ? "Reasignado por" : "Asignado por";
        String technicianEmail = maintenanceTechnician.getEmail();

        EmailNotification notification = new EmailNotification(
                technicianEmail,
                subject,
                EMAIL_BODY_TEMPLATE.formatted(
                        reassignment ? "reasignado" : "asignado",
                        incidentCode,
                        machineLabel,
                        preventiveCode,
                        description,
                        severity,
                        assignedByLabel,
                        inspectorName
                )
        );
        sendEmail(notification, event);

        String message = TELEGRAM_BODY_TEMPLATE.formatted(
                incidentCode,
                reassignment ? "reasignada" : "asignada",
                machineLabel,
                preventiveCode,
                description,
                severity,
                technicianEmail,
                assignedByLabel,
                inspectorName
        );
        sendTelegram(message, event);
    }

    /**
     * Envía el correo al técnico y registra el error si falla el envío.
     *
     * @param notification correo que se envía al técnico
     * @param event        datos de la asignación para el registro de errores
     */
    private void sendEmail(EmailNotification notification, IncidentAssignedEvent event) {
        try {
            emailNotificationService.sendEmail(notification);
        } catch (MailException exception) {
            log.error(
                    "No se ha podido enviar el correo de asignación de la incidencia {} al técnico {}.",
                    event.incidentId(),
                    event.maintenanceTechnicianId(),
                    exception
            );
        }
    }

    /**
     * Envía el aviso al chat central y registra el error si falla el envío.
     *
     * @param message texto del aviso de Telegram
     * @param event   datos de la asignación para el registro de errores
     */
    private void sendTelegram(String message, IncidentAssignedEvent event) {
        try {
            telegramNotificationService.sendMessage(message);
        } catch (RestClientException exception) {
            log.error(
                    "No se ha podido enviar al chat de Telegram el aviso de la incidencia {} asignada al técnico {}.",
                    event.incidentId(),
                    event.maintenanceTechnicianId(),
                    exception
            );
        }
    }

    /**
     * Lee en UTF-8 una plantilla de aviso de asignación de incidencias.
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
