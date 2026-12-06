package eus.birtlh.g3.preventive.mapper;

import eus.birtlh.g3.preventive.Preventive;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.user.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Convierte entidades {@link Preventive} persistidas en sus DTOs públicos de respuesta.
 *
 * <p>La asignación de origen se transforma mediante {@link PreventivePlanAssignmentMapper}.
 * Cuando todavía no se ha realizado una asignación, la respuesta conserva como {@code null} al
 * administrador que la realiza y al inspector responsable.</p>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PreventiveMapper {

    /**
     * Transforma un preventivo persistido en su representación pública.
     *
     * @param preventive preventivo que se desea exponer
     * @return DTO público correspondiente al preventivo
     * @throws IllegalArgumentException si el preventivo es {@code null}, no está persistido o no
     *                                  tiene una asignación de origen válida
     */
    public static PreventiveResponse toResponse(Preventive preventive) {
        if (preventive == null) {
            throw new IllegalArgumentException("El preventivo es obligatorio.");
        }

        if (preventive.getId() == null) {
            throw new IllegalArgumentException("El preventivo debe estar persistido.");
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
