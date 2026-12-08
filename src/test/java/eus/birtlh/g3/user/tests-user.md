# Tests del módulo de usuarios

**70 métodos**. Los métodos paramétrizados pueden cubrir varios casos.

## `UserTest` · Entidad

- `crearUsuario_dejaLaCuentaHabilitadaYConservaLosDatos`
- `crearUsuario_admiteApellidosNulos`
- `deshabilitarUsuario_marcaLaCuentaComoDeshabilitada`
- `habilitarUsuario_rehabilitaLaCuenta`

## `UserRepositoryTest` · Persistencia y consultas

- `guardarUsuario_asignaIdYRegistraLasFechasIniciales`
- `actualizarUsuario_persisteElCambioYConservaLaFechaDeCreacionYElCodigo`
- `guardarUsuario_rechazaUnCorreoDuplicado`
- `guardarUsuario_rechazaUnCodigoFuncionalDuplicado`
- `buscarPorCorreo_encuentraCoincidenciasParcialesSinDistinguirMayusculas`
- `buscarPorEstado_devuelveSoloUsuariosConLaHabilitacionSolicitada`
- `buscarPorRol_incluyeUsuariosHabilitadosYDeshabilitados`
- `buscarPaginaDeHabilitadosPorRol_devuelveSoloLosUsuariosQueCumplenAmbosFiltros`
- `listarHabilitadosPorRol_devuelveSoloLosUsuariosQueCumplenAmbosFiltros`
- `contarHabilitadosPorRol_cuentaSoloLosUsuariosQueCumplenAmbosFiltros`
- `comprobarCorreoEnUso_excluyeAlUsuarioIndicado`

## DTO y validación

### `CreateUserRequestTest`

- `crearSolicitud_recortaNombreYApellidosYNormalizaElCorreo`
- `crearSolicitud_respetaLosEspaciosDeLaContrasena`
- `validarAlta_admiteLasLongitudesLimiteYLosApellidosOmitidos`
- `validarAlta_rechazaLosCamposInvalidos`

### `UpdateUserRequestTest`

- `crearSolicitud_recortaNombreYApellidosYNormalizaElCorreo`
- `validarActualizacion_admiteLasLongitudesLimiteYLosApellidosOmitidos`
- `validarActualizacion_rechazaLosCamposInvalidos`
- `validarActualizacion_exigeElEstadoYAdmiteHabilitarODeshabilitar`

### `ResetUserPasswordRequestTest`

- `crearSolicitud_respetaLosEspaciosDeLaContrasena`
- `validarContrasena_admiteLasLongitudesLimite`
- `validarContrasena_rechazaValoresAusentesEnBlancoOFueraDeRango`

## `UserServiceTest` · Reglas de negocio

- `crearUsuario_generaElCodigoFuncionalYGuardaElHashDeLaContrasena`
- `crearUsuario_rechazaElCorreoDuplicadoSinGuardar`
- `obtenerUsuarioPorCodigo_admiteElPrefijoEnMinusculas`
- `obtenerUsuarioPorId_fallaSiElUsuarioNoExiste`
- `obtenerUsuarioPorCodigo_fallaSiElUsuarioNoExiste`
- `obtenerUsuarioAutenticado_fallaSiElSujetoDelJwtNoIdentificaUnaCuenta`
- `consultarHabilitadosPorRol_comoAdministrador_admiteCualquierRol`
- `consultarHabilitadosPorRol_comoInspector_admiteConsultarTecnicos`
- `consultarHabilitadosPorRol_comoInspector_rechazaConsultarOtrosRoles`
- `actualizarUsuario_modificaElPerfilYConservaElCodigoYLaContrasena`
- `actualizarUsuario_admiteConservarElCorreoPropio`
- `actualizarUsuario_rechazaElCorreoDeOtroUsuarioSinModificarLosDatos`
- `actualizarUsuario_fallaSiNoExisteElUsuarioOSuSolicitante`
- `actualizarUsuario_impideQueUnAdministradorSeDeshabilite`
- `actualizarUsuario_impideQueUnAdministradorCambieSuPropioRol`
- `actualizarUsuario_protegeAlUltimoAdministradorHabilitado`
- `actualizarUsuario_admiteModificarAOtroAdministradorSiQuedaUnoHabilitado`
- `restablecerContrasena_sustituyeElHashYConservaElPerfil`
- `restablecerContrasena_fallaSiElUsuarioNoExiste`

## `UserSecurityDetailsServiceTest` · Principal de autenticación

- `cargarUsuario_devuelveUnPrincipalConSuCorreoRolYEstadoDeHabilitacion`
- `cargarUsuario_siLaCuentaNoExiste_devuelveUnErrorGenericoDeCredenciales`

## `UserControllerTest` · API

- `listarRoles_devuelveLosCodigosYDescripciones`
- `listarUsuarios_ordenaPorIdConLaPaginacionPredeterminada`
- `listarUsuarios_admiteLosTamanosLimiteDePagina`
- `listarUsuarios_rechazaLosParametrosDePaginacionInvalidos`
- `listarUsuarios_devuelveUnaPaginaVaciaCuandoLaPaginaNoTieneResultados`
- `consultarUsuarioPorId_devuelveElPerfilSolicitado`
- `consultarUsuarioPorCodigo_devuelveElPerfilSolicitado`
- `consultarUsuarioPorId_rechazaUnIdInvalido`
- `consultarUsuarioPorCodigo_rechazaUnCodigoInvalido`
- `consultarMiPerfil_devuelveElPerfilPropioParaCualquierRolAutenticado`
- `buscarUsuariosPorCorreo_devuelveCoincidenciasOUnaPaginaVacia`
- `filtrarUsuariosPorEstado_devuelveSoloElEstadoDeHabilitacionSolicitado`
- `filtrarUsuariosPorRol_incluyeUsuariosHabilitadosYDeshabilitados`
- `filtrarHabilitadosPorRol_devuelveSoloLosUsuariosQueCumplenAmbosFiltros`
- `filtrarHabilitadosPorRol_comoInspector_rechazaConsultarOtrosRoles`
- `crearUsuario_devuelveElPerfilCreadoYSuUbicacion`
- `actualizarUsuario_devuelveElPerfilActualizado`
- `restablecerContrasena_devuelveElPerfilSinLaContrasenaNiElHash`
- `rutasDeUsuarios_aplicanLosPermisosDeCadaRol`
- `rutasDeUsuarios_devuelvenElEstadoYElCuerpoDeErrorEsperados`

Parametrizar las dos últimas pruebas por ruta, rol o caso de error, según corresponda.

## `UserFlowIntegrationTest` · Recorrido completo

- `administrador_creaConsultaActualizaYRestableceLaContrasenaDeUnUsuario`
- `iniciarSesion_despuesDeRestablecerLaContrasena_aceptaLaNuevaYRechazaLaAnterior`
- `iniciarSesion_rechazaUnaCuentaDeshabilitada`
