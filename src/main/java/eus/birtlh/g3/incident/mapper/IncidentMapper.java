package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.IncidentAction;
import eus.birtlh.g3.incident.dto.IncidentDetailResponse;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import eus.birtlh.g3.preventive.mapper.PreventiveMapper;
import eus.birtlh.g3.user.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Convierte entidades {@link Incident} persistidas en sus DTOs públicos de respuesta.
 *
 * <p>Expone el código de negocio, el preventivo, los usuarios relacionados y los valores de
 * catálogo mediante sus mappers correspondientes. Cuando no existe técnico asignado, la respuesta
 * conserva ese valor como {@code null}. El detalle incorpora además el histórico de actuaciones
 * de trabajo.</p>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IncidentMapper {

    /**
     * Transforma una incidencia persistida en su representación pública.
     *
     * @param incident incidencia que se desea exponer
     * @return DTO público correspondiente a la incidencia, incluido su código de negocio
     * @throws IllegalArgumentException si la incidencia es {@code null} o no está persistida
     */
    public static IncidentResponse toResponse(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("La incidencia es obligatoria.");
        }

        if (incident.getId() == null) {
            throw new IllegalArgumentException("La incidencia debe estar persistida.");
        }

        return new IncidentResponse(
                incident.getId(),
                incident.getIncidentCode(),
                PreventiveMapper.toResponse(incident.getPreventive()),
                incident.getDescription(),
                IncidentSeverityMapper.toResponse(incident.getSeverity()),
                IncidentStatusMapper.toResponse(incident.getStatus()),
                UserMapper.toResponse(incident.getReportedByInspector()),
                UserMapper.toResponse(incident.getResponsibleInspector()),
                incident.getAssignedTechnician() == null
                ? null : UserMapper.toResponse(incident.getAssignedTechnician()),
                incident.getAssignedAt(),
                incident.getStartedAt(),
                incident.getResolvedAt(),
                incident.getClosedAt(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()

        );
    }

    /**
     * Transforma una incidencia y sus actuaciones en su representación pública de detalle.
     *
     * <p>Conserva los datos ordinarios de la incidencia y añade las actuaciones en el orden
     * recibido, que debe ser cronológico.</p>
     *
     * @param incident incidencia que se desea exponer
     * @param incidentActions actuaciones de trabajo asociadas a la incidencia
     * @return DTO público de detalle con el historial de actuaciones
     * @throws IllegalArgumentException si la incidencia o su lista de actuaciones es
     *                                  {@code null}, o si la incidencia no está persistida
     */
    public static IncidentDetailResponse toDetailResponse(
            Incident incident,
            List<IncidentAction> incidentActions
    ) {
        if (incidentActions == null) {
            throw new IllegalArgumentException("Las actuaciones de la incidencia son obligatorias.");
        }

        IncidentResponse incidentResponse = toResponse(incident);

        return new IncidentDetailResponse(
                incidentResponse.id(),
                incidentResponse.incidentCode(),
                incidentResponse.preventive(),
                incidentResponse.description(),
                incidentResponse.severity(),
                incidentResponse.status(),
                incidentResponse.reportedByInspector(),
                incidentResponse.responsibleInspector(),
                incidentResponse.assignedTechnician(),
                incidentResponse.assignedAt(),
                incidentResponse.startedAt(),
                incidentResponse.resolvedAt(),
                incidentResponse.closedAt(),
                incidentActions.stream()
                        .map(IncidentActionMapper::toResponse)
                        .toList(),
                incidentResponse.createdAt(),
                incidentResponse.updatedAt()
        );
    }
}
