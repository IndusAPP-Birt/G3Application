# Dashboard de mantenimiento

## Endpoints disponibles

Todos son `GET` y requieren un JWT válido. Las rutas bajo `/api/dashboard/admin` son para administradores. `/api/dashboard/me` es para inspectores y técnicos de mantenimiento. Sin un token válido devuelven `401`. Con un rol sin acceso devuelven `403`. Los periodos usan la zona horaria configurada para la generación de preventivos.

| Ruta | Qué devuelve |
|---|---|
| `/api/dashboard/admin` | Pendientes de atención, desgloses por estado y gravedad, y carga de trabajo por persona. |
| `/api/dashboard/admin/by-location` | Máquinas agrupadas por su ubicación actual, con los totales históricos de preventivos e incidencias por máquina. |
| `/api/dashboard/me` | Mi trabajo. Recuentos de preventivos e incidencias para el inspector o de incidencias asignadas para el técnico. |
| `/api/dashboard/admin/incidents/closed-by-month` | Incidencias cerradas por mes en los últimos 12 meses, incluido el actual. |
| `/api/dashboard/admin/incidents/weekly-activity` | Incidencias comunicadas y cerradas en la semana laboral actual o en el rango solicitado. |
| `/api/dashboard/admin/incidents/closure-time` | Tiempo mediano entre comunicación y cierre de las incidencias cerradas en la semana laboral actual o en el rango solicitado. |
| `/api/dashboard/admin/incidents/by-machine` | Incidencias comunicadas por máquina en el periodo, incluidas las máquinas con cero incidencias. |
| `/api/dashboard/admin/preventives/generation-forecast` | Próximo preventivo por asignación. Separa los que ya pueden generarse de los que podrán hacerlo en los seis días siguientes. |
| `/api/dashboard/admin/preventives/completed-by-month` | Preventivos completados por mes en los últimos 12 meses, incluido el actual. |
| `/api/dashboard/admin/preventives/weekly-activity` | Preventivos generados y completados en la semana laboral actual o en el rango solicitado. |
| `/api/dashboard/admin/preventives/compliance-by-month` | Cumplimiento por mes de vencimiento en los 12 meses anteriores al actual, con filtros opcionales por máquina y plan. |

## Consultas con rango de fechas

La actividad semanal, el tiempo de cierre y el recuento por máquina usan por defecto la semana laboral actual, de lunes a viernes. El sábado y el domingo siguen mostrando ese mismo periodo. Para consultar otras fechas, envía ambos parámetros, por ejemplo `?from=2026-12-12&to=2026-12-14`. El rango personalizado incluye los extremos y los fines de semana.

Enviar una sola fecha, invertir el rango o usar un formato distinto de `AAAA-MM-DD` devuelve `400 Bad Request`.

## Formato de respuesta

Cada respuesta correcta contiene `data`, `message` y `timestamp`. Ejemplo completo de **actividad semanal de incidencias**:

```json
{
  "data": {"from": "2026-12-14", "to": "2026-12-18", "reportedCount": 11, "closedCount": 8},
  "message": "Actividad semanal de incidencias obtenida correctamente.",
  "timestamp": "2026-12-16T12:00:00Z"
}
```

Los ejemplos siguientes muestran el contenido de `data`.

### Resumen de administración

`overduePreventives` cuenta los preventivos sin completar que vencieron antes de hoy. El desglose de gravedad incluye las incidencias sin cerrar, también las resueltas pendientes de revisión. `severeIncidentsPendingClosure` suma las de gravedad alta y crítica. Las listas de carga incluyen a quienes tienen trabajo asignado sin iniciar o en curso.

```json
{
  "unassignedPreventives": 10,
  "overduePreventives": 18,
  "unassignedIncidents": 3,
  "severeIncidentsPendingClosure": 6,
  "preventivesByStatus": {"pending": 10, "assigned": 6, "inProgress": 23, "completed": 2161},
  "incidentsByStatus": {"open": 3, "assigned": 7, "inProgress": 8, "resolved": 4, "closed": 493},
  "incidentsBySeverity": {"low": 5, "medium": 11, "high": 3, "critical": 3},
  "inspectorPreventiveWorkload": [
    {"inspectorId": 6, "name": "Leire", "lastName": "Etxeberria", "assignedCount": 2, "inProgressCount": 7}
  ],
  "technicianIncidentWorkload": [
    {"technicianId": 5, "name": "Maialen", "lastName": "Sanz", "assignedCount": 1, "inProgressCount": 1}
  ]
}
```

### Mi trabajo

La respuesta rellena el bloque del rol autenticado y devuelve el otro a `null`.

**Inspector.** Los preventivos vencidos pueden contar también como asignados sin iniciar o en curso. Los recuentos de incidencias se basan en el inspector responsable actual.

```json
{
  "inspector": {
    "assignedPreventives": 2,
    "inProgressPreventives": 7,
    "overduePreventives": 3,
    "incidentsAwaitingTechnician": 1,
    "incidentsAwaitingReview": 1
  },
  "technician": null
}
```

**Técnico de mantenimiento.** Las incidencias pendientes de una actuación de trabajo tras el rechazo también cuentan como incidencias en curso.

```json
{
  "inspector": null,
  "technician": {
    "assignedIncidents": 1,
    "inProgressIncidents": 2,
    "incidentsAwaitingActionAfterRejection": 1
  }
}
```

### Incidencias cerradas por mes

La serie va del mes más antiguo al actual. Los meses sin cierres muestran `0`. Ejemplo de una fila:

```json
[{"month": "2026-11", "closedCount": 38}]
```

### Tiempo mediano de cierre de incidencias

Se incluyen las incidencias cerradas en el periodo, aunque se hayan comunicado antes. `medianMinutes` se redondea a dos decimales y es `null` cuando `closedCount` vale `0`.

```json
{"from": "2026-12-14", "to": "2026-12-18", "closedCount": 8, "medianMinutes": 4320.50}
```

### Incidencias comunicadas por máquina

Se incluyen todas las máquinas del inventario. La lista se ordena de mayor a menor recuento y, en caso de empate, por ID ascendente. Ejemplo con dos máquinas:

```json
{
  "from": "2026-12-14",
  "to": "2026-12-18",
  "machines": [
    {"machineId": 1, "assetCode": "MAQ-4337", "machineName": "Torno CNC 1",
     "location": "C01 · Mecanizados Izar · Basauri · Mecanizado", "incidentCount": 2},
    {"machineId": 2, "assetCode": "IND-01-2", "machineName": "Compresor de tornillo 2",
     "location": "C01 · Mecanizados Izar · Basauri · Sala de compresores", "incidentCount": 0}
  ]
}
```

### Máquinas por ubicación

Se incluyen todas las máquinas, aunque tengan ambos recuentos a cero. La respuesta
cuenta los preventivos generados y las incidencias comunicadas en cualquier fecha y estado.
Si se cambia la ubicación de una máquina, la consulta muestra su historial en la nueva ubicación.

Los grupos se ordenan por ubicación y las máquinas de cada grupo por código patrimonial.
Las máquinas con ubicación nula, vacía o en blanco aparecen en un único grupo al final,
con `location: null`.

```json
[
  {
    "location": "Nave 1",
    "machines": [
      {"id": 12, "assetCode": "BOM-001", "name": "Bomba hidráulica", "preventiveCount": 8, "incidentCount": 3}
    ]
  },
  {
    "location": null,
    "machines": [
      {"id": 21, "assetCode": "MOT-004", "name": "Motor de reserva", "preventiveCount": 0, "incidentCount": 0}
    ]
  }
]
```

#### Detalle por máquina

Las dos consultas de detalle requieren el rol de administrador. Usan el `id` de la
máquina devuelto en el resumen.

| Ruta | Qué devuelve |
|---|---|
| `GET /api/preventives/by-machine/{machineId}` | Preventivos generados para la máquina. |
| `GET /api/incidents/by-machine/{machineId}` | Incidencias comunicadas en los preventivos de la máquina. |

Las páginas se ordenan por ID descendente. `page` empieza en 0 y `size` admite
valores entre 1 y 100. Por defecto se devuelve la primera página con hasta 20
resultados. Sin coincidencias, la API devuelve `200` con una página vacía.
El `totalElements` de cada listado corresponde a su recuento en el resumen.

### Previsión de generación de preventivos

`eligibleFrom` es el vencimiento menos los días de aviso. La previsión usa el próximo vencimiento de cada asignación activa con plan y máquina activos. `eligibleNow` incluye las que ya pueden generar su próximo preventivo, incluidas las de hoy. `upcoming` abarca de mañana a `to`, incluido. Ambas listas se ordenan por fecha de elegibilidad.

```json
{
  "from": "2026-12-16",
  "to": "2026-12-22",
  "eligibleNow": [
    {"assignmentId": 12, "machineName": "Torno CNC 1", "planName": "Revisión de seguridad operativa",
     "dueDate": "2026-12-19", "eligibleFrom": "2026-12-15"}
  ],
  "upcoming": [
    {"assignmentId": 25, "machineName": "Compresor de tornillo 2", "planName": "Revisión de circuitos de aire y fluido",
     "dueDate": "2026-12-25", "eligibleFrom": "2026-12-20"}
  ]
}
```

### Preventivos completados por mes

La serie va del mes más antiguo al actual. Agrupa por fecha de finalización y muestra `0` en los meses sin finalizaciones. Ejemplo de una fila:

```json
[{"month": "2026-11", "completedCount": 158}]
```

### Actividad semanal de preventivos

Las fechas son inclusivas. Un preventivo puede sumar en ambos recuentos si se generó y se completó dentro del periodo. El mismo criterio se aplica a la comunicación y al cierre en la actividad de incidencias.

```json
{"from": "2026-12-14", "to": "2026-12-18", "generatedCount": 11, "completedCount": 9}
```

### Cumplimiento preventivo mensual

Los filtros `machineId` y `preventivePlanId` son opcionales y deben ser ID mayores que cero. Si se envían los dos, se aplican juntos. Por ejemplo, `?machineId=1&preventivePlanId=1`. Un ID con formato inválido o menor o igual a cero devuelve `400 Bad Request`.

Completar un preventivo el día de su vencimiento o antes cuenta como hacerlo a tiempo. Si en un mes no hay vencimientos que coincidan con los filtros, sus recuentos son `0` y el porcentaje es `null`. Ejemplo de una fila:

```json
[
  {
    "month": "2026-11",
    "dueCount": 160,
    "completedOnTimeCount": 144,
    "completedLateCount": 12,
    "overdueIncompleteCount": 4,
    "onTimePercentage": 90.00
  }
]
```

## Pendiente de implementar

Integrar las vistas de administración, máquinas por ubicación, cumplimiento preventivo y Mi trabajo en la interfaz.
