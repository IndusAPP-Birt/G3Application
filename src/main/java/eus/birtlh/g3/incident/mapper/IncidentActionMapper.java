package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.incident.IncidentAction;
import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.user.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Convierte actuaciones de incidencias en respuestas de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IncidentActionMapper {

    /**
     * Construye la respuesta de una actuación.
     *
     * @param incidentAction actuación con ID, incidencia y técnico
     * @return datos de la actuación, ID de su incidencia y técnico que la registró
     * @throws IllegalArgumentException si la actuación es nula o carece de ID
     */
    public static IncidentActionResponse toResponse(IncidentAction incidentAction) {
        if (incidentAction == null) {
            throw new IllegalArgumentException("La actuación es obligatoria.");
        }

        if (incidentAction.getId() == null) {
            throw new IllegalArgumentException("La actuación debe tener un ID.");
        }

        return new IncidentActionResponse(
                incidentAction.getId(),
                incidentAction.getIncidentActionCode(),
                incidentAction.getIncident().getId(),
                incidentAction.getWorkPerformed(),
                UserMapper.toResponse(incidentAction.getPerformedByTechnician()),
                incidentAction.getCreatedAt()
        );
    }
}
