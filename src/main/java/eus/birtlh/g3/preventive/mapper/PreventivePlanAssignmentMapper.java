package eus.birtlh.g3.preventive.mapper;

import eus.birtlh.g3.machine.mapper.MachineMapper;
import eus.birtlh.g3.preventive.PreventivePlanAssignment;
import eus.birtlh.g3.preventive.dto.assignment.PreventivePlanAssignmentResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte asignaciones de planes preventivos en respuestas de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PreventivePlanAssignmentMapper {

    /**
     * Construye la respuesta de una asignación con su plan, su máquina y su calendario.
     *
     * @param preventivePlanAssignment asignación de plan preventivo con ID
     * @return datos de la asignación con el plan y la máquina asociados
     * @throws IllegalArgumentException si la asignación, su plan o su máquina son nulos o carecen de ID
     */
    @Contract("null -> fail")
    public static @NonNull PreventivePlanAssignmentResponse toResponse(
            PreventivePlanAssignment preventivePlanAssignment
    ) {
        if (preventivePlanAssignment == null) {
            throw new IllegalArgumentException("La asignación del plan preventivo es obligatoria.");
        }

        if (preventivePlanAssignment.getId() == null) {
            throw new IllegalArgumentException("La asignación del plan preventivo debe tener un ID.");
        }

        return new PreventivePlanAssignmentResponse(
                preventivePlanAssignment.getId(),
                preventivePlanAssignment.getPreventivePlanAssignmentCode(),
                PreventivePlanMapper.toResponse(preventivePlanAssignment.getPreventivePlan()),
                MachineMapper.toResponse(preventivePlanAssignment.getMachine()),
                preventivePlanAssignment.getIntervalDays(),
                preventivePlanAssignment.getNoticeDays(),
                preventivePlanAssignment.getNextDueDate(),
                preventivePlanAssignment.isActive(),
                preventivePlanAssignment.getCreatedAt(),
                preventivePlanAssignment.getUpdatedAt()
        );
    }
}
