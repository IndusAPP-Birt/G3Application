# AsignacionesDePlanesPreventivosApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createPreventivePlanAssignment**](AsignacionesDePlanesPreventivosApi.md#createpreventiveplanassignmentoperation) | **POST** /api/preventive-plan-assignments | Asigna un plan preventivo a una máquina |
| [**findAllPreventivePlanAssignments**](AsignacionesDePlanesPreventivosApi.md#findallpreventiveplanassignments) | **GET** /api/preventive-plan-assignments | Obtiene asignaciones preventivas paginadas |
| [**findPreventivePlanAssignmentByCode**](AsignacionesDePlanesPreventivosApi.md#findpreventiveplanassignmentbycode) | **GET** /api/preventive-plan-assignments/by-code/{preventivePlanAssignmentCode} | Obtiene una asignación preventiva por código funcional |
| [**findPreventivePlanAssignmentById**](AsignacionesDePlanesPreventivosApi.md#findpreventiveplanassignmentbyid) | **GET** /api/preventive-plan-assignments/{id} | Obtiene una asignación preventiva por ID |
| [**findPreventivePlanAssignmentsByActive**](AsignacionesDePlanesPreventivosApi.md#findpreventiveplanassignmentsbyactive) | **GET** /api/preventive-plan-assignments/by-status | Filtra asignaciones preventivas por disponibilidad |
| [**findPreventivePlanAssignmentsByMachineId**](AsignacionesDePlanesPreventivosApi.md#findpreventiveplanassignmentsbymachineid) | **GET** /api/preventive-plan-assignments/by-machine/{machineId} | Filtra asignaciones preventivas por máquina |
| [**findPreventivePlanAssignmentsByPreventivePlanId**](AsignacionesDePlanesPreventivosApi.md#findpreventiveplanassignmentsbypreventiveplanid) | **GET** /api/preventive-plan-assignments/by-preventive-plan/{preventivePlanId} | Filtra asignaciones por plan preventivo |
| [**updatePreventivePlanAssignment**](AsignacionesDePlanesPreventivosApi.md#updatepreventiveplanassignmentoperation) | **PUT** /api/preventive-plan-assignments/{id} | Actualiza una asignación preventiva |



## createPreventivePlanAssignment

> ApiSuccessResponsePreventivePlanAssignmentResponse createPreventivePlanAssignment(createPreventivePlanAssignmentRequest)

Asigna un plan preventivo a una máquina

Crea una asignación activa entre un plan preventivo y una máquina con el calendario indicado. Requiere un plan activo y una máquina en estado ACTIVE.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { CreatePreventivePlanAssignmentOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // CreatePreventivePlanAssignmentRequest
    createPreventivePlanAssignmentRequest: ...,
  } satisfies CreatePreventivePlanAssignmentOperationRequest;

  try {
    const data = await api.createPreventivePlanAssignment(body);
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
| **createPreventivePlanAssignmentRequest** | [CreatePreventivePlanAssignmentRequest](CreatePreventivePlanAssignmentRequest.md) |  | |

### Return type

[**ApiSuccessResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Devuelve la asignación creada. |  * Location - URL de consulta de la asignación creada. <br>  |
| **400** | El cuerpo de la solicitud no es válido. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe el plan preventivo o la máquina indicados. |  -  |
| **409** | El plan está inactivo, la máquina no está activa o ya existe una asignación para ese plan y esa máquina. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findAllPreventivePlanAssignments

> ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse findAllPreventivePlanAssignments(page, size)

Obtiene asignaciones preventivas paginadas

Devuelve una página de asignaciones de planes preventivos a máquinas, ordenada por ID.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { FindAllPreventivePlanAssignmentsRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de asignaciones preventivas por página. (optional)
    size: 20,
  } satisfies FindAllPreventivePlanAssignmentsRequest;

  try {
    const data = await api.findAllPreventivePlanAssignments(body);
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
| **size** | `number` | Número de asignaciones preventivas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de asignaciones, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlanAssignmentByCode

> ApiSuccessResponsePreventivePlanAssignmentResponse findPreventivePlanAssignmentByCode(preventivePlanAssignmentCode)

Obtiene una asignación preventiva por código funcional

Permite al administrador consultar una asignación activa o inactiva por su código funcional.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { FindPreventivePlanAssignmentByCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // string | Prefijo PPA en mayúsculas o minúsculas seguido de siete dígitos.
    preventivePlanAssignmentCode: PPA0000001,
  } satisfies FindPreventivePlanAssignmentByCodeRequest;

  try {
    const data = await api.findPreventivePlanAssignmentByCode(body);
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
| **preventivePlanAssignmentCode** | `string` | Prefijo PPA en mayúsculas o minúsculas seguido de siete dígitos. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos de la asignación solicitada. |  -  |
| **400** | El código debe tener el formato PPA seguido de siete dígitos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe una asignación preventiva con el código funcional indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlanAssignmentById

> ApiSuccessResponsePreventivePlanAssignmentResponse findPreventivePlanAssignmentById(id)

Obtiene una asignación preventiva por ID

Devuelve los datos de la asignación de un plan preventivo a una máquina.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { FindPreventivePlanAssignmentByIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // number | ID de la asignación preventiva.
    id: 1,
  } satisfies FindPreventivePlanAssignmentByIdRequest;

  try {
    const data = await api.findPreventivePlanAssignmentById(body);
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
| **id** | `number` | ID de la asignación preventiva. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos de la asignación solicitada. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe una asignación preventiva con el ID indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlanAssignmentsByActive

> ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse findPreventivePlanAssignmentsByActive(active, page, size)

Filtra asignaciones preventivas por disponibilidad

Devuelve una página de asignaciones preventivas según estén activas o inactivas.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { FindPreventivePlanAssignmentsByActiveRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // boolean | Disponibilidad de la asignación preventiva.
    active: true,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de asignaciones preventivas por página. (optional)
    size: 20,
  } satisfies FindPreventivePlanAssignmentsByActiveRequest;

  try {
    const data = await api.findPreventivePlanAssignmentsByActive(body);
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
| **active** | `boolean` | Disponibilidad de la asignación preventiva. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de asignaciones preventivas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de asignaciones, que puede estar vacía. |  -  |
| **400** | El estado o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlanAssignmentsByMachineId

> ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse findPreventivePlanAssignmentsByMachineId(machineId, page, size)

Filtra asignaciones preventivas por máquina

Devuelve una página de asignaciones preventivas configuradas para la máquina indicada.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { FindPreventivePlanAssignmentsByMachineIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // number | ID de la máquina.
    machineId: 1,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de asignaciones preventivas por página. (optional)
    size: 20,
  } satisfies FindPreventivePlanAssignmentsByMachineIdRequest;

  try {
    const data = await api.findPreventivePlanAssignmentsByMachineId(body);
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
| **machineId** | `number` | ID de la máquina. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de asignaciones preventivas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de asignaciones, que puede estar vacía. |  -  |
| **400** | El ID de la máquina o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlanAssignmentsByPreventivePlanId

> ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse findPreventivePlanAssignmentsByPreventivePlanId(preventivePlanId, page, size)

Filtra asignaciones por plan preventivo

Devuelve una página de asignaciones configuradas a partir del plan preventivo indicado.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { FindPreventivePlanAssignmentsByPreventivePlanIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // number | ID del plan preventivo.
    preventivePlanId: 1,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de asignaciones preventivas por página. (optional)
    size: 20,
  } satisfies FindPreventivePlanAssignmentsByPreventivePlanIdRequest;

  try {
    const data = await api.findPreventivePlanAssignmentsByPreventivePlanId(body);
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
| **size** | `number` | Número de asignaciones preventivas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePageResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de asignaciones, que puede estar vacía. |  -  |
| **400** | El ID del plan preventivo o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## updatePreventivePlanAssignment

> ApiSuccessResponsePreventivePlanAssignmentResponse updatePreventivePlanAssignment(id, updatePreventivePlanAssignmentRequest)

Actualiza una asignación preventiva

Actualiza el calendario y la disponibilidad de una asignación preventiva existente. Si se solicita active&#x3D;true, el plan asociado debe estar activo y la máquina en estado ACTIVE. La desactivación se permite en cualquier estado del plan y de la máquina.

### Example

```ts
import {
  Configuration,
  AsignacionesDePlanesPreventivosApi,
} from '';
import type { UpdatePreventivePlanAssignmentOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new AsignacionesDePlanesPreventivosApi(config);

  const body = {
    // number | ID de la asignación preventiva.
    id: 1,
    // UpdatePreventivePlanAssignmentRequest
    updatePreventivePlanAssignmentRequest: ...,
  } satisfies UpdatePreventivePlanAssignmentOperationRequest;

  try {
    const data = await api.updatePreventivePlanAssignment(body);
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
| **id** | `number` | ID de la asignación preventiva. | [Defaults to `undefined`] |
| **updatePreventivePlanAssignmentRequest** | [UpdatePreventivePlanAssignmentRequest](UpdatePreventivePlanAssignmentRequest.md) |  | |

### Return type

[**ApiSuccessResponsePreventivePlanAssignmentResponse**](ApiSuccessResponsePreventivePlanAssignmentResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la asignación con su calendario y estado de activación actualizados. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe una asignación preventiva con el ID indicado. |  -  |
| **409** | No se puede activar la asignación porque su plan está inactivo o su máquina no está activa. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

