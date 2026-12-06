# G3 — Backlog técnico

Registro de mejoras identificadas en la revisión de la versión `0.2.0`. No implica implementación ni validación. Prioridades y estados según la última revisión documental. Las nuevas mejoras FUN y sus decisiones de diseño se registran como propuestas pendientes de confirmación.

## Seguridad y restricciones funcionales

| ID | Mejora | Prioridad | Estado |
|---|---|---|---|
| SEG-01 | Protección de cuentas administrativas | Alta | Implementada |
| SEG-02 | Activación de asignaciones preventivas | Alta | Implementada |
| SEG-03 | Habilitación del inspector destinatario | Alta | Implementada |
| SEG-04 | Elegibilidad de generación automática | Alta | Implementada |
| SEG-05 | Consulta de incidencias de preventivos por inspectores | Alta | Implementada |
| SEG-06 | Invalidación anticipada de JWT | Media | Pendiente |
| SEG-07 | Política CORS | Alta | Pendiente |
| SEG-08 | Reasignación de inspectores en preventivos | Alta | Pendiente |
| SEG-09 | Reasignación de técnicos en incidencias | Alta | Pendiente |
| SEG-10 | Limitación temporal de intentos de inicio de sesión | Alta | Implementada |
| SEG-11 | Notificación de bloqueos temporales de inicio de sesión | Media | Implementada |
| SEG-12 | Entrega asíncrona de alertas de bloqueo | Media | Pendiente |

### SEG-01 — Cuentas administrativas

`UserService`: impedir que el administrador se deshabilite o cambie su propio rol. Permitir deshabilitar o cambiar el rol de otro administrador solo si permanece al menos uno habilitado.

### SEG-02 — Activación de asignaciones

`PUT /api/preventive-plan-assignments/{id}`: permitir la activación solo con plan activo y máquina `ACTIVE`. Permitir la desactivación independientemente de ambos estados. Tras validar, reclasificar la actualización como C.

### SEG-03 — Inspector habilitado

`PUT /api/preventives/{id}/assignment`: exigir inspector existente, habilitado y con rol adecuado. Aplicar también a SEG-08. Si falla la validación, no modificar el recurso ni publicar el evento de asignación.

### SEG-04 — Generación automática

`PreventiveGenerationService`: generar únicamente cuando la asignación y el plan estén activos, la máquina esté `ACTIVE` y se cumplan las condiciones temporales. Si no procede la generación, no avanzar `nextDueDate`. Mantener el avance habitual tras una generación correcta.

### SEG-05 — Consulta de incidencias de preventivos

`GET /api/preventives/{preventiveId}/incidents`: mantener acceso global de solo lectura para administradores e inspectores, también cuando el inspector no sea el actualmente asignado al preventivo. Mantener la denegación al técnico. La consulta del conjunto no concede permisos de gestión individual: crear incidencias, iniciar o completar preventivos y cualquier otra operación de modificación continúan limitadas al inspector actualmente asignado.

### SEG-06 — Invalidación anticipada de JWT

Invalidar tokens anteriores al deshabilitar cuentas, modificar roles o cambiar contraseñas. La rehabilitación no debe reactivar tokens invalidados. Mantener la validación criptográfica, temporal y de emisor. Solución técnica pendiente; revocación por logout fuera del alcance. Reevaluar prioridad antes de producción real.

### SEG-07 — CORS

Configurar orígenes explícitos y externalizados por entorno; métodos GET, POST, PUT y preflight OPTIONS; cabeceras Authorization, Content-Type y Accept; exposición de Location cuando sea necesaria. Evitar comodines indiscriminados y cookies de autenticación. Integrar con Spring Security sin ampliar permisos. Validar orígenes autorizados y no autorizados antes de completar la integración.

### SEG-08 — Reasignación de inspectores

Permitir al administrador reasignar puntualmente preventivos en `ASSIGNED` o `IN_PROGRESS` a inspectores habilitados. `PENDING` conserva la asignación inicial y `COMPLETED` no admite reasignación. Mantener estado, trabajo, fecha de inicio e incidencias. El inspector anterior pierde los permisos derivados de la asignación y el nuevo los adquiere; actualizar las consultas correspondientes.

No transferir automáticamente las incidencias vinculadas, ni alterar sus técnicos o estados. Se recomienda notificar al nuevo inspector; endpoint, evento y notificación al anterior pendientes de diseño.

### SEG-09 — Reasignación de técnicos

Permitir al inspector asociado vigente reasignar puntualmente técnicos habilitados en `ASSIGNED` o `IN_PROGRESS`. `OPEN` conserva la asignación inicial; `RESOLVED` y `CLOSED` no admiten reasignación. Conservar estado, actuaciones y autores. Actualizar permisos y consultas del técnico anterior y del nuevo. Se recomienda notificar al nuevo técnico; endpoint y detalles del evento pendientes de diseño.

Contemplar el cambio puntual del inspector asociado a una incidencia utilizando la relación existente, sin añadir campos a `Incident`. El inspector vigente podrá asignar y reasignar técnicos. El rol autorizado para cambiar el inspector y los estados compatibles quedan pendientes de definición; revisar también las consultas por comunicador y los permisos afectados. El cambio no se propaga desde el preventivo. Se acepta la posible pérdida de referencia al comunicador original (EVO-02).

Para SEG-08 y SEG-09, comprobar los permisos con las asignaciones vigentes aunque el usuario anterior conserve un JWT válido. Coordinar la validación del técnico con API-03. El histórico de reasignaciones no es requisito actual.

### SEG-10 — Limitación temporal de inicio de sesión

Limitar los intentos fallidos de `POST /api/auth/login` mediante una caché local Caffeine. Contabilizar los fallos por correo electrónico normalizado e IP cliente; tras alcanzar el umbral configurado dentro de una ventana temporal, bloquear nuevos intentos durante un periodo limitado. En caso de bloqueo, devolver HTTP 429 con `Retry-After`; eliminar el contador tras un inicio de sesión correcto.

Externalizar umbral, ventana, duración del bloqueo y tamaño máximo de caché. No registrar contraseñas ni datos sensibles en logs. La solución es válida con una única instancia de la API: se reinicia al redeploy o reinicio y no se comparte entre réplicas. Si se escala horizontalmente, sustituir el estado local por Redis o aplicar el límite en un proxy/WAF. No deshabilita cuentas ni revoca JWT.

### SEG-11 — Notificación de bloqueos temporales de inicio de sesión

Al pasar una combinación de correo electrónico e IP cliente de no bloqueada a bloqueada por SEG-10, publicar un único evento de dominio con el correo normalizado, la IP, el instante y el fin del bloqueo. No publicar eventos adicionales mientras el mismo bloqueo siga vigente, ni incluir contraseñas o credenciales en eventos, logs o notificaciones.

Notificar el bloqueo a los administradores habilitados y valorar también el chat central de Telegram. Definir destinatarios, canal o canales, contenido y tratamiento de errores sin afectar al bloqueo ni a la respuesta de login. El bloqueo es temporal para la combinación de correo e IP; no implica deshabilitar la cuenta. Depende de SEG-10.

### SEG-12 — Entrega asíncrona de alertas de bloqueo

Procesar fuera de la petición de inicio de sesión el correo generado por SEG-11, para que la
latencia o un error SMTP no retrasen la respuesta de autenticación ni alteren el bloqueo ya
registrado. Definir executor, límites de tiempo y tratamiento de rechazos; registrar los fallos
sin incluir contraseñas ni credenciales. La entrega garantizada mediante cola persistente u
outbox queda fuera de este alcance inicial.

## Mejoras funcionales e integración

| ID | Mejora | Prioridad propuesta | Estado |
|---|---|---|---|
| FUN-01 | Consulta de usuarios habilitados por rol | Alta | Implementada |
| FUN-02 | Códigos funcionales de entidades | Alta | Implementada |
| FUN-03 | Rechazo de resolución de incidencias | Alta | Pendiente de definición |

### FUN-01 — Usuarios habilitados por rol

Implementado `GET /api/users/active-by-role?role=...`, que devuelve una página de usuarios
habilitados con el rol solicitado. El administrador puede consultar cualquier rol; el inspector
solo técnicos de mantenimiento; el técnico no puede acceder. La consulta no sustituye las
validaciones de asignación del backend. Coordinar su uso con SEG-03, SEG-08 y SEG-09.

### FUN-02 — Códigos funcionales

Implementados los códigos funcionales de usuarios (`USR`), planes preventivos (`PLN`),
asignaciones (`PPA`), ejecuciones preventivas (`PRV`) y actuaciones de incidencias (`ACT`).
Cada uno tiene un prefijo y siete
dígitos, es único e inmutable y dispone de consulta por código. Los datos iniciales incluyen
estos códigos. Las máquinas utilizan `assetCode` y las incidencias conservan su código `INC`.
La API mantiene los IDs técnicos en sus relaciones y aplica los permisos de cada recurso.

El registro de una actuación devuelve su `incidentActionCode`. La consulta
`GET /api/incidents/actions/by-code/{incidentActionCode}` aplica los permisos de lectura
del detalle de la incidencia. La generación concurrente se tratará en la revisión conjunta
de concurrencia y el formato regional en EVO-04.

### FUN-03 — No conformidad con la resolución

Permitir al inspector asociado vigente rechazar la resolución de una incidencia en estado `RESOLVED`, devolviéndola a `IN_PROGRESS` y notificando la no conformidad al técnico asignado. Mantener técnico, actuaciones y autores; no permitir el rechazo desde `CLOSED`. Propuesta: `PUT /api/incidents/{id}/reject-resolution`. Valorar motivo obligatorio, su conservación y la exigencia de una nueva actuación antes de volver a resolver. Revisar el tratamiento de la fecha de resolución al retroceder de estado, el evento de notificación y la posibilidad de rechazos sucesivos. Coordinar con SEG-09. No requiere nuevos estados; contrato y persistencia de la no conformidad pendientes de diseño.

## Contrato REST

| ID | Observación | Prioridad / estado |
|---|---|---|
| API-01 | `POST /api/incidents/{id}/actions` devuelve Location hacia `/api/incidents/{id}/actions/{actionId}`, sin GET individual disponible. Revisar la respuesta o incorporar la consulta. | Baja propuesta / pendiente de revisión |
| API-02 | Incorporar `WWW-Authenticate: Bearer` a las respuestas 401 del `RestAuthenticationEntryPoint`, conservando el contrato JSON. | Baja / pendiente |
| API-03 | Distinguir técnico sin rol adecuado de técnico deshabilitado al asignar incidencias. | Baja propuesta / pendiente |

### API-03 — Elegibilidad del técnico asignado

En la asignación de técnicos, conservar `UserIsNotMaintenanceTechnicianException` únicamente para usuarios cuyo rol no sea `ROLE_MAINTENANCE_TECHNICIAN`. Incorporar `MaintenanceTechnicianDisabledException` cuando el técnico tenga el rol correcto, pero esté deshabilitado. Ambos casos devuelven HTTP 400 con un mensaje específico. Aplicar la distinción tanto a la asignación inicial como a la futura reasignación de SEG-09; si falla la validación, no modificar la incidencia ni publicar eventos.

## Evoluciones futuras (fuera del alcance actual)

| ID | Evolución |
|---|---|
| EVO-01 | Histórico de asignaciones, reasignaciones y cambios de inspector asociado: recurso, responsable anterior/nuevo, actor, fecha, estado y posible motivo. |
| EVO-02 | Separar comunicador original y responsable vigente de una incidencia; adaptar consultas y autorización, preservando la autoría original. No se garantiza recuperar información histórica no conservada. |
| EVO-03 | Transferencia coordinada y opcional de incidencias vinculadas a preventivos, con selección de recursos, validaciones y trazabilidad. Sin propagación automática en el alcance actual. |
| EVO-04 | Formato de los códigos funcionales independiente de la configuración regional de la JVM (FUN-02). |

Prioridades y diseño de EVO pendientes; no condicionan el cierre de las mejoras SEG.

### EVO-04 — Formato común de los códigos funcionales

Aplicar `Locale.ROOT` al formatear el número en los generadores de incidencias, usuarios,
planes, asignaciones, ejecuciones preventivas y actuaciones de incidencias. Cada código debe conservar su prefijo
(`INC`, `USR`, `PLN`, `PPA`, `PRV` o `ACT`) y contener
siete dígitos del `0` al `9`, incluidos los ceros iniciales, con independencia de la
configuración regional de la JVM. Así, los códigos generados tendrán el formato que admiten
las consultas por código. Valorar si conviene extraer el formateo a un helper o compartir
la generación completa con los futuros generadores de FUN-02.

## Seguimiento

Orden recomendado (no obligatorio): SEG-10, 11, 07, 05, 01, 03, 08, 09, 02, 04 y 06. Coordinar SEG-02/04, SEG-03/08 y SEG-05/08/09. FUN-01 y FUN-02 están implementadas. Coordinar FUN-03 con SEG-09 e incorporarla a la planificación una vez confirmados su prioridad y alcance.

Estados: Pendiente → En desarrollo → Implementada → En validación → Validada → Cerrada.

Cerrar cada mejora tras verificar los requisitos descritos, casos permitidos y denegados, transiciones, regresiones y concurrencia cuando corresponda; registrar evidencias y actualizar código, documentación, OpenAPI y Postman según impacto. Las pruebas manuales complementan las automatizadas.
