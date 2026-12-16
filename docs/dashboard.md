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

### Previsión de generación de preventivos

`GET /api/dashboard/admin/preventives/generation-forecast` consulta el próximo vencimiento de cada asignación activa con plan y máquina activos. Usa la misma zona horaria y las mismas reglas que el generador. El primer día elegible es el vencimiento menos los días de aviso.

- `eligibleNow` incluye las asignaciones cuya primera fecha elegible es hoy o anterior.
- `upcoming` incluye las que se vuelven elegibles entre mañana y el sexto día siguiente a hoy.

Ambas listas se ordenan por fecha de elegibilidad y pueden estar vacías. Cada fila identifica la asignación, la máquina y el plan, e indica el vencimiento y el primer día elegible.

### Preventivos completados por mes

`GET /api/dashboard/admin/preventives/completed-by-month` devuelve al administrador doce meses consecutivos, incluido el actual, del más antiguo al más reciente. Cada fila contiene `month` en formato `AAAA-MM` y `completedCount`. El recuento usa la fecha de finalización en la zona horaria configurada para la generación de preventivos. Los meses sin finalizaciones aparecen con valor `0`.

### Actividad semanal de preventivos

`GET /api/dashboard/admin/preventives/weekly-activity` devuelve al administrador las fechas `from` y `to`, ambas incluidas, y los recuentos de preventivos generados (`generatedCount`) y completados (`completedCount`). El periodo abarca hoy y los seis días naturales anteriores en la zona horaria configurada para la generación de preventivos. Un preventivo puede contar en ambos recuentos si se generó y completó en ese periodo.

### Cumplimiento preventivo mensual

`GET /api/dashboard/admin/preventives/compliance-by-month` devuelve los doce meses anteriores al actual, en orden cronológico. Para cada mes, agrupa los preventivos según cuándo vencían y muestra el total, cuántos se completaron a tiempo, cuántos tarde y cuántos siguen pendientes.

Completar un preventivo el mismo día del vencimiento cuenta como hacerlo a tiempo. El porcentaje es la proporción de completados a tiempo sobre el total de vencimientos del mes, expresada de 0 a 100 y redondeada a dos decimales. Si el total es cero, el porcentaje es `null`.

## Previsto

| Vista | Estadísticas |
|---|---|
| **Resumen de administración** | Tiempo hasta el cierre de incidencias y máquinas con más incidencias por periodo. |
| **Cumplimiento preventivo** | Filtros por máquina y plan. |
| **Mi trabajo** | Preventivos asignados e incidencias a cargo del inspector. Para el técnico, incidencias asignadas por estado y resoluciones rechazadas que requieren una nueva actuación. |

**Siguiente paso.** Añadir el tiempo mediano entre la comunicación y el cierre de las incidencias cerradas en el periodo consultado.
