# Backlog

## Prioridad alta

| Tarea | Alcance |
|---|---|
| Validar la reprogramación de preventivos | Al editar una asignación, rechazar un `nextDueDate` para el que ya exista un preventivo de esa asignación. Mostrar «Ya existe un preventivo para esta asignación con ese vencimiento». El índice único rechaza hoy el duplicado durante la generación y puede revertir toda la pasada. Cubrir el caso con una prueba de integración. |
| Dashboard | Preparar tres vistas: resumen de administración, mi trabajo y cumplimiento preventivo. |
| Restringir el inventario y los catálogos | Reservar a administración el listado, la búsqueda y la ficha de máquinas, así como los catálogos de estados de máquinas e incidencias. Limitar el catálogo de gravedad a administradores e inspectores. Inspectores y técnicos verán los datos de la máquina vinculada desde los preventivos o las incidencias a los que tengan acceso. |

## Prioridad media

| Tarea | Alcance |
|---|---|
| Historial de códigos patrimoniales | Registrar cada cambio con el código anterior, el nuevo, la fecha y el administrador que lo realizó. Mostrar el historial en la ficha de la máquina y conservar en cada preventivo o incidencia el código vigente al generarse o comunicarse, respectivamente. Decidir si se podrá buscar por códigos anteriores y si podrán reutilizarse. |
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
| Rechazar una resolución | El inspector responsable indica el motivo y devuelve la incidencia a `IN_PROGRESS` con el mismo técnico. Se limpia `resolvedAt` y se avisa por correo y Telegram. Para resolverla de nuevo se exige una actuación posterior al rechazo. Solo se conserva el rechazo vigente. |
| Incidencias a cargo del inspector | `GET /api/incidents/managed-by-me` lista de forma paginada las incidencias cuyo responsable vigente es el inspector autenticado. |
| Generación manual de preventivos | `POST /api/preventives/generate` permite al administrador generar los preventivos elegibles sin esperar al cron. Aplica las mismas reglas de generación y devuelve el recuento en `data.generatedCount`. |
