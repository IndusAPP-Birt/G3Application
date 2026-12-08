package eus.birtlh.g3.incident.dto;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.preventive.dto.execution.PreventiveResponse;
import eus.birtlh.g3.user.dto.UserResponse;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * Datos completos de una incidencia persistida, incluidos su historial de actuaciones de trabajo.
 *
 * @param id identificador único de la incidencia
 * @param incidentCode código de negocio único e inmutable de la incidencia
 * @param preventive preventivo en el que se detectó la incidencia
 * @param description descripción del problema detectado
 * @param severity nivel de gravedad como opción de catálogo
 * @param status estado actual de la incidencia como opción de catálogo
 * @param reportedByInspector inspector que comunicó la incidencia
 * @param responsibleInspector inspector responsable de gestionar la incidencia
 * @param assignedTechnician técnico responsable vigente; puede ser {@code null} mientras no se asigne
 * @param assignedAt instante de la asignación inicial o de la última reasignación efectiva; puede ser {@code null}
 * @param startedAt fecha de inicio de la reparación; puede ser {@code null}
 * @param resolvedAt fecha de resolución comunicada por el técnico; puede ser {@code null}
 * @param closedAt fecha de cierre definitivo; puede ser {@code null}
 * @param incidentActions actuaciones registradas durante la reparación; puede estar vacía
 * @param createdAt fecha de creación de la incidencia
 * @param updatedAt fecha de última actualización de la incidencia
 */
public record IncidentDetailResponse(
        long id,
        String incidentCode,
        PreventiveResponse preventive,
        String description,
        CatalogOptionResponse severity,
        CatalogOptionResponse status,
        UserResponse reportedByInspector,
        UserResponse responsibleInspector,
        UserResponse assignedTechnician,
        @Schema(description = "Instante en que se asignó la incidencia al técnico vigente.")
        Instant assignedAt,
        Instant startedAt,
        Instant resolvedAt,
        Instant closedAt,
        List<IncidentActionResponse> incidentActions,
        Instant createdAt,
        Instant updatedAt
) {
}
