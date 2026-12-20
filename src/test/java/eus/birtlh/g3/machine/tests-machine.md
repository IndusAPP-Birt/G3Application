# Tests del módulo de máquinas

**66 métodos propuestos**. Los métodos parametrizados pueden cubrir varios casos.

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
- `obtenerMaquinas_solicitaUnaPaginaOrdenadaPorIdYConservaSusMetadatos`
- `obtenerMaquinaPorId_devuelveLosDatosDeLaMaquina`
- `obtenerMaquinaPorId_fallaSiLaMaquinaNoExiste`
- `buscarMaquinasPorCodigoONumeroDeSerie_usaLaConsultaCorrespondienteYOrdenaPorId`
- `buscarMaquinasPorEstado_solicitaUnaPaginaDelEstadoIndicadoOrdenadaPorId`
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
- `buscarMaquinasPorCodigoONumeroDeSerie_recortaElTextoYDevuelveLasCoincidencias`
- `buscarMaquinasPorCodigoONumeroDeSerie_rechazaElTextoAusenteEnBlancoOFueraDeRango`
- `filtrarMaquinasPorEstado_devuelveLasMaquinasDelEstadoSolicitado`
- `filtrarMaquinasPorEstado_rechazaUnEstadoAusenteODesconocido`
- `crearMaquina_devuelveLosDatosDeLaMaquinaCreadaYSuUbicacion`
- `actualizarMaquina_devuelveLaMaquinaActualizada`
- `corregirCodigoPatrimonial_devuelveLaMaquinaConElCodigoActualizado`
- `rutasDeMaquinas_aplicanLosPermisosDeCadaRol`
- `rutasDeMaquinas_devuelvenElEstadoYElCuerpoDeErrorEsperados`

Parametrizar las dos últimas pruebas por ruta, rol o caso de error. Cubrir la búsqueda por código patrimonial y las escrituras con el rol de administrador. Comprobar que inspectores y técnicos reciben `403` en la búsqueda por código patrimonial. Cubrir las demás consultas con los tres roles autenticados. Incluir `400` por cuerpos inválidos, `401` sin un JWT válido, `403` por falta de permisos, `404` por máquina inexistente y `409` por código patrimonial o número de serie en uso, según la ruta.

## `MachineFlowIntegrationTest` · Recorrido completo

- `administrador_creaConsultaActualizaYCorrigeElCodigoPatrimonialDeUnaMaquina`
- `administrador_compruebaQueUnConflictoConservaLaMaquinaSinCambios`
- `inspectorOTecnico_consultaYFiltraMaquinasYRecibeUnErrorAlIntentarModificarlas`
