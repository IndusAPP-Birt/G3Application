
# UserResponse


## Properties

Name | Type
------------ | -------------
`id` | number
`userCode` | string
`name` | string
`lastName` | string
`email` | string
`role` | [CatalogOptionResponse](CatalogOptionResponse.md)
`enabled` | boolean
`createdAt` | Date
`updatedAt` | Date

## Example

```typescript
import type { UserResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "id": null,
  "userCode": USR0000001,
  "name": null,
  "lastName": null,
  "email": null,
  "role": null,
  "enabled": null,
  "createdAt": null,
  "updatedAt": null,
} satisfies UserResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UserResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


