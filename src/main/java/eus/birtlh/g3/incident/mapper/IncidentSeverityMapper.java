package eus.birtlh.g3.incident.mapper;

import eus.birtlh.g3.common.dto.CatalogOptionResponse;
import eus.birtlh.g3.incident.IncidentSeverity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte niveles de gravedad de incidencias en opciones de catálogo.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IncidentSeverityMapper {

    /**
     * Devuelve el código y la descripción del nivel de gravedad.
     *
     * @param severity gravedad que se desea exponer
     * @return opción de catálogo correspondiente a la gravedad
     * @throws IllegalArgumentException si la gravedad es {@code null}
     */
    @Contract("null -> fail; !null -> new")
    public static @NonNull CatalogOptionResponse toResponse(IncidentSeverity severity) {
        if (severity == null) {
            throw new IllegalArgumentException("La gravedad de la incidencia es obligatoria.");
        }

        String description = switch (severity) {
            case LOW -> "Baja";
            case MEDIUM -> "Media";
            case HIGH -> "Alta";
            case CRITICAL -> "Crítica";
        };

        return new CatalogOptionResponse(severity.name(), description);
    }
}
