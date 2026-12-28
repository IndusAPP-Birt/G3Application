<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Gestión de incidencias

El módulo gestiona las incidencias detectadas durante los preventivos, desde su comunicación hasta la reparación y el cierre.

## Índice

- [Controladores](#controladores)
- [Modelo y servicio](#modelo-y-servicio)
- [DTO](#dto)
- [Repositorios](#repositorios)
- [Mappers](#mappers)
- [Eventos](#eventos)
- [Excepciones](#excepciones)

---

## Controladores

### [IncidentController.java](../../src/main/java/eus/birtlh/g3/incident/controller/IncidentController.java)
Expone los catálogos, listados, detalles e historial de incidencias, además de las operaciones de asignación, reparación y cierre. Valida las entradas y pasa el correo del JWT a `IncidentService` cuando la operación depende del usuario autenticado.

**🧪 Tests.** [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java), [IncidentFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/incident/IncidentFlowIntegrationTest.java)

- **🔎 Observación y TODO.** Validar `(long) page * size` en los listados paginados y devolver HTTP `400` si supera `Integer.MAX_VALUE`. Un desplazamiento fuera de rango puede acabar en HTTP `500`.

### [PreventiveIncidentController.java](../../src/main/java/eus/birtlh/g3/incident/controller/PreventiveIncidentController.java)
Permite a administradores e inspectores listar las incidencias de un preventivo. El inspector asignado puede comunicar una incidencia mientras el preventivo está en curso. El alta devuelve `201` con la URL del detalle en `Location`.

**🧪 Tests.** [PreventiveIncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/PreventiveIncidentControllerTest.java), [IncidentFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/incident/IncidentFlowIntegrationTest.java)

- **🔎 Observación y TODO.** Aplicar la misma validación del desplazamiento de página que en `IncidentController`.
- **🔎 Observación y TODO.** Alinear el tratamiento de los ID no numéricos con OpenAPI y `SecurityConfig`. La ruta de listado exige un ID numérico y estos valores quedan fuera de la validación del parámetro.

---

## Modelo y servicio

### [Incident.java](../../src/main/java/eus/birtlh/g3/incident/Incident.java)
Persiste la incidencia y registra los cambios de asignación, estado y fechas. La entidad aplica los cambios y `IncidentService` valida los permisos y el estado de partida antes de invocarlos.

**🧪 Tests.** [IncidentTest](../../src/test/java/eus/birtlh/g3/incident/IncidentTest.java)

- **🔎 Observación y TODO.** Valorar añadir `@Version`. En el caso poco probable de un cierre y un rechazo simultáneos desde `RESOLVED`, una operación puede sobrescribir a la otra.

### [IncidentAction.java](../../src/main/java/eus/birtlh/g3/incident/IncidentAction.java)
Persiste cada trabajo del técnico (`ACT`) y cada rechazo de resolución del inspector (`REJ`). La entrada `REJ` conserva el motivo, el autor y el instante exacto del rechazo aunque la incidencia vuelva a resolverse.

**🧪 Tests.** [IncidentActionTest](../../src/test/java/eus/birtlh/g3/incident/IncidentActionTest.java)

- **📌 TODO.** Valorar renombrar el campo interno `workPerformed` a `description`, porque también guarda el motivo del rechazo. Conservar los nombres de la columna y del campo de la API.

### [IncidentActionType.java](../../src/main/java/eus/birtlh/g3/incident/IncidentActionType.java)
Distingue el trabajo registrado por el técnico (`WORK_PERFORMED`) del rechazo de una resolución (`RESOLUTION_REJECTED`). Se persiste y se expone en la API. El servicio usa esta distinción para contar solo las actuaciones de trabajo al validar si una incidencia puede resolverse.

**🧪 Tests**

- [IncidentActionTest](../../src/test/java/eus/birtlh/g3/incident/IncidentActionTest.java)
- [IncidentActionRepositoryTest](../../src/test/java/eus/birtlh/g3/incident/IncidentActionRepositoryTest.java)
- [IncidentActionMapperTest](../../src/test/java/eus/birtlh/g3/incident/IncidentActionMapperTest.java)

### [IncidentSeverity.java](../../src/main/java/eus/birtlh/g3/incident/IncidentSeverity.java)
Define los cuatro niveles de gravedad disponibles al comunicar una incidencia. También se usa para filtrar listados y desglosar por gravedad las incidencias pendientes de cierre en el dashboard.

**🧪 Tests.** [IncidentSeverityMapperTest](../../src/test/java/eus/birtlh/g3/incident/mapper/IncidentSeverityMapperTest.java), [IncidentRepositoryTest](../../src/test/java/eus/birtlh/g3/incident/IncidentRepositoryTest.java)

### [IncidentStatus.java](../../src/main/java/eus/birtlh/g3/incident/IncidentStatus.java)
Define los cinco estados que usa el servicio para validar operaciones y filtrar listados. Una incidencia nace en `OPEN` y llega a `CLOSED` tras resolverse. Si el inspector rechaza la resolución, vuelve de `RESOLVED` a `IN_PROGRESS`.

**🧪 Tests**

- [IncidentStatusMapperTest](../../src/test/java/eus/birtlh/g3/incident/mapper/IncidentStatusMapperTest.java)
- [IncidentTest](../../src/test/java/eus/birtlh/g3/incident/IncidentTest.java)
- [IncidentRepositoryTest](../../src/test/java/eus/birtlh/g3/incident/IncidentRepositoryTest.java)

### [IncidentService.java](../../src/main/java/eus/birtlh/g3/incident/IncidentService.java)
Coordina las consultas y el ciclo de vida de las incidencias, desde su comunicación hasta el cierre. Comprueba los permisos sobre cada incidencia, valida las transiciones y publica los eventos de asignación, reasignación y rechazo.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/incident/IncidentFlowIntegrationTest.java)

- **📌 TODO.** Reutilizar `toIncidentPageResponse()` en los listados que repiten la conversión de páginas.

- **📌 TODO.** Renombrar la excepción a `MaintenanceTechnicianNotEligibleException` para cubrir ambos motivos y actualizar `IncidentService` y `GlobalExceptionHandler`.

---

## DTO

### [CreateIncidentRequest.java](../../src/main/java/eus/birtlh/g3/incident/dto/CreateIncidentRequest.java)
Valida la descripción y la gravedad al comunicar una incidencia. Recorta los espacios de los extremos antes de comprobar que la descripción tenga contenido y no supere los 2.000 caracteres. El servicio verifica que el preventivo esté en curso y asignado al inspector autenticado.

**🧪 Tests.** [CreateIncidentRequestTest](../../src/test/java/eus/birtlh/g3/incident/dto/CreateIncidentRequestTest.java)

- **📌 TODO.** Compartir con `Incident` el límite de 2.000 caracteres para mantener alineados OpenAPI, la validación y la longitud de la columna.

### [AssignMaintenanceTechnicianToIncidentRequest.java](../../src/main/java/eus/birtlh/g3/incident/dto/AssignMaintenanceTechnicianToIncidentRequest.java)
Envía el ID del técnico tanto para la asignación inicial como para una reasignación. El DTO exige un ID positivo y el servicio comprueba que corresponda a un técnico de mantenimiento habilitado.

**🧪 Tests.** [AssignMaintenanceTechnicianToIncidentRequestTest](../../src/test/java/eus/birtlh/g3/incident/dto/AssignMaintenanceTechnicianToIncidentRequestTest.java)

### [ReassignResponsibleInspectorRequest.java](../../src/main/java/eus/birtlh/g3/incident/dto/ReassignResponsibleInspectorRequest.java)
Recibe el ID del inspector que asumirá la gestión de la incidencia y exige que sea positivo. El servicio verifica que el solicitante sea administrador, que la incidencia siga abierta a cambios de responsable y que el nuevo inspector esté habilitado.

**🧪 Tests.** [ReassignResponsibleInspectorRequestTest](../../src/test/java/eus/birtlh/g3/incident/dto/ReassignResponsibleInspectorRequestTest.java)

### [RecordIncidentActionRequest.java](../../src/main/java/eus/birtlh/g3/incident/dto/RecordIncidentActionRequest.java)
Recibe la descripción del trabajo, recorta los espacios de los extremos y exige que el texto tenga contenido y no supere los 2.000 caracteres. El servicio comprueba que la incidencia esté en progreso y que el solicitante sea el técnico asignado antes de registrar una entrada `ACT`.

**🧪 Tests.** [RecordIncidentActionRequestTest](../../src/test/java/eus/birtlh/g3/incident/dto/RecordIncidentActionRequestTest.java)

- **📌 TODO.** Compartir con `IncidentAction` el límite de 2.000 caracteres para mantener alineados OpenAPI, la validación y la longitud de la columna.

### [RejectIncidentResolutionRequest.java](../../src/main/java/eus/birtlh/g3/incident/dto/RejectIncidentResolutionRequest.java)
Valida el motivo del rechazo tras recortar los espacios de los extremos. Cuando el inspector responsable rechaza la resolución, el servicio devuelve la incidencia a `IN_PROGRESS` y guarda el motivo en el rechazo vigente y en una entrada `REJ` del historial.

**🧪 Tests.** [RejectIncidentResolutionRequestTest](../../src/test/java/eus/birtlh/g3/incident/dto/RejectIncidentResolutionRequestTest.java)

- **📌 TODO.** Compartir con `Incident` el límite de 500 caracteres entre OpenAPI, la validación y la columna del rechazo vigente.

### [IncidentResponse.java](../../src/main/java/eus/birtlh/g3/incident/dto/IncidentResponse.java)
Representa cada incidencia en los listados y devuelve su estado actualizado tras operaciones como la asignación, la resolución o el cierre. Incluye el preventivo y los usuarios vinculados. El historial de actuaciones se incorpora en `IncidentDetailResponse`.

**🧪 Tests**

- [IncidentMapperTest](../../src/test/java/eus/birtlh/g3/incident/IncidentMapperTest.java)
- [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)
- [PreventiveIncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/PreventiveIncidentControllerTest.java)

### [IncidentDetailResponse.java](../../src/main/java/eus/birtlh/g3/incident/dto/IncidentDetailResponse.java)
Devuelve el detalle de una incidencia consultada por ID. Combina su estado actual con el historial de trabajos (`ACT`) y rechazos (`REJ`), del más antiguo al más reciente.

**🧪 Tests.** [IncidentMapperTest](../../src/test/java/eus/birtlh/g3/incident/IncidentMapperTest.java), [IncidentFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/incident/IncidentFlowIntegrationTest.java)

### [IncidentActionResponse.java](../../src/main/java/eus/birtlh/g3/incident/dto/IncidentActionResponse.java)
Representa cada entrada del historial y se devuelve también al consultar actuaciones o registrar un trabajo. `type` distingue si `workPerformed` contiene la descripción de un trabajo (`ACT`) o el motivo de un rechazo (`REJ`). `recordedBy` identifica al autor en ambos casos.

**🧪 Tests.** [IncidentActionMapperTest](../../src/test/java/eus/birtlh/g3/incident/IncidentActionMapperTest.java), [IncidentFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/incident/IncidentFlowIntegrationTest.java)

---

## Repositorios

### [IncidentRepository.java](../../src/main/java/eus/birtlh/g3/incident/repository/IncidentRepository.java)
Alimenta los listados de incidencias por preventivo, máquina, estado, gravedad y usuario vinculado. También proporciona los recuentos del dashboard, detecta incidencias pendientes de trabajo tras un rechazo y carga los datos que necesitan los avisos de asignación.

**🧪 Tests.** [IncidentRepositoryTest](../../src/test/java/eus/birtlh/g3/incident/IncidentRepositoryTest.java)

- **🔎 Observación y TODO.** Medir las consultas adicionales al cargar el preventivo y los usuarios durante la conversión de listados paginados y valorar un `@EntityGraph` en los más usados.

### [IncidentActionRepository.java](../../src/main/java/eus/birtlh/g3/incident/repository/IncidentActionRepository.java)
Consulta el historial de trabajos (`ACT`) y rechazos (`REJ`) y permite buscar entradas por código con filtros según el rol. El servicio también lo usa para comprobar que haya trabajo registrado antes de resolver una incidencia y, si hubo un rechazo, que exista una actuación posterior.

**🧪 Tests.** [IncidentActionRepositoryTest](../../src/test/java/eus/birtlh/g3/incident/IncidentActionRepositoryTest.java)

- **🔎 Observación y TODO.** Valorar cargar `recordedBy` junto con las entradas en los listados paginados y el historial para evitar consultas adicionales por cada autor distinto.

---

## Mappers

### [IncidentMapper.java](../../src/main/java/eus/birtlh/g3/incident/mapper/IncidentMapper.java)
Construye `IncidentResponse` para los listados y las operaciones sobre una incidencia. Para el detalle reutiliza esa conversión y añade las entradas `ACT` y `REJ` en el orden que entrega el servicio.

**🧪 Tests.** [IncidentMapperTest](../../src/test/java/eus/birtlh/g3/incident/IncidentMapperTest.java)

### [IncidentActionMapper.java](../../src/main/java/eus/birtlh/g3/incident/mapper/IncidentActionMapper.java)
Convierte las entradas `ACT` y `REJ` para el detalle de la incidencia, las consultas de actuaciones y la respuesta al registrar un trabajo. Siempre rellena `recordedBy` y solo rellena `performedByTechnician` en las entradas `ACT`.

**🧪 Tests.** [IncidentActionMapperTest](../../src/test/java/eus/birtlh/g3/incident/IncidentActionMapperTest.java)

### [IncidentSeverityMapper.java](../../src/main/java/eus/birtlh/g3/incident/mapper/IncidentSeverityMapper.java)
Usa el nombre del enum como código de API y le asigna una etiqueta en español. La misma conversión mantiene coherentes el catálogo de gravedades, las respuestas de incidencias y los avisos de asignación.

**🧪 Tests.** [IncidentSeverityMapperTest](../../src/test/java/eus/birtlh/g3/incident/mapper/IncidentSeverityMapperTest.java)

### [IncidentStatusMapper.java](../../src/main/java/eus/birtlh/g3/incident/mapper/IncidentStatusMapper.java)
Usa el nombre del enum como código de API y le asigna una etiqueta en español. Así, el catálogo y las respuestas de incidencias muestran el mismo código y la misma etiqueta para cada estado.

**🧪 Tests.** [IncidentStatusMapperTest](../../src/test/java/eus/birtlh/g3/incident/mapper/IncidentStatusMapperTest.java)

---

## Eventos

### [IncidentAssignedEvent.java](../../src/main/java/eus/birtlh/g3/incident/event/IncidentAssignedEvent.java)
`IncidentService` publica este evento en la asignación inicial y cuando cambia el técnico. Tras confirmarse la transacción, el listener usa sus datos para enviar un correo al técnico y un aviso por Telegram, distinguiendo entre asignación y reasignación.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentAssignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentAssignedNotificationListenerTest.java)

### [IncidentResponsibleInspectorReassignedEvent.java](../../src/main/java/eus/birtlh/g3/incident/event/IncidentResponsibleInspectorReassignedEvent.java)
Se publica cuando un administrador cambia efectivamente el inspector responsable de una incidencia. Tras confirmarse la transacción, el listener usa los identificadores para enviar un correo al nuevo responsable y un aviso por Telegram.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentResponsibleInspectorReassignedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResponsibleInspectorReassignedNotificationListenerTest.java)

### [IncidentResolutionRejectedEvent.java](../../src/main/java/eus/birtlh/g3/incident/event/IncidentResolutionRejectedEvent.java)
Se publica al registrar un rechazo de resolución. Tras confirmarse la transacción, el listener usa el motivo y el mismo código `REJ` del historial para enviar un correo al técnico asignado y un aviso por Telegram.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentResolutionRejectedNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/incident/IncidentResolutionRejectedNotificationListenerTest.java)

---

## Excepciones

### [IncidentAccessDeniedException.java](../../src/main/java/eus/birtlh/g3/incident/exception/IncidentAccessDeniedException.java)
`IncidentService` la lanza cuando el rol del usuario o su relación con la incidencia no le permite realizar la operación. `GlobalExceptionHandler` devuelve HTTP `403` con el motivo de la denegación.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

### [IncidentActionNotFoundException.java](../../src/main/java/eus/birtlh/g3/incident/exception/IncidentActionNotFoundException.java)
Se lanza cuando el ID solicitado no corresponde a una actuación de la incidencia consultada. `GlobalExceptionHandler` la traduce a HTTP `404`.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

### [IncidentActionRequiredException.java](../../src/main/java/eus/birtlh/g3/incident/exception/IncidentActionRequiredException.java)
Impide resolver una incidencia sin trabajo registrado. Tras un rechazo, exige una actuación de trabajo posterior a ese rechazo. La API devuelve HTTP `400` con el requisito pendiente.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

### [IncidentNotFoundException.java](../../src/main/java/eus/birtlh/g3/incident/exception/IncidentNotFoundException.java)
Se lanza cuando el servicio intenta consultar o gestionar una incidencia cuyo ID no existe. La API devuelve HTTP `404`.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

### [InvalidIncidentStatusTransitionException.java](../../src/main/java/eus/birtlh/g3/incident/exception/InvalidIncidentStatusTransitionException.java)
Se lanza cuando el estado actual de la incidencia impide la operación, por ejemplo, al intentar cerrarla antes de resolverla o registrar trabajo cuando no está en progreso. La API devuelve HTTP `409`.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

### [MaintenanceTechnicianNotAssignedToIncidentException.java](../../src/main/java/eus/birtlh/g3/incident/exception/MaintenanceTechnicianNotAssignedToIncidentException.java)
Se lanza cuando un técnico intenta iniciar la reparación, registrar trabajo o resolver una incidencia que está sin asignar o asignada a otro técnico. La API devuelve HTTP `403`.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

### [UserIsNotMaintenanceTechnicianException.java](../../src/main/java/eus/birtlh/g3/incident/exception/UserIsNotMaintenanceTechnicianException.java)
Impide asignar o reasignar una incidencia si el usuario seleccionado carece del rol de técnico de mantenimiento o tiene la cuenta deshabilitada. La API devuelve HTTP `400` con el motivo concreto.

**🧪 Tests.** [IncidentServiceTest](../../src/test/java/eus/birtlh/g3/incident/IncidentServiceTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

</div>
