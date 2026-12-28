package eus.birtlh.g3.preventive.mapper;

import eus.birtlh.g3.preventive.PreventivePlan;
import eus.birtlh.g3.preventive.dto.plan.PreventivePlanResponse;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

/**
 * Convierte planes preventivos en respuestas de la API.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PreventivePlanMapper {

    /**
     * Construye la respuesta de un plan preventivo.
     *
     * @param plan plan preventivo con ID
     * @return datos del plan preventivo
     * @throws IllegalArgumentException si el plan es nulo o carece de ID
     */
    @Contract("null -> fail")
    public static @NonNull PreventivePlanResponse toResponse(PreventivePlan plan) {
        if (plan == null) {
            throw new IllegalArgumentException("El plan preventivo es obligatorio.");
        }

        if (plan.getId() == null) {
            throw new IllegalArgumentException("El plan preventivo debe tener un ID.");
        }

        return new PreventivePlanResponse(
                plan.getId(),
                plan.getPreventivePlanCode(),
                plan.getName(),
                plan.getDescription(),
                plan.isActive(),
                plan.getCreatedAt(),
                plan.getUpdatedAt()
        );
    }
}
