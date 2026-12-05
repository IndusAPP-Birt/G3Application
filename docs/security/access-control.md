# G3 — Modelo de control de acceso

**Versión de referencia:** `0.2.0` · Análisis estático; validación automatizada pendiente.

G3 utiliza Spring Security, JWT y control de acceso basado en roles (RBAC), complementado con comprobaciones sobre los recursos en la capa de servicios.

**Consulta rápida:** [Matriz de acceso a endpoints](endpoint-access-matrix.md).

## Roles y responsabilidades

| Rol | Autoridad | Responsabilidad |
|---|---|---|
| Administrador | `ROLE_ADMINISTRATOR` | Usuarios, máquinas, planes, planificación, asignación de inspectores y supervisión global. |
| Inspector | `ROLE_INSPECTOR` | Ejecución de preventivos asignados, comunicación y gestión de incidencias propias. |
| Técnico de mantenimiento | `ROLE_MAINTENANCE_TECHNICIAN` | Reparación de incidencias asignadas. |

Cada usuario dispone de un único rol. No existe jerarquía de roles: el administrador no hereda los permisos operativos del inspector ni del técnico.

## Autenticación y autorización

- Inicio de sesión mediante correo electrónico y contraseña en `POST /api/auth/login`.
- Contraseñas almacenadas mediante BCrypt; cuentas deshabilitadas no pueden autenticarse.
- Los intentos fallidos de inicio de sesión se limitan temporalmente por correo electrónico e IP cliente mediante una caché local Caffeine; un bloqueo devuelve `429` con `Retry-After` y notifica por correo a los administradores habilitados.
- JWT firmado con HS256, emisor `g3`, vigencia configurada de 15 minutos y clave Base64 de al menos 32 bytes decodificados.
- Claims: `iss`, `sub` (correo electrónico), `iat`, `exp` y `role`. `JwtRolesConverter` convierte el rol en autoridad.
- `SecurityConfig` controla el acceso HTTP; los servicios comprueban identidad, asignación, estado y reglas de negocio. Las rutas que no coinciden con las reglas se deniegan mediante `denyAll()`.
- Sesiones `STATELESS`, sin cookies de autenticación; CSRF deshabilitado. Reevaluar esta decisión si cambia el modelo de autenticación.
- Validación de firma, algoritmo, emisor y vigencia del JWT. El token está firmado, no cifrado.

```http
Authorization: Bearer <accessToken>
```

La clave de firma y las credenciales se externalizan y no se versionan. En entornos desplegados se debe utilizar HTTPS.

## Política de acceso a recursos

| Recurso | Regla implementada |
|---|---|
| Usuarios | Gestión exclusiva del administrador; perfil propio disponible para todos los usuarios autenticados. El administrador puede consultar usuarios habilitados de cualquier rol; el inspector solo técnicos de mantenimiento habilitados. |
| Máquinas | Consulta global para todos los roles; modificaciones reservadas al administrador. |
| Planes y asignaciones | Acceso exclusivo del administrador. Activar una asignación exige plan activo y máquina `ACTIVE`; desactivarla siempre está permitida. |
| Preventivos | Consulta global y asignación por administrador; ejecución por inspector asignado. |
| Comunicación de incidencias | Inspector asignado al preventivo en ejecución. |
| Detalle de incidencias | Administrador, inspector comunicador o técnico asignado. |
| Asignación y cierre de incidencias | Inspector comunicador. |
| Reparación de incidencias | Técnico asignado. |
| Incidencias de un preventivo | Consulta global de solo lectura para administrador y cualquier inspector; la gestión permanece limitada al inspector asignado. |

Las consultas personales utilizan el `sub` del JWT. Las condiciones de estado y los permisos por operación se recogen en la [matriz de endpoints](endpoint-access-matrix.md).

## Acceso público y observabilidad

Son públicos el inicio de sesión, `/actuator/health`, Swagger UI y OpenAPI. Actuator expone `health` y `metrics`; las métricas y el índice de Actuator requieren rol administrador. El estado de salud no muestra detalles internos. Swagger no concede acceso a operaciones protegidas.

## Integración con el frontend

- Obtener el perfil mediante `GET /api/users/me` y adaptar la interfaz al rol, la asignación y el estado del recurso.
- Enviar el JWT en la cabecera `Authorization` de cada petición protegida.
- Gestionar la expiración y el cierre de sesión eliminando el token local. No existe refresh token ni revocación en servidor por logout.
- Ante un `401` en una petición protegida, gestionar la pérdida de autenticación; ante un `403`, informar de la falta de permisos sin cerrar automáticamente la sesión. En el inicio de sesión, respetar `429` y su cabecera `Retry-After` antes de permitir otro intento.
- El backend es la autoridad definitiva: ocultar acciones en la interfaz no sustituye la autorización del servidor.

| HTTP | Significado |
|---|---|
| 400 | Validación o requisito funcional incumplido. |
| 401 | Autenticación inválida o ausente. |
| 403 | Rol o autorización sobre recurso insuficiente. |
| 404 | Recurso inexistente. |
| 409 | Conflicto de estado, unicidad o disponibilidad. |
| 429 | Límite temporal de intentos de inicio de sesión superado. |
| 500 | Error interno; respuesta genérica sin trazas. |

## Limitaciones y evolución

No existe invalidación anticipada de JWT ante deshabilitación, cambio de rol o contraseña. Los tokens anteriores pueden conservar acceso hasta su expiración, sujeto a las comprobaciones adicionales de los servicios. La limitación de intentos de inicio de sesión se conserva solo en la memoria de cada instancia: se pierde en reinicios o redeploys y no se comparte entre réplicas. La configuración CORS explícita está pendiente y es necesaria para la integración entre orígenes distintos.

Las mejoras y limitaciones conocidas se gestionan en el [backlog](../backlog.md). El documento describe el comportamiento implementado, no las funcionalidades previstas.

## Referencias y mantenimiento

Fuentes: `SecurityConfig`, `JwtConfiguration`, `JwtProperties`, `JwtRolesConverter`, `LoginProtectionConfiguration`, `LoginProtectionProperties`, `LoginProtectionService`, `LoginTemporarilyBlockedEvent`, `LoginTemporarilyBlockedEmailNotificationListener`, `AuthController`, `AuthService`, `JwtService`, `UserPrincipal`, controladores, servicios, entidades, manejadores de errores y `application*.properties`.

Actualizar este documento y la matriz al modificar permisos, rutas, asignaciones o mecanismos de seguridad. La revisión estática no sustituye las pruebas de autorización ni una auditoría de seguridad.
