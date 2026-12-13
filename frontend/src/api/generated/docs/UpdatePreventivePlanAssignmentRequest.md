
# UpdatePreventivePlanAssignmentRequest

Datos necesarios para actualizar el calendario y la activación de una asignación preventiva.

## Properties

Name | Type
------------ | -------------
`intervalDays` | number
`noticeDays` | number
`nextDueDate` | Date
`active` | boolean

## Example

```typescript
import type { UpdatePreventivePlanAssignmentRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "intervalDays": 90,
  "noticeDays": 15,
  "nextDueDate": 2027-01-15,
  "active": true,
} satisfies UpdatePreventivePlanAssignmentRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UpdatePreventivePlanAssignmentRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


