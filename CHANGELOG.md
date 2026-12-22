# Changelog

## [Unreleased]

## [0.8.0] - 2026-12-22

### Added

- Los administradores pueden consultar las máquinas agrupadas por su ubicación actual y los
  totales históricos de preventivos e incidencias de cada máquina en `GET /api/dashboard/admin/by-location`.
- Los administradores pueden consultar los preventivos y las incidencias de una máquina en
  `GET /api/preventives/by-machine/{machineId}` y `GET /api/incidents/by-machine/{machineId}`.
  Ambos listados son paginados y se ordenan por ID descendente.
- Los técnicos pueden filtrar por gravedad sus incidencias asignadas con
  `GET /api/incidents/me/by-severity`. Los inspectores pueden filtrar las que comunicaron con
  `GET /api/incidents/reported-by-me/by-severity` y las que tienen a su cargo con
  `GET /api/incidents/managed-by-me/by-severity`. Las tres rutas usan `severity` y devuelven
  resultados paginados por ID descendente.

### Fixed

- El bloqueo temporal de inicio de sesión se mantiene hasta su vencimiento aunque termine la
  ventana de recuento de intentos fallidos.

## [0.7.0] - 2026-12-21

### Changed

- Los administradores pueden buscar usuarios por coincidencia parcial del código funcional con
  `GET /api/users/by-code?code=7040`. La respuesta es paginada y se ordena por ID descendente.
  Esta ruta sustituye a `GET /api/users/by-code/{userCode}`.
- La búsqueda de máquinas por código patrimonial (`GET /api/machines/by-asset-code`)
  requiere el rol de administrador.
- Los administradores pueden buscar planes preventivos por coincidencia parcial del código funcional con
  `GET /api/preventive-plans/by-code?code=PLN00041`. La respuesta es paginada y se ordena por ID descendente.
  Esta ruta sustituye a `GET /api/preventive-plans/by-code/{preventivePlanCode}`.
- Los administradores pueden buscar asignaciones de planes preventivos por coincidencia parcial del código funcional con
  `GET /api/preventive-plan-assignments/by-code?code=PPA00001`. La respuesta es paginada y se ordena por ID descendente.
  Esta ruta sustituye a `GET /api/preventive-plan-assignments/by-code/{preventivePlanAssignmentCode}`.
- Los administradores pueden buscar preventivos por coincidencia parcial del código funcional con
  `GET /api/preventives/by-code?code=PRV0032`. La respuesta es paginada y se ordena por ID descendente.
  Esta ruta sustituye a `GET /api/preventives/by-code/{preventiveCode}`.
- Los inspectores pueden buscar sus preventivos asignados por código funcional con
  `GET /api/preventives/me/by-code` o filtrarlos por estado con `GET /api/preventives/me/by-status`.
- Los administradores pueden buscar incidencias por coincidencia parcial del código funcional mediante
  `GET /api/incidents/by-code`. Esta ruta sustituye a `GET /api/incidents/by-code/{incidentCode}`.
- Los técnicos pueden buscar sus incidencias asignadas por código funcional con
  `GET /api/incidents/me/by-code` o filtrarlas por estado con `GET /api/incidents/me/by-status`.
- Los inspectores pueden buscar por código funcional o filtrar por estado las incidencias que
  comunicaron y las que tienen a su cargo. Las rutas `reported-by-me` y `managed-by-me` ofrecen
  `/by-code` y `/by-status` por separado. El filtro de estado de `managed-by-me` pasa a
  `GET /api/incidents/managed-by-me/by-status`.
- La búsqueda parcial y paginada de actuaciones de trabajo (`ACT`) y rechazos (`REJ`) mediante
  `GET /api/incidents/actions/by-code?code=ACT` sustituye a
  `GET /api/incidents/actions/by-code/{incidentActionCode}`. Los resultados se ordenan por ID
  descendente y se limitan a las incidencias que puede consultar el usuario.

## [0.6.1] - 2026-12-20

### Changed

- Los listados paginados de usuarios, máquinas, planes preventivos, asignaciones de planes,
  incidencias y preventivos se ordenan por ID descendente. Los registros con los ID más altos aparecen primero.

## [0.6.0] - 2026-12-20

### Added

- Los administradores pueden consultar el resumen de mantenimiento con `GET /api/dashboard/admin`.
  Incluye indicadores de atención, desgloses por estado y gravedad y carga de trabajo por inspector y técnico.
- Los administradores pueden consultar el recuento mensual de incidencias cerradas con
  `GET /api/dashboard/admin/incidents/closed-by-month`. La serie cubre doce meses, incluido el actual.
- Los administradores pueden consultar la actividad de incidencias y preventivos con
  `GET /api/dashboard/admin/incidents/weekly-activity` y `GET /api/dashboard/admin/preventives/weekly-activity`.
  Ambas consultas muestran la semana laboral actual de lunes a viernes y admiten un rango de fechas inclusivo con `from` y `to`.
- Los administradores pueden consultar el tiempo mediano entre la comunicación y el cierre de incidencias con
  `GET /api/dashboard/admin/incidents/closure-time`. Admite la semana laboral actual o un rango de fechas inclusivo.
- Los administradores pueden consultar las incidencias comunicadas por máquina con
  `GET /api/dashboard/admin/incidents/by-machine`. Incluye todas las máquinas, incluso las que tienen cero incidencias.
- Los administradores pueden consultar qué asignaciones ya pueden generar su próximo preventivo y cuáles podrán hacerlo
  en los seis días siguientes con `GET /api/dashboard/admin/preventives/generation-forecast`.
- Los administradores pueden consultar el recuento mensual de preventivos completados con
  `GET /api/dashboard/admin/preventives/completed-by-month`. La serie cubre doce meses, incluido el actual.
- Los administradores pueden consultar el cumplimiento preventivo por mes de vencimiento en los doce meses anteriores
  al actual con `GET /api/dashboard/admin/preventives/compliance-by-month`, con filtros opcionales por máquina y plan.
- Los inspectores y técnicos de mantenimiento pueden consultar **Mi trabajo** con `GET /api/dashboard/me`.
  La respuesta incluye los recuentos del usuario autenticado según su rol.
- Cada rechazo de resolución queda en el historial de la incidencia con un código `REJ`, el motivo, el inspector
  responsable y la fecha. Se puede consultar desde el detalle o mediante los endpoints de actuaciones.

### Changed

- Los inspectores pueden filtrar las incidencias a su cargo por estado con el parámetro opcional `status` en `GET /api/incidents/managed-by-me`.
- La generación automática de preventivos vuelve a ejecutarse todos los días a las 06:00 por defecto.
- El correo al técnico asignado y el aviso de Telegram incluyen el mismo código `REJ` que figura en el historial.
- Los datos iniciales incluyen una incidencia en `RESOLVED` por técnico y al menos una a cargo de Koldobika para probar el rechazo.

## [0.5.0] - 2026-12-12

### Added

- Los inspectores responsables pueden rechazar la resolución de una incidencia con
  `PUT /api/incidents/{id}/reject-resolution`. La incidencia vuelve a `IN_PROGRESS`
  con el mismo técnico y requiere una actuación posterior para volver a resolverse.
- Los inspectores pueden consultar las incidencias a su cargo con
  `GET /api/incidents/managed-by-me`, incluidas las que se les han transferido.
- Los administradores pueden generar los preventivos elegibles con
  `POST /api/preventives/generate`. La operación aplica las mismas reglas que el cron y devuelve
  el número generado en `data.generatedCount`.

### Changed

- Simplificados los datos de inicialización de la aplicación.

## [0.4.2] - 2026-12-09

### Fixed

- Corregida la versión del JAR para que coincida con la etiqueta de publicación.

## [0.4.1] - 2026-12-09

### Added

- Añadidas pruebas automatizadas del módulo de usuarios para cubrir persistencia, validación,
  permisos y flujos de autenticación y restablecimiento de contraseña.

### Changed

- Los avisos de asignación de técnico y de traspaso de inspector responsable incluyen el código
  de la incidencia, la máquina, el preventivo de origen, la gravedad y quién realizó el cambio.
- Los avisos de asignación y reasignación de preventivos incluyen el código del preventivo, la
  máquina, la fecha de vencimiento y el administrador que realizó la asignación.
- El correo de bloqueo temporal de inicio de sesión muestra el inicio y el fin del bloqueo en
  hora peninsular española.
- Los avisos de incidencias y preventivos comparten un listener por evento. Los textos de correo
  y Telegram se mantienen en plantillas por canal.
- La generación automática de preventivos se ejecuta cada cinco minutos por defecto.

## [0.4.0] - 2026-12-08

### Changed

- **SEG-07:** la API procesa las solicitudes CORS de los orígenes configurados mediante
  `CORS_ALLOWED_ORIGINS`. El preflight se atiende antes de autenticar y el frontend puede leer
  la cabecera `Location`.
- **SEG-08:** los administradores pueden reasignar un preventivo asignado o en curso a otro
  inspector habilitado. Se conservan el estado, la fecha de inicio, el trabajo y las incidencias
  vinculadas. El nuevo inspector recibe un correo y la reasignación se comunica al chat central de Telegram.
- **SEG-09:** el inspector responsable puede reasignar una incidencia a otro técnico habilitado
  si está asignada o en curso. Se conservan el estado, la fecha de inicio, las actuaciones y sus
  autores. El técnico entrante recibe un correo y el chat central de Telegram recibe un aviso.
- **EVO-06:** un administrador puede transferir la gestión de una incidencia a otro inspector
  habilitado hasta `RESOLVED` inclusive. Se conserva el comunicador original y se notifica al
  inspector entrante por correo y al chat central de Telegram.

## [0.3.0] - 2026-12-07

### Added

- **FUN-02 (usuarios):** incorporado el código funcional único e inmutable `userCode`, generado
  automáticamente y disponible para consultar usuarios por código.
- **FUN-02 (planes preventivos):** cada plan recibe durante el alta un código funcional único
  e inmutable (`preventivePlanCode`). Los administradores pueden consultar el plan por ese código.
- **FUN-02 (asignaciones preventivas):** cada asignación recibe durante el alta un código funcional
  único e inmutable (`preventivePlanAssignmentCode`). Los administradores pueden consultarla por ese código.
- **FUN-02 (preventivos):** cada ejecución preventiva recibe un código funcional único e
  inmutable (`preventiveCode`). Los administradores pueden consultar la ejecución por ese código.
- **FUN-02 (actuaciones):** cada actuación recibe al registrarse un código funcional único e
  inmutable (`incidentActionCode`). Quien puede consultar el detalle de la incidencia también
  puede consultar la actuación por su código.
- **API-01:** la URL devuelta en `Location` al registrar una actuación permite consultarla
  mediante `GET /api/incidents/{id}/actions/{actionId}`.

### Changed

- **EVO-04:** unificada la generación de los seis tipos de códigos funcionales. Cada código
  conserva su prefijo y utiliza siete dígitos del `0` al `9` con independencia de la
  configuración regional de la JVM.
- **SEG-02:** la activación de una asignación preventiva exige un plan activo y una
  máquina en estado `ACTIVE`; la desactivación se permite independientemente de ambos estados.
- **SEG-04:** la generación automática exige asignación y plan activos, máquina `ACTIVE` y
  cumplimiento de la ventana temporal; en caso contrario conserva la fecha pendiente.
- Corregida la documentación de la protección de cuentas administrativas y de la consulta de
  usuarios habilitados por rol.
- Documentada la consulta global de solo lectura de incidencias de preventivos para
  administradores e inspectores (SEG-05).

## [0.2.0] - 2026-12-04

### Added

- **SEG-01:** protección de cuentas administrativas: un administrador no puede
  deshabilitarse ni cambiar su propio rol, y debe permanecer al menos un
  administrador habilitado.
- **FUN-01:** consulta paginada de usuarios habilitados por rol mediante
  `GET /api/users/active-by-role` con las restricciones de acceso definidas.
- **SEG-03:** validación de que el inspector asignado a un preventivo está
  habilitado, además de existir y tener el rol adecuado.
- **SEG-10:** límite temporal de intentos fallidos de inicio de sesión por
  correo electrónico normalizado e IP cliente, con respuesta `429` y cabecera
  `Retry-After`.
- **SEG-11:** notificación por correo a los administradores habilitados cuando
  una combinación de correo electrónico e IP pasa a estar bloqueada.

### Changed

- La protección de inicio de sesión usa `CF-Connecting-IP` detrás de
  Cloudflare en Render para identificar la IP pública del cliente y conserva
  la dirección remota de la conexión como alternativa en local.
