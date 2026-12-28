<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Configuración general de la API

El módulo configura la documentación OpenAPI y las reglas generales de seguridad de la aplicación.

## Índice

- [Documentación de la API](#documentación-de-la-api)
- [Seguridad](#seguridad)

---

## Documentación de la API

### [OpenApiConfig.java](../../src/main/java/eus/birtlh/g3/config/OpenApiConfig.java)

Configura el título de la API y toma la versión de los metadatos de compilación. Declara Bearer JWT como requisito global de OpenAPI, con una excepción para el inicio de sesión definida en `AuthController`. Ordena los grupos de Swagger UI y sitúa `Dashboard` al final de las etiquetas configuradas.

**🧪 Tests.** [OpenApiConfigTest](../../src/test/java/eus/birtlh/g3/config/OpenApiConfigTest.java), [SecurityConfigTest](../../src/test/java/eus/birtlh/g3/config/SecurityConfigTest.java)

---

## Seguridad

### [SecurityConfig.java](../../src/main/java/eus/birtlh/g3/config/SecurityConfig.java)

Configura CORS para `/api/**` y define qué rutas son públicas, cuáles requieren un JWT y cuáles exigen un rol concreto. La cadena funciona sin sesión, conecta los manejadores JSON de `401` y `403`, y deniega las peticiones sin una regla aplicable.

**🧪 Tests.** [SecurityConfigTest](../../src/test/java/eus/birtlh/g3/config/SecurityConfigTest.java), [AuthFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/auth/AuthFlowIntegrationTest.java)

- **🔎 Observación y TODO.** Exponer `Retry-After` mediante CORS para que un frontend de otro origen pueda leer el tiempo de espera del `429` de inicio de sesión.
- **🔎 Observación y TODO.** La regla general de `GET /api/machines/**` permite la lectura del inventario a usuarios autenticados. Confirmar si debe reservarse a administración y, en ese caso, ajustar la regla.

</div>
