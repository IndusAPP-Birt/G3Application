package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.incident.Incident;
import eus.birtlh.g3.incident.IncidentAction;
import eus.birtlh.g3.incident.dto.IncidentDetailResponse;
import eus.birtlh.g3.incident.dto.IncidentResponse;
import eus.birtlh.g3.preventive.mapper.PreventiveMapper;
import eus.birtlh.g3.user.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * Convierte incidencias en respuestas de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IncidentMapper {

    /**
     * Construye la respuesta de la incidencia con sus datos y usuarios vinculados.
     *
     * @param incident incidencia con ID, estado, nivel de gravedad, preventivo, inspector comunicador
     *                 e inspector responsable
     * @return datos de la incidencia, con el técnico asignado si lo tiene
     * @throws IllegalArgumentException si la incidencia es nula o carece de ID, estado o gravedad
     */
    @Contract("null -> fail")
    public static @NonNull IncidentResponse toResponse(Incident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("La incidencia es obligatoria.");
        }

        if (incident.getId() == null) {
            throw new IllegalArgumentException("La incidencia debe tener un ID.");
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
                incident.getResolutionRejectedReason(),
                incident.getResolutionRejectedAt(),
                incident.getClosedAt(),
                incident.getCreatedAt(),
                incident.getUpdatedAt()

        );
    }

    /**
     * Construye el detalle de la incidencia con las actuaciones en el orden recibido.
     *
     * @param incident        incidencia con ID, estado, nivel de gravedad, preventivo, inspector comunicador
     *                        e inspector responsable
     * @param incidentActions actuaciones de la incidencia en orden cronológico
     * @return detalle de la incidencia con su historial de actuaciones
     * @throws IllegalArgumentException si la incidencia es nula o carece de ID, estado o gravedad,
     *                                  si la lista es nula o si contiene una actuación nula o sin ID
     */
    @Contract("_, null -> fail")
    public static @NonNull IncidentDetailResponse toDetailResponse(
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
                incidentResponse.resolutionRejectedReason(),
                incidentResponse.resolutionRejectedAt(),
                incidentActions.stream()
                        .map(IncidentActionMapper::toResponse)
                        .toList(),
                incidentResponse.createdAt(),
                incidentResponse.updatedAt()
        );
    }
}
