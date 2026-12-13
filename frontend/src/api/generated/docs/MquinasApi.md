# MquinasApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createMachine**](MquinasApi.md#createmachineoperation) | **POST** /api/machines | Registra una máquina |
| [**findAllMachines**](MquinasApi.md#findallmachines) | **GET** /api/machines | Lista máquinas |
| [**findMachineById**](MquinasApi.md#findmachinebyid) | **GET** /api/machines/{id} | Obtiene una máquina por ID |
| [**findMachinesByAssetCode**](MquinasApi.md#findmachinesbyassetcode) | **GET** /api/machines/by-asset-code | Busca máquinas por código patrimonial |
| [**findMachinesBySerialNumber**](MquinasApi.md#findmachinesbyserialnumber) | **GET** /api/machines/by-serial-number | Busca máquinas por número de serie |
| [**findMachinesByStatus**](MquinasApi.md#findmachinesbystatus) | **GET** /api/machines/by-status | Filtra máquinas por estado operativo |
| [**listAllStatuses**](MquinasApi.md#listallstatuses) | **GET** /api/machines/statuses | Obtiene los estados operativos disponibles |
| [**updateMachine**](MquinasApi.md#updatemachineoperation) | **PUT** /api/machines/{id} | Actualiza una máquina |
| [**updateMachineAssetCode**](MquinasApi.md#updatemachineassetcode) | **PUT** /api/machines/{id}/asset-code | Corrige el código patrimonial de una máquina |



## createMachine

> ApiSuccessResponseMachineResponse createMachine(createMachineRequest)

Registra una máquina

Un administrador registra una máquina con un código patrimonial único. La máquina se crea en estado &#x60;ACTIVE&#x60;. El código patrimonial se normaliza a mayúsculas. 

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { CreateMachineOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // CreateMachineRequest
    createMachineRequest: ...,
  } satisfies CreateMachineOperationRequest;

  try {
    const data = await api.createMachine(body);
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
| **createMachineRequest** | [CreateMachineRequest](CreateMachineRequest.md) |  | |

### Return type

[**ApiSuccessResponseMachineResponse**](ApiSuccessResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Devuelve los datos de la máquina creada. |  * Location - URL de la máquina creada. <br>  |
| **400** | El cuerpo de la solicitud contiene datos inválidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **409** | El código patrimonial o el número de serie ya están en uso. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findAllMachines

> ApiSuccessResponsePageResponseMachineResponse findAllMachines(page, size)

Lista máquinas

Permite consultar las máquinas registradas por orden ascendente de ID.

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { FindAllMachinesRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de máquinas por página. (optional)
    size: 20,
  } satisfies FindAllMachinesRequest;

  try {
    const data = await api.findAllMachines(body);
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
| **size** | `number` | Número de máquinas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseMachineResponse**](ApiSuccessResponsePageResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de máquinas registradas. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findMachineById

> ApiSuccessResponseMachineResponse findMachineById(id)

Obtiene una máquina por ID

Permite consultar los datos de una máquina registrada.

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { FindMachineByIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // number | ID de la máquina que se consulta.
    id: 1,
  } satisfies FindMachineByIdRequest;

  try {
    const data = await api.findMachineById(body);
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
| **id** | `number` | ID de la máquina que se consulta. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseMachineResponse**](ApiSuccessResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos de la máquina encontrada. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **404** | No existe una máquina con el ID indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findMachinesByAssetCode

> ApiSuccessResponsePageResponseMachineResponse findMachinesByAssetCode(assetCode, page, size)

Busca máquinas por código patrimonial

Devuelve una página de máquinas cuyo código patrimonial contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas. 

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { FindMachinesByAssetCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // string | Texto de búsqueda del código patrimonial.
    assetCode: MAQ-00,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de máquinas por página. (optional)
    size: 20,
  } satisfies FindMachinesByAssetCodeRequest;

  try {
    const data = await api.findMachinesByAssetCode(body);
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
| **assetCode** | `string` | Texto de búsqueda del código patrimonial. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de máquinas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseMachineResponse**](ApiSuccessResponsePageResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la página de resultados. Si no hay coincidencias, la página está vacía. |  -  |
| **400** | Los parámetros de búsqueda o paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findMachinesBySerialNumber

> ApiSuccessResponsePageResponseMachineResponse findMachinesBySerialNumber(serialNumber, page, size)

Busca máquinas por número de serie

Devuelve una página de máquinas cuyo número de serie contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas. 

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { FindMachinesBySerialNumberRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // string | Texto de búsqueda del número de serie.
    serialNumber: SN-MAQ-00,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de máquinas por página. (optional)
    size: 20,
  } satisfies FindMachinesBySerialNumberRequest;

  try {
    const data = await api.findMachinesBySerialNumber(body);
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
| **serialNumber** | `string` | Texto de búsqueda del número de serie. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de máquinas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseMachineResponse**](ApiSuccessResponsePageResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la página de resultados. Si no hay coincidencias, la página está vacía. |  -  |
| **400** | Los parámetros de búsqueda o paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findMachinesByStatus

> ApiSuccessResponsePageResponseMachineResponse findMachinesByStatus(status, page, size)

Filtra máquinas por estado operativo

Devuelve una página de máquinas con el estado operativo indicado.

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { FindMachinesByStatusRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // 'ACTIVE' | 'INACTIVE' | 'RETIRED' | Código del estado operativo. Los códigos disponibles se pueden consultar en `/api/machines/statuses`.
    status: ACTIVE,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de máquinas por página. (optional)
    size: 20,
  } satisfies FindMachinesByStatusRequest;

  try {
    const data = await api.findMachinesByStatus(body);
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
| **status** | `ACTIVE`, `INACTIVE`, `RETIRED` | Código del estado operativo. Los códigos disponibles se pueden consultar en &#x60;/api/machines/statuses&#x60;. | [Defaults to `undefined`] [Enum: ACTIVE, INACTIVE, RETIRED] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de máquinas por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseMachineResponse**](ApiSuccessResponsePageResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve la página de resultados. Si no hay coincidencias, la página está vacía. |  -  |
| **400** | El código del estado operativo o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## listAllStatuses

> ApiSuccessResponseListCatalogOptionResponse listAllStatuses()

Obtiene los estados operativos disponibles

Permite consultar los estados operativos admitidos por la API.

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { ListAllStatusesRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  try {
    const data = await api.listAllStatuses();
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
| **200** | Devuelve la lista de estados operativos con su código y descripción. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## updateMachine

> ApiSuccessResponseMachineResponse updateMachine(id, updateMachineRequest)

Actualiza una máquina

Actualiza el nombre, el fabricante, el modelo, el número de serie, la ubicación y el estado operativo de la máquina. Los campos opcionales omitidos quedan sin valor. Se conservan el código patrimonial y la fecha de puesta en servicio. 

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { UpdateMachineOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // number | ID de la máquina que se actualiza.
    id: 1,
    // UpdateMachineRequest
    updateMachineRequest: ...,
  } satisfies UpdateMachineOperationRequest;

  try {
    const data = await api.updateMachine(body);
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
| **id** | `number` | ID de la máquina que se actualiza. | [Defaults to `undefined`] |
| **updateMachineRequest** | [UpdateMachineRequest](UpdateMachineRequest.md) |  | |

### Return type

[**ApiSuccessResponseMachineResponse**](ApiSuccessResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos de la máquina actualizada. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe una máquina con el ID indicado. |  -  |
| **409** | El número de serie ya pertenece a otra máquina. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## updateMachineAssetCode

> ApiSuccessResponseMachineResponse updateMachineAssetCode(id, updateAssetCodeRequest)

Corrige el código patrimonial de una máquina

Actualiza únicamente el código patrimonial de la máquina. El código recibido se normaliza a mayúsculas. 

### Example

```ts
import {
  Configuration,
  MquinasApi,
} from '';
import type { UpdateMachineAssetCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new MquinasApi(config);

  const body = {
    // number | ID de la máquina cuyo código patrimonial se corrige.
    id: 1,
    // UpdateAssetCodeRequest
    updateAssetCodeRequest: ...,
  } satisfies UpdateMachineAssetCodeRequest;

  try {
    const data = await api.updateMachineAssetCode(body);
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
| **id** | `number` | ID de la máquina cuyo código patrimonial se corrige. | [Defaults to `undefined`] |
| **updateAssetCodeRequest** | [UpdateAssetCodeRequest](UpdateAssetCodeRequest.md) |  | |

### Return type

[**ApiSuccessResponseMachineResponse**](ApiSuccessResponseMachineResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve los datos de la máquina con el código patrimonial actualizado. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe una máquina con el ID indicado. |  -  |
| **409** | El código patrimonial ya pertenece a otra máquina. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

