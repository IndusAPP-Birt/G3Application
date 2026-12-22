# Tests del módulo de configuración general

**11 métodos propuestos**. Los métodos parametrizados pueden cubrir varios casos.

## `OpenApiConfigTest` · Documento OpenAPI

- `configurarDocumento_devuelveLosMetadatosYLaVersionDeCompilacion`
- `configurarDocumento_declaraBearerAuthComoEsquemaHttpParaJwtYComoRequisitoGlobal`
- `ordenarEtiquetas_respetaElOrdenConfiguradoYColocaLasAdicionalesAlFinal`
- `ordenarEtiquetas_admiteUnaListaVaciaOAusente`

Usar metadatos de compilación con una versión de prueba y comprobar que el documento la
refleja junto con el título y la descripción. Verificar que el requisito global referencia
el mismo esquema `bearerAuth` declarado en los componentes.

Proporcionar las etiquetas conocidas desordenadas e intercalar dos adicionales. Comprobar
el orden de Autenticación, Usuarios, Máquinas, Planes preventivos, Asignaciones de planes
preventivos, Preventivos, Incidencias de preventivos e Incidencias. Las dos etiquetas
adicionales quedan al final y conservan su orden relativo.

## `SecurityConfigTest` · CORS y reglas globales

- `configurarCors_recortaLosOrigenesYOmiteLosValoresVacios`
- `configurarCors_registraMetodosCabecerasYCredencialesSoloParaLaApi`
- `peticionPreviaCors_desdeUnOrigenPermitidoDevuelveLasCabecerasSinJwt`
- `peticionPreviaCors_desdeUnOrigenNoPermitidoDevuelve403SinAutorizarElOrigen`
- `consultarSwaggerYOpenApi_admiteElAccesoSinJwt`
- `consultarActuator_permiteHealthSinJwtYReservaElIndiceYLasMetricasAAdministracion`
- `solicitarUnaRutaSinReglaAplicable_exigeAutenticacionYDeniegaElAccesoConJwt`

Para CORS, usar una lista de orígenes con espacios y entradas vacías. Comprobar
que la configuración se registra bajo `/api/**`, admite `GET`, `POST`, `PUT`
y `OPTIONS`, acepta las cabeceras `Authorization`, `Content-Type` y `Accept`,
expone `Location` y desactiva el envío de credenciales.

Probar con MockMvc una petición previa `OPTIONS` dirigida a una ruta protegida de la API.
Con un origen permitido, comprobar las cabeceras CORS de origen, método y cabeceras
solicitadas. Con un origen ajeno, comprobar HTTP 403 y la ausencia de
`Access-Control-Allow-Origin`.

Para las reglas globales, comprobar el acceso público a `/swagger-ui/index.html`,
`/v3/api-docs` y `/actuator/health`. En el índice y las métricas de Actuator, comprobar
HTTP 200 con administrador, HTTP 401 sin JWT y HTTP 403 con inspector o técnico.
Para una ruta que no coincida con ninguna regla, comprobar HTTP 401 sin JWT y
HTTP 403 con un JWT válido, también para administración.

La [suite de autenticación](../auth/tests-auth.md) cubre el inicio de sesión, la emisión
y validación de JWT y la conversión de roles. Las suites de cada módulo comprueban
los permisos de sus propios endpoints.
