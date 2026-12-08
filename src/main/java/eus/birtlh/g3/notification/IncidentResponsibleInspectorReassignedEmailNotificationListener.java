package eus.birtlh.g3.notification;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentResponsibleInspectorReassignedEvent;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Avisa por correo al inspector que asume la gestión de una incidencia.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IncidentResponsibleInspectorReassignedEmailNotificationListener {

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;

    /**
     * Envía el aviso tras confirmarse el cambio de responsable.
     *
     * @param event evento que identifica la incidencia y el inspector entrante
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(IncidentResponsibleInspectorReassignedEvent event) {
        Incident incident = incidentRepository.findById(event.incidentId())
                .orElse(null);
        User inspector = userRepository.findById(event.inspectorId())
                .orElse(null);

        if (incident == null || inspector == null) {
            log.warn(
                    "No se puede enviar el correo de cambio de inspector de la incidencia {}.",
                    event.incidentId()
            );
            return;
        }

        EmailNotification notification = new EmailNotification(
                inspector.getEmail(),
                "Cambio de inspector responsable de una incidencia",
                """
                Ahora eres el inspector responsable de esta incidencia.

                Incidencia: %s
                Descripción: %s
                Gravedad: %s
                """.formatted(incident.getIncidentCode(), incident.getDescription(), incident.getSeverity())
        );

        try {
            emailNotificationService.sendEmail(notification);
        } catch (MailException exception) {
            log.error(
                    "No se ha podido avisar por correo al inspector {} de la incidencia {}.",
                    event.inspectorId(),
                    event.incidentId(),
                    exception
            );
        }
    }
}
