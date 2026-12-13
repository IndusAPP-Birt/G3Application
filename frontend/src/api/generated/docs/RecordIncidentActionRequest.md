
# RecordIncidentActionRequest

Datos para registrar el trabajo del técnico asignado en una incidencia en progreso.

## Properties

Name | Type
------------ | -------------
`workPerformed` | string

## Example

```typescript
import type { RecordIncidentActionRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "workPerformed": Se ha sustituido el sensor de temperatura y comprobado su lectura.,
} satisfies RecordIncidentActionRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as RecordIncidentActionRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


