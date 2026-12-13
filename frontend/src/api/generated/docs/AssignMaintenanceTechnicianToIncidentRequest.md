
# AssignMaintenanceTechnicianToIncidentRequest

Datos para asignar o reasignar una incidencia a un técnico de mantenimiento habilitado.

## Properties

Name | Type
------------ | -------------
`maintenanceTechnicianId` | number

## Example

```typescript
import type { AssignMaintenanceTechnicianToIncidentRequest } from ''

// TODO: Update the object below with actual values
const example = {
  "maintenanceTechnicianId": 10,
} satisfies AssignMaintenanceTechnicianToIncidentRequest

console.log(example)

// Convert the instance to a JSON string
const exampleJSON: string = JSON.stringify(example)
console.log(exampleJSON)

// Parse the JSON string back to an object
const exampleParsed = JSON.parse(exampleJSON) as AssignMaintenanceTechnicianToIncidentRequest
console.log(exampleParsed)
```

[[Back to top]](#) [[Back to API list]](../README.md#api-endpoints) [[Back to Model list]](../README.md#models) [[Back to README]](../README.md)


