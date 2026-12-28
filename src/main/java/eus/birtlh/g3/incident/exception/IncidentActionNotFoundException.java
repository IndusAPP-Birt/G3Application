package eus.birtlh.g3.incident.exception;

/**
 * Indica que no se ha encontrado una actuación con el ID solicitado en la incidencia consultada.
 */
public class IncidentActionNotFoundException extends RuntimeException {

    /**
     * Crea la excepción con el detalle de la búsqueda.
     *
     * @param message mensaje descriptivo del error
     */
    public IncidentActionNotFoundException(String message) {
        super(message);
    }
}
