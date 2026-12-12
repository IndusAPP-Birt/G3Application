package eus.birtlh.g3.incident.exception;

/**
 * Indica que falta una actuación para resolver la incidencia por primera vez o tras un rechazo.
 */
public class IncidentActionRequiredException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje que indica qué actuación se requiere.
     *
     * @param message mensaje descriptivo del error
     */
    public IncidentActionRequiredException(String message) {
        super(message);
    }
}
