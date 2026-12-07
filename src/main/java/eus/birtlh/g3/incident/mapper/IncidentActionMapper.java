package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.incident.IncidentAction;
import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.user.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Convierte actuaciones de incidencias persistidas en sus DTOs públicos de respuesta.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IncidentActionMapper {

    /**
     * Transforma una actuación persistida en su representación pública.
     *
     * @param incidentAction actuación de incidencia que se desea exponer
     * @return DTO público correspondiente a la actuación
     * @throws IllegalArgumentException si la actuación es {@code null} o no está persistida
     */
    public static IncidentActionResponse toResponse(IncidentAction incidentAction) {
        if (incidentAction == null) {
            throw new IllegalArgumentException("La acción es obligatoria.");
        }

        if (incidentAction.getId() == null) {
            throw new IllegalArgumentException("La acción debe estar persistida.");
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
