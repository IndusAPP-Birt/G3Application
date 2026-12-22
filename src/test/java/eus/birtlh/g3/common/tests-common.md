# Tests del módulo común

**18 métodos propuestos**. Los métodos parametrizados pueden cubrir varios casos.

## `FunctionalCodeGeneratorTest` · Generación de códigos funcionales

- `generarCodigo_conservaElPrefijoYAnadeSieteDigitos`
- `generarCodigo_usaDigitosAsciiConCualquierConfiguracionRegional`
- `generarCodigo_reintentaHastaQueLaConsultaConfirmaUnCodigoDisponible`

Parametrizar el formato con los prefijos vigentes `USR`, `PLN`, `PPA`, `PRV`, `INC`,
`ACT` y `REJ`. Comprobar la configuración regional con un idioma que use otros dígitos
y restaurar la configuración anterior al terminar. Para el reintento, hacer que el
predicado rechace el primer candidato y comprobar que el código devuelto es el que
aceptó. Las comprobaciones de formato admiten cualquier valor que cumpla el contrato.

## DTO de respuesta

### `ApiSuccessResponseTest`

- `crearRespuestaCorrecta_conservaLosDatosYElMensajeYRegistraLaFecha`
- `crearRespuestaCorrecta_admiteUnMensajeNulo`
- `construirRespuestaCorrecta_rechazaLosDatosOLaFechaNulos`

Para comprobar la fecha asignada por la factoría, tomar un instante antes de la llamada
y otro después y comprobar que la fecha queda en ese intervalo.

### `ApiErrorResponseTest`

- `crearErrorGeneral_devuelveElMensajeLaFechaYUnMapaVacio`
- `crearErrorDeValidacion_conservaLosMensajesAgrupadosPorCampo`
- `construirError_copiaElMapaYLasListasYExponeColeccionesInmutables`
- `construirError_rechazaElMensajeElMapaOLaFechaNulos`
- `construirError_rechazaClavesListasOMensajesDeValidacionNulos`

Preparar un mapa mutable con varias listas y varios mensajes para un mismo campo.
Modificar el mapa y las listas originales después de construir la respuesta y comprobar
que los datos devueltos se conservan. Intentar modificar también las colecciones que
devuelve la respuesta para verificar la inmutabilidad del mapa y de cada lista.

## `GlobalExceptionHandlerTest` · Contrato HTTP común

- `validacionDeCuerpoOParametros_devuelve400YConservaLosErroresAgrupados`
- `parametroOmitidoOConFormatoInvalido_devuelve400ConElMensajeCorrespondiente`
- `cuerpoIlegible_devuelve400ConUnMensajeGenerico`
- `metodoNoAdmitido_devuelve405YConservaLaCabeceraAllow`
- `tipoDeContenidoNoAdmitido_devuelve415YConservaLasCabecerasDeSpring`
- `formatoDeRespuestaNoDisponible_devuelve406YConservaLasCabecerasDeSpring`
- `excepcionNoPrevista_devuelve500SinExponerElDetalleInterno`

Usar un controlador de prueba para comprobar cómo Spring MVC aplica el manejador global.
En validación, distinguir el mensaje general del cuerpo inválido del que se devuelve
por parámetros inválidos y comprobar cómo se agrupan los detalles. En los casos
`405`, `415` y `406`, verificar el estado y las cabeceras que Spring aporta en cada
excepción. Para el `406`, comprobar el cuerpo del manejador con una llamada directa
si el `Accept` del cliente impide serializarlo en la respuesta HTTP.

Los errores de negocio y el `429` por bloqueo de login se comprueban en sus suites.
El contrato de las páginas y los catálogos se verifica en las pruebas de sus endpoints.
