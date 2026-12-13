
# MachineResponse


## Properties

Name | Type
------------ | -------------
`id` | number
`assetCode` | string
`name` | string
`manufacturer` | string
`model` | string
`serialNumber` | string
`location` | string
`commissionedAt` | Date
`status` | [CatalogOptionResponse](CatalogOptionResponse.md)
`createdAt` | Date
`updatedAt` | Date

## Example

```typescript
import type { MachineResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "id": null,
  "assetCode": MAQ-0001,
  "name": null,
  "manufacturer": null,
  "model": null,
  "serialNumber": null,
  "location": null,
  "commissionedAt": null,
  "status": null,
  "createdAt": null,
  "updatedAt": null,
} satisfies MachineResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as MachineResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


