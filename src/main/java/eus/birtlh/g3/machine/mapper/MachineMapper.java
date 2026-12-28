package eus.birtlh.g3.machine.mapper;

import eus.birtlh.g3.machine.Machine;
import eus.birtlh.g3.machine.dto.MachineResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte máquinas en respuestas de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MachineMapper {

    /**
     * Construye la respuesta de la máquina.
     *
     * @param machine máquina con ID y estado operativo
     * @return datos de la máquina con el código y la descripción de su estado operativo
     * @throws IllegalArgumentException si la máquina es nula, carece de ID o carece de estado operativo
     */
    @Contract("null -> fail")
    public static @NonNull MachineResponse toResponse(Machine machine) {
        if (machine == null) {
            throw new IllegalArgumentException("La máquina es obligatoria.");
        }

        if (machine.getId() == null) {
            throw new IllegalArgumentException("La máquina debe tener un ID.");
        }

        return new MachineResponse(
                machine.getId(),
                machine.getAssetCode(),
                machine.getName(),
                machine.getManufacturer(),
                machine.getModel(),
                machine.getSerialNumber(),
                machine.getLocation(),
                machine.getCommissionedAt(),
                MachineStatusMapper.toResponse(machine.getStatus()),
                machine.getCreatedAt(),
                machine.getUpdatedAt()
        );
    }
}
