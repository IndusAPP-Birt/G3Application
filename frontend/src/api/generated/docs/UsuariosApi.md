# UsuariosApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**createUser**](UsuariosApi.md#createuseroperation) | **POST** /api/users | Crea un usuario |
| [**findActiveUsersByRole**](UsuariosApi.md#findactiveusersbyrole) | **GET** /api/users/active-by-role | Obtiene usuarios habilitados por rol |
| [**findAllUsers**](UsuariosApi.md#findallusers) | **GET** /api/users | Lista usuarios |
| [**findByUserCode**](UsuariosApi.md#findbyusercode) | **GET** /api/users/by-code/{userCode} | Obtiene un usuario por código funcional |
| [**findUserById**](UsuariosApi.md#finduserbyid) | **GET** /api/users/{id} | Obtiene un usuario por ID |
| [**findUsersByEmail**](UsuariosApi.md#findusersbyemail) | **GET** /api/users/by-email | Busca usuarios por correo electrónico |
| [**findUsersByEnabled**](UsuariosApi.md#findusersbyenabled) | **GET** /api/users/by-status | Filtra usuarios por estado de habilitación |
| [**findUsersByRole**](UsuariosApi.md#findusersbyrole) | **GET** /api/users/by-role | Filtra usuarios por rol |
| [**getAuthenticatedUser**](UsuariosApi.md#getauthenticateduser) | **GET** /api/users/me | Obtiene el perfil del usuario autenticado |
| [**listAllRoles**](UsuariosApi.md#listallroles) | **GET** /api/users/roles | Obtiene los roles disponibles |
| [**resetUserPassword**](UsuariosApi.md#resetuserpasswordoperation) | **PUT** /api/users/{id}/password | Restablece la contraseña de un usuario |
| [**updateUser**](UsuariosApi.md#updateuseroperation) | **PUT** /api/users/{id} | Actualiza un usuario |



## createUser

> ApiSuccessResponseUserResponse createUser(createUserRequest)

Crea un usuario

Un administrador registra un usuario con el rol indicado. La cuenta se crea habilitada.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { CreateUserOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // CreateUserRequest
    createUserRequest: ...,
  } satisfies CreateUserOperationRequest;

  try {
    const data = await api.createUser(body);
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
| **createUserRequest** | [CreateUserRequest](CreateUserRequest.md) |  | |

### Return type

[**ApiSuccessResponseUserResponse**](ApiSuccessResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **201** | Devuelve el perfil del usuario creado. |  * Location - URL del usuario creado. <br>  |
| **400** | El cuerpo de la solicitud contiene datos inválidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **409** | Ya existe un usuario con el correo electrónico indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findActiveUsersByRole

> ApiSuccessResponsePageResponseUserResponse findActiveUsersByRole(role, page, size)

Obtiene usuarios habilitados por rol

Devuelve una página de usuarios habilitados. Un administrador puede consultar cualquier rol. Un inspector solo puede consultar técnicos de mantenimiento. 

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { FindActiveUsersByRoleRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // 'ROLE_ADMINISTRATOR' | 'ROLE_INSPECTOR' | 'ROLE_MAINTENANCE_TECHNICIAN' | Rol por el que se filtran los usuarios.
    role: ROLE_MAINTENANCE_TECHNICIAN,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de usuarios por página. (optional)
    size: 20,
  } satisfies FindActiveUsersByRoleRequest;

  try {
    const data = await api.findActiveUsersByRole(body);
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
| **role** | `ROLE_ADMINISTRATOR`, `ROLE_INSPECTOR`, `ROLE_MAINTENANCE_TECHNICIAN` | Rol por el que se filtran los usuarios. | [Defaults to `undefined`] [Enum: ROLE_ADMINISTRATOR, ROLE_INSPECTOR, ROLE_MAINTENANCE_TECHNICIAN] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de usuarios por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseUserResponse**](ApiSuccessResponsePageResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de usuarios habilitados del rol solicitado. |  -  |
| **400** | El rol o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador o inspector. Los inspectores solo pueden consultar técnicos de mantenimiento. |  -  |
| **404** | No existe el usuario identificado por el JWT. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findAllUsers

> ApiSuccessResponsePageResponseUserResponse findAllUsers(page, size)

Lista usuarios

Permite a un administrador consultar los usuarios registrados por orden ascendente de ID.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { FindAllUsersRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de usuarios por página. (optional)
    size: 20,
  } satisfies FindAllUsersRequest;

  try {
    const data = await api.findAllUsers(body);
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
| **size** | `number` | Número de usuarios por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseUserResponse**](ApiSuccessResponsePageResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de usuarios registrados. |  -  |
| **400** | Los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findByUserCode

> ApiSuccessResponseUserResponse findByUserCode(userCode)

Obtiene un usuario por código funcional

La búsqueda admite el prefijo USR en mayúsculas o minúsculas.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { FindByUserCodeRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // string | Código funcional único del usuario.
    userCode: USR0000001,
  } satisfies FindByUserCodeRequest;

  try {
    const data = await api.findByUserCode(body);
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
| **userCode** | `string` | Código funcional único del usuario. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseUserResponse**](ApiSuccessResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el perfil del usuario encontrado. |  -  |
| **400** | El código funcional debe tener el prefijo USR seguido de siete dígitos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un usuario con el código funcional indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findUserById

> ApiSuccessResponseUserResponse findUserById(id)

Obtiene un usuario por ID

Un administrador puede consultar el perfil de un usuario por su ID numérico.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { FindUserByIdRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // number | ID del usuario que se consulta.
    id: 1,
  } satisfies FindUserByIdRequest;

  try {
    const data = await api.findUserById(body);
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
| **id** | `number` | ID del usuario que se consulta. | [Defaults to `undefined`] |

### Return type

[**ApiSuccessResponseUserResponse**](ApiSuccessResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el perfil del usuario encontrado. |  -  |
| **400** | El ID debe ser un número entero mayor que cero. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un usuario con el ID indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findUsersByEmail

> ApiSuccessResponsePageResponseUserResponse findUsersByEmail(email, page, size)

Busca usuarios por correo electrónico

Devuelve una página de usuarios cuyo correo electrónico contiene el texto indicado, sin distinguir mayúsculas de minúsculas. 

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { FindUsersByEmailRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // string | Texto parcial que debe contener el correo electrónico.
    email: birtlh,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de usuarios por página. (optional)
    size: 20,
  } satisfies FindUsersByEmailRequest;

  try {
    const data = await api.findUsersByEmail(body);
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
| **email** | `string` | Texto parcial que debe contener el correo electrónico. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de usuarios por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseUserResponse**](ApiSuccessResponsePageResponseUserResponse.md)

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
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findUsersByEnabled

> ApiSuccessResponsePageResponseUserResponse findUsersByEnabled(enabled, page, size)

Filtra usuarios por estado de habilitación

Devuelve una página de usuarios habilitados o deshabilitados.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { FindUsersByEnabledRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // boolean | true para cuentas habilitadas y false para cuentas deshabilitadas.
    enabled: true,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de usuarios por página. (optional)
    size: 20,
  } satisfies FindUsersByEnabledRequest;

  try {
    const data = await api.findUsersByEnabled(body);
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
| **enabled** | `boolean` | true para cuentas habilitadas y false para cuentas deshabilitadas. | [Defaults to `undefined`] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de usuarios por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseUserResponse**](ApiSuccessResponsePageResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de usuarios con el estado de habilitación solicitado. |  -  |
| **400** | Los parámetros de filtrado o paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## findUsersByRole

> ApiSuccessResponsePageResponseUserResponse findUsersByRole(role, page, size)

Filtra usuarios por rol

La consulta incluye usuarios habilitados y deshabilitados con el rol indicado.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { FindUsersByRoleRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // 'ROLE_ADMINISTRATOR' | 'ROLE_INSPECTOR' | 'ROLE_MAINTENANCE_TECHNICIAN' | Rol por el que se filtran los usuarios.
    role: ROLE_INSPECTOR,
    // number | Número de página. La primera página es la 0. (optional)
    page: 0,
    // number | Número de usuarios por página. (optional)
    size: 20,
  } satisfies FindUsersByRoleRequest;

  try {
    const data = await api.findUsersByRole(body);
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
| **role** | `ROLE_ADMINISTRATOR`, `ROLE_INSPECTOR`, `ROLE_MAINTENANCE_TECHNICIAN` | Rol por el que se filtran los usuarios. | [Defaults to `undefined`] [Enum: ROLE_ADMINISTRATOR, ROLE_INSPECTOR, ROLE_MAINTENANCE_TECHNICIAN] |
| **page** | `number` | Número de página. La primera página es la 0. | [Optional] [Defaults to `0`] |
| **size** | `number` | Número de usuarios por página. | [Optional] [Defaults to `20`] |

### Return type

[**ApiSuccessResponsePageResponseUserResponse**](ApiSuccessResponsePageResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve una página de usuarios con el rol solicitado. |  -  |
| **400** | El rol o los parámetros de paginación no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## getAuthenticatedUser

> ApiSuccessResponseUserResponse getAuthenticatedUser()

Obtiene el perfil del usuario autenticado

Cualquier usuario autenticado puede consultar su propio perfil.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { GetAuthenticatedUserRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  try {
    const data = await api.getAuthenticatedUser();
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

[**ApiSuccessResponseUserResponse**](ApiSuccessResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: Not defined
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el perfil del usuario autenticado. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **404** | No existe el usuario identificado por el JWT. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## listAllRoles

> ApiSuccessResponseListCatalogOptionResponse listAllRoles()

Obtiene los roles disponibles

Permite a un administrador consultar los roles que puede asignar al crear o editar un usuario.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { ListAllRolesRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  try {
    const data = await api.listAllRoles();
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
| **200** | Devuelve la lista de roles con su código y descripción. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## resetUserPassword

> ApiSuccessResponseUserResponse resetUserPassword(id, resetUserPasswordRequest)

Restablece la contraseña de un usuario

Un administrador establece una nueva contraseña para el usuario indicado.

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { ResetUserPasswordOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // number | ID del usuario cuya contraseña se restablece.
    id: 1,
    // ResetUserPasswordRequest
    resetUserPasswordRequest: ...,
  } satisfies ResetUserPasswordOperationRequest;

  try {
    const data = await api.resetUserPassword(body);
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
| **id** | `number` | ID del usuario cuya contraseña se restablece. | [Defaults to `undefined`] |
| **resetUserPasswordRequest** | [ResetUserPasswordRequest](ResetUserPasswordRequest.md) |  | |

### Return type

[**ApiSuccessResponseUserResponse**](ApiSuccessResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el perfil actualizado del usuario tras restablecer su contraseña. |  -  |
| **400** | El identificador o la nueva contraseña no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe un usuario con el identificador indicado. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


## updateUser

> ApiSuccessResponseUserResponse updateUser(id, updateUserRequest)

Actualiza un usuario

Actualiza el nombre, los apellidos, el correo electrónico, el rol y el estado de habilitación del usuario. La contraseña se conserva. El administrador autenticado debe conservar su rol y seguir habilitado. Debe permanecer al menos un administrador habilitado. 

### Example

```ts
import {
  Configuration,
  UsuariosApi,
} from '';
import type { UpdateUserOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const config = new Configuration({ 
    // Configure HTTP bearer authorization: bearerAuth
    accessToken: "YOUR BEARER TOKEN",
  });
  const api = new UsuariosApi(config);

  const body = {
    // number | ID del usuario que se actualiza.
    id: 1,
    // UpdateUserRequest
    updateUserRequest: ...,
  } satisfies UpdateUserOperationRequest;

  try {
    const data = await api.updateUser(body);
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
| **id** | `number` | ID del usuario que se actualiza. | [Defaults to `undefined`] |
| **updateUserRequest** | [UpdateUserRequest](UpdateUserRequest.md) |  | |

### Return type

[**ApiSuccessResponseUserResponse**](ApiSuccessResponseUserResponse.md)

### Authorization

[bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el perfil actualizado del usuario. |  -  |
| **400** | El ID o el cuerpo de la solicitud no son válidos. |  -  |
| **401** | No se ha proporcionado un JWT válido. |  -  |
| **403** | La operación requiere el rol de administrador. |  -  |
| **404** | No existe el usuario indicado o el administrador identificado por el JWT. |  -  |
| **409** | El correo electrónico pertenece a otro usuario, el administrador autenticado intenta deshabilitarse o cambiar su rol, o la actualización dejaría el sistema sin administradores habilitados. |  -  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

