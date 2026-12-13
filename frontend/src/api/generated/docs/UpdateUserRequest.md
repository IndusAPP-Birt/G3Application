
# UpdateUserRequest

Datos necesarios para actualizar un usuario.

## Properties

Name | Type
------------ | -------------
`name` | string
`lastName` | string
`email` | string
`role` | string
`enabled` | boolean

## Example

```typescript
import type { UpdateUserRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "name": Ane,
  "lastName": García,
  "email": ane.garcia@example.com,
  "role": ROLE_INSPECTOR,
  "enabled": true,
} satisfies UpdateUserRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UpdateUserRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


