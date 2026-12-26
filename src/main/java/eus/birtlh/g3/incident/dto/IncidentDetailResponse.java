package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.user.dto.UserResponse;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * Detalle de una incidencia con sus actuaciones de trabajo y rechazos de resolución.
 *
 * <p>Las entradas {@code REJ} se conservan en {@code incidentActions} aunque una nueva
 * resolución limpie el motivo y la fecha del rechazo vigente.</p>
 *
 * @param id                       ID de la incidencia
 * @param incidentCode             código funcional único e inmutable de la incidencia
 * @param preventive               preventivo en el que se detectó la incidencia
 * @param description              descripción del problema detectado
 * @param severity                 nivel de gravedad, con su código y descripción
 * @param status                   estado vigente, con su código y descripción
 * @param reportedByInspector      inspector que comunicó la incidencia
 * @param responsibleInspector     inspector que gestiona la incidencia en ese momento
 * @param assignedTechnician       técnico asignado, nulo antes de la primera asignación
 * @param assignedAt               instante de asignación al técnico vigente, nulo antes de la primera asignación
 * @param startedAt                instante de inicio de la reparación, nulo antes de iniciarla
 * @param resolvedAt               instante de la resolución vigente, nulo antes de resolver y tras un rechazo
 * @param closedAt                 instante en que el inspector responsable cerró la incidencia, nulo hasta entonces
 * @param resolutionRejectedReason motivo del rechazo vigente, nulo cuando no hay un rechazo pendiente
 * @param resolutionRejectedAt     instante del rechazo vigente, nulo cuando no hay un rechazo pendiente
 * @param incidentActions          actuaciones de trabajo y rechazos de resolución en orden cronológico
 * @param createdAt                instante de creación de la incidencia
 * @param updatedAt                instante de la última actualización de la incidencia
 */
public record IncidentDetailResponse(
        long id,
        @Schema(
                description = "Código funcional único e inmutable de la incidencia.",
                example = "INC0004323"
        )
        String incidentCode,
        PreventiveResponse preventive,
        String description,
        CatalogOptionResponse severity,
        CatalogOptionResponse status,
        UserResponse reportedByInspector,
        UserResponse responsibleInspector,
        UserResponse assignedTechnician,
        @Schema(
                description = "Instante en que se asignó la incidencia al técnico vigente."
        )
        Instant assignedAt,
        Instant startedAt,
        @Schema(
                description = "Instante de la resolución vigente. Es nulo antes de resolver y tras un rechazo."
        )
        Instant resolvedAt,
        Instant closedAt,
        @Schema(
                description = "Motivo del rechazo vigente. Es nulo cuando no hay un rechazo pendiente."
        )
        String resolutionRejectedReason,
        @Schema(
                description = "Instante del rechazo vigente. Es nulo cuando no hay un rechazo pendiente."
        )
        Instant resolutionRejectedAt,
        @Schema(
                description = "Historial cronológico de actuaciones de trabajo (ACT) y rechazos de resolución (REJ)."
        )
        List<IncidentActionResponse> incidentActions,
        Instant createdAt,
        Instant updatedAt
) {
}
