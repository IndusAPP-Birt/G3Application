package eus.birtlh.g3.machine;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.common.dto.PageResponse;
import eus.birtlh.g3.machine.dto.CreateMachineRequest;
import eus.birtlh.g3.machine.dto.UpdateAssetCodeRequest;
import eus.birtlh.g3.machine.dto.UpdateMachineRequest;
import eus.birtlh.g3.machine.dto.MachineResponse;
import eus.birtlh.g3.machine.exception.AssetCodeAlreadyInUseException;
import eus.birtlh.g3.machine.exception.MachineNotFoundException;
import eus.birtlh.g3.machine.exception.SerialNumberAlreadyInUseException;
import eus.birtlh.g3.machine.mapper.MachineMapper;
import eus.birtlh.g3.machine.mapper.MachineStatusMapper;
import eus.birtlh.g3.machine.repository.MachineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Servicio para consultar, registrar y actualizar máquinas industriales.
 */
@Service
@RequiredArgsConstructor
public class MachineService {

    private final MachineRepository machineRepository;

    /**
     * Obtiene el catálogo de estados operativos de las máquinas.
     *
     * @return lista de estados disponibles con su código y descripción
     */
    @Transactional(readOnly = true)
    public List<CatalogOptionResponse> getAllStatuses() {
        return Arrays.stream(MachineStatus.values())
                .map(MachineStatusMapper::toResponse)
                .toList();
    }

    /**
     * Obtiene una página de máquinas registradas por orden ascendente de ID.
     *
     * @param page número de página. La primera página es la 0.
     * @param size número de máquinas por página
     * @return página de máquinas registradas, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<MachineResponse> getAllMachines(int page, int size) {
        Page<Machine> machines = machineRepository.findAll(
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                machines.getContent()
                        .stream()
                        .map(MachineMapper::toResponse)
                        .toList(),
                machines.getNumber(),
                machines.getSize(),
                machines.getTotalElements(),
                machines.getTotalPages()
        );
    }

    /**
     * Obtiene una máquina por su ID.
     *
     * @param id ID de la máquina solicitada
     * @return datos de la máquina encontrada
     * @throws MachineNotFoundException si no existe una máquina con el ID indicado
     */
    @Transactional(readOnly = true)
    public MachineResponse getMachineById(Long id) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new MachineNotFoundException(
                        "No existe una máquina con el ID " + id + "."
                ));

        return MachineMapper.toResponse(machine);
    }

    /**
     * Busca máquinas cuyo código patrimonial contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas.
     *
     * @param page      número de página. La primera página es la 0.
     * @param size      número de máquinas por página
     * @param assetCode texto de búsqueda del código patrimonial
     * @return página de máquinas coincidentes por orden ascendente de ID, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<MachineResponse> getMachinesByAssetCode(
            int page,
            int size,
            String assetCode
    ) {
        Page<Machine> machines = machineRepository.findByAssetCodeContainingIgnoreCase(
                assetCode,
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                machines.getContent()
                        .stream()
                        .map(MachineMapper::toResponse)
                        .toList(),
                machines.getNumber(),
                machines.getSize(),
                machines.getTotalElements(),
                machines.getTotalPages()
        );
    }

    /**
     * Busca máquinas cuyo número de serie contiene el texto indicado, sin distinguir entre mayúsculas y minúsculas.
     *
     * @param page         número de página. La primera página es la 0.
     * @param size         número de máquinas por página
     * @param serialNumber texto de búsqueda del número de serie
     * @return página de máquinas coincidentes por orden ascendente de ID, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<MachineResponse> getMachinesBySerialNumber(
            int page,
            int size,
            String serialNumber
    ) {
        Page<Machine> machines = machineRepository.findBySerialNumberContainingIgnoreCase(
                serialNumber,
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                machines.getContent()
                        .stream()
                        .map(MachineMapper::toResponse)
                        .toList(),
                machines.getNumber(),
                machines.getSize(),
                machines.getTotalElements(),
                machines.getTotalPages()
        );
    }

    /**
     * Obtiene una página de máquinas según su estado operativo.
     *
     * @param page   número de página. La primera página es la 0.
     * @param size   número de máquinas por página
     * @param status estado operativo con el que filtrar las máquinas
     * @return página de máquinas con el estado indicado por orden ascendente de ID, que puede estar vacía
     */
    @Transactional(readOnly = true)
    public PageResponse<MachineResponse> getMachinesByStatus(
            int page,
            int size,
            MachineStatus status
    ) {
        Page<Machine> machines = machineRepository.findByStatus(
                status,
                PageRequest.of(page, size, Sort.by("id").ascending())
        );

        return new PageResponse<>(
                machines.getContent()
                        .stream()
                        .map(MachineMapper::toResponse)
                        .toList(),
                machines.getNumber(),
                machines.getSize(),
                machines.getTotalElements(),
                machines.getTotalPages()
        );
    }

    /**
     * Registra una máquina industrial en estado inicial {@link MachineStatus#ACTIVE}.
     *
     * @param request código patrimonial, nombre, fecha de puesta en servicio y datos opcionales de la máquina
     * @return datos de la máquina creada
     * @throws AssetCodeAlreadyInUseException si el código patrimonial ya está en uso
     * @throws SerialNumberAlreadyInUseException si el número de serie ya está en uso
     */
    @Transactional
    public MachineResponse createMachine(CreateMachineRequest request) {
        if (machineRepository.existsByAssetCode(request.assetCode())) {
            throw new AssetCodeAlreadyInUseException(
                    "El código patrimonial " + request.assetCode() + " ya está en uso."
            );
        }

        if (
                request.serialNumber() != null &&
                machineRepository.existsBySerialNumber(request.serialNumber())
        ) {
            throw new SerialNumberAlreadyInUseException(
                    "El número de serie " + request.serialNumber() + " ya está en uso."
            );
        }

        Machine machine = machineRepository.save(
                new Machine(
                        request.assetCode(),
                        request.name(),
                        request.manufacturer(),
                        request.model(),
                        request.serialNumber(),
                        request.location(),
                        request.commissionedAt()
                )
        );

        return MachineMapper.toResponse(machine);
    }

    /**
     * Actualiza los datos y el estado operativo de una máquina.
     *
     * <p>Se conservan el código patrimonial y la fecha de puesta en servicio. Los campos opcionales
     * omitidos quedan sin valor.</p>
     *
     * @param id      ID de la máquina que se actualiza
     * @param request nombre, fabricante, modelo, número de serie, ubicación y estado operativo
     * @return datos de la máquina tras aplicar la actualización
     * @throws MachineNotFoundException si no existe una máquina con el ID indicado
     * @throws SerialNumberAlreadyInUseException si el número de serie pertenece a otra máquina
     */
    @Transactional
    public MachineResponse updateMachine(Long id, UpdateMachineRequest request) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new MachineNotFoundException(
                        "No existe una máquina con el ID " + id + "."
                ));

        if (
                request.serialNumber() != null &&
                        machineRepository.existsBySerialNumberAndIdNot(request.serialNumber(), id)
        ) {
            throw new SerialNumberAlreadyInUseException(
                    "El número de serie " + request.serialNumber() + " ya está en uso."
            );
        }

        machine.changeName(request.name());
        machine.changeManufacturer(request.manufacturer());
        machine.changeModel(request.model());
        machine.changeSerialNumber(request.serialNumber());
        machine.changeLocation(request.location());
        machine.changeStatus(request.status());

        machineRepository.flush();

        return MachineMapper.toResponse(machine);
    }

    /**
     * Corrige el código patrimonial de una máquina registrada.
     *
     * @param id      ID de la máquina cuyo código patrimonial se corrige
     * @param request nuevo código patrimonial de la máquina
     * @return datos de la máquina con el código patrimonial actualizado
     * @throws MachineNotFoundException si no existe una máquina con el ID indicado
     * @throws AssetCodeAlreadyInUseException si el código patrimonial pertenece a otra máquina
     */
    @Transactional
    public MachineResponse updateMachineAssetCode(
            Long id,
            UpdateAssetCodeRequest request
    ) {
        Machine machine = machineRepository.findById(id)
                .orElseThrow(() -> new MachineNotFoundException(
                        "No existe una máquina con el ID " + id + "."
                ));

        if (machineRepository.existsByAssetCodeAndIdNot(request.assetCode(), id)) {
            throw new AssetCodeAlreadyInUseException(
                    "El código patrimonial " + request.assetCode() + " ya está en uso."
            );
        }

        machine.changeAssetCode(request.assetCode());

        machineRepository.flush();

        return MachineMapper.toResponse(machine);
    }
}
