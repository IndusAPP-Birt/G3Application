# Configuración general de la API

### [OpenApiConfig.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/config/OpenApiConfig.java)

**🧪 Tests.** [OpenApiConfigTest](../../src/test/java/eus/birtlh/g3/config/OpenApiConfigTest.java), [SecurityConfigTest](../../src/test/java/eus/birtlh/g3/config/SecurityConfigTest.java)

Configura el título de la API y toma la versión de los metadatos de compilación. Declara Bearer JWT como requisito global de OpenAPI, con una excepción para el inicio de sesión definida en `AuthController`. Ordena los grupos de Swagger UI y sitúa `Dashboard` al final de las etiquetas configuradas.

### [SecurityConfig.java](/Users/kgmarzana/Desktop/birtlh/proyecto/g3/src/main/java/eus/birtlh/g3/config/SecurityConfig.java)

**🧪 Tests.** [SecurityConfigTest](../../src/test/java/eus/birtlh/g3/config/SecurityConfigTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

Configura CORS para `/api/**` y define qué rutas son públicas, cuáles requieren un JWT y cuáles exigen un rol concreto. La cadena funciona sin sesión, conecta los manejadores JSON de `401` y `403`, y deniega las peticiones sin una regla aplicable.

- **🔎 Observación y TODO.** Exponer `Retry-After` mediante CORS para que un frontend de otro origen pueda leer el tiempo de espera del `429` de inicio de sesión.
- **🔎 Observación y TODO.** La regla general de `GET /api/machines/**` permite la lectura del inventario a usuarios autenticados. Confirmar si debe reservarse a administración y, en ese caso, ajustar la regla.
