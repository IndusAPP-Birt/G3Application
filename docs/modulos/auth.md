<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Autenticación y seguridad de acceso

El módulo gestiona el inicio de sesión, la emisión de tokens JWT y la protección frente a intentos fallidos.

## Índice

- [Controlador](#controlador)
- [Servicios](#servicios)
- [Configuración](#configuración)
- [DTO](#dto)
- [Protección del inicio de sesión](#protección-del-inicio-de-sesión)
- [Evento y excepción](#evento-y-excepción)
- [Manejadores de seguridad](#manejadores-de-seguridad)

---

## Controlador

### [AuthController.java](../../src/main/java/eus/birtlh/g3/auth/controller/AuthController.java)
Expone `POST /api/auth/login`, valida el cuerpo de la petición y delega la autenticación en `AuthService` junto con la IP del cliente. Si el inicio de sesión tiene éxito, devuelve el token, su tipo y su vigencia.

**🧪 Tests.** [AuthControllerTest](../../src/test/java/eus/birtlh/g3/auth/controller/AuthControllerTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

- **🔎 Observación y TODO.** El controlador usa `CF-Connecting-IP` cuando contiene texto. Como esa IP forma parte de la clave del bloqueo, queda por verificar que un proxy de confianza controle la cabecera en cada despliegue que la use.

---

## Servicios

### [AuthService.java](../../src/main/java/eus/birtlh/g3/auth/service/AuthService.java)
Consulta el bloqueo por correo e IP antes de autenticar. Si las credenciales se aceptan, emite el JWT y limpia el recuento. Si se rechazan, registra el fallo y propaga la excepción.

**🧪 Tests.** [AuthServiceTest](../../src/test/java/eus/birtlh/g3/auth/service/AuthServiceTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

- **📌 TODO.** Acotar el `try/catch` a `authenticationManager.authenticate(...)`.
- **🔎 Observación y TODO.** Los errores internos de autenticación pueden incrementar el recuento de fallos y devolver `401`. Excluir `InternalAuthenticationServiceException` del recuento y devolver `5xx` desde `GlobalExceptionHandler`.

### [JwtService.java](../../src/main/java/eus/birtlh/g3/auth/service/JwtService.java)
Emite el JWT tras una autenticación correcta. Usa el correo como sujeto, incorpora el rol que se usará para autorizar peticiones y calcula la caducidad a partir de la configuración. El emisor y el algoritmo `HS256` coinciden con los del decodificador.

**🧪 Tests.** [JwtServiceTest](../../src/test/java/eus/birtlh/g3/auth/service/JwtServiceTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

- **🔎 Observación.** El JWT conserva el rol que tenía el usuario al emitirse. Queda pendiente invalidar los tokens ya emitidos al cambiar el rol o la contraseña, o al deshabilitar la cuenta.

---

## Configuración

### [JwtConfiguration.java](../../src/main/java/eus/birtlh/g3/auth/config/JwtConfiguration.java)
Comprueba al arrancar que la clave configurada sea Base64 válido y tenga al menos 32 bytes una vez decodificada. Registra el codificador que usa `JwtService` para emitir tokens y el decodificador que usa Spring Security para verificar la firma, el emisor y la vigencia.

**🧪 Tests**

- [JwtConfigurationTest](../../src/test/java/eus/birtlh/g3/auth/config/JwtConfigurationTest.java)
- [JwtServiceTest](../../src/test/java/eus/birtlh/g3/auth/service/JwtServiceTest.java)
- [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

### [JwtProperties.java](../../src/main/java/eus/birtlh/g3/auth/config/JwtProperties.java)
Agrupa la configuración `security.jwt` que Spring carga al arrancar. La firma y la verificación comparten la clave y el emisor, y la duración se usa para calcular la caducidad del token y comunicarla al cliente.

**🧪 Tests**

- [JwtConfigurationTest](../../src/test/java/eus/birtlh/g3/auth/config/JwtConfigurationTest.java)
- [JwtServiceTest](../../src/test/java/eus/birtlh/g3/auth/service/JwtServiceTest.java)
- [AuthServiceTest](../../src/test/java/eus/birtlh/g3/auth/service/AuthServiceTest.java)

- **📌 TODO.** Validar al arrancar con `@DurationMin(seconds = 1)` que `accessTokenTtl` dure al menos un segundo. La validación actual solo comprueba que esté presente.

### [JwtRolesConverter.java](../../src/main/java/eus/birtlh/g3/auth/config/JwtRolesConverter.java)
Incorpora el rol del JWT validado a la autenticación para que las reglas `hasAuthority` de `SecurityConfig` puedan aplicarlo. Conserva el valor emitido por `JwtService`, incluido el prefijo `ROLE_`. Si falta el claim, devuelve una colección vacía.

**🧪 Tests.** [JwtRolesConverterTest](../../src/test/java/eus/birtlh/g3/auth/config/JwtRolesConverterTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

- **📌 TODO.** Renombrar la clase a `JwtRoleConverter` y actualizar sus referencias, porque cada token contiene un único rol.

### [LoginProtectionConfiguration.java](../../src/main/java/eus/birtlh/g3/auth/config/LoginProtectionConfiguration.java)
Registra la caché en memoria que `LoginProtectionService` usa para guardar recuentos y bloqueos por correo e IP. Limita su tamaño y usa el mayor de los dos plazos configurados para expirar las entradas desde la última escritura.

**🧪 Tests.** [LoginProtectionConfigurationTest](../../src/test/java/eus/birtlh/g3/auth/config/LoginProtectionConfigurationTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

- **📌 TODO.** Guardar `failureWindow` y `blockDuration` en variables locales para simplificar la comparación.
- **🔎 Observación.** El límite de tamaño puede expulsar entradas antes de que caduquen. Cada instancia mantiene su propio estado y lo pierde al reiniciar. Si se despliegan varias réplicas, queda pendiente compartir los recuentos.

### [LoginProtectionProperties.java](../../src/main/java/eus/birtlh/g3/auth/config/LoginProtectionProperties.java)
Carga al arrancar el umbral de intentos fallidos, la ventana de recuento, la duración del bloqueo y el tamaño máximo de la caché por instancia. Los valores predeterminados son 5 intentos, 15 minutos para cada plazo y 10 000 entradas.

**🧪 Tests.** [LoginProtectionConfigurationTest](../../src/test/java/eus/birtlh/g3/auth/config/LoginProtectionConfigurationTest.java), [LoginProtectionServiceTest](../../src/test/java/eus/birtlh/g3/auth/protection/LoginProtectionServiceTest.java)

- **📌 TODO.** Validar al arrancar con `@DurationMin(seconds = 1)` que `failureWindow` y `blockDuration` duren al menos un segundo. Con valores de cero o negativos pueden dejar de acumularse los fallos o de aplicarse el bloqueo.

---

## DTO

### [LoginRequest.java](../../src/main/java/eus/birtlh/g3/auth/dto/LoginRequest.java)
Recibe las credenciales de `POST /api/auth/login`. El constructor recorta y convierte a minúsculas el correo antes de que `@Valid` compruebe su formato y longitud. La contraseña debe contener texto y se entrega a la autenticación tal como se recibió.

**🧪 Tests.** [LoginRequestTest](../../src/test/java/eus/birtlh/g3/auth/dto/LoginRequestTest.java), [AuthControllerTest](../../src/test/java/eus/birtlh/g3/auth/controller/AuthControllerTest.java)

### [AuthResponse.java](../../src/main/java/eus/birtlh/g3/auth/dto/AuthResponse.java)
Define el objeto `data` que devuelve el inicio de sesión correcto. El cliente usa `accessToken` y `tokenType` para construir la cabecera `Authorization`, y `expiresIn` para conocer la vigencia inicial del token en segundos.

**🧪 Tests.** [AuthControllerTest](../../src/test/java/eus/birtlh/g3/auth/controller/AuthControllerTest.java), [AuthServiceTest](../../src/test/java/eus/birtlh/g3/auth/service/AuthServiceTest.java)

---

## Protección del inicio de sesión

### [LoginProtectionService.java](../../src/main/java/eus/birtlh/g3/auth/protection/LoginProtectionService.java)
Mantiene el recuento de fallos por correo normalizado e IP. Reinicia el recuento al vencer la ventana, activa el bloqueo al alcanzar el umbral y publica un evento cuando se crea un bloqueo. Un inicio de sesión correcto borra la entrada.

**🧪 Tests.** [LoginProtectionServiceTest](../../src/test/java/eus/birtlh/g3/auth/protection/LoginProtectionServiceTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

- **📌 TODO.** Extraer a `shouldStartNewWindow(...)` la condición que reinicia el recuento en `registerFailure()`.
- **🔎 Observación.** Un inicio de sesión que empezó antes de activarse un bloqueo puede borrarlo al completarse mediante `registerSuccess()`. Queda por decidir si debe conservarse el bloqueo en ese caso.

### [LoginAttemptKey.java](../../src/main/java/eus/birtlh/g3/auth/protection/LoginAttemptKey.java)
Identifica la entrada de caché que `LoginProtectionService` consulta, actualiza o elimina. Dos intentos comparten recuento y bloqueo cuando coinciden el correo normalizado y la IP.

**🧪 Tests.** [LoginProtectionServiceTest](../../src/test/java/eus/birtlh/g3/auth/protection/LoginProtectionServiceTest.java)

### [LoginAttempt.java](../../src/main/java/eus/birtlh/g3/auth/protection/LoginAttempt.java)
Guarda en caché el estado acumulado de los intentos fallidos para una combinación de correo e IP. `LoginProtectionService` lo usa para actualizar el recuento y comprobar si hay un bloqueo vigente. Al llegar a `blockedUntil`, el bloqueo deja de considerarse activo.

**🧪 Tests.** [LoginProtectionServiceTest](../../src/test/java/eus/birtlh/g3/auth/protection/LoginProtectionServiceTest.java)

- **📌 TODO.** Renombrar el record a `LoginAttemptState` y actualizar sus referencias para reflejar que guarda el estado acumulado.

---

## Evento y excepción

### [LoginTemporarilyBlockedEvent.java](../../src/main/java/eus/birtlh/g3/auth/event/LoginTemporarilyBlockedEvent.java)
Transporta el correo normalizado, la IP y los instantes de inicio y fin previsto de un nuevo bloqueo. `LoginProtectionService` lo publica y el listener de notificaciones usa esos datos para avisar por correo a los administradores habilitados.

**🧪 Tests.** [LoginProtectionServiceTest](../../src/test/java/eus/birtlh/g3/auth/protection/LoginProtectionServiceTest.java), [LoginTemporarilyBlockedEmailNotificationListenerTest](../../src/test/java/eus/birtlh/g3/notification/auth/LoginTemporarilyBlockedEmailNotificationListenerTest.java)

### [LoginTemporarilyBlockedException.java](../../src/main/java/eus/birtlh/g3/auth/exception/LoginTemporarilyBlockedException.java)
`AuthService` lanza esta excepción al recibir un intento de inicio de sesión con un bloqueo vigente. El manejador global devuelve HTTP `429` y usa `blockedUntil` para calcular la cabecera `Retry-After`.

**🧪 Tests**

- [AuthServiceTest](../../src/test/java/eus/birtlh/g3/auth/service/AuthServiceTest.java)
- [AuthControllerTest](../../src/test/java/eus/birtlh/g3/auth/controller/AuthControllerTest.java)
- [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

---

## Manejadores de seguridad

### [RestAuthenticationEntryPoint.java](../../src/main/java/eus/birtlh/g3/auth/security/RestAuthenticationEntryPoint.java)
Escribe un `401` con el formato de error JSON de la API cuando Spring Security rechaza una petición por falta de un token válido.

**🧪 Tests.** [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java), [SecurityConfigTest](../../src/test/java/eus/birtlh/g3/config/SecurityConfigTest.java)

- **🔎 Observación y TODO.** El `401` omite `WWW-Authenticate`. Añadir `WWW-Authenticate: Bearer` en `commence()` y actualizar su Javadoc.

### [RestAccessDeniedHandler.java](../../src/main/java/eus/birtlh/g3/auth/security/RestAccessDeniedHandler.java)
Cuando Spring Security deniega el acceso a un usuario autenticado, escribe directamente una respuesta HTTP `403` con un `ApiErrorResponse` en JSON UTF‑8 y un mensaje genérico.

**🧪 Tests.** [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java), [SecurityConfigTest](../../src/test/java/eus/birtlh/g3/config/SecurityConfigTest.java)

</div>
