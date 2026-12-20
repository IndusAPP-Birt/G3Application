# Matriz de permisos por rol

## Índice

- [Administrador](#administrador)
- [Inspector](#inspector)
- [Técnico de mantenimiento](#técnico-de-mantenimiento)

\* La operación usa la identidad del usuario autenticado para filtrar los resultados o exige que tenga una relación con el recurso. Los listados de recursos son paginados. Los catálogos devuelven códigos y descripciones.

Los listados paginados de usuarios, máquinas, planes preventivos, asignaciones de planes, incidencias y preventivos se ordenan por ID descendente.

**Leyenda** <span aria-hidden="true" style="color:#64748B;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Acceso · <span aria-hidden="true" style="color:#007F88;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Monitorización · <span aria-hidden="true" style="color:#9A6A00;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Documentación · <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Usuarios · <span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Máquinas · <span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Planes · <span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Asignaciones de planes · <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Preventivos · <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Incidencias · <span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Actuaciones · <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span>&nbsp;Dashboard

## Acceso público

| Endpoint | Qué devuelve |
|---|---|
| <span aria-hidden="true" style="color:#64748B;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/auth/login` | JWT de acceso y duración de su validez. |
| <span aria-hidden="true" style="color:#007F88;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /actuator/health` | Estado general del servicio. |
| <span aria-hidden="true" style="color:#9A6A00;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /swagger-ui/index.html`<br><span aria-hidden="true" style="color:#9A6A00;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /v3/api-docs` | Interfaz de Swagger y especificación OpenAPI, respectivamente. |

## Común a los tres roles

| Endpoint | Qué devuelve |
|---|---|
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/me` \* | Perfil de la cuenta autenticada. |
| <span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/machines` | Máquinas registradas en cualquier estado. |
| <span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/machines/{id}` | Ficha de la máquina. |
| <span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/machines/by-serial-number`<br><span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/machines/by-status` | Máquinas filtradas por fragmento de número de serie o estado. |
| <span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/machines/statuses` | Catálogo de estados de máquinas. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/severities`<br><span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/statuses` | Catálogos de gravedad y estado de incidencias. |

## Administrador

Incluye el acceso común.

| Endpoint | Qué devuelve |
|---|---|
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin` | Indicadores de atención, desgloses por estado y gravedad y carga de trabajo por inspector y técnico. [Detalle del dashboard](dashboard.md) |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/incidents/closed-by-month` | Recuento de incidencias cerradas en cada uno de los últimos doce meses, incluido el actual. |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/incidents/weekly-activity` | Fechas y recuentos de incidencias comunicadas y cerradas en la semana laboral actual o en el rango indicado con `from` y `to`. |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/incidents/closure-time` | Número de cierres y mediana en minutos para las incidencias cerradas en la semana laboral actual o en el rango indicado con `from` y `to`. |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/incidents/by-machine` | Recuento de incidencias comunicadas para todas las máquinas en la semana laboral actual o en el rango indicado con `from` y `to`. |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/preventives/generation-forecast` | Asignaciones que ya pueden generar su próximo preventivo y las que podrán hacerlo en los seis días siguientes. |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/preventives/completed-by-month` | Recuento de preventivos completados en cada uno de los últimos doce meses, incluido el actual. |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/preventives/weekly-activity` | Fechas y recuentos de preventivos generados y completados en la semana laboral actual o en el rango indicado con `from` y `to`. |
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/admin/preventives/compliance-by-month` | Recuentos y porcentaje de cumplimiento por mes de vencimiento en los doce meses anteriores al actual, con filtros opcionales por máquina y plan. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users` | Usuarios registrados, incluidos los deshabilitados. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/{id}` | Perfil del usuario por ID. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/by-code?code=7040` | Página de usuarios cuyo código funcional contiene el fragmento indicado, sin distinguir entre mayúsculas y minúsculas. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/by-email`<br><span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/by-status`<br><span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/by-role` | Usuarios filtrados por fragmento de correo, estado de habilitación o rol. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/active-by-role` | Usuarios habilitados del rol solicitado. Puede consultar cualquiera de los tres roles. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/roles` | Catálogo de roles. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/users`<br><span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/users/{id}`<br><span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/users/{id}/password` | Perfil del usuario tras el alta, la actualización o el restablecimiento de contraseña. |
| <span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/machines/by-asset-code` | Página de máquinas cuyo código patrimonial contiene el fragmento indicado. |
| <span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/machines`<br><span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/machines/{id}`<br><span aria-hidden="true" style="color:#008438;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/machines/{id}/asset-code` | Ficha de la máquina tras el alta, la actualización o el cambio de código patrimonial. |
| <span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plans` | Planes preventivos, activos e inactivos. |
| <span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plans/{id}` | Ficha del plan preventivo por ID. |
| <span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plans/by-code?code=PLN00041` | Página de planes preventivos cuyo código funcional contiene el fragmento indicado, sin distinguir entre mayúsculas y minúsculas. |
| <span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plans/by-status`<br><span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plans/by-name` | Planes filtrados por estado de activación o fragmento del nombre. |
| <span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/preventive-plans`<br><span aria-hidden="true" style="color:#8745CE;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/preventive-plans/{id}` | Plan creado o actualizado. |
| <span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plan-assignments` | Asignaciones de planes a máquinas. |
| <span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plan-assignments/{id}` | Asignación por ID, con su plan, máquina y calendario. |
| <span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plan-assignments/by-code?code=PPA00001` | Página de asignaciones preventivas cuyo código funcional contiene el fragmento indicado, sin distinguir entre mayúsculas y minúsculas. |
| <span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plan-assignments/by-status`<br><span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plan-assignments/by-machine/{machineId}`<br><span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventive-plan-assignments/by-preventive-plan/{preventivePlanId}` | Asignaciones filtradas por activación, máquina o plan. |
| <span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/preventive-plan-assignments`<br><span aria-hidden="true" style="color:#AE279C;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/preventive-plan-assignments/{id}` | Asignación creada o actualizada. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives` | Preventivos generados, de cualquier inspector y estado. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/{id}` | Ficha del preventivo por ID. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/by-code?code=PRV0032` | Página de preventivos cuyo código funcional contiene el fragmento indicado, sin distinguir entre mayúsculas y minúsculas. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/by-plan/{preventivePlanId}`<br><span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/by-status`<br><span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/by-inspector/{inspectorId}`<br><span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/by-due-date` | Preventivos filtrados por plan, estado, inspector asignado o rango de vencimiento. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/assigned-by-me` \* | Preventivos cuya asignación vigente hizo el administrador autenticado. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/statuses` | Catálogo de estados de preventivos. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/preventives/generate` | Genera los preventivos elegibles con las mismas reglas que el cron y devuelve el número de preventivos generados. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/preventives/{id}/assignment` | Preventivo con el inspector asignado o reasignado. Disponible mientras el preventivo no esté completado. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/{preventiveId}/incidents` | Incidencias vinculadas al preventivo indicado. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents` | Incidencias registradas. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/by-technician/{technicianId}`<br><span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/by-reporter/{inspectorId}`<br><span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/by-status`<br><span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/by-severity` | Incidencias filtradas por técnico asignado, inspector que las comunicó, estado o gravedad. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/{id}` | Detalle de cualquier incidencia, con el historial de actuaciones de trabajo (`ACT`) y rechazos (`REJ`). |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/by-code?code=INC0032` | Página de incidencias cuyo código funcional contiene el fragmento indicado, sin distinguir entre mayúsculas y minúsculas. |
| <span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/{id}/actions/{actionId}`<br><span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/actions/by-code/{incidentActionCode}` | Una actuación de trabajo o un rechazo, con su tipo, autor y fecha de registro. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/incidents/{id}/responsible-inspector` | Incidencia con el inspector responsable actualizado. Disponible mientras la incidencia no esté cerrada. |
| <span aria-hidden="true" style="color:#007F88;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /actuator`<br><span aria-hidden="true" style="color:#007F88;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /actuator/metrics`<br><span aria-hidden="true" style="color:#007F88;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /actuator/metrics/{nombre}` | Índice de endpoints de monitorización, catálogo de métricas o datos de una métrica. |

Al actualizar usuarios, un administrador debe conservar su rol y habilitación en su propia cuenta. El sistema exige que quede al menos un administrador habilitado.

## Inspector

Incluye el acceso común.

| Endpoint | Qué devuelve |
|---|---|
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/me` \* | Recuentos de preventivos asignados sin iniciar, en curso y vencidos, e incidencias a su cargo sin técnico o pendientes de revisión. |
| <span aria-hidden="true" style="color:#006DDB;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/users/active-by-role?role=ROLE_MAINTENANCE_TECHNICIAN` | Técnicos de mantenimiento habilitados. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/statuses` | Catálogo de estados de preventivos. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/me` \* | Preventivos asignados actualmente al inspector. Admite el filtro opcional `code` para buscar por coincidencia parcial del código funcional. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/preventives/{id}/start` \* | Su preventivo iniciado, que pasa de `ASSIGNED` a `IN_PROGRESS`. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/preventives/{id}/work-performed` \* | Su preventivo con el trabajo registrado o corregido mientras está en progreso. |
| <span aria-hidden="true" style="color:#4A54D4;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/preventives/{id}/completion` \* | Su preventivo completado. Debe estar en progreso y tener trabajo registrado. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/preventives/{preventiveId}/incidents` | Incidencias vinculadas al preventivo indicado, aunque esté asignado a otro inspector. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/preventives/{preventiveId}/incidents` \* | Incidencia creada en su preventivo en progreso. Al crearla, figura como informante y responsable. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/reported-by-me` \* | Incidencias que comunicó, incluidas las transferidas a otro responsable. Admite el filtro opcional `code` para buscar por coincidencia parcial del código funcional. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/managed-by-me` \* | Incidencias cuyo responsable vigente es el inspector autenticado, incluidas las que le transfirió un administrador. Admite los filtros opcionales `status` y `code`, que se aplican antes de paginar. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/{id}` \* | Detalle con el historial de actuaciones de trabajo y rechazos de las incidencias que comunicó o de las que es responsable. |
| <span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/{id}/actions/{actionId}` \*<br><span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/actions/by-code/{incidentActionCode}` \* | Una actuación de trabajo o un rechazo de una incidencia que comunicó o de la que es responsable. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/incidents/{id}/assignment` \* | Incidencia a su cargo con un técnico habilitado. Puede asignarlo en `OPEN` y reasignarlo en `ASSIGNED` o `IN_PROGRESS`. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/incidents/{id}/close` \* | Incidencia a su cargo cerrada tras estar en `RESOLVED`. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/incidents/{id}/reject-resolution` \* | Incidencia a su cargo devuelta de `RESOLVED` a `IN_PROGRESS`, con el mismo técnico, el motivo y la fecha del rechazo. El código `REJ` queda en el historial y figura en el correo al técnico y en Telegram. |

El permiso para listar las incidencias de un preventivo es independiente del permiso para abrir su detalle. El detalle exige haber comunicado la incidencia o ser su responsable actual.

## Técnico de mantenimiento

Incluye el acceso común.

| Endpoint | Qué devuelve |
|---|---|
| <span aria-hidden="true" style="color:#695B13;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/dashboard/me` \* | Recuentos de incidencias asignadas sin iniciar, en curso y pendientes de una actuación de trabajo posterior al rechazo. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/me` \* | Incidencias asignadas actualmente al técnico, en cualquier estado. Admite el filtro opcional `code` para buscar por coincidencia parcial del código funcional. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/{id}` \* | Detalle de una incidencia que tiene asignada, con el historial de actuaciones de trabajo y rechazos. |
| <span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/{id}/actions/{actionId}` \*<br><span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `GET /api/incidents/actions/by-code/{incidentActionCode}` \* | Una actuación de trabajo o un rechazo de una incidencia que tiene asignada. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/incidents/{id}/start` \* | Su incidencia iniciada, que pasa de `ASSIGNED` a `IN_PROGRESS`. |
| <span aria-hidden="true" style="color:#D11952;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `POST /api/incidents/{id}/actions` \* | Actuación registrada en una incidencia asignada y en progreso. |
| <span aria-hidden="true" style="color:#C35000;font-size:1.55em;line-height:0;vertical-align:middle;">●</span> `PUT /api/incidents/{id}/resolve` \* | Su incidencia resuelta. Debe estar en progreso y tener al menos una actuación de trabajo. Si hay un rechazo vigente, exige una actuación de trabajo posterior. |
