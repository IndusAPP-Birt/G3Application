package eus.birtlh.g3.notification.email;

/**
 * Servicio de envío de notificaciones por correo electrónico.
 */
public interface EmailNotificationService {

    /**
     * Envía un mensaje de correo electrónico.
     *
     * @param emailNotification mensaje que se desea enviar
     * @throws org.springframework.mail.MailException si falla el envío del correo
     */
    void sendEmail(EmailNotification emailNotification);
}
