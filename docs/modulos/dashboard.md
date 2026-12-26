# Dashboard de mantenimiento

### [DashboardController.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/controller/DashboardController.java)

**🧪 Tests.** [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java), [DashboardLocationIntegrationTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardLocationIntegrationTest.java)

Expone once consultas bajo `/api/dashboard`. Para administración ofrece indicadores de incidencias, preventivos e inventario. En `/me`, obtiene del JWT el correo y el rol para consultar el trabajo asignado al inspector o técnico.

- **🔎 Observación y TODO.** La consulta de la mediana de cierre admite rangos sin límite de duración. Valorar un límite o calcular la mediana en la base de datos junto con `DashboardService`.

### [IncidentClosureTimeResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/incident/IncidentClosureTimeResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Devuelve el periodo consultado, cuántas incidencias se cerraron y la mediana del tiempo transcurrido entre su comunicación y su cierre. Si no hubo cierres, `closedCount` es `0` y `medianMinutes` es `null`.

### [MachineIncidentActivityResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/incident/MachineIncidentActivityResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Devuelve el periodo consultado y el recuento de incidencias comunicadas por cada máquina. Incluye las máquinas con cero incidencias y conserva el orden de la consulta: recuento descendente e ID ascendente en caso de empate.

### [MachineIncidentCountResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/incident/MachineIncidentCountResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Representa una fila del informe de incidencias por máquina. Combina los datos actuales del inventario con el número de incidencias comunicadas durante el periodo consultado.

### [MonthlyClosedIncidentsResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/incident/MonthlyClosedIncidentsResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Representa un mes de la serie de cierres del dashboard. El servicio devuelve doce filas en orden cronológico, incluido el mes actual y los meses con cero cierres.

### [WeeklyIncidentActivityResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/incident/WeeklyIncidentActivityResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Devuelve las fechas del periodo, ambas incluidas, y dos recuentos independientes: incidencias comunicadas e incidencias cerradas. Una misma incidencia puede contar en ambos si se comunicó y cerró dentro del periodo.

### [LocationMachinesResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/location/LocationMachinesResponse.java)

**🧪 Tests.** [DashboardLocationIntegrationTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardLocationIntegrationTest.java)

Representa un grupo del inventario por ubicación actual. Las máquinas se ordenan por código patrimonial y las que tienen una ubicación vacía o sin informar quedan en un grupo común con `location: null`.

### [MachineMaintenanceSummaryResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/location/MachineMaintenanceSummaryResponse.java)

**🧪 Tests.** [DashboardLocationIntegrationTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardLocationIntegrationTest.java)

Representa una máquina dentro de su grupo de ubicación. Combina su nombre y código patrimonial actuales con el total histórico de preventivos generados e incidencias comunicadas.

### [MonthlyCompletedPreventivesResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/preventive/MonthlyCompletedPreventivesResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Representa un mes de la serie de preventivos completados, agrupados por fecha de finalización. El servicio devuelve doce meses consecutivos, incluido el actual, aunque alguno tenga cero finalizaciones.

### [MonthlyPreventiveComplianceResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/preventive/MonthlyPreventiveComplianceResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Representa un mes de vencimiento entre los doce meses completos anteriores al actual. Distingue los preventivos completados a tiempo, los completados tarde y los que siguen pendientes.

### [PreventiveGenerationForecastItemResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/preventive/PreventiveGenerationForecastItemResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Representa el próximo vencimiento de una asignación en la previsión. `eligibleFrom` indica desde qué día se puede generar el preventivo y determina si la asignación aparece como ya elegible o como próxima.

- **🔎 Observación.** El ejemplo de `eligibleFrom` está dentro de la descripción de OpenAPI. Moverlo al atributo `example` de `@Schema`.

### [PreventiveGenerationForecastResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/preventive/PreventiveGenerationForecastResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Devuelve la previsión para hoy y los seis días naturales siguientes. Separa las asignaciones ya elegibles de las que lo serán en ese plazo y ordena ambas listas por su primera fecha elegible.

### [WeeklyPreventiveActivityResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/preventive/WeeklyPreventiveActivityResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Devuelve las fechas del periodo, ambas incluidas, y dos recuentos independientes: preventivos generados y preventivos completados.

### [AdminDashboardResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/summary/AdminDashboardResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Reúne los indicadores del resumen de administración: tareas que requieren atención, recuentos por estado y gravedad, y carga de trabajo por inspector y técnico.

- **🔎 Observación.** Quitar la comilla inicial sobrante de la descripción OpenAPI de `incidentsByStatus`.

### [IncidentsBySeverityResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/summary/IncidentsBySeverityResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Desglosa las incidencias sin cerrar en cuatro niveles de gravedad. El resumen de administración suma `high` y `critical` para obtener el indicador de incidencias graves pendientes de cierre.

### [IncidentsByStatusResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/summary/IncidentsByStatusResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Devuelve un recuento por cada uno de los cinco estados de las incidencias, incluidas las cerradas. El resumen de administración recibe los cinco campos aunque alguno valga cero.

### [InspectorPreventiveWorkloadResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/summary/InspectorPreventiveWorkloadResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Representa la carga de un inspector en el resumen de administración. Separa los preventivos asignados sin iniciar de los que están en curso. El inspector aparece si tiene al menos uno en cualquiera de esos estados.

### [PreventivesByStatusResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/summary/PreventivesByStatusResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Devuelve los cuatro recuentos por estado para el resumen de administración. El servicio reutiliza el total de `pending` como indicador de preventivos pendientes de asignar.

### [TechnicianIncidentWorkloadResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/summary/TechnicianIncidentWorkloadResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Representa la carga de un técnico en el resumen de administración. Separa las incidencias asignadas sin iniciar de las que están en curso. El técnico aparece si tiene al menos una incidencia en cualquiera de esos estados.

### [InspectorWorkResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/work/InspectorWorkResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Es el bloque de «Mi trabajo» del inspector. Cuenta sus preventivos pendientes de iniciar, en curso y vencidos, y las incidencias a su cargo que requieren asignar un técnico o revisar la resolución.

### [MyWorkResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/work/MyWorkResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Define la respuesta de `/api/dashboard/me`. El servicio rellena `inspector` o `technician` según el rol autenticado y devuelve el otro bloque como `null`.

### [TechnicianWorkResponse.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/dto/work/TechnicianWorkResponse.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

Es el bloque de «Mi trabajo» del técnico. Cuenta las incidencias asignadas sin iniciar, las que están en curso y, dentro de estas últimas, las que requieren volver a registrar trabajo tras un rechazo.

### [InvalidDashboardDateRangeException.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/exception/InvalidDashboardDateRangeException.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardControllerTest](../../src/test/java/eus/birtlh/g3/dashboard/controller/DashboardControllerTest.java)

`DashboardService` la lanza cuando se envía una sola fecha o cuando `from` es posterior a `to`. `GlobalExceptionHandler` devuelve el motivo al cliente con HTTP `400`.

### [DashboardService.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/dashboard/DashboardService.java)

**🧪 Tests.** [DashboardServiceTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardServiceTest.java), [DashboardLocationIntegrationTest](../../src/test/java/eus/birtlh/g3/dashboard/DashboardLocationIntegrationTest.java)

Calcula en consultas de solo lectura los indicadores del dashboard: «Mi trabajo», el resumen de administración, el inventario por ubicación y las estadísticas de incidencias y preventivos. Usa la zona horaria configurada para delimitar los periodos.

- **📌 TODO.** Dividir la suma de las dos duraciones centrales entre `120_000` con el mismo redondeo final para resolver el aviso de `BigDecimal.divide()`.
- **🔎 Observación y TODO.** La mediana carga y ordena en memoria todos los cierres del periodo. Valorar un límite de fechas o calcular la mediana en la base de datos.
- **🔎 Observación y TODO.** El resumen de administración hace 17 consultas de repositorio por petición. Medir el coste y valorar agrupar los recuentos en la base de datos.
