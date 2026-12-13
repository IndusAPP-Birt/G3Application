# Guía de generación y asignación de preventivos e incidencias

Importa la [colección de Postman](../postman/G3Application.postman_collection.json) y selecciona [G3 Local](../postman/G3-Local.postman_environment.json) o [G3 Render](../postman/G3-Render.postman_environment.json), según dónde esté ejecutándose la API. Cada vez que cambies de usuario, ejecuta **Autenticación → Iniciar sesión** con sus credenciales. Postman actualizará `accessToken` en el entorno seleccionado.

Sustituye los IDs de ejemplo por los de tu entorno. En las respuestas, el estado del preventivo es `status` y el de la incidencia es `status.code`.

## 1. Programar y generar un preventivo

Usa un token de administrador. Elige un plan activo y una máquina en estado `ACTIVE` que aún no estén vinculados entre sí.

1. **Programa el preventivo.** En Postman, abre **Asignaciones preventivas → Asignar plan preventivo a una máquina** (`POST /api/preventive-plan-assignments`). Sustituye los IDs del ejemplo por los del plan y la máquina. Para que el preventivo sea elegible de inmediato con `noticeDays: 0`, usa como `nextDueDate` la fecha de hoy en la zona horaria configurada.

   ```json
   {
     "preventivePlanId": 1,
     "machineId": 1,
     "intervalDays": 90,
     "noticeDays": 0,
     "nextDueDate": "AAAA-MM-DD"
   }
   ```

   Guarda `data.id` como `preventivePlanAssignmentId` en Postman.

2. **Ejecuta la generación manual.** Con el mismo token, abre **Preventivos → Generar preventivos manualmente** (`POST /api/preventives/generate`) y envía la petición sin cuerpo. La respuesta `200 OK` incluye en `data.generatedCount` el total de preventivos creados en esa ejecución.

3. **Comprueba el resultado.** En **Preventivos → Listar preventivos** (`GET /api/preventives`), busca el preventivo por `preventivePlanAssignment.id` y `dueDate`. Debe estar en `PENDING` y sin inspector. Guarda su `id` como `preventiveId` en Postman. En **Asignaciones preventivas → Obtener asignación por ID** (`GET /api/preventive-plan-assignments/{id}`), verifica que `nextDueDate` avanzó según el intervalo configurado, 90 días en este ejemplo. El cron también puede haber generado el preventivo antes de la llamada manual.

## 2. Asignar un inspector al preventivo

Usa un token de administrador. Selecciona el preventivo en estado `PENDING` y un inspector habilitado.

1. **Asigna el inspector.** En Postman, abre **Preventivos → Asignar o reasignar inspector** (`PUT /api/preventives/{id}/assignment`). Usa el ID del preventivo en la URL y sustituye el ID del ejemplo por el del inspector elegido.

   ```json
   {
     "inspectorId": 2
   }
   ```

2. **Comprueba la asignación.** La respuesta debe ser `200 OK`. En `data`, verifica que `status` es `ASSIGNED`, que `assignedInspector` corresponde al inspector elegido, que `assignedByAdministrator` identifica al administrador que hizo la petición y que `assignedAt` contiene la fecha y hora de asignación.

3. **Comprueba los avisos.** Verifica que el inspector asignado recibe el correo y que se publica el aviso en el chat de Telegram configurado.

## 3. Reasignar el preventivo

Usa un token de administrador. Para este paso, utiliza el preventivo del paso anterior en estado `ASSIGNED` y elige otro inspector habilitado.

1. **Cambia el inspector.** En Postman, abre **Preventivos → Asignar o reasignar inspector** (`PUT /api/preventives/{id}/assignment`). Conserva el ID del preventivo en la URL y sustituye el ID del ejemplo por el del nuevo inspector.

   ```json
   {
     "inspectorId": 3
   }
   ```

2. **Comprueba la reasignación.** La respuesta debe ser `200 OK`. En `data`, verifica que `assignedInspector` corresponde al nuevo inspector y que `assignedAt` se actualizó. El estado sigue siendo `ASSIGNED` y `startedAt` sigue siendo `null`.

3. **Comprueba los avisos.** Verifica que el nuevo inspector recibe el correo y que se publica un aviso en el chat de Telegram configurado. Ambos mensajes deben indicar que el preventivo fue reasignado.

## 4. Iniciar el preventivo

Usa el token del inspector que quedó asignado en el paso anterior. El preventivo debe estar en estado `ASSIGNED`.

1. **Inicia el preventivo.** En Postman, abre **Preventivos → Iniciar preventivo** (`PUT /api/preventives/{id}/start`). Usa el mismo ID del preventivo en la URL y envía la petición sin cuerpo.
2. **Comprueba el inicio.** La respuesta debe ser `200 OK`. En `data`, verifica que `status` es `IN_PROGRESS`, que `startedAt` contiene la fecha y hora de inicio y que `assignedInspector` sigue identificando al mismo inspector.

## 5. Registrar el trabajo del preventivo

Usa el token del inspector asignado. El preventivo debe estar en estado `IN_PROGRESS`.

1. **Registra el trabajo.** En Postman, abre **Preventivos → Registrar trabajo del preventivo** (`PUT /api/preventives/{id}/work-performed`). Usa el mismo ID del preventivo en la URL y describe el trabajo realizado.

   ```json
   {
     "workPerformed": "Se han comprobado los resguardos y los mandos de parada del torno."
   }
   ```

2. **Comprueba el registro.** La respuesta debe ser `200 OK`. En `data`, verifica que `workPerformed` contiene el texto enviado, que `status` sigue siendo `IN_PROGRESS` y que `startedAt` conserva la fecha y hora registradas al iniciar el preventivo.

## 6. Comunicar una incidencia

Usa el token del inspector asignado. El preventivo debe estar en estado `IN_PROGRESS`.

1. **Comunica la incidencia.** En Postman, abre **Incidencias → Comunicar incidencia en un preventivo** (`POST /api/preventives/{id}/incidents`). Usa el ID del preventivo en la URL e indica la descripción y la gravedad de la incidencia.

   ```json
   {
     "description": "Se detecta un fallo intermitente en el sensor del resguardo del torno.",
     "severity": "HIGH"
   }
   ```

2. **Comprueba la creación.** La respuesta debe ser `201 Created`. En `data`, verifica que la incidencia está en estado `OPEN`, que `preventive` corresponde al preventivo de origen y que `assignedTechnician` es `null`. El inspector autenticado debe figurar tanto en `reportedByInspector` como en `responsibleInspector`.
3. **Guarda el ID de la incidencia.** Guarda `data.id` como `incidentId` en Postman.

## 7. Cambiar el inspector responsable de la incidencia

Usa un token de administrador y elige otro inspector habilitado. El traspaso es opcional para asignar un técnico.

1. **Transfiere la incidencia.** En Postman, abre **Incidencias → Cambiar inspector responsable** (`PUT /api/incidents/{id}/responsible-inspector`). Usa el ID de la incidencia guardado en el paso anterior y sustituye el ID del ejemplo por el del nuevo responsable.

   ```json
   {
     "inspectorId": 2
   }
   ```

2. **Comprueba el traspaso.** La respuesta debe ser `200 OK`. En `data`, verifica que `responsibleInspector` corresponde al nuevo responsable, que `reportedByInspector` conserva al inspector que comunicó la incidencia y que el estado sigue siendo `OPEN`.
3. **Comprueba los avisos.** Verifica que el nuevo responsable recibe el correo y que se publica el aviso de traspaso en el chat de Telegram configurado.

## 8. Asignar un técnico a la incidencia

Usa el token del inspector que figura en `responsibleInspector`. Selecciona un técnico de mantenimiento habilitado.

1. **Asigna el técnico.** En Postman, abre **Incidencias → Asignar o reasignar técnico de mantenimiento** (`PUT /api/incidents/{id}/assignment`). Usa el mismo ID de incidencia en la URL y sustituye el ID del ejemplo por el del técnico elegido.

   ```json
   {
     "maintenanceTechnicianId": 5
   }
   ```

2. **Comprueba la asignación.** La respuesta debe ser `200 OK`. En `data`, verifica que la incidencia ha pasado de `OPEN` a `ASSIGNED`, que `assignedTechnician` corresponde al técnico elegido y que `assignedAt` contiene la fecha y hora de asignación.
3. **Comprueba los avisos.** Verifica que el técnico asignado recibe el correo y que se publica el aviso en el chat de Telegram configurado.

## 9. Iniciar la incidencia y registrar una actuación

Usa el token del técnico asignado y el ID de la incidencia de los pasos anteriores.

1. **Inicia la incidencia.** En Postman, abre **Incidencias → Iniciar incidencia** (`PUT /api/incidents/{id}/start`) y envía la petición sin cuerpo. La respuesta debe ser `200 OK`. Comprueba que la incidencia pasa de `ASSIGNED` a `IN_PROGRESS` y guarda el valor de `data.startedAt` para verificarlo tras la reasignación.
2. **Registra una actuación.** Con el mismo token, abre **Incidencias → Registrar actuación** (`POST /api/incidents/{id}/actions`) y describe el trabajo realizado.

   ```json
   {
     "workPerformed": "Se ha revisado el cableado del sensor y ajustado su conector."
   }
   ```

3. **Comprueba la actuación.** La respuesta debe ser `201 Created`. Verifica que `data.performedByTechnician` identifica al técnico autenticado y guarda `data.id`, el ID de la actuación. En **Incidencias → Obtener detalle de incidencia por ID** (`GET /api/incidents/{id}`), comprueba que la incidencia sigue en `IN_PROGRESS`.

## 10. Reasignar la incidencia en progreso

Usa el token del inspector que figura como responsable de la incidencia. Elige un técnico de mantenimiento habilitado distinto del actual.

1. **Cambia el técnico.** En Postman, abre **Incidencias → Asignar o reasignar técnico de mantenimiento** (`PUT /api/incidents/{id}/assignment`). Conserva el ID de la incidencia y sustituye el ID del ejemplo por el del nuevo técnico.

   ```json
   {
     "maintenanceTechnicianId": 4
   }
   ```

2. **Comprueba la reasignación.** La respuesta debe ser `200 OK`. En `data`, verifica que `assignedTechnician` corresponde al nuevo técnico y que `assignedAt` se actualizó. La incidencia sigue en `IN_PROGRESS` y `startedAt` conserva el valor del paso 9. Comprueba que el nuevo técnico recibe el correo y que el aviso en Telegram indica que se trata de una reasignación.
3. **Comprueba la actuación anterior.** Con el token del nuevo técnico, abre **Incidencias → Obtener detalle de incidencia por ID** (`GET /api/incidents/{id}`) y envía la petición sin cuerpo. Verifica que devuelve `200 OK` y que `data.incidentActions` incluye la actuación del paso 9, con el mismo ID y el técnico anterior en `performedByTechnician`.
4. **Comprueba el acceso del técnico anterior.** Repite la consulta con su token. La respuesta debe ser `403 Forbidden`.

## 11. Registrar otra actuación

Usa el token del técnico asignado tras la reasignación. La incidencia debe seguir en estado `IN_PROGRESS`.

1. **Registra la nueva actuación.** En Postman, abre **Incidencias → Registrar actuación** (`POST /api/incidents/{id}/actions`). Conserva el ID de la incidencia y describe el trabajo realizado.

   ```json
   {
     "workPerformed": "Se ha sustituido el sensor del resguardo y verificado que el torno se detiene al abrirlo."
   }
   ```

2. **Comprueba la autoría.** La respuesta debe ser `201 Created`. Verifica que `data.performedByTechnician` identifica al técnico autenticado.
3. **Comprueba el historial.** En **Incidencias → Obtener detalle de incidencia por ID** (`GET /api/incidents/{id}`), verifica que `data.incidentActions` contiene ambas actuaciones con sus respectivos autores y que la incidencia sigue en `IN_PROGRESS`.

## 12. Resolver la incidencia

Usa el token del técnico asignado. La incidencia debe estar en `IN_PROGRESS` y tener al menos una actuación registrada.

1. **Resuelve la incidencia.** En Postman, abre **Incidencias → Resolver incidencia** (`PUT /api/incidents/{id}/resolve`). Usa el mismo ID de incidencia y envía la petición sin cuerpo.
2. **Comprueba la resolución.** La respuesta debe ser `200 OK`. En `data`, verifica que la incidencia ha pasado a `RESOLVED`, que `resolvedAt` contiene la fecha y hora de resolución, que `closedAt` sigue en `null` y que `assignedTechnician` identifica al mismo técnico.

## 13. Rechazar la resolución

Usa el token del inspector responsable. La incidencia debe estar en estado `RESOLVED`.

1. **Rechaza la resolución.** En Postman, abre **Incidencias → Rechazar resolución de incidencia** (`PUT /api/incidents/{id}/reject-resolution`). Usa el mismo ID de incidencia e indica el motivo del rechazo.

   ```json
   {
     "reason": "El fallo del sensor volvió a aparecer durante la comprobación final."
   }
   ```

2. **Comprueba el rechazo.** La respuesta debe ser `200 OK`. En `data`, verifica que la incidencia vuelve a `IN_PROGRESS` con el mismo `assignedTechnician` y el mismo `startedAt`. `resolvedAt` vuelve a `null`, `resolutionRejectedReason` contiene el motivo enviado y `resolutionRejectedAt` registra la fecha y hora del rechazo. En **Incidencias → Obtener detalle de incidencia por ID** (`GET /api/incidents/{id}`), comprueba que las actuaciones anteriores se conservan.
3. **Comprueba los avisos.** Verifica que el técnico asignado recibe el correo con el motivo del rechazo y que el aviso en Telegram lo identifica como técnico asignado.

## 14. Comprobar que se exige una actuación nueva

Usa el token del técnico asignado. Haz esta comprobación antes de registrar una actuación posterior al rechazo.

1. **Intenta resolver la incidencia.** En Postman, abre **Incidencias → Resolver incidencia** (`PUT /api/incidents/{id}/resolve`). Usa el mismo ID de incidencia y envía la petición sin cuerpo.
2. **Comprueba el error.** La respuesta debe ser `400 Bad Request` y `message` debe contener este texto:

   > Debe registrarse una actuación posterior al rechazo antes de volver a resolver la incidencia.

3. **Comprueba el estado.** En **Incidencias → Obtener detalle de incidencia por ID** (`GET /api/incidents/{id}`), verifica que la incidencia sigue en `IN_PROGRESS`, que `resolvedAt` sigue en `null` y que `resolutionRejectedReason` conserva el motivo del rechazo.

## 15. Registrar una actuación tras el rechazo

Usa el token del técnico asignado. La incidencia debe seguir en estado `IN_PROGRESS`.

1. **Registra la corrección.** En Postman, abre **Incidencias → Registrar actuación** (`POST /api/incidents/{id}/actions`). Usa el mismo ID de incidencia y describe el trabajo realizado tras el rechazo.

   ```json
   {
     "workPerformed": "Se ha sustituido el conector del sensor y comprobado el funcionamiento del resguardo en diez ciclos consecutivos."
   }
   ```

2. **Comprueba la actuación.** La respuesta debe ser `201 Created`. Verifica que `data.performedByTechnician` identifica al técnico autenticado y que `data.createdAt` es posterior al `resolutionRejectedAt` de la incidencia registrado en el paso 13.

## 16. Volver a resolver y cerrar la incidencia

Usa el token del técnico cuya resolución se rechazó.

1. **Vuelve a resolver la incidencia.** En Postman, abre **Incidencias → Resolver incidencia** (`PUT /api/incidents/{id}/resolve`). Usa el mismo ID de incidencia y envía la petición sin cuerpo.
2. **Comprueba la nueva resolución.** La respuesta debe ser `200 OK`. En `data`, verifica que la incidencia vuelve a `RESOLVED`, que `resolvedAt` es posterior al rechazo y que `resolutionRejectedReason` y `resolutionRejectedAt` quedan en `null`. `assignedTechnician` debe seguir identificando al mismo técnico.
3. **Comprueba el historial.** En **Incidencias → Obtener detalle de incidencia por ID** (`GET /api/incidents/{id}`), verifica que `data.incidentActions` conserva todas las actuaciones y sus autores.
4. **Cierra la incidencia.** Con el token del inspector que figura en `responsibleInspector`, abre **Incidencias → Cerrar incidencia** (`PUT /api/incidents/{id}/close`) y envía la petición sin cuerpo. Comprueba que devuelve `200 OK`, que la incidencia pasa a `CLOSED` y que `closedAt` contiene la fecha y hora del cierre.

## 17. Completar el preventivo

Usa el token del inspector asignado al preventivo. El preventivo debe estar en `IN_PROGRESS` y tener el trabajo registrado. Puedes completarlo desde el paso 6, una vez comunicada la incidencia, aunque esta siga abierta.

1. **Completa el preventivo.** En Postman, abre **Preventivos → Completar preventivo** (`PUT /api/preventives/{id}/completion`). Usa el ID del preventivo y envía la petición sin cuerpo.
2. **Comprueba la finalización.** La respuesta debe ser `200 OK`. En `data`, verifica que `status` es `COMPLETED`, que `completedAt` contiene la fecha y hora de finalización y que se conservan `startedAt`, `workPerformed` y `assignedInspector`.
