package eus.birtlh.g3.preventive.event;

/**
 * Evento de dominio publicado al asignar por primera vez un preventivo o cambiar su inspector.
 *
 * <p>Los consumidores identifican al destinatario por su ID y adaptan el mensaje al tipo de asignación.</p>
 *
 * @param preventiveId ID del preventivo
 * @param inspectorId ID del inspector asignado
 * @param reassignment indica si se sustituyó al inspector anterior
 */
public record PreventiveAssignedEvent(
        long preventiveId,
        long inspectorId,
        boolean reassignment
) {
}
