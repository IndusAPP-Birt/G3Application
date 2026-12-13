# PlanesPreventivosApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createPreventivePlan**](PlanesPreventivosApi.md#createpreventiveplanoperation) | **POST** /api/preventive-plans | Crea un plan preventivo |
| [**findAllPreventivePlans**](PlanesPreventivosApi.md#findallpreventiveplans) | **GET** /api/preventive-plans | Obtiene planes preventivos paginados |
| [**findPreventivePlanByCode**](PlanesPreventivosApi.md#findpreventiveplanbycode) | **GET** /api/preventive-plans/by-code/{preventivePlanCode} | Obtiene un plan preventivo por código funcional |
| [**findPreventivePlanById**](PlanesPreventivosApi.md#findpreventiveplanbyid) | **GET** /api/preventive-plans/{id} | Obtiene un plan preventivo por ID |
| [**findPreventivePlansByActive**](PlanesPreventivosApi.md#findpreventiveplansbyactive) | **GET** /api/preventive-plans/by-status | Filtra planes preventivos por disponibilidad |
| [**findPreventivePlansByName**](PlanesPreventivosApi.md#findpreventiveplansbyname) | **GET** /api/preventive-plans/by-name | Filtra planes preventivos por nombre |
| [**updatePreventivePlan**](PlanesPreventivosApi.md#updatepreventiveplanoperation) | **PUT** /api/preventive-plans/{id} | Actualiza un plan preventivo |



## createPreventivePlan

> ApiSuccessResponsePreventivePlanResponse createPreventivePlan(createPreventivePlanRequest)

Crea un plan preventivo

Crea un plan con un código funcional generado automáticamente.

### Example

```ts
import {
  Configuration,
  PlanesPreventivosApi,
} from '';
import type { CreatePreventivePlanOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PlanesPreventivosApi(config);

  const body = {
    // CreatePreventivePlanRequest
    createPreventivePlanRequest: ...,
  } satisfies CreatePreventivePlanOperationRequest;

  try {
    const data = await api.createPreventivePlan(body);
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
| **createPreventivePlanRequest** | [CreatePreventivePlanRequest](CreatePreventivePlanRequest.md) |  | |

### Return type

[**ApiSuccessResponsePreventivePlanResponse**](ApiSuccessResponsePreventivePlanResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Devuelve el plan preventivo creado. |  * Location - URL de consulta del plan preventivo creado. <br>  |
| **400** | El cuerpo de la solicitud no es válido. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findAllPreventivePlans

> ApiSuccessResponsePageResponsePreventivePlanResponse findAllPreventivePlans(page, size)

Obtiene planes preventivos paginados

Devuelve una página de plantillas preventivas ordenada por ID.

### Example

```ts
import {
  Configuration,
  PlanesPreventivosApi,
} from '';
import type { FindAllPreventivePlansRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PlanesPreventivosApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de planes preventivos por página. (optional)
    size: 20,
  } satisfies FindAllPreventivePlansRequest;

  try {
    const data = await api.findAllPreventivePlans(body);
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
| **size** | `number` | Número de planes preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventivePlanResponse**](ApiSuccessResponsePageResponsePreventivePlanResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de planes preventivos, que puede estar vacía. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlanByCode

> ApiSuccessResponsePreventivePlanResponse findPreventivePlanByCode(preventivePlanCode)

Obtiene un plan preventivo por código funcional

Permite consultar un plan activo o inactivo.

### Example

```ts
import {
  Configuration,
  PlanesPreventivosApi,
} from '';
import type { FindPreventivePlanByCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PlanesPreventivosApi(config);

  const body = {
    // string | Prefijo PLN en mayúsculas o minúsculas seguido de siete dígitos.
    preventivePlanCode: PLN0000001,
  } satisfies FindPreventivePlanByCodeRequest;

  try {
    const data = await api.findPreventivePlanByCode(body);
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
| **preventivePlanCode** | `string` | Prefijo PLN en mayúsculas o minúsculas seguido de siete dígitos. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventivePlanResponse**](ApiSuccessResponsePreventivePlanResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos del plan preventivo solicitado. |  -  |
| **400** | El código debe tener el formato PLN seguido de siete dígitos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un plan preventivo con el código funcional indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlanById

> ApiSuccessResponsePreventivePlanResponse findPreventivePlanById(id)

Obtiene un plan preventivo por ID

Devuelve los datos de la plantilla preventiva solicitada.

### Example

```ts
import {
  Configuration,
  PlanesPreventivosApi,
} from '';
import type { FindPreventivePlanByIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PlanesPreventivosApi(config);

  const body = {
    // number | ID del plan preventivo.
    id: 1,
  } satisfies FindPreventivePlanByIdRequest;

  try {
    const data = await api.findPreventivePlanById(body);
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
| **id** | `number` | ID del plan preventivo. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponsePreventivePlanResponse**](ApiSuccessResponsePreventivePlanResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos del plan preventivo solicitado. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un plan preventivo con el ID indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlansByActive

> ApiSuccessResponsePageResponsePreventivePlanResponse findPreventivePlansByActive(active, page, size)

Filtra planes preventivos por disponibilidad

Devuelve una página de plantillas preventivas según estén activas o inactivas para nuevas asignaciones.

### Example

```ts
import {
  Configuration,
  PlanesPreventivosApi,
} from '';
import type { FindPreventivePlansByActiveRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PlanesPreventivosApi(config);

  const body = {
    // boolean | Disponibilidad del plan para nuevas asignaciones.
    active: true,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de planes preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivePlansByActiveRequest;

  try {
    const data = await api.findPreventivePlansByActive(body);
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
| **active** | `boolean` | Disponibilidad del plan para nuevas asignaciones. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de planes preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventivePlanResponse**](ApiSuccessResponsePageResponsePreventivePlanResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de planes preventivos, que puede estar vacía. |  -  |
| **400** | El estado o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findPreventivePlansByName

> ApiSuccessResponsePageResponsePreventivePlanResponse findPreventivePlansByName(name, page, size)

Filtra planes preventivos por nombre

Devuelve una página de plantillas preventivas cuyo nombre contiene el texto indicado, sin distinguir mayúsculas de minúsculas.

### Example

```ts
import {
  Configuration,
  PlanesPreventivosApi,
} from '';
import type { FindPreventivePlansByNameRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PlanesPreventivosApi(config);

  const body = {
    // string | Texto de búsqueda que debe aparecer en el nombre del plan preventivo.
    name: revisión,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de planes preventivos por página. (optional)
    size: 20,
  } satisfies FindPreventivePlansByNameRequest;

  try {
    const data = await api.findPreventivePlansByName(body);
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
| **name** | `string` | Texto de búsqueda que debe aparecer en el nombre del plan preventivo. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de planes preventivos por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponsePreventivePlanResponse**](ApiSuccessResponsePageResponsePreventivePlanResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de planes preventivos, que puede estar vacía. |  -  |
| **400** | El texto de búsqueda o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## updatePreventivePlan

> ApiSuccessResponsePreventivePlanResponse updatePreventivePlan(id, updatePreventivePlanRequest)

Actualiza un plan preventivo

Actualiza el nombre, la descripción y la disponibilidad de la plantilla. Conserva su código funcional.

### Example

```ts
import {
  Configuration,
  PlanesPreventivosApi,
} from '';
import type { UpdatePreventivePlanOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new PlanesPreventivosApi(config);

  const body = {
    // number | ID del plan preventivo.
    id: 1,
    // UpdatePreventivePlanRequest
    updatePreventivePlanRequest: ...,
  } satisfies UpdatePreventivePlanOperationRequest;

  try {
    const data = await api.updatePreventivePlan(body);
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
| **id** | `number` | ID del plan preventivo. | [Defaults to `undefined`] |
| **updatePreventivePlanRequest** | [UpdatePreventivePlanRequest](UpdatePreventivePlanRequest.md) |  | |

### Return type

[**ApiSuccessResponsePreventivePlanResponse**](ApiSuccessResponsePreventivePlanResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el plan preventivo actualizado. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un plan preventivo con el ID indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

