# AutenticacinApi

All URIs are relative to *http://localhost:8080*

| Method | HTTP request | Description |
|------------- | ------------- | -------------|
| [**login**](AutenticacinApi.md#loginoperation) | **POST** /api/auth/login | Inicia sesión |



## login

> ApiSuccessResponseAuthResponse login(loginRequest)

Inicia sesión

Permite obtener un token de acceso con el correo electrónico y la contraseña. El bloqueo temporal por intentos fallidos se aplica a la combinación de correo electrónico y dirección IP del cliente. 

### Example

```ts
import {
  Configuration,
  AutenticacinApi,
} from '';
import type { LoginOperationRequest } from '';

async function example() {
  console.log("🚀 Testing  SDK...");
  const api = new AutenticacinApi();

  const body = {
    // LoginRequest
    loginRequest: ...,
  } satisfies LoginOperationRequest;

  try {
    const data = await api.login(body);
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
| **loginRequest** | [LoginRequest](LoginRequest.md) |  | |

### Return type

[**ApiSuccessResponseAuthResponse**](ApiSuccessResponseAuthResponse.md)

### Authorization

No authorization required

### HTTP request headers

- **Content-Type**: `application/json`
- **Accept**: `application/json`


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Devuelve el token de acceso, su tipo y su validez en segundos. |  -  |
| **400** | El cuerpo de la solicitud contiene datos inválidos. |  -  |
| **401** | Credenciales no válidas. |  -  |
| **429** | El inicio de sesión está bloqueado temporalmente para la combinación de correo electrónico y dirección IP. |  * Retry-After - Segundos restantes hasta poder reintentar el inicio de sesión. <br>  |

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)

