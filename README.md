# G3 — IndusAPP Backend

API REST para la gestión del mantenimiento industrial: planificación de revisiones preventivas, ejecución de trabajos y gestión de incidencias.

Proyecto del Grupo 3 del módulo **1C - Proyecto intermodular de desarrollo de aplicaciones web** (CFGS DAW, BirtLH).

**Estado:** en desarrollo · **Versión:** `0.8.0`

## Funcionalidades

- Gestión de usuarios, roles y activos industriales.
- Definición de planes preventivos y asignación a máquinas.
- Generación automática y manual, asignación y ejecución de preventivos. Un administrador puede ejecutar `POST /api/preventives/generate` sin cuerpo para generar los preventivos elegibles con las mismas reglas que el cron. La respuesta incluye el recuento en `data.generatedCount`, que puede ser `0`.
  Un administrador también puede cambiar el inspector de un preventivo asignado o en curso conservando el trabajo registrado.
- Comunicación, asignación, reparación y cierre de incidencias. El inspector responsable puede cambiar el técnico mientras la incidencia esté asignada o en curso. Un administrador puede transferir la gestión a otro inspector y conservar la autoría original.
  Los inspectores pueden consultar por separado las incidencias que comunicaron y las que tienen a su cargo. La consulta de incidencias a su cargo admite un filtro opcional por estado.
  Los rechazos de resolución se conservan en el historial con un código `REJ`, el motivo, el inspector y la fecha. El correo al técnico y el aviso de Telegram incluyen ese mismo código.
- [Resumen de administración](docs/dashboard.md) mediante `GET /api/dashboard/admin`. Devuelve indicadores de atención, desgloses por estado y gravedad y la carga de trabajo por inspector y técnico.
  La serie de cierres mensuales está disponible en `GET /api/dashboard/admin/incidents/closed-by-month`.
  La actividad semanal de incidencias está disponible en `GET /api/dashboard/admin/incidents/weekly-activity`.
  El tiempo mediano de cierre de incidencias está disponible en `GET /api/dashboard/admin/incidents/closure-time`.
  El recuento de incidencias comunicadas para todas las máquinas está disponible en `GET /api/dashboard/admin/incidents/by-machine`.
  Los totales históricos de preventivos e incidencias por máquina y ubicación están disponibles en `GET /api/dashboard/admin/by-location`.
  El detalle paginado de cada máquina se consulta en `GET /api/preventives/by-machine/{machineId}` y `GET /api/incidents/by-machine/{machineId}`.
  La previsión semanal de generación de preventivos está disponible en `GET /api/dashboard/admin/preventives/generation-forecast`.
  La serie de preventivos completados por mes está disponible en `GET /api/dashboard/admin/preventives/completed-by-month`.
  La actividad semanal de preventivos está disponible en `GET /api/dashboard/admin/preventives/weekly-activity`.
  La actividad semanal, el tiempo de cierre y el recuento por máquina usan la semana laboral actual de lunes a viernes o el rango indicado con `from` y `to`.
  El cumplimiento por mes de vencimiento está disponible en `GET /api/dashboard/admin/preventives/compliance-by-month`, con filtros opcionales por `machineId` y `preventivePlanId`.
- Los inspectores y técnicos de mantenimiento pueden consultar sus recuentos de trabajo asignado en `GET /api/dashboard/me`.
- Notificaciones mediante correo electrónico y Telegram.

## Stack tecnológico

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 LTS |
| Backend | Spring Boot 4.1.1, Spring Web MVC |
| Persistencia | Spring Data JPA, Hibernate, H2 |
| Seguridad | Spring Security, JWT (HS256), BCrypt, Caffeine |
| API | OpenAPI 3.1, Swagger UI, Postman |
| Integraciones | SMTP, Telegram Bot API |
| Observabilidad | Spring Boot Actuator |
| Construcción y despliegue | Maven Wrapper, Docker, Render |
| Testing | JUnit, Mockito, Spring Boot Test |

Las versiones de las dependencias y del artefacto se gestionan en [`pom.xml`](pom.xml).

## Puesta en marcha

### Requisitos

- JDK 21 y Git.
- Conexión a Internet para descargar las dependencias.
- Docker (opcional).

No se requiere instalar Maven ni un servidor de base de datos externo.

### 1. Obtener el código

```bash
git clone https://github.com/IndusAPP-Birt/G3Application.git
cd G3Application
git switch develop
```

`develop` es la rama de desarrollo; `main`, la rama principal y de despliegue.

### 2. Configurar el entorno

Utilizar [`.env.example`](.env.example) como plantilla para configurar las variables de entorno.

| Variable | Requisito / valor predeterminado |
|---|---|
| `JWT_SIGNING_KEY` | Obligatoria. Base64 de al menos 32 bytes. |
| `TELEGRAM_BOT_TOKEN` | Obligatoria. Token del bot. |
| `TELEGRAM_CHAT_ID` | Obligatoria. Chat destinatario. |
| `MAIL_USERNAME` | Necesaria para enviar correo. |
| `MAIL_PASSWORD` | Necesaria para enviar correo. |
| `MAIL_HOST` | `smtp.gmail.com` |
| `MAIL_PORT` | `587` |
| `SPRING_PROFILES_ACTIVE` | `dev` recomendado |
| `PORT` | `8080` |
| `CORS_ALLOWED_ORIGINS` | Orígenes autorizados para la API, separados por comas. Vacío por defecto. |
| `PREVENTIVE_GENERATION_CRON` | `0 0 6 * * *` (todos los días a las 06:00, `-` para desactivar) |
| `PREVENTIVE_GENERATION_ZONE` | `Europe/Madrid` |
| `LOGIN_PROTECTION_MAX_FAILED_ATTEMPTS` | `5` |
| `LOGIN_PROTECTION_FAILURE_WINDOW` | `15m` |
| `LOGIN_PROTECTION_BLOCK_DURATION` | `15m` |
| `LOGIN_PROTECTION_CACHE_MAXIMUM_SIZE` | `10000` |

Generar una clave JWT segura:

```bash
openssl rand -base64 32
```

En Linux/macOS, copiar la plantilla a `.env`, completar sus valores y cargarla en la terminal:

```bash
cp .env.example .env
# Editar .env antes de cargarlo.
set -a
source .env
set +a
```

El archivo debe ser compatible con la sintaxis de la shell y proceder de una fuente de confianza. Spring Boot no carga `.env` automáticamente. En Windows, configurar las variables en PowerShell o en el IDE.

No versionar credenciales, claves ni tokens reales.

### 3. Compilar y ejecutar

| Operación | Linux / macOS | Windows (PowerShell) |
|---|---|---|
| Ejecutar | `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` | `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"` |
| Empaquetar | `./mvnw clean package` | `.\mvnw.cmd clean package` |
| Ejecutar pruebas | `./mvnw test` | `.\mvnw.cmd test` |

También puede ejecutarse el JAR generado:

```bash
java -jar target/g3-0.8.0.jar --spring.profiles.active=dev
```

Desde IntelliJ IDEA, importar `pom.xml`, seleccionar JDK 21 y configurar las variables de entorno de `eus.birtlh.g3.G3Application`. Generar los metadatos de construcción con `./mvnw generate-resources` antes de ejecutar directamente desde el IDE.

### 4. Verificar el arranque

```bash
curl http://localhost:8080/actuator/health
```

La API utiliza H2 en memoria e inicializa los datos mediante `src/main/resources/data.sql`. **Los datos se pierden al reiniciar la aplicación.** Las credenciales de los usuarios iniciales se distribuyen de forma privada al equipo.

Los datos iniciales incluyen una incidencia en `RESOLVED` por técnico y al menos una a cargo de Koldobika para probar el rechazo.

## API y herramientas de integración

| Recurso | Local | Render |
|---|---|---|
| Swagger UI | [Abrir](http://localhost:8080/swagger-ui/index.html) | [Abrir](https://g3application.onrender.com/swagger-ui/index.html) |
| OpenAPI JSON | [Consultar](http://localhost:8080/v3/api-docs) | [Consultar](https://g3application.onrender.com/v3/api-docs) |
| Health check | [Consultar](http://localhost:8080/actuator/health) | [Consultar](https://g3application.onrender.com/actuator/health) |

**Autenticación:** ejecutar `POST /api/auth/login` con `email` y `password`; utilizar `data.accessToken` en la cabecera `Authorization: Bearer <token>` o en el botón **Authorize** de Swagger UI. El JWT tiene una vigencia configurada de 15 minutos. Los fallos repetidos por correo electrónico e IP cliente se limitan temporalmente; durante el bloqueo la API devuelve `429` y la cabecera `Retry-After`, y avisa por correo a los administradores habilitados. Roles: administrador, inspector y técnico de mantenimiento.

**Postman:** importar la [colección G3 API](postman/G3Application.postman_collection.json) y seleccionar el entorno [Local](postman/G3-Local.postman_environment.json) o [Render](postman/G3-Render.postman_environment.json). Configurar `loginEmail` y `loginPassword` y ejecutar el login; la colección almacena el token automáticamente.

## Entornos y despliegue

| Perfil | Finalidad |
|---|---|
| `dev` | Desarrollo local e integración remota. |
| `test` | H2 independiente, credenciales de prueba y generación programada desactivada. |
| `prod` | Producción futura; actualmente utiliza H2 de forma provisional. |

El entorno remoto de integración se aloja en [Render](https://g3application.onrender.com), mediante Docker, desde `main` y con despliegue manual. Utiliza el perfil `dev` previsto y `/actuator/health` como health check. Las variables de entorno se configuran en Render.

Para conectar el frontend de Vercel, configura `CORS_ALLOWED_ORIGINS=https://indus-app-ui.vercel.app`
en el servicio de Render. Indica el esquema y el dominio del frontend, sin rutas ni barras
finales. Tras desplegar, abre la pestaña **Red** del navegador y prueba el inicio de sesión.
La petición `OPTIONS /api/auth/login` debe devolver un estado `2xx` y la cabecera
`Access-Control-Allow-Origin: https://indus-app-ui.vercel.app`. A continuación debe aparecer el
`POST /api/auth/login`.

Para ejecutar Docker localmente, tras preparar `.env`:

```bash
docker build -t g3:0.8.0 .
docker run --rm --name g3 -p 8080:8080 -e PORT=8080 -e SPRING_PROFILES_ACTIVE=dev --env-file .env g3:0.8.0
```

La construcción Docker omite las pruebas. La infraestructura de testing está preparada, pero las pruebas automatizadas están pendientes de implementación.

## Estado y limitaciones

La compilación, ejecución local y autenticación han sido comprobadas. El despliegue remoto ha permitido validar manualmente el flujo de autenticación, incluido el bloqueo temporal de inicio de sesión. Quedan pendientes la persistencia definitiva de producción, las pruebas automatizadas y la validación en Render de la integración con el frontend de Vercel.

Mantener la documentación sincronizada con los cambios del código y no incluir secretos en el repositorio.
