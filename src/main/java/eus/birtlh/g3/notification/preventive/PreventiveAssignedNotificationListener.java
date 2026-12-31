package eus.birtlh.g3.notification.preventive;

import eus.birtlh.g3.notification.email.EmailNotification;
import eus.birtlh.g3.notification.email.EmailNotificationService;
import eus.birtlh.g3.notification.telegram.TelegramNotificationService;
import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.event.PreventiveAssignedEvent;
import eus.birtlh.g3.preventive.repository.PreventiveRepository;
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
import java.time.format.DateTimeFormatter;

/**
 * Notifica por correo y Telegram la asignación inicial o la reasignación de un preventivo.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PreventiveAssignedNotificationListener {

    private static final DateTimeFormatter DUE_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final String EMAIL_BODY_TEMPLATE =
            loadTemplate("notifications/email/preventive-assigned.txt");
    private static final String TELEGRAM_BODY_TEMPLATE =
            loadTemplate("notifications/telegram/preventive-assigned.txt");

    private final PreventiveRepository preventiveRepository;
    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;
    private final TelegramNotificationService telegramNotificationService;

    /**
     * Avisa al inspector por correo y al chat central por Telegram tras confirmarse
     * la asignación o reasignación.
     *
     * <p>Si falta el preventivo o el inspector, registra el motivo por el que se omiten los avisos.
     * Los fallos de envío se registran por separado para cada canal.</p>
     *
     * @param event ID del preventivo, ID del inspector asignado y tipo de asignación
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(@NonNull PreventiveAssignedEvent event) {
        Preventive preventive = preventiveRepository
                .findForAssignmentNotificationById(event.preventiveId())
                .orElse(null);
        User inspector = userRepository.findById(event.inspectorId())
                .orElse(null);

        if (preventive == null || inspector == null) {
            log.warn(
                    "Se omiten los avisos de asignación porque no se encontró el preventivo {} o el inspector {}.",
                    event.preventiveId(),
                    event.inspectorId()
            );
            return;
        }

        boolean reassignment = event.reassignment();
        String action = reassignment ? "reasignado" : "asignado";
        String assignedByLabel = reassignment ? "Reasignado por" : "Asignado por";

        String preventiveCode = preventive.getPreventiveCode();
        String subject = "Preventivo %s %s".formatted(preventiveCode, action);

        var machine = preventive.getPreventivePlanAssignment().getMachine();
        String machineLabel = "%s · %s".formatted(machine.getAssetCode(), machine.getName());

        User administrator = preventive.getAssignedByAdministrator();
        String administratorName = "Sin registrar";
        if (administrator != null) {
            String lastName = administrator.getLastName();
            administratorName = lastName == null || lastName.isBlank()
                    ? administrator.getName()
                    : administrator.getName() + " " + lastName;
        }

        String planName = preventive.getPlanName();
        String dueDate = DUE_DATE_FORMATTER.format(preventive.getDueDate());
        String inspectorEmail = inspector.getEmail();

        EmailNotification notification = new EmailNotification(
                inspectorEmail,
                subject,
                EMAIL_BODY_TEMPLATE.formatted(
                        action,
                        preventiveCode,
                        planName,
                        machineLabel,
                        dueDate,
                        assignedByLabel,
                        administratorName
                )
        );
        sendEmail(notification, event);

        String message = TELEGRAM_BODY_TEMPLATE.formatted(
                preventiveCode,
                action,
                planName,
                machineLabel,
                dueDate,
                inspectorEmail,
                assignedByLabel,
                administratorName
        );
        sendTelegram(message, event);
    }

    /**
     * Envía el correo al inspector asignado y registra el error si falla el envío.
     *
     * @param notification correo que se envía al inspector asignado
     * @param event        datos de la asignación para el registro de errores
     */
    private void sendEmail(EmailNotification notification, PreventiveAssignedEvent event) {
        try {
            emailNotificationService.sendEmail(notification);
        } catch (MailException exception) {
            log.error(
                    "No se ha podido enviar el correo de asignación del preventivo {} al inspector {}.",
                    event.preventiveId(),
                    event.inspectorId(),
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
    private void sendTelegram(String message, PreventiveAssignedEvent event) {
        try {
            telegramNotificationService.sendMessage(message);
        } catch (RestClientException exception) {
            log.error(
                    "No se ha podido enviar al chat de Telegram el aviso del preventivo {} asignado al inspector {}.",
                    event.preventiveId(),
                    event.inspectorId(),
                    exception
            );
        }
    }

    /**
     * Lee en UTF-8 una plantilla de aviso de asignación o reasignación de preventivos.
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
