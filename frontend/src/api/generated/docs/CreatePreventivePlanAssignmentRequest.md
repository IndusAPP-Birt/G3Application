
# CreatePreventivePlanAssignmentRequest

Datos para crear una asignación activa de un plan a una máquina. El plan debe estar activo y la máquina en estado ACTIVE.

## Properties

Name | Type
------------ | -------------
`preventivePlanId` | number
`machineId` | number
`intervalDays` | number
`noticeDays` | number
`nextDueDate` | Date

## Example

```typescript
import type { CreatePreventivePlanAssignmentRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "preventivePlanId": 1,
  "machineId": 1,
  "intervalDays": 90,
  "noticeDays": 15,
  "nextDueDate": 2027-01-15,
} satisfies CreatePreventivePlanAssignmentRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as CreatePreventivePlanAssignmentRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


