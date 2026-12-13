
# UpdatePreventivePlanRequest

Datos para actualizar el nombre, la descripción y la activación del plan.

## Properties

Name | Type
------------ | -------------
`name` | string
`description` | string
`active` | boolean

## Example

```typescript
import type { UpdatePreventivePlanRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "name": Revisión trimestral de compresores,
  "description": Revisar presión, limpiar filtros y comprobar posibles fugas.,
  "active": true,
} satisfies UpdatePreventivePlanRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UpdatePreventivePlanRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


