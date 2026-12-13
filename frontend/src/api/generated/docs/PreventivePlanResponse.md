
# PreventivePlanResponse


## Properties

Name | Type
------------ | -------------
`id` | number
`preventivePlanCode` | string
`name` | string
`description` | string
`active` | boolean
`createdAt` | Date
`updatedAt` | Date

## Example

```typescript
import type { PreventivePlanResponse } from ''

// TODO: Update the object below with actual values
const example = {
  "id": null,
  "preventivePlanCode": PLN0000001,
  "name": null,
  "description": null,
  "active": null,
  "createdAt": null,
  "updatedAt": null,
} satisfies PreventivePlanResponse

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as PreventivePlanResponse
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


