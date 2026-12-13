# PreventivosApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**assignInspectorToPreventive**](PreventivosApi.md#assigninspectortopreventiveoperation) | **PUT** /api/preventives/{id}/assignment | Asigna o reasigna el inspector de un preventivo |
| [**completePreventive**](PreventivosApi.md#completepreventive) | **PUT** /api/preventives/{id}/completion | Completa un preventivo en progreso |
| [**findAllPreventives**](PreventivosApi.md#findallpreventives) | **GET** /api/preventives | Obtiene preventivos paginados |
| [**findPreventiveByCode**](PreventivosApi.md#findpreventivebycode) | **GET** /api/preventives/by-code/{preventiveCode} | Obtiene un preventivo por código funcional |
| [**findPreventiveById**](PreventivosApi.md#findpreventivebyid) | **GET** /api/preventives/{id} | Obtiene un preventivo por ID |
| [**findPreventivesAssignedByAuthenticatedAdministrator**](PreventivosApi.md#findpreventivesassignedbyauthenticatedadministrator) | **GET** /api/preventives/assigned-by-me | Obtiene los preventivos asignados por el administrador autenticado |
| [**findPreventivesByAssignedInspectorId**](PreventivosApi.md#findpreventivesbyassignedinspectorid) | **GET** /api/preventives/by-inspector/{inspectorId} | Filtra preventivos por inspector asignado |
| [**findPreventivesByAuthenticatedAssignedInspector**](PreventivosApi.md#findpreventivesbyauthenticatedassignedinspector) | **GET** /api/preventives/me | Obtiene los preventivos del inspector autenticado |
| [**findPreventivesByDueDate**](PreventivosApi.md#findpreventivesbyduedate) | **GET** /api/preventives/by-due-date | Filtra preventivos por fecha prevista |
| [**findPreventivesByPreventivePlanId**](PreventivosApi.md#findpreventivesbypreventiveplanid) | **GET** /api/preventives/by-plan/{preventivePlanId} | Filtra preventivos por plan preventivo |
| [**findPreventivesByStatus**](PreventivosApi.md#findpreventivesbystatus) | **GET** /api/preventives/by-status | Filtra preventivos por estado |
| [**generatePreventives**](PreventivosApi.md#generatepreventives) | **POST** /api/preventives/generate | Genera preventivos manualmente |
| [**getAllStatuses**](PreventivosApi.md#getallstatuses) | **GET** /api/preventives/statuses | Obtiene los estados de preventivos |
| [**recordWorkPerformed**](PreventivosApi.md#recordworkperformed) | **PUT** /api/preventives/{id}/work-performed | Registra el trabajo realizado en un preventivo |
| [**startPreventive**](PreventivosApi.md#startpreventive) | **PUT** /api/preventives/{id}/start | Inicia un preventivo asignado |



## assignInspectorToPreventive

> ApiSuccessResponsePreventiveResponse assignInspectorToPreventive(id, assignInspectorToPreventiveRequest)

Asigna o reasigna el inspector de un preventivo

En PENDING, asignar un inspector habilitado cambia el estado a ASSIGNED. En ASSIGNED o IN_PROGRESS, la reasignación conserva el estado, el trabajo, la fecha de inicio y las incidencias vinculadas. Repetir la petición con el inspector vigente habilitado conserva los datos y evita una segunda notificación.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { AssignInspectorToPreventiveOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | ID del preventivo.
    id: 1,
    // AssignInspectorToPreventiveRequest
    assignInspectorToPreventiveRequest: ...,
  } satisfies AssignInspectorToPreventiveOperationRequest;

  try {
    const data = await api.assignInspectorToPreventive(body);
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
| **id** | `number` | ID del preventivo. | [Defaults to `undefined`] |
| **assignInspectorToPreventiveRequest** | [AssignInspectorToPreventiveRequest](AssignInspectorToPreventiveRequest.md) |  | |

### Return type

[**ApiSuccessResponsePreventiveResponse**](ApiSuccessResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el preventivo con el inspector y el administrador de la asignación vigente. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos, o el usuario indicado no es un inspector habilitado. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe el preventivo, el inspector o el administrador autenticado. |  -  |
| **409** | El preventivo está completado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## completePreventive

> ApiSuccessResponsePreventiveResponse completePreventive(id)

Completa un preventivo en progreso

Completa un preventivo en progreso asignado al inspector autenticado, siempre que tenga trabajo registrado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { CompletePreventiveRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | ID del preventivo.
    id: 1,
  } satisfies CompletePreventiveRequest;

  try {
    const data = await api.completePreventive(body);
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
| **id** | `number` | ID del preventivo. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventiveResponse**](ApiSuccessResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el preventivo completado con su fecha de finalización. |  -  |
| **400** | El ID no es válido o el preventivo no tiene trabajo registrado. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de inspector y que el preventivo esté asignado al inspector autenticado. |  -  |
| **404** | No existe el preventivo o el inspector autenticado. |  -  |
| **409** | El preventivo no está en progreso. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findAllPreventives

> ApiSuccessResponsePageResponsePreventiveResponse findAllPreventives(page, size)

Obtiene preventivos paginados

Devuelve una página de ejecuciones preventivas ordenada por ID.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindAllPreventivesRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de preventivos por página. (optional)
    size: 20,
  } satisfies FindAllPreventivesRequest;

  try {
    const data = await api.findAllPreventives(body);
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
| **size** | `number` | Número de preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventiveResponse**](ApiSuccessResponsePageResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de preventivos, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventiveByCode

> ApiSuccessResponsePreventiveResponse findPreventiveByCode(preventiveCode)

Obtiene un preventivo por código funcional

Permite al administrador consultar una ejecución preventiva por su código en cualquier estado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventiveByCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // string | Prefijo PRV en mayúsculas o minúsculas seguido de siete dígitos.
    preventiveCode: PRV0000001,
  } satisfies FindPreventiveByCodeRequest;

  try {
    const data = await api.findPreventiveByCode(body);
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
| **preventiveCode** | `string` | Prefijo PRV en mayúsculas o minúsculas seguido de siete dígitos. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventiveResponse**](ApiSuccessResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos del preventivo solicitado. |  -  |
| **400** | El código debe tener el formato PRV seguido de siete dígitos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un preventivo con el código funcional indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventiveById

> ApiSuccessResponsePreventiveResponse findPreventiveById(id)

Obtiene un preventivo por ID

Devuelve los datos de la ejecución preventiva solicitada.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventiveByIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | ID del preventivo.
    id: 1,
  } satisfies FindPreventiveByIdRequest;

  try {
    const data = await api.findPreventiveById(body);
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
| **id** | `number` | ID del preventivo. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventiveResponse**](ApiSuccessResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos del preventivo solicitado. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un preventivo con el ID indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivesAssignedByAuthenticatedAdministrator

> ApiSuccessResponsePageResponsePreventiveResponse findPreventivesAssignedByAuthenticatedAdministrator(page, size)

Obtiene los preventivos asignados por el administrador autenticado

Devuelve una página de preventivos cuya asignación vigente fue realizada por el administrador autenticado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventivesAssignedByAuthenticatedAdministratorRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivesAssignedByAuthenticatedAdministratorRequest;

  try {
    const data = await api.findPreventivesAssignedByAuthenticatedAdministrator(body);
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
| **size** | `number` | Número de preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventiveResponse**](ApiSuccessResponsePageResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de preventivos, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivesByAssignedInspectorId

> ApiSuccessResponsePageResponsePreventiveResponse findPreventivesByAssignedInspectorId(inspectorId, page, size)

Filtra preventivos por inspector asignado

Devuelve una página de preventivos asignados al inspector indicado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventivesByAssignedInspectorIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | ID del inspector asignado.
    inspectorId: 4,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivesByAssignedInspectorIdRequest;

  try {
    const data = await api.findPreventivesByAssignedInspectorId(body);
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
| **inspectorId** | `number` | ID del inspector asignado. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventiveResponse**](ApiSuccessResponsePageResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de preventivos, que puede estar vacía. |  -  |
| **400** | El ID del inspector o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivesByAuthenticatedAssignedInspector

> ApiSuccessResponsePageResponsePreventiveResponse findPreventivesByAuthenticatedAssignedInspector(page, size)

Obtiene los preventivos del inspector autenticado

Devuelve una página de preventivos asignados al inspector autenticado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventivesByAuthenticatedAssignedInspectorRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivesByAuthenticatedAssignedInspectorRequest;

  try {
    const data = await api.findPreventivesByAuthenticatedAssignedInspector(body);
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
| **size** | `number` | Número de preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventiveResponse**](ApiSuccessResponsePageResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de preventivos, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de inspector. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivesByDueDate

> ApiSuccessResponsePageResponsePreventiveResponse findPreventivesByDueDate(from, to, page, size)

Filtra preventivos por fecha prevista

Devuelve una página de preventivos cuya fecha prevista está incluida en el rango indicado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventivesByDueDateRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // Date | Fecha inicial del rango, incluida, en formato ISO-8601.
    from: 2026-12-01,
    // Date | Fecha final del rango, incluida, en formato ISO-8601.
    to: 2026-12-31,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivesByDueDateRequest;

  try {
    const data = await api.findPreventivesByDueDate(body);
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
| **from** | `Date` | Fecha inicial del rango, incluida, en formato ISO-8601. | [Defaults to `undefined`] |
| **to** | `Date` | Fecha final del rango, incluida, en formato ISO-8601. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventiveResponse**](ApiSuccessResponsePageResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de preventivos, que puede estar vacía. |  -  |
| **400** | Las fechas, el rango de fechas o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivesByPreventivePlanId

> ApiSuccessResponsePageResponsePreventiveResponse findPreventivesByPreventivePlanId(preventivePlanId, page, size)

Filtra preventivos por plan preventivo

Devuelve una página de preventivos asociados a la plantilla preventiva indicada.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventivesByPreventivePlanIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | ID del plan preventivo.
    preventivePlanId: 1,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivesByPreventivePlanIdRequest;

  try {
    const data = await api.findPreventivesByPreventivePlanId(body);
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
| **preventivePlanId** | `number` | ID del plan preventivo. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventiveResponse**](ApiSuccessResponsePageResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de preventivos, que puede estar vacía. |  -  |
| **400** | El ID del plan preventivo o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivesByStatus

> ApiSuccessResponsePageResponsePreventiveResponse findPreventivesByStatus(status, page, size)

Filtra preventivos por estado

Devuelve una página de preventivos que se encuentran en el estado indicado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { FindPreventivesByStatusRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // 'PENDING' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED' | Estado de ejecución por el que filtrar.
    status: PENDING,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivesByStatusRequest;

  try {
    const data = await api.findPreventivesByStatus(body);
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
| **status** | `PENDING`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED` | Estado de ejecución por el que filtrar. | [Defaults to `undefined`] [Enum: PENDING, ASSIGNED, IN_PROGRESS, COMPLETED] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventiveResponse**](ApiSuccessResponsePageResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de preventivos, que puede estar vacía. |  -  |
| **400** | El estado o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## generatePreventives

> ApiSuccessResponseGeneratePreventivesResponse generatePreventives()

Genera preventivos manualmente

Permite al administrador generar los preventivos elegibles en ese momento con las mismas reglas que la generación programada.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { GeneratePreventivesRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  try {
    const data = await api.generatePreventives();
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

[**ApiSuccessResponseGeneratePreventivesResponse**](ApiSuccessResponseGeneratePreventivesResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el número de preventivos generados en esta ejecución. Puede ser 0. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## getAllStatuses

> ApiSuccessResponseListCatalogOptionResponse getAllStatuses()

Obtiene los estados de preventivos

Devuelve el catálogo de estados disponibles para las ejecuciones preventivas.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { GetAllStatusesRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  try {
    const data = await api.getAllStatuses();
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
| **403** | La operación requiere el rol de administrador o inspector. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## recordWorkPerformed

> ApiSuccessResponsePreventiveResponse recordWorkPerformed(id, recordPreventiveWorkRequest)

Registra el trabajo realizado en un preventivo

Registra o corrige el informe de trabajo de un preventivo en progreso asignado al inspector autenticado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { RecordWorkPerformedRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | ID del preventivo.
    id: 1,
    // RecordPreventiveWorkRequest
    recordPreventiveWorkRequest: ...,
  } satisfies RecordWorkPerformedRequest;

  try {
    const data = await api.recordWorkPerformed(body);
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
| **id** | `number` | ID del preventivo. | [Defaults to `undefined`] |
| **recordPreventiveWorkRequest** | [RecordPreventiveWorkRequest](RecordPreventiveWorkRequest.md) |  | |

### Return type

[**ApiSuccessResponsePreventiveResponse**](ApiSuccessResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el preventivo con el trabajo realizado actualizado. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de inspector y que el preventivo esté asignado al inspector autenticado. |  -  |
| **404** | No existe el preventivo o el inspector autenticado. |  -  |
| **409** | El preventivo no está en progreso. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## startPreventive

> ApiSuccessResponsePreventiveResponse startPreventive(id)

Inicia un preventivo asignado

Inicia la ejecución de un preventivo asignado al inspector autenticado.

### Example

```ts
import {
  Configuration,
  PreventivosApi,
} from '';
import type { StartPreventiveRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PreventivosApi(config);

  const body = {
    // number | ID del preventivo.
    id: 1,
  } satisfies StartPreventiveRequest;

  try {
    const data = await api.startPreventive(body);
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
| **id** | `number` | ID del preventivo. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventiveResponse**](ApiSuccessResponsePreventiveResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el preventivo en progreso con su fecha de inicio. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de inspector y que el preventivo esté asignado al inspector autenticado. |  -  |
| **404** | No existe el preventivo o el inspector autenticado. |  -  |
| **409** | El preventivo no está en estado ASSIGNED. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

