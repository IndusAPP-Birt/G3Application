package eus.birtlh.g3.machine.mapper;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.machine.MachineStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte estados operativos de máquinas en opciones de catálogo.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MachineStatusMapper {

    /**
     * Devuelve el código y la descripción del estado operativo.
     *
     * @param status estado operativo que se desea exponer
     * @return opción de catálogo correspondiente al estado operativo
     * @throws IllegalArgumentException si el estado operativo es nulo
     */
    @Contract("null -> fail; !null -> new")
    public static @NonNull CatalogOptionResponse toResponse(MachineStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("El estado operativo es obligatorio.");
        }

        String description = switch (status) {
            case ACTIVE -> "Activa";
            case INACTIVE -> "Inactiva";
            case RETIRED -> "Retirada";
        };

        return new CatalogOptionResponse(status.name(), description);
    }
}
