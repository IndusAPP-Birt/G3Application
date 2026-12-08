# Backlog

## Funcionalidad (FUN)

| ID | Prioridad | Pendiente |
|---|---|---|
| FUN-03 | Alta | Rechazar una resolución y devolver la incidencia a `IN_PROGRESS`, con aviso al técnico. Definir motivo, tratamiento de `resolvedAt` y requisitos para volver a resolver. Sin historial de rechazos. |
| FUN-04 | Media | Dashboard con tres vistas: resumen de administración, mi trabajo y cumplimiento preventivo. |
| FUN-05 | Media | Permitir que un administrador ejecute la generación de preventivos elegibles sin esperar al cron. |
| FUN-06 | Por definir | Bandeja del inspector con incidencias comunicadas, bajo su responsabilidad o vinculadas a sus preventivos. Definir acceso al detalle. |
| FUN-07 | Por definir | Consulta de actuaciones propias del técnico, incluso si la incidencia fue reasignada o cerrada. |

## Seguridad (SEG)

| ID | Prioridad | Pendiente |
|---|---|---|
| SEG-06 | Media | Invalidar JWT al deshabilitar una cuenta o cambiar su rol o contraseña. |
| SEG-12 | Media | Enviar el correo de alerta de bloqueo fuera de la petición de login. Valorar Telegram. |

## Contrato REST (API)

| ID | Prioridad | Pendiente |
|---|---|---|
| API-02 | Baja | Añadir `WWW-Authenticate: Bearer` a las respuestas `401`, conservando el cuerpo JSON. |
| API-03 | Baja propuesta | Distinguir técnico deshabilitado de usuario con rol incorrecto al asignar o reasignar una incidencia. |

## Evoluciones (EVO)

| ID | Pendiente |
|---|---|
| EVO-01 | Registrar el historial de asignaciones y cambios de responsable. |
| EVO-03 | Permitir la transferencia coordinada de una selección de incidencias vinculadas a un preventivo. |
| EVO-05 | Avisar al inspector saliente cuando otro inspector asuma su preventivo. |

## Trabajo transversal

| Área | Pendiente |
|---|---|
| Concurrencia | Revisar las colisiones de códigos y los duplicados de preventivos al solaparse ejecuciones. |
| Persistencia | Inicializar el inspector responsable de las incidencias existentes al migrar a una base persistente. |
| Escalado | Compartir los contadores de intentos de login si se despliegan varias réplicas. |
