package eus.birtlh.g3.notification;

import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.event.PreventiveAssignedEvent;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
import eus.birtlh.g3.user.User;
import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClientException;

/**
 * Comunica al chat central de Telegram la asignación inicial o la reasignación de un preventivo.
 *
 * <p>Escucha el evento después de confirmar la asignación y obtiene de nuevo los datos del
 * preventivo y del inspector para construir el mensaje. Los fallos del proveedor se registran
 * sin afectar a la ejecución preventiva ya persistida.</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PreventiveAssignedTelegramNotificationListener {

    private final PreventiveRepository preventiveRepository;
    private final UserRepository userRepository;
    private final TelegramNotificationService telegramNotificationService;

    /**
     * Identifica la asignación inicial o la reasignación en el título del mensaje al chat central.
     *
     * <p>Resuelve de nuevo el preventivo y el inspector mediante sus identificadores para
     * construir el mensaje sin acoplar el evento a entidades JPA.</p>
     *
     * @param event evento que identifica al preventivo, al inspector entrante y el tipo de asignación
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(PreventiveAssignedEvent event) {
        Preventive preventive = preventiveRepository.findById(event.preventiveId())
                .orElse(null);
        User inspector = userRepository.findById(event.inspectorId())
                .orElse(null);

        if (preventive == null || inspector == null) {
            log.warn(
                    "No se puede enviar la notificación de Telegram del preventivo {}.",
                    event.preventiveId()
            );
            return;
        }

        String title = event.reassignment()
                ? "Reasignación de mantenimiento preventivo"
                : "Nueva asignación de mantenimiento preventivo";

        String message = """
                %s
                
                Preventivo: %s
                Fecha prevista: %s
                Inspector asignado: %s
                """.formatted(
                title,
                preventive.getPlanName(),
                preventive.getDueDate(),
                inspector.getEmail()
        );

        try {
            telegramNotificationService.sendMessage(message);
        } catch (RestClientException exception) {
            log.error(
                    "No se ha podido enviar por Telegram la asignación del preventivo {}.",
                    event.preventiveId(),
                    exception
            );
        }
    }
}
