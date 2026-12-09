package eus.birtlh.g3.incident.exception;

/**
 * Indica que la incidencia debe tener al menos una actuación registrada para poder resolverla.
 */
public class IncidentActionRequiredException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje que informa de la falta de actuaciones.
     *
     * @param message mensaje descriptivo del error
     */
    public IncidentActionRequiredException(String message) {
        super(message);
    }
}
