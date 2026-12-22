# Tests del módulo de dashboard

**7 métodos en el plan**. Los métodos parametrizados pueden cubrir varios casos.

## `DashboardLocationIntegrationTest` · Máquinas por ubicación y detalle por máquina

- `consultarUbicaciones_devuelveRecuentosSinDuplicarPreventivos`
- `consultarUbicaciones_sinTokenDevuelve401`
- `consultarUbicaciones_conRolNoPermitidoDevuelve403`
- `consultarDetallePorMaquina_devuelvePaginasConLosTotalesDelResumen`
- `consultarDetallePorMaquina_devuelvePaginaVaciaSinRegistros`
- `consultarDetallePorMaquina_rechazaParametrosInvalidos`
- `consultarDetallePorMaquina_exigeAutenticacionYRolAdministrador`

Comprobar el orden de las ubicaciones y los códigos patrimoniales, las máquinas
con ambos recuentos a cero y el grupo con `location: null`. Usar dos incidencias
del mismo preventivo para verificar que cada preventivo solo cuenta una vez.
Comprobar la autorización con administrador, inspector, técnico y petición sin JWT.

Consultar dos páginas de tamaño uno en cada listado y comprobar el orden por ID
descendente y la coincidencia entre `totalElements` y el recuento del resumen.
Probar un ID sin registros y otro inexistente, parámetros inválidos y permisos
en ambas rutas de detalle.
