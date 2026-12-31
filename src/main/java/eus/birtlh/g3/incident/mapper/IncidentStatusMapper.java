package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.incident.IncidentStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte estados de incidencias en opciones de catálogo.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IncidentStatusMapper {

    /**
     * Devuelve el código y la descripción del estado de la incidencia.
     *
     * @param status estado que se desea exponer
     * @return opción de catálogo correspondiente al estado
     * @throws IllegalArgumentException si el estado es {@code null}
     */
    @Contract("null -> fail; !null -> new")
    public static @NonNull CatalogOptionResponse toResponse(IncidentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("El estado de la incidencia es obligatorio.");
        }

        String description = switch (status) {
            case OPEN -> "Abierta";
            case ASSIGNED -> "Asignada";
            case IN_PROGRESS -> "En progreso";
            case RESOLVED -> "Resuelta";
            case CLOSED -> "Cerrada";
        };

        return new CatalogOptionResponse(status.name(), description);
    }
}
