package eus.birtlh.g3.notification.email;

/**
 * Datos de una notificación por correo electrónico.
 *
 * @param recipient dirección de correo electrónico del destinatario
 * @param subject   asunto del mensaje
 * @param body      cuerpo del mensaje en texto plano
 */
public record EmailNotification(
        String recipient,
        String subject,
        String body
) {
}
