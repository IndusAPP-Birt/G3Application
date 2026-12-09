package eus.birtlh.g3.preventive.dto.execution;

import eus.birtlh.g3.preventive.PreventiveStatus;
import eus.birtlh.g3.preventive.dto.assignment.PreventivePlanAssignmentResponse;
import eus.birtlh.g3.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Datos de un preventivo, incluido el nombre y la descripción que tenía su plan al generarlo.
 *
 * @param id                       ID del preventivo
 * @param preventiveCode           código funcional único e inmutable de la ejecución preventiva
 * @param preventivePlanAssignment asignación de plantilla y máquina que origina la ejecución
 * @param planName                 nombre histórico de la plantilla en el momento de generar el preventivo
 * @param planDescription          descripción histórica de la plantilla en el momento de generar el
 *                                 preventivo
 * @param assignedByAdministrator  administrador que realizó la asignación vigente; puede ser {@code null}
 * @param assignedInspector        inspector responsable; puede ser {@code null}
 * @param dueDate                  fecha prevista para realizar el preventivo
 * @param status                   estado actual de la ejecución
 * @param workPerformed            trabajo realizado; puede ser {@code null} antes de registrarlo
 * @param assignedAt               instante en que se asignó al inspector vigente; puede ser {@code null}
 * @param startedAt                fecha de inicio de la ejecución; puede ser {@code null}
 * @param completedAt              fecha de finalización de la ejecución; puede ser {@code null}
 * @param createdAt                fecha de creación del preventivo
 * @param updatedAt                fecha de última actualización del preventivo
 */
public record PreventiveResponse(
        long id,
        @Schema(
                description = "Código funcional único e inmutable generado para la ejecución preventiva.",
                example = "PRV0000001"
        )
        String preventiveCode,
        PreventivePlanAssignmentResponse preventivePlanAssignment,
        String planName,
        String planDescription,
        @Schema(description = "Administrador que realizó la asignación vigente. Es nulo antes de la primera asignación.")
        UserResponse assignedByAdministrator,
        @Schema(description = "Inspector asignado actualmente. Es nulo antes de la primera asignación.")
        UserResponse assignedInspector,
        @Schema(description = "Fecha de vencimiento para la que se generó este preventivo.")
        LocalDate dueDate,
        PreventiveStatus status,
        String workPerformed,
        @Schema(description = "Instante de la asignación inicial o de la última reasignación efectiva.")
        Instant assignedAt,
        Instant startedAt,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
