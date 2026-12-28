<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Gestión de usuarios

El módulo gestiona las cuentas, sus roles y los datos necesarios para la autenticación.

## Índice

- [Controlador](#controlador)
- [Modelo y servicio](#modelo-y-servicio)
- [DTO](#dto)
- [Autenticación](#autenticación)
- [Repositorio](#repositorio)
- [Mappers](#mappers)
- [Excepciones](#excepciones)

---

## Controlador

### [UserController.java](../../src/main/java/eus/birtlh/g3/user/controller/UserController.java)

Expone la administración de usuarios bajo `/api/users`, incluidas las búsquedas, el alta, la edición y el restablecimiento de contraseñas. También permite consultar el perfil propio y ofrece a los inspectores un listado de técnicos habilitados para asignar incidencias.

**🧪 Tests.** [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java), [UserFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/user/UserFlowIntegrationTest.java)

- **🔎 Observación y TODO.** Validar `(long) page * size` en los listados paginados y devolver HTTP `400` si supera `Integer.MAX_VALUE`. Un desplazamiento fuera de rango puede acabar en HTTP `500`.


---

## Modelo y servicio

### [User.java](../../src/main/java/eus/birtlh/g3/user/User.java)

Persiste la cuenta de usuario, incluidos el código funcional, el rol, el estado de habilitación y el hash de la contraseña. `UserService` valida los cambios antes de aplicarlos, y la entidad registra las fechas de creación y actualización.

**🧪 Tests.** [UserTest](../../src/test/java/eus/birtlh/g3/user/UserTest.java), [UserRepositoryTest](../../src/test/java/eus/birtlh/g3/user/UserRepositoryTest.java)

- **🔎 Observación y TODO.** Valorar añadir `@Version` a la entidad para detectar ediciones concurrentes de una misma cuenta y evitar que una actualización sobrescriba a la otra.

### [Role.java](../../src/main/java/eus/birtlh/g3/user/Role.java)

Define los roles de administrador, inspector y técnico de mantenimiento. El nombre de cada constante se guarda en la base de datos, se devuelve como código en el catálogo y se usa como autoridad para comprobar permisos.

**🧪 Tests.** [UserSecurityDetailsServiceTest](../../src/test/java/eus/birtlh/g3/user/UserSecurityDetailsServiceTest.java), [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java)

### [UserValidationConstraints.java](../../src/main/java/eus/birtlh/g3/user/UserValidationConstraints.java)

Centraliza los límites de longitud de los datos de usuario. Los DTO y la entidad `User` comparten los máximos de nombre, apellidos y correo. El límite del correo también se reutiliza en el inicio de sesión.

**🧪 Tests**

- [CreateUserRequestTest](../../src/test/java/eus/birtlh/g3/user/dto/CreateUserRequestTest.java)
- [UpdateUserRequestTest](../../src/test/java/eus/birtlh/g3/user/dto/UpdateUserRequestTest.java)
- [ResetUserPasswordRequestTest](../../src/test/java/eus/birtlh/g3/user/dto/ResetUserPasswordRequestTest.java)

### [UserService.java](../../src/main/java/eus/birtlh/g3/user/UserService.java)

Gestiona las búsquedas y el perfil propio, crea cuentas habilitadas y separa la edición del perfil del restablecimiento de contraseña. También decide qué usuarios habilitados puede consultar un inspector y aplica las reglas de protección de cuentas administrativas.

**🧪 Tests.** [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java), [UserFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/user/UserFlowIntegrationTest.java)

- **📌 TODO.** Extraer en el servicio la conversión común de `Page<User>` a `PageResponse<UserResponse>`.
- **🔎 Observación y TODO.** Traducir a HTTP `409` las colisiones del índice único `users_email_key` al persistir el alta o la actualización. La comprobación previa puede dar paso a dos peticiones concurrentes y la que se rechaza al guardar puede acabar en HTTP `500`.
- **🔎 Observación y TODO.** Coordinar en la base de datos el recuento y la actualización cuando se retiran permisos a un administrador habilitado. Dos transacciones concurrentes pueden modificar cuentas distintas y dejar el sistema sin administradores habilitados.


---

## DTO

### [CreateUserRequest.java](../../src/main/java/eus/birtlh/g3/user/dto/CreateUserRequest.java)

Valida los datos del alta antes de que `UserService` compruebe si el correo está en uso, genere el hash de la contraseña y cree la cuenta habilitada. El DTO recorta el nombre, los apellidos y el correo, y convierte el correo a minúsculas antes de validar.

**🧪 Tests.** [CreateUserRequestTest](../../src/test/java/eus/birtlh/g3/user/dto/CreateUserRequestTest.java)

- **🔎 Observación y TODO.** Validar que la contraseña no supere 72 bytes en UTF‑8 con una restricción común para el alta y el restablecimiento. Así la API puede devolver HTTP `400` antes de que BCrypt rechace la entrada.

### [UpdateUserRequest.java](../../src/main/java/eus/birtlh/g3/user/dto/UpdateUserRequest.java)

Recibe los datos que sustituyen el nombre, los apellidos, el correo, el rol y el estado de habilitación del usuario. Normaliza los campos de texto antes de validarlos. El servicio comprueba la unicidad del correo y aplica las reglas de protección de cuentas administrativas.

**🧪 Tests.** [UpdateUserRequestTest](../../src/test/java/eus/birtlh/g3/user/dto/UpdateUserRequestTest.java)

### [ResetUserPasswordRequest.java](../../src/main/java/eus/birtlh/g3/user/dto/ResetUserPasswordRequest.java)

Valida la nueva contraseña que un administrador establece para un usuario. Aplica los mismos requisitos de longitud que el alta y conserva los espacios iniciales y finales. `UserService` utiliza el valor recibido para generar el nuevo hash.

**🧪 Tests.** [ResetUserPasswordRequestTest](../../src/test/java/eus/birtlh/g3/user/dto/ResetUserPasswordRequestTest.java)

- **🔎 Observación y TODO.** Validar que la contraseña no supere 72 bytes en UTF‑8 con una restricción común para el alta y el restablecimiento. Así la API puede devolver HTTP `400` antes de que BCrypt rechace la entrada.

### [UserResponse.java](../../src/main/java/eus/birtlh/g3/user/dto/UserResponse.java)

Representa el perfil que devuelve `/api/users` y también identifica a los usuarios vinculados a preventivos, incidencias y actuaciones. Incluye el rol con su código y descripción, y excluye la contraseña y su hash.

**🧪 Tests.** [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java), [UserFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/user/UserFlowIntegrationTest.java)

- **🔎 Observación.** El perfil incluye el correo, el estado de habilitación y las fechas de alta y actualización. Confirmar qué campos necesita el frontend en preventivos e incidencias antes de valorar un DTO resumido en las respuestas de esos módulos.


---

## Autenticación

### [UserSecurityDetailsService.java](../../src/main/java/eus/birtlh/g3/user/UserSecurityDetailsService.java)

Durante el inicio de sesión, busca la cuenta por el correo que `LoginRequest` ya ha normalizado. Construye el `UserPrincipal` que Spring Security utiliza para comprobar las credenciales y el estado de la cuenta.

**🧪 Tests.** [UserSecurityDetailsServiceTest](../../src/test/java/eus/birtlh/g3/user/UserSecurityDetailsServiceTest.java), [UserFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/user/UserFlowIntegrationTest.java)

### [UserPrincipal.java](../../src/main/java/eus/birtlh/g3/user/UserPrincipal.java)

Adapta un usuario persistido a `UserDetails` durante el inicio de sesión. Proporciona el correo, el hash, el estado de la cuenta y la autoridad del rol. Tras autenticarse, `JwtService` usa el correo como sujeto y el rol para emitir el token.

**🧪 Tests.** [UserSecurityDetailsServiceTest](../../src/test/java/eus/birtlh/g3/user/UserSecurityDetailsServiceTest.java), [UserFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/user/UserFlowIntegrationTest.java)


---

## Repositorio

### [UserRepository.java](../../src/main/java/eus/birtlh/g3/user/repository/UserRepository.java)

Proporciona la búsqueda por correo que usan el inicio de sesión y la consulta del perfil propio. También alimenta los listados administrativos, comprueba si un correo o código ya está en uso y permite localizar o contar usuarios habilitados por rol.

**🧪 Tests.** [UserRepositoryTest](../../src/test/java/eus/birtlh/g3/user/UserRepositoryTest.java)


---

## Mappers

### [UserMapper.java](../../src/main/java/eus/birtlh/g3/user/mapper/UserMapper.java)

Convierte una entidad `User` en el perfil que devuelve la API, tanto en las consultas de usuarios como en las respuestas de preventivos e incidencias. Delega en `RoleMapper` la conversión del rol y deja fuera el hash de la contraseña.

**🧪 Tests.** [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java), [UserFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/user/UserFlowIntegrationTest.java)

### [RoleMapper.java](../../src/main/java/eus/birtlh/g3/user/mapper/RoleMapper.java)

Usa el nombre del enum `Role` como código de API y le asigna una etiqueta en español. La misma conversión se aplica al catálogo de roles y a los perfiles de usuario, así que ambos devuelven el mismo código y la misma etiqueta.

**🧪 Tests.** [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java), [UserFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/user/UserFlowIntegrationTest.java)


---

## Excepciones

### [AdministrativeAccountProtectionException.java](../../src/main/java/eus/birtlh/g3/user/exception/AdministrativeAccountProtectionException.java)

`UserService` la lanza cuando un administrador intenta deshabilitarse o cambiar su propio rol, o cuando una actualización dejaría el sistema sin administradores habilitados. La API devuelve HTTP `409` con el motivo concreto.

**🧪 Tests.** [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java), [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java)

### [EmailAlreadyInUseException.java](../../src/main/java/eus/birtlh/g3/user/exception/EmailAlreadyInUseException.java)

`UserService` la lanza cuando el correo indicado en un alta o una actualización ya pertenece a otro usuario. `GlobalExceptionHandler` devuelve HTTP `409` con el mismo mensaje en ambos casos.

**🧪 Tests.** [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java), [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java)

### [UserAccessDeniedException.java](../../src/main/java/eus/birtlh/g3/user/exception/UserAccessDeniedException.java)

Se lanza cuando el usuario autenticado carece de permiso para consultar usuarios habilitados de un rol concreto o acceder a «Mi trabajo» en el dashboard. `GlobalExceptionHandler` la traduce a HTTP `403`.

**🧪 Tests.** [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java), [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java)

### [UserNotFoundException.java](../../src/main/java/eus/birtlh/g3/user/exception/UserNotFoundException.java)

Se lanza cuando una operación necesita un usuario que no aparece en el repositorio, ya sea el usuario solicitado, el identificado por el JWT o el seleccionado para una asignación. La usan los servicios de usuarios, incidencias y preventivos. `GlobalExceptionHandler` la traduce a HTTP `404` con el mensaje correspondiente.

**🧪 Tests.** [UserServiceTest](../../src/test/java/eus/birtlh/g3/user/UserServiceTest.java), [UserControllerTest](../../src/test/java/eus/birtlh/g3/user/controller/UserControllerTest.java)

</div>
