# Índice de la memoria: diseño técnico del backend

1. **Responsabilidad del backend**
   - Funciones y relación con la interfaz y la base de datos.

2. **Arquitectura de la aplicación**
   - Organización por módulos y responsabilidades.
   - Recorrido de una petición: controlador, servicio, repositorio y respuesta.
   - Diagrama general de la arquitectura.

3. **Módulos y clases principales**
   - Autenticación y seguridad.
   - Usuarios y máquinas.
   - Planificación y ejecución de preventivos.
   - Gestión de incidencias.
   - Dashboard y notificaciones.
   - Componentes comunes y configuración.

4. **Funcionamiento de un proceso completo**
   - Desde la comunicación de una incidencia durante un preventivo hasta su cierre.
   - Asignación, reparación y posible rechazo de la resolución.
   - Diagrama del flujo y explicación de las clases que intervienen.

5. **Seguridad y control de acceso**
   - Inicio de sesión y uso de JWT.
   - Roles y permisos.
   - Protección frente a intentos fallidos.

6. **Validación y gestión de errores**
   - Validación de los datos recibidos.
   - Reglas de negocio y tratamiento común de excepciones.
   - Ejemplo de respuesta de error.

7. **Pruebas del backend**
   - Pruebas unitarias, de repositorio, de controlador y de integración.
   - Qué se ha comprobado y cómo se ejecutan.

8. **Valoración técnica y mejoras futuras**
   - Decisiones tomadas y dificultades encontradas.
   - Limitaciones conocidas y propuestas de mejora.

El apartado de módulos resumirá las responsabilidades sin enumerar todas las clases. El detalle técnico podrá consultarse en la documentación de `docs/modulos/`. El proceso de la incidencia permitirá explicar cómo colaboran las clases sin repetir la arquitectura de forma abstracta.
