# Tests del módulo de máquinas

**73 métodos en el plan**. Los métodos parametrizados pueden cubrir varios casos.

## `MachineTest` · Entidad

- `crearMaquina_iniciaElEstadoActivoYConservaLosDatos`
- `crearMaquina_admiteLosCamposOpcionalesNulos`
- `cambiarDatos_actualizaLosCamposEditablesYConservaElCodigoYLaFechaDePuestaEnServicio`
- `corregirCodigoPatrimonial_conservaLosDemasDatosDeLaMaquina`

## `MachineRepositoryTest` · Persistencia y consultas

- `guardarMaquina_asignaIdYRegistraLasFechasIniciales`
- `actualizarMaquina_persisteLosCambiosYConservaLaFechaDeCreacion`
- `guardarMaquina_rechazaUnCodigoPatrimonialDuplicado`
- `guardarMaquina_rechazaUnNumeroDeSerieDuplicado`
- `guardarMaquina_admiteVariasMaquinasSinNumeroDeSerie`
- `buscarPorCodigoPatrimonial_encuentraCoincidenciasParcialesSinDistinguirMayusculas`
- `buscarPorNumeroDeSerie_encuentraCoincidenciasParcialesSinDistinguirMayusculas`
- `buscarPorEstado_devuelveSoloMaquinasDelEstadoSolicitado`
- `comprobarCodigoPatrimonialEnUso_distingueCodigosLibresPropiosYAjenos`
- `comprobarNumeroDeSerieEnUso_distingueNumerosLibresPropiosYAjenos`

En cada búsqueda parcial, guardar dos máquinas coincidentes y una excluida. Consultar dos
páginas con `size=1` y comprobar el ID descendente y los totales en ambas.

## DTO y validación

### `CreateMachineRequestTest`

- `crearSolicitud_recortaLosTextosYNormalizaElCodigoPatrimonialAMayusculas`
- `validarAlta_admiteLasLongitudesLimiteYLosCamposOpcionalesOmitidos`
- `validarAlta_rechazaCamposObligatoriosAusentesOEnBlanco`
- `validarAlta_rechazaLongitudesFueraDeRango`
- `validarFechaDePuestaEnServicio_admiteHoyYFechasPasadasYRechazaFechasFuturas`

### `UpdateMachineRequestTest`

- `crearSolicitud_recortaLosTextosYConservaSusMayusculasYMinusculas`
- `validarActualizacion_admiteLasLongitudesLimiteYLosCamposOpcionalesOmitidos`
- `validarActualizacion_rechazaElNombreAusenteOEnBlancoYLasLongitudesFueraDeRango`
- `validarActualizacion_exigeElEstadoOperativoYAdmiteTodosLosEstadosDefinidos`

### `UpdateAssetCodeRequestTest`

- `crearSolicitud_recortaElCodigoPatrimonialYLoNormalizaAMayusculas`
- `validarCodigoPatrimonial_admiteLasLongitudesLimite`
- `validarCodigoPatrimonial_rechazaValoresAusentesEnBlancoOFueraDeRango`

## Mapeadores

### `MachineMapperTest`

- `convertirMaquina_devuelveSusDatosYElEstadoComoOpcionDeCatalogo`
- `convertirMaquina_conservaLosCamposOpcionalesNulos`
- `convertirMaquina_rechazaUnaMaquinaNulaSinIdOSinEstadoOperativo`

### `MachineStatusMapperTest`

- `convertirEstado_devuelveElCodigoYLaDescripcionDeCadaEstadoOperativo`
- `convertirEstado_rechazaUnEstadoNulo`

## `MachineServiceTest` · Reglas de negocio

- `obtenerEstadosOperativos_devuelveElCatalogoCompleto`
- `obtenerMaquinas_solicitaUnaPaginaOrdenadaPorIdDescendenteYConservaSusMetadatos`
- `obtenerMaquinaPorId_devuelveLosDatosDeLaMaquina`
- `obtenerMaquinaPorId_fallaSiLaMaquinaNoExiste`
- `buscarMaquinasPorCodigoPatrimonial_solicitaLasCoincidenciasPorIdDescendente`
- `buscarMaquinasPorNumeroDeSerie_solicitaLasCoincidenciasPorIdDescendente`
- `buscarMaquinasPorEstado_solicitaUnaPaginaDelEstadoIndicadoOrdenadaPorIdDescendente`
- `crearMaquina_guardaLosDatosYDevuelveLaMaquinaEnEstadoActivo`
- `crearMaquina_sinNumeroDeSerie_omiteLaComprobacionDeUnicidadDelNumero`
- `crearMaquina_rechazaUnCodigoPatrimonialONumeroDeSerieEnUsoSinGuardar`
- `actualizarMaquina_modificaLosDatosYElEstadoYConservaElCodigoYLaFechaDePuestaEnServicio`
- `actualizarMaquina_dejaSinValorLosCamposOpcionalesOmitidos`
- `actualizarMaquina_admiteConservarElNumeroDeSeriePropio`
- `actualizarMaquina_rechazaElNumeroDeSerieDeOtraMaquinaSinModificarLosDatos`
- `corregirCodigoPatrimonial_admiteUnCodigoLibreOElPropioYConservaLosDemasDatos`
- `corregirCodigoPatrimonial_rechazaElCodigoDeOtraMaquinaSinModificarLosDatos`
- `actualizarMaquinaOCorregirSuCodigo_fallaSiLaMaquinaNoExiste`

## `MachineControllerTest` · API

- `listarEstadosOperativos_devuelveLosCodigosYDescripciones`
- `listarMaquinas_usaLaPaginacionPredeterminada`
- `rutasPaginadas_admitenLosTamanosLimiteDePagina`
- `rutasPaginadas_rechazanLosParametrosDePaginacionInvalidos`
- `rutasPaginadas_devuelvenUnaPaginaVaciaCuandoNoHayResultados`
- `consultarMaquinaPorId_devuelveLaMaquinaSolicitada`
- `rutasPorId_rechazanUnIdQueNoSeaUnEnteroPositivo`
- `buscarMaquinasPorCodigoPatrimonial_recortaElTextoYDevuelveLaPaginaSolicitada`
- `buscarMaquinasPorNumeroDeSerie_recortaElTextoYAdmiteUnaPaginaVacia`
- `buscarMaquinasPorCodigoONumeroDeSerie_rechazaElTextoAusenteEnBlancoOFueraDeRango`
- `buscarMaquinasPorCodigoPatrimonial_sinTokenDevuelveNoAutorizado`
- `buscarMaquinasPorCodigoPatrimonial_comoInspectorOTecnicoDevuelveAccesoDenegado`
- `filtrarMaquinasPorEstado_devuelveLasMaquinasDelEstadoSolicitado`
- `filtrarMaquinasPorEstado_rechazaUnEstadoAusenteODesconocido`
- `crearMaquina_devuelveLosDatosDeLaMaquinaCreadaYSuUbicacion`
- `actualizarMaquina_devuelveLaMaquinaActualizada`
- `corregirCodigoPatrimonial_devuelveLaMaquinaConElCodigoActualizado`
- `consultasDeMaquinas_aplicanLosPermisosDeCadaRol`
- `escriturasDeMaquinas_rechazanLasSolicitudesSinTokenODeOtrosRoles`
- `consultarMaquinas_conTokenInvalidoDevuelveNoAutorizado`
- `rutasDeMaquinas_devuelvenElEstadoYElCuerpoDeErrorEsperados`

Comprobar el listado y los filtros por código patrimonial, número de serie y estado con
`size=1` y `size=100`, parámetros fuera de rango o no numéricos y una página vacía que conserve
los totales de la consulta. En el filtro por estado, distinguir el parámetro omitido del código
desconocido.

Para las consultas de listado, detalle, catálogo, número de serie y estado, comprobar el acceso
de los tres roles autenticados y el `401` sin JWT. Para cada escritura,
comprobar el éxito con administrador, `401` sin JWT y `403` con inspector o técnico. Verificar los
cuerpos de error para `400` por datos inválidos, `404` por máquina inexistente y `409` por código
patrimonial o número de serie en uso, según la ruta.

## `MachineFlowIntegrationTest` · Recorrido completo

- `administrador_creaConsultaActualizaYCorrigeElCodigoPatrimonialDeUnaMaquina`
- `administrador_compruebaQueUnConflictoConservaLaMaquinaSinCambios`
- `inspectorOTecnico_consultaMaquinasYRecibeUnErrorAlIntentarModificarlas`
- `inspectorOTecnico_filtraPorNumeroDeSerieYEstadoPeroNoPorCodigoPatrimonial`

Con máquinas persistidas, comprobar para inspector y técnico el HTTP 200 al filtrar por número de
serie o por estado, con un total que incluya solo las coincidencias, y el HTTP 403 al buscar por
código patrimonial.

En el recorrido de administrador, seguir la ubicación devuelta por el alta, actualizar los datos
y buscar la máquina por el código patrimonial corregido. Tras cada conflicto de actualización,
volver a consultar la máquina para comprobar que conserva su código, nombre, número de serie y estado.
