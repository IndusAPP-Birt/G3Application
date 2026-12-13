
# UpdateMachineRequest

Datos para actualizar una máquina y su estado operativo. Los campos opcionales omitidos quedan sin valor.

## Properties

Name | Type
------------ | -------------
`name` | string
`manufacturer` | string
`model` | string
`serialNumber` | string
`location` | string
`status` | string

## Example

```typescript
import type { UpdateMachineRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "name": Torno CNC 1,
  "manufacturer": Fagor Automation,
  "model": Modelo-001,
  "serialNumber": SN-MAQ-0101,
  "location": Planta 1 - Nave 1,
  "status": ACTIVE,
} satisfies UpdateMachineRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UpdateMachineRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


