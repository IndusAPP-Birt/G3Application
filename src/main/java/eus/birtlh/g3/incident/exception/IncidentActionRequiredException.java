package eus.birtlh.g3.incident.exception;

/**
 * Indica que falta una actuación de trabajo para resolver la incidencia.
 * Si hay un rechazo vigente, la actuación debe haberse registrado después de ese rechazo.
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
