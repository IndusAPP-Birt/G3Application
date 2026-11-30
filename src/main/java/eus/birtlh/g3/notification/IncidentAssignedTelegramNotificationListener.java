package eus.birtlh.g3.notification;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.event.IncidentAssignedEvent;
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
 * Envía una notificación central de Telegram cuando se asigna una incidencia a un técnico.
 *
 * <p>Escucha el evento después de confirmar la asignación y obtiene de nuevo los datos de la
 * incidencia y del técnico para construir el mensaje. Los fallos del proveedor se registran sin
 * afectar a la incidencia ya persistida.</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class IncidentAssignedTelegramNotificationListener {

    private final IncidentRepository incidentRepository;
    private final UserRepository userRepository;
    private final TelegramNotificationService telegramNotificationService;

    /**
     * Procesa una asignación confirmada y la comunica al chat central de Telegram.
     *
     * <p>Resuelve de nuevo la incidencia y el técnico mediante sus identificadores para construir
     * el mensaje sin acoplar el evento a entidades JPA.</p>
     *
     * @param event evento publicado al asignar un técnico a una incidencia
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(IncidentAssignedEvent event) {
        Incident incident = incidentRepository.findById(event.incidentId())
                .orElse(null);
        User maintenanceTechnician = userRepository.findById(event.maintenanceTechnicianId())
                .orElse(null);

        if (incident == null || maintenanceTechnician == null) {
            log.warn(
                    "No se puede enviar la notificación de Telegram de la incidencia {}.",
                    event.incidentId()
            );
            return;
        }

        String message = """
                Nueva incidencia de mantenimiento asignada

                Incidencia: %s
                Descripción: %s
                Gravedad: %s
                Técnico asignado: %s
                """.formatted(
                incident.getId(),
                incident.getDescription(),
                incident.getSeverity(),
                maintenanceTechnician.getEmail()
        );

        try {
            telegramNotificationService.sendMessage(message);
        } catch (RestClientException exception) {
            log.error(
                    "No se ha podido enviar por Telegram la asignación de la incidencia {}.",
                    event.incidentId(),
                    exception
            );
        }
    }
}
