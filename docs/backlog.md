# Backlog

## Prioridad alta

| Tarea | Alcance |
|---|---|
| Validar la reprogramación de preventivos | Al editar una asignación, rechazar un `nextDueDate` para el que ya exista un preventivo de esa asignación. Mostrar «Ya existe un preventivo para esta asignación con ese vencimiento». El índice único rechaza hoy el duplicado durante la generación y puede revertir toda la pasada. Cubrir el caso con una prueba de integración. |
| Dashboard | Integrar las vistas de administración, máquinas por ubicación, cumplimiento preventivo y Mi trabajo en la interfaz. [Avance del dashboard](dashboard.md) |
| Restringir el inventario y los catálogos | Reservar a administración el listado, la búsqueda y la ficha de máquinas, así como los catálogos de estados de máquinas e incidencias. Limitar el catálogo de gravedad a administradores e inspectores. Inspectores y técnicos verán los datos de la máquina vinculada desde los preventivos o las incidencias a los que tengan acceso. |

## Prioridad media

| Tarea | Alcance |
|---|---|
| Invalidar sesiones | Invalidar los JWT vigentes al deshabilitar una cuenta o cambiar su rol o contraseña. |
| Envío de alertas de bloqueo | Enviar el correo fuera de la petición de inicio de sesión. Valorar un aviso por Telegram. |
| Actuaciones propias del técnico | Permitir que el técnico consulte las actuaciones que registró, incluso si la incidencia se reasignó o se cerró. |
| Bandeja unificada de incidencias del inspector | Reunir las incidencias que comunicó, las que tiene a su cargo y las de sus preventivos. Las dos primeras consultas ya existen y las de un preventivo se obtienen por su ID. Queda por decidir si estar asignado al preventivo basta para abrir el detalle. |

## Prioridad baja

| Tarea | Alcance |
|---|---|
| Cabecera de autenticación | Incluir `WWW-Authenticate: Bearer` en las respuestas `401` y conservar el cuerpo JSON. |
| Excepción para técnico deshabilitado | Usar una excepción específica al asignar o reasignar una incidencia. El rol incorrecto y la cuenta deshabilitada ya devuelven mensajes distintos con HTTP `400`. |
| Aviso al inspector saliente | Avisar al inspector anterior cuando otro inspector asuma su preventivo. |
| Migración de incidencias | Inicializar el inspector responsable de las incidencias existentes al migrar a una base de datos persistente. |
| Contadores de bloqueo compartidos | Compartir los intentos fallidos de inicio de sesión si se despliegan varias réplicas. |

## Trabajo transversal

| Área | Pendiente |
|---|---|
| Concurrencia | Revisar las colisiones de códigos y la generación duplicada de preventivos cuando coincidan dos ejecuciones, incluida la manual con la programada. |

## Implementadas

| Tarea | Alcance |
|---|---|
| Rechazar una resolución | El inspector responsable indica el motivo y devuelve la incidencia a `IN_PROGRESS` con el mismo técnico. Se limpia `resolvedAt` y se exige una actuación de trabajo posterior para volver a resolverla. El historial conserva el rechazo con su código `REJ`, motivo, inspector y fecha. El mismo código figura en el correo al técnico y en Telegram. |
| Incidencias a cargo del inspector | `GET /api/incidents/managed-by-me` lista las incidencias cuyo responsable vigente es el inspector autenticado. Para buscar por código funcional se usa `GET /api/incidents/managed-by-me/by-code`. Para filtrar por estado se usa `GET /api/incidents/managed-by-me/by-status` y por gravedad, `GET /api/incidents/managed-by-me/by-severity`. Los criterios se aplican antes de paginar y los resultados se ordenan por ID descendente. |
| Generación manual de preventivos | `POST /api/preventives/generate` permite al administrador generar los preventivos elegibles sin esperar al cron. Aplica las mismas reglas de generación y devuelve el recuento en `data.generatedCount`. |
