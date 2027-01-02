# Guía de paso a producción de IndusApp

Esta guía registra la preparación del backend para utilizar PostgreSQL en Neon. Cada paso recoge el cambio previsto, su estado y la comprobación que permite cerrarlo.

## Punto de partida

Al iniciar la revisión, el [perfil de producción](../src/main/resources/application-prod.properties) heredaba de la [configuración común](../src/main/resources/application.properties) la conexión a H2 en memoria, la creación y eliminación del esquema (`create-drop`) y la carga automática de [datos de demostración](../src/main/resources/data.sql). El [proyecto Maven](../pom.xml) incluía H2 y todavía requería el driver de PostgreSQL.

## Paso 1. Preparar el perfil de producción para PostgreSQL

**Estado:** completado en local el 30 de diciembre de 2026. La compilación terminó correctamente, Maven resolvió PostgreSQL 42.7.13 con alcance `runtime` y los 10 casos de `MachineRepositoryTest` pasaron con H2. Se revisaron las cinco propiedades de producción.

**Objetivo:** que el perfil `prod` utilice una conexión explícita y compruebe el esquema existente. Desarrollo y pruebas seguirán utilizando H2.

### 1.1. Añadir el driver PostgreSQL

En [pom.xml](../pom.xml), dentro de `<dependencies>`, insertar este bloque justo después de la dependencia de H2. Maven toma la versión del proyecto padre de Spring Boot.

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

### 1.2. Configurar la conexión y la inicialización de producción

En [application-prod.properties](../src/main/resources/application-prod.properties), conservar las dos primeras líneas de inspecciones del IDE y sustituir el comentario provisional que empieza por `# Perfil de producción.` por este bloque.

```properties
# Conexión a PostgreSQL
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# Comprobación del esquema y carga de datos
spring.jpa.hibernate.ddl-auto=validate
spring.sql.init.mode=never
```

Al desplegar, configurar en el entorno del backend `SPRING_PROFILES_ACTIVE=prod` y proporcionar `DB_URL` (URL JDBC que empieza por `jdbc:postgresql://`), `DB_USERNAME` y `DB_PASSWORD`. Los valores reales se configurarán cuando esté disponible Neon. La configuración de H2 está en los perfiles [dev](../src/main/resources/application-dev.properties) y [test](../src/test/resources/application-test.properties).

Con `validate`, Hibernate necesita que las tablas ya existan. Con `never`, Spring omite la ejecución automática de `data.sql`.

### 1.3. Comprobar el cambio

Desde la raíz del proyecto, ejecutar con Java 21:

```bash
./mvnw clean compile
./mvnw dependency:tree -Dincludes=org.postgresql:postgresql
./mvnw -Dtest=MachineRepositoryTest test
```

La compilación debe terminar con `BUILD SUCCESS`. El árbol de dependencias debe mostrar el driver PostgreSQL con alcance `runtime`. La prueba de repositorio activa el perfil `test` y debe pasar con H2. Revisar además que las cinco propiedades del apartado 1.2 estén en el perfil `prod` y que las tres referencias a variables estén escritas sin valor por defecto. Estos comandos comprueban la preparación local; la conexión y la validación del esquema se comprobarán en el despliegue.

**Criterio de cierre:** verificar que el proyecto compila con el driver, que el perfil `prod` exige las variables de conexión y que la configuración efectiva de producción usa `validate` y `never`. Comprobar también que el perfil de pruebas sigue utilizando H2. La conexión real a Neon y la creación inicial del esquema tendrán su propia verificación.

## Paso 2. Comprobar el acceso a Neon desde el equipo local

**Estado:** completado el 30 de diciembre de 2026. La consulta ejecutada desde el Mac con `psql` devolvió una fila: base `neondb`, servidor PostgreSQL `18.7 (70668ff2)`. La sesión utilizó TLS 1.3.

La comprobación se realiza desde un cliente PostgreSQL con el host, la base de datos, el usuario y la contraseña facilitados. El host identifica el endpoint de Neon. Si se ha recibido una URL, el nombre de la base aparece después del host y antes de los parámetros de conexión.

1. Desde el terminal, comprobar que el cliente está disponible con `psql --version`.
2. Sustituir los tres marcadores del comando por los datos facilitados. Conservar el host completo y los parámetros de conexión facilitados por Neon. El siguiente ejemplo exige TLS. Introducir la contraseña cuando la solicite el cliente.

```bash
psql "host=HOST_NEON port=5432 dbname=NOMBRE_BD user=USUARIO sslmode=require channel_binding=require" -W
```

3. En el indicador de PostgreSQL, ejecutar la consulta. Se puede continuar en la misma sesión para el paso 3.

```sql
SELECT current_database() AS base_de_datos,
       current_setting('server_version') AS version_postgresql;
```

**Criterio de cierre:** la consulta devuelve una fila con la base y la versión de PostgreSQL. Registrar el resultado en esta guía. Las credenciales se conservan fuera del repositorio. La comprobación de Spring Boot y del esquema corresponde a un paso posterior.

## Paso 3. Identificar las tablas existentes

**Estado:** completado. La consulta devolvió ocho tablas en `public`.

- Usuarios y máquinas: `users`, `machines`.
- Preventivos: `preventive_plans`, `preventive_plan_assignments`, `preventives`.
- Incidencias: `incidents`, `incident_actions`.
- Historial de migraciones: `flyway_schema_history`.

En la misma sesión de `psql`, ejecutar esta consulta de solo lectura para listar las tablas visibles para el usuario conectado en los esquemas de aplicación:

```sql
SELECT table_schema, table_name
FROM information_schema.tables
WHERE table_type = 'BASE TABLE'
  AND table_schema <> 'information_schema'
  AND table_schema !~ '^pg_'
ORDER BY table_schema, table_name;
```

El inventario confirma que la base ya contiene tablas de la aplicación. La compatibilidad de sus columnas y restricciones con el backend queda pendiente de comprobar.

## Paso 4. Consultar el historial de Flyway

**Estado:** completado. Neon registra dos entradas correctas en este orden.

| Orden | Versión | Tipo | Registro |
|---|---|---|---|
| 1 | 0 | BASELINE | Punto de partida del esquema existente |
| 2 | 1 | SQL | `V1__adaptar_historial_de_incidencias.sql` |

Desde la misma sesión de `psql`, consultar qué entradas contiene el historial antes de decidir si hace falta una migración.

```sql
SELECT installed_rank, version, description, type, script, success
FROM public.flyway_schema_history
ORDER BY installed_rank;
```

**Criterio de cierre:** registrar las entradas en orden de aplicación, su tipo y su resultado, o indicar que la tabla está vacía.

**Verificación de la V1.** El checksum de la [migración del repositorio](../src/main/resources/db/migration/V1__adaptar_historial_de_incidencias.sql) coincide con el registrado por Flyway en Neon: `1373031023`.

## Paso 5. Comprobar la estructura de `incident_actions` en Neon

**Estado:** completado. Las siete columnas y los índices coinciden con la entidad. La restricción de `action_type` admite los dos valores previstos en la V1. La clave foránea de `recorded_by_id` conserva en su nombre la referencia histórica a `performed_by_technician_id`, pero su definición enlaza correctamente con `users(id)`. La de `incident_id` enlaza con `incidents(id)`.

Desde el indicador de `psql`, ejecutar este comando de solo lectura para consultar las columnas, índices y restricciones de la tabla modificada por la V1:

```text
\d public.incident_actions
```

**Criterio de cierre:** comprobar que `recorded_by_id` sustituyó a `performed_by_technician_id` y referencia a `users`, y que `action_type` es `varchar(255) NOT NULL` con una restricción que admite únicamente `WORK_PERFORMED` y `RESOLUTION_REJECTED`. Contrastar el resultado con la [migración V1](../src/main/resources/db/migration/V1__adaptar_historial_de_incidencias.sql) y la [entidad IncidentAction](../src/main/java/eus/birtlh/g3/incident/IncidentAction.java).

## Paso 6. Comprobar la estructura de `incidents` en Neon

**Estado:** completado. Las 17 columnas, su nulabilidad, la clave primaria y los tres índices declarados concuerdan con la entidad. Las dos restricciones de comprobación admiten las cuatro gravedades y los cinco estados del modelo. Las cuatro claves foráneas enlazan con el preventivo y los usuarios previstos. La referencia entrante desde `incident_actions` se verificó en el paso 5.

Desde la misma sesión de `psql`, consultar la tabla a la que pertenece cada actuación:

```text
\d public.incidents
```

Comparar las columnas, su nulabilidad, los índices y las relaciones con la [entidad Incident](../src/main/java/eus/birtlh/g3/incident/Incident.java). Registrar las diferencias que afecten al funcionamiento del backend.

## Paso 7. Comprobar la estructura de `preventives` en Neon

**Estado:** completado. Las 14 columnas coinciden en tipo, longitud y nulabilidad con la entidad. La restricción de estado admite los cuatro valores de `PreventiveStatus`. Se verificaron la clave primaria, los tres índices declarados y las tres claves foráneas. El índice único sobre `(preventive_plan_assignment_id, due_date)` impide generar dos preventivos para la misma asignación y fecha de vencimiento.

En la misma sesión de `psql`, consultar la definición del preventivo al que se vincula cada incidencia:

```text
\d public.preventives
```

Contrastar las columnas, restricciones e índices con la [entidad Preventive](../src/main/java/eus/birtlh/g3/preventive/Preventive.java).

## Paso 8. Comprobar la estructura de `preventive_plan_assignments` en Neon

**Estado:** completado. Las diez columnas son obligatorias y sus tipos coinciden con la entidad. La clave primaria es `id`; tanto el código de asignación como el par `(preventive_plan_id, machine_id)` son únicos. Las claves foráneas apuntan a `preventive_plans(id)` y `machines(id)`, y `preventives` referencia la asignación.

Desde la misma sesión de `psql`, consultar la tabla que vincula cada plan con la máquina y su calendario:

```text
\d public.preventive_plan_assignments
```

Comparar las columnas, los índices y las claves foráneas con la [entidad PreventivePlanAssignment](../src/main/java/eus/birtlh/g3/preventive/PreventivePlanAssignment.java).

## Paso 9. Comprobar la estructura de `preventive_plans` en Neon

**Estado:** completado. Las siete columnas coinciden con la entidad. El código es obligatorio, único y de hasta 10 caracteres; el nombre es obligatorio y admite hasta 150. La descripción es opcional y admite hasta 1.000 caracteres. Se confirmó que `preventive_plan_assignments.preventive_plan_id` referencia la clave primaria del plan.

Desde la misma sesión de `psql`, consultar la tabla de planes:

```text
\d public.preventive_plans
```

Contrastar las columnas, su nulabilidad y la unicidad del código con la [entidad PreventivePlan](../src/main/java/eus/birtlh/g3/preventive/PreventivePlan.java).

## Paso 10. Comprobar la estructura de `machines` en Neon

**Estado:** completado. Las once columnas coinciden en tipo, longitud y nulabilidad con la entidad. El código patrimonial es obligatorio y único. El número de serie es opcional y único cuando se informa. La restricción de estado admite `ACTIVE`, `INACTIVE` y `RETIRED`. La clave foránea de `preventive_plan_assignments.machine_id` referencia a `machines.id`.

Desde la misma sesión de `psql`, consultar la definición del inventario de máquinas:

```text
\d public.machines
```

Comparar las columnas, los índices y las restricciones con la [entidad Machine](../src/main/java/eus/birtlh/g3/machine/Machine.java).

## Paso 11. Comprobar la estructura de `users` en Neon

**Estado:** completado. Las diez columnas coinciden en tipo, longitud y nulabilidad con la entidad. Solo `last_name` admite nulos. Los índices garantizan por separado la unicidad de `user_code` y `email`. La restricción `users_role_check` admite los tres valores de `Role`. Las seis referencias entrantes desde `incident_actions`, `incidents` y `preventives` apuntan a `users(id)`.

En la misma sesión de `psql`, consultar la definición de la última tabla de la aplicación:

```text
\d public.users
```

Contrastar las columnas, los índices y los roles permitidos con la [entidad User](../src/main/java/eus/birtlh/g3/user/User.java) y la [enumeración Role](../src/main/java/eus/birtlh/g3/user/Role.java).

**Cierre de la revisión del esquema.** Se han contrastado las siete tablas de la aplicación con las entidades JPA. La comprobación desde Spring Boot se recoge en el paso 12.

## Paso 12. Validar el esquema de Neon desde Spring Boot

**Estado:** completado el 31 de diciembre de 2026. En el arranque local con Java 26.0.2.1 y el perfil `prod`, Hikari abrió una conexión PostgreSQL a `neondb/public` (18.7). Hibernate completó la validación e inicializó JPA. El registro confirmó `Started G3Application`.

Salir de `psql` con `\q`. Desde la raíz del proyecto, ejecutar este bloque en zsh. Introducir la URL JDBC de Neon con sus parámetros TLS, el usuario y la contraseña cuando el terminal los solicite. Usar una URL sin credenciales incrustadas. El paréntesis limita las variables a esta ejecución.

```zsh
(
  read -r 'DB_URL?URL JDBC de Neon: '
  read -r 'DB_USERNAME?Usuario de Neon: '
  read -rs 'DB_PASSWORD?Contraseña de Neon: '
  echo
  export DB_URL DB_USERNAME DB_PASSWORD
  export SPRING_PROFILES_ACTIVE=prod PREVENTIVE_GENERATION_CRON='-'
  export SERVER_ADDRESS=127.0.0.1 SERVER_PORT=0
  export JWT_SIGNING_KEY="$(openssl rand -base64 32)"
  export TELEGRAM_BOT_TOKEN=prueba-local TELEGRAM_CHAT_ID=0
  ./mvnw spring-boot:run
)
```

Este arranque utiliza la configuración de persistencia del perfil `prod`: Hibernate valida el esquema y Spring omite `data.sql`. La generación programada está desactivada y el servidor escucha en un puerto local libre. La clave JWT efímera y los valores de Telegram sirven solo para esta comprobación.

**Criterio de cierre:** comprobar en el registro que se activa `prod`, que la conexión corresponde a PostgreSQL y que aparece `Started G3Application`. Detener con **Ctrl+C**. Si falla, conservar el primer error relevante y su causa, ocultando las credenciales.

## Paso 13. Desactivar la consola H2 en producción

**Estado:** completado el 31 de diciembre de 2026. En el segundo arranque local con DevTools y el perfil `prod`, la aplicación inició con PostgreSQL 18.7 en `neondb/public` y desapareció el mensaje `H2 console available`.

Añadir la siguiente propiedad a [application-prod.properties](../src/main/resources/application-prod.properties):

```properties
spring.h2.console.enabled=false
```

Repetir el arranque local del paso 12. Comprobar que la aplicación arranca con PostgreSQL y que desaparece el mensaje `H2 console available`. Finalizar con **Ctrl+C**.

Se mantienen habilitados Swagger UI y el documento OpenAPI en el perfil `prod` para poder consultar la API. Los avisos de SpringDoc reflejan esta decisión.

## Paso 14. Comprobar la respuesta HTTP de salud

**Estado:** completado el 31 de diciembre de 2026. Tras arrancar el backend local con el perfil `prod` y las credenciales SMTP, `GET /actuator/health` devolvió HTTP `200` y estado global `UP`.

En el primer intento, el endpoint devolvió HTTP `503` y estado `DOWN`. El registro identificó la causa: `MailHealthIndicator` recibió una `AuthenticationFailedException` por falta de contraseña SMTP.

Con el proceso local del paso 12 en ejecución, localizar el puerto en la línea `Tomcat started on port`. Si se detuvo el proceso, repetir el arranque del paso 12 y usar el nuevo puerto. Desde una segunda terminal, consultar el endpoint público de salud. Sustituir `51002` por el puerto del arranque actual:

```bash
curl -i --max-time 20 http://127.0.0.1:51002/actuator/health
```

**Criterio de cierre:** recibir HTTP `200` y el estado global `UP`. Si se recibe `503` o `DOWN`, revisar los indicadores de salud en el registro del backend antes de atribuir el fallo a una dependencia concreta.

Para repetir la prueba, detener el proceso con **Ctrl+C**. En el bloque zsh del paso 12, añadir estas líneas justo antes de `./mvnw spring-boot:run`. Introducir las credenciales de la cuenta de envío del proyecto:

```zsh
read -r 'MAIL_USERNAME?Usuario SMTP: '
read -rs 'MAIL_PASSWORD?Contraseña SMTP: '
echo
export MAIL_USERNAME MAIL_PASSWORD
```

La configuración predeterminada usa `smtp.gmail.com` y el puerto `587`. Si el proyecto utiliza otro servidor, proporcionar también `MAIL_HOST` y `MAIL_PORT` en el mismo bloque. Repetir el `curl` con el puerto HTTP del nuevo arranque. Esta prueba comprueba la conexión SMTP; la entrega de mensajes se verifica por separado.

## Paso 15. Comprobar Swagger UI y OpenAPI

**Estado:** completado el 31 de diciembre de 2026. Swagger UI cargó correctamente en el navegador durante el arranque local con el perfil `prod`. El registro de SpringDoc confirmó la inicialización de OpenAPI en 691 ms.

Con el mismo proceso del paso 14 en ejecución, abrir `http://127.0.0.1:51071/swagger-ui/index.html` en el navegador. Si se ha reiniciado la aplicación, usar el puerto del nuevo arranque.

**Criterio de cierre:** Swagger UI carga el documento OpenAPI y muestra el título **G3 — API de IndusAPP** y los grupos de operaciones sin solicitar inicio de sesión. Basta con visualizar la página. Si aparece un error de carga, abrir `http://127.0.0.1:51071/v3/api-docs` en el mismo puerto para comprobar la respuesta del documento.

## Paso 16. Comprobar el inicio de sesión con una cuenta de IndusApp

**Estado:** completado. El inicio de sesión desde Swagger UI con el perfil `prod` y Neon devolvió la respuesta de éxito del controlador (HTTP `200`), con un token de tipo `Bearer` y una vigencia de 900 segundos (15 minutos).

Con la aplicación local del paso 15 en ejecución, abrir `POST /api/auth/login` en Swagger UI y pulsar **Try it out**. En los campos `email` y `password`, introducir las credenciales de una cuenta habilitada de IndusApp que exista en Neon. Pulsar **Execute**. Las credenciales de PostgreSQL pertenecen a la conexión del backend y son independientes de las cuentas de la aplicación.

**Criterio de cierre:** recibir HTTP `200` y comprobar que la respuesta contiene un `accessToken` con valor, `tokenType` igual a `Bearer` y un `expiresIn` positivo en segundos. Registrar solo el estado HTTP, el tipo y la vigencia; mantener la contraseña y el token fuera de la guía.

## Paso 17. Verificar la consulta protegida del perfil propio

**Estado:** completado el 31 de diciembre de 2026 según la comprobación local. La consulta autenticada devolvió el perfil de la cuenta utilizada y el mensaje «Perfil obtenido correctamente».

1. Abrir Swagger UI en el puerto del arranque actual. Si hay una autorización guardada, retirarla con **Authorize → Logout**. Ejecutar `GET /api/users/me` sin token y comprobar que devuelve HTTP `401`.
2. Iniciar sesión con `POST /api/auth/login` en la instancia actual. En **Authorize**, pegar únicamente el valor de `accessToken`, sin comillas ni prefijo `Bearer`, y confirmar la autorización.
3. Repetir `GET /api/users/me`. Comprobar que devuelve HTTP `200` y que el perfil corresponde a la cuenta utilizada. Al terminar, retirar el token de Swagger UI con **Authorize → Logout**.

**Criterio de cierre:** verificar localmente ambos códigos HTTP y la identidad del perfil. Basta con registrar el resultado, sin copiar el JWT ni los datos personales.

## Paso 18. Comprobar los permisos del administrador en el dashboard

**Estado:** completado el 31 de diciembre de 2026. Con la misma sesión de administrador, `GET /api/dashboard/admin` devolvió HTTP `200` con el resumen y `GET /api/dashboard/me` devolvió HTTP `403` con el mensaje «No tienes permisos para acceder a este recurso».

En Swagger UI, autorizar la sesión con un JWT vigente de la cuenta administradora y utilizar el mismo token para las dos consultas de lectura:

| Petición | Resultado esperado |
|---|---|
| `GET /api/dashboard/admin` | HTTP `200` con el resumen de administración. |
| `GET /api/dashboard/me` | HTTP `403`. El resumen de trabajo personal está reservado a inspectores y técnicos de mantenimiento. |

**Criterio de cierre:** verificar ambos códigos HTTP con la misma sesión, conforme a las reglas de [SecurityConfig](../src/main/java/eus/birtlh/g3/config/SecurityConfig.java). Si aparece `401`, renovar el token antes de repetir la comprobación.

## Paso 19. Ejecutar la suite completa con Java 21

**Estado:** completado. Los 87 informes de Surefire registran 1.483 pruebas con Java 21.0.13.1, con cero fallos, cero errores y cero casos omitidos. La excepción deliberada de `GlobalExceptionHandlerTest` comprueba que la API responde con HTTP 500 y mantiene el detalle interno fuera de la respuesta.

El proyecto y el Dockerfile usan Java 21. El arranque local con Neon se verificó con Java 26. Para comprobar también la versión de despliegue, detener el backend local con **Ctrl+C** antes de limpiar `target`. Desde la raíz del proyecto, en macOS con Homebrew:

1. Si falta el JDK 21, instalarlo con `brew install openjdk@21`.
2. Ejecutar el siguiente bloque. El cambio de JDK y el perfil de pruebas quedan limitados a la subshell:

```zsh
(
  export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
  export PATH="$JAVA_HOME/bin:$PATH"
  export SPRING_PROFILES_ACTIVE=test
  ./mvnw -version && ./mvnw clean test
)
```

**Criterio de cierre:** Maven indica Java 21 y la suite termina con `BUILD SUCCESS`. Registrar el recuento final de pruebas, fallos, errores y casos omitidos. El perfil `test` utiliza H2 en memoria.

## Paso 20. Generar el JAR ejecutable de la versión 0.8.0 con Java 21

**Estado:** completado el 31 de diciembre de 2026. Maven finalizó con `BUILD SUCCESS` y Spring Boot reempaquetó `target/g3-0.8.0.jar` con sus dependencias en `BOOT-INF/`. El manifiesto declara `org.springframework.boot.loader.launch.JarLauncher` como `Main-Class` y `eus.birtlh.g3.G3Application` como `Start-Class`.

Desde la raíz del proyecto, empaquetar el backend con el mismo JDK del paso 19. Se omite la ejecución de las pruebas porque ya se verificaron sobre esta revisión. Este paso se realiza en local y no requiere credenciales de Neon.

```zsh
(
  export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
  export PATH="$JAVA_HOME/bin:$PATH"
  ./mvnw -DskipTests package &&
    unzip -p target/g3-0.8.0.jar META-INF/MANIFEST.MF | grep -E '^(Main-Class|Start-Class):'
)
```

**Criterio de cierre:** Maven termina con `BUILD SUCCESS`. El manifiesto de `target/g3-0.8.0.jar` declara el lanzador de Spring Boot como `Main-Class` y `eus.birtlh.g3.G3Application` como `Start-Class`. El Dockerfile también genera el JAR con Maven y lo arranca mediante `java -jar`.

## Paso 21. Arrancar el JAR de la versión 0.8.0 con Java 21 y comprobar su salud

**Estado:** completado el 31 de diciembre de 2026. La línea de arranque identifica el artefacto `target/g3-0.8.0.jar` y Java 21.0.13.1. Se confirmó localmente el uso del perfil `prod` y PostgreSQL. En el puerto asignado al JAR (`51608`), `GET /actuator/health` devolvió HTTP `200` y estado global `UP`.

Desde la raíz del proyecto, ejecutar el artefacto del paso 20 con las mismas credenciales de Neon y SMTP usadas en el paso 14. La generación programada permanece desactivada durante la prueba. El backend escucha solo en el equipo local.

```zsh
(
  read -r 'DB_URL?URL JDBC de Neon: '
  read -r 'DB_USERNAME?Usuario de Neon: '
  read -rs 'DB_PASSWORD?Contraseña de Neon: '
  echo
  read -r 'MAIL_USERNAME?Usuario SMTP: '
  read -rs 'MAIL_PASSWORD?Contraseña SMTP: '
  echo
  export DB_URL DB_USERNAME DB_PASSWORD MAIL_USERNAME MAIL_PASSWORD
  export SPRING_PROFILES_ACTIVE=prod PREVENTIVE_GENERATION_CRON='-'
  export SERVER_ADDRESS=127.0.0.1 SERVER_PORT=0
  export JWT_SIGNING_KEY="$(openssl rand -base64 32)"
  export TELEGRAM_BOT_TOKEN=prueba-local TELEGRAM_CHAT_ID=0
  "$(brew --prefix openjdk@21)/bin/java" -jar target/g3-0.8.0.jar
)
```

Con el JAR en ejecución, localizar el puerto en la línea `Tomcat started on port`. En otra terminal, sustituir `PUERTO` por ese número:

```bash
curl -i --max-time 20 http://127.0.0.1:PUERTO/actuator/health
```

**Criterio de cierre:** el registro identifica Java 21, el perfil `prod`, PostgreSQL y el arranque de `G3Application`. El endpoint del puerto asignado al JAR devuelve HTTP `200` y estado `UP`. Detener el proceso con **Ctrl+C** al terminar.

## Paso 22. Poblar el escenario de demostración

**Estado:** completado. Tras el `COMMIT`, una consulta en Neon confirmó 13 usuarios (Ane y 12 cuentas nuevas), 125 máquinas, 6 planes, 238 asignaciones, 2.200 preventivos, 526 incidencias y 1.105 actuaciones. Los siete recuentos coinciden con la prueba local. Las actuaciones corresponden a 1.061 trabajos y 44 rechazos.

Desarrollo carga [data.sql](../src/main/resources/data.sql) al arrancar. Para la base de la defensa se utiliza el [seed manual de PostgreSQL](../scripts/sql/seed_demo_postgresql.sql), separado del arranque del backend y de las migraciones de Flyway. El perfil `prod` conserva `spring.sql.init.mode=never`.

### Cuentas y acceso

Las 13 cuentas están habilitadas. El orden de alta se consulta con `ORDER BY id` y agrupa las cuentas por rol:

1. **Administradores:** Ane García y Luis Arnaldo Palma Toledo.
2. **Inspectores:** Koldobika Gorka Marzana y Leire Etxeberria.
3. **Técnicos de mantenimiento:** Jesus Angel Ruiz Gonzalez, Alexander San Jose, Unai, Maialen, Iker, Nerea, Jon, Ainhoa y Mikel.

En Neon se localiza a Ane por correo y se conservan su ID, código y contraseña. Las otras doce cuentas se crean con hashes BCrypt individuales de claves aleatorias descartadas. Antes de que una de ellas necesite iniciar sesión, Ane puede asignarle una contraseña mediante `PUT /api/users/{id}/password`. En H2 se mantiene la contraseña de demostración.

### Carga manual y comprobación

Ejecutar una vez desde la raíz del proyecto con la generación automática detenida. El seed exige que Ane sea la única usuaria y que las tablas de mantenimiento estén vacías. Usa una transacción y rechaza una segunda ejecución para evitar duplicados. Copiar el host del endpoint de Neon en lugar de `HOST_NEON`; `psql` solicita la contraseña.

```bash
psql -X -W "host=HOST_NEON port=5432 dbname=neondb user=neondb_owner sslmode=require channel_binding=require" -f scripts/sql/seed_demo_postgresql.sql
```

El `COMMIT` final de `psql` confirma la transacción en Neon. Si aparece `ERROR`, conservar el mensaje y revisar la causa antes de repetir la carga.

Tras el `COMMIT`, contrastar el recuento en la base de destino:

```sql
SELECT (SELECT count(*) FROM public.users) AS usuarios,
       (SELECT count(*) FROM public.machines) AS maquinas,
       (SELECT count(*) FROM public.preventive_plans) AS planes,
       (SELECT count(*) FROM public.preventive_plan_assignments) AS asignaciones,
       (SELECT count(*) FROM public.preventives) AS preventivos,
       (SELECT count(*) FROM public.incidents) AS incidencias,
       (SELECT count(*) FROM public.incident_actions) AS actuaciones;
```

La prueba local del 31 de diciembre de 2026 produjo las mismas cantidades en ambos motores: 13 usuarios, 125 máquinas, 6 planes, 238 asignaciones, 2.200 preventivos, 526 incidencias y 1.105 actuaciones. En PostgreSQL se comprobó también que la cuenta original de Ane seguía intacta y que repetir la carga conservaba los datos.

## Paso 23. Confirmar el destino del despliegue

**Estado:** completado. El destino es el servicio de IndusApp en Render. El despliegue es manual y utiliza el [Dockerfile de la raíz](../Dockerfile). La versión de producción se integra en `main` antes de seleccionar en Render el commit que se va a publicar. El [entorno de Postman](../postman/G3-Render.postman_environment.json) identifica el servicio como `g3application.onrender.com`.

## Paso 24. Revisar las variables de producción en Render

**Estado:** variables preparadas en Render para el primer despliegue. La conexión a Neon quedó confirmada en el registro de arranque del paso 26.

El arranque local desde el terminal con `.env` y el perfil `dev` está verificado con H2. En Render, configurar las variables de producción por separado en **Environment**, con `SPRING_PROFILES_ACTIVE=prod` explícito, ya que el perfil predeterminado del proyecto es `dev`. Si se modifica alguna variable, elegir **Save only** para guardarla hasta el siguiente despliegue manual. [Documentación de Render](https://render.com/docs/configure-environment-variables)

| Variable | Valor o criterio |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Conexión JDBC a Neon ya comprobada, con sus parámetros TLS y las credenciales separadas. |
| `JWT_SIGNING_KEY` | Clave de producción estable en Base64, de al menos 32 bytes decodificados. Mantener la existente si es válida. |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Credenciales SMTP verificadas. Ajustar `MAIL_HOST` y `MAIL_PORT` si el proveedor difiere del configurado. |
| `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID` | Valores del bot y del chat previstos para el despliegue. |
| `CORS_ALLOWED_ORIGINS` | Origen de la interfaz web que consumirá la API desde el navegador. |
| `PREVENTIVE_GENERATION_CRON` | Para un primer arranque controlado se propone `-`. La activación del calendario se decidirá tras verificar el despliegue. |

**Criterio de cierre:** confirmar los valores en Render sin publicar secretos en Git ni en el chat. Este paso se limita a preparar el entorno; el despliegue manual se iniciará después.

## Paso 25. Preparar la versión 1.0.0

**Estado:** primera versión preparada para producción y verificada en local con Java 21.0.13.1. Surefire registró 1.483 pruebas, sin fallos, errores ni omisiones. El manifiesto de `target/g3-1.0.0.jar` confirma la versión `1.0.0` y el lanzador de Spring Boot. Se integró en `main` y el tag anotado `v1.0.0` identifica el commit `c6476db`.

Desde la raíz del proyecto, con Java 21, ejecutar `./mvnw clean verify`. La compilación debe terminar con `BUILD SUCCESS` y generar `target/g3-1.0.0.jar`. Tras integrar la versión en `main`, crear el tag anotado `v1.0.0` sobre el commit de publicación. La versión que muestra OpenAPI se obtiene de los metadatos de compilación de Maven.

## Paso 26. Desplegar y comprobar la versión 1.0.0 en Render

**Estado:** desplegada y comprobada desde el frontend. El registro de Hibernate confirmó el endpoint JDBC de Neon, el driver PostgreSQL y el esquema `neondb/public` en PostgreSQL 18.7.

En Render, utilizar **Manual Deploy → Deploy a specific commit** y seleccionar el commit del tag de la versión. Tras el arranque, comprobar el perfil `prod`, la conexión a Neon y el acceso desde la interfaz web. La generación programada se deja desactivada durante la comprobación inicial con `PREVENTIVE_GENERATION_CRON=-`. [Despliegue manual en Render](https://render.com/docs/deploys#deploying-a-specific-commit)

La comprobación independiente de `GET /actuator/health` en la URL pública queda por registrar en la guía. El resultado esperado es HTTP `200` con estado `UP`.

## Paso 27. Publicar la Release de GitHub

**Estado:** el tag `v1.0.0` existe. Queda por confirmar que se ha publicado la Release asociada.

En el repositorio de GitHub, abrir **Releases → Draft a new release**, seleccionar el tag existente `v1.0.0` y usar el título **IndusApp 1.0.0 — Primera versión de producción**. Publicarla como versión estable, con **This is a pre-release** desmarcado. [Publicación de releases en GitHub](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository#creating-a-release)
