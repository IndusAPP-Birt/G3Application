
# UpdateAssetCodeRequest

Datos necesarios para corregir el código patrimonial de una máquina.

## Properties

Name | Type
------------ | -------------
`assetCode` | string

## Example

```typescript
import type { UpdateAssetCodeRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "assetCode": MAQ-0001-A,
} satisfies UpdateAssetCodeRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as UpdateAssetCodeRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


