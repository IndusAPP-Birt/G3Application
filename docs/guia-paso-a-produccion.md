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

Al desplegar, configurar en el entorno del backend `SPRING_PROFILES_ACTIVE=prod` y proporcionar `DB_URL` (URL JDBC que empieza por `jdbc:postgresql://`), `DB_USERNAME` y `DB_PASSWORD`. Los valores reales se configurarán cuando esté disponible Neon. Las propiedades de H2 permanecen en la configuración común para el arranque local y el perfil de pruebas.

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

## Paso 5. Contrastar la V1 de Neon con la copia de Git

**Estado:** completado. La consulta en Neon devolvió `1373031023`, el mismo checksum que la copia recuperada de Git.

Se recuperó el [script V1](../src/main/resources/db/migration/V1__adaptar_historial_de_incidencias.sql) en su ruta original y se verificó que coincide byte a byte con la copia del commit `d2ba9f8`. El checksum calculado para esa copia es `1373031023`. En la misma sesión de `psql`, consultar el valor registrado por Flyway:

```sql
SELECT checksum
FROM public.flyway_schema_history
WHERE version = '1' AND type = 'SQL';
```

**Criterio de cierre:** comparar ambos valores. Una coincidencia permite identificar la revisión del script compatible con el registro de Flyway. La estructura actual de las tablas se comprobará por separado.
