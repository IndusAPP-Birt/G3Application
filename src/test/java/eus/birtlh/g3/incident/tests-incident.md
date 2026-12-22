# Tests del módulo de incidencias

**118 métodos propuestos**. Los métodos parametrizados pueden cubrir varios casos.

## `IncidentTest` · Entidad

- `crearIncidencia_iniciaAbiertaYSinTecnicoYConElComunicadorComoResponsable`
- `asignarTecnico_cambiaElEstadoAAsignadaYRegistraLaFecha`
- `reasignarTecnico_conservaElEstadoYLaFechaDeInicio`
- `reasignarInspectorResponsable_conservaElComunicadorOriginalYElTecnico`
- `iniciarIncidencia_cambiaElEstadoAEnProgresoYRegistraLaFecha`
- `resolverIncidencia_registraLaResolucionYLimpiaElRechazoVigente`
- `rechazarResolucion_devuelveLaIncidenciaAEnProgresoYConservaElTecnicoYElInicio`
- `cerrarIncidencia_registraLaFechaDeCierreYConservaLaResolucion`

## `IncidentActionTest` · Entidad

- `crearActuacion_conservaElCodigoElTrabajoLaIncidenciaYElAutor`
- `crearRechazo_conservaElCodigoElMotivoElInspectorYLaFechaDelRechazo`

## Persistencia y consultas

### `IncidentRepositoryTest`

- `guardarIncidencia_asignaIdRegistraLasFechasYConservaElPreventivoYLosInspectores`
- `actualizarIncidencia_persisteElCambioYConservaElCodigoYLaFechaDeCreacion`
- `guardarIncidencia_rechazaUnCodigoFuncionalDuplicado`
- `buscarPorCodigo_encuentraCoincidenciasParcialesSinDistinguirMayusculasYConTotales`
- `listarPorPreventivo_devuelveSoloLasIncidenciasVinculadas`
- `listarPorTecnicoOComunicador_devuelveSoloLasIncidenciasDeLaPersonaIndicada`
- `filtrarPorEstadoOGravedad_devuelveSoloLasIncidenciasQueCumplenElCriterio`
- `consultarAsignadasAlTecnico_aplicaElFiltroAntesDePaginar`
- `consultarComunicadasPorElInspector_incluyeLasTransferidasYAplicaElFiltroElegido`
- `consultarACargoDelInspector_usaElResponsableVigenteYAplicaElFiltroElegido`
- `contarIncidenciasPendientesDeActuacionTrasRechazo_usaElTecnicoElEstadoYLaFechaDelRechazo`

Para los listados personales, parametrizar los casos de listado sin filtro, búsqueda por código y
filtros por estado y gravedad. En el filtro por gravedad, excluir del contenido y del total las
incidencias ajenas con la misma gravedad y las propias con otra gravedad.
En el recuento tras un rechazo, incluir trabajo anterior, del mismo instante y posterior al rechazo.

### `IncidentActionRepositoryTest`

- `guardarActuacion_registraLaFechaYConservaLaFechaExplicitaDeUnRechazo`
- `guardarActuacion_rechazaUnCodigoFuncionalDuplicado`
- `consultarPorIdEIncidencia_excluyeUnaActuacionDeOtraIncidencia`
- `listarHistorial_devuelveActuacionesYRechazosEnOrdenCronologicoAscendente`
- `comprobarActuacionPorTipoYFecha_distingueLaIncidenciaElTipoYElInstanteLimite`
- `buscarActuacionesPorCodigo_encuentraCodigosCompletosYParcialesDeAmbosTipos`
- `buscarActuacionesComoInspector_incluyeComunicadasYACargoSinDuplicarlas`
- `buscarActuacionesComoTecnico_usaLaAsignacionVigenteAntesDePaginar`

En las búsquedas por código, usar al menos dos coincidencias visibles y una excluida. Consultar dos
páginas con `size=1` y comprobar el ID descendente, `totalElements` y `totalPages`. Incluir una
incidencia que el mismo inspector comunicó y sigue gestionando para comprobar que aparece una sola
vez. Para técnicos, incluir una incidencia reasignada cuyo historial conserva actuaciones del
técnico anterior. La visibilidad depende de la asignación vigente.

## DTO y validación

### `CreateIncidentRequestTest`

- `crearSolicitud_recortaLaDescripcionYConservaLaGravedad`
- `validarAlta_admiteUnaDescripcionDeHastaDosMilCaracteresYTodasLasGravedades`
- `validarAlta_rechazaDescripcionAusenteEnBlancoODemasiadoLargaYGravedadAusente`

### `AssignMaintenanceTechnicianToIncidentRequestTest`

- `validarAsignacion_admiteUnIdPositivo`
- `validarAsignacion_rechazaElIdAusenteOCeroONegativo`

### `ReassignResponsibleInspectorRequestTest`

- `validarTraspaso_admiteUnIdPositivo`
- `validarTraspaso_rechazaElIdAusenteOCeroONegativo`

### `RecordIncidentActionRequestTest`

- `crearSolicitud_recortaElTextoDelTrabajoRealizado`
- `validarActuacion_admiteUnTextoDeHastaDosMilCaracteres`
- `validarActuacion_rechazaTextoAusenteEnBlancoODemasiadoLargo`

### `RejectIncidentResolutionRequestTest`

- `crearSolicitud_recortaElMotivoDelRechazo`
- `validarRechazo_admiteUnMotivoDeHastaQuinientosCaracteres`
- `validarRechazo_rechazaMotivoAusenteEnBlancoODemasiadoLargo`

## Mapeadores

### `IncidentMapperTest`

- `convertirIncidencia_devuelveElPreventivoLosInspectoresYElTecnicoSiEstaAsignado`
- `convertirIncidencia_conservaElEstadoLaGravedadYLasFechasDelCiclo`
- `convertirIncidencia_rechazaEntidadesNulasSinIdSinEstadoOSinGravedad`
- `convertirDetalle_conservaElOrdenRecibidoYAdmiteUnHistorialVacio`
- `convertirDetalle_rechazaUnHistorialNuloOConEntradasInvalidas`

### `IncidentActionMapperTest`

- `convertirActuacion_devuelveElCodigoElTrabajoLaFechaYElTecnicoComoAutor`
- `convertirRechazo_devuelveElMotivoYElInspectorComoAutorYDejaElTecnicoSinValor`
- `convertirEntrada_rechazaUnaEntradaNulaOSinId`

### `IncidentStatusMapperTest`

- `convertirEstado_devuelveElCodigoYLaDescripcionDeCadaEstado`
- `convertirEstado_rechazaUnEstadoNulo`

### `IncidentSeverityMapperTest`

- `convertirGravedad_devuelveElCodigoYLaDescripcionDeCadaGravedad`
- `convertirGravedad_rechazaUnaGravedadNula`

## `IncidentServiceTest` · Reglas de negocio

- `obtenerCatalogos_devuelveLosEstadosYGravedadesDefinidos`
- `listarIncidencias_solicitaIdDescendenteYConservaLosMetadatos`
- `buscarIncidenciasPorCodigo_recortaElTextoYConservaLaPaginacion`
- `consultarIncidenciaPorId_devuelveElDetalleConElHistorialCronologico`
- `consultarActuacionPorId_exigeQuePertenezcaALaIncidencia`
- `consultarDetalleYActuacion_aplicaLosPermisosDeLecturaDeLaIncidencia`
- `consultarDetalleYActuacion_fallaSiNoExisteLaIncidenciaOLaCuentaAutenticada`
- `buscarActuacionesPorCodigo_eligeLaConsultaDelRolYRecortaElTexto`
- `buscarActuacionesPorCodigo_devuelveUnaPaginaVaciaSinCoincidenciasVisibles`
- `buscarActuacionesPorCodigo_fallaSiNoExisteLaCuentaAutenticada`
- `listarIncidenciasDeUnPreventivo_compruebaQueExisteYUsaIdDescendente`
- `listarIncidenciasDeUnPreventivo_fallaSiElPreventivoNoExiste`
- `consultarListadosPersonales_usaElSujetoDelJwtYElFiltroDeLaRuta`
- `consultarFiltrosAdministrativos_usaElCriterioSolicitadoEIdDescendente`
- `comunicarIncidencia_generaElCodigoINCYConservaElPreventivoYElInspector`
- `comunicarIncidencia_fallaSiNoExisteElPreventivoOElInspectorAutenticado`
- `comunicarIncidencia_rechazaUnPreventivoAjenoSinAsignarOFueraDeProgreso`
- `asignarTecnico_aUnaIncidenciaAbierta_registraLaAsignacionYPublicaElEvento`
- `reasignarTecnico_enAsignadaOEnProgreso_conservaElEstadoYElInicioYPublicaElEvento`
- `reasignarTecnico_alMismoTecnico_conservaLasFechasYOmiteElEvento`
- `asignarTecnico_rechazaAlInspectorNoResponsableYLosEstadosResueltaYCerrada`
- `asignarTecnico_rechazaUnUsuarioInexistenteDeshabilitadoODeOtroRol`
- `traspasarResponsabilidad_admiteUnaIncidenciaResueltaYConservaElComunicadorYElTecnico`
- `traspasarResponsabilidad_alMismoInspector_omiteElEvento`
- `traspasarResponsabilidad_rechazaAlSolicitanteSinPermisoYLaIncidenciaCerrada`
- `traspasarResponsabilidad_rechazaUnInspectorInexistenteDeshabilitadoODeOtroRol`
- `iniciarIncidencia_pasaDeAsignadaAEnProgresoYRegistraLaFecha`
- `registrarActuacion_guardaElCodigoACTYElTecnicoYConservaElEstadoEnProgreso`
- `operarComoTecnico_rechazaUnTecnicoQueNoEstaAsignadoOLaIncidenciaSinTecnico`
- `operarComoTecnico_rechazaLosEstadosInvalidosParaIniciarRegistrarYResolver`
- `resolverIncidencia_exigeAlMenosUnaActuacionAntesDeLaPrimeraResolucion`
- `resolverIncidencia_trasUnRechazo_exigeUnaActuacionPosteriorAlRechazoVigente`
- `resolverIncidencia_conLaActuacionRequerida_registraLaFechaYLimpiaElRechazoVigente`
- `rechazarResolucion_guardaElMotivoYElAutorYPublicaElMismoCodigoREJDelHistorial`
- `rechazarOCerrarIncidencia_rechazaAlInspectorNoResponsableYLosEstadosDistintosDeResuelta`
- `cerrarIncidencia_pasaDeResueltaACerradaYRegistraLaFecha`

En las pruebas de lectura de detalle, cubrir administrador, comunicador original, inspector
responsable y técnico asignado. Usar cuentas sin relación para comprobar el rechazo de la consulta.
En los listados personales, comprobar que los filtros por código, estado y gravedad usan el correo
del usuario, mantienen el orden por ID descendente y conservan los metadatos de paginación.
En la búsqueda paginada de actuaciones, la falta de coincidencias visibles produce una página
vacía. Comprobar el orden descendente solicitado y los metadatos de la página devuelta por
el repositorio. Para asignación y traspaso, comprobar el responsable o técnico nuevo, el actor
del cambio y si corresponde publicar el evento.

## Controladores

### `IncidentControllerTest`

- `listarCatalogos_devuelveLosCodigosYDescripcionesDeEstadosYGravedades`
- `rutasPaginadas_aplicanLosValoresPredeterminadosYAdmitenTamanosLimite`
- `rutasPaginadas_rechazanParametrosFueraDeRangoONoNumericos`
- `rutasPaginadas_devuelvenContenidoVacioYConservanLosMetadatos`
- `consultarDetalle_devuelveElHistorialDeLaIncidencia`
- `consultarActuacionPorId_devuelveLaEntradaDelHistorialSolicitada`
- `buscarPorCodigo_devuelveLaPaginaDeIncidenciasOActuaciones`
- `buscarPorCodigo_rechazaElTextoOmitidoVacioEnBlancoOSuperiorADiezCaracteres`
- `rutasPersonales_deleganConElSujetoDelJwtYElFiltroDeLaRuta`
- `filtrarPorEstadoOGravedad_rechazaUnParametroOmitidoODesconocido`
- `rutasPorId_rechazanIdsNoPositivosONoNumericos`
- `registrarActuacion_devuelveLaActuacionCreadaYSuUbicacion`
- `rutasDeGestion_devuelvenLaIncidenciaActualizada`
- `rutasDeIncidencias_aplicanLosPermisosDeCadaRol`
- `rutasDeIncidencias_devuelvenElEstadoYElCuerpoDeErrorEsperados`

Parametrizar por ruta y rol, incluido el acceso sin JWT o con JWT inválido. El listado y los
filtros generales son de administrador. `/me` y sus filtros por código, estado y gravedad son
del técnico. `/reported-by-me` y `/managed-by-me` tienen esos mismos filtros y son del inspector.
Comprobar el HTTP 400 si falta `severity` o su valor es desconocido en cualquiera de las tres rutas.
Los catálogos, el detalle y las consultas de actuaciones admiten los tres roles autenticados.
Las operaciones de gestión se prueban con el rol
correspondiente a cada ruta. En la búsqueda de actuaciones, comprobar HTTP 200 para páginas sin
coincidencias. Cubrir HTTP 400 para validación, usuario destinatario inválido o falta de la actuación
requerida, HTTP 403 para permisos sobre la incidencia, HTTP 404 para recursos inexistentes y
HTTP 409 para transiciones incompatibles con el estado vigente.

### `PreventiveIncidentControllerTest`

- `listarIncidenciasDeUnPreventivo_devuelveUnaPaginaConLosMetadatosEsperados`
- `listarIncidenciasDeUnPreventivo_rechazaIdNoPositivoOPaginacionInvalida`
- `comunicarIncidencia_devuelveLaIncidenciaCreadaYLaUbicacionDeSuDetalle`
- `comunicarIncidencia_rechazaElIdOElCuerpoInvalido`
- `rutasDeIncidenciasDeUnPreventivo_aplicanLosPermisosDeCadaRol`
- `rutasDeIncidenciasDeUnPreventivo_devuelvenElEstadoYElCuerpoDeErrorEsperados`

En `GET /api/preventives/{preventiveId}/incidents`, comprobar el acceso de administrador e
inspector, incluso si el inspector no está asignado al preventivo. En el `POST`, comprobar
que solo el inspector puede comunicar y que obtiene HTTP 403 si no es el asignado. Verificar
HTTP 404 para un preventivo inexistente y HTTP 409 al comunicar en un preventivo fuera de progreso.

## `IncidentFlowIntegrationTest` · Recorrido completo

- `inspectorComunicaYTecnicoRepara_hastaCerrarLaIncidenciaConSuHistorial`
- `inspectorRechaza_laIncidenciaRequiereTrabajoPosteriorParaVolverAResolverse`
- `administradorTraspasaLaResponsabilidad_elComunicadorConservaLecturaYElNuevoInspectorGestiona`
- `inspectorConsultaSusListados_distingueLasIncidenciasComunicadasDeLasGestionadas`
- `tecnicoReasignado_pierdeAccesoYElNuevoTecnicoConservaElHistorialDeTrabajo`
- `buscarACTyREJ_porRol_devuelveSoloCoincidenciasVisiblesYCuentaElTotalCorrecto`
- `listarIncidenciasDeUnPreventivo_compruebaElPermisoDeListadoYElDeDetalle`

Usar datos persistidos y JWT emitidos en el perfil `test`. Al rechazar, comprobar que el estado
vuelve a `IN_PROGRESS`, se limpia `resolvedAt` y el historial conserva el rechazo después de la
nueva resolución. Fijar instantes de prueba para distinguir actuaciones anteriores y posteriores
sin depender de esperas. Para la búsqueda por rol, cubrir códigos completos y parciales, páginas
con coincidencias y una búsqueda que solo coincida con entradas de incidencias ajenas.
En los listados por gravedad, comprobar el alcance del inspector tras un traspaso y el del técnico
tras una reasignación. Verificar los ID devueltos y que el total excluye las incidencias de otra
gravedad.
