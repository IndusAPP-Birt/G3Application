package eus.birtlh.g3.preventive.event;

/**
 * Evento de dominio publicado al asignar por primera vez un preventivo o cambiar su inspector.
 *
 * @param preventiveId ID del preventivo
 * @param inspectorId  ID del inspector asignado
 * @param reassignment indica si se sustituyó al inspector anterior
 */
public record PreventiveAssignedEvent(
        long preventiveId,
        long inspectorId,
        boolean reassignment
) {
}
