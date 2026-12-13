# IncidenciasDePreventivosApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createIncident**](IncidenciasDePreventivosApi.md#createincidentoperation) | **POST** /api/preventives/{preventiveId}/incidents | Comunica una incidencia durante un preventivo |
| [**findAllIncidentsByPreventiveId**](IncidenciasDePreventivosApi.md#findallincidentsbypreventiveid) | **GET** /api/preventives/{preventiveId}/incidents | Obtiene las incidencias de un preventivo |



## createIncident

> ApiSuccessResponseIncidentResponse createIncident(preventiveId, createIncidentRequest)

Comunica una incidencia durante un preventivo

El inspector asignado a un preventivo en progreso puede comunicar una incidencia detectada durante su ejecución.

### Example

```ts
import {
  Configuration,
  IncidenciasDePreventivosApi,
} from '';
import type { CreateIncidentOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasDePreventivosApi(config);

  const body = {
    // number | ID del preventivo.
    preventiveId: 1,
    // CreateIncidentRequest
    createIncidentRequest: ...,
  } satisfies CreateIncidentOperationRequest;

  try {
    const data = await api.createIncident(body);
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
| **preventiveId** | `number` | ID del preventivo. | [Defaults to `undefined`] |
| **createIncidentRequest** | [CreateIncidentRequest](CreateIncidentRequest.md) |  | |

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
| **201** | Devuelve la incidencia creada. |  * Location - URL de consulta de la incidencia creada. <br>  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de inspector y que el preventivo esté asignado al inspector autenticado. |  -  |
| **404** | No existe el preventivo o el inspector autenticado. |  -  |
| **409** | El preventivo no está en progreso. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findAllIncidentsByPreventiveId

> ApiSuccessResponsePageResponseIncidentResponse findAllIncidentsByPreventiveId(preventiveId, page, size)

Obtiene las incidencias de un preventivo

Devuelve una página de incidencias asociadas al preventivo indicado. Es una consulta de solo lectura disponible para administradores e inspectores, también cuando el inspector no sea el asignado al preventivo.

### Example

```ts
import {
  Configuration,
  IncidenciasDePreventivosApi,
} from '';
import type { FindAllIncidentsByPreventiveIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new IncidenciasDePreventivosApi(config);

  const body = {
    // number | ID del preventivo.
    preventiveId: 1,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de incidencias por página. (optional)
    size: 20,
  } satisfies FindAllIncidentsByPreventiveIdRequest;

  try {
    const data = await api.findAllIncidentsByPreventiveId(body);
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
| **preventiveId** | `number` | ID del preventivo. | [Defaults to `undefined`] |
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
| **200** | Devuelve una página de incidencias asociadas al preventivo, que puede estar vacía. |  -  |
| **400** | El ID del preventivo o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador o inspector. |  -  |
| **404** | No existe un preventivo con el ID indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

