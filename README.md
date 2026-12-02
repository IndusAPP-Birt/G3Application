# G3 — IndusAPP Backend

## Índice

1. [Nombre y descripción del proyecto](#1-nombre-y-descripción-del-proyecto)
2. [Objetivo de la aplicación](#2-objetivo-de-la-aplicación)
3. [Stack tecnológico y versiones](#3-stack-tecnológico-y-versiones)
4. [Requisitos previos](#4-requisitos-previos)
5. [Instrucciones de instalación](#5-instrucciones-de-instalación)
6. [Compilación y ejecución](#6-compilación-y-ejecución)
7. [Configuración básica](#7-configuración-básica)
8. [Perfiles de Spring Boot](#8-perfiles-de-spring-boot)
9. [Ejecución de pruebas](#9-ejecución-de-pruebas)
10. [Acceso a la documentación de la API](#10-acceso-a-la-documentación-de-la-api)
11. [Documentación técnica complementaria](#11-documentación-técnica-complementaria)

## 1. Descripción del proyecto

G3 es una API REST ligera desarrollada en Java mediante Spring Boot que constituye el backend de IndusAPP, una aplicación orientada a la gestión del mantenimiento industrial.

La API proporciona servicios para la gestión de usuarios, activos industriales, plantillas de mantenimiento preventivo, planificación por máquina, ejecuciones de mantenimiento e incidencias industriales.

Asimismo, incorpora mecanismos de autenticación y autorización mediante JWT, generación programada de preventivos y notificaciones a través de correo electrónico y Telegram.

### 1.1. Contexto del proyecto

El proyecto se desarrolla en el marco del módulo **1C - Proyecto intermodular de desarrollo de aplicaciones web**, perteneciente al Ciclo Formativo de Grado Superior en Desarrollo de Aplicaciones Web (DAW) del centro formativo BirtLH.

La denominación G3 hace referencia al Grupo 3, equipo responsable del diseño y desarrollo del producto IndusAPP, del cual G3 constituye su componente backend.

### 1.2. Estado del proyecto

Actualmente, el proyecto se encuentra en fase de desarrollo.

## 2. Objetivo de la aplicación

IndusAPP surge de la necesidad de disponer de una solución ligera que facilite la gestión, planificación y seguimiento del mantenimiento preventivo de los activos de una instalación industrial, tanto de las revisiones establecidas por los fabricantes como de aquellas definidas por la propia organización.

G3 proporciona la infraestructura backend necesaria para centralizar y automatizar estos procesos.

### 2.1. Destinatarios

La aplicación está dirigida a empresas industriales que, por el volumen de sus activos, la complejidad de sus instalaciones o la periodicidad de las intervenciones, requieren una gestión estructurada del mantenimiento preventivo.

Su diseño no está vinculado a un proceso productivo específico, permitiendo su aplicación en diferentes contextos industriales, como líneas de embotellado, corte o estirado, instalaciones con múltiples líneas de producción y máquinas independientes.

### 2.2. Objetivos funcionales

- Centralizar la información relativa a los activos industriales y su mantenimiento.
- Gestionar plantillas de mantenimiento preventivo conforme a las necesidades de cada activo.
- Automatizar la generación de preventivos según la planificación establecida.
- Facilitar la asignación, ejecución y seguimiento de los trabajos de mantenimiento.
- Garantizar la trazabilidad de las intervenciones realizadas.
- Gestionar las incidencias detectadas durante las inspecciones preventivas, facilitando una actuación anticipada ante posibles averías graves.
- Facilitar la coordinación entre los responsables de mantenimiento, inspectores y técnicos.

### 2.3. Beneficios esperados

La implantación de IndusAPP pretende contribuir a:

- Mejorar el control y cumplimiento de las revisiones periódicas.
- Reducir la carga administrativa asociada a la planificación del mantenimiento.
- Mejorar la trazabilidad del historial de mantenimiento de cada activo.
- Favorecer la detección temprana de anomalías y condiciones de funcionamiento inadecuadas.
- Reducir el riesgo de averías críticas y paradas no planificadas.
- Contribuir a prolongar la vida útil de los activos industriales.
- Facilitar la toma de decisiones en materia de mantenimiento.

### 2.4. Alcance y evolución

El alcance funcional de la versión actual se centra en la gestión integral del ciclo de mantenimiento preventivo y de las incidencias derivadas de su ejecución.

El proyecto contempla una evolución progresiva mediante la incorporación de nuevas funcionalidades y mejoras en futuras versiones, cuya definición y priorización se encuentran pendientes de análisis.

## 3. Stack tecnológico y versiones

G3 está desarrollado sobre el ecosistema Java y Spring, utilizando Maven como herramienta de gestión de dependencias, compilación y empaquetado. Su despliegue se realiza mediante contenedores Docker en la plataforma Render.

### 3.1. Lenguaje y framework

| Tecnología | Versión | Finalidad |
|---|---|---|
| Java | 21 LTS | Lenguaje de programación y versión objetivo de compilación. |
| Spring Boot | 4.1.1 | Framework principal de la aplicación. |
| Spring Framework | 7.0.9 | Infraestructura y gestión de componentes. |
| Spring Web MVC | 7.0.9 | Implementación de servicios REST. |
| Apache Tomcat | 11.0.24 | Servidor web embebido. |
| Project Lombok | 1.18.46 | Reducción de código repetitivo. |

### 3.2. Persistencia

| Tecnología | Versión | Finalidad |
|---|---|---|
| Spring Data JPA | 4.1.1 | Abstracción de la capa de acceso a datos. |
| Jakarta Persistence | 3.2.0 | Especificación de persistencia. |
| Hibernate ORM | 7.4.5.Final | Mapeo objeto-relacional. |
| H2 Database | 2.4.240 | Motor de base de datos relacional en memoria. |
| HikariCP | 7.0.2 | Gestión del pool de conexiones. |

Actualmente se utiliza H2 en todos los entornos. La incorporación de una base de datos persistente de producción está pendiente de la disponibilidad de los recursos correspondientes.

### 3.3. Seguridad

| Tecnología | Versión | Finalidad |
|---|---|---|
| Spring Security | 7.1.1 | Autenticación y autorización. |
| OAuth 2.0 Resource Server | 7.1.1 | Protección de los recursos REST mediante JWT. |
| Nimbus JOSE + JWT | 10.9.1 | Procesamiento criptográfico de tokens JWT. |
| BCrypt | Spring Security 7.1.1 | Codificación segura de contraseñas mediante hash. |

### 3.4. Validación e intercambio de datos

| Tecnología | Versión | Finalidad |
|---|---|---|
| Jakarta Bean Validation | 3.1.1 | Especificación de validación de datos. |
| Hibernate Validator | 9.1.3.Final | Implementación de Jakarta Bean Validation. |
| Jackson Databind | 3.1.5 | Serialización y deserialización JSON. |

### 3.5. Integraciones externas

| Tecnología | Versión | Finalidad |
|---|---|---|
| Spring Boot Mail | 4.1.1 | Integración con servicios de correo electrónico. |
| Jakarta Mail | 2.1.5 | API de servicios de correo electrónico. |
| Eclipse Angus Mail | 2.0.5 | Implementación de Jakarta Mail. |
| SMTP | — | Protocolo de envío de correo electrónico. |
| Telegram Bot API | — | Envío de notificaciones mediante Telegram. |

### 3.6. Documentación de la API

| Tecnología | Versión | Finalidad |
|---|---|---|
| OpenAPI Specification | 3.1 | Especificación de servicios REST. |
| Springdoc OpenAPI | 3.2.1 | Generación de la documentación de la API. |
| Swagger UI | 5.35.1 | Exploración y ejecución interactiva de operaciones REST. |
| Postman | — | Validación manual e integración de servicios REST. |

### 3.7. Observabilidad y registro de eventos

| Tecnología | Versión | Finalidad |
|---|---|---|
| Spring Boot Actuator | 4.1.1 | Monitorización y diagnóstico. |
| Micrometer | 1.17.1 | Recopilación de métricas. |
| SLF4J | 2.0.18 | Fachada de registro de eventos. |
| Logback | 1.5.38 | Implementación del sistema de logging. |

### 3.8. Infraestructura de pruebas

| Tecnología | Versión | Finalidad |
|---|---|---|
| Spring Boot Test | 4.1.1 | Infraestructura de pruebas de Spring Boot. |
| Spring Security Test | 7.1.1 | Pruebas de autenticación y autorización. |
| JUnit Jupiter | 6.0.3 | Framework de pruebas automatizadas. |
| Mockito | 5.23.0 | Simulación de dependencias. |
| AssertJ | 3.27.7 | Biblioteca de aserciones. |
| Maven Surefire | 3.5.6 | Ejecución de pruebas durante el ciclo de construcción. |

Las dependencias necesarias se encuentran incorporadas al proyecto. La implementación de pruebas automatizadas está pendiente de desarrollo.

### 3.9. Construcción y despliegue

| Tecnología | Versión | Finalidad |
|---|---|---|
| Apache Maven | 3.10.0 | Gestión de dependencias y ciclo de construcción. |
| Maven Wrapper | 3.3.4 | Estandarización de la versión de Maven. |
| Maven Compiler Plugin | 3.15.0 | Compilación del código fuente. |
| Git | — | Control de versiones. |
| Eclipse Temurin JDK | 21 LTS | Compilación en contenedor. |
| Eclipse Temurin JRE | 21 LTS | Ejecución en contenedor. |
| Ubuntu Jammy | 22.04 LTS | Sistema base de las imágenes Docker. |
| Docker | — | Contenerización de la aplicación. |
| Render | — | Plataforma de construcción y despliegue. |

La construcción de la imagen Docker se delega en Render, por lo que no se requiere una instalación local de Docker para el procedimiento actual de despliegue.

### 3.10. Identificación del artefacto

| Propiedad | Valor |
|---|---|
| Nombre | G3 - IndusAPP Backend |
| Group ID | `eus.birtlh` |
| Artifact ID | `g3` |
| Versión | `0.1.0` |
| Empaquetado | JAR |
| Artefacto | `g3-0.1.0.jar` |
| Codificación | UTF-8 |
| Versión objetivo de Java | 21 |

### 3.11. Estrategia de versionado

G3 adopta un esquema de versionado semántico (SemVer), basado en la estructura `MAJOR.MINOR.PATCH`.

El archivo `pom.xml` constituye la fuente única de versionado del backend.

Durante el proceso de construcción, Spring Boot Maven Plugin genera los metadatos del proyecto mediante el objetivo `build-info`. La configuración OpenAPI obtiene dinámicamente la versión del artefacto a través de `BuildProperties`, garantizando la coherencia entre el artefacto generado y la documentación de la API.

La versión `0.1.0` corresponde a la primera entrega destinada a la integración con el frontend de IndusAPP, dentro de la fase de desarrollo del producto.

Las versiones anteriores a `1.0.0` se consideran versiones de desarrollo y evolución funcional del producto.

## 4. Requisitos previos

### 4.1. Entorno de desarrollo

Para la compilación y ejecución local de G3 se establecen los siguientes requisitos:

| Requisito | Versión o descripción |
|---|---|
| JDK | Java 21 LTS, versión objetivo y de referencia del proyecto. |
| Git | Herramienta de control de versiones para la obtención del código fuente. |
| Apache Maven | 3.10.0, proporcionado mediante Maven Wrapper. |
| Maven Wrapper | 3.3.4, incluido en el repositorio. |
| Conectividad | Acceso a los repositorios necesarios para la descarga inicial de Maven y sus dependencias. |

No se requiere una instalación global de Apache Maven, puesto que el proyecto incorpora Maven Wrapper.

Tampoco es necesaria la instalación de un servidor de aplicaciones independiente, ya que Spring Boot incorpora Apache Tomcat como servidor web embebido.

### 4.2. Requisitos de seguridad

G3 utiliza tokens JWT firmados mediante el algoritmo HS256.

Para inicializar los componentes de autenticación y validación de tokens, es necesario proporcionar la variable de entorno `JWT_SIGNING_KEY`.

La clave debe cumplir los siguientes requisitos:

- Estar codificada en Base64 estándar.
- Contener, una vez decodificada, al menos 32 bytes (256 bits).
- Generarse mediante un mecanismo criptográficamente seguro.
- Mantenerse protegida y fuera del repositorio de código fuente.

Como mecanismo auxiliar para generar una clave válida, puede utilizarse OpenSSL:

```bash
openssl rand -base64 32
```

La modificación de la clave de firma invalida los tokens emitidos con la clave anterior.

### 4.3. Requisitos de persistencia

La configuración actual utiliza H2 como motor de base de datos relacional en memoria.

No se requiere la instalación ni configuración de un servidor de base de datos externo. El esquema y los datos iniciales se generan automáticamente durante el arranque de la aplicación mediante Hibernate y los scripts SQL correspondientes.

La incorporación de una base de datos persistente para el entorno de producción está pendiente de la disponibilidad de los recursos correspondientes.

### 4.4. Requisitos de las integraciones externas

#### 4.4.1. Correo electrónico

Para utilizar las funcionalidades de notificación por correo electrónico se requiere:

- Acceso a un servidor SMTP.
- Una cuenta de correo autorizada para el envío de mensajes.
- Credenciales válidas para la autenticación SMTP.
- Conectividad con el servidor configurado.

La configuración predeterminada utiliza `smtp.gmail.com`, puerto 587, con autenticación y STARTTLS habilitados.

Las credenciales SMTP no constituyen un requisito obligatorio para el arranque de la aplicación, aunque son necesarias para el correcto funcionamiento del servicio de notificaciones por correo electrónico con la configuración actual.

#### 4.4.2. Telegram

Para utilizar las funcionalidades de notificación mediante Telegram se requiere:

- Un bot de Telegram.
- Un token de autenticación válido.
- Un identificador de chat accesible por el bot.
- Conectividad con Telegram Bot API.

Las variables de entorno `TELEGRAM_BOT_TOKEN` y `TELEGRAM_CHAT_ID` deben estar disponibles durante el arranque de la aplicación con la configuración general, de desarrollo o de producción.

La validez de estas credenciales y la disponibilidad del servicio externo son necesarias para el envío efectivo de notificaciones.

### 4.5. Configuración obligatoria de arranque

La ejecución de G3 con la configuración general o con los perfiles `dev` y `prod` requiere proporcionar las siguientes variables de entorno:

| Variable de entorno | Finalidad |
|---|---|
| `JWT_SIGNING_KEY` | Clave criptográfica para la firma y validación de tokens JWT. |
| `TELEGRAM_BOT_TOKEN` | Token de autenticación del bot de Telegram. |
| `TELEGRAM_CHAT_ID` | Identificador del chat destinatario de las notificaciones. |

El perfil `test` dispone de valores específicos de prueba para estas propiedades, evitando la necesidad de proporcionar credenciales reales.

La relación completa de variables de entorno, sus valores predeterminados y sus características se recoge en el apartado 7, Configuración básica.

### 4.6. Herramientas complementarias

| Herramienta | Finalidad | Carácter |
|---|---|---|
| Docker | Construcción y ejecución mediante contenedores. | Opcional para ejecución local. |
| Postman | Exploración y validación manual de la API REST. | Opcional. |
| OpenSSL | Generación de claves criptográficas. | Opcional. |

El procedimiento actual de despliegue delega la construcción de la imagen Docker en la plataforma Render, por lo que no se requiere una instalación local de Docker.

## 5. Instrucciones de instalación

### 5.1. Obtención del código fuente

El código fuente de G3 se encuentra disponible en un repositorio público de GitHub, perteneciente a la organización IndusAPP-Birt.

**Repositorio:** https://github.com/IndusAPP-Birt/G3Application

Para obtener una copia local del proyecto:

```bash
git clone https://github.com/IndusAPP-Birt/G3Application.git
cd G3Application
```

Las ramas de referencia del repositorio son:

| Rama | Finalidad |
|---|---|
| `main` | Rama principal del proyecto. |
| `develop` | Rama de desarrollo e integración de cambios. |

Para trabajar sobre la rama de desarrollo:

```bash
git switch develop
```

### 5.2. Preparación del entorno de desarrollo

El proyecto puede importarse en cualquier entorno de desarrollo compatible con Java y Maven.

El entorno de desarrollo de referencia es IntelliJ IDEA.

Para importar y configurar el proyecto:

1. Abrir IntelliJ IDEA.
2. Seleccionar la opción Open.
3. Seleccionar el directorio raíz del repositorio.
4. Importar el proyecto Maven a partir del archivo `pom.xml`.
5. Configurar Java 21 LTS como SDK de referencia.
6. Esperar a que finalice la resolución de las dependencias.

### 5.3. Verificación del entorno

Comprobar la versión de Java disponible:

```bash
java -version
```

Comprobar la versión de Maven proporcionada por Maven Wrapper:

**Linux y macOS:**

```bash
./mvnw -v
```

**Windows:**

```powershell
.\mvnw.cmd -v
```

El proyecto utiliza Apache Maven 3.10.0 mediante Maven Wrapper 3.3.4, por lo que no requiere una instalación global de Maven.

En caso de que el script no disponga de permisos de ejecución en Linux o macOS:

```bash
chmod +x mvnw
```

### 5.4. Configuración de variables de entorno

G3 externaliza las credenciales y determinados parámetros de configuración mediante variables de entorno.

El repositorio incorpora el archivo `.env.example`, ubicado en su directorio raíz, como plantilla de referencia para identificar las variables disponibles y sus valores predeterminados.

Este archivo no contiene credenciales reales y no es cargado automáticamente por Spring Boot.

#### Configuración mediante IntelliJ IDEA

Para establecer las variables de entorno:

1. Acceder a **Run → Edit Configurations**.
2. Seleccionar o crear la configuración de ejecución de `G3Application`.
3. Acceder al apartado Environment variables.
4. Incorporar las variables correspondientes al entorno de ejecución.
5. Guardar la configuración.

Las variables necesarias para el arranque son:

| Variable | Descripción |
|---|---|
| `JWT_SIGNING_KEY` | Clave de firma JWT codificada en Base64. |
| `TELEGRAM_BOT_TOKEN` | Token de autenticación del bot de Telegram. |
| `TELEGRAM_CHAT_ID` | Identificador del chat destinatario de las notificaciones. |

Para utilizar el servicio de notificaciones por correo electrónico, deben configurarse adicionalmente:

| Variable | Descripción |
|---|---|
| `MAIL_USERNAME` | Cuenta de correo utilizada para el envío. |
| `MAIL_PASSWORD` | Credencial de autenticación SMTP. |

Las credenciales SMTP no son necesarias para el arranque de la aplicación.

Para la ejecución local se recomienda activar el perfil de desarrollo mediante la variable:

```properties
SPRING_PROFILES_ACTIVE=dev
```

La relación completa de variables de entorno, sus características y sus valores predeterminados se recoge en el apartado 7, Configuración básica.

### 5.5. Protección de la configuración local

El repositorio incorpora los archivos `.gitignore` y `.dockerignore` para excluir configuraciones locales, artefactos generados y archivos innecesarios durante los procesos de control de versiones y construcción de imágenes Docker.

Entre los elementos excluidos se encuentran:

- Archivos de configuración local de los entornos de desarrollo.
- Artefactos generados durante la compilación.
- Archivos `.env` y sus variantes.
- Archivos auxiliares del sistema operativo.

El archivo `.env.example` constituye una excepción en el control de versiones, puesto que actúa como plantilla de configuración sin información sensible.

Las credenciales reales, claves criptográficas y tokens de acceso no deben incorporarse al repositorio de código fuente.

### 5.6. Inicialización de la base de datos

La configuración actual de G3 utiliza H2 como motor de base de datos relacional en memoria, por lo que no requiere la instalación ni configuración manual de un servidor de base de datos externo.

Durante el arranque de la aplicación, Hibernate genera automáticamente el esquema y Spring Boot ejecuta el script de inicialización:

`src/main/resources/data.sql`

Este archivo proporciona un conjunto inicial de datos destinado al desarrollo, demostración e integración de las funcionalidades de la aplicación.

Los datos iniciales incluyen:

- Usuarios con diferentes roles.
- Activos industriales.
- Plantillas de mantenimiento preventivo.
- Asignaciones de planes preventivos a máquinas.
- Ejecuciones de mantenimiento en diferentes estados.
- Incidencias industriales.
- Actuaciones asociadas a las incidencias.

La composición del conjunto de datos podrá evolucionar durante el desarrollo del proyecto.

Dado que la base de datos se encuentra en memoria, los datos se reinicializan con cada nuevo arranque de la aplicación.

### 5.7. Credenciales de acceso inicial

El conjunto de datos iniciales proporciona usuarios con los tres roles funcionales de G3:

| Rol | Autoridad |
|---|---|
| Administrador | `ROLE_ADMINISTRATOR` |
| Inspector | `ROLE_INSPECTOR` |
| Técnico de mantenimiento | `ROLE_MAINTENANCE_TECHNICIAN` |

Las credenciales de acceso de los usuarios iniciales se distribuyen de forma privada entre los integrantes del Grupo 3, facilitando el desarrollo y la integración del frontend de IndusAPP.

Por motivos de seguridad, dichas credenciales no se publican en la documentación del repositorio.

### 5.8. Verificación de la instalación

Una vez obtenido el código fuente, configurado el entorno Java y proporcionadas las variables de entorno correspondientes, el proyecto estará preparado para su compilación y ejecución.

Los procedimientos correspondientes se describen en el apartado 6, Compilación y ejecución.

## 6. Compilación y ejecución

G3 puede compilarse y ejecutarse mediante Maven Wrapper, directamente desde un entorno de desarrollo, mediante el artefacto JAR ejecutable o utilizando contenedores Docker.

El proyecto establece Java 21 LTS como versión objetivo de compilación y entorno de ejecución de referencia.

### 6.1. Ciclo de construcción con Maven

El proyecto incorpora Maven Wrapper para garantizar la utilización de una versión común de Maven, independientemente del entorno de desarrollo.

Los principales comandos disponibles son:

| Operación | Linux / macOS | Windows (PowerShell) |
|---|---|---|
| Limpieza | `./mvnw clean` | `.\mvnw.cmd clean` |
| Compilación | `./mvnw compile` | `.\mvnw.cmd compile` |
| Empaquetado | `./mvnw clean package` | `.\mvnw.cmd clean package` |
| Verificación | `./mvnw clean verify` | `.\mvnw.cmd clean verify` |
| Ejecución | `./mvnw spring-boot:run` | `.\mvnw.cmd spring-boot:run` |
| Empaquetado sin ejecutar pruebas | `./mvnw clean package -DskipTests` | `.\mvnw.cmd clean package -DskipTests` |

Todos los comandos deben ejecutarse desde el directorio raíz del proyecto.

### 6.2. Compilación y empaquetado

Para compilar el código fuente y generar el artefacto ejecutable:

**Linux y macOS:**

```bash
./mvnw clean package
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd clean package
```

El proceso de construcción comprende:

- Eliminación de los artefactos generados anteriormente.
- Resolución de dependencias.
- Compilación del código fuente con Java 21 como versión objetivo.
- Procesamiento de los recursos de la aplicación.
- Generación de los metadatos de construcción mediante Spring Boot Maven Plugin.
- Ejecución de las pruebas automatizadas disponibles.
- Generación del artefacto JAR ejecutable.

Para la versión actual, el artefacto resultante se encuentra en:

```text
target/g3-0.1.0.jar
```

La denominación del artefacto depende de la versión establecida en el archivo `pom.xml`.

Actualmente, la implementación de pruebas automatizadas está pendiente de desarrollo. Un resultado satisfactorio del proceso de construcción no implica una validación funcional completa de la aplicación.

### 6.3. Ejecución desde IntelliJ IDEA

IntelliJ IDEA constituye el entorno de desarrollo de referencia de G3.

Para configurar la ejecución de la aplicación, acceder a **Run → Edit Configurations** y crear una configuración de tipo Application.

| Parámetro | Valor |
|---|---|
| Tipo de configuración | Application |
| Nombre sugerido | `g3-application-jwt` |
| Clase principal | `eus.birtlh.g3.G3Application` |
| Módulo | `g3` |
| JDK de referencia | Java 21 LTS |
| Directorio de trabajo | Directorio raíz del proyecto |
| Perfil recomendado | `dev` |

Las variables de entorno deben incorporarse mediante el apartado Environment variables de la configuración de ejecución, conforme a lo establecido en los apartados 4 y 5.

Para activar el perfil de desarrollo:

```properties
SPRING_PROFILES_ACTIVE=dev
```

Antes de ejecutar directamente la aplicación desde el IDE, debe garantizarse que los metadatos de construcción utilizados por `BuildProperties` se encuentran disponibles y actualizados.

Estos metadatos pueden generarse mediante:

```bash
./mvnw generate-resources
```

La configuración de ejecución que contenga credenciales o información sensible debe mantenerse localmente y no incorporarse al repositorio.

### 6.4. Carga de variables de entorno desde la terminal

Para ejecutar G3 desde la terminal, las variables de entorno deben estar disponibles en el proceso que inicia la aplicación.

El repositorio incorpora el archivo `.env.example` como plantilla de referencia para preparar un archivo `.env` local.

**Linux y macOS:**

```bash
cp .env.example .env
```

Una vez completado el archivo con los valores correspondientes, pueden cargarse las variables mediante:

```bash
set -a
source .env
set +a
```

Este procedimiento requiere que el contenido del archivo `.env` sea compatible con la sintaxis de la shell y proceda de una fuente de confianza.

En Windows, las variables pueden establecerse mediante PowerShell o a través de la configuración del sistema operativo.

Spring Boot no carga automáticamente el archivo `.env`.

Los archivos que contengan credenciales reales están excluidos del control de versiones mediante `.gitignore`.

### 6.5. Ejecución mediante Maven Wrapper

Durante el desarrollo, la aplicación puede ejecutarse directamente mediante el plugin de Spring Boot para Maven, sin necesidad de realizar previamente un empaquetado manual.

**Linux y macOS:**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Las variables de entorno necesarias deben estar configuradas antes de ejecutar estos comandos.

Por defecto, el servidor web embebido estará disponible en:

`http://localhost:8080`

### 6.6. Ejecución mediante el artefacto JAR

Una vez completado el proceso de empaquetado, G3 puede ejecutarse de manera independiente del entorno de desarrollo y de Maven.

```bash
java -jar target/g3-0.1.0.jar --spring.profiles.active=dev
```

El artefacto incorpora las dependencias necesarias para la ejecución de la aplicación, incluido el servidor web Apache Tomcat embebido.

No obstante, las variables de entorno y las credenciales de los servicios externos deben proporcionarse previamente.

Esta modalidad permite distribuir y ejecutar el backend sin necesidad de disponer del código fuente.

### 6.7. Construcción y ejecución mediante Docker

G3 incorpora un `Dockerfile` basado en una estrategia de construcción multietapa (multi-stage build).

#### Etapa de compilación

| Elemento | Configuración |
|---|---|
| Imagen base | `eclipse-temurin:21-jdk-jammy` |
| Herramienta de construcción | Maven Wrapper |
| Directorio de trabajo | `/workspace` |
| Resultado | Artefacto JAR ejecutable |

#### Etapa de ejecución

| Elemento | Configuración |
|---|---|
| Imagen base | `eclipse-temurin:21-jre-jammy` |
| Directorio de trabajo | `/app` |
| Artefacto | `/app/app.jar` |
| Usuario de ejecución | `spring` |
| UID | `1001` |
| Puerto declarado | 10000 |
| Puerto de escucha predeterminado | 8080 |

La imagen final no requiere Maven, el compilador de Java ni el código fuente del proyecto.

La aplicación se ejecuta mediante un usuario sin privilegios de root.

#### Construcción local de la imagen

En caso de disponer de Docker instalado:

```bash
docker build -t g3:0.1.0 .
```

#### Ejecución local del contenedor

```bash
docker run --rm \
  --name g3 \
  -p 8080:8080 \
  -e PORT=8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  --env-file .env \
  g3:0.1.0
```

El puerto de escucha de la aplicación se configura dinámicamente mediante la variable de entorno `PORT`. Si no se proporciona dicha variable, se utiliza el puerto 8080.

La construcción de la imagen Docker no ejecuta las pruebas automatizadas, puesto que el Dockerfile utiliza el parámetro `-DskipTests`.

El procedimiento habitual del proyecto delega la construcción de la imagen en Render, por lo que la instalación local de Docker es opcional.

### 6.8. Despliegue en Render

G3 dispone de un entorno remoto de desarrollo e integración alojado en la plataforma Render.

Su finalidad es proporcionar al equipo de desarrollo del frontend de IndusAPP una instancia accesible del backend para facilitar la integración y validación de los servicios REST.

Este entorno no constituye el entorno definitivo de producción del producto.

#### Configuración del servicio

| Parámetro | Configuración |
|---|---|
| Plataforma | Render |
| Tipo de servicio | Web Service |
| Runtime | Docker |
| Repositorio | `IndusAPP-Birt/G3Application` |
| Rama vinculada | `main` |
| Despliegue automático | Desactivado |
| Modalidad de despliegue | Manual |
| Perfil previsto | `dev` |
| Base de datos | H2 en memoria |
| Health Check Path | `/actuator/health` |
| Entorno de ejecución | Eclipse Temurin Java 21 |

**URL base del entorno remoto:**

https://g3application.onrender.com

#### Configuración externa

Las variables de entorno se gestionan mediante el apartado Environment del servicio de Render.

La configuración prevista para la entrega de integración comprende:

| Variable | Finalidad |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Activación del perfil `dev`. |
| `JWT_SIGNING_KEY` | Firma y validación de tokens JWT. |
| `MAIL_USERNAME` | Cuenta de correo electrónico. |
| `MAIL_PASSWORD` | Credencial de autenticación SMTP. |
| `TELEGRAM_BOT_TOKEN` | Token de autenticación del bot de Telegram. |
| `TELEGRAM_CHAT_ID` | Identificador del chat destinatario. |

El resto de las propiedades utiliza los valores predeterminados establecidos en la configuración de la aplicación, salvo que se requiera una sobrescritura específica.

La configuración actual de persistencia no requiere establecer variables externas `SPRING_DATASOURCE_*`, puesto que utiliza H2 en memoria.

#### Procedimiento de despliegue

1. Validar localmente los cambios del backend.
2. Actualizar la versión del proyecto en el archivo `pom.xml` cuando corresponda.
3. Incorporar los cambios a la rama `main`.
4. Verificar las variables de entorno del servicio.
5. Iniciar manualmente el despliegue desde Render.
6. Comprobar el resultado de la construcción de la imagen Docker.
7. Revisar los registros de arranque de la aplicación.
8. Verificar el estado del servicio mediante Actuator.
9. Comprobar la disponibilidad y versión de la documentación OpenAPI.

Swagger UI y la especificación OpenAPI forman parte del artefacto de G3, por lo que no requieren un procedimiento de despliegue independiente.

### 6.9. Verificación del estado de la aplicación

G3 incorpora Spring Boot Actuator para proporcionar información sobre el estado de salud de la aplicación.

#### Entorno local

```bash
curl http://localhost:8080/actuator/health
```

#### Entorno remoto de integración

```bash
curl https://g3application.onrender.com/actuator/health
```

Una respuesta satisfactoria puede presentar la siguiente estructura:

```json
{
  "groups": [
    "liveness",
    "readiness"
  ],
  "status": "UP"
}
```

El endpoint de salud es accesible sin autenticación.

Un estado `DOWN` no implica necesariamente que el proceso Java se haya detenido. Puede indicar que alguno de los componentes o servicios monitorizados no se encuentra disponible.

#### Recursos de verificación

| Recurso | Ruta |
|---|---|
| Estado de salud | `/actuator/health` |
| Documentación interactiva | `/swagger-ui/index.html` |
| Especificación OpenAPI | `/v3/api-docs` |

### 6.10. Consideraciones sobre los entornos de ejecución

Actualmente, G3 distingue los siguientes entornos:

| Entorno | Plataforma | Perfil |
|---|---|---|
| Desarrollo local | IntelliJ IDEA o terminal | `dev` |
| Desarrollo remoto e integración | Render | `dev` |
| Pruebas automatizadas | Maven o IDE | `test` |
| Producción futura | Pendiente de definición | `prod` |

La rama Git utilizada para el despliegue y el perfil activo de Spring Boot son mecanismos independientes.

La utilización de la rama `main` para desplegar G3 en Render no implica que dicho servicio constituya un entorno de producción.

La configuración actual utiliza H2 en memoria, por lo que los datos no se conservan tras la finalización o reinicio del proceso de la aplicación.

La configuración definitiva del entorno de producción se establecerá cuando se disponga de los recursos de infraestructura y persistencia correspondientes.

### 6.11. Estado de validación

La compilación, el empaquetado, el versionado unificado y la ejecución local mediante el artefacto JAR han sido comprobados satisfactoriamente.

La construcción y el despliegue en Render de la versión 0.1.0, así como la validación de sus recursos remotos, se encuentran pendientes de ejecución.

## 7. Configuración básica

La configuración general de G3 se centraliza en el archivo:

`src/main/resources/application.properties`

La aplicación utiliza el mecanismo de configuración externa de Spring Boot para gestionar propiedades, perfiles de ejecución y variables de entorno.

Esta estrategia permite adaptar el comportamiento de G3 a los distintos entornos sin modificar el código fuente ni incorporar credenciales sensibles al repositorio.

### 7.1. Variables de entorno

El archivo `.env.example`, ubicado en el directorio raíz del repositorio, proporciona una plantilla de referencia para la configuración externa de la aplicación.

| Variable | Valor predeterminado | Obligatoriedad | Descripción |
|---|---|---|---|
| `JWT_SIGNING_KEY` | Sin valor | Obligatoria | Clave de firma JWT codificada en Base64. |
| `MAIL_HOST` | `smtp.gmail.com` | Opcional | Servidor SMTP. |
| `MAIL_PORT` | `587` | Opcional | Puerto del servidor SMTP. |
| `MAIL_USERNAME` | Vacío | Condicional | Cuenta utilizada para el envío de correo electrónico. |
| `MAIL_PASSWORD` | Vacío | Condicional | Credencial de autenticación SMTP. |
| `TELEGRAM_BOT_TOKEN` | Sin valor | Obligatoria | Token de autenticación del bot de Telegram. |
| `TELEGRAM_CHAT_ID` | Sin valor | Obligatoria | Identificador del grupo destinatario de las notificaciones. |
| `PREVENTIVE_GENERATION_CRON` | `0 0 6 * * *` | Opcional | Expresión cron de generación de preventivos. |
| `PREVENTIVE_GENERATION_ZONE` | `Europe/Madrid` | Opcional | Zona horaria de referencia del proceso programado. |
| `SPRING_PROFILES_ACTIVE` | Sin perfil específico | Opcional | Perfil activo de Spring Boot. |

La obligatoriedad indicada corresponde a la configuración común y a los perfiles `dev` y `prod`.

El perfil `test` proporciona valores específicos de prueba para las propiedades de seguridad e integraciones externas.

Las variables clasificadas como condicionales no son necesarias para iniciar la aplicación, pero sí para utilizar correctamente las funcionalidades de correo electrónico con la configuración SMTP actual.

### 7.2. Identificación de la aplicación

| Propiedad | Valor |
|---|---|
| `spring.application.name` | `g3` |

Esta propiedad identifica la aplicación dentro del ecosistema Spring Boot.

La versión del backend se establece en el archivo `pom.xml` y se incorpora a los metadatos de construcción mediante Spring Boot Maven Plugin.

### 7.3. Persistencia

Actualmente, G3 utiliza H2 como motor de base de datos relacional en memoria.

La configuración predeterminada de persistencia se establece mediante las siguientes propiedades:

| Propiedad | Valor |
|---|---|
| `spring.datasource.url` | `jdbc:h2:mem:g3;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` |
| `spring.datasource.username` | `sa` |
| `spring.datasource.password` | Vacío |
| `spring.jpa.hibernate.ddl-auto` | `create-drop` |
| `spring.jpa.defer-datasource-initialization` | `true` |
| `spring.sql.init.mode` | `always` |
| `spring.jpa.open-in-view` | `false` |

Hibernate se encarga de generar el esquema de base de datos durante el arranque de la aplicación.

La inicialización SQL se realiza posteriormente mediante el archivo:

`src/main/resources/data.sql`

La desactivación de Open EntityManager in View evita mantener abierto el contexto de persistencia durante todo el procesamiento de las peticiones HTTP.

La configuración actual no proporciona persistencia permanente. Los datos se pierden al finalizar el proceso de la aplicación.

El entorno remoto de desarrollo e integración alojado en Render utiliza igualmente H2 en memoria.

La configuración definitiva de persistencia para producción se incorporará cuando se disponga de los recursos correspondientes.

### 7.4. Seguridad JWT

G3 utiliza tokens JWT firmados mediante el algoritmo HS256 para la autenticación y protección de los recursos REST.

| Parámetro | Configuración |
|---|---|
| Algoritmo de firma | HS256 |
| Tipo de clave | Simétrica |
| Codificación de la clave | Base64 estándar |
| Longitud mínima | 256 bits (32 bytes decodificados) |
| Emisor | `g3` |
| Duración predeterminada del token | 15 minutos |

Las propiedades correspondientes se definen bajo el prefijo `security.jwt`:

```properties
security.jwt.signing-key=${JWT_SIGNING_KEY}
security.jwt.issuer=g3
security.jwt.access-token-ttl=15m
```

La configuración y validación de estas propiedades se realiza mediante las clases:

- `JwtProperties.java`
- `JwtConfiguration.java`

La clave de firma debe generarse mediante un mecanismo criptográficamente seguro y mantenerse fuera del repositorio.

La sustitución de la clave de firma implica la invalidación de los tokens emitidos con la clave anterior.

### 7.5. Notificaciones por correo electrónico

G3 utiliza Spring Mail para el envío de notificaciones mediante el protocolo SMTP.

El proyecto dispone de una cuenta de correo electrónico exclusiva para el envío de notificaciones, utilizando Gmail como proveedor SMTP.

La autenticación se realiza mediante una contraseña de aplicación de Google.

| Parámetro | Configuración predeterminada |
|---|---|
| Servidor SMTP | `smtp.gmail.com` |
| Puerto | 587 |
| Autenticación SMTP | Habilitada |
| STARTTLS | Habilitado |
| Tiempo máximo de conexión | 5000 ms |
| Tiempo máximo de lectura | 3000 ms |
| Tiempo máximo de escritura | 5000 ms |
| Remitente | Cuenta configurada en `MAIL_USERNAME` |
| Formato actual | Texto plano |

Las credenciales se proporcionan mediante las variables de entorno:

- `MAIL_USERNAME`
- `MAIL_PASSWORD`

La implementación del servicio se encuentra en:

`src/main/java/eus/birtlh/g3/notification/SmtpEmailNotificationService.java`

El contenido de las notificaciones podrá ampliarse durante la evolución funcional del proyecto.

### 7.6. Notificaciones mediante Telegram

G3 incorpora una integración con Telegram Bot API para el envío de notificaciones a un grupo privado asociado al proyecto.

La configuración se realiza mediante las siguientes propiedades:

```properties
telegram.bot-token=${TELEGRAM_BOT_TOKEN}
telegram.chat-id=${TELEGRAM_CHAT_ID}
```

| Parámetro | Descripción |
|---|---|
| `TELEGRAM_BOT_TOKEN` | Token de autenticación del bot. |
| `TELEGRAM_CHAT_ID` | Identificador del grupo privado destinatario. |

La comunicación con Telegram Bot API se realiza mediante peticiones HTTP POST utilizando `RestClient` de Spring Framework.

El servicio de notificación emplea la operación `sendMessage` y transmite los datos mediante el formato `application/x-www-form-urlencoded`.

La implementación se encuentra en:

`src/main/java/eus/birtlh/g3/notification/TelegramNotificationService.java`

El bot debe disponer de acceso y permisos suficientes para enviar mensajes al grupo configurado.

### 7.7. Generación automática de preventivos

G3 incorpora un proceso programado para generar automáticamente las ejecuciones de mantenimiento preventivo que han entrado en su ventana de aviso.

La planificación se configura mediante las siguientes propiedades:

```properties
preventive.generation.cron=${PREVENTIVE_GENERATION_CRON:0 0 6 * * *}
preventive.generation.zone=${PREVENTIVE_GENERATION_ZONE:Europe/Madrid}
```

| Parámetro | Configuración predeterminada |
|---|---|
| Frecuencia | Diaria |
| Hora de ejecución | 06:00 |
| Expresión cron | `0 0 6 * * *` |
| Zona horaria | `Europe/Madrid` |

La ejecución programada se implementa mediante Spring Scheduling y la anotación `@Scheduled`.

La clase `PreventiveGenerationScheduler` es responsable de iniciar el proceso, delegando la lógica de generación en `PreventiveGenerationService`.

La fecha de referencia utilizada para la generación se obtiene utilizando la misma zona horaria configurada para la ejecución programada.

Al finalizar cada ejecución, se registra mediante el sistema de logging el número de preventivos generados.

La planificación puede modificarse mediante variables de entorno sin necesidad de modificar el código fuente.

Para desactivar la ejecución programada puede utilizarse el valor especial `-`:

```properties
PREVENTIVE_GENERATION_CRON=-
```

El perfil `test` utiliza este mecanismo para evitar ejecuciones programadas durante las pruebas que activen dicho perfil.

### 7.8. Observabilidad y monitorización

G3 incorpora Spring Boot Actuator para proporcionar información sobre el estado de salud y las métricas de funcionamiento de la aplicación.

La exposición de endpoints se configura mediante:

```properties
management.endpoints.web.exposure.include=health,metrics
management.endpoint.health.show-details=never
```

| Endpoint | Finalidad | Acceso |
|---|---|---|
| `/actuator/health` | Consulta del estado de salud de la aplicación. | Público |
| `/actuator/metrics` | Consulta de métricas de funcionamiento. | Administrador |
| `/actuator/metrics/{metricName}` | Consulta de una métrica específica. | Administrador |

La exposición de información detallada sobre los componentes monitorizados está deshabilitada.

El endpoint `/actuator/health` se utiliza también como mecanismo de comprobación del estado del servicio desplegado en Render.

### 7.9. Configuración de OpenAPI

La documentación de la API REST se genera mediante Springdoc OpenAPI y Swagger UI.

La configuración general establece las siguientes propiedades:

```properties
springdoc.default-produces-media-type=application/json
springdoc.swagger-ui.operations-sorter=method
```

| Propiedad | Finalidad |
|---|---|
| `springdoc.default-produces-media-type` | Establece JSON como formato de respuesta documentado por defecto. |
| `springdoc.swagger-ui.operations-sorter` | Ordena las operaciones por método HTTP. |

La configuración adicional de los metadatos, autenticación JWT y ordenación de los grupos funcionales se centraliza en `OpenApiConfig.java`.

La versión de la documentación se obtiene dinámicamente de los metadatos de construcción del proyecto.

El procedimiento de acceso y utilización de Swagger UI se describe en el apartado 10, Acceso a la documentación de la API.

### 7.10. Gestión de la configuración externa

La configuración externa se proporciona mediante diferentes mecanismos según el entorno de ejecución.

| Entorno | Mecanismo de configuración |
|---|---|
| IntelliJ IDEA | Variables de entorno de la configuración de ejecución. |
| Terminal | Variables exportadas en la shell o cargadas desde un archivo `.env`. |
| Docker | Variables de entorno del contenedor. |
| Render | Variables de entorno configuradas en la plataforma. |
| Pruebas | Propiedades específicas del perfil `test`. |

Las variables de entorno pueden sobrescribir las propiedades correspondientes definidas en los archivos de configuración de Spring Boot.

Las credenciales reales, claves criptográficas y tokens de acceso no deben almacenarse en el repositorio de código fuente.

El archivo `.env.example` constituye exclusivamente una plantilla de configuración y no debe contener información sensible.

### 7.11. Configuración por entornos

G3 dispone de una configuración común y de tres perfiles específicos:

- `dev`: desarrollo local y remoto e integración.
- `test`: ejecución de pruebas automatizadas.
- `prod`: futuro entorno de producción.

Las características y los mecanismos de activación de estos perfiles se describen en el apartado 8, Perfiles de Spring Boot.

## 8. Perfiles de Spring Boot

G3 utiliza el mecanismo de perfiles de Spring Boot para adaptar la configuración de la aplicación a los distintos entornos de ejecución sin necesidad de modificar el código fuente.

La configuración se organiza mediante un archivo común y tres perfiles específicos, siguiendo el principio DRY (*Don't Repeat Yourself*) para reducir la duplicidad de propiedades y facilitar su mantenimiento.

### 8.1. Estructura de los archivos de configuración

```text
src/
├── main/
│   └── resources/
│       ├── application.properties
│       ├── application-dev.properties
│       ├── application-prod.properties
│       └── data.sql
└── test/
    └── resources/
        └── application-test.properties
```

| Archivo | Responsabilidad |
|---|---|
| `application.properties` | Configuración común y valores predeterminados. |
| `application-dev.properties` | Configuración específica de desarrollo e integración. |
| `application-test.properties` | Configuración específica de pruebas automatizadas. |
| `application-prod.properties` | Configuración específica del futuro entorno de producción. |

Las propiedades específicas del perfil activo complementan o sobrescriben las establecidas en el archivo común.

### 8.2. Configuración común

El archivo `application.properties` centraliza las propiedades compartidas por los distintos entornos:

- Identificación de la aplicación.
- Persistencia predeterminada mediante H2.
- Seguridad y autenticación JWT.
- Notificaciones mediante SMTP.
- Notificaciones mediante Telegram.
- Generación programada de preventivos.
- Observabilidad y monitorización.
- Documentación OpenAPI.

La configuración común permite ejecutar la aplicación sin activar expresamente un perfil específico, siempre que se proporcionen las variables de entorno necesarias.

### 8.3. Perfil de desarrollo (`dev`)

El perfil `dev` está destinado al desarrollo local y a la integración entre los distintos componentes de IndusAPP.

Actualmente, el archivo `application-dev.properties` hereda íntegramente la configuración común, sin necesidad de sobrescribir propiedades.

Sus principales características son:

- Base de datos H2 en memoria.
- Generación automática del esquema mediante Hibernate.
- Inicialización de datos mediante `data.sql`.
- Configuración externa de las credenciales de seguridad y notificaciones.
- Generación programada de mantenimientos preventivos.
- Disponibilidad de Swagger UI y OpenAPI.
- Monitorización mediante Spring Boot Actuator.

Este perfil constituye la configuración de referencia para:

- Desarrollo local mediante IntelliJ IDEA.
- Ejecución local mediante Maven Wrapper.
- Ejecución local mediante el artefacto JAR.
- Desarrollo remoto e integración con el frontend mediante Render.

Aunque los entornos local y remoto compartan el mismo perfil, pueden disponer de diferentes variables de entorno y credenciales.

### 8.4. Perfil de pruebas (`test`)

El perfil `test` proporciona una configuración específica para la futura ejecución de pruebas automatizadas.

Su archivo de configuración se encuentra en:

`src/test/resources/application-test.properties`

Esta ubicación permite mantener la configuración de pruebas separada de los recursos principales de la aplicación, evitando su incorporación al artefacto ejecutable durante el empaquetado estándar.

#### Persistencia de pruebas

El perfil utiliza una base de datos H2 en memoria independiente de la utilizada en desarrollo:

```properties
spring.datasource.url=jdbc:h2:mem:g3-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

El resto de las propiedades de persistencia se hereda de la configuración común.

#### Seguridad

Se utiliza una clave JWT específica de pruebas, codificada en Base64 y compatible con los requisitos criptográficos del algoritmo HS256.

Esta clave tiene una finalidad exclusivamente técnica y no debe utilizarse en otros entornos.

#### Integraciones externas

La configuración de pruebas establece valores específicos para los servicios de correo electrónico y Telegram.

| Parámetro | Configuración |
|---|---|
| Servidor SMTP | `localhost` |
| Puerto SMTP | 2525 |
| Autenticación SMTP | Deshabilitada |
| STARTTLS | Deshabilitado |
| Token de Telegram | Valor ficticio |
| Identificador de chat | Valor ficticio |

La configuración reduce la dependencia de las credenciales reales durante las pruebas.

No obstante, el aislamiento efectivo de las comunicaciones externas deberá garantizarse mediante la estrategia de pruebas correspondiente, utilizando mocks u otros mecanismos de sustitución de dependencias.

#### Planificación automática

La generación programada de preventivos se desactiva mediante la siguiente propiedad:

```properties
preventive.generation.cron=-
```

Esta configuración evita la ejecución automática de tareas programadas durante las pruebas que utilicen el perfil `test`.

#### Activación del perfil en pruebas

Las clases de prueba que requieran esta configuración podrán activar el perfil mediante la anotación:

```java
@ActiveProfiles("test")
```

La implementación de pruebas automatizadas se encuentra actualmente pendiente de desarrollo.

### 8.5. Perfil de producción (`prod`)

El perfil `prod` está reservado para el futuro entorno de producción de IndusAPP.

Actualmente, el archivo `application-prod.properties` hereda provisionalmente la configuración de persistencia H2 definida en el archivo común.

Esta configuración se mantiene hasta disponer de acceso a los recursos de infraestructura y a la base de datos definitiva de producción.

La separación del perfil permite incorporar posteriormente las propiedades específicas de dicho entorno sin modificar la configuración de desarrollo.

El perfil `prod` no constituye actualmente la configuración de referencia del entorno remoto alojado en Render.

### 8.6. Comparativa de perfiles

| Característica | `dev` | `test` | `prod` |
|---|---|---|---|
| Finalidad | Desarrollo e integración | Pruebas automatizadas | Producción futura |
| Motor de base de datos actual | H2 | H2 | H2 provisional |
| Identificador de base de datos | `g3` | `g3-test` | `g3` |
| Persistencia permanente | No | No | No, provisionalmente |
| Generación del esquema | `create-drop` | `create-drop` | `create-drop` |
| Inicialización SQL | Habilitada | Habilitada | Habilitada |
| Clave JWT | Externa | Específica de pruebas | Externa |
| Configuración SMTP | Externa | Local de pruebas | Externa |
| Configuración Telegram | Externa | Valores ficticios | Externa |
| Generación programada | Habilitada por defecto | Desactivada | Habilitada por defecto |
| Swagger UI | Habilitada | Heredada | Heredada |
| Actuator | Habilitado | Heredado | Heredado |

Los valores indicados corresponden a la configuración actual del proyecto y pueden sobrescribirse mediante los mecanismos de configuración externa de Spring Boot.

### 8.7. Activación de perfiles

El perfil activo puede establecerse mediante diferentes mecanismos.

#### Variables de entorno

**Linux y macOS:**

```bash
export SPRING_PROFILES_ACTIVE=dev
```

**Windows (PowerShell):**

```powershell
$env:SPRING_PROFILES_ACTIVE="dev"
```

#### IntelliJ IDEA

En la configuración de ejecución de `G3Application`, incorporar la siguiente variable en el apartado Environment variables:

```properties
SPRING_PROFILES_ACTIVE=dev
```

#### Maven Wrapper

**Linux y macOS:**

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

#### Artefacto JAR

```bash
java -jar target/g3-0.1.0.jar --spring.profiles.active=dev
```

#### Docker

El perfil puede establecerse mediante la variable de entorno del contenedor:

```bash
docker run --rm \
  --name g3 \
  -p 8080:8080 \
  -e PORT=8080 \
  -e SPRING_PROFILES_ACTIVE=dev \
  --env-file .env \
  g3:0.1.0
```

#### Render

El perfil previsto para el entorno remoto de desarrollo e integración se establece desde el apartado Environment del servicio:

```properties
SPRING_PROFILES_ACTIVE=dev
```

### 8.8. Distribución de entornos

| Entorno | Plataforma o mecanismo | Perfil |
|---|---|---|
| Desarrollo local | IntelliJ IDEA | `dev` |
| Desarrollo local | Maven Wrapper | `dev` |
| Ejecución local del artefacto | Java / Docker | `dev` |
| Desarrollo remoto e integración | Render | `dev` |
| Pruebas automatizadas | Maven / IDE | `test` |
| Producción futura | Pendiente de definición | `prod` |

La selección del perfil de Spring Boot es independiente de la plataforma de ejecución y de la rama Git utilizada.

Por tanto, el despliegue de G3 desde la rama `main` en Render no implica que dicho servicio constituya un entorno de producción.

### 8.9. Mantenimiento y evolución de la configuración

La distribución de propiedades sigue los siguientes criterios:

- Las propiedades compartidas se mantienen en `application.properties`.
- Los perfiles específicos únicamente sobrescriben aquellas propiedades que requieren valores diferentes.
- Las credenciales y los secretos se proporcionan mediante configuración externa.
- Los recursos específicos de pruebas se mantienen separados de los recursos principales.
- Las particularidades de producción se incorporarán cuando estén disponibles los recursos correspondientes.

Esta estrategia facilita la evolución del proyecto, reduce la duplicidad de configuración y permite mantener un comportamiento coherente entre los distintos entornos.

## 9. Ejecución de pruebas

G3 incorpora la infraestructura necesaria para la implementación y ejecución de pruebas automatizadas mediante las herramientas de testing del ecosistema Spring Boot y Java.

Actualmente, la implementación de las pruebas automatizadas se encuentra pendiente de desarrollo. No obstante, las dependencias, el perfil de ejecución y la configuración del ciclo de construcción están preparados para su incorporación progresiva.

### 9.1. Stack tecnológico de pruebas

| Tecnología | Versión | Finalidad |
|---|---|---|
| Spring Boot Test | 4.1.1 | Soporte para pruebas de aplicaciones Spring Boot. |
| Spring Security Test | 7.1.1 | Pruebas de autenticación, autorización y seguridad. |
| JUnit | 6.0.3 | Definición y ejecución de pruebas automatizadas. |
| Mockito | 5.23.0 | Simulación de dependencias y aislamiento de componentes. |
| AssertJ | 3.27.7 | Definición de aserciones. |
| H2 Database | 2.4.240 | Persistencia relacional en memoria para pruebas. |
| Maven Surefire Plugin | 3.5.6 | Ejecución de pruebas durante el ciclo de construcción de Maven. |
| Postman | — | Validación manual de los servicios REST. |

Las dependencias de testing se gestionan mediante Maven.

### 9.2. Estructura de pruebas

La estructura de directorios prevista sigue las convenciones estándar de Maven:

```text
src/
├── main/
│   ├── java/
│   └── resources/
└── test/
    ├── java/
    └── resources/
        └── application-test.properties
```

| Directorio | Finalidad |
|---|---|
| `src/test/java/` | Implementación de las clases de prueba. |
| `src/test/resources/` | Recursos y configuración específicos de pruebas. |
| `target/surefire-reports/` | Informes generados por Maven Surefire tras la ejecución de pruebas. |

La organización de los paquetes de pruebas seguirá preferentemente la estructura funcional del código fuente principal.

### 9.3. Configuración del entorno de pruebas

G3 dispone de un perfil específico denominado `test`, cuya configuración se encuentra en:

`src/test/resources/application-test.properties`

Este perfil proporciona:

- Una base de datos H2 en memoria independiente, denominada `g3-test`.
- Una clave JWT específica de pruebas.
- Configuración SMTP local de pruebas.
- Valores ficticios para las credenciales de Telegram.
- Desactivación de la generación programada de preventivos.

Las pruebas que requieran la carga del contexto de Spring podrán activar este perfil mediante:

```java
@ActiveProfiles("test")
```

La configuración está orientada a reducir la dependencia de los servicios externos utilizados en los entornos de desarrollo.

El aislamiento efectivo de dichos servicios deberá garantizarse mediante mocks, servidores de prueba u otros mecanismos de sustitución de dependencias.

Las características detalladas del perfil se describen en el apartado 8, Perfiles de Spring Boot.

### 9.4. Ejecución de pruebas mediante Maven Wrapper

La ejecución de las pruebas automatizadas se integra en el ciclo de construcción de Maven.

Todos los comandos deben ejecutarse desde el directorio raíz del proyecto.

#### Ejecución de todas las pruebas

**Linux y macOS:**

```bash
./mvnw test
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd test
```

#### Limpieza y ejecución de pruebas

Permite eliminar los artefactos generados anteriormente antes de iniciar la ejecución.

**Linux y macOS:**

```bash
./mvnw clean test
```

**Windows (PowerShell):**

```powershell
.\mvnw.cmd clean test
```

#### Ejecución de una clase de prueba específica

```bash
./mvnw test -Dtest=NombreTest
```

#### Ejecución de un método de prueba específico

```bash
./mvnw test -Dtest=NombreTest#nombreMetodo
```

Los dos últimos comandos constituyen ejemplos de utilización de Maven Surefire y serán aplicables una vez implementadas las correspondientes clases y métodos de prueba.

### 9.5. Integración de las pruebas en el ciclo de construcción

Las pruebas gestionadas mediante Maven Surefire se ejecutan durante la fase `test` del ciclo de construcción de Maven.

| Comando | Comportamiento |
|---|---|
| `./mvnw test` | Compila y ejecuta las pruebas disponibles. |
| `./mvnw clean test` | Limpia el proyecto y ejecuta las pruebas disponibles. |
| `./mvnw clean package` | Ejecuta las pruebas disponibles y genera el artefacto JAR. |
| `./mvnw clean verify` | Ejecuta el ciclo de construcción hasta la fase de verificación. |
| `./mvnw clean package -DskipTests` | Genera el artefacto sin ejecutar las pruebas. |

La construcción de la imagen Docker utiliza actualmente el siguiente comando:

```bash
./mvnw -B clean package -DskipTests
```

Por tanto, las pruebas no se ejecutan durante la construcción de la imagen Docker utilizada para el despliegue en Render.

La validación mediante pruebas automatizadas deberá realizarse previamente a la generación y publicación de los artefactos cuando dichas pruebas estén implementadas.

### 9.6. Ejecución de pruebas desde IntelliJ IDEA

IntelliJ IDEA permite ejecutar las pruebas compatibles con JUnit directamente desde el entorno de desarrollo.

Una vez implementadas, podrán ejecutarse de manera individual o agrupada:

- Por método de prueba.
- Por clase de prueba.
- Por paquete.
- Por conjunto completo de pruebas.

El entorno de desarrollo proporcionará información sobre el resultado de las ejecuciones, las excepciones producidas y las aserciones no satisfechas.

### 9.7. Estrategia de pruebas prevista

La futura implementación de pruebas automatizadas contempla diferentes niveles de validación.

| Tipo de prueba | Finalidad | Herramientas previstas |
|---|---|---|
| Pruebas unitarias | Validar componentes y reglas de negocio de forma aislada. | JUnit, Mockito, AssertJ |
| Pruebas de integración | Verificar la interacción entre componentes de la aplicación. | Spring Boot Test, JUnit |
| Pruebas de persistencia | Validar repositorios, consultas y operaciones sobre entidades. | Spring Data JPA, H2 |
| Pruebas de la API REST | Verificar endpoints, validaciones y respuestas HTTP. | Spring Boot Test, MockMvc |
| Pruebas de seguridad | Validar autenticación JWT y autorización basada en roles. | Spring Security Test |
| Pruebas de integraciones externas | Verificar el comportamiento de los servicios de notificación sin depender de servicios reales. | Mockito y mecanismos de simulación |

#### Ámbitos funcionales previstos

La implementación progresiva de pruebas estará orientada a validar los principales componentes funcionales de G3:

- Autenticación y emisión de tokens JWT.
- Autorización y control de acceso basado en roles.
- Gestión de usuarios.
- Gestión de activos industriales.
- Gestión de plantillas de mantenimiento preventivo.
- Asignación de planes preventivos a máquinas.
- Generación automática de preventivos.
- Ejecución y seguimiento de mantenimientos.
- Gestión de incidencias.
- Notificaciones mediante correo electrónico y Telegram.
- Validación de datos de entrada y tratamiento de errores.
- Integridad y consistencia de las operaciones de persistencia.

Se prestará especial atención a las reglas de negocio relacionadas con la planificación, generación y ejecución del mantenimiento preventivo.

### 9.8. Validación mediante Postman

G3 dispone de una colección unificada de Postman destinada a facilitar la validación de los endpoints de la API REST en los distintos entornos de desarrollo e integración.

La colección y los archivos de configuración de los entornos se encuentran en el directorio `postman/` del repositorio:

```text
postman/
├── G3Application.postman_collection.json
├── G3-Local.postman_environment.json
└── G3-Render.postman_environment.json
```

La utilización de una única colección permite centralizar el mantenimiento de las peticiones HTTP, evitando duplicidades e inconsistencias entre los distintos entornos de ejecución.

La colección permite realizar comprobaciones sobre:

- Autenticación y obtención de tokens JWT.
- Autorización y acceso a recursos protegidos.
- Operaciones sobre los distintos recursos de la API.
- Códigos de estado HTTP.
- Estructura y contenido de las respuestas.
- Validación de datos de entrada.
- Comportamiento ante solicitudes incorrectas.
- Estado de salud y métricas de la aplicación.

#### Validaciones automatizadas de autenticación

La petición de inicio de sesión incorpora un script JavaScript que permite:

- Comprobar que la autenticación satisfactoria devuelve HTTP 200.
- Verificar la presencia del token JWT en la respuesta.
- Almacenar automáticamente el token en el entorno activo.
- Eliminar el token anterior cuando se ejecuta una nueva petición de autenticación.

Se ha comprobado localmente que las credenciales válidas generan una respuesta HTTP 200 y que las credenciales incorrectas generan una respuesta HTTP 401, sin conservar el token de autenticación anterior.

Asimismo, se ha validado la independencia de los tokens entre los entornos Local y Render.

Estas comprobaciones complementan la validación manual de la API, pero no constituyen una suite completa de pruebas automatizadas ni proporcionan métricas de cobertura de código.

El procedimiento de importación, configuración y utilización de la colección se describe en el apartado 10, Acceso a la documentación de la API.

### 9.9. Informes y cobertura de pruebas

Maven Surefire genera los informes correspondientes a las pruebas ejecutadas en el directorio:

`target/surefire-reports/`

Estos informes permiten consultar los resultados de ejecución, incluyendo el número de pruebas realizadas, errores, fallos y pruebas omitidas.

Actualmente, G3 no dispone de resultados de ejecución de pruebas automatizadas ni de métricas de cobertura de código.

La incorporación de mecanismos específicos de análisis de cobertura se valorará durante la evolución de la estrategia de pruebas.

### 9.10. Estado actual de validación

| Elemento | Estado |
|---|---|
| Dependencias de testing | Incorporadas |
| Maven Surefire Plugin | Disponible |
| Perfil específico de pruebas | Configurado |
| Base de datos independiente de pruebas | Configurada |
| Clave JWT específica de pruebas | Configurada |
| Desactivación del scheduler en pruebas | Configurada |
| Colecciones de Postman | Disponibles |
| Compilación mediante Maven | Verificada |
| Pruebas unitarias automatizadas | Pendientes de implementación |
| Pruebas de integración automatizadas | Pendientes de implementación |
| Pruebas de seguridad automatizadas | Pendientes de implementación |
| Informes de ejecución de pruebas | No disponibles |
| Métricas de cobertura de código | No disponibles |

La ejecución satisfactoria de Maven sin pruebas implementadas únicamente acredita la correcta finalización del proceso de construcción, pero no constituye una validación funcional automatizada de la aplicación.

La incorporación de pruebas automatizadas forma parte de la evolución técnica prevista para G3.

## 10. Acceso a la documentación de la API

G3 incorpora documentación interactiva de su API REST mediante Springdoc OpenAPI y Swagger UI.

La documentación se genera a partir del código fuente, las anotaciones y la configuración de la aplicación, facilitando la consulta de los contratos de la API y la integración con el frontend de IndusAPP.

Como herramienta complementaria, el proyecto proporciona una colección unificada de Postman con configuraciones independientes para los distintos entornos de ejecución.

### 10.1. Tecnologías de documentación

| Tecnología | Versión | Finalidad |
|---|---|---|
| Springdoc OpenAPI | 3.2.1 | Generación de la documentación de la API REST. |
| Swagger Core | 3.0.0 | Soporte para la definición y representación de la especificación OpenAPI. |
| Swagger UI | 5.35.1 | Interfaz interactiva de consulta y ejecución de operaciones. |
| OpenAPI Specification | 3.1 | Estándar de descripción de interfaces REST. |
| Postman | — | Ejecución y validación de peticiones HTTP. |
| Postman Collection | 2.1.0 | Formato de intercambio de colecciones de peticiones. |

### 10.2. Metadatos y versionado de la API

La configuración general de OpenAPI se centraliza en la clase `OpenApiConfig.java`.

| Metadato | Valor |
|---|---|
| Título | G3 Application API |
| Versión actual | 0.1.0 |
| Especificación | OpenAPI 3.1 |
| Formato de respuesta predeterminado | `application/json` |
| Mecanismo de autenticación | HTTP Bearer JWT |

La versión de la documentación se obtiene dinámicamente mediante `BuildProperties`, utilizando los metadatos generados por Spring Boot Maven Plugin durante el proceso de construcción.

El archivo `pom.xml` constituye la fuente única de referencia para el versionado de la aplicación.

Este mecanismo mantiene la correspondencia entre la versión del proyecto, el artefacto ejecutable y la documentación de la API, evitando la necesidad de actualizar manualmente la versión en `OpenApiConfig.java`.

### 10.3. Acceso a Swagger UI

Swagger UI proporciona una interfaz web interactiva para consultar y ejecutar las operaciones documentadas de la API REST.

| Entorno | URL |
|---|---|
| Desarrollo local | http://localhost:8080/swagger-ui/index.html |
| Desarrollo remoto e integración | https://g3application.onrender.com/swagger-ui/index.html |

Swagger UI forma parte de la aplicación Spring Boot y no requiere una instalación ni un despliegue independiente.

La interfaz permite:

- Consultar los recursos y operaciones REST documentados.
- Identificar los métodos HTTP asociados a cada operación.
- Consultar los parámetros de ruta y de consulta.
- Examinar los modelos de datos de entrada y salida.
- Consultar las estructuras JSON y los códigos de respuesta documentados.
- Identificar los requisitos de autenticación.
- Ejecutar peticiones HTTP directamente desde la interfaz.
- Consultar las respuestas obtenidas.

La información disponible para cada operación depende del nivel de documentación implementado en el código fuente.

### 10.4. Acceso a la especificación OpenAPI

G3 proporciona la especificación OpenAPI en formato JSON.

| Entorno | URL |
|---|---|
| Desarrollo local | http://localhost:8080/v3/api-docs |
| Desarrollo remoto e integración | https://g3application.onrender.com/v3/api-docs |

La especificación OpenAPI constituye una representación estructurada y procesable del contrato documentado de la API.

Puede utilizarse para:

- Consultar los contratos de comunicación entre frontend y backend.
- Importar la definición de la API en herramientas compatibles con OpenAPI.
- Generar documentación técnica adicional.
- Facilitar la generación de clientes HTTP.
- Apoyar futuros procesos de validación de contratos.

La especificación se genera dinámicamente a partir de la aplicación en ejecución.

### 10.5. Organización funcional de la documentación

Los recursos de la API se organizan mediante etiquetas OpenAPI (*tags*), agrupando las operaciones según su ámbito funcional.

El orden de presentación se establece mediante la configuración de `OpenApiConfig.java`.

| Grupo funcional | Responsabilidad |
|---|---|
| Autenticación | Autenticación de usuarios y obtención de tokens JWT. |
| Usuarios | Gestión de los usuarios de la aplicación. |
| Máquinas | Gestión de los activos industriales. |
| Planes preventivos | Gestión de las plantillas de mantenimiento preventivo. |
| Asignaciones de planes preventivos | Vinculación de los planes preventivos a las máquinas. |
| Preventivos | Gestión, ejecución y seguimiento de los mantenimientos preventivos. |
| Incidencias de preventivos | Gestión de las incidencias derivadas del mantenimiento preventivo. |
| Incidencias | Gestión y seguimiento de incidencias industriales. |

Dentro de cada grupo, las operaciones se ordenan por método HTTP mediante la siguiente propiedad:

```properties
springdoc.swagger-ui.operations-sorter=method
```

### 10.6. Autenticación en la API

G3 utiliza autenticación basada en tokens JWT y autorización basada en roles.

La configuración OpenAPI incorpora un esquema de seguridad denominado `bearerAuth`.

| Parámetro | Configuración |
|---|---|
| Nombre del esquema | `bearerAuth` |
| Tipo | HTTP |
| Esquema | Bearer |
| Formato del token | JWT |
| Algoritmo de firma utilizado por G3 | HS256 |
| Duración predeterminada del token | 15 minutos (900 segundos) |

#### Endpoint de autenticación

| Parámetro | Valor |
|---|---|
| Método HTTP | POST |
| Ruta | `/api/auth/login` |
| Content-Type | `application/json` |
| Autenticación previa | No requerida |
| DTO de entrada | `LoginRequest` |
| DTO de salida | `ApiSuccessResponse<AuthResponse>` |

La operación de autenticación está expresamente excluida del requisito global de seguridad de OpenAPI mediante la anotación `@SecurityRequirements`.

Esta exclusión se ha verificado en la especificación OpenAPI generada por la aplicación.

#### Cuerpo de la petición

```json
{
  "email": "usuario@example.com",
  "password": "<CONTRASEÑA>"
}
```

| Atributo | Tipo | Obligatorio | Descripción |
|---|---|---|---|
| `email` | String | Sí | Dirección de correo electrónico del usuario. |
| `password` | String | Sí | Contraseña del usuario. |

El correo electrónico se normaliza eliminando los espacios extremos y convirtiendo su contenido a minúsculas antes de su validación.

La contraseña se conserva sin transformaciones para permitir su comprobación frente al hash almacenado.

#### Datos de respuesta

Tras una autenticación correcta, el objeto `AuthResponse` se incorpora al atributo `data` de la estructura común `ApiSuccessResponse`.

| Atributo | Tipo | Descripción |
|---|---|---|
| `data.accessToken` | String | Token JWT de acceso. |
| `data.tokenType` | String | Tipo de token, Bearer. |
| `data.expiresIn` | Long | Duración de validez del token expresada en segundos. |

Con la configuración predeterminada, el token dispone de una duración de 900 segundos.

#### Códigos de respuesta documentados

| Código HTTP | Descripción |
|---|---|
| 200 OK | Inicio de sesión correcto. |
| 400 Bad Request | Las credenciales no tienen un formato válido. |
| 401 Unauthorized | Las credenciales no son válidas o el usuario está deshabilitado. |

Las credenciales de los usuarios iniciales se distribuyen de forma privada entre los integrantes del Grupo 3 y no se incluyen en esta documentación.

### 10.7. Autenticación mediante Swagger UI

Para ejecutar operaciones protegidas desde Swagger UI es necesario obtener previamente un token JWT.

#### Obtención del token

1. Acceder a Swagger UI.
2. Desplegar el grupo funcional **Autenticación**.
3. Seleccionar la operación `POST /api/auth/login`.
4. Pulsar **Try it out**.
5. Introducir el correo electrónico y la contraseña de un usuario válido.
6. Ejecutar la petición mediante **Execute**.
7. Obtener el valor del atributo `data.accessToken` de la respuesta.

#### Configuración de la autorización

1. Pulsar el botón **Authorize**, situado en la parte superior de Swagger UI.
2. Localizar el esquema de seguridad `bearerAuth`.
3. Introducir el token JWT sin añadir manualmente el prefijo `Bearer`.
4. Confirmar la autorización.
5. Cerrar la ventana de configuración.

Swagger UI incorporará automáticamente la cabecera de autenticación en las peticiones correspondientes a operaciones protegidas por dicho esquema:

```http
Authorization: Bearer <JWT_TOKEN>
```

El token permanecerá sujeto a su periodo de validez y a los permisos asociados al usuario autenticado.

Cuando expire, será necesario realizar nuevamente el proceso de autenticación.

### 10.8. Autorización basada en roles

G3 distingue tres roles funcionales:

| Rol | Autoridad |
|---|---|
| Administrador | `ROLE_ADMINISTRATOR` |
| Inspector | `ROLE_INSPECTOR` |
| Técnico de mantenimiento | `ROLE_MAINTENANCE_TECHNICIAN` |

La autenticación mediante JWT no implica que el usuario disponga de acceso a todas las operaciones de la API.

Cada operación está sujeta a las reglas de autorización establecidas en la configuración de seguridad y a las restricciones funcionales correspondientes.

La ejecución de peticiones desde Swagger UI está sometida a las mismas restricciones de seguridad que las peticiones realizadas desde Postman, el frontend de IndusAPP o cualquier otro cliente HTTP.

### 10.9. Accesibilidad y seguridad de la documentación

La configuración de Spring Security permite el acceso sin autenticación a los siguientes recursos de documentación:

```text
/swagger-ui/**
/v3/api-docs/**
```

El acceso público a la documentación no supone la desactivación de los mecanismos de autenticación y autorización de los recursos protegidos.

La disponibilidad pública de Swagger UI y OpenAPI está orientada a facilitar el desarrollo y la integración entre los componentes de IndusAPP.

La política de exposición de la documentación en el futuro entorno de producción deberá establecerse conforme a los requisitos de seguridad correspondientes.

### 10.10. Colección de Postman

G3 proporciona una colección unificada de Postman denominada `G3 API`, que permite ejecutar peticiones HTTP contra los distintos entornos de ejecución.

La utilización de una única colección permite centralizar la definición de las peticiones y separar la configuración específica de cada entorno.

#### Estructura de archivos

```text
postman/
├── G3Application.postman_collection.json
├── G3-Local.postman_environment.json
└── G3-Render.postman_environment.json
```

| Archivo | Finalidad |
|---|---|
| `G3Application.postman_collection.json` | Colección común de peticiones de la API REST. |
| `G3-Local.postman_environment.json` | Configuración del entorno de desarrollo local. |
| `G3-Render.postman_environment.json` | Configuración del entorno remoto de desarrollo e integración. |

#### Organización funcional

La colección organiza las peticiones en los siguientes grupos:

- Observabilidad.
- Autenticación.
- Usuarios.
- Máquinas.
- Planes preventivos.
- Asignaciones preventivas.
- Preventivos.
- Incidencias.

#### Características de la colección

La colección incorpora:

- Parametrización de la URL base.
- Configuración independiente de credenciales por entorno.
- Autorización Bearer heredada a nivel de colección.
- Obtención y almacenamiento automático del token JWT.
- Validación automatizada básica de la respuesta de autenticación.
- Parametrización de identificadores de recursos.
- Parametrización de filtros y paginación.
- Peticiones de observabilidad mediante Spring Boot Actuator.

### 10.11. Configuración de entornos en Postman

La configuración específica de cada entorno se mantiene separada de la colección de peticiones.

#### URLs de los entornos

| Entorno | URL base |
|---|---|
| Local | `http://localhost:8080` |
| Render | `https://g3application.onrender.com` |

#### Variables de entorno

| Variable | Finalidad |
|---|---|
| `baseUrl` | URL base del entorno seleccionado. |
| `loginEmail` | Correo electrónico del usuario utilizado para autenticarse. |
| `loginPassword` | Contraseña del usuario. |
| `accessToken` | Token JWT obtenido durante el inicio de sesión. |

Estas variables se gestionan de forma independiente en cada entorno.

La separación permite utilizar distintas credenciales y tokens JWT para el desarrollo local y remoto, evitando compartir accidentalmente el token obtenido en un entorno con el otro.

#### Variables de colección

Las variables funcionales compartidas se mantienen a nivel de colección.

Entre ellas se incluyen:

| Variable | Finalidad |
|---|---|
| `page` | Número de página solicitado. |
| `size` | Número de elementos por página. |
| `userId` | Identificador de usuario. |
| `inspectorId` | Identificador de inspector. |
| `technicianId` | Identificador de técnico de mantenimiento. |
| `machineId` | Identificador de máquina. |
| `preventivePlanId` | Identificador de plan preventivo. |
| `preventivePlanAssignmentId` | Identificador de asignación preventiva. |
| `preventiveId` | Identificador de ejecución preventiva. |
| `incidentId` | Identificador de incidencia. |

La colección incorpora adicionalmente variables específicas para realizar búsquedas, aplicar filtros y proporcionar valores de ejemplo.

Los identificadores deberán ajustarse a los datos disponibles en el entorno seleccionado antes de ejecutar operaciones que dependan de recursos existentes.

### 10.12. Utilización de Postman

#### Importación y preparación

1. Abrir Postman.
2. Importar el archivo `G3Application.postman_collection.json`.
3. Importar los archivos de entorno Local y Render.
4. Seleccionar el entorno sobre el que se desea trabajar.
5. Comprobar el valor de `baseUrl`.
6. Configurar las variables `loginEmail` y `loginPassword` con las credenciales correspondientes.

#### Autenticación y gestión automática del token

Para autenticarse:

1. Acceder al grupo **Autenticación**.
2. Ejecutar la petición **Iniciar sesión**.
3. Comprobar que la respuesta devuelve HTTP 200.
4. Verificar los resultados de las comprobaciones automatizadas.
5. Ejecutar las operaciones protegidas correspondientes.

La petición de inicio de sesión incorpora un script de posrespuesta (*Post-response Script*) que elimina el token anterior, comprueba el resultado de la autenticación y almacena el nuevo token JWT en el entorno activo.

El almacenamiento se realiza mediante:

```javascript
pm.environment.set("accessToken", accessToken);
```

La eliminación del token anterior se realiza mediante:

```javascript
pm.environment.unset("accessToken");
```

Las peticiones protegidas reutilizan automáticamente el valor de `accessToken` mediante la autorización Bearer heredada de la colección.

No es necesario copiar manualmente el token JWT en cada petición.

En caso de autenticación incorrecta, la aplicación devuelve HTTP 401 y el script no conserva el token anterior.

#### Cambio de usuario o entorno

Para cambiar de usuario, deberán actualizarse las variables `loginEmail` y `loginPassword` y ejecutarse nuevamente la petición de autenticación.

Para cambiar de entorno, deberá seleccionarse el entorno correspondiente en Postman.

Los tokens JWT se mantienen de forma independiente para cada entorno.

Determinados flujos de trabajo requieren utilizar diferentes usuarios en función del rol y de su relación con el recurso.

Por ejemplo, el flujo de gestión de incidencias puede requerir autenticarse sucesivamente como inspector y como técnico de mantenimiento asignado.

#### Protección de credenciales

Los archivos de colección y entorno distribuidos mediante el repositorio no deben contener credenciales reales ni tokens JWT vigentes.

Los valores sensibles deberán mantenerse en la configuración privada de cada desarrollador, evitando compartirlos o incorporarlos a los archivos exportados.

Las operaciones de creación, actualización y transición de estados modifican los datos de la aplicación, por lo que deberán ejecutarse de forma controlada.

### 10.13. Integración con el frontend

La documentación de la API constituye una referencia técnica para la integración del frontend de IndusAPP con G3.

| Herramienta | Utilización principal |
|---|---|
| Swagger UI | Consulta interactiva de contratos y ejecución de operaciones. |
| OpenAPI JSON | Representación estructurada de la definición de la API. |
| Postman | Ejecución parametrizada, reutilización y validación de peticiones HTTP. |

El equipo de desarrollo podrá utilizar estos recursos para identificar:

- Los endpoints disponibles.
- Los métodos HTTP asociados.
- Los parámetros requeridos.
- Los modelos de datos de entrada y salida.
- Las estructuras JSON utilizadas en la comunicación.
- Los códigos de respuesta HTTP.
- Los requisitos de autenticación y autorización.

Estas herramientas facilitan la integración y validación funcional, pero no sustituyen a una estrategia completa de pruebas automatizadas.

### 10.14. Mantenimiento de la documentación

La documentación de la API debe evolucionar de forma coordinada con la implementación del backend.

Las modificaciones que afecten a los contratos de comunicación deberán reflejarse en la documentación correspondiente, especialmente cuando impliquen cambios en:

- Rutas de los endpoints y métodos HTTP.
- Parámetros de entrada.
- DTO y esquemas de datos.
- Estructuras de respuesta.
- Códigos de estado HTTP.
- Validaciones.
- Requisitos de autenticación y autorización.

Para la documentación de los contratos se utilizan las anotaciones OpenAPI disponibles en controladores y DTO.

| Anotación | Finalidad |
|---|---|
| `@Tag` | Agrupación funcional de operaciones. |
| `@Operation` | Descripción de operaciones. |
| `@ApiResponse` | Documentación de respuestas HTTP. |
| `@ApiResponses` | Agrupación de respuestas HTTP. |
| `@Schema` | Documentación de modelos y atributos. |
| `@SecurityRequirements` | Definición o exclusión de requisitos de seguridad. |

La colección unificada de Postman deberá mantenerse sincronizada con la evolución de los servicios REST.

La versión de la aplicación mostrada en Swagger UI se actualizará automáticamente a partir de la versión establecida en `pom.xml`, mediante los metadatos generados durante el proceso de construcción.

### 10.15. Estado actual de validación

| Elemento | Estado |
|---|---|
| Integración de Springdoc OpenAPI | Implementada |
| Integración de Swagger UI | Implementada |
| Configuración de OpenAPI 3.1 | Implementada |
| Esquema de seguridad Bearer JWT | Configurado |
| Agrupación funcional de operaciones | Configurada |
| Versionado dinámico mediante BuildProperties | Validado |
| Acceso local a Swagger UI | Validado |
| Visualización de la versión 0.1.0 | Validada localmente |
| Exclusión de autenticación previa en el login | Validada |
| Autenticación con credenciales correctas | Validada mediante HTTP 200 |
| Autenticación con credenciales incorrectas | Validada mediante HTTP 401 |
| Colección unificada de Postman | Implementada |
| Gestión automática del token JWT | Validada localmente |
| Eliminación del token tras autenticación fallida | Validada localmente |
| Independencia de tokens entre entornos | Validada |
| Archivos de entorno Local y Render | Disponibles |
| Swagger UI en Render | Pendiente de despliegue |
| Especificación OpenAPI en Render | Pendiente de despliegue |
| Validación de la colección contra Render | Pendiente de despliegue |

La documentación interactiva se encuentra disponible en el entorno de desarrollo local.

Su disponibilidad y funcionamiento en el entorno remoto de desarrollo e integración serán verificados tras el despliegue de la versión 0.1.0.

## 11. Documentación técnica complementaria

**Estado: pendiente de elaboración.**

Este apartado deberá disponer de los enlaces a la documentación técnica complementaria de G3, incluyendo la arquitectura del software, el modelo de datos, las reglas de negocio, la seguridad, los contratos de la API REST, las integraciones externas, los procedimientos de despliegue y la estrategia de pruebas.

La documentación se incorporará progresivamente al directorio `docs/` del repositorio y se mantendrá actualizada conforme evolucione el proyecto.

Actualmente, la elaboración de estos documentos y la incorporación de sus correspondientes enlaces se encuentran pendientes.
