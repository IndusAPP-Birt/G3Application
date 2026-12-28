package eus.birtlh.g3.preventive.mapper;

import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.user.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte preventivos en respuestas de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PreventiveMapper {

    /**
     * Construye la respuesta de un preventivo con su asignación de origen y su inspector vigente.
     *
     * @param preventive preventivo con ID y asignación de origen
     * @return datos del preventivo, su asignación de origen y sus usuarios asignados, si existen
     * @throws IllegalArgumentException si el preventivo o su asignación de origen son nulos o carecen de ID
     */
    @Contract("null -> fail")
    public static @NonNull PreventiveResponse toResponse(Preventive preventive) {
        if (preventive == null) {
            throw new IllegalArgumentException("El preventivo es obligatorio.");
        }

        if (preventive.getId() == null) {
            throw new IllegalArgumentException("El preventivo debe tener un ID.");
        }

        return new PreventiveResponse(
                preventive.getId(),
                preventive.getPreventiveCode(),
                PreventivePlanAssignmentMapper.toResponse(preventive.getPreventivePlanAssignment()),
                preventive.getPlanName(),
                preventive.getPlanDescription(),
                preventive.getAssignedByAdministrator() == null
                        ? null : UserMapper.toResponse(preventive.getAssignedByAdministrator()),
                preventive.getAssignedInspector() == null
                        ? null : UserMapper.toResponse(preventive.getAssignedInspector()),
                preventive.getDueDate(),
                preventive.getStatus(),
                preventive.getWorkPerformed(),
                preventive.getAssignedAt(),
                preventive.getStartedAt(),
                preventive.getCompletedAt(),
                preventive.getCreatedAt(),
                preventive.getUpdatedAt()
        );
    }
}
