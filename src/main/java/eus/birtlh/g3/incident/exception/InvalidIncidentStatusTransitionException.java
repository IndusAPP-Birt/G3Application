package eus.birtlh.g3.incident.exception;

/**
 * Indica que la operación solicitada no está permitida desde el estado actual de una incidencia.
 */
public class InvalidIncidentStatusTransitionException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la operación no permitida en el estado actual.
     *
     * @param message mensaje descriptivo del error
     */
    public InvalidIncidentStatusTransitionException(String message) {
        super(message);
    }
}
