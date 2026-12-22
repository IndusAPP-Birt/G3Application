# Prueba de G3 con la base de datos de producción

El objetivo de la rama `test/bbdd-produccion` es probar G3 contra la base PostgreSQL
existente en Neon. Primero se comprobará el esquema y se ensayará la migración en
una copia. Cada commit agrupa cambios que se pueden revisar por separado.

## 1. Guardar la configuración inicial

[application-prod.properties](../src/main/resources/application-prod.properties) ya
lee la URL JDBC, el usuario y la contraseña de las variables de entorno.

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
```

La URL de Neon debe tener formato JDBC para PostgreSQL y conservar los parámetros TLS
de la conexión. Los valores se configuran en el entorno de ejecución.
[Conexión segura a Neon](https://neon.com/docs/connect/connect-securely)

**Primer commit.** Guarda las variables del perfil y esta guía. Antes de arrancar la
aplicación contra Neon, completa el paso 3. En este punto el perfil `prod` todavía
hereda `create-drop` y la carga de `data.sql`.

```bash
git add src/main/resources/application-prod.properties docs/test_bbdd_produccion.md
git commit -m "chore(config): preparar el perfil de producción para Neon"
```

## 2. Comparar el esquema existente con las entidades

Las siete tablas de G3 son `users`, `machines`, `preventive_plans`,
`preventive_plan_assignments`, `preventives`, `incidents` e `incident_actions`.
Comparar nombres, tipos, nulabilidad, restricciones, claves foráneas e índices.

Para obtener solo el esquema desde el Mac con los datos de conexión existentes,
se puede usar `pg_dump` del paquete `libpq` de Homebrew. El comando pide la
contraseña y escribe la exportación fuera del repositorio. Usar un cliente de
la misma versión principal que el servidor o posterior.
[PostgreSQL · pg_dump](https://www.postgresql.org/docs/current/app-pgdump.html)

```bash
brew install libpq
G3_NEON_SCHEMA_FILE=$(mktemp -t g3-neon-schema)
PGSSLMODE=require PGCHANNELBINDING=require "$(brew --prefix libpq)/bin/pg_dump" \
  -h 'HOST_DIRECTO_DE_NEON' \
  -p 5432 -U 'USUARIO' -d 'neondb' -W \
  --schema=public --schema-only --no-owner --no-privileges \
  --file="$G3_NEON_SCHEMA_FILE"
wc -c "$G3_NEON_SCHEMA_FILE"
```

En `HOST_DIRECTO_DE_NEON` va solo el nombre del servidor, sin `-pooler`. El
puerto, la base y las opciones TLS se pasan por separado. `pg_dump` debe terminar
sin errores y `wc -c` debe mostrar un tamaño mayor que cero. Si la conexión usa
otro esquema, sustituir `public` por el que corresponda.
[Neon · Compatibilidad con PostgreSQL](https://neon.com/docs/reference/compatibility) · [PostgreSQL · Variables de conexión](https://www.postgresql.org/docs/17/libpq-envars.html)

La exportación de `neondb.public` se comparó con las siete entidades de G3.

| Tablas | Resultado |
|---|---|
| `users`, `machines`, `preventive_plans`, `preventive_plan_assignments`, `preventives`, `incidents` | Coinciden las columnas, tipos, nulabilidad, claves foráneas e índices que declara el código. |
| `incident_actions` | Hay que renombrar `performed_by_technician_id` a `recorded_by_id` y añadir `action_type`. La columna del autor ya es de tipo `bigint`, es obligatoria y referencia a `users(id)`. |

Antes de migrar, queda comprobar qué prefijos hay en las filas existentes. Esta
consulta de solo lectura cuenta los códigos por prefijo.

```sql
SELECT left(incident_action_code, 3) AS prefijo, count(*) AS total
FROM public.incident_actions
GROUP BY left(incident_action_code, 3)
ORDER BY prefijo;
```

Los códigos `ACT` corresponden a `WORK_PERFORMED` y los `REJ` a
`RESOLUTION_REJECTED`. Si la consulta devuelve otros prefijos, revisar esas filas
antes de aplicar `NOT NULL` a `action_type`.

## 3. Preparar el perfil PostgreSQL y limitar los accesos

Añadir el driver PostgreSQL al [pom.xml](../pom.xml), cerca de la dependencia de H2.
La versión queda gestionada por Spring Boot.

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

Añadir las siguientes propiedades debajo de las variables del datasource en
`application-prod.properties`.

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.defer-datasource-initialization=false
spring.sql.init.mode=never
spring.h2.console.enabled=false
```

Con este perfil Hibernate comprueba el esquema y Spring Boot desactiva la
ejecución del `data.sql` local. Mantener el driver `com.h2database:h2` porque
desarrollo y pruebas usan H2. Se puede retirar `spring-boot-h2console` del POM si
tampoco se usa la consola en desarrollo. En `SecurityConfig` no hay ninguna
regla que publique `/h2-console`.
[Spring Boot · Inicialización](https://docs.spring.io/spring-boot/4.1/how-to/data-initialization.html) · [Spring Boot · Consola H2](https://docs.spring.io/spring-boot/4.1/reference/data/sql.html#data.sql.h2-web-console)

Revisar por separado si la documentación Swagger debe ser pública en producción.
Ahora `/swagger-ui/**` y `/v3/api-docs/**` son públicos. `/actuator/health` es
público y el resto de rutas de Actuator queda reservado al administrador.

**Segundo commit.** Verificar primero el perfil local con la suite vigente.

```bash
./mvnw clean test
git add pom.xml src/main/resources/application-prod.properties
git commit -m "feat(config): configurar PostgreSQL para el perfil de producción"
```

## 4. Preparar y probar la migración

Una vez comparado el esquema, añadir en el POM el starter de Flyway y el módulo
específico de PostgreSQL junto al driver.
[Spring Boot · Flyway](https://docs.spring.io/spring-boot/4.1/how-to/data-initialization.html#howto.data-initialization.migration-tool.flyway)

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-flyway</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

Cuando se añadan esas dependencias, declarar `spring.flyway.enabled=false` en la
configuración común. Así, las pruebas locales siguen usando el esquema de H2 y
la migración solo se activa en el entorno elegido.

1. Pedir a quien gestiona Neon una rama de prueba. Si solo se dispone de las
   credenciales SQL, se puede ensayar en una instancia PostgreSQL aparte con una
   copia del esquema y datos de prueba. [Neon · Ramas](https://neon.com/docs/introduction/branching)
2. Comprobar si el esquema tiene historial de Flyway. Si se incorpora Flyway por
   primera vez y se elige la versión `0` como punto de partida, registrar
   explícitamente ese baseline sobre el esquema existente. La primera migración
   será `V1`; si ya existe un historial, se usará la siguiente versión disponible.
   [Flyway · Baseline](https://documentation.red-gate.com/flyway/reference/commands/baseline)
3. Crear la migración bajo `src/main/resources/db/migration/`. Para las diferencias
   conocidas de `incident_actions`, prever el cambio de `performed_by_technician_id`
   a `recorded_by_id`, añadir `action_type`, rellenar `WORK_PERFORMED` para los
   códigos `ACT` y `RESOLUTION_REJECTED` para los `REJ`, y aplicar `NOT NULL` tras
   comprobar que todas las filas tienen un tipo. Conservar la relación con `users`.
   Si la versión anterior sigue escribiendo en la tabla, coordinar su parada antes
   del cambio de nombre o desplegarlo por fases.
4. Probar la migración en la copia. Comprobar que Flyway la registra una sola vez,
   que Hibernate valida y que se conservan los autores y el historial de incidencias.
   Repetir el arranque para comprobar que la migración ya aplicada se omite.

**Tercer commit.** Después del ensayo, añadir solo la configuración y las migraciones
revisadas. El commit guarda el SQL. La aplicación en Neon es un paso de despliegue.

```bash
git add pom.xml src/main/resources/application.properties src/main/resources/db/migration/ docs/test_bbdd_produccion.md
git commit -m "feat(db): migrar el esquema existente de PostgreSQL con Flyway"
```

## 5. Verificar el arranque y preparar el despliegue

Con las credenciales de la **copia** en el entorno y `JWT_SIGNING_KEY` configurada,
ejecutar la aplicación con el cron desactivado para la prueba. El comando usa
Flyway para migrar una copia con el baseline registrado. Si esa copia ya se
migró de forma separada, usar `SPRING_FLYWAY_ENABLED=false`.

```bash
SPRING_PROFILES_ACTIVE=prod SPRING_FLYWAY_ENABLED=true PREVENTIVE_GENERATION_CRON=- ./mvnw spring-boot:run
```

Comprobar el arranque, `GET /actuator/health` y, con el JWT de administrador de
prueba, el resumen del dashboard y el detalle de una incidencia con historial.
Ejecutar la suite completa en H2 por separado.

Para el despliegue, confirmar la base y la rama de destino con su responsable,
disponer de un punto de restauración y aplicar el SQL con el rol autorizado
para modificar el esquema. La aplicación puede usar un usuario distinto para
su funcionamiento normal. Si se migra fuera de Spring Boot, arrancar en producción
con `validate` y Flyway desactivado. Si se decide migrar al arrancar, habilitar
Flyway de forma explícita en ese entorno.
