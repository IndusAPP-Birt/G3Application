package eus.birtlh.g3.notification;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentResponsibleInspectorReassignedEvent;
import eus.birtlh.g3.incident.repository.IncidentRepository;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClientException;

/**
 * Comunica al chat central de Telegram el cambio de inspector responsable de una incidencia.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IncidentResponsibleInspectorReassignedTelegramNotificationListener {

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final TelegramNotificationService telegramNotificationService;

    /**
     * Envía el aviso al chat central tras confirmarse el cambio de responsable.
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
                    "No se puede enviar a Telegram el cambio de inspector de la incidencia {}.",
                    event.incidentId()
            );
            return;
        }

        String message = """
                Cambio de inspector responsable de una incidencia

                Incidencia: %s
                Descripción: %s
                Gravedad: %s
                Inspector responsable: %s
                """.formatted(
                incident.getIncidentCode(),
                incident.getDescription(),
                incident.getSeverity(),
                inspector.getEmail()
        );

        try {
            telegramNotificationService.sendMessage(message);
        } catch (RestClientException exception) {
            log.error(
                    "No se ha podido enviar a Telegram el cambio de inspector de la incidencia {}.",
                    event.incidentId(),
                    exception
            );
        }
    }
}
