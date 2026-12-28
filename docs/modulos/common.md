<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Componentes comunes de la API

El módulo reúne formatos de respuesta, gestión de errores y utilidades compartidas por la aplicación.

## Índice

- [Respuestas de la API](#respuestas-de-la-api)
- [Gestión de errores](#gestión-de-errores)
- [Utilidades y constantes](#utilidades-y-constantes)

---

## Respuestas de la API

### [ApiSuccessResponse.java](../../src/main/java/eus/birtlh/g3/common/dto/ApiSuccessResponse.java)
Define el cuerpo común de las respuestas correctas de la API. El constructor exige los datos y el instante de creación, y admite un mensaje opcional. `success()` asigna el instante actual del servidor.

**🧪 Tests.** [ApiSuccessResponseTest](../../src/test/java/eus/birtlh/g3/common/dto/ApiSuccessResponseTest.java)

### [ApiErrorResponse.java](../../src/main/java/eus/birtlh/g3/common/dto/ApiErrorResponse.java)
Define el cuerpo común de los errores de la API. `error()` devuelve un mensaje general con el mapa vacío y `validation()` añade mensajes agrupados por campo o parámetro. Ambas fábricas asignan el instante actual y el constructor guarda copias inmutables del mapa y sus listas.

**🧪 Tests.** [ApiErrorResponseTest](../../src/test/java/eus/birtlh/g3/common/dto/ApiErrorResponseTest.java), [GlobalExceptionHandlerTest](../../src/test/java/eus/birtlh/g3/common/exception/GlobalExceptionHandlerTest.java)

### [CatalogOptionResponse.java](../../src/main/java/eus/birtlh/g3/common/dto/CatalogOptionResponse.java)
Unifica el formato de los catálogos de roles, estados y severidades. Los mapeadores usan el nombre del valor del enum como `code` y proporcionan una descripción para mostrar en la interfaz.

**🧪 Tests.** [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java), [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)

### [PageResponse.java](../../src/main/java/eus/birtlh/g3/common/dto/PageResponse.java)
Da a los listados paginados un formato común. Devuelve los elementos de la página actual y los totales que necesita el cliente para navegar por los resultados.

**🧪 Tests.** [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java), [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)

- **🔎 Observación.** Una fábrica `from(Page<?> page, List<T> content)` evitaría repetir los metadatos de paginación en los servicios.

---

## Gestión de errores

### [GlobalExceptionHandler.java](../../src/main/java/eus/birtlh/g3/common/exception/GlobalExceptionHandler.java)
Traduce las excepciones de Spring MVC y de la aplicación a respuestas `ApiErrorResponse`. Agrupa los errores de validación, conserva cabeceras como `Allow` y `Retry-After`, y registra los fallos inesperados.

**🧪 Tests.** [GlobalExceptionHandlerTest](../../src/test/java/eus/birtlh/g3/common/exception/GlobalExceptionHandlerTest.java), [AuthControllerTest](../../src/test/java/eus/birtlh/g3/auth/controller/AuthControllerTest.java)

- **📌 TODO.** Extraer un auxiliar privado que construya la respuesta a partir del estado HTTP y el mensaje.
- **📌 TODO.** Adaptar el manejador si se renombra `UserIsNotMaintenanceTechnicianException` a `MaintenanceTechnicianNotEligibleException`.
- **🔎 Observación y TODO.** El manejador genérico puede convertir en `500` el error de una ruta inexistente que llega a Spring MVC. Conservar el `404` para `NoHandlerFoundException` y `NoResourceFoundException`.
- **🔎 Observación y TODO.** El manejador de validación de métodos devuelve siempre `400`. Distinguir la entrada inválida (`400`) del valor de retorno inválido (`500`).
- **🔎 Observación y TODO.** Los fallos internos de autenticación se devuelven como `401`. Tratar `InternalAuthenticationServiceException` como `5xx` y coordinar el cambio con `AuthService`.

---

## Utilidades y constantes

### [FunctionalCodeGenerator.java](../../src/main/java/eus/birtlh/g3/common/FunctionalCodeGenerator.java)
Genera códigos para usuarios, incidencias y preventivos, entre otras entidades. Combina el prefijo recibido con siete dígitos aleatorios y vuelve a generar el código si el repositorio indica que ya está ocupado.

**🧪 Tests.** [FunctionalCodeGeneratorTest](../../src/test/java/eus/birtlh/g3/common/FunctionalCodeGeneratorTest.java)

- **🔎 Observación.** Dos transacciones concurrentes pueden elegir el mismo código antes de guardar. La restricción de unicidad evita el duplicado y el reintento tras una colisión debe gestionarse al persistir.

### [PaginationConstants.java](../../src/main/java/eus/birtlh/g3/common/PaginationConstants.java)
Centraliza los valores que usan los controladores para validar `page` y `size`. Por defecto, la API devuelve la página `0` con hasta `20` elementos. El tamaño permitido va de `1` a `100`.

**🧪 Tests**

- [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java)
- [IncidentControllerTest](../../src/test/java/eus/birtlh/g3/incident/controller/IncidentControllerTest.java)
- [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)

- **📌 TODO.** Usar `int` para `MIN_PAGE` y `MIN_PAGE_SIZE`, por coherencia con `MAX_PAGE_SIZE` y los parámetros de los controladores.

</div>
