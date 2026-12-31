# Tests del módulo de dashboard

**32 métodos implementados**. Los métodos parametrizados pueden cubrir varios casos.

## `DashboardServiceTest` · Indicadores y reglas de cálculo

- `consultarMiTrabajo_comoInspectorDevuelveSusPreventivosEIncidencias`
- `consultarMiTrabajo_comoTecnicoDevuelveSusIncidenciasYLasPendientesTrasRechazo`
- `consultarMiTrabajo_comoAdministradorRechazaLaConsulta`
- `consultarResumen_devuelveIndicadoresDesglosesYCargasDeTrabajo`
- `consultarResumen_sinRegistrosDevuelveCerosYListasVacias`
- `consultarRecuentosMensuales_devuelveDoceMesesConElActualYConservaLosMesesVacios`
- `consultarActividad_sinFechasUsaLaSemanaLaboralEnLaZonaConfigurada`
- `consultarActividad_rechazaUnaSolaFechaOUnRangoInvertido`
- `consultarActividad_conRangoExplicitoDevuelveLosDosRecuentosConLimitesInclusivos`
- `consultarTiempoDeCierre_calculaLaMedianaConUnNumeroParOImparDeCierres`
- `consultarTiempoDeCierre_sinCierresDevuelveMedianaNula`
- `consultarIncidenciasPorMaquina_conservaElOrdenEIncluyeMaquinasSinIncidencias`
- `consultarPrevision_separaLasAsignacionesPorElegibilidadYOrdenaLasListas`
- `consultarPrevision_recorreTodasLasPaginasYDevuelveListasVaciasSinCandidatos`
- `consultarCumplimiento_clasificaLosVencimientosYRedondeaElPorcentaje`
- `consultarCumplimiento_excluyeElMesActualYAplicaLosFiltrosDeMaquinaYPlan`

Comprobar los resultados de los métodos públicos del servicio. Fijar la zona horaria
y controlar la fecha de referencia en los casos que dependen de hoy o del mes actual.

En «Mi trabajo», comprobar que se usan el correo y los estados correspondientes,
que solo se rellena el bloque del rol autenticado y que administración se rechaza.
En el resumen, comprobar que la gravedad excluye las incidencias cerradas, que las
resueltas pendientes de revisión siguen contando y que el indicador de gravedad
alta o crítica coincide con la suma de esas dos categorías.

Parametrizar las dos series mensuales y los endpoints que comparten el rango de fechas.
Para un rango explícito, incluir el caso `from == to` y comprobar que la consulta al
repositorio usa el inicio del primer día y excluye el inicio del día siguiente a `to`.
Para la mediana, usar duraciones desordenadas, cubrir números pares e impares y
comprobar la conversión a minutos y el redondeo a dos decimales.

En la previsión, cubrir la elegibilidad anterior a hoy, hoy, el último día del
periodo y el día posterior. Excluir asignaciones cuyo plan o máquina estén inactivos.
En cumplimiento, comprobar los casos de finalización el día de vencimiento, tarde
y sin completar. Verificar el `null` en meses sin vencimientos y los filtros por
máquina y plan por separado y combinados.

## `DashboardControllerTest` · API y permisos

- `consultarMiTrabajo_devuelveElBloqueDelRolYUsaElCorreoDelJwt`
- `consultarMiTrabajo_rechazaPeticionesSinJwtOConRolAdministrador`
- `consultarIndicadoresAdministrativos_devuelveElContratoJsonDeCadaRuta`
- `consultarIndicadoresAdministrativos_exigeJwtYRolAdministrador`
- `consultarActividad_delegaFechasAusentesOUnRangoIsoValido`
- `consultarActividad_rechazaFechasConFormatoInvalido`
- `consultarActividad_conRangoInvalidoDevuelve400ConElMotivo`
- `consultarCumplimiento_delegaFiltrosAusentesOIdsPositivos`
- `consultarCumplimiento_rechazaIdsNoNumericosCeroONegativos`

Parametrizar las rutas administrativas que no cubre `DashboardLocationIntegrationTest`.
Comprobar el cuerpo `data` de cada ruta, `401` sin JWT o con JWT inválido y `403` con
inspector o técnico en rutas administrativas. Para `/me`, cubrir el `200` de ambos
roles y el `403` de administración.

Parametrizar los cuatro endpoints con `from` y `to`. Distinguir fechas ilegibles,
que deben rechazarse antes de invocar el servicio, de un rango inválido rechazado
por el servicio mediante `InvalidDashboardDateRangeException`. En cumplimiento,
comprobar los dos parámetros de filtro y el cuerpo de error de los IDs inválidos.

## `DashboardLocationIntegrationTest` · Máquinas por ubicación y detalle por máquina

- `consultarUbicaciones_devuelveRecuentosSinDuplicarPreventivos`
- `consultarUbicaciones_sinTokenDevuelve401`
- `consultarUbicaciones_conRolNoPermitidoDevuelve403`
- `consultarDetallePorMaquina_devuelvePaginasConLosTotalesDelResumen`
- `consultarDetallePorMaquina_devuelvePaginaVaciaSinRegistros`
- `consultarDetallePorMaquina_rechazaParametrosInvalidos`
- `consultarDetallePorMaquina_exigeAutenticacionYRolAdministrador`

Comprobar el orden de las ubicaciones y los códigos patrimoniales, las máquinas
con ambos recuentos a cero y el grupo con `location: null`. Usar dos incidencias
del mismo preventivo para verificar que cada preventivo solo cuenta una vez.
Comprobar la autorización con administrador, inspector, técnico y petición sin JWT.

Consultar dos páginas de tamaño uno en cada listado y comprobar el orden por ID
descendente y la coincidencia entre `totalElements` y el recuento del resumen.
Probar un ID sin registros y otro inexistente, parámetros inválidos y permisos
en ambas rutas de detalle.

Las consultas de carga del inspector y filtros de cumplimiento se comprueban en
[`PreventiveRepositoryTest`](../preventive/PreventiveRepositoryTest.java). La selección de
incidencias sin actuación de trabajo tras el rechazo se comprueba en
[`IncidentRepositoryTest`](../incident/IncidentRepositoryTest.java). Los DTO se comprueban
a través de los resultados del servicio y del JSON de los endpoints.
