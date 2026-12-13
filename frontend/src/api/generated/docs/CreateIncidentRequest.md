
# CreateIncidentRequest

Datos necesarios para comunicar una incidencia detectada durante un preventivo.

## Properties

Name | Type
------------ | -------------
`description` | string
`severity` | string

## Example

```typescript
import type { CreateIncidentRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "description": El compresor presenta una fuga de aceite en la conexión de salida.,
  "severity": HIGH,
} satisfies CreateIncidentRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as CreateIncidentRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


