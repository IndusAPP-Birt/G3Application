package eus.birtlh.g3.incident.exception;

/**
 * Indica que se intenta resolver una incidencia sin haber registrado ninguna actuación de
 * trabajo.
 */
public class IncidentActionRequiredException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la actuación requerida.
     *
     * @param message mensaje descriptivo del error
     */
    public IncidentActionRequiredException(String message) {
        super(message);
    }
}
