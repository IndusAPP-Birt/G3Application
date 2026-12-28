<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Gestión de preventivos

El módulo organiza los planes de mantenimiento, sus asignaciones a máquinas y las ejecuciones preventivas.

## Índice

- [Controladores](#controladores)
- [Modelo, servicios y generación](#modelo-servicios-y-generación)
- [DTO de planes](#dto-de-planes)
- [DTO de asignaciones](#dto-de-asignaciones)
- [DTO de ejecución](#dto-de-ejecución)
- [Evento](#evento)
- [Repositorios](#repositorios)
- [Mappers](#mappers)
- [Excepciones](#excepciones)

---

## Controladores

### [PreventiveController.java](../../src/main/java/eus/birtlh/g3/preventive/controller/PreventiveController.java)

Expone la generación manual, las consultas y el ciclo de ejecución de los preventivos. Administración puede generar y asignar preventivos. Los inspectores consultan los que tienen asignados y pueden iniciarlos, registrar el trabajo y completarlos.

**🧪 Tests.** [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)

- **📌 TODO.** Validar el desplazamiento `(long) page * size` en todos los listados paginados y devolver HTTP 400 si supera `Integer.MAX_VALUE`.

### [PreventivePlanAssignmentController.java](../../src/main/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentController.java)

Permite a los administradores consultar y crear vínculos entre planes preventivos y máquinas. En una asignación existente se puede cambiar el calendario y el estado de activación. La generación de preventivos utiliza esa configuración.

**🧪 Tests.** [PreventivePlanAssignmentControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentControllerTest.java)

- **📌 TODO.** Validar el desplazamiento `(long) page * size` en todos los listados paginados y devolver HTTP 400 si supera `Integer.MAX_VALUE`.

### [PreventivePlanController.java](../../src/main/java/eus/birtlh/g3/preventive/controller/PreventivePlanController.java)

Expone la gestión de plantillas preventivas para administradores. Permite consultarlas, crearlas con un código funcional generado y cambiar su disponibilidad para nuevas asignaciones.

**🧪 Tests.** [PreventivePlanControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanControllerTest.java)

- **📌 TODO.** Validar el desplazamiento `(long) page * size` en todos los listados paginados y devolver HTTP 400 si supera `Integer.MAX_VALUE`.
- **📌 TODO.** Confirmar si el mínimo se aplica al texto normalizado y, en ese caso, validar la longitud después de eliminar los espacios iniciales y finales.

---

## Modelo, servicios y generación

### [PreventivePlan.java](../../src/main/java/eus/birtlh/g3/preventive/PreventivePlan.java)

Representa la plantilla reutilizable de mantenimiento. Guarda su código, instrucciones y estado de activación.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventivePlanAssignmentTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentTest.java)
- [PreventivePlanRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanRepositoryTest.java)
- [PreventivePlanServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanServiceTest.java)
- [PreventivePlanTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanTest.java)

- **📌 TODO.** Valorar añadir `@Version` para detectar actualizaciones concurrentes del mismo plan.

### [PreventivePlanAssignment.java](../../src/main/java/eus/birtlh/g3/preventive/PreventivePlanAssignment.java)

Vincula una plantilla a una máquina y conserva el calendario con el que se generan sus preventivos.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveGenerationServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationServiceTest.java)
- [PreventivePlanAssignmentRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentRepositoryTest.java)
- [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java)
- [PreventivePlanAssignmentTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentTest.java)
- [PreventiveRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveRepositoryTest.java)

- **📌 TODO.** Valorar control de concurrencia para evitar que una actualización del calendario sobrescriba cambios realizados durante la generación de preventivos.

### [Preventive.java](../../src/main/java/eus/birtlh/g3/preventive/Preventive.java)

Representa cada ejecución preventiva y conserva el nombre, la descripción y el vencimiento que tenía al generarse. Registra su asignación, inicio, trabajo y finalización.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveGenerationServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationServiceTest.java)
- [PreventiveRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveRepositoryTest.java)
- [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)
- [PreventiveTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveTest.java)

- **📌 TODO.** Valorar añadir `@Version` para detectar actualizaciones concurrentes del mismo preventivo.

### [PreventiveStatus.java](../../src/main/java/eus/birtlh/g3/preventive/PreventiveStatus.java)

Define los cuatro estados por los que pasa una ejecución preventiva.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveGenerationServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationServiceTest.java)
- [PreventiveMapperTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveMapperTest.java)
- [PreventiveRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveRepositoryTest.java)
- [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)
- [PreventiveTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveTest.java)
- [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)
- [PreventiveStatusMapperTest](../../src/test/java/eus/birtlh/g3/preventive/mapper/PreventiveStatusMapperTest.java)

### [PreventiveValidationConstraints.java](../../src/main/java/eus/birtlh/g3/preventive/PreventiveValidationConstraints.java)

Centraliza las longitudes usadas en los DTO y las columnas de planes e informes de trabajo.

### [PreventivePlanService.java](../../src/main/java/eus/birtlh/g3/preventive/PreventivePlanService.java)

Consulta, crea y actualiza plantillas preventivas. Genera el código funcional en el alta y conserva ese código al actualizar.

**🧪 Tests.** [PreventivePlanServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanServiceTest.java)

- **📌 TODO.** Extraer la conversión repetida de páginas a `PageResponse`.

### [PreventivePlanAssignmentService.java](../../src/main/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentService.java)

Gestiona las consultas y el alta y actualización de asignaciones. Comprueba los estados del plan y la máquina antes de crear o activar una asignación.

**🧪 Tests.** [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java)

- **📌 TODO.** Extraer la conversión repetida de páginas a `PageResponse`.
- **📌 TODO.** Gestionar el conflicto de altas concurrentes para la misma pareja de plan y máquina.

### [PreventiveService.java](../../src/main/java/eus/birtlh/g3/preventive/PreventiveService.java)

Ofrece consultas administrativas y personales y gestiona la asignación, ejecución y finalización de preventivos. Publica el evento de asignación cuando cambia el inspector.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)

- **📌 TODO.** Extraer la conversión repetida de páginas a `PageResponse`.

### [PreventiveGenerationService.java](../../src/main/java/eus/birtlh/g3/preventive/PreventiveGenerationService.java)

Recorre las asignaciones activas por páginas y genera un preventivo por cada asignación elegible. Después avanza su próximo vencimiento.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveGenerationSchedulerTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationSchedulerTest.java)
- [PreventiveGenerationServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationServiceTest.java)

- **📌 TODO.** Coordinar las ejecuciones manuales y programadas concurrentes para evitar conflictos de generación y la reversión de la transacción completa.

### [PreventiveGenerationScheduler.java](../../src/main/java/eus/birtlh/g3/preventive/PreventiveGenerationScheduler.java)

Ejecuta la generación automática según el cron y la zona configurados y registra el número de preventivos generados.

**🧪 Tests.** [PreventiveGenerationSchedulerTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationSchedulerTest.java)

---

## DTO de planes

### [CreatePreventivePlanRequest.java](../../src/main/java/eus/birtlh/g3/preventive/dto/plan/CreatePreventivePlanRequest.java)

Recibe el nombre obligatorio y la descripción opcional del plan. Recorta los espacios iniciales y finales antes de validar las longitudes. El servicio genera el código funcional y guarda el plan como activo.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventivePlanServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanServiceTest.java)
- [PreventivePlanControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanControllerTest.java)
- [CreatePreventivePlanRequestTest](../../src/test/java/eus/birtlh/g3/preventive/dto/CreatePreventivePlanRequestTest.java)

### [PreventivePlanResponse.java](../../src/main/java/eus/birtlh/g3/preventive/dto/plan/PreventivePlanResponse.java)

Devuelve los datos actuales del plan en consultas, altas y actualizaciones. También se incluye en el DTO de asignación, donde identifica el plan asociado a la máquina.

**🧪 Tests.** [PreventivePlanServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanServiceTest.java), [PreventivePlanControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanControllerTest.java)

### [UpdatePreventivePlanRequest.java](../../src/main/java/eus/birtlh/g3/preventive/dto/plan/UpdatePreventivePlanRequest.java)

Recibe el nombre, la descripción y el estado de activación que sustituirán los valores del plan. Normaliza los textos antes de validarlos y exige un valor explícito para `active`. El servicio conserva el código funcional.

**🧪 Tests**

- [PreventivePlanServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanServiceTest.java)
- [PreventivePlanControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanControllerTest.java)
- [UpdatePreventivePlanRequestTest](../../src/test/java/eus/birtlh/g3/preventive/dto/UpdatePreventivePlanRequestTest.java)

---

## DTO de asignaciones

### [CreatePreventivePlanAssignmentRequest.java](../../src/main/java/eus/birtlh/g3/preventive/dto/assignment/CreatePreventivePlanAssignmentRequest.java)

Recibe los datos del alta y valida los identificadores, el intervalo, los días de aviso y la fecha inicial. El servicio comprueba que el plan y la máquina estén activos y que no exista ya una asignación para esa pareja.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java)
- [PreventivePlanAssignmentControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentControllerTest.java)
- [CreatePreventivePlanAssignmentRequestTest](../../src/test/java/eus/birtlh/g3/preventive/dto/CreatePreventivePlanAssignmentRequestTest.java)

### [PreventivePlanAssignmentResponse.java](../../src/main/java/eus/birtlh/g3/preventive/dto/assignment/PreventivePlanAssignmentResponse.java)

Es la respuesta que usa la API al consultar, crear o actualizar una asignación. Incluye los datos del plan y de la máquina junto con el calendario vigente y el estado de activación.

**🧪 Tests.** [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java), [PreventivePlanAssignmentControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentControllerTest.java)

### [UpdatePreventivePlanAssignmentRequest.java](../../src/main/java/eus/birtlh/g3/preventive/dto/assignment/UpdatePreventivePlanAssignmentRequest.java)

Recibe el nuevo calendario y el estado de activación en el `PUT`. El servicio sustituye el próximo vencimiento por la fecha enviada y conserva el plan y la máquina asociados.

**🧪 Tests**

- [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java)
- [PreventivePlanAssignmentControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentControllerTest.java)
- [UpdatePreventivePlanAssignmentRequestTest](../../src/test/java/eus/birtlh/g3/preventive/dto/UpdatePreventivePlanAssignmentRequestTest.java)

---

## DTO de ejecución

### [AssignInspectorToPreventiveRequest.java](../../src/main/java/eus/birtlh/g3/preventive/dto/execution/AssignInspectorToPreventiveRequest.java)

Recibe el ID del inspector para la asignación inicial o la reasignación de un preventivo. El DTO exige un ID presente y positivo. El servicio comprueba que el usuario exista, tenga el rol de inspector y esté habilitado.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)
- [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)
- [AssignInspectorToPreventiveRequestTest](../../src/test/java/eus/birtlh/g3/preventive/dto/AssignInspectorToPreventiveRequestTest.java)

### [GeneratePreventivesResponse.java](../../src/main/java/eus/birtlh/g3/preventive/dto/execution/GeneratePreventivesResponse.java)

Devuelve el número de preventivos creados por la llamada a `POST /api/preventives/generate`. Un `0` representa una ejecución correcta que no generó ningún preventivo.

### [PreventiveResponse.java](../../src/main/java/eus/birtlh/g3/preventive/dto/execution/PreventiveResponse.java)

Representa un preventivo en la API y también se incluye en las respuestas de incidencias vinculadas. Combina el estado de la ejecución y los datos actuales de la asignación de origen con el nombre, la descripción y el vencimiento que se fijaron al generarlo.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)

### [RecordPreventiveWorkRequest.java](../../src/main/java/eus/birtlh/g3/preventive/dto/execution/RecordPreventiveWorkRequest.java)

Recibe el informe de trabajo y recorta los espacios iniciales y finales antes de validar que el texto sea obligatorio y tenga como máximo 2.000 caracteres. El servicio permite registrarlo o sustituirlo si el preventivo está en progreso y pertenece al inspector autenticado.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)
- [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)
- [RecordPreventiveWorkRequestTest](../../src/test/java/eus/birtlh/g3/preventive/dto/RecordPreventiveWorkRequestTest.java)

---

## Evento

### [PreventiveAssignedEvent.java](../../src/main/java/eus/birtlh/g3/preventive/event/PreventiveAssignedEvent.java)

El servicio publica este evento al asignar un inspector por primera vez o al sustituirlo. Tras confirmarse la transacción, el listener usa los identificadores y `reassignment` para preparar el correo al inspector y el aviso por Telegram.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)

---

## Repositorios

### [PreventivePlanAssignmentRepository.java](../../src/main/java/eus/birtlh/g3/preventive/repository/PreventivePlanAssignmentRepository.java)

Consulta asignaciones por código, estado, máquina o plan y comprueba duplicados. El generador y el dashboard también usan la consulta de asignaciones activas.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveGenerationServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationServiceTest.java)
- [PreventivePlanAssignmentRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentRepositoryTest.java)
- [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java)

- **📌 TODO.** Revisar la carga del plan y la máquina en los listados paginados para evitar consultas adicionales al convertir las asignaciones en respuestas.

### [PreventivePlanRepository.java](../../src/main/java/eus/birtlh/g3/preventive/repository/PreventivePlanRepository.java)

Consulta planes por código, estado o nombre y comprueba si un código funcional ya existe.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java)
- [PreventivePlanRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanRepositoryTest.java)
- [PreventivePlanServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanServiceTest.java)

### [PreventiveRepository.java](../../src/main/java/eus/birtlh/g3/preventive/repository/PreventiveRepository.java)

Proporciona los listados de preventivos, los recuentos y proyecciones del dashboard y la consulta para notificaciones.

**🧪 Tests**

- [PreventiveFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveFlowIntegrationTest.java)
- [PreventiveGenerationServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveGenerationServiceTest.java)
- [PreventiveRepositoryTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveRepositoryTest.java)
- [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)

- **📌 TODO.** Revisar la carga de las relaciones usadas por `PreventiveMapper` en los listados paginados para evitar consultas adicionales por preventivo.

---

## Mappers

### [PreventiveMapper.java](../../src/main/java/eus/birtlh/g3/preventive/mapper/PreventiveMapper.java)

Construye la respuesta de un preventivo, incluida su asignación de origen y los usuarios asignados cuando existen. También se usa al construir respuestas de incidencias.

**🧪 Tests.** [PreventiveMapperTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveMapperTest.java)

### [PreventivePlanAssignmentMapper.java](../../src/main/java/eus/birtlh/g3/preventive/mapper/PreventivePlanAssignmentMapper.java)

Convierte una asignación en su respuesta, incluidos el plan, la máquina y el calendario. Delega la conversión del plan y la máquina en sus respectivos mappers.

**🧪 Tests.** [PreventivePlanAssignmentMapperTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentMapperTest.java)

### [PreventivePlanMapper.java](../../src/main/java/eus/birtlh/g3/preventive/mapper/PreventivePlanMapper.java)

Convierte un plan persistido en su respuesta para consultas, altas y actualizaciones. También se usa dentro de la respuesta de una asignación.

**🧪 Tests.** [PreventivePlanMapperTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanMapperTest.java)

### [PreventiveStatusMapper.java](../../src/main/java/eus/birtlh/g3/preventive/mapper/PreventiveStatusMapper.java)

Convierte cada estado del preventivo en una opción de catálogo con su código y descripción legible. Se usa para devolver los estados disponibles.

**🧪 Tests.** [PreventiveStatusMapperTest](../../src/test/java/eus/birtlh/g3/preventive/mapper/PreventiveStatusMapperTest.java)

---

## Excepciones

### [InspectorDisabledException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/assignment/InspectorDisabledException.java)

Rechaza la selección de un inspector deshabilitado al asignar un preventivo o cambiar el responsable de una incidencia. La API devuelve `400`.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)

### [InspectorNotAssignedToPreventiveException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/assignment/InspectorNotAssignedToPreventiveException.java)

Impide que un inspector opere sobre un preventivo ajeno o comunique una incidencia vinculada a él. La API devuelve `403`.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java), [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)

### [InvalidPreventiveDateRangeException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/execution/InvalidPreventiveDateRangeException.java)

Rechaza el filtro por fecha prevista cuando la fecha inicial es posterior a la final. La API devuelve `400`.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)

### [InvalidPreventiveStatusTransitionException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/execution/InvalidPreventiveStatusTransitionException.java)

Rechaza operaciones que el estado actual del preventivo impide, como iniciar uno que todavía no está asignado o registrar trabajo antes de iniciarlo. La API devuelve `409`.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java), [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)

### [PreventiveNotFoundException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/execution/PreventiveNotFoundException.java)

Indica que el preventivo buscado por ID no existe, tanto en operaciones propias como al vincular una incidencia. La API devuelve `404`.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java), [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)

### [PreventivePlanAssignmentAlreadyExistsException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/assignment/PreventivePlanAssignmentAlreadyExistsException.java)

Rechaza el alta cuando ya existe una asignación para la misma pareja de plan y máquina. La API devuelve `409`.

**🧪 Tests.** [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java), [PreventivePlanAssignmentControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentControllerTest.java)

### [PreventivePlanAssignmentNotFoundException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/assignment/PreventivePlanAssignmentNotFoundException.java)

Se lanza al consultar o actualizar una asignación inexistente por ID. La API devuelve `404`.

**🧪 Tests.** [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java), [PreventivePlanAssignmentControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentControllerTest.java)

### [PreventivePlanInactiveException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/plan/PreventivePlanInactiveException.java)

Impide crear o activar una asignación cuyo plan está inactivo. La API devuelve `409`.

**🧪 Tests.** [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java), [PreventivePlanAssignmentControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanAssignmentControllerTest.java)

### [PreventivePlanNotFoundException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/plan/PreventivePlanNotFoundException.java)

Indica que el plan buscado por ID no existe al consultar, actualizar o crear una asignación. La API devuelve `404`.

**🧪 Tests**

- [PreventivePlanAssignmentServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanAssignmentServiceTest.java)
- [PreventivePlanServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventivePlanServiceTest.java)
- [PreventivePlanControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventivePlanControllerTest.java)

### [PreventiveWorkReportRequiredException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/execution/PreventiveWorkReportRequiredException.java)

La entidad la lanza al intentar completar un preventivo sin un informe de trabajo válido. La API devuelve `400`.

**🧪 Tests**

- [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)
- [PreventiveTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveTest.java)
- [PreventiveControllerTest](../../src/test/java/eus/birtlh/g3/preventive/controller/PreventiveControllerTest.java)

### [UserIsNotInspectorException.java](../../src/main/java/eus/birtlh/g3/preventive/exception/execution/UserIsNotInspectorException.java)

Rechaza a un usuario seleccionado que carece del rol de inspector. Se usa al asignar un preventivo y al reasignar el responsable de una incidencia. La API devuelve `400`.

**🧪 Tests.** [PreventiveServiceTest](../../src/test/java/eus/birtlh/g3/preventive/PreventiveServiceTest.java)

</div>
