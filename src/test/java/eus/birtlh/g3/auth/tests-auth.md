# Tests del módulo de autenticación

**41 métodos en el plan**. Los métodos parametrizados pueden cubrir varios casos.

## DTO y validación

### `LoginRequestTest`

- `crearSolicitud_recortaElCorreoYLoConvierteAMinusculas`
- `crearSolicitud_conservaLaContrasenaTalComoSeRecibe`
- `validarSolicitud_admiteUnCorreoConLaLongitudMaximaYUnaContrasenaNoVacia`
- `validarSolicitud_rechazaCorreoAusenteEnBlancoConFormatoInvalidoODemasiadoLargo`
- `validarSolicitud_rechazaLaContrasenaAusenteVaciaOEnBlanco`

Comprobar el campo y el mensaje de validación. El correo se valida tras normalizarlo y el
límite vigente es de 254 caracteres. El login exige una contraseña no vacía ni en blanco.
Para los límites de longitud de las contraseñas nuevas, consultar el [plan de usuarios](../user/tests-user.md).

## `AuthServiceTest` · Inicio de sesión

- `iniciarSesion_autenticaConElCorreoNormalizadoYLaContrasenaRecibida`
- `iniciarSesion_emiteElTokenParaElPrincipalAutenticadoYDevuelveSuValidezEnSegundos`
- `iniciarSesion_correctoLimpiaElRecuentoDelCorreoYLaIp`
- `iniciarSesion_conBloqueoVigente_noAutenticaNiActualizaLosIntentos`
- `iniciarSesion_siSeRechazanLasCredenciales_registraElFalloYNoEmiteUnToken`
- `iniciarSesion_siFallaLaEmisionDelToken_propagaElErrorYConservaElRecuento`

Comprobar el bloqueo antes de autenticar, el uso del principal devuelto por Spring Security
y el tipo `Bearer` en la respuesta. Verificar que se limpia el recuento después de emitir
el token. Parametrizar los rechazos de credenciales para cuenta inexistente, contraseña
incorrecta y cuenta deshabilitada. Si falla la emisión del token, el recuento se conserva.

## Protección de intentos de inicio de sesión

### `LoginProtectionServiceTest`

- `consultarBloqueo_devuelveVacioSinIntentosConIntentosPorDebajoDelLimiteOConBloqueoVencido`
- `registrarFallo_acumulaLosIntentosDelCorreoNormalizadoYLaIp`
- `registrarFallo_mantieneRecuentosIndependientesPorCorreoEIp`
- `registrarFallo_alAlcanzarElLimite_bloqueaYPublicaElEventoConSusDatos`
- `registrarFallo_duranteUnBloqueoVigente_conservaSuFechaYOmiteOtroEvento`
- `registrarFallo_trasVencerLaVentanaIniciaUnNuevoRecuento`
- `registrarFallo_trasVencerElBloqueoIniciaUnNuevoRecuento`
- `registrarExito_eliminaSoloLosIntentosDeLaCombinacionAutenticada`

Preparar entradas de caché con fechas pasadas o futuras para probar la ventana y el bloqueo
sin esperas. Comprobar que un bloqueo vigente conserva su fecha de fin con la ventana de
recuento vigente o vencida. Para cada nuevo bloqueo, comprobar que el evento contiene
el correo normalizado, la IP, la fecha de activación y la fecha de desbloqueo.

### `LoginProtectionConfigurationTest`

- `configurarCache_aplicaElMayorPlazoEntreLaVentanaDeRecuentoYElBloqueo`
- `configurarCache_aplicaElTamanoMaximoConfigurado`

## JWT y seguridad

### `JwtServiceTest`

- `emitirToken_usaElCorreoComoSujetoEIncluyeElRolYElEmisorConfigurado`
- `emitirToken_estableceLaCaducidadSegunLaDuracionConfigurada`

### `JwtConfigurationTest`

- `configurarFirma_aceptaUnaClaveBase64DeAlMenosTreintaYDosBytes`
- `configurarFirma_rechazaUnaClaveNoValidaEnBase64ODemasiadoCorta`
- `validarToken_aceptaUnTokenVigenteEmitidoConLaConfiguracionDePruebas`
- `validarToken_rechazaUnTokenCaducadoODeOtroEmisor`

Comprobar la interoperabilidad del emisor y el validador con la clave del perfil `test`.
Usar una fecha de expiración suficientemente pasada para que la tolerancia de reloj del
validador no afecte al resultado. Comprobar la duración configurada a partir de la diferencia
entre las fechas de emisión y caducidad.

### `JwtRolesConverterTest`

- `convertirRol_devuelveUnaAutoridadConElRolDelToken`
- `convertirRol_devuelveUnaColeccionVaciaSiFaltaElClaim`

Parametrizar el primer caso con los tres roles del dominio. Comprobar que se genera una sola
autoridad con el mismo código que figura en el token.

## `AuthControllerTest` · API

- `iniciarSesion_sinTokenDevuelveElTokenElTipoYLaValidez`
- `iniciarSesion_rechazaUnCuerpoInvalidoSinInvocarElServicio`
- `iniciarSesion_usaLaIpDeCloudflareCuandoLaCabeceraContieneTexto`
- `iniciarSesion_usaLaDireccionRemotaSiLaCabeceraFaltaOEstaEnBlanco`
- `iniciarSesion_conCredencialesInvalidasDevuelveUn401Generico`
- `iniciarSesion_conBloqueoDevuelve429YRetryAfter`
- `iniciarSesion_siFallaLaEmisionDelTokenDevuelve500`

En `POST /api/auth/login`, comprobar `400` para campos inválidos o JSON ilegible y
`401` con «Credenciales no válidas.» cualquiera que sea el motivo del rechazo de credenciales.
Para el `429`, comprobar el cuerpo JSON y que `Retry-After` contiene segundos enteros,
redondeados hacia arriba con un mínimo de uno. Usar fechas controladas o márgenes que
eviten depender del tiempo que tarde la petición. Ante un fallo de emisión, comprobar
el HTTP 500 con un mensaje genérico.

## `AuthFlowIntegrationTest` · Recorrido completo

- `iniciarSesion_conCredencialesValidasPermiteConsultarElPerfilPropio`
- `consultarRutaProtegida_sinTokenOConTokenInvalidoDevuelve401EnJson`
- `consultarRutaAdministrativa_conTokenDeInspectorDevuelve403EnJson`
- `iniciarSesion_trasAlcanzarElLimiteLaSiguientePeticionDevuelve429ConRetryAfter`
- `iniciarSesion_unAccesoValidoAntesDelUmbralReiniciaElRecuento`

Usar el perfil `test`, usuarios persistidos y tokens emitidos por el login. Para el acceso
autenticado, consultar `GET /api/users/me`. Para la denegación por rol, usar una ruta reservada
a administración. Comprobar el mensaje JSON y el estado de los errores de seguridad. En el
bloqueo, la petición que alcanza el límite devuelve `401` y la siguiente devuelve `429`.
Aislar la caché entre pruebas para que el orden de ejecución no afecte al resultado.
Los recorridos de restablecimiento de contraseña y cuenta deshabilitada están en
[UserFlowIntegrationTest](../user/UserFlowIntegrationTest.java).
