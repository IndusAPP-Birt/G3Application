
# PreventivePlanAssignmentResponse


## Properties

Name | Type
------------ | -------------
`id` | number
`preventivePlanAssignmentCode` | string
`preventivePlan` | [PreventivePlanResponse](PreventivePlanResponse.md)
`machine` | [MachineResponse](MachineResponse.md)
`intervalDays` | number
`noticeDays` | number
`nextDueDate` | Date
`active` | boolean
`createdAt` | Date
`updatedAt` | Date

## Example

```typescript
import type { PreventivePlanAssignmentResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "id": null,
  "preventivePlanAssignmentCode": PPA0000001,
  "preventivePlan": null,
  "machine": null,
  "intervalDays": null,
  "noticeDays": null,
  "nextDueDate": null,
  "active": null,
  "createdAt": null,
  "updatedAt": null,
} satisfies PreventivePlanAssignmentResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as PreventivePlanAssignmentResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


