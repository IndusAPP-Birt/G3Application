# G3 — Matriz de acceso a endpoints

Backend 0.2.0 · Permisos implementados (revisión estática).

A: administrador · I: inspector · T: técnico de mantenimiento.

P: permitido · C: condicionado · D: denegado · N/A: público.
P y C requieren JWT válido. Las validaciones ordinarias no se muestran.

[Control de acceso](access-control.md) | [Mejoras pendientes](../backlog.md)

## 1. Endpoints públicos

```text
HTTP   Endpoint           A   I   T   Nota
------------------------------------------
POST   /api/auth/login   N/A N/A N/A  [01]
GET    /actuator/health  N/A N/A N/A  [02]
GET    /swagger-ui/**    N/A N/A N/A  [03]
GET    /v3/api-docs/**   N/A N/A N/A  [04]
```

## 2. Usuarios

```text
HTTP   Endpoint                   A   I   T   Nota
--------------------------------------------------
GET    /api/users/roles           P   D   D
GET    /api/users                 P   D   D
GET    /api/users/{id}            P   D   D
GET    /api/users/me              P   P   P   [05]
GET    /api/users/by-email        P   D   D
GET    /api/users/by-status       P   D   D
GET    /api/users/by-role         P   D   D
GET    /api/users/active-by-role  P   C   D   [28]
POST   /api/users                 P   D   D
PUT    /api/users/{id}            P   D   D   [06]
PUT    /api/users/{id}/password   P   D   D   [07]
```

## 3. Máquinas

```text
HTTP   Endpoint                         A   I   T   Nota
--------------------------------------------------------
GET    /api/machines/statuses           P   P   P
GET    /api/machines                    P   P   P
GET    /api/machines/{id}               P   P   P
GET    /api/machines/by-asset-code      P   P   P
GET    /api/machines/by-serial-number   P   P   P
GET    /api/machines/by-status          P   P   P
POST   /api/machines                    P   D   D
PUT    /api/machines/{id}               P   D   D
PUT    /api/machines/{id}/asset-code    P   D   D
```

## 4. Planes preventivos

```text
HTTP   Endpoint                          A   I   T   Nota
---------------------------------------------------------
GET    /api/preventive-plans             P   D   D
GET    /api/preventive-plans/{id}        P   D   D
GET    /api/preventive-plans/by-status   P   D   D
GET    /api/preventive-plans/by-name     P   D   D
POST   /api/preventive-plans             P   D   D
PUT    /api/preventive-plans/{id}        P   D   D
```

## 5. Asignaciones de planes preventivos

```text
HTTP   Endpoint                                                                 A   I   T   Nota
------------------------------------------------------------------------------------------------
GET    /api/preventive-plan-assignments                                         P   D   D
GET    /api/preventive-plan-assignments/{id}                                    P   D   D
GET    /api/preventive-plan-assignments/by-status                               P   D   D
GET    /api/preventive-plan-assignments/by-machine/{machineId}                  P   D   D
GET    /api/preventive-plan-assignments/by-preventive-plan/{preventivePlanId}   P   D   D
POST   /api/preventive-plan-assignments                                         C   D   D   [08]
PUT    /api/preventive-plan-assignments/{id}                                    C   D   D   [09]
```

## 6. Ejecución de preventivos

```text
HTTP   Endpoint                                      A   I   T   Nota
---------------------------------------------------------------------
GET    /api/preventives/statuses                     P   P   D
GET    /api/preventives                              P   D   D
GET    /api/preventives/{id}                         P   D   D
GET    /api/preventives/by-plan/{preventivePlanId}   P   D   D
GET    /api/preventives/by-status                    P   D   D
GET    /api/preventives/by-inspector/{inspectorId}   P   D   D
GET    /api/preventives/me                           D   P   D   [10]
GET    /api/preventives/assigned-by-me               P   D   D   [11]
GET    /api/preventives/by-due-date                  P   D   D
PUT    /api/preventives/{id}/assignment              C   D   D   [12]
PUT    /api/preventives/{id}/start                   D   C   D   [13]
PUT    /api/preventives/{id}/work-performed          D   C   D   [14]
PUT    /api/preventives/{id}/completion              D   C   D   [15]
```

## 7. Incidencias derivadas de preventivos

```text
HTTP   Endpoint                                    A   I   T   Nota
-------------------------------------------------------------------
GET    /api/preventives/{preventiveId}/incidents   P   P   D   [16]
POST   /api/preventives/{preventiveId}/incidents   D   C   D   [17]
```

## 8. Incidencias y reparaciones

```text
HTTP   Endpoint                                      A   I   T   Nota
---------------------------------------------------------------------
GET    /api/incidents/severities                     P   P   P
GET    /api/incidents/statuses                       P   P   P
GET    /api/incidents                                P   D   D
GET    /api/incidents/{id}                           P   C   C   [18]
GET    /api/incidents/by-code/{incidentCode}         P   C   C   [18]
GET    /api/incidents/me                             D   D   P   [19]
GET    /api/incidents/by-technician/{technicianId}   P   D   D
GET    /api/incidents/reported-by-me                 D   P   D   [20]
GET    /api/incidents/by-reporter/{inspectorId}      P   D   D
GET    /api/incidents/by-status                      P   D   D
GET    /api/incidents/by-severity                    P   D   D
PUT    /api/incidents/{id}/assignment                D   C   D   [21]
PUT    /api/incidents/{id}/start                     D   D   C   [22]
POST   /api/incidents/{id}/actions                   D   D   C   [23]
PUT    /api/incidents/{id}/resolve                   D   D   C   [24]
PUT    /api/incidents/{id}/close                     D   C   D   [25]
```

## 9. Observabilidad

```text
HTTP   Endpoint                         A   I   T   Nota
--------------------------------------------------------
GET    /actuator                        P   D   D   [26]
GET    /actuator/metrics                P   D   D
GET    /actuator/metrics/{metricName}   P   D   D   [27]
```

## Condiciones y notas

- **[01]** Credenciales válidas para obtener JWT. Los fallos repetidos por correo electrónico e IP cliente activan un bloqueo temporal con `429` y `Retry-After`, y avisan por correo a los administradores habilitados.
- **[02]** Sin detalles.
- **[03]** Swagger UI (familia de rutas).
- **[04]** OpenAPI (familia de rutas).
- **[05]** Perfil propio (JWT).
- **[06]** Un administrador no puede deshabilitarse ni cambiar su propio rol; debe permanecer al menos un administrador habilitado.
- **[07]** Incluye cuenta propia.
- **[08]** Plan activo y máquina ACTIVE; pareja única.
- **[09]** Activar exige plan activo y máquina `ACTIVE`; desactivar está permitido independientemente de ambos estados.
- **[10]** Solo asignados al inspector.
- **[11]** Solo asignados por el administrador autenticado.
- **[12]** PENDING; inspector habilitado y con rol adecuado. Reasignación pendiente (SEG-08).
- **[13]** Inspector asignado; ASSIGNED.
- **[14]** Inspector asignado; IN_PROGRESS.
- **[15]** Inspector asignado; IN_PROGRESS; trabajo registrado.
- **[16]** Consulta global de solo lectura para administradores e inspectores; no concede permisos de gestión sobre el preventivo ni sus incidencias.
- **[17]** Inspector asignado; preventivo IN_PROGRESS.
- **[18]** Inspector comunicador o técnico asignado; admin global.
- **[19]** Solo incidencias asignadas al técnico.
- **[20]** Solo incidencias comunicadas por el inspector.
- **[21]** Inspector comunicador; OPEN; técnico habilitado y con rol adecuado. Reasignación pendiente (SEG-09).
- **[22]** Técnico asignado; ASSIGNED.
- **[23]** Técnico asignado; IN_PROGRESS.
- **[24]** Técnico asignado; IN_PROGRESS; al menos una actuación.
- **[25]** Inspector comunicador; RESOLVED.
- **[26]** Índice de endpoints expuestos.
- **[27]** Métrica individual.
- **[28]** El administrador puede consultar cualquier rol; el inspector solo usuarios habilitados con `ROLE_MAINTENANCE_TECHNICIAN`.

## Uso

- `401`: autenticación ausente o inválida; `403`: acceso denegado; `409`: conflicto de estado, cuando corresponda; `429`: límite temporal de intentos de inicio de sesión superado.
- Swagger y OpenAPI son familias de rutas; GET indica su uso habitual, no una restricción de método.
- Las peticiones sin regla de autorización coincidente se deniegan. No se incluyen operaciones futuras.
- Fuentes: `SecurityConfig.java`, controladores REST, servicios y `application.properties`. Sin pruebas dinámicas ni comprobación del despliegue.
