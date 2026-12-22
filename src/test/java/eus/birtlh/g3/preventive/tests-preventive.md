# Tests del módulo de preventivos

**109 métodos propuestos**. Los métodos parametrizados pueden cubrir varios casos.

## Entidades

### `PreventivePlanTest`

- `crearPlan_conservaElCodigoElNombreYLaDescripcionEIniciaActivo`
- `modificarPlan_actualizaLosDatosYLaActivacionSinCambiarElCodigo`

### `PreventivePlanAssignmentTest`

- `crearAsignacion_conservaElPlanLaMaquinaYElCalendarioEIniciaActiva`
- `editarCalendario_reprogramaLaFechaYActualizaElIntervaloYLosDiasDeAviso`
- `calcularPrimeraFechaElegible_restaLosDiasDeAvisoAlVencimiento`
- `avanzarVencimiento_sumaElIntervaloAlVencimientoAnterior`
- `habilitarGeneracion_requiereAsignacionYPlanActivosYMaquinaActiva`

### `PreventiveTest`

- `crearPreventivo_iniciaPendienteYCopiaLosDatosDelPlanYElVencimiento`
- `asignarInspector_registraElInspectorElAdministradorYLaFecha`
- `reasignarInspector_conservaElEstadoElInicioYElTrabajoPrevio`
- `iniciarPreventivo_cambiaAEnProgresoYRegistraLaFecha`
- `registrarTrabajo_actualizaElInformeYConservaElEstado`
- `completarPreventivo_conTrabajoRegistraLaFechaYCambiaACompletado`
- `completarPreventivo_siFaltaTrabajoConservaElEstadoYLaFechaDeFinalizacion`

Usar fechas fijas para el calendario. En la copia del plan, modificar después la plantilla
y comprobar que el preventivo conserva el nombre y la descripción que tenía al generarse.

## Persistencia y consultas

### `PreventivePlanRepositoryTest`

- `guardarPlan_asignaIdYFechasYRechazaUnCodigoDuplicado`
- `buscarPlanesPorCodigo_devuelveCoincidenciasParcialesSinDistinguirMayusculas`
- `buscarPlanesPorNombre_devuelveCoincidenciasParcialesSinDistinguirMayusculas`
- `filtrarPlanesPorActivacion_devuelveSoloLosQueCumplenElCriterio`

### `PreventivePlanAssignmentRepositoryTest`

- `guardarAsignacion_persisteLaPlanificacionYLasRelaciones`
- `guardarAsignacion_rechazaUnCodigoDuplicadoOUnaParejaDePlanYMaquinaDuplicada`
- `buscarAsignacionesPorCodigo_devuelveCoincidenciasParcialesSinDistinguirMayusculas`
- `filtrarAsignacionesPorActivacion_devuelveSoloLasQueCumplenElCriterio`
- `filtrarAsignacionesPorMaquinaOPlan_devuelveSoloLasRelacionadas`

### `PreventiveRepositoryTest`

- `guardarPreventivo_persisteLaAsignacionElVencimientoYLosDatosCopiadosDelPlan`
- `guardarPreventivo_rechazaCodigoDuplicadoOMismaAsignacionYVencimiento`
- `buscarPreventivosPorCodigo_devuelveCoincidenciasParcialesSinDistinguirMayusculas`
- `filtrarPreventivosPorPlanMaquinaEstadoOInspector_devuelveSoloLosRelacionados`
- `listarPreventivosDelInspector_aplicaElCodigoOEstadoAntesDePaginar`
- `listarPreventivosAsignadosPorAdministrador_usaElAdministradorDeLaAsignacionVigente`
- `filtrarPorVencimiento_incluyeLasDosFechasLimite`
- `consultarCumplimientoMensual_respetaLosLimitesDelPeriodoYLosFiltros`
- `contarCargaDeInspectores_separaAsignadosYEnProgresoYExcluyeElResto`

Usar `@DataJpaTest`. Comprobar las restricciones únicas con `flush()`. Para las
búsquedas, incluir coincidencias completas y parciales con distinto uso de mayúsculas.
En los listados del inspector, incluir al menos dos registros propios y uno ajeno que
coincida con el filtro. Consultar páginas de tamaño uno y comprobar orden por ID
descendente, `totalElements` y `totalPages`. Incluir una búsqueda con coincidencias
exclusivamente ajenas y comprobar que la página está vacía y el total es cero.

## DTO y validación

### `CreatePreventivePlanRequestTest`

- `crearSolicitud_recortaElNombreYLaDescripcion`
- `validarSolicitud_aceptaDescripcionAusenteYLongitudesMaximas`
- `validarSolicitud_rechazaNombreAusenteEnBlancoODemasiadoLargoYDescripcionDemasiadoLarga`

### `UpdatePreventivePlanRequestTest`

- `crearSolicitud_recortaLosTextosYConservaLaActivacion`
- `validarSolicitud_rechazaTextosInvalidosOActivacionAusente`

### `CreatePreventivePlanAssignmentRequestTest`

- `validarSolicitud_aceptaIntervaloPositivoYDiasDeAvisoCero`
- `validarSolicitud_rechazaIdentificadoresCalendarioOFechaInvalidos`

### `UpdatePreventivePlanAssignmentRequestTest`

- `validarSolicitud_aceptaLosDosValoresDeActivacionConCalendarioValido`
- `validarSolicitud_rechazaCalendarioInvalidoOActivacionAusente`

### `AssignInspectorToPreventiveRequestTest`

- `validarSolicitud_aceptaUnIdPositivoYRechazaUnoAusenteONoPositivo`

### `RecordPreventiveWorkRequestTest`

- `crearSolicitud_recortaElTrabajoRealizado`
- `validarSolicitud_aceptaLaLongitudMaximaYRechazaTextoAusenteEnBlancoODemasiadoLargo`

Comprobar el campo y el mensaje de validación. En los textos, medir la longitud
después del recorte. Parametrizar los límites de los IDs, el intervalo y los días
de aviso con valores válidos e inválidos.

## Mapeadores

### `PreventivePlanMapperTest`

- `convertirPlan_exponeElCodigoLosTextosLaActivacionYLasFechas`

### `PreventivePlanAssignmentMapperTest`

- `convertirAsignacion_exponeElPlanLaMaquinaElCalendarioYLaActivacion`

### `PreventiveMapperTest`

- `convertirPreventivo_exponeLosDatosCopiadosDelPlanYLaMaquina`
- `convertirPreventivo_conservaElEstadoLasFechasElTrabajoYLosUsuariosAsignados`

### `PreventiveStatusMapperTest`

- `convertirEstado_devuelveElCodigoYLaDescripcionDelCatalogo`
- `convertirEstado_rechazaUnEstadoNulo`

## Servicios y reglas de negocio

### `PreventivePlanServiceTest`

- `crearPlan_generaCodigoPLNYGuardaUnPlanActivo`
- `actualizarPlan_modificaLosDatosYLaActivacionDelPlanExistente`
- `consultarOActualizarPlan_siNoExisteDevuelveElErrorEsperado`
- `listarPlanes_respetaLosFiltrosElOrdenYLosMetadatosDePaginacion`

### `PreventivePlanAssignmentServiceTest`

- `crearAsignacion_generaCodigoPPAYGuardaElPlanLaMaquinaYElCalendario`
- `crearAsignacion_rechazaReferenciasInexistentesOInactivas`
- `crearAsignacion_rechazaUnaParejaDePlanYMaquinaYaAsignadaAunqueEsteDesactivada`
- `actualizarAsignacion_reprogramaElCalendarioYConservaElPlanYLaMaquina`
- `actualizarAsignacion_rechazaLaActivacionConPlanOMaquinaInactivos`
- `actualizarAsignacion_permiteDesactivarConPlanOMaquinaInactivos`
- `consultarOActualizarAsignacion_siNoExisteDevuelveElErrorEsperado`
- `listarAsignaciones_respetaLosFiltrosElOrdenYLosMetadatosDePaginacion`

### `PreventiveServiceTest`

- `listarEstados_devuelveElCatalogoCompleto`
- `listarPreventivos_respetaLosFiltrosElOrdenYLosMetadatosDePaginacion`
- `buscarPreventivos_porCodigoRecortaElTextoEnLaConsultaGeneralYEnMisPreventivos`
- `buscarPreventivos_porVencimientoRechazaUnRangoInvertido`
- `consultarPreventivo_siNoExisteDevuelveElErrorEsperado`
- `asignarInspector_pasaDePendienteAAsignadoYPublicaElEvento`
- `reasignarInspector_publicaElEventoYConservaElEstadoYElTrabajoPrevio`
- `reasignarAlMismoInspector_conservaLosDatosSinPublicarOtroEvento`
- `asignarInspector_rechazaUnPreventivoCompletado`
- `asignarInspector_rechazaUsuarioInexistenteDeOtroRolODeshabilitado`
- `iniciarPreventivo_soloPermitePasarDeAsignadoAEnProgreso`
- `registrarTrabajo_soloPermiteGuardarOCorregirElInformeEnProgreso`
- `completarPreventivo_requiereEstadoEnProgresoYTrabajoRegistrado`
- `ejecutarPreventivo_rechazaAlInspectorNoAsignado`

Comprobar en las asignaciones el código funcional y los datos del evento, incluida
la marca de reasignación. En los rechazos, comprobar que el estado se conserva.
Parametrizar el control de inspector asignado para inicio, registro de trabajo y
finalización, incluyendo un preventivo sin inspector.

### `PreventiveGenerationServiceTest`

- `generarPreventivos_creaUnoPendientePorAsignacionElegibleYAvanzaElVencimiento`
- `generarPreventivos_admiteLaPrimeraFechaElegibleYOmiteElDiaAnterior`
- `generarPreventivos_omitePlanesAsignacionesYMaquinasInactivos`
- `generarPreventivos_recorreTodosLosLotesYDevuelveElTotalGenerado`

Fijar la fecha de referencia con `generatePendingPreventives(LocalDate)`. Comprobar
que se guarda el vencimiento anterior antes de avanzar el calendario. Comprobar que
cada pasada genera a lo sumo un preventivo por asignación elegible.

### `PreventiveGenerationSchedulerTest`

- `ejecutarTareaProgramada_delegaUnaVezEnElServicioDeGeneracion`

## Controladores

### `PreventivePlanControllerTest`

- `listarPlanes_devuelveUnaPaginaYAplicaLosFiltrosDeCodigoNombreYEstado`
- `consultarPlan_devuelveLosDatosO404SiNoExiste`
- `crearPlan_devuelve201ConElPlanYLaCabeceraLocation`
- `actualizarPlan_devuelve200ConLosDatosActualizados`
- `rutasDePlanes_rechazanIdsPaginacionFiltrosOCuerposInvalidos`
- `rutasDePlanes_exigenAutenticacionYRolAdministrador`

### `PreventivePlanAssignmentControllerTest`

- `listarAsignaciones_devuelvePaginasPorCodigoEstadoMaquinaOPlan`
- `consultarAsignacion_devuelveLosDatosO404SiNoExiste`
- `crearAsignacion_devuelve201ConLaAsignacionYLaCabeceraLocation`
- `actualizarAsignacion_devuelve200ConElCalendarioYLaActivacionActualizados`
- `rutasDeAsignaciones_rechazanIdsPaginacionFiltrosOCuerposInvalidos`
- `rutasDeAsignaciones_devuelvenConflictoParaLasReglasDeActivacionOUnicidad`
- `rutasDeAsignaciones_exigenAutenticacionYRolAdministrador`

### `PreventiveControllerTest`

- `generarPreventivos_devuelve200ConElTotalGenerado`
- `listarPreventivos_devuelvePaginasConLosFiltrosAdministrativos`
- `consultarPreventivo_devuelveLosDatosO404SiNoExiste`
- `consultarMisPreventivos_admiteLasRutasDeListadoCodigoYEstado`
- `consultarAsignadosPorMi_usaElAdministradorAutenticado`
- `rutasDePreventivos_rechazanIdsPaginacionFiltrosOCuerposInvalidos`
- `actualizarPreventivo_devuelve200ConLosDatosTrasAsignarIniciarRegistrarOCompletar`
- `actualizarPreventivo_devuelveElErrorSegunLaReglaIncumplida`
- `rutasDePreventivos_aplicanLosPermisosSegunRolYOperacion`

Usar MockMvc y la configuración de seguridad del proyecto. Parametrizar las rutas
de listado y comprobar la página recibida por el servicio y el contenido de `data`.
Verificar HTTP 400 para datos inválidos o trabajo pendiente de registrar, 403 para
un inspector no asignado, 404 para IDs inexistentes y 409 para transiciones o
asignaciones incompatibles. Comprobar HTTP 401 sin autenticación y 403 con rol
incorrecto. El catálogo de estados admite administrador e inspector. Las rutas
`/me` y las operaciones de ejecución se reservan al inspector. La generación,
la asignación de inspector y los listados administrativos requieren administrador.

## `PreventiveFlowIntegrationTest` · Recorrido completo

- `administradorConfiguraLaPlanificacion_elInspectorCompletaElPreventivo`
- `generarPreventivos_avanzaElCalendarioYConservaLosDatosDelPlanOriginal`
- `reasignarPreventivo_cambiaLaVisibilidadYConservaElTrabajoRealizado`
- `buscarPorCodigoFuncional_devuelveCoincidenciasPaginadasParaPlanAsignacionYPreventivo`
- `buscarMisPreventivosPorCodigoOEstado_devuelveSoloLosPropiosYCuentaElTotalCorrecto`
- `completarSinTrabajoRegistrado_devuelveElErrorYConservaElPreventivoEnProgreso`

Usar datos persistidos, perfil `test` y JWT para administrador y dos inspectores.
Mantener desactivado el cron del perfil y controlar las fechas de los datos. En el
recorrido completo, comprobar `PENDING`, `ASSIGNED`, `IN_PROGRESS` y `COMPLETED`.
Tras reasignar, comprobar que el nuevo inspector puede ejecutar el preventivo,
que el anterior obtiene 403 y que el trabajo previo se conserva.

Las rutas de incidencias vinculadas a un preventivo se cubren en el
[plan de incidencias](../incident/tests-incident.md). La entrega de avisos de
asignación se cubre en el [plan de notificaciones](../notification/tests-notification.md).
