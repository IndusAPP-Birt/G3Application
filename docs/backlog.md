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
| SEG-07 | Política CORS | Alta | Implementada, pendiente de validación en Render |
| SEG-08 | Reasignación de inspectores en preventivos | Alta | Implementada |
| SEG-09 | Reasignación de técnicos en incidencias | Alta | Implementada |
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

La política CORS de `/api/**` lee los orígenes de `CORS_ALLOWED_ORIGINS`, separados por comas.
Usar orígenes explícitos por entorno. Admite `GET`, `POST`, `PUT` y el preflight `OPTIONS`,
acepta `Authorization`, `Content-Type` y `Accept`, y expone `Location`. Spring Security procesa
el preflight antes de la autenticación y aplica los permisos de cada ruta a la petición real.
La política deshabilita credenciales CORS.

Validar en Render el preflight desde el origen autorizado de Vercel, el rechazo de un origen
ajeno y la respuesta del login desde el navegador.

### SEG-08 — Reasignación de inspectores

El administrador utiliza `PUT /api/preventives/{id}/assignment` para la asignación inicial en
`PENDING` o para cambiar el inspector en `ASSIGNED` e `IN_PROGRESS`. El destinatario debe ser
un inspector habilitado. La reasignación conserva el estado, el trabajo, la fecha de inicio y
las incidencias con sus responsables y estados. Las consultas y los permisos del preventivo
reflejan al inspector vigente. En `COMPLETED`, la operación devuelve HTTP 409.

Cada cambio efectivo registra el administrador y la fecha de asignación y publica
`PreventiveAssignedEvent`. Tras confirmarse la transacción, el nuevo inspector recibe un
correo y el chat central de Telegram recibe un aviso que distingue asignación y reasignación.
Repetir la petición con el inspector vigente habilitado conserva los datos y evita avisos duplicados.

### SEG-09 — Reasignación de técnicos

El inspector responsable de la incidencia utiliza `PUT /api/incidents/{id}/assignment` para asignar un técnico habilitado en `OPEN` o reasignarla a otro en `ASSIGNED` o `IN_PROGRESS`. La reasignación actualiza el técnico y la fecha de asignación, conserva el estado, la fecha de inicio, las actuaciones y sus autores. Las consultas y los permisos del técnico reflejan la asignación vigente. En `RESOLVED` y `CLOSED`, la operación devuelve HTTP 409.

Cada cambio efectivo publica `IncidentAssignedEvent`. Tras confirmarse la transacción, el técnico entrante recibe un correo y el chat central de Telegram recibe un aviso. Ambos distinguen asignación inicial y reasignación. Repetir la petición con el técnico vigente habilitado conserva las fechas y evita avisos duplicados.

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
| FUN-04 | Dashboard operativo de mantenimiento | Media | Pendiente de definición |
| FUN-05 | Generación manual de todos los preventivos elegibles | Media | Pendiente de definición |
| FUN-06 | Bandeja de incidencias relacionadas con el inspector | Por definir | Pendiente de definición |
| FUN-07 | Consulta de actuaciones propias del técnico | Por definir | Pendiente de definición |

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
del detalle de la incidencia. EVO-04 unificó la generación de códigos y su formato regional.
Las colisiones entre altas simultáneas se tratarán en la revisión conjunta de concurrencia.

### FUN-03 — No conformidad con la resolución

Permitir al inspector asociado vigente rechazar la resolución de una incidencia en estado `RESOLVED`, devolviéndola a `IN_PROGRESS` y notificando la no conformidad al técnico asignado. Mantener técnico, actuaciones y autores; no permitir el rechazo desde `CLOSED`. Propuesta: `PUT /api/incidents/{id}/reject-resolution`. Valorar motivo obligatorio, su conservación y la exigencia de una nueva actuación antes de volver a resolver. Revisar el tratamiento de la fecha de resolución al retroceder de estado, el evento de notificación y la posibilidad de rechazos sucesivos. Coordinar con SEG-09. No requiere nuevos estados; contrato y persistencia de la no conformidad pendientes de diseño.

### FUN-04 — Dashboard operativo de mantenimiento

Propuesta para después de la versión `0.4.0`. La primera fase contempla tres vistas con
permisos e indicadores propios. Las rutas propuestas se concretarán al definir su contrato.

- **Resumen de administración** (`GET /api/dashboard/overview`). Mostrar preventivos vencidos
  (fecha prevista anterior a hoy y estado distinto de `COMPLETED`) y pendientes de asignar
  (`PENDING`). Ambos contadores pueden incluir el mismo preventivo. Incluir incidencias
  críticas pendientes de resolución (`OPEN`, `ASSIGNED` o `IN_PROGRESS`), incidencias
  pendientes de cierre (`RESOLVED`) y máquinas activas sin ninguna asignación activa a un plan activo.
- **Mi trabajo** (`GET /api/dashboard/me`). Obtener la identidad del JWT. Para el inspector,
  mostrar sus preventivos asignados, en curso, vencidos o que vencen hoy, y las incidencias
  bajo su responsabilidad pendientes de asignar o cerrar. Para el técnico, mostrar sus
  incidencias asignadas, en reparación o críticas pendientes de resolución y las actuaciones
  que ha registrado hoy. Tras una reasignación (SEG-08 y SEG-09), calcular la carga según el
  responsable vigente de cada recurso y la actividad según el autor de cada actuación.
- **Cumplimiento preventivo** (`GET /api/dashboard/preventives/compliance?from=…&to=…`).
  Para administración, agrupar las ejecuciones generadas por su fecha prevista (`dueDate`)
  e indicar cuántas se completaron en plazo, tarde o siguen pendientes. Calcular el porcentaje
  sobre las ejecuciones del periodo cuyo plazo ya terminó, contando en el numerador las de
  ese mismo grupo completadas en plazo. Usar la zona horaria de generación para comparar
  fechas y devolver `null` si el denominador es cero.

**Ampliaciones a valorar.** Tendencias de incidencias comunicadas y cerradas, detalle de
máquinas sin cobertura, reparto de carga por responsable y frecuencia de incidencias por
máquina. Los indicadores históricos dependen del periodo de datos conservado. El historial
de rechazos de FUN-03 queda fuera del alcance actual.

### FUN-05 — Generación manual de todos los preventivos elegibles

Permitir al administrador usar «Generar preventivos ahora» desde el listado de preventivos.
Si la aplicación estaba parada a la hora del cron, el administrador podrá lanzar la generación
al restablecer el servicio, sin esperar a la siguiente ejecución programada.
El endpoint propuesto, `POST /api/preventives/generate`, exige el rol de administrador y
ejecuta la misma generación que el cron para todas las asignaciones activas, tomando como
referencia la fecha actual en la zona horaria configurada para la generación.

Aplicar las mismas reglas de SEG-04 que en la tarea programada. La asignación y el plan deben
estar activos, la máquina debe estar en `ACTIVE` y el vencimiento debe haber entrado en su
ventana de aviso. Si procede, crear el preventivo en `PENDING` con `nextDueDate` como fecha
prevista y avanzar `nextDueDate` según el intervalo. Si no procede, conservar la planificación.
En el estudio general de concurrencia se tratará cómo evitar duplicados para una misma
asignación y vencimiento cuando se solapen dos peticiones o una petición y el cron.

### FUN-06 — Bandeja de incidencias relacionadas con el inspector

Proponer `GET /api/incidents/related-by-me` para devolver al inspector autenticado una lista
paginada de las incidencias que comunicó, que gestiona como responsable o cuyo preventivo tiene
asignado actualmente. Mostrar cada incidencia una sola vez. Mantener
`GET /api/incidents/reported-by-me` para consultar exclusivamente las que él comunicó.

**Acceso al detalle pendiente de estudio.** Si una inspectora recibe un preventivo con una
incidencia que comunicó otro inspector, la nueva bandeja mostraría esa incidencia. Si la
inspectora tampoco es responsable de la incidencia, hoy recibe HTTP 403 al abrirla.
Valorar si debe poder consultar el detalle y las actuaciones mientras tenga asignado el preventivo.
La asignación o reasignación del técnico y el cierre corresponden al inspector responsable,
según el estado.

### FUN-07 — Consulta de actuaciones propias del técnico

Proponer `GET /api/incidents/actions/performed-by-me` para el rol de técnico de mantenimiento.
Identificar al técnico mediante el JWT y devolver una lista paginada de las actuaciones que
registró como autor, incluso si la incidencia se reasignó a otro técnico o ya está cerrada.
Incluir el código de la actuación, la fecha, el trabajo registrado y el identificador de
la incidencia. La consulta del detalle de la incidencia sigue sujeta a la asignación vigente.

## Contrato REST

| ID | Observación | Prioridad / estado |
|---|---|---|
| API-01 | `POST /api/incidents/{id}/actions` devuelve en `Location` la URL de `GET /api/incidents/{id}/actions/{actionId}`, que consulta la actuación dentro de su incidencia. | Baja / Implementada |
| API-02 | Incorporar `WWW-Authenticate: Bearer` a las respuestas 401 del `RestAuthenticationEntryPoint`, conservando el contrato JSON. | Baja / pendiente |
| API-03 | Distinguir técnico sin rol adecuado de técnico deshabilitado al asignar incidencias. | Baja propuesta / pendiente |

### API-03 — Elegibilidad del técnico asignado

En la asignación de técnicos, conservar `UserIsNotMaintenanceTechnicianException` únicamente para usuarios cuyo rol no sea `ROLE_MAINTENANCE_TECHNICIAN`. Incorporar `MaintenanceTechnicianDisabledException` cuando el técnico tenga el rol correcto, pero esté deshabilitado. Ambos casos devuelven HTTP 400 con un mensaje específico. Aplicar la distinción tanto a la asignación inicial como a la reasignación de SEG-09; si falla la validación, no modificar la incidencia ni publicar eventos.

## Evoluciones

| ID | Evolución |
|---|---|
| EVO-01 | Histórico de asignaciones, reasignaciones y cambios de inspector asociado: recurso, responsable anterior/nuevo, actor, fecha, estado y posible motivo. |
| EVO-02 | Separar comunicador original y responsable vigente de una incidencia; adaptar consultas y autorización, preservando la autoría original. Implementada junto con EVO-06, pendiente de validación local. |
| EVO-03 | Transferencia coordinada y opcional de incidencias vinculadas a preventivos, con selección de recursos, validaciones y trazabilidad. Sin propagación automática en el alcance actual. |
| EVO-04 | Generación común de códigos funcionales con formato independiente de la configuración regional de la JVM (FUN-02). **Implementada.** |
| EVO-05 | Valorar un aviso directo al inspector saliente cuando otro inspector asuma su preventivo (SEG-08). |
| EVO-06 | Cambio puntual del inspector responsable de una incidencia por cualquier administrador. Implementada, pendiente de validación local. |

La prioridad y el diseño de EVO-01, EVO-03 y EVO-05 siguen pendientes y son independientes del cierre de las mejoras SEG.

### EVO-04 — Formato común de los códigos funcionales

`FunctionalCodeGenerator` centraliza la generación de los códigos `INC`, `USR`, `PLN`, `PPA`,
`PRV` y `ACT`. Cada servicio aporta el prefijo y la consulta de existencia de su repositorio.
El generador usa `Locale.ROOT` para formatear el número aleatorio con siete dígitos del `0` al
`9`, incluidos los ceros iniciales, y genera otro candidato si el código ya existe.

### EVO-06 — Cambio de inspector de una incidencia

Permitir que cualquier administrador cambie al inspector responsable de una incidencia concreta.

- `reportedByInspector` identifica al inspector que comunicó la incidencia y conserva su valor
  original. La consulta `reported-by-me` se basa en este atributo, de acuerdo con EVO-02.
- `responsibleInspector` es un atributo de `Incident` que identifica al inspector que la
  gestiona. Al crear la incidencia, se inicializa con el inspector que la comunica.
  En una base persistente con incidencias previas, rellenar el campo desde `reportedByInspector`.

El traspaso de una incidencia actualiza su `responsibleInspector`. El servicio comprueba
este atributo para autorizar la asignación o reasignación del técnico y el cierre en
`RESOLVED`. Tras el traspaso, el inspector entrante asume esos permisos y el saliente los pierde.
La reasignación de un preventivo mediante SEG-08 conserva el responsable de cada incidencia.
El endpoint `PUT /api/incidents/{id}/responsible-inspector` permite el traspaso en `OPEN`,
`ASSIGNED`, `IN_PROGRESS` y `RESOLVED`. En `CLOSED` devuelve HTTP 409. El inspector que
comunicó la incidencia y el responsable vigente pueden consultar el detalle y las actuaciones.
Tras confirmar un cambio efectivo, se avisa por correo al inspector entrante y por Telegram
al chat central.

## Seguimiento

Orden recomendado (no obligatorio): SEG-10, 11, 07, 05, 01, 03, 08, 09, 02, 04 y 06. Coordinar SEG-02/04, SEG-03/08 y SEG-05/08/09. FUN-01 y FUN-02 están implementadas. Coordinar FUN-03 con SEG-09 e incorporarla a la planificación una vez confirmados su prioridad y alcance.

Estados: Pendiente → En desarrollo → Implementada → En validación → Validada → Cerrada.

Cerrar cada mejora tras verificar los requisitos descritos, casos permitidos y denegados, transiciones, regresiones y concurrencia cuando corresponda; registrar evidencias y actualizar código, documentación, OpenAPI y Postman según impacto. Las pruebas manuales complementan las automatizadas.
