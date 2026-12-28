<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Notificaciones

El módulo envía avisos por correo electrónico y Telegram para eventos de autenticación, incidencias y preventivos.

## Índice

- [Canales de envío](#canales-de-envío)
- [Autenticación](#autenticación)
- [Incidencias](#incidencias)
- [Preventivos](#preventivos)

---

## Canales de envío

### [EmailNotification.java](../../src/main/java/eus/birtlh/g3/notification/email/EmailNotification.java)

Agrupa destinatario, asunto y cuerpo para los servicios de correo.

**🧪 Tests**

- [NotificationFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/notification/NotificationFlowIntegrationTest.java)
- [LoginTemporarilyBlockedEmailNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/auth/LoginTemporarilyBlockedEmailNotificationListenerTest.java)
- [SmtpEmailNotificationServiceTest](../../src/test/java/eus/birtlh/g3/notification/email/SmtpEmailNotificationServiceTest.java)
- [IncidentAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentAssignedNotificationListenerTest.java)
- [IncidentResolutionRejectedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResolutionRejectedNotificationListenerTest.java)
- [IncidentResponsibleInspectorReassignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResponsibleInspectorReassignedNotificationListenerTest.java)
- [PreventiveAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/preventive/PreventiveAssignedNotificationListenerTest.java)

### [EmailNotificationService.java](../../src/main/java/eus/birtlh/g3/notification/email/EmailNotificationService.java)

Define el contrato de envío de correo que utilizan los listeners.

**🧪 Tests**

- [NotificationFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/notification/NotificationFlowIntegrationTest.java)
- [LoginTemporarilyBlockedEmailNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/auth/LoginTemporarilyBlockedEmailNotificationListenerTest.java)
- [IncidentAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentAssignedNotificationListenerTest.java)
- [IncidentResolutionRejectedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResolutionRejectedNotificationListenerTest.java)
- [IncidentResponsibleInspectorReassignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResponsibleInspectorReassignedNotificationListenerTest.java)
- [PreventiveAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/preventive/PreventiveAssignedNotificationListenerTest.java)

### [SmtpEmailNotificationService.java](../../src/main/java/eus/birtlh/g3/notification/email/SmtpEmailNotificationService.java)

Construye y envía el correo mediante `JavaMailSender`, con el remitente configurado.

**🧪 Tests.** [SmtpEmailNotificationServiceTest](../../src/test/java/eus/birtlh/g3/notification/email/SmtpEmailNotificationServiceTest.java)

### [TelegramNotificationService.java](../../src/main/java/eus/birtlh/g3/notification/telegram/TelegramNotificationService.java)

Envía mensajes al chat central mediante la API de Telegram, usando el token y el ID configurados.

**🧪 Tests**

- [NotificationFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/notification/NotificationFlowIntegrationTest.java)
- [IncidentAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentAssignedNotificationListenerTest.java)
- [IncidentResolutionRejectedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResolutionRejectedNotificationListenerTest.java)
- [IncidentResponsibleInspectorReassignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResponsibleInspectorReassignedNotificationListenerTest.java)
- [PreventiveAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/preventive/PreventiveAssignedNotificationListenerTest.java)
- [TelegramNotificationServiceTest](../../src/test/java/eus/birtlh/g3/notification/telegram/TelegramNotificationServiceTest.java)

- **📌 TODO.** Configurar tiempos de espera de conexión y respuesta para limitar el bloqueo de los envíos.


---

## Autenticación

### [LoginTemporarilyBlockedEmailNotificationListener.java](../../src/main/java/eus/birtlh/g3/notification/auth/LoginTemporarilyBlockedEmailNotificationListener.java)

Al recibir un bloqueo, envía una alerta a cada administrador habilitado. Registra los fallos individuales y continúa con los demás.

**🧪 Tests.** [LoginTemporarilyBlockedEmailNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/auth/LoginTemporarilyBlockedEmailNotificationListenerTest.java)

- **📌 TODO.** Valorar desacoplar el envío de correos del procesamiento del bloqueo para evitar que SMTP retrase la petición de inicio de sesión.


---

## Incidencias

### [IncidentAssignedNotificationListener.java](../../src/main/java/eus/birtlh/g3/notification/incident/IncidentAssignedNotificationListener.java)

Tras confirmarse la asignación o reasignación, prepara un correo para el técnico y un aviso para Telegram.

**🧪 Tests.** [NotificationFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/notification/NotificationFlowIntegrationTest.java), [IncidentAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentAssignedNotificationListenerTest.java)

### [IncidentResponsibleInspectorReassignedNotificationListener.java](../../src/main/java/eus/birtlh/g3/notification/incident/IncidentResponsibleInspectorReassignedNotificationListener.java)

Tras confirmarse el cambio de responsable, avisa al nuevo inspector por correo y al chat central por Telegram.

**🧪 Tests.** [NotificationFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/notification/NotificationFlowIntegrationTest.java), [IncidentResponsibleInspectorReassignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResponsibleInspectorReassignedNotificationListenerTest.java)

### [IncidentResolutionRejectedNotificationListener.java](../../src/main/java/eus/birtlh/g3/notification/incident/IncidentResolutionRejectedNotificationListener.java)

Tras confirmarse un rechazo, comunica al técnico y al chat central el código REJ y el motivo.

**🧪 Tests.** [NotificationFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/notification/NotificationFlowIntegrationTest.java), [IncidentResolutionRejectedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResolutionRejectedNotificationListenerTest.java)

- **📌 TODO.** Omitir los apellidos cuando no estén disponibles para evitar mostrar null en Telegram.


---

## Preventivos

### [PreventiveAssignedNotificationListener.java](../../src/main/java/eus/birtlh/g3/notification/preventive/PreventiveAssignedNotificationListener.java)

Tras confirmarse la asignación o reasignación de un preventivo, prepara el correo al inspector y el aviso a Telegram.

**🧪 Tests.** [NotificationFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/notification/NotificationFlowIntegrationTest.java), [PreventiveAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/preventive/PreventiveAssignedNotificationListenerTest.java)

</div>
