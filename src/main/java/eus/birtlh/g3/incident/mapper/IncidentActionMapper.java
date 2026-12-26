package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.incident.IncidentAction;
import eus.birtlh.g3.incident.IncidentActionType;
import eus.birtlh.g3.incident.dto.IncidentActionResponse;
import eus.birtlh.g3.user.dto.UserResponse;
import eus.birtlh.g3.user.mapper.UserMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte las entradas del historial de incidencias en respuestas de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IncidentActionMapper {

    /**
     * Construye la respuesta con el autor de la entrada y completa el técnico solo para una actuación de trabajo.
     *
     * @param incidentAction entrada con ID, incidencia y autor
     * @return datos de la entrada, incluido su tipo y autor
     * @throws IllegalArgumentException si la entrada es nula o carece de ID
     */
    @Contract("null -> fail")
    public static @NonNull IncidentActionResponse toResponse(IncidentAction incidentAction) {
        if (incidentAction == null) {
            throw new IllegalArgumentException("La actuación es obligatoria.");
        }

        if (incidentAction.getId() == null) {
            throw new IllegalArgumentException("La actuación debe tener un ID.");
        }

        UserResponse recordedBy = UserMapper.toResponse(incidentAction.getRecordedBy());
        UserResponse performedByTechnician = incidentAction.getType() == IncidentActionType.WORK_PERFORMED
                ? recordedBy
                : null;

        return new IncidentActionResponse(
                incidentAction.getId(),
                incidentAction.getIncidentActionCode(),
                incidentAction.getIncident().getId(),
                incidentAction.getWorkPerformed(),
                performedByTechnician,
                incidentAction.getCreatedAt(),
                incidentAction.getType(),
                recordedBy
        );
    }
}
