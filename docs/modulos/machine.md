<div style="max-width: 860px; margin: 0 auto; padding: 1.5rem;">

# Gestión de máquinas

El módulo gestiona el inventario de máquinas industriales y sus estados operativos.

## Índice

- [Controlador](#controlador)
- [Modelo y servicio](#modelo-y-servicio)
- [DTO](#dto)
- [Repositorio](#repositorio)
- [Mappers](#mappers)
- [Excepciones](#excepciones)

---

## Controlador

### [MachineController.java](../../src/main/java/eus/birtlh/g3/machine/controller/MachineController.java)

Expone las consultas del inventario y las operaciones de alta, actualización y corrección del código patrimonial.

**🧪 Tests.** [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)

- **📌 TODO.** Validar el desplazamiento `(long) page * size` en todos los listados paginados y devolver HTTP 400 si supera `Integer.MAX_VALUE`.


---

## Modelo y servicio

### [Machine.java](../../src/main/java/eus/birtlh/g3/machine/Machine.java)

Persiste la máquina, sus identificadores, datos descriptivos y estado operativo. Conserva la fecha de puesta en servicio tras el alta.

**🧪 Tests**

- [MachineFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/machine/MachineFlowIntegrationTest.java)
- [MachineMapperTest](../../src/test/java/eus/birtlh/g3/machine/MachineMapperTest.java)
- [MachineRepositoryTest](../../src/test/java/eus/birtlh/g3/machine/MachineRepositoryTest.java)
- [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)
- [MachineTest](../../src/test/java/eus/birtlh/g3/machine/MachineTest.java)

- **📌 TODO.** Valorar añadir `@Version` para detectar actualizaciones concurrentes de la misma máquina.

### [MachineStatus.java](../../src/main/java/eus/birtlh/g3/machine/MachineStatus.java)

Define los estados operativos `ACTIVE`, `INACTIVE` y `RETIRED` que utiliza la aplicación.

**🧪 Tests**

- [MachineFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/machine/MachineFlowIntegrationTest.java)
- [MachineMapperTest](../../src/test/java/eus/birtlh/g3/machine/MachineMapperTest.java)
- [MachineRepositoryTest](../../src/test/java/eus/birtlh/g3/machine/MachineRepositoryTest.java)
- [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)
- [MachineTest](../../src/test/java/eus/birtlh/g3/machine/MachineTest.java)
- [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)
- [UpdateMachineRequestTest](../../src/test/java/eus/birtlh/g3/machine/dto/UpdateMachineRequestTest.java)
- [MachineStatusMapperTest](../../src/test/java/eus/birtlh/g3/machine/mapper/MachineStatusMapperTest.java)

### [MachineValidationConstraints.java](../../src/main/java/eus/birtlh/g3/machine/MachineValidationConstraints.java)

Centraliza los límites de longitud compartidos por los DTO y la entidad.

### [MachineService.java](../../src/main/java/eus/birtlh/g3/machine/MachineService.java)

Gestiona las consultas y modificaciones de máquinas y comprueba la unicidad del código patrimonial y del número de serie.

**🧪 Tests.** [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java), [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)

- **📌 TODO.** Extraer la conversión repetida de páginas de máquinas a `PageResponse`.

- **📌 TODO.** Gestionar las colisiones concurrentes de código patrimonial y número de serie en el alta y las actualizaciones para devolver HTTP 409.


---

## DTO

### [CreateMachineRequest.java](../../src/main/java/eus/birtlh/g3/machine/dto/CreateMachineRequest.java)

Normaliza y valida los datos de alta, incluido el código patrimonial y la fecha de puesta en servicio.

**🧪 Tests**

- [MachineFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/machine/MachineFlowIntegrationTest.java)
- [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)
- [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)
- [CreateMachineRequestTest](../../src/test/java/eus/birtlh/g3/machine/dto/CreateMachineRequestTest.java)

### [UpdateMachineRequest.java](../../src/main/java/eus/birtlh/g3/machine/dto/UpdateMachineRequest.java)

Normaliza y valida los datos y el estado operativo que sustituirán los valores actuales de la máquina.

**🧪 Tests**

- [MachineFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/machine/MachineFlowIntegrationTest.java)
- [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)
- [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)
- [UpdateMachineRequestTest](../../src/test/java/eus/birtlh/g3/machine/dto/UpdateMachineRequestTest.java)

### [UpdateAssetCodeRequest.java](../../src/main/java/eus/birtlh/g3/machine/dto/UpdateAssetCodeRequest.java)

Recibe, recorta y convierte a mayúsculas el nuevo código patrimonial antes de validarlo.

**🧪 Tests**

- [MachineFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/machine/MachineFlowIntegrationTest.java)
- [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)
- [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)
- [UpdateAssetCodeRequestTest](../../src/test/java/eus/birtlh/g3/machine/dto/UpdateAssetCodeRequestTest.java)

### [MachineResponse.java](../../src/main/java/eus/birtlh/g3/machine/dto/MachineResponse.java)

Devuelve los datos actuales de una máquina y el código y descripción de su estado. También se incluye en respuestas de otros módulos.

**🧪 Tests**

- [MachineMapperTest](../../src/test/java/eus/birtlh/g3/machine/MachineMapperTest.java)
- [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)
- [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)


---

## Repositorio

### [MachineRepository.java](../../src/main/java/eus/birtlh/g3/machine/repository/MachineRepository.java)

Proporciona búsquedas y comprobaciones de unicidad. También calcula los recuentos de mantenimiento por máquina para el dashboard.

**🧪 Tests**

- [MachineFlowIntegrationTest](../../src/test/java/eus/birtlh/g3/machine/MachineFlowIntegrationTest.java)
- [MachineRepositoryTest](../../src/test/java/eus/birtlh/g3/machine/MachineRepositoryTest.java)
- [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)


---

## Mappers

### [MachineMapper.java](../../src/main/java/eus/birtlh/g3/machine/mapper/MachineMapper.java)

Convierte una máquina persistida en su respuesta de API y delega la conversión del estado.

**🧪 Tests.** [MachineMapperTest](../../src/test/java/eus/birtlh/g3/machine/MachineMapperTest.java), [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java)

### [MachineStatusMapper.java](../../src/main/java/eus/birtlh/g3/machine/mapper/MachineStatusMapper.java)

Convierte cada estado operativo en su código y descripción de catálogo.

**🧪 Tests.** [MachineStatusMapperTest](../../src/test/java/eus/birtlh/g3/machine/mapper/MachineStatusMapperTest.java)


---

## Excepciones

### [AssetCodeAlreadyInUseException.java](../../src/main/java/eus/birtlh/g3/machine/exception/AssetCodeAlreadyInUseException.java)

Identifica un código patrimonial ya asignado a otra máquina. La API devuelve `409`.

**🧪 Tests.** [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java), [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)

### [SerialNumberAlreadyInUseException.java](../../src/main/java/eus/birtlh/g3/machine/exception/SerialNumberAlreadyInUseException.java)

Identifica un número de serie ya asignado a otra máquina. La API devuelve `409`.

**🧪 Tests.** [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java), [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)

### [MachineNotFoundException.java](../../src/main/java/eus/birtlh/g3/machine/exception/MachineNotFoundException.java)

Indica que no se encuentra una máquina necesaria para la operación. La API devuelve `404`.

**🧪 Tests.** [MachineServiceTest](../../src/test/java/eus/birtlh/g3/machine/MachineServiceTest.java), [MachineControllerTest](../../src/test/java/eus/birtlh/g3/machine/controller/MachineControllerTest.java)

### [MachineNotActiveException.java](../../src/main/java/eus/birtlh/g3/machine/exception/MachineNotActiveException.java)

Rechaza la creación o activación de una asignación preventiva si la máquina no está activa. La API devuelve `409`.

</div>
