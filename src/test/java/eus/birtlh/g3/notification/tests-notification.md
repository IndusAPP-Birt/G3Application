# Tests del módulo de notificaciones

**24 métodos en el plan**. Los métodos parametrizados pueden cubrir varios casos.

## Servicios de envío

### `SmtpEmailNotificationServiceTest`

- `enviarCorreo_usaElRemitenteConfiguradoYConservaDestinatarioAsuntoYCuerpo`
- `enviarCorreo_propagaElErrorDelServidorDeCorreo`

Capturar el `SimpleMailMessage` que recibe `JavaMailSender`. Usar un remitente
de prueba y simular el fallo de envío.

### `TelegramNotificationServiceTest`

- `enviarMensaje_publicaElFormularioConElChatYElTexto`
- `enviarMensaje_propagaElErrorHttp`

Comprobar el `POST`, la ruta del bot y los campos `chat_id` y `text` del formulario.
Usar un servidor simulado y valores de prueba.

## Avisos de autenticación

### `LoginTemporarilyBlockedEmailNotificationListenerTest`

- `notificarBloqueo_enviaUnCorreoACadaAdministradorHabilitado`
- `notificarBloqueo_sinAdministradoresHabilitadosOmiteElEnvio`
- `notificarBloqueo_siFallaUnCorreoContinuaConElSiguienteAdministrador`

Verificar el filtro por rol y habilitación, los destinatarios y el contenido del
aviso. Usar fechas fijas para comprobar el inicio y fin del bloqueo en `Europe/Madrid`.

## Avisos de incidencias

### `IncidentAssignedNotificationListenerTest`

- `notificarAsignacion_enviaCorreoYTelegramConLosDatosDeLaIncidencia`
- `notificarAsignacion_siFaltaLaIncidenciaOElTecnicoOmiteLosEnvios`
- `notificarAsignacion_siFaltaElInspectorIndicaNoDisponible`
- `notificarAsignacion_siFallaUnCanalMantieneElEnvioPorElOtro`

Parametrizar asignación y reasignación. Comprobar el destinatario, los códigos de
incidencia y preventivo, la máquina, la descripción, la gravedad y quién asignó.
Simular por separado el fallo de correo y el de Telegram.

### `IncidentResolutionRejectedNotificationListenerTest`

- `notificarRechazo_enviaCorreoYTelegramConElCodigoREJYElMotivo`
- `notificarRechazo_siFaltaElTecnicoOmiteLosEnvios`
- `notificarRechazo_siFallaUnCanalMantieneElEnvioPorElOtro`

Comprobar que ambos avisos incluyen el código de incidencia, el mismo código
de rechazo y el motivo. El correo se dirige al técnico del evento.

### `IncidentResponsibleInspectorReassignedNotificationListenerTest`

- `notificarTraspaso_enviaLosAvisosConLosDatosDelNuevoResponsable`
- `notificarTraspaso_siFaltaLaIncidenciaOElInspectorOmiteLosEnvios`
- `notificarTraspaso_siFaltaElAdministradorIndicaNoDisponible`
- `notificarTraspaso_siFallaUnCanalMantieneElEnvioPorElOtro`

Comprobar que el correo se dirige al nuevo inspector y que los avisos incluyen
la incidencia, el preventivo, la máquina, la descripción, la gravedad y quién
realizó el traspaso.

## Avisos de preventivos

### `PreventiveAssignedNotificationListenerTest`

- `notificarAsignacion_enviaCorreoYTelegramConLosDatosDelPreventivo`
- `notificarAsignacion_siFaltaElPreventivoOElInspectorOmiteLosEnvios`
- `notificarAsignacion_siFaltaElAdministradorIndicaSinRegistrar`
- `notificarAsignacion_siFallaUnCanalMantieneElEnvioPorElOtro`

Parametrizar asignación y reasignación. Comprobar el destinatario, el código
del preventivo, el plan, la máquina, la fecha prevista y quién asignó.

## `NotificationFlowIntegrationTest` · Entrega tras confirmar la transacción

- `publicarEventoTransaccional_enviaLosAvisosSoloTrasConfirmar`
- `publicarEventoTransaccional_siSeRevierteLaTransaccionOmiteLosEnvios`

Parametrizar los cuatro eventos transaccionales de incidencias y preventivos.
Publicar cada evento dentro de una transacción controlada. Comprobar que no
hay envíos antes del commit ni tras un rollback. Usar servicios de envío
simulados y las plantillas reales del módulo.
