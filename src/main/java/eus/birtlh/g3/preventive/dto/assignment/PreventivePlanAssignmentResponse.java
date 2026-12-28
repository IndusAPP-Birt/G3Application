package eus.birtlh.g3.preventive.dto.assignment;

import eus.birtlh.g3.machine.dto.MachineResponse;
import eus.birtlh.g3.preventive.dto.plan.PreventivePlanResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Datos de la asignación de un plan preventivo a una máquina y de su calendario.
 *
 * @param id                           ID de la asignación
 * @param preventivePlanAssignmentCode código funcional único e inmutable de la asignación
 * @param preventivePlan               plantilla preventiva asignada
 * @param machine                      máquina a la que se aplica la plantilla
 * @param intervalDays                 número de días entre vencimientos consecutivos
 * @param noticeDays                   días de antelación con respecto al vencimiento
 *                                     a partir de los que puede generarse el preventivo
 * @param nextDueDate                  próximo vencimiento previsto
 * @param active                       indica si la asignación está activa. Para generar preventivos, el plan
 *                                     también debe estar activo y la máquina debe estar en estado {@code ACTIVE}
 * @param createdAt                    fecha de creación de la asignación
 * @param updatedAt                    fecha de última actualización de la asignación
 */
public record PreventivePlanAssignmentResponse(
        long id,

        @Schema(
                description = "Código funcional único e inmutable de la asignación, generado durante el alta.",
                example = "PPA0000001"
        )
        String preventivePlanAssignmentCode,

        PreventivePlanResponse preventivePlan,
        MachineResponse machine,
        int intervalDays,
        int noticeDays,

        @Schema(
                description = "Fecha del próximo vencimiento previsto, en formato ISO-8601. "
                        + "Los días de aviso pueden adelantar la generación del preventivo."
        )
        LocalDate nextDueDate,

        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
