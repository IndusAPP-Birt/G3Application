# Dashboard de mantenimiento

## Disponible

`GET /api/dashboard/admin` devuelve al administrador los indicadores de atención, los desgloses y la carga de trabajo por persona.

| Indicador | Qué cuenta |
|---|---|
| Preventivos sin inspector | Preventivos pendientes de asignación. |
| Preventivos vencidos | Preventivos sin completar cuyo vencimiento es anterior a hoy, según la zona horaria configurada. |
| Incidencias sin técnico | Incidencias sin cerrar que todavía no tienen técnico asignado. |
| Incidencias graves pendientes de cierre | Incidencias de gravedad alta o crítica sin cerrar, incluidas las resueltas que esperan revisión. |

- `data.preventivesByStatus` cuenta los preventivos pendientes de asignar, asignados sin iniciar, en curso y completados. El valor `pending` coincide con `unassignedPreventives`.
- `data.incidentsByStatus` cuenta las incidencias abiertas, asignadas, en curso, resueltas y cerradas.
- `data.incidentsBySeverity` cuenta las incidencias sin cerrar por gravedad baja, media, alta y crítica. Incluye las resueltas pendientes de revisión. La suma de `high` y `critical` coincide con `severeIncidentsPendingClosure`.
- `data.inspectorPreventiveWorkload` cuenta los preventivos asignados sin iniciar y en curso de cada inspector.
- `data.technicianIncidentWorkload` cuenta las incidencias asignadas sin iniciar y en curso de cada técnico.

Las listas de carga incluyen solo a personas con trabajo en alguno de esos dos estados. Si nadie tiene trabajo asignado sin iniciar o en curso, la lista correspondiente es `[]`.

### Incidencias cerradas por mes

`GET /api/dashboard/admin/incidents/closed-by-month` devuelve al administrador doce meses consecutivos, incluido el actual, del más antiguo al más reciente. Cada fila contiene `month` en formato `AAAA-MM` y `closedCount`. La fecha de cierre se agrupa en la zona horaria configurada para la generación de preventivos. Los meses sin cierres aparecen con valor `0`.

### Actividad de los últimos siete días

`GET /api/dashboard/admin/incidents/weekly-activity` devuelve al administrador las fechas `from` y `to`, ambas incluidas, y los recuentos de incidencias comunicadas (`reportedCount`) y cerradas (`closedCount`). El periodo abarca hoy y los seis días naturales anteriores en la zona horaria configurada para la generación de preventivos. Una incidencia puede aparecer en ambos recuentos si se comunicó y cerró en ese periodo.

## Previsto

| Vista | Estadísticas |
|---|---|
| **Resumen de administración** | Tiempo hasta el cierre, máquinas con más incidencias por periodo y previsión de generación de preventivos. |
| **Cumplimiento preventivo** | Porcentaje de preventivos completados a tiempo, evolución mensual y desglose de los completados tarde y los vencidos pendientes. Filtros por máquina y plan. |
| **Mi trabajo** | Preventivos asignados e incidencias a cargo del inspector. Para el técnico, incidencias asignadas por estado y resoluciones rechazadas que requieren una nueva actuación. |

### Indicadores por periodo

- **Preventivos que pueden generarse en los próximos siete días.** Calcular el primer día elegible restando los días de aviso al próximo vencimiento. Aplicar las reglas de generación vigentes y distinguir los que ya son elegibles y siguen pendientes de generarse.

**Siguiente paso.** Añadir la previsión de preventivos que pueden generarse en los próximos siete días.
