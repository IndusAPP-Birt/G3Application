
# RejectIncidentResolutionRequest

Motivo por el que el inspector responsable rechaza la resolución.

## Properties

Name | Type
------------ | -------------
`reason` | string

## Example

```typescript
import type { RejectIncidentResolutionRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "reason": La válvula sigue perdiendo presión tras la reparación.,
} satisfies RejectIncidentResolutionRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as RejectIncidentResolutionRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


