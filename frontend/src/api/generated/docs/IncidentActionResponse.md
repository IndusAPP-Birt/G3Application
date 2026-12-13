
# IncidentActionResponse


## Properties

Name | Type
------------ | -------------
`id` | number
`incidentActionCode` | string
`incidentId` | number
`workPerformed` | string
`performedByTechnician` | [UserResponse](UserResponse.md)
`createdAt` | Date

## Example

```typescript
import type { IncidentActionResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "id": null,
  "incidentActionCode": ACT0000001,
  "incidentId": null,
  "workPerformed": null,
  "performedByTechnician": null,
  "createdAt": null,
} satisfies IncidentActionResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as IncidentActionResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


