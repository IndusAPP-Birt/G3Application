# IncidenciasApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**assignMaintenanceTechnicianToIncident**](IncidenciasApi.md#assignmaintenancetechniciantoincidentoperation) | **PUT** /api/incidents/{id}/assignment | Asigna o reasigna el técnico de una incidencia |
| [**closeIncident**](IncidenciasApi.md#closeincident) | **PUT** /api/incidents/{id}/close | Cierra una incidencia resuelta |
| [**findAllIncidents**](IncidenciasApi.md#findallincidents) | **GET** /api/incidents | Obtiene incidencias paginadas |
| [**findIncidentActionByCode**](IncidenciasApi.md#findincidentactionbycode) | **GET** /api/incidents/actions/by-code/{incidentActionCode} | Obtiene una actuación por código funcional |
| [**findIncidentActionById**](IncidenciasApi.md#findincidentactionbyid) | **GET** /api/incidents/{id}/actions/{actionId} | Obtiene una actuación por ID |
| [**findIncidentByCode**](IncidenciasApi.md#findincidentbycode) | **GET** /api/incidents/by-code/{incidentCode} | Obtiene el detalle de una incidencia por código funcional |
| [**findIncidentById**](IncidenciasApi.md#findincidentbyid) | **GET** /api/incidents/{id} | Obtiene el detalle de una incidencia por ID |
| [**findIncidentsByAssignedTechnicianEmail**](IncidenciasApi.md#findincidentsbyassignedtechnicianemail) | **GET** /api/incidents/me | Obtiene las incidencias asignadas al técnico autenticado |
| [**findIncidentsByAssignedTechnicianId**](IncidenciasApi.md#findincidentsbyassignedtechnicianid) | **GET** /api/incidents/by-technician/{technicianId} | Filtra incidencias por técnico asignado |
| [**findIncidentsByReportedByInspectorEmail**](IncidenciasApi.md#findincidentsbyreportedbyinspectoremail) | **GET** /api/incidents/reported-by-me | Obtiene las incidencias comunicadas por el inspector autenticado |
| [**findIncidentsByReportedByInspectorId**](IncidenciasApi.md#findincidentsbyreportedbyinspectorid) | **GET** /api/incidents/by-reporter/{inspectorId} | Filtra incidencias por el inspector que las comunicó |
| [**findIncidentsByResponsibleInspectorEmail**](IncidenciasApi.md#findincidentsbyresponsibleinspectoremail) | **GET** /api/incidents/managed-by-me | Obtiene las incidencias a cargo del inspector autenticado |
| [**findIncidentsBySeverity**](IncidenciasApi.md#findincidentsbyseverity) | **GET** /api/incidents/by-severity | Filtra incidencias por gravedad |
| [**findIncidentsByStatus**](IncidenciasApi.md#findincidentsbystatus) | **GET** /api/incidents/by-status | Filtra incidencias por estado |
| [**listAllSeverities**](IncidenciasApi.md#listallseverities) | **GET** /api/incidents/severities | Obtiene los niveles de gravedad de incidencias |
| [**listAllStatuses1**](IncidenciasApi.md#listallstatuses1) | **GET** /api/incidents/statuses | Obtiene los estados de incidencias |
| [**reassignResponsibleInspector**](IncidenciasApi.md#reassignresponsibleinspectoroperation) | **PUT** /api/incidents/{id}/responsible-inspector | Cambia el inspector responsable de una incidencia |
| [**recordWorkPerformed1**](IncidenciasApi.md#recordworkperformed1) | **POST** /api/incidents/{id}/actions | Registra una actuación en una incidencia |
| [**rejectIncidentResolution**](IncidenciasApi.md#rejectincidentresolutionoperation) | **PUT** /api/incidents/{id}/reject-resolution | Rechaza la resolución de una incidencia |
| [**resolveIncident**](IncidenciasApi.md#resolveincident) | **PUT** /api/incidents/{id}/resolve | Resuelve una incidencia |
| [**startIncident**](IncidenciasApi.md#startincident) | **PUT** /api/incidents/{id}/start | Inicia una incidencia asignada |



## assignMaintenanceTechnicianToIncident

> ApiSuccessResponseIncidentResponse assignMaintenanceTechnicianToIncident(id, assignMaintenanceTechnicianToIncidentRequest)

Asigna o reasigna el técnico de una incidencia

El inspector responsable puede asignar un técnico habilitado en OPEN o cambiarlo en ASSIGNED o IN_PROGRESS. La reasignación conserva el estado, la fecha de inicio, las actuaciones y sus autores. Repetir la petición con el mismo técnico habilitado conserva las fechas y evita avisos duplicados.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { AssignMaintenanceTechnicianToIncidentOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
    // AssignMaintenanceTechnicianToIncidentRequest
    assignMaintenanceTechnicianToIncidentRequest: ...,
  } satisfies AssignMaintenanceTechnicianToIncidentOperationRequest;

  try {
    const data = await api.assignMaintenanceTechnicianToIncident(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |
| **assignMaintenanceTechnicianToIncidentRequest** | [AssignMaintenanceTechnicianToIncidentRequest](AssignMaintenanceTechnicianToIncidentRequest.md) |  | |

### Return type

[**ApiSuccessResponseIncidentResponse**](ApiSuccessResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la incidencia con el técnico asignado vigente. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos, o el usuario indicado no es un técnico de mantenimiento habilitado. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere que el inspector autenticado sea el responsable de la incidencia. |  -  |
| **404** | No existe la incidencia, el técnico o el inspector autenticado. |  -  |
| **409** | La incidencia está resuelta o cerrada. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## closeIncident

> ApiSuccessResponseIncidentResponse closeIncident(id)

Cierra una incidencia resuelta

Cierra una incidencia resuelta cuando lo solicita el inspector responsable.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { CloseIncidentRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
  } satisfies CloseIncidentRequest;

  try {
    const data = await api.closeIncident(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseIncidentResponse**](ApiSuccessResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la incidencia cerrada con su fecha de cierre. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere que el inspector autenticado sea el responsable de la incidencia. |  -  |
| **404** | No existe la incidencia o el inspector autenticado. |  -  |
| **409** | La incidencia no está resuelta. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findAllIncidents

> ApiSuccessResponsePageResponseIncidentResponse findAllIncidents(page, size)

Obtiene incidencias paginadas

Devuelve una página de incidencias ordenada por ID.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindAllIncidentsRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindAllIncidentsRequest;

  try {
    const data = await api.findAllIncidents(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentActionByCode

> ApiSuccessResponseIncidentActionResponse findIncidentActionByCode(incidentActionCode)

Obtiene una actuación por código funcional

Consulta una actuación por su código único. Disponible para administración, el inspector que comunicó la incidencia, el responsable vigente y el técnico asignado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentActionByCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // string | Prefijo ACT en mayúsculas o minúsculas seguido de siete dígitos.
    incidentActionCode: ACT0000001,
  } satisfies FindIncidentActionByCodeRequest;

  try {
    const data = await api.findIncidentActionByCode(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **incidentActionCode** | `string` | Prefijo ACT en mayúsculas o minúsculas seguido de siete dígitos. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseIncidentActionResponse**](ApiSuccessResponseIncidentActionResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la actuación solicitada con su autor y fecha de registro. |  -  |
| **400** | El código debe tener el formato ACT seguido de siete dígitos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | El usuario autenticado no puede consultar esta incidencia. |  -  |
| **404** | No existe la actuación indicada o el usuario autenticado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentActionById

> ApiSuccessResponseIncidentActionResponse findIncidentActionById(id, actionId)

Obtiene una actuación por ID

Consulta una actuación de la incidencia indicada. Disponible para administración, el inspector que comunicó la incidencia, el responsable vigente y el técnico asignado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentActionByIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
    // number | ID de la actuación.
    actionId: 1,
  } satisfies FindIncidentActionByIdRequest;

  try {
    const data = await api.findIncidentActionById(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |
| **actionId** | `number` | ID de la actuación. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseIncidentActionResponse**](ApiSuccessResponseIncidentActionResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la actuación solicitada con su autor y fecha de registro. |  -  |
| **400** | Los ID deben ser números enteros mayores que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | El usuario autenticado no puede consultar esta incidencia. |  -  |
| **404** | No existe la incidencia, la actuación en esa incidencia o el usuario autenticado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentByCode

> ApiSuccessResponseIncidentDetailResponse findIncidentByCode(incidentCode)

Obtiene el detalle de una incidencia por código funcional

Devuelve el detalle de una incidencia y sus actuaciones a partir de su código funcional. Pueden consultarla administración, el inspector que la comunicó, el responsable vigente y el técnico asignado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentByCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // string | Código funcional de la incidencia: INC seguido de siete dígitos.
    incidentCode: INC0004323,
  } satisfies FindIncidentByCodeRequest;

  try {
    const data = await api.findIncidentByCode(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **incidentCode** | `string` | Código funcional de la incidencia: INC seguido de siete dígitos. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseIncidentDetailResponse**](ApiSuccessResponseIncidentDetailResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el detalle de la incidencia y sus actuaciones en orden cronológico. |  -  |
| **400** | El código debe tener el formato INC seguido de siete dígitos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | El usuario autenticado no puede consultar esta incidencia. |  -  |
| **404** | No existe la incidencia indicada o el usuario autenticado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentById

> ApiSuccessResponseIncidentDetailResponse findIncidentById(id)

Obtiene el detalle de una incidencia por ID

Devuelve la incidencia solicitada con sus actuaciones en orden cronológico. Pueden consultarla administración, el inspector que la comunicó, el responsable vigente y el técnico asignado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentByIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
  } satisfies FindIncidentByIdRequest;

  try {
    const data = await api.findIncidentById(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseIncidentDetailResponse**](ApiSuccessResponseIncidentDetailResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el detalle de la incidencia y sus actuaciones en orden cronológico. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | El usuario autenticado no puede consultar esta incidencia. |  -  |
| **404** | No existe la incidencia indicada o el usuario autenticado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentsByAssignedTechnicianEmail

> ApiSuccessResponsePageResponseIncidentResponse findIncidentsByAssignedTechnicianEmail(page, size)

Obtiene las incidencias asignadas al técnico autenticado

Devuelve una página de incidencias asignadas al técnico de mantenimiento autenticado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentsByAssignedTechnicianEmailRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindIncidentsByAssignedTechnicianEmailRequest;

  try {
    const data = await api.findIncidentsByAssignedTechnicianEmail(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de técnico de mantenimiento. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentsByAssignedTechnicianId

> ApiSuccessResponsePageResponseIncidentResponse findIncidentsByAssignedTechnicianId(technicianId, page, size)

Filtra incidencias por técnico asignado

Devuelve una página de incidencias asignadas al técnico de mantenimiento indicado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentsByAssignedTechnicianIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID del técnico de mantenimiento asignado.
    technicianId: 10,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindIncidentsByAssignedTechnicianIdRequest;

  try {
    const data = await api.findIncidentsByAssignedTechnicianId(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **technicianId** | `number` | ID del técnico de mantenimiento asignado. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | El ID del técnico o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentsByReportedByInspectorEmail

> ApiSuccessResponsePageResponseIncidentResponse findIncidentsByReportedByInspectorEmail(page, size)

Obtiene las incidencias comunicadas por el inspector autenticado

Devuelve una página de incidencias comunicadas por el inspector autenticado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentsByReportedByInspectorEmailRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindIncidentsByReportedByInspectorEmailRequest;

  try {
    const data = await api.findIncidentsByReportedByInspectorEmail(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de inspector. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentsByReportedByInspectorId

> ApiSuccessResponsePageResponseIncidentResponse findIncidentsByReportedByInspectorId(inspectorId, page, size)

Filtra incidencias por el inspector que las comunicó

Devuelve una página de incidencias comunicadas por el inspector indicado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentsByReportedByInspectorIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID del inspector que comunicó las incidencias.
    inspectorId: 6,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindIncidentsByReportedByInspectorIdRequest;

  try {
    const data = await api.findIncidentsByReportedByInspectorId(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **inspectorId** | `number` | ID del inspector que comunicó las incidencias. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | El ID del inspector o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentsByResponsibleInspectorEmail

> ApiSuccessResponsePageResponseIncidentResponse findIncidentsByResponsibleInspectorEmail(page, size)

Obtiene las incidencias a cargo del inspector autenticado

Filtra por el inspector responsable vigente, identificado mediante el JWT. Incluye incidencias de cualquier estado y las ordena por ID ascendente.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentsByResponsibleInspectorEmailRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindIncidentsByResponsibleInspectorEmailRequest;

  try {
    const data = await api.findIncidentsByResponsibleInspectorEmail(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de inspector. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentsBySeverity

> ApiSuccessResponsePageResponseIncidentResponse findIncidentsBySeverity(severity, page, size)

Filtra incidencias por gravedad

Devuelve una página de incidencias con el nivel de gravedad indicado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentsBySeverityRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL' | Nivel de gravedad por el que filtrar.
    severity: HIGH,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindIncidentsBySeverityRequest;

  try {
    const data = await api.findIncidentsBySeverity(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **severity** | `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` | Nivel de gravedad por el que filtrar. | [Defaults to `undefined`] [Enum: LOW, MEDIUM, HIGH, CRITICAL] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | La gravedad o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findIncidentsByStatus

> ApiSuccessResponsePageResponseIncidentResponse findIncidentsByStatus(status, page, size)

Filtra incidencias por estado

Devuelve una página de incidencias que se encuentran en el estado indicado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { FindIncidentsByStatusRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // 'OPEN' | 'ASSIGNED' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED' | Estado de la incidencia por el que filtrar.
    status: OPEN,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindIncidentsByStatusRequest;

  try {
    const data = await api.findIncidentsByStatus(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **status** | `OPEN`, `ASSIGNED`, `IN_PROGRESS`, `RESOLVED`, `CLOSED` | Estado de la incidencia por el que filtrar. | [Defaults to `undefined`] [Enum: OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de incidencias por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseIncidentResponse**](ApiSuccessResponsePageResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de incidencias, que puede estar vacía. |  -  |
| **400** | El estado o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## listAllSeverities

> ApiSuccessResponseListCatalogOptionResponse listAllSeverities()

Obtiene los niveles de gravedad de incidencias

Devuelve el catálogo de niveles de gravedad disponibles para las incidencias.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { ListAllSeveritiesRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  try {
    const data = await api.listAllSeverities();
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

This endpoint does not need any parameter.

### Return type

[**ApiSuccessResponseListCatalogOptionResponse**](ApiSuccessResponseListCatalogOptionResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la lista de niveles de gravedad con su código y descripción. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador, inspector o técnico de mantenimiento. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## listAllStatuses1

> ApiSuccessResponseListCatalogOptionResponse listAllStatuses1()

Obtiene los estados de incidencias

Devuelve el catálogo de estados disponibles para las incidencias.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { ListAllStatuses1Request } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  try {
    const data = await api.listAllStatuses1();
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters

This endpoint does not need any parameter.

### Return type

[**ApiSuccessResponseListCatalogOptionResponse**](ApiSuccessResponseListCatalogOptionResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la lista de estados con su código y descripción. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador, inspector o técnico de mantenimiento. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## reassignResponsibleInspector

> ApiSuccessResponseIncidentResponse reassignResponsibleInspector(id, reassignResponsibleInspectorRequest)

Cambia el inspector responsable de una incidencia

Un administrador puede transferir la gestión a un inspector habilitado. La incidencia conserva al inspector que la comunicó. Solicitar el inspector vigente conserva la asignación y evita otro aviso.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { ReassignResponsibleInspectorOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
    // ReassignResponsibleInspectorRequest
    reassignResponsibleInspectorRequest: ...,
  } satisfies ReassignResponsibleInspectorOperationRequest;

  try {
    const data = await api.reassignResponsibleInspector(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |
| **reassignResponsibleInspectorRequest** | [ReassignResponsibleInspectorRequest](ReassignResponsibleInspectorRequest.md) |  | |

### Return type

[**ApiSuccessResponseIncidentResponse**](ApiSuccessResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la incidencia con el inspector responsable vigente. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos, o el usuario indicado no es un inspector habilitado. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe la incidencia, el inspector o el administrador autenticado. |  -  |
| **409** | La incidencia está cerrada. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## recordWorkPerformed1

> ApiSuccessResponseIncidentActionResponse recordWorkPerformed1(id, recordIncidentActionRequest)

Registra una actuación en una incidencia

Registra el trabajo del técnico asignado en una incidencia en progreso. Devuelve la actuación con su código funcional y la URL de consulta por ID en la cabecera Location.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { RecordWorkPerformed1Request } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
    // RecordIncidentActionRequest
    recordIncidentActionRequest: ...,
  } satisfies RecordWorkPerformed1Request;

  try {
    const data = await api.recordWorkPerformed1(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |
| **recordIncidentActionRequest** | [RecordIncidentActionRequest](RecordIncidentActionRequest.md) |  | |

### Return type

[**ApiSuccessResponseIncidentActionResponse**](ApiSuccessResponseIncidentActionResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Devuelve la actuación registrada. |  * Location - URL de consulta de la actuación creada dentro de su incidencia. <br>  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de técnico de mantenimiento y que la incidencia esté asignada al técnico autenticado. |  -  |
| **404** | No existe la incidencia o el técnico autenticado. |  -  |
| **409** | La incidencia no está en progreso. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## rejectIncidentResolution

> ApiSuccessResponseIncidentResponse rejectIncidentResolution(id, rejectIncidentResolutionRequest)

Rechaza la resolución de una incidencia

El inspector responsable indica el motivo y devuelve una incidencia resuelta a IN_PROGRESS. La incidencia conserva al técnico asignado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { RejectIncidentResolutionOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
    // RejectIncidentResolutionRequest
    rejectIncidentResolutionRequest: ...,
  } satisfies RejectIncidentResolutionOperationRequest;

  try {
    const data = await api.rejectIncidentResolution(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |
| **rejectIncidentResolutionRequest** | [RejectIncidentResolutionRequest](RejectIncidentResolutionRequest.md) |  | |

### Return type

[**ApiSuccessResponseIncidentResponse**](ApiSuccessResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la incidencia en progreso con el motivo y la fecha del rechazo. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere que el inspector autenticado sea el responsable de la incidencia. |  -  |
| **404** | No existe la incidencia o el inspector autenticado. |  -  |
| **409** | La incidencia no está resuelta. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## resolveIncident

> ApiSuccessResponseIncidentResponse resolveIncident(id)

Resuelve una incidencia

El técnico asignado puede resolver una incidencia en progreso si tiene al menos una actuación registrada. Si hay un rechazo vigente, debe existir al menos una actuación posterior al rechazo.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { ResolveIncidentRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
  } satisfies ResolveIncidentRequest;

  try {
    const data = await api.resolveIncident(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseIncidentResponse**](ApiSuccessResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la incidencia resuelta con su fecha de resolución. |  -  |
| **400** | El ID no es válido, falta una actuación para resolver la incidencia por primera vez o falta una actuación posterior al rechazo para volver a resolverla. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de técnico de mantenimiento y que la incidencia esté asignada al técnico autenticado. |  -  |
| **404** | No existe la incidencia o el técnico autenticado. |  -  |
| **409** | La incidencia no está en progreso. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## startIncident

> ApiSuccessResponseIncidentResponse startIncident(id)

Inicia una incidencia asignada

Inicia la reparación de una incidencia asignada al técnico de mantenimiento autenticado.

### Example

```ts
import {
  Configuration,
  IncidenciasApi,
} from '';
import type { StartIncidentRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasApi(config);

  const body = {
    // number | ID de la incidencia.
    id: 1,
  } satisfies StartIncidentRequest;

  try {
    const data = await api.startIncident(body);
    console.log(data);
  } catch (error) {
    console.error(error);
  }
}

// Run the test
example().catch(console.error);
```

### Parameters


| Name | Type | Description  | Notes |
|------------- | ------------- | ------------- | -------------|
| **id** | `number` | ID de la incidencia. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseIncidentResponse**](ApiSuccessResponseIncidentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la incidencia en progreso con su fecha de inicio. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de técnico de mantenimiento y que la incidencia esté asignada al técnico autenticado. |  -  |
| **404** | No existe la incidencia o el técnico autenticado. |  -  |
| **409** | La incidencia no está en estado asignado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

