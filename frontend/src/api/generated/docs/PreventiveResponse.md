
# PreventiveResponse


## Properties

Name | Type
------------ | -------------
`id` | number
`preventiveCode` | string
`preventivePlanAssignment` | [PreventivePlanAssignmentResponse](PreventivePlanAssignmentResponse.md)
`planName` | string
`planDescription` | string
`assignedByAdministrator` | [UserResponse](UserResponse.md)
`assignedInspector` | [UserResponse](UserResponse.md)
`dueDate` | Date
`status` | string
`workPerformed` | string
`assignedAt` | Date
`startedAt` | Date
`completedAt` | Date
`createdAt` | Date
`updatedAt` | Date

## Example

```typescript
import type { PreventiveResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "id": null,
  "preventiveCode": PRV0000001,
  "preventivePlanAssignment": null,
  "planName": null,
  "planDescription": null,
  "assignedByAdministrator": null,
  "assignedInspector": null,
  "dueDate": null,
  "status": null,
  "workPerformed": null,
  "assignedAt": null,
  "startedAt": null,
  "completedAt": null,
  "createdAt": null,
  "updatedAt": null,
} satisfies PreventiveResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as PreventiveResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


