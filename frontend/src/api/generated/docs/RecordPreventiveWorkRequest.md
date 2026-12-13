
# RecordPreventiveWorkRequest

Datos para registrar o corregir el trabajo de un preventivo en progreso.

## Properties

Name | Type
------------ | -------------
`workPerformed` | string

## Example

```typescript
import type { RecordPreventiveWorkRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "workPerformed": Se ha sustituido el filtro de aire y comprobado el funcionamiento del motor.,
} satisfies RecordPreventiveWorkRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as RecordPreventiveWorkRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


