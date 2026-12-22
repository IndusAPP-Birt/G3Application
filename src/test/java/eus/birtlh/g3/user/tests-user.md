# Tests del módulo de usuarios

**72 métodos**. Los métodos parametrizados pueden cubrir varios casos.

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
- `buscarPorCodigo_devuelveCoincidenciasParcialesPaginadas`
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
- `buscarUsuariosPorCodigo_recortaElFragmentoYConservaLaPaginacion`
- `obtenerUsuarioPorId_fallaSiElUsuarioNoExiste`
- `buscarUsuariosPorCodigo_devuelveUnaPaginaVaciaSinCoincidencias`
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
- `buscarUsuariosPorCodigo_devuelveLaPaginaSolicitada`
- `buscarUsuariosPorCodigo_devuelveUnaPaginaVaciaSinCoincidencias`
- `consultarUsuarioPorId_rechazaUnIdInvalido`
- `buscarUsuariosPorCodigo_rechazaUnFragmentoInvalido`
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
En `GET /api/users/by-code`, comprobar el acceso exclusivo del administrador y el HTTP 400 cuando
se omite el parámetro `code`, está vacío, solo contiene espacios o supera los 10 caracteres.
Comprobar también el HTTP 400 con `page=-1`, `size=0` y `size=101`.

## `UserFlowIntegrationTest` · Recorrido completo

- `administrador_creaConsultaActualizaYRestableceLaContrasenaDeUnUsuario`
- `iniciarSesion_despuesDeRestablecerLaContrasena_aceptaLaNuevaYRechazaLaAnterior`
- `iniciarSesion_rechazaUnaCuentaDeshabilitada`

En el recorrido de alta, buscar al usuario por un fragmento y por el código completo con
`GET /api/users/by-code`. Comprobar que ambas búsquedas devuelven al usuario creado en `data.content`.
