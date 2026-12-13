
# CreateMachineRequest

Datos necesarios para registrar una máquina industrial.

## Properties

Name | Type
------------ | -------------
`assetCode` | string
`name` | string
`manufacturer` | string
`model` | string
`serialNumber` | string
`location` | string
`commissionedAt` | Date

## Example

```typescript
import type { CreateMachineRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "assetCode": MAQ-0101,
  "name": Torno CNC 1,
  "manufacturer": Fagor Automation,
  "model": Modelo-001,
  "serialNumber": SN-MAQ-0101,
  "location": Planta 1 - Nave 1,
  "commissionedAt": 2025-01-15,
} satisfies CreateMachineRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as CreateMachineRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


