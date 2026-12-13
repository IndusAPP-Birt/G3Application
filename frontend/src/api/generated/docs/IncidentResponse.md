
# IncidentResponse


## Properties

Name | Type
------------ | -------------
`id` | number
`incidentCode` | string
`preventive` | [PreventiveResponse](PreventiveResponse.md)
`description` | string
`severity` | [CatalogOptionResponse](CatalogOptionResponse.md)
`status` | [CatalogOptionResponse](CatalogOptionResponse.md)
`reportedByInspector` | [UserResponse](UserResponse.md)
`responsibleInspector` | [UserResponse](UserResponse.md)
`assignedTechnician` | [UserResponse](UserResponse.md)
`assignedAt` | Date
`startedAt` | Date
`resolvedAt` | Date
`resolutionRejectedReason` | string
`resolutionRejectedAt` | Date
`closedAt` | Date
`createdAt` | Date
`updatedAt` | Date

## Example

```typescript
import type { IncidentResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "id": null,
  "incidentCode": INC0004323,
  "preventive": null,
  "description": null,
  "severity": null,
  "status": null,
  "reportedByInspector": null,
  "responsibleInspector": null,
  "assignedTechnician": null,
  "assignedAt": null,
  "startedAt": null,
  "resolvedAt": null,
  "resolutionRejectedReason": null,
  "resolutionRejectedAt": null,
  "closedAt": null,
  "createdAt": null,
  "updatedAt": null,
} satisfies IncidentResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as IncidentResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


